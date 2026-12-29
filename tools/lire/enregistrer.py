#!/usr/bin/env python3
"""Fait lire à la voix de l'app le nom de chaque lettre, et des mots d'où découper les syllabes rares.

Le nom d'une lettre est un mot : on l'écrit en toutes lettres, comme en arabe (ب s'appelle بَاءْ : un bâ', un alif, une hamza), et la voix lit ce mot
(règle de l'utilisateur, 29 décembre). Aucun trucage ensuite, ni étiré, ni coupé dans un autre mot : seulement le silence ôté aux deux bouts, et la même
force pour tous.

    python3 tools/lire/enregistrer.py --sec        ce qui serait demandé, sans rien envoyer
    python3 tools/lire/enregistrer.py --demander   neuf lectures de chaque nom, plus ou moins lentes, dans tools/lire/voix/essais/ (il faut la clé de la voix)
    python3 tools/lire/enregistrer.py --garder     écoute les lectures (tools/ecoute), et garde la meilleure de chaque nom dans tools/lire/voix/

Ensuite : `sons.py --chercher T`, puis `sons.py --ecrire T`, qui prennent aussi dans tools/lire/voix/ (jamais mis dans l'app tel quel).
La clé de Google n'est que dans l'environnement « language-learning-app » (docs/alphabet.md § 6) ; environ 2 000 caractères en tout,
comptés dans tools/google-caracteres.json comme les autres. Les lectures écartées ne restent pas dans le dépôt.
"""
import argparse
import os
import shutil
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path[:0] = [str(RACINE / "tools"), str(RACINE / "tools/ecoute"), str(RACINE / "tools/lire")]
import sons  # noqa: E402

# Le nom de chaque lettre, écrit en toutes lettres ; le sukūn final : on s'arrête dessus, comme en récitant l'alphabet.
NOMS = {
    "ا": "أَلِفْ", "ب": "بَاءْ", "ت": "تَاءْ", "ث": "ثَاءْ", "ج": "جِيمْ", "ح": "حَاءْ", "خ": "خَاءْ", "د": "دَالْ", "ذ": "ذَالْ", "ر": "رَاءْ", "ز": "زَايْ", "س": "سِينْ", "ش": "شِينْ", "ص": "صَادْ",
    "ض": "ضَادْ", "ط": "طَاءْ", "ظ": "ظَاءْ", "ع": "عَيْنْ", "غ": "غَيْنْ", "ف": "فَاءْ", "ق": "قَافْ", "ك": "كَافْ", "ل": "لَامْ", "م": "مِيمْ", "ن": "نُونْ", "ه": "هَاءْ", "و": "وَاوْ", "ي": "يَاءْ",
    "ء": "هَمْزَةْ", "ة": "تَاءْ مَرْبُوطَةْ", "ى": "أَلِفْ مَقْصُورَةْ", "لا": "لَامْ أَلِفْ",
}
# Neuf lectures : trois lenteurs, et trois façons de finir (rien, un point, un point d'exclamation), car la voix ne lit jamais deux fois pareil.
LENTEURS, FINS = (25, 35, 45), ("", ".", "!")
ESSAIS = sons.PRISES / "essais"


def entree(texte: str, lenteur: str | None = None) -> dict:
    fournisseur, voix, vitesse, _ = sons.VOIX.split("|")
    return {"provider": fournisseur, "voice": voix, "rate": lenteur or vitesse, "text": texte}


def travaux() -> list[tuple[Path, str, str | None]]:
    """Ce qui manque encore : (fichier, texte, lenteur)."""
    out = [(sons.PRISES / f"{sons.empreinte(m)}.webm", m, None) for m in sons.PORTEURS]
    for l, nom in NOMS.items():
        f = sons.cibles()["nom:" + l]["fichier"]
        out += [(ESSAIS / f"{f}.{v}.{i}.webm", nom + fin, f"-{v}%") for v in LENTEURS for i, fin in enumerate(FINS, 1)]
    return [x for x in out if not x[0].exists()]


def demander(sec: bool) -> int:
    a_faire = travaux()
    print(len(a_faire), "enregistrements à demander,", sum(len(x[1]) for x in a_faire), "caractères")
    if sec:
        return 0
    import requests
    from generate_audio import Compteur, synthese

    ESSAIS.mkdir(parents=True, exist_ok=True)
    session, compteur, cle = requests.Session(), Compteur(), os.environ.get("GOOGLE_TTS_KEY", "cle-ajoutee-par-le-proxy")

    def un(x: tuple[Path, str, str | None]) -> str | None:
        f, texte, lenteur = x
        try:
            son = synthese(session, cle, compteur, entree(texte, lenteur))
        except RuntimeError as e:
            return f"{f.name} « {texte} » : {e}"
        f.with_suffix(".part").write_bytes(son)
        f.with_suffix(".part").rename(f)
        return None

    with ThreadPoolExecutor(4) as pool:
        rates = [r for r in pool.map(un, a_faire) if r]
    print(len(a_faire) - len(rates), "enregistrés ;", len(rates), "refusés", *rates, sep="\n  " if rates else " ")
    return 1 if rates else 0


def garder() -> int:
    raise NotImplementedError


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    p.add_argument("--garder", action="store_true")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(a.sec)
    if a.garder:
        return garder()
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
