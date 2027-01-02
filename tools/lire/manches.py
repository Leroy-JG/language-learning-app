"""Les manches de 60 secondes de « L'alphabet arabe » (demande de l'utilisateur, 31 décembre ; docs/alphabet.md § 4).

Vingt questions, soixante secondes, trois jeux :
- « lettre » : on entend une lettre (ou une syllabe), on touche celle qui s'écrit ainsi ;
- « son » : on voit une lettre (ou une syllabe), on touche son son, écrit aussi en lettres latines ;
- « mot » : on entend une syllabe ou un mot court, on touche son écriture, parmi des voisins qui n'en diffèrent que par une ou deux lettres.

Les deux premiers se composent ici : les lettres qu'on vient d'apprendre deux fois, puis celles qu'on a le moins demandées, chacune sous une autre de ses formes. Les mots sont choisis
un par un (`MOTS`). Dans l'app, l'ordre des questions, les trois autres réponses (tirées parmi celles d'ici) et leur place changent à chaque partie. Contrôlé ici : jamais deux réponses de
même son, rien qu'on n'ait déjà vu, tout ce qui se joue est enregistré ; et par `validateContent`.
"""
from collections import Counter

from atelier import PAR_ID, nfc
from besoins import _unites, besoins
from phonetique import latin, phonetique

QUESTIONS, SECONDES = 20, 60

# Où vient chaque manche : après cette leçon. Rien avant le chapitre 3 (trop peu de lettres) ; des mots dès la fin du chapitre 4 ; de plus en plus vers la fin.
PLAN = [
    ("c03.l03", "lettre"), ("c03.l06", "son"),
    ("c04.l03", "lettre"), ("c04.l05", "son"), ("c04.l06", "mot"),
    ("c05.l03", "son"), ("c05.l05", "lettre"), ("c05.l06", "mot"),
    ("c06.l03", "lettre"), ("c06.l05", "son"), ("c06.l06", "mot"),
    ("c07.l04", "son"), ("c07.l06", "lettre"), ("c07.l08", "mot"),
    ("c08.l03", "lettre"), ("c08.l05", "son"), ("c08.l06", "lettre"), ("c08.l07", "mot"),
    ("c09.l02", "lettre"), ("c09.l04", "son"), ("c09.l05", "lettre"), ("c09.l06", "mot"),
    ("c10.l01", "lettre"), ("c10.l02", "lettre"), ("c10.l03", "son"), ("c10.l04", "mot"), ("c10.l05", "son"),
]
JEUX = {"lettre": "letter", "son": "sound", "mot": "word"}  # leur nom dans le contenu
# Des espaces insécables : trop long pour sa ligne, le titre se coupe après « 60 secondes : ».
TITRES = {jeu: "60 secondes :".replace(" ", "\u00a0") + " " + nom.replace(" ", "\u00a0") for jeu, nom in (("lettre", "la bonne lettre"), ("son", "le bon son"), ("mot", "le bon mot"))}

# Combien de syllabes (voyelles, voyelles longues, tanwīn) parmi les vingt questions ; les autres portent sur les lettres. Au chapitre 9, qui en apprend deux, davantage.
SYLLABES = {"c09.l04": 11, "c09.l05": 9, "c10.l03": 3}

# Un point ou un petit signe dans les lettres latines : expliqué une fois, sur la page qui ouvre la manche où il arrive.
LEGENDES = {
    "c06.l05": (None, [("حَ", "la gorge serrée"), ("عَ", "serrée, avec la voix")]),
    "c08.l05": ("Les quatre lettres lourdes portent un point dessous.", [("صَ", None), ("طَ", None), ("ضَ", None), ("ظَ", None)]),
}

# ---------------------------------------------------------------- les mots
# « mot : voisin voisin voisin voisin ». Un voisin est un autre mot, ou presque un mot : ici on ne fait que lire. Il ne diffère que d'une ou deux lettres, ou d'un signe.
MOTS = {
    "c04": """
        بَا : بَ بِي بُو نَا تَا
        نُو : نُ نِي نَا تُو لُو
        سِي : سِ سَا سُو رِي تِي
        كُ : كَ كِ كُو فُ لُ
        جَا : جَ جِي جُو دَا رَا
        بَابٌ : نَابٌ بَالٌ تَابَ بَابَ
        جَارٌ : دَارٌ نَارٌ جَرَّ تَاجِرٌ
        دَارٌ : جَارٌ نَارٌ دَوْرٌ دَارَ
        كَلْبٌ : كِلَابٌ كَبْلٌ كَلِمٌ كُلٌّ
        جَمَلٌ : جَبَلٌ جَمِيلٌ جُمَلٌ جَدَلٌ
        جَبَلٌ : جَمَلٌ جَدَلٌ جَلَبَ بَلَدٌ
        سَفَرٌ : نَفَرٌ سَمَرٌ سَفِيرٌ سُفُنٌ
        تِينٌ : دِينٌ لِينٌ بَيْنَ سِينٌ
        بَيْتٌ : بِنْتٌ بَيْنَ نَبْتٌ بَاتَ
        يَوْمٌ : نَوْمٌ لَوْمٌ يَمٌّ لَوْنٌ
        كَسَّرَ : كَسَرَ كَبَّرَ كَرَّرَ كُسِرَ
        كَتَبَ : كَاتَبَ كُتِبَ كَتَمَ كُتُبٌ
        وَلَدٌ : بَلَدٌ وَالِدٌ وَلَدَ وَرْدٌ
        سُلَّمٌ : سَلَّمَ سِلْمٌ سُكَّرٌ سَلَامٌ
        فِيلٌ : مِيلٌ فُولٌ نِيلٌ فِي
    """,
    "c05": """
        أُ : أَ إِ هُ بُ لُ
        آ : أَ إِ هَا لَا
        هُو : هُ هِي هَا نُو
        هِ : هَ هُ هِي إِ
        أَبٌ : أَبَدٌ أَدَبٌ أَبَى أُمٌّ
        أُمٌّ : أُمَّةٌ أَمْ أَمَلٌ هَمٌّ
        مَاءٌ : مَا مَالٌ سَمَاءٌ مَاتَ
        هُوَ : هِيَ هُمْ هَوَى هُنَا
        هِيَ : هُوَ هَيَّا هُنَّ هَاتِ
        سَمَكَةٌ : سَمَكٌ مَلِكَةٌ بَرَكَةٌ سِكَّةٌ
        سَنَةٌ : سِنَةٌ سُنَّةٌ جَنَّةٌ سَنَدٌ
        إِلَى : إِلَّا بَلَى أَلَا أَبَى
        مَتَى : مَاتَ أَتَى مَدَى مَنْ
        أَنْتَ : أَنْتِ أَنَا بِنْتٌ أَنْتُمْ
        رَأْسٌ : كَأْسٌ فَأْسٌ رَأَى بَأْسٌ
        نَهْرٌ : نَسْرٌ نَارٌ نَهَرَ مَهْرٌ
        هَوَاءٌ : دَوَاءٌ هَوَى سَوَاءٌ هِوَايَةٌ
        أَكَلَ : أَكْلٌ أُكِلَ كُلْ أَمَلٌ
        أَيْنَ : بَيْنَ أَنْ أَنَا إِنَّ
        سُؤَالٌ : سَأَلَ سَالَ سَائِلٌ سِلَالٌ
    """,
    "c06": """
        حَا : هَا عَا جَا حِي
        عُ : أُ حُ عُو هُ
        شِي : سِي شِ شَا جِي
        زَ : رَ سَ زُ زَا
        شَمْسٌ : شَمْعٌ شَمَّ سَمْعٌ شَعْبٌ
        عَيْنٌ : عَوْنٌ أَيْنَ حِينٌ عَيْبٌ
        بَحْرٌ : حِبْرٌ حَرْبٌ سِحْرٌ نَهْرٌ
        حِمَارٌ : حِوَارٌ جِدَارٌ أَحْمَرُ حَارٌّ
        زَهْرَةٌ : زَهْرٌ شُهْرَةٌ زِيَارَةٌ جَهْرَةٌ
        سَاعَةٌ : سَاحَةٌ سَعَةٌ سَادَةٌ شَاعَ
        شَعْرٌ : شِعْرٌ سِعْرٌ شَهْرٌ شَرٌّ
        شَهْرٌ : شَعْرٌ نَهْرٌ زَهْرٌ شُهْرَةٌ
        عَمَلٌ : أَمَلٌ جَمَلٌ حَمَلٌ عَمِلَ
        حَالٌ : حَلٌّ حَوْلَ مَالٌ حَبْلٌ
        زَيْتٌ : زَيْدٌ بَيْتٌ زَوْجٌ زَيْتُونٌ
        رَجَعَ : رَكَعَ رَاجَعَ جَمَعَ رَجَحَ
        سَمِعَ : سَمَحَ جَمَعَ سَمْعٌ سَمَاءٌ
        فَتَحَ : فُتِحَ فَرِحَ مَدَحَ فَاتِحٌ
        عَدَدٌ : أَحَدٌ عَدَّ عِيدٌ عَدَمٌ
        حُبٌّ : حَبٌّ حَجٌّ حُرٌّ أَحَبَّ
    """,
    "c07": """
        قُو : كُو قُ قَا فُو
        خَا : غَا حَا جَا خِي
        ذِ : زِ دِ ذَ ذِي
        ثَ : سَ تَ فَ ثِ
        قَلْبٌ : كَلْبٌ قَبْلَ غَلَبَ قَلَبَ
        قَلَمٌ : عَلَمٌ قَدَمٌ أَلَمٌ قَسَمٌ
        قَمَرٌ : ثَمَرٌ قَدَرٌ سَمَرٌ عُمَرُ
        خُبْزٌ : خَبَرٌ حِبْرٌ خَبَزَ جُبْنٌ
        ثَوْبٌ : ثَوْرٌ ثَوَابٌ تَوْبَةٌ ثُقْبٌ
        هٰذَا : هٰذِهِ كَذَا هَدَى إِذَا
        ذٰلِكَ : تِلْكَ كَذٰلِكَ لِذٰلِكَ مَالِكٌ
        غُرْفَةٌ : غُرَفٌ غُرْبَةٌ حِرْفَةٌ فُرْقَةٌ
        أَخٌ : أُخْتٌ أَخَذَ أَبٌ أَخِي
        خَرَجَ : حَرَجٌ جَرَحَ خَارِجٌ دَرَجٌ
        غَابَةٌ : غَايَةٌ رَايَةٌ غَابَ غَائِبٌ
        ذَهَبَ : ذَهَبٌ ذَهَابٌ وَهَبَ لَهَبٌ
        غَسَلَ : عَسَلٌ غُسْلٌ غَزَلَ كَسَلٌ
        خَلْفَ : خَلَقَ خِلَافٌ حَلَفَ خَافَ
        نَخْلٌ : نَحْلٌ نَخْلَةٌ نَمْلٌ نَجْلٌ
        ثَمَنٌ : ثَمَرٌ ثَمِينٌ زَمَنٌ سَمْنٌ
    """,
    "c08": """
        صَا : سَا صَ ضَا صُو
        طُ : تُ طَ طُو كُ
        ضِي : دِي ضِ ضَا صِي
        ظَا : ذَا طَا ظَ زَا
        طِينٌ : تِينٌ دِينٌ طَيْرٌ طِيبٌ
        ضَيْفٌ : سَيْفٌ صَيْفٌ طَيْفٌ ضَعِيفٌ
        صُورَةٌ : سُورَةٌ ثَوْرَةٌ صُوَرٌ ضَرُورَةٌ
        طَالِبٌ : طَلَبٌ طَبِيبٌ كَاتِبٌ صَاحِبٌ
        قَمِيصٌ : خَمِيسٌ قَدِيمٌ قَصِيرٌ قِصَصٌ
        ظَهْرٌ : ظُهْرٌ زَهْرٌ شَهْرٌ طُهْرٌ
        أَرْضٌ : عَرْضٌ مَرَضٌ أَرُزٌّ غَرَضٌ
        بَيْضَةٌ : بَيْضٌ رَوْضَةٌ بَيْضَاءُ بَعُوضَةٌ
        بَطَّةٌ : بَطٌّ قِطَّةٌ خُطَّةٌ بِطَاقَةٌ
        نَظَرَ : نَصَرَ نَشَرَ نَذَرَ نَظَرٌ
        خَطٌّ : حَظٌّ قِطٌّ خَدٌّ خَاطَ
        وَضَعَ : وَعَدَ وَدَّعَ وَسِعَ وَضْعٌ
        صَبَرَ : صَبْرٌ صَبَغَ صَدَرَ سَبَرَ
        صَعْبٌ : شَعْبٌ كَعْبٌ صَعِدَ صَاحِبٌ
        صَوْتٌ : صَمْتٌ سَوْطٌ مَوْتٌ صَيْدٌ
        قِطٌّ : خَطٌّ قَطُّ بَطٌّ قِسْطٌ
    """,
    "c09": """
        بًا : بَا بٌ بٍ بَ
        مٍ : مِ مِي مٌ مًا
        لٌ : لُ لُو لٍ لًا
        رًا : رَا رٌ رٍ رَ
        الْقَمَرُ : الْقَلَمُ الثَّمَرُ الْقَدَرُ قَمَرٌ
        الْبَيْتُ : الْبِنْتُ بَيْتٌ النَّبْتُ الزَّيْتُ
        السَّلَامُ : الْكَلَامُ السُّلَّمُ سَلَامٌ الظَّلَامُ
        الطَّالِبُ : الْكَاتِبُ الطَّلَبُ الطَّبِيبُ طَالِبٌ
        اللَّيْلُ : الْخَيْلُ النِّيلُ السَّيْلُ لَيْلٌ
        السَّنَةُ : السُّنَّةُ الْجَنَّةُ سَنَةٌ السَّنَدُ
        الْيَوْمَ : النَّوْمَ الْقَوْمَ الْيَمَنُ اللَّوْمَ
        الْخَبَرُ : الْحِبْرُ الْخُبْزُ الْخَيْرُ خَبَرٌ
        الصَّيْفُ : الضَّيْفُ السَّيْفُ الصَّفُّ صَيْفٌ
        الدَّرْسَ : الدَّرْسُ الدَّارَ الْجَرَسَ الدُّرُوسَ
        شُكْرًا : شَكَرَ شُكْرٌ سُكَّرًا ذِكْرًا
        غَدًا : غَدٌ أَبَدًا عَدَا غَدَاءً
        يَوْمًا : يَوْمٌ نَوْمًا قَوْمًا يَوْمٍ
        كِتَابٍ : كِتَابٌ كِتَابًا كَاتِبٍ كُتُبٍ
        عِلْمًا : عِلْمٌ عَلَمًا حِلْمًا عَمَلًا
        أَهْلًا : سَهْلًا أَهْلٌ أَمَلًا جَهْلًا
    """,
    "c10": """
        مَدْرَسَةٌ : مُدَرِّسَةٌ دِرَاسَةٌ مَدْرَسِيٌّ مَدْرَسَةٍ
        سَأَلَ : سَالَ سُئِلَ سَائِلٌ سُؤَالٌ
        قَرَأَ : قَرَعَ قَرَّرَ قَرُبَ قُرِئَ
        مَطْبَخٌ : طَبَخَ مَطَابِخُ مَطَرٌ طَبَّاخٌ
        حِصَانٌ : حِسَابٌ حَصَادٌ حِصَارٌ لِسَانٌ
        صَغِيرٌ : سَفِيرٌ قَصِيرٌ عَصِيرٌ صِغَارٌ
        مَفْتُوحٌ : مِفْتَاحٌ مَفْتُوحَةٌ مَمْدُوحٌ مَفْرُوشٌ
        قِصَّةٌ : حِصَّةٌ فِضَّةٌ قِطَّةٌ قِصَصٌ
        أَبْيَضُ : أَعْرَضُ بَيْضٌ أَبْعَدُ أَيْضًا
        يَكْتُبُ : يَكْتُمُ يُكْتَبُ نَكْتُبُ كُتُبٌ
        كَتَبْتُ : كَتَبْتَ كَتَبْتِ كَتَبَتْ كُتِبَتْ
        ذَهَبُوا : ذَهَبَا ذَهَبْنَا ذَهَبَتْ وَهَبُوا
        سَيَّارَةٌ : طَيَّارَةٌ زِيَارَةٌ سِتَارَةٌ سَيَّارٌ
        حَقِيبَةٌ : حَدِيقَةٌ حَقِيقَةٌ حَبِيبَةٌ طَبِيبَةٌ
        دَقِيقَةٌ : حَدِيقَةٌ دَقِيقٌ صَدِيقَةٌ طَرِيقَةٌ
        مِلْحٌ : لَحْمٌ حُلْمٌ مَلَّاحٌ حَمَلَ
        نَافِذَةٌ : نَافِعَةٌ نَائِمَةٌ نَافِلَةٌ نَوَافِذُ
        شَجَرَةٌ : شَجَرٌ حُجْرَةٌ سَجْدَةٌ شَجَاعَةٌ
        طَوِيلٌ : طَبْلٌ طَرِيقٌ قَلِيلٌ طُولٌ
        مُسْلِمٌ : سَلِيمٌ مُعَلِّمٌ سَالِمٌ مُسْلِمَةٌ
    """,
}

# ---------------------------------------------------------------- les lettres et les syllabes

CERCLE, A, I, U = "\u25cc", "\u064e", "\u0650", "\u064f"
# Ce que dit chaque lettre, à tour de rôle. `و` et `ي` ont deux sons : la lettre, et la voyelle longue.
SONS_DE = {"alif": [CERCLE + A + "ا"], "maqsura": [CERCLE + A + "ى"], "tamarbuta": ["ةٌ"], "lamalif": ["لَا"], "waw": ["وَ", CERCLE + U + "و", "وِ", CERCLE + U + "و", "وُ"], "ya": ["يَ", CERCLE + I + "ي", "يُ", CERCLE + I + "ي"]}
SONS_VUS = SONS_DE | {"waw": ["وَ", CERCLE + U + "و"], "ya": ["يَ", CERCLE + I + "ي"]}
# La hamza trompe par ce qui la porte : `ؤ` ressemble à `و`, `ئـ` à `يـ`.
SOSIES_DE_LA_HAMZA = {"seule": "ayn hha ha", "alif_haut": "ayn lam ha hha", "alif_bas": "lam ayn ha ra", "madda": "lam ayn ha", "waw": "waw qaf fa ayn", "ya": "ya nun ba ayn"}
HAMZA = {"seule": "أَ", "alif_haut": "أَ", "alif_bas": "إِ", "madda": "آ", "waw": "أَ", "ya": "إِ"}
# Jamais opposées : on pourrait répondre l'une pour l'autre. `ا` et `ى` se disent pareil, `ة` se dit comme `ت`, `أ` et `لا` contiennent un `ا`, `ى` s'écrit parfois pour `ي`.
JAMAIS_AVEC = {"alif": "maqsura hamza lamalif", "maqsura": "alif hamza lamalif", "hamza": "alif maqsura lamalif", "lam": "lamalif", "lamalif": "lam alif", "ta": "tamarbuta", "tamarbuta": "ta", "ha": "tamarbuta",
               "ya": "maqsura hamza", "waw": "hamza"}
SIGNES = {"fatha": A, "kasra": I, "damma": U, "a_long": A + "ا", "i_long": I + "ي", "ou_long": U + "و", "tanwin_oun": "\u064c", "tanwin_an": "\u064bا", "tanwin_in": "\u064d"}
# Les plus trompeurs d'abord : la même voyelle, plus longue, plus courte, ou suivie d'un « n ».
VOISINS = {"fatha": "a_long tanwin_an damma kasra tanwin_oun", "kasra": "i_long tanwin_in fatha damma tanwin_oun", "damma": "ou_long tanwin_oun fatha kasra a_long", "a_long": "fatha tanwin_an i_long ou_long tanwin_oun",
           "i_long": "kasra tanwin_in a_long ou_long tanwin_oun", "ou_long": "damma tanwin_oun a_long i_long fatha", "tanwin_oun": "damma ou_long tanwin_an tanwin_in fatha", "tanwin_an": "a_long fatha tanwin_oun tanwin_in",
           "tanwin_in": "kasra i_long tanwin_an tanwin_oun"}
PORTENT = "بتثجحخدذرزسشصضطظعغفقكلمنه"
PLACES = ["milieu", "debut", "fin", "seule"]


class Etat:
    """Ce qu'on a déjà demandé, pour revenir d'abord sur ce qui l'a été le moins."""

    def __init__(self) -> None:
        self.lettres, self.formes, self.signes, self.porteurs, self.jeux, self.derniere, self.rang, self.tour = Counter(), Counter(), Counter(), Counter(), Counter(), {}, 0, 0


def _formes(id: str, vues: dict[str, list[str]]) -> dict[str, str]:
    return {f["id"]: f["show"] for f in PAR_ID[id]["forms"] if f["id"] in vues[id]}


def _comme(id: str, place: str, vues: dict[str, list[str]]) -> str | None:
    """La lettre [id] à cette place : une orpheline du début s'écrit comme seule, celle du milieu comme à la fin."""
    f = _formes(id, vues)
    if id == "hamza":
        return f.get("seule") if place == "seule" else f.get("alif_haut")
    ordre = {"debut": ["debut", "seule"], "milieu": ["milieu", "fin"], "fin": ["fin"], "seule": ["seule"]}[place]
    if id in ("tamarbuta", "maqsura") and place == "debut":
        return None
    return next((f[p] for p in ordre if p in f), None)


def _semblables(id: str, place: str, vues: dict[str, list[str]], tour: int) -> list[str]:
    """Les lettres déjà vues qui lui ressemblent, par le son puis par le dessin tour à tour ; ensuite les autres, jamais les mêmes d'une question à l'autre."""
    l, bannies = PAR_ID[id], {id, *JAMAIS_AVEC.get(id, "").split()}
    pres, dessin = l.get("near", []), l.get("look", [])
    ordre = SOSIES_DE_LA_HAMZA[place].split() if id == "hamza" else [x for paire in zip(pres + [None] * len(dessin), dessin + [None] * len(pres)) for x in paire if x]
    reste = [x for x in vues if x not in ("lamalif", "tamarbuta", "maqsura", "alif")]
    k = tour * 7 % len(reste)
    return [x for x in dict.fromkeys(ordre + reste[k:] + reste[:k]) if x in vues and x not in bannies]


def _lettres(n: int, jeu: str, vues: dict[str, list[str]], neuves: list[str], etat: Etat) -> list[str]:
    """[n] lettres : les nouvelles deux fois, puis les moins demandées dans ce jeu, et parmi elles celles qu'on n'a pas revues depuis le plus longtemps."""
    neuves = [x for x in neuves if x in vues]
    out = neuves * (2 if len(neuves) * 2 <= n // 2 + 2 else 1)
    reste = sorted((x for x in vues if x not in out), key=lambda x: (etat.jeux[x, jeu], etat.lettres[x], etat.derniere.get(x, -1), list(vues).index(x)))
    while len(out) < n:
        out += reste[: n - len(out)] or neuves[: n - len(out)]
    return out[:n]


def _question_lettre(jeu: str, id: str, vues: dict[str, list[str]], etat: Etat, enregistre) -> dict:
    formes = _formes(id, vues)
    place = min(formes, key=lambda f: (etat.formes[id, f], PLACES.index(f) if f in PLACES else 0))
    k = etat.lettres[id]
    etat.formes[id, place] += 1
    etat.lettres[id] += 1
    etat.jeux[id, jeu] += 1
    etat.derniere[id] = etat.rang
    etat.tour += 1
    ou = place if place in PLACES else "debut" if place == "ya" else "seule"
    semblables = _semblables(id, place, vues, etat.tour)
    if jeu == "lettre":
        sons = [HAMZA[place]] if id == "hamza" else SONS_DE.get(id) or [PAR_ID[id]["ar"] + v for v in (A, I, U)]
        autres = [s for s in (_comme(x, ou, vues) for x in semblables) if s]
        return {"right": {"ar": formes[place], "sound": sons[k % len(sons)]}, "others": [{"ar": a} for a in dict.fromkeys(autres) if a != formes[place]][:6]}
    sons = [HAMZA[place]] if id == "hamza" else SONS_VUS.get(id) or [PAR_ID[id]["ar"] + A]
    juste = sons[k % len(sons)]
    autres = _autres_sons(id, juste, semblables, vues, enregistre)
    return {"right": {"ar": formes[place]} | _lu(juste), "others": [_lu(x) for x in autres]}


def _autres_sons(id: str, juste: str, semblables: list[str], vues: dict[str, list[str]], enregistre) -> list[str]:
    """Des sons que cette lettre ne fait jamais."""
    voisines = [x for x in semblables if x not in ("alif", "maqsura", "tamarbuta", "lamalif", "hamza")]
    longues = [CERCLE + A + "ا", CERCLE + I + "ي", CERCLE + U + "و"]
    if id in ("alif", "maqsura") or juste in longues:
        siennes = {"alif": [longues[0]], "maqsura": [longues[0]], "waw": [longues[2]], "ya": [longues[1]]}[id]
        out = [x for x in longues if x not in siennes] + [PAR_ID[x]["ar"] + A for x in voisines if x not in ("waw", "ya")]
    elif id == "tamarbuta":
        out = [PAR_ID[x]["ar"] + "\u064c" for x in ["ha", "nun", "dal", "ba"] + voisines]
    elif id == "lamalif":
        out = [PAR_ID[x]["ar"] + A + "ا" for x in ["kaf", "nun", "ba", "mim"] if x in vues] + ["لِي", "لُو"]
    else:
        voyelle = {"آ": A + "ا", "إِ": I}.get(juste, A)
        out = (["أَ"] if juste == "آ" else []) + [PAR_ID[x]["ar"] + voyelle for x in voisines]
        if id != "hamza" and "hamza" in vues and "hamza" in PAR_ID[id].get("near", []):
            out.insert(1, "أَ")
    return [x for x in dict.fromkeys(out) if x != juste and latin(x) != latin(juste) and enregistre(x)][:6]


def _lu(son: str) -> dict:
    return {"sound": son, "latin": latin(son), "ipa": phonetique(son)}


def _question_signe(jeu: str, signes: list[str], vues: dict[str, list[str]], neuves: list[str], etat: Etat, enregistre) -> dict:
    """Une syllabe : la même lettre avec d'autres signes. Le signe le moins demandé, sur la lettre qu'on a le moins vue le porter."""
    for s in sorted(signes, key=lambda s: (etat.signes[s], -signes.index(s))):
        porteurs = [PAR_ID[x]["ar"] for x in vues if PAR_ID[x]["ar"] in PORTENT and enregistre(PAR_ID[x]["ar"] + SIGNES[s])]
        for c in sorted(porteurs, key=lambda c: (etat.porteurs[c], -porteurs.index(c))):
            autres = [c + SIGNES[v] for v in VOISINS[s].split() if v in signes and (jeu == "lettre" or enregistre(c + SIGNES[v]))]
            if len(autres) < 3:
                continue
            etat.signes[s] += 1
            etat.porteurs[c] += 1
            ar = c + SIGNES[s]
            if jeu == "lettre":
                return {"right": {"ar": ar, "sound": ar}, "others": [{"ar": a} for a in autres]}
            return {"right": {"ar": ar} | _lu(ar), "others": [_lu(a) for a in autres]}
    raise SystemExit("aucune syllabe possible")


def _mots(chapitre: str) -> list[dict]:
    out = []
    for ligne in MOTS[chapitre].strip().splitlines():
        mot, _, voisins = ligne.strip().partition(" : ")
        out.append({"right": {"ar": mot, "sound": mot}, "others": [{"ar": v} for v in voisins.split()]})
    return out


def manches(ecrits: list, chapitres: list[dict], enregistre) -> None:
    """Glisse les manches parmi les leçons ([chapitres], déjà en JSON). Elles ont leurs ids à elles (`lire.c03.m01`) : ceux des leçons ne bougent pas."""
    plan = {a: j for a, j in PLAN}
    etat, vues, vu, neuves = Etat(), {}, set(), []
    for c, d in zip(ecrits, chapitres):
        suite, n = [], 0
        for l, lecon in zip(c.lecons, d["lessons"]):
            suite.append(lecon)
            vu |= set(l.nouveau)
            for k in l.cartes:
                if k.startswith("lire:voir:") and "." in k:
                    x, f = k[len("lire:voir:"):].split(".")
                    if x not in vues:
                        neuves.append(x)
                    vues.setdefault(x, []).append(f)
            cle = l.id[len("lire."):]
            if cle not in plan:
                continue
            n += 1
            etat.rang += 1
            jeu = plan[cle]
            if jeu == "mot":
                questions = _mots(cle[:3])
            else:
                signes = [s for s in SIGNES if s in vu]
                combien = SYLLABES.get(cle, 6)
                # Au dernier chapitre, l'alphabet vient de se dire en deux moitiés : chaque manche en prend une.
                moitie = {"c10.l01": range(1, 15), "c10.l02": range(15, 29)}.get(cle)
                choix = {x: f for x, f in vues.items() if moitie is None or PAR_ID[x].get("rank") in moitie}
                questions = [_question_lettre(jeu, x, vues, etat, enregistre) for x in _lettres(QUESTIONS - combien, jeu, choix, neuves, etat)]
                questions += [_question_signe(jeu, signes, vues, neuves, etat, enregistre) for _ in range(combien)]
                neuves = []
            id = f"{d['id']}.m{n:02d}"
            manche = {"game": JEUX[jeu], "questions": [{"id": f"{id}#{i:02d}"} | q for i, q in enumerate(questions, 1)]}
            if cle in LEGENDES:
                texte, tuiles = LEGENDES[cle]
                manche["legend"] = ({"text": texte} if texte else {}) | {"tiles": [_lu(s) | ({"caption": t} if t else {}) for s, t in tuiles]}
            suite.append({"id": id, "title": TITRES[jeu], "kind": "speed", "round": manche})
        d["lessons"] = suite


# ---------------------------------------------------------------- les contrôles

def _ecart(a: str, b: str) -> int:
    """Combien de lettres changent d'un mot à l'autre."""
    x, y = [l for l, _ in _unites(nfc(a))], [l for l, _ in _unites(nfc(b))]
    p = list(range(len(y) + 1))
    for i, l in enumerate(x, 1):
        q = [i]
        for j, k in enumerate(y, 1):
            q.append(min(p[j] + 1, q[j - 1] + 1, p[j - 1] + (l != k)))
        p = q
    return p[-1]


def controle_manches(chapitres: list[dict], dit, enregistre) -> list[str]:
    fautes, vu = [], set()
    for c in chapitres:
        for l in c["lessons"]:
            vu |= set(l.get("introduces", []))
            if l["kind"] != "speed":
                continue
            r = l["round"]
            if len(r["questions"]) != QUESTIONS:
                fautes.append(f"{l['id']} : {len(r['questions'])} questions")
            vus = [q["right"].get("ar") for q in r["questions"]]
            fautes += [f"{l['id']} : {x} revient {n} fois" for x, n in Counter(zip(vus, (q["right"]["sound"] for q in r["questions"]))).items() if n > 1]
            for q in r["questions"]:
                juste, autres = q["right"], q["others"]
                if len(autres) < 3:
                    fautes.append(f"{q['id']} : {len(autres)} autres réponses pour {juste}")
                if not enregistre(juste["sound"]):
                    fautes.append(f"{q['id']} : pas de son pour {juste['sound']}")
                montres = [x["ar"] for x in [juste] + autres if "ar" in x]
                for m in montres:
                    if besoins(m) - vu:
                        fautes.append(f"{q['id']} : {m} demande {besoins(m) - vu}")
                if r["game"] == "sound":
                    fautes += [f"{q['id']} : pas de son pour {x['sound']}" for x in autres if not enregistre(x["sound"])]
                    for cle in ("latin", "ipa"):
                        t = [x[cle] for x in [juste] + autres]
                        if len(set(t)) != len(t):
                            fautes.append(f"{q['id']} : deux réponses s'écrivent pareil {t}")
                else:
                    if len(set(montres)) != len(montres):
                        fautes.append(f"{q['id']} : deux réponses pareilles {montres}")
                    if any(m for m in montres if any(s in m for s in "\u064b\u064c\u064d\u064e\u064f\u0650")):
                        d = [dit(m) for m in montres]
                        if len(set(d)) != len(d):
                            fautes.append(f"{q['id']} : deux réponses se disent pareil {montres}")
                        if dit(juste["sound"]) != d[0]:
                            fautes.append(f"{q['id']} : le son n'est pas la réponse")
                if r["game"] == "word":
                    fautes += [f"{q['id']} : {m} est trop loin de {montres[0]} ({_ecart(montres[0], m)})" for m in montres[1:] if _ecart(montres[0], m) > 2]
    return fautes


def bilan(chapitres: list[dict]) -> str:
    """Combien de fois chaque lettre et chaque signe revient, tous jeux confondus."""
    lettres, signes, jeux = Counter(), Counter(), {}
    for c in chapitres:
        for l in c["lessons"]:
            if l["kind"] == "speed":
                for q in l["round"]["questions"]:
                    b = besoins(q["right"]["ar"])
                    lettres.update(x for x in b if x in PAR_ID)
                    signes.update(x for x in b if x not in PAR_ID)
                    if l["round"]["game"] != "word":
                        for x in b:
                            if x in PAR_ID:
                                jeux.setdefault(x, Counter())[l["round"]["game"]] += 1
    rares = sorted(((n, x) for x, n in lettres.items()))
    return "lettres : " + " ".join(f"{x}={n}({jeux.get(x, {}).get('letter', 0)}+{jeux.get(x, {}).get('sound', 0)})" for n, x in rares) + "\nsignes : " + " ".join(f"{x}={n}" for n, x in sorted((n, x) for x, n in signes.items()))
