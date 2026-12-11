#!/usr/bin/env python3
"""Génère les audios du cours avec Azure Speech (voix neuronales), décision de l'utilisateur : « option A ».

Ce qui est enregistré : le mot (ou la phrase) de chaque élément, les lignes et les mots nouveaux des
compréhensions orales, et la phrase des dictées sans élément (`Audio.recorded` dans core). Tout le reste est lu
par la voix du téléphone.

Étapes :
  1. ./gradlew -p core audioManifest            écrit core/build/audio-manifest.json (fichier, voix, vitesse, texte)
  2. python3 tools/generate_audio.py --region francecentral
       génère les MP3 manquants dans app/src/main/assets/audio/ (déjà présents : sautés ; on peut relancer)
  3. python3 tools/generate_audio.py --verifier  contrôle chaque fichier (MP3 lisible, durée plausible)
  4. python3 tools/generate_audio.py --nettoyer  supprime les MP3 qui ne servent plus (mot corrigé ou retiré)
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
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path
from xml.sax.saxutils import escape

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


def en_mp3(wav: bytes) -> bytes:
    return subprocess.run(
        ["ffmpeg", "-v", "error", "-f", "wav", "-i", "-", "-af", FILTRE,
         "-ac", "1", "-ar", "24000", "-codec:a", "libmp3lame", "-b:a", "48k", "-f", "mp3", "-"],
        input=wav, capture_output=True, check=True,
    ).stdout


def ssml(entree: dict) -> str:
    voix = entree["voice"]
    langue = "-".join(voix.split("-")[:2])  # ar-SA-HamedNeural → ar-SA
    return (
        f'<speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" '
        f'xmlns:mstts="https://www.w3.org/2001/mstts" xml:lang="{langue}"><voice name="{voix}">'
        f'<prosody rate="{entree["rate"]}">{escape(entree["text"])}</prosody></voice></speak>'
    )


def synthese(session: requests.Session, url: str, cle: str, entree: dict) -> bytes:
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
            return en_mp3(r.content)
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
        f = SORTIE / e["file"].split("/", 1)[1]
        if not f.is_file():
            print(f"MANQUANT {f.name} « {e['text']} »")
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
        f = SORTIE / e["file"].split("/", 1)[1]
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
    attendus = {e["file"].split("/", 1)[1] for e in manifeste}
    retires = [f for f in SORTIE.glob("*.mp3") if f.name not in attendus]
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
    a_faire = [e for e in manifeste if not (SORTIE / e["file"].split("/", 1)[1]).is_file()]
    if args.limite:
        a_faire = a_faire[: args.limite]
    print(f"{len(manifeste)} audios attendus, {len(a_faire)} à générer.")

    def un(e: dict) -> str:
        cible = SORTIE / e["file"].split("/", 1)[1]
        temporaire = cible.with_suffix(".part")
        temporaire.write_bytes(synthese(session, url, cle, e))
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
