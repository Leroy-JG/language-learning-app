#!/usr/bin/env python3
"""Ce que partagent les outils des sons du cours « L'alphabet arabe » : la liste des sons, la voix, la force, et le juge qui les écoute (tools/ecoute).

Les noms des lettres viennent d'enregistrer.py, les syllabes de syllabes.py : toujours des sons que la voix de l'app dit en entier, jamais un morceau coupé dans
un mot, ni étiré (règles de l'utilisateur, 29 décembre ; docs/alphabet.md § 6).
"""
import hashlib
import subprocess
import sys
import unicodedata
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(RACINE / "tools/ecoute"))
from juge import Juge  # noqa: E402

ASSETS = RACINE / "app/src/main/assets"
AUDIO, DOSSIER, INDEX = ASSETS / "audio", ASSETS / "audio/lire", ASSETS / "content/lire/sons.json"
PRISES = Path(__file__).resolve().parent / "voix"
HZ = 24000
VOIX = "google|ar-XA-Chirp3-HD-Charon|-10%|"

# (nom latin, lettre, son de `prononciation.py`)
LETTRES = [("ba", "ب", "b"), ("ta", "ت", "t"), ("tha", "ث", "th"), ("jim", "ج", "j"), ("hha", "ح", "H"), ("kha", "خ", "x"), ("dal", "د", "d"),
           ("dhal", "ذ", "dh"), ("ra", "ر", "r"), ("zay", "ز", "z"), ("sin", "س", "s"), ("shin", "ش", "sh"), ("sad", "ص", "S"), ("dad", "ض", "D"),
           ("tta", "ط", "T"), ("zza", "ظ", "Z"), ("ayn", "ع", "3"), ("ghayn", "غ", "gh"), ("fa", "ف", "f"), ("qaf", "ق", "q"), ("kaf", "ك", "k"),
           ("lam", "ل", "l"), ("mim", "م", "m"), ("nun", "ن", "n"), ("ha", "ه", "h"), ("waw", "و", "w"), ("ya", "ي", "y"), ("hamza", "أ", "?")]
BREVES = {"a": "\u064e", "i": "\u0650", "u": "\u064f"}
LONGUES = {"aa": "\u064eا", "ii": "\u0650ي", "uu": "\u064fو"}
TANWIN = {"un": "\u064c", "an": "\u064b", "in": "\u064d"}
# La voyelle seule, sur le petit cercle en pointillé qui tient la place d'une lettre.
SEULES = {v: "\u25cc" + signe for v, signe in BREVES.items()}
# La voyelle longue seule : le son de `ا`, et le second rôle de `و` et de `ي`.
LONGUES_SEULES = {v: "\u25cc" + signe for v, signe in LONGUES.items()}
# Une autre écriture du même son : `ى` se dit comme `ا`, `ة` comme `ت`.
COMME = {"\u25cc\u064eى": LONGUES_SEULES["aa"], "ة\u064c": "ت\u064c"}
# Les lettres dont le son a un proche : trois prises, pour qu'une oreille n'apprenne pas l'enregistrement au lieu du son.
PROCHES = "سصتطدضذظكقهحأعثخغز"


def noms() -> dict[str, str]:
    """Le fichier du nom de chaque lettre."""
    out = {l: f"nom-{nom}" for nom, l, _ in LETTRES if l != "أ"}
    return out | {"ا": "nom-alif", "ء": "nom-hamza", "ة": "nom-tamarbuta", "ى": "nom-maqsura", "لا": "nom-lamalif"}


def empreinte(texte: str) -> str:
    return hashlib.sha256((VOIX + unicodedata.normalize("NFC", texte)).encode()).hexdigest()[:20]


def fichier(texte: str) -> Path:
    """L'enregistrement d'un mot de l'app."""
    return AUDIO / f"{empreinte(texte)}.webm"


_juge: Juge | None = None


def _pret() -> None:
    global _juge
    _juge = Juge(RACINE / "tools/ecoute/modele-Charon.npz")


def pcm(p: Path) -> np.ndarray:
    r = subprocess.run(["ffmpeg", "-v", "error", "-nostdin", "-i", str(p), "-ac", "1", "-ar", str(HZ), "-f", "s16le", "-"], capture_output=True, check=True)
    return np.frombuffer(r.stdout, np.int16).astype(np.float64)


def webm(y: np.ndarray, sortie: Path, debit: str = "64k") -> None:
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(HZ), "-ac", "1", "-i", "-", "-codec:a", "libopus", "-b:a", debit,
                    "-application", "audio", str(sortie)], input=y.clip(-32767, 32767).astype(np.int16).tobytes(), check=True)


def force(y: np.ndarray) -> float:
    """Le passage le plus fort, sur 60 ms."""
    bloc = int(0.02 * HZ)
    return float(np.sqrt(np.max(np.convolve(y**2, np.ones(3 * bloc) / (3 * bloc), "same"))))


FORCE = 8400  # celle des mots de l'app (la médiane de leurs enregistrements)


def finir(y: np.ndarray) -> np.ndarray:
    """Un son prêt pour l'app : aussi fort que les mots, avec un peu de silence avant (un téléphone mange parfois le tout début) et après."""
    y = y * min(FORCE / max(force(y), 1), 31000 / max(np.abs(y).max(), 1))
    return np.concatenate([np.zeros(int(0.08 * HZ)), y, np.zeros(int(0.1 * HZ))])


def ecrit_comme(l: str) -> str:
    """Le nom d'une lettre, tel que le juge doit l'entendre."""
    # Sans sukūn à la fin : `prononciation.py` lirait un « a » bref devant une consonne sans voyelle.
    noms_ = {"ا": "أَلِف", "ج": "جِيم", "د": "دَال", "ذ": "ذَال", "ز": "زَاي", "س": "سِين", "ش": "شِين", "ص": "صَاد", "ض": "ضَاد", "ع": "عَيْن", "غ": "غَيْن",
             "ق": "قَاف", "ك": "كَاف", "ل": "لَام", "م": "مِيم", "ن": "نُون", "و": "وَاو", "ء": "هَمْزَ", "ة": "تَاء مَرْبُوطَ", "ى": "أَلِف مَقْصُورَ",
             "لا": "لَام أَلِف"}
    return noms_.get(l, l + "\u064eاء")
