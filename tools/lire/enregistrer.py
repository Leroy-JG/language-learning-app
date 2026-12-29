#!/usr/bin/env python3
"""Fait lire à la voix de l'app le nom de chaque lettre, et des mots d'où découper les syllabes rares.

Le nom d'une lettre est un mot : on l'écrit en toutes lettres, comme en arabe (ب s'appelle بَاءْ : un bâ', un alif, une hamza), et la voix lit ce mot
(règle de l'utilisateur, 29 décembre). Aucun trucage ensuite, ni étiré, ni coupé dans un autre mot : seulement le silence ôté aux deux bouts, et la même
force pour tous.

    python3 tools/lire/enregistrer.py --sec        ce qui serait demandé, sans rien envoyer
    python3 tools/lire/enregistrer.py --demander   neuf lectures de chaque nom, plus ou moins lentes, dans tools/lire/voix/essais/ (il faut la clé de la voix)
    python3 tools/lire/enregistrer.py --demander --encore تثحخ     douze lectures de plus pour ces lettres, quand aucune des neuf ne convient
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
# Et quand aucune ne convient : sans point d'exclamation, qui fait souvent crier la voix.
ENCORE, FINS_CALMES = (30, 40, 50), ("", ".", "", ".")
ESSAIS = sons.PRISES / "essais"


def entree(texte: str, lenteur: str | None = None) -> dict:
    fournisseur, voix, vitesse, _ = sons.VOIX.split("|")
    return {"provider": fournisseur, "voice": voix, "rate": lenteur or vitesse, "text": texte}


def travaux(encore: str = "") -> list[tuple[Path, str, str | None]]:
    """Ce qui manque : (fichier, texte, lenteur) ; [encore] : seulement d'autres lectures de ces lettres."""
    if encore:
        noms = [(sons.cibles()["nom:" + l]["fichier"], NOMS[l]) for l in encore]
        return [x for f, nom in noms for v in ENCORE for i, fin in enumerate(FINS_CALMES, 4) if not (x := (ESSAIS / f"{f}.{v}.{i}.webm", nom + fin, f"-{v}%"))[0].exists()]
    out = [(sons.PRISES / f"{sons.empreinte(m)}.webm", m, None) for m in sons.PORTEURS]
    for l, nom in NOMS.items():
        f = sons.cibles()["nom:" + l]["fichier"]
        out += [(ESSAIS / f"{f}.{v}.{i}.webm", nom + fin, f"-{v}%") for v in LENTEURS for i, fin in enumerate(FINS, 1)]
    return [x for x in out if not x[0].exists()]


def demander(sec: bool, encore: str = "") -> int:
    a_faire = travaux(encore)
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


# ---------------------------------------------------------------- le choix

# Ce que doit durer la voyelle du nom, en secondes : longue, comme un maître qui fait réciter l'alphabet, sans traîner.
VOYELLE = {**dict.fromkeys("بتثحخرطظفهي", 0.42), **dict.fromkeys("جدذزسشصضقكلمنو", 0.46), **dict.fromkeys("عغ", 0.40)}


def niveau(x: np.ndarray) -> np.ndarray:
    """La force du son, en décibels, toutes les 5 ms."""
    return np.array([20 * np.log10(np.sqrt(np.mean(x[i : i + 240] ** 2)) + 1e-3) for i in range(0, len(x) - 240, 120)])


def sans_silence(x: np.ndarray) -> np.ndarray:
    """La lecture, sans le silence de ses deux bouts ; rien d'autre n'est touché."""
    n = niveau(x)
    entend = n > n.max() - 40
    debut = next(i for i in range(len(entend)) if entend[i : i + 12].mean() > 0.8)
    fin = np.where(n > n.max() - 38)[0][-1]
    y = x[max(0, debut * 120 - 900) : fin * 120 + 2400].astype(float).copy()
    y[:240] *= np.linspace(0, 1, 240)
    y[-900:] *= np.linspace(1, 0, 900)
    return y


def duree_voyelle(x: np.ndarray) -> float:
    """Le plus long morceau sonore, en secondes : la voyelle, et la consonne qui chante après elle (« noûn », « mîm »)."""
    n = niveau(x)
    fort = np.where(n > n.max() - 14)[0]
    return max(len(g) for g in np.split(fort, np.where(np.diff(fort) > 3)[0] + 1)) * 0.005


def lectures(lettre: str) -> list[Path]:
    return sorted(ESSAIS.glob(sons.cibles()["nom:" + lettre]["fichier"] + ".*.*.webm"))


def noter(lettre: str, brut: Path, sortie: Path) -> dict:
    """Une lecture, telle que l'app la jouera ([sortie]) : ce que le juge y entend, et la durée de sa voyelle."""
    y = sans_silence(sons.pcm(brut))
    propre = sortie.with_suffix(".brut.webm")
    sons.webm(y * min(1, 29000 / np.abs(y).max()), propre, "64k")
    sons.a_la_meme_force(propre, sortie)
    propre.unlink()
    q = sons._juge.juger(sortie, sons.ecrit_comme("nom:" + lettre))
    v = duree_voyelle(y)
    ecart = abs(np.log(v / VOYELLE[lettre])) if lettre in VOYELLE else 0.0
    return {"prise": brut.stem, "f": sortie, "fautes": q["fautes"], "note": q["note"], "voyelle": v, "total": len(y) / sons.HZ, "score": 10 * len(q["fautes"]) - q["note"] + 1.5 * ecart}


def garder() -> int:
    """La meilleure lecture de chaque nom : le juge n'y entend aucune faute, et sa voyelle est bien longue."""
    sons._pret()
    tmp, manque = Path(tempfile.mkdtemp()), 0
    for l, nom in NOMS.items():
        r = sorted((noter(l, p, tmp / p.name) for p in lectures(l)), key=lambda x: x["score"])
        if not r:
            continue
        m = r[0]
        print(nom, m["prise"], f"note {m['note']:.2f}, voyelle {m['voyelle'] * 1000:.0f} ms, {m['total']:.2f} s", [x[:3] for x in m["fautes"]] or "")
        manque += bool(m["fautes"])
        shutil.copyfile(m["f"], sons.PRISES / f"{sons.cibles()['nom:' + l]['fichier']}.webm")
    return 1 if manque else 0


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    p.add_argument("--encore", default="", metavar="LETTRES", help="avec --demander ou --sec : d'autres lectures de ces lettres")
    p.add_argument("--garder", action="store_true")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(a.sec, a.encore)
    if a.garder:
        return garder()
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
