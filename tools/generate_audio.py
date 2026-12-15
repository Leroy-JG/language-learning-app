#!/usr/bin/env python3
"""Génère les audios du cours avec Azure Speech (voix neuronales), décision de l'utilisateur : « option A ».

Ce qui est enregistré : le mot (ou la phrase) de chaque élément, les lignes et les mots nouveaux des
compréhensions orales, les répliques des dialogues, et la phrase des dictées sans élément (`Audio.recorded` dans
core). Tout le reste est lu par la voix du téléphone.

Format (15 décembre) : les nouveaux fichiers sont en Opus dans un conteneur WebM (`.webm`), deux fois plus légers
que les anciens MP3, que l'app lit encore ; --remplacer-mp3 les régénère en WebM. Les questions (« ؟ ») reçoivent
une intonation montante (CONTOUR_QUESTION). Voir docs/dialogues.md.

Étapes :
  1. ./gradlew -p core audioManifest            écrit core/build/audio-manifest.json (fichier, voix, vitesse, texte)
  2. python3 tools/generate_audio.py --region francecentral
       génère les audios manquants dans app/src/main/assets/audio/ (déjà présents : sautés ; on peut relancer)
  3. python3 tools/generate_audio.py --verifier  contrôle chaque fichier (lisible, durée plausible)
  4. python3 tools/generate_audio.py --nettoyer  supprime les audios qui ne servent plus (mot corrigé ou retiré, MP3 remplacé)
  5. python3 tools/generate_audio.py --region francecentral --reconnaitre rapport.tsv
       fait « réécouter » chaque MP3 par la reconnaissance vocale d'Azure et liste ceux dont le texte reconnu
       s'écarte du texte attendu (lettres seulement : la reconnaissance n'écrit pas les voyelles) ; à vérifier
       à l'oreille, car la reconnaissance se trompe aussi sur un mot isolé. Avec --seulement ANCIEN.tsv, ne
       réécoute que les fichiers dont la ressemblance y est sous 0,8 (par exemple une liste de nouveaux fichiers).

La clé : variable AZURE_SPEECH_KEY. Dans l'environnement cloud, la clé est un « secret réseau » que le proxy
ajoute lui-même à chaque requête vers <région>.tts.speech.microsoft.com : le script envoie alors une valeur
factice, remplacée en route. La région : --region ou AZURE_SPEECH_REGION.

Le nom de chaque fichier est l'empreinte de la voix, de la vitesse et du texte (`Audio.fileName`) : un mot
corrigé donne un nouveau fichier, l'ancien devient inutile (--nettoyer).
"""
import argparse
import json
import os
import subprocess
import sys
import tempfile
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path
from xml.sax.saxutils import escape

import re

import requests

RACINE = Path(__file__).resolve().parent.parent
MANIFESTE = RACINE / "core/build/audio-manifest.json"
SORTIE = RACINE / "app/src/main/assets/audio"
# Azure rend un son brut (WAV) : on coupe le silence du début et de la fin (Azure allonge les mots courts jusqu'à
# près de 2 s), puis on compresse une seule fois en MP3 (24 kHz, mono, 48 kbit/s).
FORMAT = "riff-24khz-16bit-mono-pcm"
FILTRE = (
    "silenceremove=start_periods=1:start_threshold=-50dB:start_silence=0.05,"
    "areverse,silenceremove=start_periods=1:start_threshold=-50dB:start_silence=0.15,areverse"
)


# Format des nouveaux fichiers (15 décembre) : Opus dans un conteneur WebM, lu par Android depuis la version 5, deux
# fois plus léger que le MP3 pour une voix. Les anciens MP3 restent lus tant qu'ils ne sont pas remplacés
# (--remplacer-mp3). Le nom du fichier (empreinte) ne dépend pas du format : seule l'extension change.
EXTENSIONS = ("webm", "mp3")


def en_opus(wav: bytes) -> bytes:
    # Écrit dans un vrai fichier, pas dans un flux : le conteneur WebM y reçoit sa durée et son index, que les
    # lecteurs d'Android attendent.
    with tempfile.TemporaryDirectory() as dossier:
        sortie = Path(dossier) / "a.webm"
        subprocess.run(
            ["ffmpeg", "-v", "error", "-f", "wav", "-i", "-", "-af", FILTRE, "-ac", "1", "-ar", "24000",
             "-codec:a", "libopus", "-b:a", "24k", "-application", "audio", str(sortie)],
            input=wav, capture_output=True, check=True,
        )
        return sortie.read_bytes()


def fichier(e: dict) -> Path | None:
    """Le fichier de l'audio, dans le premier format présent, ou None."""
    base = SORTIE / e["file"].split("/", 1)[1]
    for ext in EXTENSIONS:
        f = base.with_suffix("." + ext)
        if f.is_file():
            return f
    return None


def en_mp3(wav: bytes) -> bytes:
    return subprocess.run(
        ["ffmpeg", "-v", "error", "-f", "wav", "-i", "-", "-af", FILTRE,
         "-ac", "1", "-ar", "24000", "-codec:a", "libmp3lame", "-b:a", "48k", "-f", "mp3", "-"],
        input=wav, capture_output=True, check=True,
    ).stdout


# Intonation des questions (choix de l'utilisateur, version « B » des essais du 15 décembre) : la voix monte un peu
# sur la fin de chaque phrase terminée par « ؟ » (mesuré : environ +15 % de hauteur sur la dernière syllabe).
CONTOUR_QUESTION = "(60%,+0%)(100%,+20%)"


def prosodie(texte: str, vitesse: str) -> str:
    if "؟" not in texte:
        return f'<prosody rate="{vitesse}">{escape(texte)}</prosody>'
    # Une réplique peut contenir plusieurs phrases : seules les questions reçoivent la montée finale.
    morceaux = [m for m in re.findall(r"[^.!؟]+[.!؟]*", texte) if m.strip()]
    return "".join(
        f'<prosody rate="{vitesse}" contour="{CONTOUR_QUESTION}">{escape(m)}</prosody>' if "؟" in m
        else f'<prosody rate="{vitesse}">{escape(m)}</prosody>'
        for m in morceaux
    )


def ssml(entree: dict) -> str:
    voix = entree["voice"]
    langue = "-".join(voix.split("-")[:2])  # ar-SA-HamedNeural → ar-SA
    return (
        f'<speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" '
        f'xmlns:mstts="https://www.w3.org/2001/mstts" xml:lang="{langue}"><voice name="{voix}">'
        f'{prosodie(entree["text"], entree["rate"])}</voice></speak>'
    )


def synthese(session: requests.Session, url: str, cle: str, entree: dict, format_: str = "mp3") -> bytes:
    """Une requête, avec reprises : 429 (trop de requêtes, fréquent avec l'offre gratuite) et erreurs passagères."""
    attente = 5.0
    for essai in range(12):
        try:
            r = session.post(
                url,
                data=ssml(entree).encode("utf-8"),
                headers={
                    "Ocp-Apim-Subscription-Key": cle,
                    "Content-Type": "application/ssml+xml",
                    "X-Microsoft-OutputFormat": FORMAT,
                    "User-Agent": "loura-audio",
                },
                timeout=60,
            )
        except requests.RequestException as e:
            print(f"  réseau ({e.__class__.__name__}), nouvel essai dans {attente:.0f} s", file=sys.stderr)
            time.sleep(attente)
            attente = min(attente * 2, 120)
            continue
        if r.status_code == 200 and r.content:
            return en_opus(r.content) if format_ == "webm" else en_mp3(r.content)
        if r.status_code in (429, 500, 502, 503, 504):
            pause = float(r.headers.get("Retry-After") or attente)
            time.sleep(pause)
            attente = min(attente * 2, 120)
            continue
        raise RuntimeError(f"Azure a répondu {r.status_code} : {r.text[:300]}")
    raise RuntimeError("trop d'échecs successifs")


def duree(fichier: Path) -> float:
    sortie = subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(fichier)],
        capture_output=True, text=True,
    )
    try:
        return float(sortie.stdout.strip())
    except ValueError:
        return -1.0


def lettres(texte: str) -> int:
    return sum(1 for c in texte if "ء" <= c <= "ي")


def verifier(manifeste: list[dict]) -> int:
    """MP3 lisible, et durée plausible pour le nombre de lettres (ni coupé, ni rallongé)."""
    problemes = 0
    for e in manifeste:
        f = fichier(e)
        if f is None:
            print(f"MANQUANT {e['file']} « {e['text']} »")
            problemes += 1
            continue
        d = duree(f)
        n = max(lettres(e["text"]), 1)
        # Repères mesurés sur les voix arabes à -10 % : environ 0,08 à 0,2 s par lettre, plus un peu de silence.
        if d <= 0 or d < 0.25 + 0.04 * n or d > 1.5 + 0.35 * n:
            print(f"DURÉE {d:.2f} s pour {n} lettres : {f.name} « {e['text']} »")
            problemes += 1
    print(f"{len(manifeste)} audios contrôlés, {problemes} à regarder.")
    return 1 if problemes else 0


def normaliser(texte: str) -> str:
    """Lettres seules, formes de l'alif et de la hamza unifiées, ة → ه, ى → ي (comparaison avec la reconnaissance)."""
    t = "".join(c for c in texte if "\u0621" <= c <= "\u064a" or c == " ")
    for a, b in (("أ", "ا"), ("إ", "ا"), ("آ", "ا"), ("ٱ", "ا"), ("ة", "ه"), ("ى", "ي"), ("ؤ", "و"), ("ئ", "ي"), ("ء", "")):
        t = t.replace(a, b)
    return " ".join(t.split())


def reconnaissance(session: requests.Session, region: str, cle: str, fichier: Path) -> str:
    wav = subprocess.run(["ffmpeg", "-v", "error", "-i", str(fichier),
                          # Un peu de silence autour : sans lui, la reconnaissance n'entend pas les mots très courts.
                          "-af", "adelay=600,apad=pad_dur=0.8", "-ar", "16000", "-ac", "1", "-f", "wav", "-"],
                         capture_output=True, check=True).stdout
    url = (f"https://{region}.stt.speech.microsoft.com/speech/recognition/conversation/cognitiveservices/v1"
           "?language=ar-SA&format=detailed")
    attente = 5.0
    for _ in range(12):
        try:
            r = session.post(url, data=wav, timeout=60, headers={
                "Ocp-Apim-Subscription-Key": cle,
                "Content-Type": "audio/wav; codecs=audio/pcm; samplerate=16000",
            })
        except requests.RequestException:
            time.sleep(attente)
            attente = min(attente * 2, 120)
            continue
        if r.status_code == 200:
            d = r.json()
            meilleurs = d.get("NBest") or []
            return meilleurs[0].get("Lexical", "") if meilleurs else ""
        if r.status_code in (429, 500, 502, 503, 504):
            time.sleep(float(r.headers.get("Retry-After") or attente))
            attente = min(attente * 2, 120)
            continue
        raise RuntimeError(f"Azure a répondu {r.status_code} : {r.text[:300]}")
    raise RuntimeError("trop d'échecs successifs")


def reconnaitre(manifeste: list[dict], region: str, cle: str, rapport: Path, paralleles: int) -> int:
    import difflib
    session = requests.Session()

    def un(e: dict):
        f = fichier(e)
        entendu = reconnaissance(session, region, cle, f)
        attendu = normaliser(e["text"])
        recu = normaliser(entendu)
        ratio = difflib.SequenceMatcher(None, attendu.replace(" ", ""), recu.replace(" ", "")).ratio()
        return ratio, e, entendu

    lignes = []
    with ThreadPoolExecutor(max_workers=paralleles) as pool:
        for i, futur in enumerate(as_completed([pool.submit(un, e) for e in manifeste]), 1):
            lignes.append(futur.result())
            if i % 200 == 0:
                print(f"  {i}/{len(manifeste)}", flush=True)
    lignes.sort(key=lambda x: x[0])
    with rapport.open("w", encoding="utf-8") as out:
        out.write("ressemblance\tfichier\tvoix\tattendu\tentendu\n")
        for ratio, e, entendu in lignes:
            out.write(f"{ratio:.2f}\t{e['file']}\t{e['voice']}\t{e['text']}\t{entendu}\n")
    ecarts = sum(1 for r, _, _ in lignes if r < 0.8)
    print(f"{len(lignes)} audios réécoutés, {ecarts} avec un écart (ressemblance < 0,8) : voir {rapport}")
    return 0


def nettoyer(manifeste: list[dict]) -> None:
    attendus = {Path(e["file"]).stem for e in manifeste}
    presents = {f.stem for f in SORTIE.glob("*.webm")}
    # Inutiles : ceux qui ne sont plus attendus, et les MP3 déjà remplacés par un WebM.
    retires = [f for ext in EXTENSIONS for f in SORTIE.glob("*." + ext)
               if f.stem not in attendus or (ext == "mp3" and f.stem in presents)]
    for f in retires:
        f.unlink()
    print(f"{len(retires)} audio(s) inutiles supprimés.")


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--region", default=os.environ.get("AZURE_SPEECH_REGION"))
    p.add_argument("--limite", type=int, default=0, help="n'en générer que N (essai)")
    p.add_argument("--essai", nargs="*", metavar="TEXTE",
                   help="générer seulement ces textes (avec chacune des voix) dans --dossier-essai, pour écouter")
    p.add_argument("--dossier-essai", type=Path, default=Path("essai-audio"))
    p.add_argument("--paralleles", type=int, default=4)
    p.add_argument("--verifier", action="store_true")
    p.add_argument("--nettoyer", action="store_true")
    p.add_argument("--remplacer-mp3", action="store_true",
                   help="régénérer aussi les audios qui n'existent qu'en MP3 (au format WebM ; puis --nettoyer)")
    p.add_argument("--reconnaitre", type=Path, metavar="RAPPORT.tsv")
    p.add_argument("--seulement", type=Path, metavar="RAPPORT.tsv",
                   help="avec --reconnaitre : ne réécouter que les audios de ce rapport dont la ressemblance est < 0,8")
    args = p.parse_args()

    manifeste = json.loads(MANIFESTE.read_text(encoding="utf-8"))
    if args.verifier:
        return verifier(manifeste)
    if args.nettoyer:
        nettoyer(manifeste)
        return 0
    if not args.region:
        p.error("indiquer la région Azure (--region ou AZURE_SPEECH_REGION)")
    url = f"https://{args.region}.tts.speech.microsoft.com/cognitiveservices/v1"
    cle = os.environ.get("AZURE_SPEECH_KEY", "cle-ajoutee-par-le-proxy")
    if args.reconnaitre:
        if args.seulement:
            import csv
            garder = {r["fichier"] for r in csv.DictReader(args.seulement.open(encoding="utf-8"), delimiter="\t")
                      if float(r["ressemblance"]) < 0.8}
            manifeste = [e for e in manifeste if e["file"] in garder]
        return reconnaitre(manifeste, args.region, cle, args.reconnaitre, args.paralleles)
    session = requests.Session()

    if args.essai is not None:
        args.dossier_essai.mkdir(parents=True, exist_ok=True)
        voix = sorted({(e["voice"], e["rate"]) for e in manifeste})
        for i, texte in enumerate(args.essai):
            for nom, vitesse in voix:
                e = {"voice": nom, "rate": vitesse, "text": texte}
                (args.dossier_essai / f"{i:02d}-{nom}.mp3").write_bytes(synthese(session, url, cle, e))
        print(f"Essais écrits dans {args.dossier_essai}")
        return 0

    SORTIE.mkdir(parents=True, exist_ok=True)
    a_faire = [e for e in manifeste
               if fichier(e) is None or (args.remplacer_mp3 and fichier(e).suffix == ".mp3")]
    if args.limite:
        a_faire = a_faire[: args.limite]
    print(f"{len(manifeste)} audios attendus, {len(a_faire)} à générer.")

    def un(e: dict) -> str:
        cible = (SORTIE / e["file"].split("/", 1)[1]).with_suffix(".webm")
        temporaire = cible.with_suffix(".part")
        temporaire.write_bytes(synthese(session, url, cle, e, "webm"))
        temporaire.rename(cible)  # jamais de fichier à moitié écrit sous le nom final
        return cible.name

    faits = 0
    with ThreadPoolExecutor(max_workers=args.paralleles) as pool:
        for futur in as_completed([pool.submit(un, e) for e in a_faire]):
            futur.result()
            faits += 1
            if faits % 100 == 0 or faits == len(a_faire):
                print(f"  {faits}/{len(a_faire)}", flush=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
