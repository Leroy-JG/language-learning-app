#!/usr/bin/env python3
"""L'écriture phonétique (alphabet phonétique international) de l'arabe vocalisé : « baːʔ », « jawmusːabti »…

    python3 tools/lire/phonetique.py بَابٌ "يَوْمُ السَّبْتِ"

Elle s'affiche sous chaque lecture en lettres latines du cours « L'alphabet arabe » (docs/alphabet.md § 5) et ne s'écrit jamais à la main : elle
vient de `tools/ecoute/prononciation.py`, qui sait déjà ce que la voix doit dire (alif de liaison, lettres solaires, tanwīn…).
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ecoute"))
from prononciation import phones  # noqa: E402

# Les sons de `prononciation.py`, avec les symboles que les dictionnaires et Wikipédia emploient pour l'arabe littéraire.
API = {"?": "ʔ", "b": "b", "t": "t", "th": "θ", "j": "dʒ", "H": "ħ", "x": "x", "d": "d", "dh": "ð", "r": "r", "z": "z", "s": "s", "sh": "ʃ", "S": "sˤ", "D": "dˤ",
       "T": "tˤ", "Z": "ðˤ", "3": "ʕ", "gh": "ɣ", "f": "f", "q": "q", "k": "k", "l": "l", "m": "m", "n": "n", "h": "h", "w": "w", "y": "j",
       "a": "a", "i": "i", "u": "u", "aa": "aː", "ii": "iː", "uu": "uː"}
VOYELLES = {"a", "i", "u", "aa", "ii", "uu"}
SIGNES = "\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652\u0670"
# Une consonne seule, sans signe : le son qu'elle fait.
SEULES = {"ب": "b", "ن": "n", "ت": "t", "س": "s", "ل": "l", "م": "m", "د": "d", "و": "w", "ي": "j", "ر": "r",
         "\u25cc\u064e": "a", "\u25cc\u0650": "i", "\u25cc\u064f": "u",  # la voyelle seule, sur le cercle en pointillé
         "\u25cc\u064eا": "aː", "\u25cc\u064eى": "aː", "\u25cc\u0650ي": "iː", "\u25cc\u064fو": "uː"}

# Une syllabe en lettres latines, comme un Français l'écrirait. Un point dessous : une lettre que le français n'a pas, lourde ou de gorge (les mêmes signes que dans les cours).
LATIN = {"?": "", "b": "b", "t": "t", "th": "th", "j": "dj", "H": "ḥ", "x": "kh", "d": "d", "dh": "dh", "r": "r", "z": "z", "s": "s", "sh": "ch", "S": "ṣ", "D": "ḍ", "T": "ṭ", "Z": "ḍḥ", "3": "ʿ",
         "gh": "gh", "f": "f", "q": "q", "k": "k", "l": "l", "m": "m", "n": "n", "h": "h", "w": "w", "y": "y", "a": "a", "i": "i", "u": "ou", "aa": "ā", "ii": "ī", "uu": "oū"}
LATIN_SEULES = {"a": "a", "i": "i", "u": "ou", "aː": "ā", "iː": "ī", "uː": "oū"}


def _mot(sons: list[str]) -> str:
    out, i = [], 0
    while i < len(sons):
        s = sons[i]
        double = i + 1 < len(sons) and sons[i + 1] == s and s not in VOYELLES
        out.append(API[s] + ("ː" if double else ""))
        i += 2 if double else 1
    return "".join(out)


def phonetique(ar: str) -> str:
    """Ce qu'on entend quand on lit [ar], voyelle finale comprise. Un mot dont l'alif disparaît se colle au mot d'avant."""
    if ar in SEULES:
        return SEULES[ar]
    mots = [m for m in re.sub(r"[؟?.!،:]", "", ar).split(" ") if m]
    sons = [s for s in phones(ar) if s]
    if len(mots) != len(sons):
        raise ValueError(f"{ar} : {len(mots)} mots écrits, {len(sons)} dits")
    texte = ""
    for i, (mot, s) in enumerate(zip(mots, sons)):
        dit = _mot(s)
        if mot == "أَنَا" and i + 1 < len(mots):
            dit = "ʔana"  # le dernier alif de « je » ne s'entend qu'à la pause
        nu = "".join(c for c in mot if c not in SIGNES)
        colle = i > 0 and nu[0] in "اٱ"
        if nu in ("الله", "لله"):
            # Le « l » d'Allah est grave après « a » ou « ou », clair après « i ».
            avant = "a" if i == 0 and nu == "الله" else (texte[-1:] if texte[-1:] != "ː" else texte[-2:-1])
            if nu == "الله" and avant in "au":
                dit = dit.replace("lː", "lˤː")
        texte += dit if colle or not texte else " " + dit
    return texte


def latin(ar: str) -> str:
    """« kha », « ṣoū » ; « bane », « bine » et « boune », jamais « ban » ni « bin », qu'un Français lirait avec le nez. Pour une syllabe seulement."""
    if ar in SEULES and SEULES[ar] in LATIN_SEULES:
        return LATIN_SEULES[SEULES[ar]]
    (sons,) = [m for m in phones(ar) if m]
    return "".join(LATIN[s] for s in sons) + ("e" if len(sons) == 3 and sons[1] in "aiu" and sons[2] == "n" else "")


# Le nom des lettres et des signes, tel qu'on le dit seul : sans sa voyelle de cas.
NOMS = {"ba": "بَاءٌ", "alif": "أَلِفٌ", "lam": "لَامٌ", "nun": "نُونٌ", "mim": "مِيمٌ", "dal": "دَالٌ", "ta": "تَاءٌ", "waw": "وَاوٌ", "ya": "يَاءٌ", "ra": "رَاءٌ",
        "sin": "سِينٌ", "kaf": "كَافٌ", "fa": "فَاءٌ", "jim": "جِيمٌ", "ha": "هَاءٌ", "shin": "شِينٌ", "zay": "زَايٌ", "hha": "حَاءٌ", "ayn": "عَيْنٌ", "ghayn": "غَيْنٌ",
        "kha": "خَاءٌ", "qaf": "قَافٌ", "tha": "ثَاءٌ", "dhal": "ذَالٌ", "sad": "صَادٌ", "tta": "طَاءٌ", "dad": "ضَادٌ", "zza": "ظَاءٌ", "hamza": "هَمْزَةٌ",
        "tamarbuta": "تَاءٌ مَرْبُوطَةٌ", "maqsura": "أَلِفٌ مَقْصُورَةٌ", "lamalif": "لَامٌ أَلِفٌ",
        "fatha": "فَتْحَةٌ", "kasra": "كَسْرَةٌ", "damma": "ضَمَّةٌ", "soukoun": "سُكُونٌ", "chadda": "شَدَّةٌ", "tanwin": "تَنْوِينٌ", "fathatayn": "فَتْحَتَيْنِ", "kasratayn": "كَسْرَتَيْنِ",
        "dammatayn": "ضَمَّتَيْنِ", "harakat": "حَرَكَاتٌ", "madd": "مَدٌّ", "madda": "مَدَّةٌ", "khandjariyya": "أَلِفٌ خَنْجَرِيَّةٌ", "qamariyya": "لَامٌ قَمَرِيَّةٌ", "chamsiyya": "لَامٌ شَمْسِيَّةٌ",
        "wasl": "هَمْزَةُ الْوَصْلِ"}


def nom(id: str) -> str:
    """« baːʔ » : le nom dit seul, comme on récite l'alphabet : ni voyelle de cas, ni « t » de la tā' marboūṭa."""
    if id == "wasl":
        return phonetique(NOMS[id])[:-1]
    return " ".join(re.sub(r"tun$" if m.endswith("ةٌ") else r"un$|(?<=jn)i$", "", _mot(next(s for s in phones(m) if s))) for m in NOMS[id].split(" "))


if __name__ == "__main__":
    for a in sys.argv[1:]:
        print(a, f"[{nom(a) if a in NOMS else phonetique(a)}]")
