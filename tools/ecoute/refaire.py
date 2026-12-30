#!/usr/bin/env python3
"""Refait les enregistrements mal prononcés : plusieurs prises par mot, la mieux dite est gardée.

    ./gradlew -p core audioManifest
    python3 tools/ecoute/refaire.py liste.json [--prises 8] [--autres-voix 4] [--rapport rapport.json]

`liste.json` : une liste de noms de fichiers audio (sans extension) ou de textes arabes. La clé Google est celle de
`tools/generate_audio.py` (secret réseau de l'environnement « language-learning-app »). Un fichier n'est remplacé que par
une prise mieux notée par `juge.py` ; le nom ne change pas (l'empreinte dépend du texte, de la voix et de la vitesse).

La voix de Google lit parfois un mot rare comme un mot courant (وُلِدْتَ dit « walidta », بَلِعْتُنَّ dit « balaʿtunna »). Si les
premières prises échouent, le texte envoyé change un peu sans changer la prononciation demandée (`ruses`). Avec
`--autres-voix`, un mot seul que sa voix ne sait pas dire est demandé à d'autres voix du même genre (jamais une phrase : dans un
dialogue, chaque personnage garde sa voix) ; la prise n'est gardée que si le juge n'y trouve rien.
"""
import argparse
import io
import json
import os
import sys
import threading
import wave
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np
import requests

ICI = Path(__file__).resolve().parent
sys.path[:0] = [str(ICI), str(ICI.parent)]
import generate_audio as g  # noqa: E402
from couper import niveaux  # noqa: E402
from juge import Juge, a_refaire  # noqa: E402
from prononciation import phones  # noqa: E402


DITE_PAR = ICI / "voix-de-rechange.json"  # {fichier: voix} pour les mots dits par une autre voix que la leur
# Les voix les plus sûres du dernier contrôle (part de mots signalés), hommes puis femmes.
RECHANGE = {"m": ["Sadaltager", "Rasalgethi", "Algieba", "Puck"], "f": ["Autonoe", "Despina", "Sulafat", "Pulcherrima"]}


def rechange(voix: str) -> list[str]:
    voix_du_cours = json.loads((ICI.parent.parent / "app/src/main/assets/content/ar/course.json").read_text(encoding="utf-8"))["voices"]
    genre = next(k[0] for k, v in voix_du_cours.items() if v["name"] == voix)
    base = voix.rsplit("-", 1)[0]
    return [n for n in (f"{base}-{x}" for x in RECHANGE[genre]) if n != voix]


def sons(texte: str) -> list[str]:
    return [s for m in phones(texte) if m for s in m]


def ruses(texte: str, fautes: list) -> list[str | tuple[str, int, int]]:
    """D'autres écritures du mot, quand la voix s'obstine à le lire comme un mot plus courant.

    Pour une voyelle fausse, la même voyelle écrite longue (مِلْتُنَّ → مِيلْتُنَّ : la voix ne peut plus lire « maltunna », et le
    juge garde la prise où elle s'entend brève) ; pour une lettre qui devrait être doublée, la lettre écrite deux fois
    (فَهِّمِي → فَهْهِمِي, même prononciation) ; pour un tanwin, son nūn écrit (أَبٌ → أَبُنْ) ; pour une voyelle longue dite brève, un
    trait qui l'étire (تَكَاسَلَ → تَكَاـسَلَ) ; pour un ج dit « g », l'alif du début écrit autrement (اِجْلِسْ →
    إِجْلِسْ), une autre ponctuation, la voyelle d'avant écrite longue, ou le mot dit en compagnie, entre deux silences : trois fois de suite, après « oui, »,
    avant « , Khâlid. » (alors un triplet : le texte, combien de morceaux on doit entendre, et lequel garder).
    """
    juste, r = sons(texte), []
    longue = {"\u064e": "ا", "\u064f": "و", "\u0650": "ي"}
    tanwin = {"\u064b": "\u064e", "\u064c": "\u064f", "\u064d": "\u0650"}
    for question, ou, _, _ in sorted(fautes, key=lambda f: f[3]):
        if " n° " not in ou:
            continue
        rang = int(ou.rsplit(" ", 1)[1])
        if question == "djim":
            autres = [x for x in ("إ" + texte[1:], "ٱ" + texte[1:]) if texte.startswith("اِ") and sons(x) == juste] + [texte.rstrip(".") + fin for fin in ("!", "،")]
            ensemble = [(f"{texte}، {texte}، {texte}.", 3, 2), (f"نَعَمْ، {texte}.", 2, 1), (f"{texte}، يَا خَالِدُ.", 2, 0)]
            r += [x for k, y in enumerate(autres) for x in (ensemble[k % 3], y)] if " " not in texte else autres
        for k, c in enumerate(texte):
            if question == "djim" and c in longue and rang and juste[rang - 1] in ("a", "i", "u"):
                essai = texte[:k + 1] + longue[c] + texte[k + 1:]
                if sons(essai) == juste[:rang - 1] + [juste[rang - 1] * 2] + juste[rang:]:
                    r.append(essai)
            elif question == "voyelle" and c in longue and juste[rang] in ("a", "i", "u"):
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


def morceau(wav: bytes, combien: int, rang: int) -> bytes | None:
    """Un mot dit en entier entre deux silences (le troisième de « اِجْلِسْ، اِجْلِسْ، اِجْلِسْ. ») ; None si l'on n'entend pas [combien] morceaux."""
    with wave.open(io.BytesIO(wav)) as w:
        hz, x = w.getframerate(), np.frombuffer(w.readframes(w.getnframes()), np.int16)
    e = niveaux(x.astype(np.float32), hz)
    fort = np.where(e > np.percentile(e, 98) - 32)[0]
    mots = np.split(fort, np.where(np.diff(fort) > 16)[0] + 1)  # une consonne qui se ferme se tait moins longtemps
    if len(mots) != combien or combien == 3 and min(len(m) for m in mots) < 0.6 * max(len(m) for m in mots):
        return None
    y = x[max(0, mots[rang][0] - 6) * hz // 100:(mots[rang][-1] + 14) * hz // 100].astype(np.float32)
    y[-hz // 33:] *= np.linspace(1, 0, len(y[-hz // 33:]))
    sortie = io.BytesIO()
    with wave.open(sortie, "wb") as w:
        w.setparams((1, 2, hz, 0, "NONE", ""))
        w.writeframes(y.astype(np.int16).tobytes())
    return sortie.getvalue()


def nettoye(j: dict) -> bool:
    return not j["fautes"]


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("liste", type=Path)
    p.add_argument("--prises", type=int, default=8)
    p.add_argument("--autres-voix", type=int, default=0, metavar="N", help="pour un mot seul encore mal dit, essaie N autres voix du même genre (3 prises chacune)")
    p.add_argument("--toujours", action="store_true", help="avec --autres-voix : les essaie aussi pour un simple doute")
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
        meilleur = juge.juger(ancien, e["text"], strict=True) if ancien else {"note": -999.0, "fautes": [("absent", "", "", 0)], "vrai": -99.0}
        depart, essai, n = meilleur, cible.with_suffix(".part"), 0
        simples = [e["text"], e["text"], e["text"] + ".", e["text"]]
        while n < a.prises and not (n and nettoye(meilleur)):
            autres = ruses(e["text"], meilleur["fautes"]) if n >= len(simples) else []
            texte = (autres or simples)[(n - len(simples)) % len(autres or simples)] if n >= len(simples) else simples[n]
            # La même demande redonne souvent la même lecture ; un pour cent de vitesse en plus ou en moins la change.
            rythme = f"{int(e['rate'].rstrip('%')) + (n + 1) // 2 * (1 if n % 2 else -1)}%"
            n += 1
            try:
                if isinstance(texte, tuple):
                    son = morceau(g.synthese(session, cle, compteur, {**e, "text": texte[0], "rate": rythme}, "wav"), *texte[1:])
                    if son is None:
                        continue
                    son = g.en_opus(son)
                else:
                    son = g.synthese(session, cle, compteur, {**e, "text": texte, "rate": rythme}, "webm")
                essai.write_bytes(son)
            except RuntimeError as erreur:
                if "trop d'échecs" not in str(erreur):
                    raise
                continue  # son très court que Google rend toujours vide : prise suivante
            j = juge.juger(essai, e["text"], strict=True)
            if j["note"] > meilleur["note"]:
                meilleur = j
                essai.replace(cible)
            else:
                essai.unlink()
        autre = None
        for voix in rechange(e["voice"])[:a.autres_voix] if a.toujours or " " not in e["text"].strip() else []:
            if autre or nettoye(meilleur) or not (a.toujours or a_refaire({**meilleur, "texte": e["text"]})):
                break
            for texte in (e["text"], e["text"] + ".", e["text"]):
                n += 1
                try:
                    essai.write_bytes(g.synthese(session, cle, compteur, {**e, "voice": voix, "text": texte}, "webm"))
                except RuntimeError as erreur:
                    if "trop d'échecs" not in str(erreur):
                        raise
                    continue
                j = Juge(ICI / "modele-tous.npz", voix).juger(essai, e["text"], strict=True)
                if nettoye(j):
                    meilleur, autre = j, voix
                    essai.replace(cible)
                    break
                essai.unlink()
        with verrou:
            fait[Path(e["file"]).stem] = {"texte": e["text"], "prises": n, "avant": depart, "apres": meilleur, "voix": autre or e["voice"]}
            if len(fait) % 25 == 0:
                a.rapport.write_text(json.dumps(fait, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
                print(f"  {len(fait)} faits", flush=True)

    try:
        with ThreadPoolExecutor(a.paralleles) as pool:
            list(pool.map(un, entrees))
    finally:
        a.rapport.write_text(json.dumps(fait, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    dite_par = json.loads(DITE_PAR.read_text(encoding="utf-8")) if DITE_PAR.exists() else {}
    for e in manifeste:
        n = Path(e["file"]).stem
        if n in fait and fait[n]["apres"] is not fait[n]["avant"] and fait[n].get("voix"):
            dite_par.pop(n, None)
            if fait[n]["voix"] != e["voice"]:
                dite_par[n] = fait[n]["voix"]
    if dite_par:
        DITE_PAR.write_text(json.dumps(dite_par, ensure_ascii=False, indent=0, sort_keys=True) + "\n", encoding="utf-8")
    restants = [x["texte"] for x in fait.values() if x["apres"]["fautes"]]
    print(f"{len(fait)} sons vus, {len(fait) - len(restants)} sans faute, {len(restants)} encore douteux : {restants[:60]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
