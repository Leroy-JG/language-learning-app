#!/usr/bin/env python3
"""Génère les audios du cours avec les voix arabes « Chirp 3 HD » de Google Cloud Text-to-Speech.

Décision de l'utilisateur (16 décembre) : les 30 voix Chirp 3 HD (« arabe générique », pas l'accent d'un pays),
toutes validées à l'écoute, remplacent les voix d'Azure. Elles prononcent la voyelle finale, y compris en fin de
phrase, et la liaison (« raḥmatu llāhi ») ; les questions gardent le simple « ؟ » (essai « A »).

Ce qui est enregistré : le mot (ou la phrase) de chaque élément, les lignes et les mots nouveaux des
compréhensions orales, les répliques des dialogues, les formes des tableaux de conjugaison
(`Conjugations.recorded`), et la phrase des dictées sans élément (`Audio.recorded` dans
core). Tout le reste est lu par la voix du téléphone. Format : Opus dans un conteneur WebM (`.webm`) ; l'app lit
encore les anciens MP3.

Étapes :
  1. ./gradlew -p core audioManifest            écrit core/build/audio-manifest.json (fichier, voix, vitesse, texte)
  2. python3 tools/generate_audio.py            génère les audios manquants dans app/src/main/assets/audio/
                                                (déjà présents : sautés ; on peut relancer)
  3. python3 tools/generate_audio.py --verifier  contrôle chaque fichier (lisible, durée plausible)
     python3 tools/generate_audio.py --suspects  repère les mots seuls mal dits (beaucoup trop longs ou courts, blanc au
                                                milieu) ; avec --refaire, en demande d'autres prises et garde la meilleure
     python3 tools/generate_audio.py --voyelles  refait les mots dont la première voyelle est mal dite (« aḥmarra » pour
                                                اِحْمَرَّ ; mesure : tools/voyelles_audio.py, qui les liste sans rien refaire)
  4. python3 tools/generate_audio.py --nettoyer  supprime les audios qui ne servent plus (mot corrigé ou retiré, MP3 remplacé)

La clé : dans l'environnement cloud, c'est un « secret réseau » (en-tête X-Goog-Api-Key) que le proxy ajoute
lui-même à chaque requête vers texttospeech.googleapis.com : le script envoie une valeur factice, remplacée en route.
Ailleurs : variable GOOGLE_TTS_KEY.

Budget : le million de caractères gratuit par mois des voix Chirp 3 HD. Chaque caractère envoyé est compté dans
tools/google-caracteres.json (par mois) et le script refuse de dépasser PLAFOND_MENSUEL.

Le nom de chaque fichier est l'empreinte de la voix, de la vitesse et du texte (`Audio.fileName`) : un mot
corrigé donne un nouveau fichier, l'ancien devient inutile (--nettoyer).
"""
import argparse
import base64
import datetime
import json
import math
import os
import re
import statistics
import subprocess
import sys
import tempfile
import threading
import time
import unicodedata
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

import requests

RACINE = Path(__file__).resolve().parent.parent
MANIFESTE = RACINE / "core/build/audio-manifest.json"
SORTIE = RACINE / "app/src/main/assets/audio"
COMPTEUR = RACINE / "tools/google-caracteres.json"
PLAFOND_MENSUEL = 900_000  # sous le million gratuit par mois des voix Chirp 3 HD
URL = "https://texttospeech.googleapis.com/v1/text:synthesize"
MINIMUM_OCTETS = 900  # en dessous, le son est vide (voir synthese)
# Google rend un son brut (WAV) : on coupe le silence du début et de la fin, puis on compresse une seule fois.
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


def vitesse(rate: str) -> float:
    """« -10% » (course.json) → 0,9 (speakingRate de Google)."""
    return round(1 + int(rate.rstrip("%")) / 100, 3)


# Noms à alif de liaison dont la troisième lettre peut porter la damma du nominatif : ils commencent toujours par « i ».
NOMS_EN_I = ("اسْم", "ابْن", "امْر", "اثْن")


def a_dire(texte: str) -> str:
    """Le texte envoyé à Google : un alif de liaison en tête s'y écrit comme une hamza (اِحْمَرَّ → إِحْمَرَّ).

    Au début d'une phrase les deux se prononcent pareil, mais la voix lisait parfois l'alif « a », sur le modèle
    de أَحْمَرُ (22 décembre). L'article et le reste du texte ne changent pas, ni le nom du fichier.
    """
    texte = unicodedata.normalize("NFC", texte)
    m = re.match("([«(\\s]*)ا([\u064e-\u0650]?)(?=[\u0621-\u064a][\u064b-\u0650]*[\u0651\u0652])", texte)
    if not m:
        return texte
    mot, voyelle = texte[m.start(2) - 1:], m[2]
    if not voyelle:
        if mot.startswith("ال") and not re.match("الْت[\u064e\u0650]", mot):
            return texte  # l'article
        ordre = re.match("ا[\u0621-\u064a]\u0652[\u0621-\u064a]\u064f", mot) and not mot.startswith(NOMS_EN_I)
        voyelle = "\u064f" if ordre else "\u0650"  # اُكْتُبْ, mais اِسْمُهُ
    return m[1] + ("إ" if voyelle == "\u0650" else "أ") + voyelle + texte[m.end():]


class Compteur:
    """Les caractères envoyés à Google, par mois, enregistrés après chaque requête ; refuse de dépasser le plafond."""

    def __init__(self) -> None:
        self.verrou = threading.Lock()
        self.mois = datetime.date.today().strftime("%Y-%m")
        self.donnees = json.loads(COMPTEUR.read_text(encoding="utf-8")) if COMPTEUR.exists() else {}

    def reserver(self, n: int) -> None:
        with self.verrou:
            deja = self.donnees.get(self.mois, 0)
            if deja + n > PLAFOND_MENSUEL:
                raise SystemExit(f"Plafond du mois atteint ({deja} caractères sur {PLAFOND_MENSUEL}) : arrêt.")
            self.donnees[self.mois] = deja + n
            COMPTEUR.write_text(json.dumps(self.donnees, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def synthese(session: requests.Session, cle: str, compteur: Compteur, entree: dict, format_: str = "webm") -> bytes:
    """Une requête, avec reprises : 429 (trop de requêtes) et erreurs passagères."""
    if entree.get("provider", "google") != "google":
        raise SystemExit(f"fournisseur inconnu : {entree.get('provider')}")
    corps = {
        "input": {"text": a_dire(entree["text"])},
        "voice": {"languageCode": "ar-XA", "name": entree["voice"]},
        "audioConfig": {"audioEncoding": "LINEAR16", "sampleRateHertz": 24000, "speakingRate": vitesse(entree["rate"])},
    }
    attente = 5.0
    for _ in range(12):
        compteur.reserver(len(entree["text"]))  # chaque requête compte, même refusée
        try:
            r = session.post(URL, json=corps, timeout=60,
                             headers={"X-Goog-Api-Key": cle, "User-Agent": "loura-audio"})
        except requests.RequestException as e:
            print(f"  réseau ({e.__class__.__name__}), nouvel essai dans {attente:.0f} s", file=sys.stderr)
            time.sleep(attente)
            attente = min(attente * 2, 120)
            continue
        if r.status_code == 200:
            wav = base64.b64decode(r.json()["audioContent"])
            son = en_opus(wav) if format_ == "webm" else en_mp3(wav)
            # Pour un mot très court (« هَا », « آهِ »), Google rend parfois un son de 0,19 s, presque muet : une fois
            # le silence coupé, il ne reste rien ou presque (fichier d'environ 500 octets). On redemande.
            brut = (len(wav) - 44) / (24000 * 2)  # secondes de son brut (WAV 16 bits, 24 kHz, mono)
            if len(son) > MINIMUM_OCTETS and brut >= 0.3:
                return son
            print(f"  son vide pour « {entree['text']} » ({entree['voice']}), nouvel essai", file=sys.stderr)
            continue
        if r.status_code in (429, 500, 502, 503, 504):
            time.sleep(float(r.headers.get("Retry-After") or attente))
            attente = min(attente * 2, 120)
            continue
        raise RuntimeError(f"Google a répondu {r.status_code} : {r.text[:300]}")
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


# Un mot seul est « suspect » quand Google a hésité : durée très loin de celle des mots de même longueur, ou blanc au
# milieu du mot (mot répété, coupé, suivi d'un bruit). Seuils réglés sur les 17 152 formes conjuguées (22 décembre).
TROP_LONG, TROP_COURT, BLANC_MAX = 1.6, 0.6, 0.2
PRISES = 6


def lettres_dites(texte: str) -> int:
    return lettres(texte) + texte.count("\u0651")


def mesure(son: Path) -> tuple[float, float]:
    """Durée (s) et plus long blanc à l'intérieur du son (s)."""
    r = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", str(son), "-af", "silencedetect=noise=-38dB:d=0.12",
                        "-f", "null", "-"], capture_output=True, text=True).stderr
    m = re.search(r"Duration: (\d+):(\d+):([\d.]+)", r)
    d = int(m[1]) * 3600 + int(m[2]) * 60 + float(m[3]) if m else 0.0
    debuts = [float(x) for x in re.findall(r"silence_start: (-?[\d.]+)", r)]
    fins = [float(x) for x in re.findall(r"silence_end: ([\d.]+)", r)]
    return d, max([b - a for a, b in zip(debuts, fins) if a > 0.15 and b < d - 0.15], default=0.0)


def suspects(manifeste: list[dict], refaire: bool, cle: str, paralleles: int) -> int:
    mots = [e for e in manifeste if " " not in e["text"] and fichier(e) is not None]
    with ThreadPoolExecutor(os.cpu_count() or 4) as pool:
        mesures = dict(zip((e["file"] for e in mots), pool.map(lambda e: mesure(fichier(e)), mots)))
    par_longueur: dict[tuple[str, int], list[float]] = {}
    for e in mots:
        par_longueur.setdefault((e["voice"], lettres_dites(e["text"])), []).append(mesures[e["file"]][0])
    medianes = {k: statistics.median(v) for k, v in par_longueur.items() if len(v) >= 30}

    def ecart(e: dict, d: float, blanc: float) -> float | None:
        """0 : comme les autres ; plus c'est grand, plus c'est suspect ; None : trop peu de mots pour comparer."""
        repere = medianes.get((e["voice"], lettres_dites(e["text"])))
        return None if repere is None or d <= 0 else abs(math.log(d / repere)) + (10 if blanc >= BLANC_MAX else 0)

    def douteux(e: dict, d: float, blanc: float) -> bool:
        repere = medianes.get((e["voice"], lettres_dites(e["text"])))
        return repere is not None and (d > TROP_LONG * repere or d < TROP_COURT * repere or blanc >= BLANC_MAX)

    a_voir = [e for e in mots if douteux(e, *mesures[e["file"]])]
    print(f"{len(mots)} mots seuls mesurés, {len(a_voir)} suspects.")
    if not refaire:
        for e in a_voir:
            d, blanc = mesures[e["file"]]
            print(f"  {d:.2f} s, blanc {blanc:.2f} s : {fichier(e).name} « {e['text']} »")
        return 1 if a_voir else 0
    session, compteur = requests.Session(), Compteur()

    def reprendre(e: dict) -> str | None:
        meilleur, reste = ecart(e, *mesures[e["file"]]), True
        for _ in range(PRISES):
            essai = fichier(e).with_suffix(".part")
            essai.write_bytes(synthese(session, cle, compteur, e, "webm"))
            d, blanc = mesure(essai)
            note = ecart(e, d, blanc)
            if note is not None and note < meilleur:
                meilleur = note
                essai.rename(fichier(e).with_suffix(".webm"))
                reste = douteux(e, d, blanc)
            else:
                essai.unlink()
            if not reste:
                return None
        return f"{fichier(e).name} « {e['text']} »"

    with ThreadPoolExecutor(paralleles) as pool:
        restants = [x for x in pool.map(reprendre, a_voir) if x]
    print(f"{len(a_voir) - len(restants)} refaits, {len(restants)} encore suspects après {PRISES} prises : {restants}")
    return 1 if restants else 0


def refaire_voyelles(manifeste: list[dict], cle: str, paralleles: int) -> int:
    """Redemande les mots dont la première voyelle est mal dite, jusqu'à une prise juste."""
    import voyelles_audio as v
    entrees = {str(f): e for e in manifeste if (f := fichier(e)) is not None}
    a_refaire = v.fautes([(f, e["text"]) for f, e in entrees.items()], os.cpu_count() or 4)
    print(f"{len(a_refaire)} mots à refaire.")
    session, compteur = requests.Session(), Compteur()

    def reprendre(faute: tuple) -> str | None:
        f, texte, _ = faute
        for _ in range(PRISES):
            essai = Path(f).with_suffix(".part")
            essai.write_bytes(synthese(session, cle, compteur, entrees[f], "webm"))
            if not v.mal_dite(v.attendue(texte), v.debut(essai)):
                essai.rename(Path(f).with_suffix(".webm"))
                return None
            essai.unlink()
        return f"{Path(f).name} « {texte} »"

    with ThreadPoolExecutor(paralleles) as pool:
        restants = [x for x in pool.map(reprendre, a_refaire) if x]
    print(f"{len(a_refaire) - len(restants)} refaits, {len(restants)} encore mal dits après {PRISES} prises : {restants}")
    return 1 if restants else 0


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
    p.add_argument("--limite", type=int, default=0, help="n'en générer que N (essai)")
    p.add_argument("--essai", nargs="*", metavar="TEXTE",
                   help="générer seulement ces textes (avec chacune des voix) dans --dossier-essai, pour écouter")
    p.add_argument("--dossier-essai", type=Path, default=Path("essai-audio"))
    p.add_argument("--paralleles", type=int, default=4)
    p.add_argument("--verifier", action="store_true")
    p.add_argument("--suspects", action="store_true", help="repérer les mots seuls mal dits")
    p.add_argument("--refaire", action="store_true", help="avec --suspects : les refaire")
    p.add_argument("--voyelles", action="store_true", help="refaire les mots dont la première voyelle est mal dite")
    p.add_argument("--nettoyer", action="store_true")
    p.add_argument("--remplacer-mp3", action="store_true",
                   help="régénérer aussi les audios qui n'existent qu'en MP3 (au format WebM ; puis --nettoyer)")
    args = p.parse_args()

    manifeste = json.loads(MANIFESTE.read_text(encoding="utf-8"))
    if args.verifier:
        return verifier(manifeste)
    if args.nettoyer:
        nettoyer(manifeste)
        return 0
    cle = os.environ.get("GOOGLE_TTS_KEY", "cle-ajoutee-par-le-proxy")
    if args.suspects:
        return suspects(manifeste, args.refaire, cle, args.paralleles)
    if args.voyelles:
        return refaire_voyelles(manifeste, cle, args.paralleles)
    session = requests.Session()
    compteur = Compteur()

    if args.essai is not None:
        args.dossier_essai.mkdir(parents=True, exist_ok=True)
        voix = sorted({(e["voice"], e["rate"]) for e in manifeste})
        for i, texte in enumerate(args.essai):
            for nom, rate in voix:
                e = {"voice": nom, "rate": rate, "text": texte}
                (args.dossier_essai / f"{i:02d}-{nom}.mp3").write_bytes(synthese(session, cle, compteur, e, "mp3"))
        print(f"Essais écrits dans {args.dossier_essai}")
        return 0

    SORTIE.mkdir(parents=True, exist_ok=True)
    a_faire = [e for e in manifeste
               if fichier(e) is None or (args.remplacer_mp3 and fichier(e).suffix == ".mp3")]
    if args.limite:
        a_faire = a_faire[: args.limite]
    print(f"{len(manifeste)} audios attendus, {len(a_faire)} à générer "
          f"({sum(len(e['text']) for e in a_faire)} caractères).")

    def un(e: dict) -> str:
        cible = (SORTIE / e["file"].split("/", 1)[1]).with_suffix(".webm")
        temporaire = cible.with_suffix(".part")
        temporaire.write_bytes(synthese(session, cle, compteur, e, "webm"))
        temporaire.rename(cible)  # jamais de fichier à moitié écrit sous le nom final
        return cible.name

    faits = 0
    rates: list[str] = []
    with ThreadPoolExecutor(max_workers=args.paralleles) as pool:
        futurs = {pool.submit(un, e): e for e in a_faire}
        for futur in as_completed(futurs):
            try:
                futur.result()
            except RuntimeError as err:  # une forme refusée n'arrête pas les autres ; relancer l'outil la reprend
                rates.append(futurs[futur]["text"])
                print(f"  ÉCHEC « {futurs[futur]['text']} » : {err}", file=sys.stderr, flush=True)
                if len(rates) >= 20:
                    pool.shutdown(cancel_futures=True)
                    raise SystemExit("Trop d'échecs : arrêt.")
            faits += 1
            if faits % 100 == 0 or faits == len(a_faire):
                print(f"  {faits}/{len(a_faire)}", flush=True)
    if rates:
        print(f"{len(rates)} audio(s) non générés : {rates}")
    return 1 if rates else 0


if __name__ == "__main__":
    sys.exit(main())
