#!/usr/bin/env python3
"""Demande à la voix de l'app ce qu'aucun de ses mots ne contient : les noms des lettres, et des mots d'où découper les syllabes rares.

    python3 tools/lire/enregistrer.py --demander   plusieurs prises de chaque nom et les mots, dans tools/lire/voix/ (il faut la clé de la voix)
    python3 tools/lire/enregistrer.py --garder     écoute les prises (tools/ecoute), garde la meilleure de chaque nom, jette les autres
    python3 tools/lire/enregistrer.py --demander --reciter   les noms entiers (« bâ' », avec sa hamza), seuls et dans l'alphabet récité lentement, dans
                                                   tools/lire/voix/essais/
    python3 tools/lire/enregistrer.py --garder --reciter     coupe l'alphabet récité en 28 noms, garde les onze noms en « â' » les mieux dits
                                                   et met leur voyelle à la même longueur

Ensuite : `sons.py --chercher T`, puis `sons.py --ecrire T`, qui prennent aussi dans tools/lire/voix/ (jamais mis dans l'app tel quel).
La clé de Google n'est que dans l'environnement « language-learning-app » (docs/alphabet.md § 6) ; environ 2 000 caractères en tout,
comptés dans tools/google-caracteres.json comme les autres.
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

PRISES = 6
# Le nom dit comme l'app l'écrit : « bâ », « tâ » (comme au début des sourates), « djîm » ; un ou deux textes pour le demander.
NOMS = {
    "ا": "أَلِفْ|أَلِف", "ب": "بَا|بَا.", "ت": "تَا|تَا.", "ث": "ثَا|ثَا.", "ج": "جِيمْ|جِيم", "ح": "حَا|حَا.", "خ": "خَا|خَا.", "د": "دَالْ|دَال", "ذ": "ذَالْ|ذَال",
    "ر": "رَا|رَا.", "ز": "زَايْ|زَاي", "س": "سِينْ|سِين", "ش": "شِينْ|شِين", "ص": "صَادْ|صَاد", "ض": "ضَادْ|ضَاد", "ط": "طَا|طَا.", "ظ": "ظَا|ظَا.", "ع": "عَيْنْ|عَيْن",
    "غ": "غَيْنْ|غَيْن", "ف": "فَا|فَا.", "ق": "قَافْ|قَاف", "ك": "كَافْ|كَاف", "ل": "لَامْ|لَام", "م": "مِيمْ|مِيم", "ن": "نُونْ|نُون", "ه": "هَا|هَا.", "و": "وَاوْ|وَاو",
    "ي": "يَا|يَا.", "ء": "هَمْزَةْ|هَمْزَة", "ة": "تَا مَرْبُوطَة|تَاءْ مَرْبُوطَةْ", "ى": "أَلِفْ مَقْصُورَة|أَلِف مَقْصُورَةْ", "لا": "لَامْ أَلِفْ|لَام أَلِف",
}


def entree(texte: str, lenteur: str | None = None) -> dict:
    fournisseur, voix, vitesse, _ = sons.VOIX.split("|")
    return {"provider": fournisseur, "voice": voix, "rate": lenteur or vitesse, "text": texte}


# Les noms tels qu'on récite l'alphabet : « bâ' », long, la gorge qui se ferme à la fin (demande de l'utilisateur, 28 décembre).
RECITES = ("ا أَلِفْ|ب بَاءْ|ت تَاءْ|ث ثَاءْ|ج جِيمْ|ح حَاءْ|خ خَاءْ|د دَالْ|ذ ذَالْ|ر رَاءْ|ز زَايْ|س سِينْ|ش شِينْ|ص صَادْ|ض ضَادْ|ط طَاءْ|ظ ظَاءْ|ع عَيْنْ|غ غَيْنْ|ف فَاءْ|ق قَافْ|ك كَافْ|ل لَامْ|م مِيمْ|"
           "ن نُونْ|ه هَاءْ|و وَاوْ|ي يَاءْ")
OUVERTS = "بتثحخرطظفهي"


def recitation() -> list[tuple[Path, str, str]]:
    """(fichier, texte, vitesse) : l'alphabet entier, six fois ; les onze noms en « â' », seuls."""
    noms = [x.split(" ") for x in RECITES.split("|")]
    essais = sons.PRISES / "essais"
    out = [(essais / f"alphabet.{v}.{i}.webm", s.join(n for _, n in noms) + ".", f"-{v}%") for v in (15, 30) for i, s in enumerate((". ", "، ", ".\n"), 1)]
    for l, n in noms:
        if l in OUVERTS:
            nom = sons.cibles()["nom:" + l]["fichier"]
            textes = [(n, 10), (n + ".", 25), (n[:-1] + "\u064c", 10), (n[:-1] + "\u064c", 25), (n, 25), (n + "!", 25)]
            out += [(essais / f"{nom}.{i}.webm", t, f"-{v}%") for i, (t, v) in enumerate(textes, 1)]
    return [x for x in out if not x[0].exists()]


def travaux() -> list[tuple[Path, str]]:
    """Ce qui manque encore : (fichier, texte)."""
    out = [(sons.PRISES / f"{sons.empreinte(m)}.webm", m) for m in sons.PORTEURS]
    for l, textes in NOMS.items():
        nom = sons.cibles()["nom:" + l]["fichier"]
        if not (sons.PRISES / f"{nom}.webm").exists():
            t = textes.split("|")
            out += [(sons.PRISES / f"{nom}.{i + 1}.webm", t[i % len(t)]) for i in range(PRISES)]
    return [x for x in out if not x[0].exists()]


def demander(sec: bool, reciter: bool = False) -> int:
    a_faire = recitation() if reciter else [(f, t, None) for f, t in travaux()]
    print(len(a_faire), "enregistrements à demander,", sum(len(x[1]) for x in a_faire), "caractères")
    if sec:
        return 0
    import requests
    from generate_audio import Compteur, synthese

    (sons.PRISES / "essais" if reciter else sons.PRISES).mkdir(parents=True, exist_ok=True)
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


def depart(prise: Path) -> float:
    """Quand la voix commence vraiment, en secondes : certaines prises s'ouvrent sur une demi-seconde de souffle."""
    y = sons.pcm(prise)
    bloc = int(0.02 * sons.HZ)
    niveau = np.sqrt(np.convolve(y**2, np.ones(bloc) / bloc, "same"))
    return float(np.argmax(niveau > 0.05 * niveau.max())) / sons.HZ


def garder() -> int:
    """La prise que le juge entend le mieux, et qui part tout de suite."""
    sons._pret()
    manque, finies = 0, Path(tempfile.mkdtemp())
    for l in NOMS:
        cle = "nom:" + l
        nom = sons.cibles()[cle]["fichier"]
        prises = sorted(sons.PRISES.glob(f"{nom}.[0-9]*.webm"))
        if not prises:
            continue
        notes = []
        for brut in prises:
            p = finies / brut.name  # jugée telle que l'app la jouera
            try:
                sons.a_la_meme_force(brut, p)
                q = sons._juge.juger(p, sons.ecrit_comme(cle))
            except Exception as e:  # noqa: BLE001 : une prise illisible ne compte pas
                print("  ", p.name, e)
                continue
            notes.append((sum(1 for f in q["fautes"] if f[3] < 0.2), -q["note"], depart(p), p, q))
        if not notes:
            manque += 1
            continue
        # Partir 0,1 s après la plus prompte des prises coûte 0,3 ; 0,06 s ne s'entend pas.
        prompte = min(n[2] for n in notes)
        notes.sort(key=lambda n: (n[0], n[1] + 3 * max(0.0, n[2] - prompte - 0.06)))
        fautes, note, debut, p, q = notes[0]
        print(cle, p.name, "note", round(-note, 2), f"voix à {debut:.2f} s", "fautes", q["fautes"], "| autres", [(round(-n[1], 2), round(n[2], 2)) for n in notes[1:]])
        if fautes:
            print("   aucune prise nette : on garde la découpe d'un mot")
        else:
            shutil.copyfile(p, sons.PRISES / f"{nom}.webm")
        for brut in prises:
            brut.unlink()
    return 1 if manque else 0


# ---------------------------------------------------------------- l'alphabet récité

VOYELLE = 0.36  # secondes : le « â » d'un nom récité ; un mot ordinaire en a la moitié


def _niveau(x: np.ndarray) -> np.ndarray:
    """Le niveau, en décibels, toutes les 5 ms."""
    return np.array([20 * np.log10(np.sqrt(np.mean(x[i : i + 240] ** 2)) + 1e-3) for i in range(0, len(x) - 240, 120)])


def _noms_recites(prise: Path) -> list[np.ndarray]:
    """Les 28 noms d'une récitation, coupés aux silences ; vide si l'on n'en trouve pas exactement 28."""
    x = sons.pcm(prise)
    n = _niveau(x)
    parle = np.where(n > np.percentile(n, 97) - 38)[0]
    for trou in (20, 28, 36, 44, 52):  # en pas de 5 ms : la fin nette d'un nom laisse un petit silence avant son relâchement
        m = [g for g in np.split(parle, np.where(np.diff(parle) > trou)[0] + 1) if len(g) > 12]
        if len(m) == 28:
            return [x[max(0, g[0] * 120 - 960) : g[-1] * 120 + 1680] for g in m]
    return []


def _allonger(x: np.ndarray, duree: float) -> np.ndarray:
    """La voyelle étirée jusqu'à [duree], sans changer sa hauteur ni toucher à ses deux bouts."""
    import parselmouth
    from parselmouth.praat import call

    n = _niveau(x)
    fort = np.where(n > n.max() - 14)[0]
    v = max(np.split(fort, np.where(np.diff(fort) > 3)[0] + 1), key=len)
    a, b = v[0] * 0.005 + 0.05, v[-1] * 0.005 - 0.045
    k = min(duree / (b - a + 0.1), 1.55)
    if k < 1.06:
        return x
    son = parselmouth.Sound(x / 32768, sons.HZ)
    manip, etire = call(son, "To Manipulation", 0.01, 65, 320), call("Create DurationTier", "d", 0, son.duration)
    for t, f in ((max(0, a - 0.012), 1), (a, 1 + (k - 1) * (b - a + 0.1) / (b - a)), (b, 1 + (k - 1) * (b - a + 0.1) / (b - a)), (min(son.duration, b + 0.012), 1)):
        call(etire, "Add point", t, f)
    call([etire, manip], "Replace duration tier")
    return call(manip, "Get resynthesis (overlap-add)").values[0] * 32768


def garder_recitation() -> int:
    sons._pret()
    noms, tmp, manque = dict(x.split(" ") for x in RECITES.split("|")), Path(tempfile.mkdtemp()), 0
    coupes = {p.stem: _noms_recites(p) for p in sorted((sons.PRISES / "essais").glob("alphabet.*.webm"), reverse=True)}
    for l in OUVERTS:
        fichier = sons.cibles()["nom:" + l]["fichier"]
        i, notes = list(noms).index(l), []
        for nom, y in [(p, c[i]) for p, c in coupes.items() if c] + [(p.stem, sons.pcm(p)) for p in sorted((sons.PRISES / "essais").glob(f"{fichier}.*.webm"))]:
            y = _allonger(y, VOYELLE)
            brut, p = tmp / "brut.webm", tmp / f"{fichier}.{nom}.webm"
            sons.webm(y * min(1, 29000 / np.abs(y).max()), brut, "64k")
            sons.a_la_meme_force(brut, p)
            q = sons._juge.juger(p, noms[l][:-1])
            # À qualité égale, un nom de l'alphabet récité : tous ont alors le même ton.
            notes.append((len(q["fautes"]), -q["note"] + (0 if nom.startswith("alphabet") else 0.4), nom, p))
        fautes, note, nom, p = min(notes)
        print("nom:" + l, nom, "note", round(-note, 2), "" if not fautes else "PAS NET")
        manque += bool(fautes)
        shutil.copyfile(p, sons.PRISES / f"{fichier}.webm")
    return 1 if manque else 0


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    p.add_argument("--garder", action="store_true")
    p.add_argument("--reciter", action="store_true", help="les noms entiers, avec --demander ou --sec")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(a.sec, a.reciter)
    if a.garder:
        return garder_recitation() if a.reciter else garder()
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
