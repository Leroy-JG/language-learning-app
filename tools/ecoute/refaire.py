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
from prononciation import phones  # noqa: E402


def sons(texte: str) -> list[str]:
    return [s for m in phones(texte) if m for s in m]


def ruses(texte: str, fautes: list) -> list[str]:
    """D'autres écritures du mot, quand la voix s'obstine à le lire comme un mot plus courant.

    Pour une voyelle fausse, la même voyelle écrite longue (مِلْتُنَّ → مِيلْتُنَّ : la voix ne peut plus lire « maltunna », et le
    juge garde la prise où elle s'entend brève) ; pour une lettre qui devrait être doublée, la lettre écrite deux fois
    (فَهِّمِي → فَهْهِمِي, même prononciation) ; pour un tanwin, son nūn écrit (أَبٌ → أَبُنْ) ; pour une voyelle longue dite brève, un
    trait qui l'étire (تَكَاسَلَ → تَكَاـسَلَ).
    """
    juste, r = sons(texte), []
    longue = {"\u064e": "ا", "\u064f": "و", "\u0650": "ي"}
    tanwin = {"\u064b": "\u064e", "\u064c": "\u064f", "\u064d": "\u0650"}
    for question, ou, _, _ in sorted(fautes, key=lambda f: f[3]):
        if " n° " not in ou:
            continue
        rang = int(ou.rsplit(" ", 1)[1])
        for k, c in enumerate(texte):
            if question == "voyelle" and c in longue and juste[rang] in ("a", "i", "u"):
                essai = texte[:k + 1] + longue[c] + texte[k + 1:]
                if sons(essai) == juste[:rang] + [juste[rang] * 2] + juste[rang + 1:]:
                    r.append(essai)
            elif question in ("voyelle", "consonne") and c in tanwin:
                suite = texte[k + 1:]
                essai = texte[:k] + ("\u0651" if suite.startswith("\u0651") else "") + tanwin[c] + "ن\u0652" + suite.lstrip("\u0651اى")
                if sons(essai) == juste and len(sons(texte[:k + 1])) in (rang + 1, rang + 2):
                    r.append(essai)
            elif question == "double" and c == "\u0651":
                p = next(q for q in range(k, -1, -1) if "ء" <= texte[q] <= "ي")
                f = next((q for q in range(k, len(texte)) if "ء" <= texte[q] <= "ي"), len(texte))
                essai = texte[:p + 1] + "\u0652" + texte[p] + texte[p + 1:f].replace("\u0651", "") + texte[f:]
                if sons(essai) == juste and len(sons(texte[:p + 1] + "\u0651")) == rang + 2:
                    r.append(essai)
            elif question == "longue" and c in "اوي" and k and texte[k - 1] in longue:
                essai = texte[:k + 1] + "ـ" + texte[k + 1:]
                if sons(essai) == juste and len(sons(texte[:k + 1])) == rang + 1:
                    r.append(essai)
    return r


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
        simples = [e["text"], e["text"], e["text"] + ".", e["text"]]
        while n < a.prises and not (n and nettoye(meilleur)):
            autres = ruses(e["text"], meilleur["fautes"]) if n >= len(simples) else []
            texte = (autres or simples)[(n - len(simples)) % len(autres or simples)] if n >= len(simples) else simples[n]
            n += 1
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
