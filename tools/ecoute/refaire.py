#!/usr/bin/env python3
"""Refait les enregistrements mal prononcés : plusieurs prises par mot, la mieux dite est gardée.

    ./gradlew -p core audioManifest
    python3 tools/ecoute/refaire.py liste.json [--prises 8] [--rapport rapport.json]

`liste.json` : une liste de noms de fichiers audio (sans extension) ou de textes arabes. La clé Google est celle de
`tools/generate_audio.py` (secret réseau de l'environnement « language-learning-app »). Un fichier n'est remplacé que par
une prise mieux notée par `juge.py` ; le nom ne change pas (l'empreinte dépend du texte, de la voix et de la vitesse).

La voix de Google lit parfois un mot rare comme un mot courant (وُلِدْتَ dit « walidta », بَلِعْتُنَّ dit « balaʿtunna »). Si les
premières prises échouent, le texte envoyé change un peu sans changer la prononciation demandée (`ruses`).
"""
import argparse
import json
import os
import sys
import threading
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import requests

ICI = Path(__file__).resolve().parent
sys.path[:0] = [str(ICI), str(ICI.parent)]
import generate_audio as g  # noqa: E402
from juge import Juge  # noqa: E402


def ruses(texte: str) -> list[str]:
    """Le même mot, écrit de façons que la voix lit pareil : tel quel, puis avec un point, une virgule, une exclamation."""
    return [texte, texte, texte, texte + ".", texte + ".", "«" + texte + "»", texte + "،", texte + "!", texte, texte + "."]


def nettoye(j: dict) -> bool:
    return not j["fautes"]


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("liste", type=Path)
    p.add_argument("--prises", type=int, default=8)
    p.add_argument("--paralleles", type=int, default=6)
    p.add_argument("--rapport", type=Path, default=Path("rapport-sons.json"))
    a = p.parse_args()
    voulus = set(json.loads(a.liste.read_text(encoding="utf-8")))
    manifeste = json.loads(g.MANIFESTE.read_text(encoding="utf-8"))
    entrees = [e for e in manifeste if Path(e["file"]).stem in voulus or e["text"] in voulus]
    juges: dict[str, Juge] = {}
    for e in entrees:
        if e["voice"] not in juges:
            f = ICI / f"modele-{e['voice'].rsplit('-', 1)[-1]}.npz"
            juges[e["voice"]] = Juge(f) if f.exists() else Juge(ICI / "modele-tous.npz", e["voice"])
    fait = json.loads(a.rapport.read_text(encoding="utf-8")) if a.rapport.exists() else {}
    entrees = [e for e in entrees if Path(e["file"]).stem not in fait]
    print(f"{len(entrees)} sons à refaire.", flush=True)
    cle = os.environ.get("GOOGLE_TTS_KEY", "cle-ajoutee-par-le-proxy")
    session, compteur, verrou = requests.Session(), g.Compteur(), threading.Lock()

    def un(e: dict) -> None:
        cible = (g.SORTIE / e["file"].split("/", 1)[1]).with_suffix(".webm")
        juge, ancien = juges[e["voice"]], g.fichier(e)
        meilleur = juge.juger(ancien, e["text"]) if ancien else {"note": -999.0, "fautes": [("absent", "", "", 0)], "vrai": -99.0}
        depart, essai, n = meilleur, cible.with_suffix(".part"), 0
        for n, texte in enumerate(ruses(e["text"])[:a.prises], 1):
            try:
                essai.write_bytes(g.synthese(session, cle, compteur, {**e, "text": texte}, "webm"))
            except RuntimeError as erreur:
                if "trop d'échecs" not in str(erreur):
                    raise
                continue  # son très court que Google rend toujours vide : prise suivante
            j = juge.juger(essai, e["text"])
            if j["note"] > meilleur["note"]:
                meilleur = j
                essai.replace(cible)
            else:
                essai.unlink()
            if nettoye(meilleur) and n >= 2:
                break
        with verrou:
            fait[Path(e["file"]).stem] = {"texte": e["text"], "prises": n, "avant": depart, "apres": meilleur}
            if len(fait) % 25 == 0:
                a.rapport.write_text(json.dumps(fait, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
                print(f"  {len(fait)} faits", flush=True)

    try:
        with ThreadPoolExecutor(a.paralleles) as pool:
            list(pool.map(un, entrees))
    finally:
        a.rapport.write_text(json.dumps(fait, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    restants = [x["texte"] for x in fait.values() if x["apres"]["fautes"]]
    print(f"{len(fait)} sons vus, {len(fait) - len(restants)} sans faute, {len(restants)} encore douteux : {restants[:60]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
