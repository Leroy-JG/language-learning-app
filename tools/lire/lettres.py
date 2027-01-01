#!/usr/bin/env python3
"""Les lettres et les signes du cours « L'alphabet arabe » : leur nom, leur son dit pour un Français, leur geste, leurs formes, leurs voisins.

Écrit par `python3 tools/lire/cours.py` dans content/lire/lettres.json (docs/alphabet.md § 3 et 5).
"""
from phonetique import nom as nom_api, phonetique

Z = "\u200d"  # liant sans chasse
T = "\u0640"  # trait d'attache
CERCLE = "\u25cc"  # tient la place d'une lettre, sous un signe montré seul

PLACES = {"seule": "seule", "debut": "au début d'un mot", "milieu": "au milieu d'un mot", "fin": "à la fin d'un mot"}
ORPHELINES = "ادذرزو"
ALPHABET = "ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي".split()


def L(id, ar, nom, son, mots_formes, syllabes, mots="", pres="", dessin="", geste=None, repere=None, formes=None, garde_nom=False, a_part=None, nomme=None, voyelle=None):
    """[mots_formes] : un vrai mot par forme (seule début milieu fin ; seule fin pour une orpheline). [a_part] : ce qu'elle est, si elle
    n'est pas une des 28 lettres. [nomme] : comment la phrase la nomme (« la hamza »). [voyelle] : la voyelle longue qu'elle est aussi, dite seule (`و` et `ي`)."""
    if formes is None:
        noms = ("seule", "fin") if ar in ORPHELINES else ("seule", "debut", "milieu", "fin")
        montre = {"seule": ar, "debut": ar + T, "milieu": T + ar + T, "fin": T + ar}
        formes = []
        for n, m in zip(noms, mots_formes.split()):
            place = "seule, ou au début d'un mot" if ar in ORPHELINES and n == "seule" else "après une lettre qui l'attache" if ar in ORPHELINES else PLACES[n]
            formes.append(dict(id=n, show=montre[n], place=place, word=None if m == "-" else m, trace=f"{ar}.{n}"))
    d = dict(id=id, ar=ar, name=nom, called=nomme or f"la lettre {nom}", ipa=nom_api(id), rank=ALPHABET.index(ar) + 1 if ar in ALPHABET else None, aside=a_part, hint=repere, sound=son, gesture=geste, mouth=ar if geste else None, forms=formes,
             syllables=syllabes.split(), vowel=voyelle, words=mots.split(), near=pres.split(), look=dessin.split(), keepsName=garde_nom)
    return {k: v for k, v in d.items() if v not in (None, False) or k in ("id",)}


LETTRES = [
    L("ba", "ب", "bâ'", "Le « b » de « bateau ».", "كِتَابٌ بَيْتٌ لَبَنٌ كَلْبٌ", "بَ بِ بُ", "بَيْنَ بَرْدٌ بَحْرٌ بَيْتٌ", "mim dal fa", "ta tha nun ya"),
    L("alif", "ا", "alif", "Seule, elle n'a pas de son. Après une fatha, elle l'allonge : c'est une voyelle longue.", "دَارٌ بَابٌ", "◌َا", "", "waw ya lam", "lam", garde_nom=True),
    L("lam", "ل", "lâm", "Le « l » de « lune ».", "رَسُولٌ لَبَنٌ قَلَمٌ جَمَلٌ", "لَ لِ لُ", "لَا لَبَنٌ لَقَبٌ", "nun ra dal", "alif kaf"),
    L("nun", "ن", "noûn", "Le « n » de « nuage ».", "لَوْنٌ نَارٌ بِنْتٌ عَيْنٌ", "نَ نِ نُ", "نَارٌ نَفَرٌ نَسَبٌ", "mim lam dal", "ba ta tha ya"),
    L("mim", "م", "mîm", "Le « m » de « maman ».", "يَوْمٌ مَسْجِدٌ شَمْسٌ قَلَمٌ", "مَ مِ مُ", "مَاءٌ مَنْ مَالٌ", "nun ba lam", "waw ha fa"),
    L("dal", "د", "dâl", "Le « d » de « dune ».", "دِيكٌ يَدٌ", "دَ دِ دُ", "دَرْسٌ دَلَّ دَفَعَ", "dad ta dhal ba", "dhal ra waw"),
    L("ta", "ت", "tâ'", "Le « t » de « tapis ».", "صَوْتٌ تَاجِرٌ كِتَابٌ بِنْتٌ", "تَ تِ تُ", "تَبِعَ تَعَبٌ تَمْرٌ تَلَا تِينٌ", "tta dal tha", "tha ba nun ya"),
    L("waw", "و", "wâw", "Le « ou » de « oui ». Elle peut aussi être une voyelle longue.", "وَلَدٌ ثَوْبٌ", "وَ وِ وُ", "وَقْتٌ وَرَقٌ وَادٍ", "fa ba mim", "ra zay qaf fa", voyelle="◌ُو"),
    L("ya", "ي", "yâ'", "Le « y » de « yaourt ». Elle peut aussi être une voyelle longue.", "شَايٌ يَدٌ بَيْتٌ كُرْسِيٌّ", "يَ يُ", "يَدٌ يَوْمٌ", "lam nun jim", "maqsura ba ta", voyelle="◌ِي"),
    L("ra", "ر", "râ'", "Un « r » roulé, comme en espagnol ou en italien.", "رَجُلٌ قَمَرٌ", "رَ رِ رُ", "رَأْسٌ رَقْمٌ رَجَعَ", "ghayn lam dal", "zay waw dal",
      geste="La pointe de la langue tape une fois, très vite, juste derrière les dents du haut."),
    L("sin", "س", "sîn", "Le « s » de « soleil ».", "دَرْسٌ سَرِيرٌ مَسْجِدٌ شَمْسٌ", "سَ سِ سُ", "سَيْفٌ سَنَةٌ سَهْلٌ", "sad tha shin zay", "shin sad"),
    L("kaf", "ك", "kâf", "Le « k » de « kilo ».", "هُنَاكَ كَلْبٌ سَمَكَةٌ دِيكٌ", "كَ كِ كُ", "كَمْ كَلْبٌ كَانَ", "qaf kha ta", "lam alif"),
    L("fa", "ف", "fâ'", "Le « f » de « fleur ».", "خَوْفٌ فَمٌ طِفْلٌ أَنْفٌ", "فَ فِ فُ", "فَرْقٌ فَرَحٌ فَجْرٌ", "tha waw ba", "qaf waw mim"),
    L("jim", "ج", "djîm", "Le « dj » de « djinn ».", "زَوْجٌ جَمَلٌ نَجْمٌ حَجٌّ", "جَ جِ جُ", "جَارٌ جَهْلٌ جَبَلٌ جَمَلٌ جَدٌّ", "shin zay dal", "hha kha ayn"),
    L("ha", "ه", "hâ'", "Un souffle léger, comme le « h » de l'anglais « hello ».", "آهِ هَوَاءٌ نَهْرٌ وَجْهٌ", "هَ هِ هُ", "هَلَكَ هَدَى هَيَّا", "hha hamza kha",
      "tamarbuta mim waw", geste="La gorge reste ouverte : l'air sort librement, comme un soupir.", repere="le souffle"),
    L("shin", "ش", "chîn", "Le « ch » de « chat ».", "قُمَاشٌ شَجَرَةٌ خَشَبٌ عَطَشٌ", "شَ شِ شُ", "شَيْءٌ شَعْرٌ شَرْقٌ", "jim sin sad", "sin tha"),
    L("zay", "ز", "zây", "Le « z » de « zèbre ».", "زَهْرَةٌ خُبْزٌ", "زَ زِ زُ", "زَيْتٌ زَجَرَ زَادَ", "dhal zza sin", "ra dhal waw"),
    L("hha", "ح", "hâ'", "Un souffle aussi, mais la gorge serrée.", "مِفْتَاحٌ حِمَارٌ بَحْرٌ صَالِحٌ", "حَ حِ حُ", "حَسَنٌ حَرْفٌ حَرْبٌ", "ha kha ayn", "jim kha ayn",
      geste="Serre le milieu de la gorge et souffle, comme pour embuer des lunettes. La voix ne vibre pas.", repere="la gorge serrée"),
    L("ayn", "ع", "ayn", "La gorge serrée comme pour {ar|ح}, mais avec la voix.", "شَارِعٌ عَيْنٌ بَعْدَ مَعَ", "عَ عِ عُ", "عَنْ عَمَلٌ عَلَمٌ", "hamza hha ghayn",
      "ghayn hamza hha", geste="Serre le milieu de la gorge et fais vibrer la voix. Le français n'a pas ce son."),
    L("ghayn", "غ", "ghayn", "Le « r » de « rouge », presque un gargarisme.", "فَرَاغٌ غُرْفَةٌ صَغِيرٌ مَبْلَغٌ", "غَ غِ غُ", "غَيْمٌ غَسْلٌ غَدًا", "kha ra ayn", "ayn kha",
      geste="L'arrière de la langue se lève vers le fond du palais, et la voix vibre."),
    L("kha", "خ", "khâ'", "Le « r » de « train », plus raclé.", "أَخٌ خُبْزٌ نَخْلٌ مَطْبَخٌ", "خَ خِ خُ", "خَمْرٌ خَالٌ خَوْفٌ خَبَرٌ", "hha ghayn qaf", "hha jim ghayn",
      geste="L'arrière de la langue se lève vers le fond du palais, et l'air racle. La voix ne vibre pas."),
    L("qaf", "ق", "qâf", "Un « k » dit tout au fond de la bouche.", "سُوقٌ قَمَرٌ بَقَرَةٌ طَرِيقٌ", "قَ قِ قُ", "قَدْ قَصْرٌ قَلْبٌ", "kaf kha ghayn", "fa waw",
      geste="L'arrière de la langue se colle contre la luette, puis se décolle d'un coup."),
    L("tha", "ث", "thâ'", "Un « s » dit avec la langue entre les dents.", "حَدَثٌ ثَوْبٌ كَثِيرٌ لَيْثٌ", "ثَ ثِ ثُ", "ثَبَتَ ثَمَنٌ ثَوْبٌ", "sin fa dhal", "ta shin ba",
      geste="Pose le bout de la langue sous les dents du haut et souffle doucement. La voix ne vibre pas."),
    L("dhal", "ذ", "dhâl", "Un « z » dit avec la langue entre les dents.", "ذَهَبٌ هٰذَا", "ذَ ذِ ذُ", "ذَكَرَ ذَهَبٌ ذَنْبٌ", "zay zza dal tha", "dal zay",
      geste="Pose le bout de la langue sous les dents du haut, comme pour {ar|ث}, et fais vibrer la voix."),
    L("sad", "ص", "sâd", "Un son lourd : la fatha qui le suit est plus sombre.", "قُرْصٌ صَفٌّ حِصَانٌ قَمِيصٌ", "صَ صِ صُ", "صَوْتٌ صَوْمٌ صَدْرٌ", "sin dad tha",
      "dad sin tta", geste="La pointe de la langue reste près des dents, comme pour un « s ». L'arrière se lève, le milieu se creuse."),
    L("tta", "ط", "tâ'", "Un son lourd et net.", "صِرَاطٌ طَالِبٌ بَطَّةٌ قِطٌّ", "طَ طِ طُ", "طَلَبٌ طَمَعٌ طَابَ", "ta dad dal", "zza sad",
      geste="La pointe de la langue se colle derrière les dents du haut, l'arrière se lève. Puis tout se décolle d'un coup.", repere="la lettre lourde"),
    L("dad", "ض", "dâd", "Un son lourd, avec la voix.", "أَرْضٌ ضَيْفٌ بَيْضَةٌ أَبْيَضُ", "ضَ ضِ ضُ", "ضَرَبَ ضَيْفٌ ضَيِّقٌ", "dal zza tta", "sad zza",
      geste="La pointe de la langue se colle derrière les dents du haut, l'arrière se lève, et la voix vibre."),
    L("zza", "ظ", "dhâ'", "Un son lourd, la langue entre les dents.", "- ظَهْرٌ نَظَرَ حَفِظَ", "ظَ ظِ ظُ", "ظَرْفٌ ظَلَّ ظَهَرَ", "dhal dad zay", "tta dad",
      geste="Le bout de la langue passe sous les dents du haut, comme pour {ar|ذ}, et l'arrière se lève. La voix vibre.", repere="la lettre lourde"),
    L("hamza", "ء", "hamza", "Un arrêt net dans la gorge, comme entre les deux « o » de « oh-oh ! ».", "", "أَ إِ أُ", "أَخٌ أَهْلٌ أَلْفٌ", "ayn ha hha", "ayn",
      geste="La gorge se ferme un instant, puis s'ouvre d'un coup.", nomme="la hamza", a_part="Elle n'a pas sa place parmi les 28 lettres : on la range avec alif.",
      formes=[dict(id="seule", show="ء", place="posée sur la ligne", word="مَاءٌ", trace="ء.seule"),
              dict(id="alif_haut", show="أ", place="posée sur un {ar|ا}", word="أَبٌ", sound="أَ", trace="أ.seule"),
              dict(id="alif_bas", show="إ", place="sous un {ar|ا} : elle porte toujours une kasra", word="إِلَى", sound="إِ", trace="إ.seule"),
              dict(id="madda", show="آ", place="avec un « a » long : une madda sur un {ar|ا}", word="آخَرُ", sound="آ", trace="آ.seule"),
              dict(id="waw", show="ؤ", place="posée sur un {ar|و}", word="سُؤَالٌ", sound="أَ", trace="ؤ.seule"),
              dict(id="ya", show="ئ" + T, place="posée sur le corps d'un {ar|ي}, sans ses points", word="طَائِرَةٌ", sound="إِ", trace="ئ.debut")]),
    L("tamarbuta", "ة", "tâ' marboûta", "Elle se dit « t », comme {ar|ت}. Si l'on s'arrête sur le mot, il ne reste qu'un léger souffle.", "", "ةٌ", "", "ha maqsura", "ha ta",
      garde_nom=True, nomme="la tâ' marboûta", a_part="Ce n'est pas une lettre de plus : c'est un {ar|ت} de fin de mot.",
      formes=[dict(id="seule", show="ة", place="à la fin d'un mot, après une orpheline", word="بَقَرَةٌ", trace="ة.seule"),
              dict(id="fin", show=T + "ة", place="à la fin d'un mot, attachée", word="سَمَكَةٌ", trace="ة.fin")]),
    L("maqsura", "ى", "alif maqsoûra", "Un « a » long, à la fin d'un mot. Elle ressemble à {ar|ي}, sans les points.", "", "◌َى", "", "ya tamarbuta", "ya", garde_nom=True, nomme="l'alif maqsoûra", a_part="Ce n'est pas une lettre de plus : c'est un alif de fin de mot.",
      formes=[dict(id="seule", show="ى", place="à la fin d'un mot, après une orpheline", word="هَدَى", trace="ى.seule"),
              dict(id="fin", show=T + "ى", place="à la fin d'un mot, attachée", word="عَلَى", trace="ى.fin")]),
    L("lamalif", "لا", "lâm-alif", "{ar|ل} et {ar|ا} écrits ensemble : « l » avec un « a » long.", "", "لَا", "", "lam alif kaf", "kaf alif", garde_nom=True, nomme="lâm-alif", a_part="Ce n'est pas une lettre de plus : ce sont lâm et alif, écrits ensemble.",
      formes=[dict(id="seule", show="لا", place="seule, ou au début d'un mot", word="لَا", trace="لا.seule"),
              dict(id="fin", show=T + "لا", place="après une lettre qui l'attache", word="سَلَامٌ", trace="لا.fin")]),
]
PAR_ID = {l["id"]: l for l in LETTRES}
ORDRE = "ba alif lam nun mim dal ta waw ya ra sin kaf fa jim hamza ha tamarbuta maqsura shin zay hha ayn ghayn kha qaf tha dhal sad tta dad zza".split()

A, U, I, AN, UN, IN = "\u064e", "\u064f", "\u0650", "\u064b", "\u064c", "\u064d"
CONS = "بنلمدترسكفجهشزحعغخقثذصطضظ"


# Les signes par leur nom arabe (demande de l'utilisateur, 30 décembre) : comment le nom se dit en lettres latines, et comment il s'écrit. La voix le dit seul (« nom:fatha »).
# Le duel est dit comme en cours de lecture, « fathatayn » ; la forme de citation des grammaires est {ar|فَتْحَتَانِ}.
NOMS_DES_SIGNES = {
    "fatha": ("fatha", "فَتْحَة"), "kasra": ("kasra", "كَسْرَة"), "damma": ("damma", "ضَمَّة"), "soukoun": ("soukoûn", "سُكُون"), "chadda": ("chadda", "شَدَّة"), "tanwin": ("tanwîn", "تَنْوِين"),
    "fathatayn": ("fathatayn", "فَتْحَتَيْن"), "kasratayn": ("kasratayn", "كَسْرَتَيْن"), "dammatayn": ("dammatayn", "ضَمَّتَيْن"), "harakat": ("harakât", "حَرَكَات"), "madd": ("madd", "مَدّ"),
    "madda": ("madda", "مَدَّة"), "khandjariyya": ("alif khandjariyya", "أَلِف خَنْجَرِيَّة"), "qamariyya": ("lâm qamariyya", "لَام قَمَرِيَّة"), "chamsiyya": ("lâm chamsiyya", "لَام شَمْسِيَّة"),
    "wasl": ("hamzat al-wasl", "هَمْزَةُ الْوَصْل"),
}
# Le signe seul, sur le petit cercle qui tient la place d'une lettre.
SEULS = {"fatha": "\u064e", "kasra": "\u0650", "damma": "\u064f", "soukoun": "\u0652", "chadda": "\u0651", "fathatayn": "\u064b", "kasratayn": "\u064d", "dammatayn": "\u064c"}


# Un nom fait de deux : la chadda et la voyelle qu'elle porte, le madd et la lettre qui allonge. (Ce qu'on dit en français, ce qu'on écrit, comment ça se prononce, les deux sons.)
NOMS_DOUBLES = {
    **{f"chadda et {v}": (f"شَدَّة وَ{NOMS_DES_SIGNES[v][1]}", f"{nom_api('chadda')}, {nom_api(v)}", ["nom:chadda", f"nom:{v}"]) for v in ("fatha", "kasra", "damma")},
    "le madd par alif": ("مَدّ بِالْأَلِف", f"{nom_api('madd')} bilʔalif", ["nom:madd", "nom:ا"]), "le madd par wâw": ("مَدّ بِالْوَاو", f"{nom_api('madd')} bilwaːw", ["nom:madd", "nom:و"]),
    "le madd par yâ'": ("مَدّ بِالْيَاء", f"{nom_api('madd')} biljaːʔ", ["nom:madd", "nom:ي"]),
}


def S(id, nom, arabe, dit, exemples, oreille=True, api=None):
    """[nom] : ce que fait le signe. [arabe] : son nom, « la fatha » pour {ar|فَتْحَة}."""
    cle = next((k for k, (latin, _) in NOMS_DES_SIGNES.items() if arabe and arabe.endswith(latin)), None)
    ecrit, dite, sons = NOMS_DOUBLES[arabe] if arabe in NOMS_DOUBLES else (NOMS_DES_SIGNES[cle][1], nom_api(cle), [f"nom:{cle}"]) if cle else (None, None, None)
    d = dict(id=id, name=nom, ipa=api, arabicName=arabe, arabicIpa=dite, script=ecrit, nameSounds=sons, says=dit, samples=exemples, ear=oreille)
    return {k: v for k, v in d.items() if v is not None and not (k == "ear" and v)}


def syll(suffixe, autres, lettres=CONS):
    return [dict(ar=c + suffixe, others=[c + a for a in autres]) for c in lettres]


def breve(voyelle, autres, longue, lettres=CONS):
    """Une voyelle brève : d'abord sur une lettre, puis seule de temps en temps (le deuxième exemple), puis sur toutes les autres."""
    une, *suite = syll(voyelle, autres + [longue], lettres)
    return [une, dict(ar=CERCLE + voyelle, others=[CERCLE + a for a in autres])] + suite


def tenue(voyelle, autres):
    """Une voyelle longue : sur une lettre, puis seule de temps en temps, comme les brèves."""
    une, *suite = syll(voyelle, autres)
    return [une, dict(ar=CERCLE + voyelle, others=[CERCLE + a for a in autres])] + suite


def mots(texte):
    """« mot autre autre | mot autre autre »"""
    out = []
    for m in texte.split("|"):
        a, *b = m.split("/")
        out.append(dict(ar=a.strip(), others=[x.strip() for x in b]) if b else dict(ar=a.strip()))
    return out


SIGNES = [
    S("fatha", "« a »", "la fatha", "Un petit trait au-dessus : « a », une voyelle courte.", breve(A, [U, I], A + "ا"), api="a"),
    S("kasra", "« i »", "la kasra", "Un petit trait dessous : « i », une voyelle courte.", breve(I, [A, U], I + "ي", CONS.replace("ي", "")), api="i"),
    S("damma", "« ou »", "la damma", "Une petite boucle au-dessus : « ou », une voyelle courte. Jamais « u ».", breve(U, [A, I], U + "و"), api="u"),
    S("a_long", "« a » long", "le madd par alif", "Une fatha, puis {ar|ا} : une voyelle longue, qui dure deux fois plus longtemps.", tenue(A + "ا", [A, I + "ي", U + "و"]), api="aː"),
    S("tanwin_oun", "« oune »", "dammatayn", "Deux dammas en une, à la fin d'un mot : la boucle, prolongée par un crochet.", syll(UN, [U, A, U + "و", IN], "بنلمدترسكفجهشزحعخقثذصطضظ"), api="un"),
    S("sukun", "pas de voyelle", "le soukoûn", "Un petit rond : pas de voyelle. La lettre se dit juste après le son d'avant.",
      mots("مَنْ/مَنَ/مَنُ | مِنْ/مِنَ/مِنُ | بِنْتٌ/بِنَتٌ/بِنُتٌ | بَلْ/بَلَ/بَلُ | لَمْ/لَمَ/لَمُ | كَمْ/كَمَ/كَمُ | عَنْ/عَنَ/عَنُ | قَدْ/قَدَ/قَدُ")),
    S("ou_long", "« ou » long", "le madd par wâw", "Une damma, puis {ar|و} sans signe : une voyelle longue.", tenue(U + "و", [U, A + "ا", I + "ي"]), api="uː"),
    S("i_long", "« i » long", "le madd par yâ'", "Une kasra, puis {ar|ي} sans signe : une voyelle longue.", tenue(I + "ي", [I, A + "ا", U + "و"]), api="iː"),
    S("ay", "« aï »", None, "Une fatha, puis {ar|ي} avec un soukoûn : « aï », comme dans « ail ».",
      mots("بَيْتٌ/بِيتٌ/بَاتٌ/بُوتٌ | لَيْسَ/لِيسَ/لَاسَ/لُوسَ | سَيْفٌ/سِيفٌ/سَافٌ/سُوفٌ | عَيْنٌ/عِينٌ/عَانٌ/عُونٌ | ضَيْفٌ/ضِيفٌ/ضَافٌ/ضُوفٌ"), api="aj"),
    S("aw", "« aou »", None, "Une fatha, puis {ar|و} avec un soukoûn : « aou », dit d'un trait.",
      mots("يَوْمٌ/يُومٌ/يَامٌ | لَوْنٌ/لُونٌ/لَانٌ/لِينٌ | نَوْمٌ/نُومٌ/نَامٌ/نِيمٌ | ثَوْبٌ/ثُوبٌ/ثَابٌ/ثِيبٌ | خَوْفٌ/خُوفٌ/خَافٌ/خِيفٌ"), api="aw"),
    S("shadda_a", "on appuie", "chadda et fatha", "Un petit « w » au-dessus : on appuie sur la lettre, puis vient la fatha.",
      mots("دَلَّ/دَلَ/دَلِّ/دَلُّ | رَدَّ/رَدَ/رَدِّ/رَدُّ | مَرَّ/مَرَ/مَرِّ/مَرُّ | سُكَّرٌ/سُكَرٌ/سُكِّرٌ/سُكُّرٌ | سَلَّمَ/سَلَمَ/سَلِّمَ/سَلُّمَ")),
    S("shadda_i", "on appuie", "chadda et kasra", "Avec la chadda, la kasra se met le plus souvent juste sous elle, au-dessus de la lettre.",
      mots("سَيِّدٌ/سَيَّدٌ/سَيُّدٌ | جَيِّدٌ/جَيَّدٌ/جَيُّدٌ | رَتِّبْ/رَتَّبْ/رَتُّبْ/رَتِبْ | مُدَرِّسٌ/مُدَرَّسٌ/مُدَرُّسٌ/مُدَرِسٌ")),
    S("shadda_ou", "on appuie", "chadda et damma", "On appuie sur la lettre, puis vient la damma, ou dammatayn à la fin d'un mot.",
      mots("يَمُرُّ/يَمُرُ/يَمُرَّ/يَمُرِّ | يَرُدُّ/يَرُدُ/يَرُدَّ/يَرُدِّ | يَدُلُّ/يَدُلُ/يَدُلَّ/يَدُلِّ | يَرِنُّ/يَرِنُ/يَرِنَّ/يَرِنِّ | نَوَدُّ/نَوَدُ/نَوَدَّ/نَوَدِّ")),  # une vraie damma : {ar|رَبٌّ} porte dammatayn
    S("petit_alif", "le petit alif", "l'alif khandjariyya", "Un petit {ar|ا} au-dessus : un « a » long, comme avec un vrai {ar|ا}.", mots("هٰذَا | ذٰلِكَ | هٰذِهِ | لٰكِنْ"), False, api="aː"),
    S("article_lune", "{ar|ال} : on entend le « l »", "lâm qamariyya", "Devant cette lettre, le « l » se dit : « al- ».", mots("الْبَيْتُ | الْقُرْآنُ | الْكُتُبُ | الْكَلَامُ | الْيَمَنُ | الْهِنْدُ"), False, api="ʔal"),
    S("article_soleil", "{ar|ال} : le « l » se tait", "lâm chamsiyya", "Une chadda sur la lettre d'après : le « l » ne se dit pas, on appuie sur elle.",
      mots("السَّلَامُ | الطَّالِبُ | الصِّينُ | النَّبِيُّ | الرَّبِيعُ"), False),
    S("liaison", "le {ar|ا} qui disparaît", "hamzat al-wasl", "Quand un mot précède, le {ar|ا} de {ar|ال} ne se dit plus : on enchaîne.",
      mots("يَوْمُ السَّبْتِ | يَوْمُ الْجُمُعَةِ | يَوْمُ الْأَحَدِ | إِلَى اللِّقَاءِ"), False),
    S("tanwin_an", "« ane »", "fathatayn", "Deux fathas, le plus souvent suivies d'un {ar|ا} : « ane ».",
      [dict(ar=c + AN + "ا", others=[c + A, c + A + "ا", c + UN, c + IN]) for c in "بجدرسفقلمني"], api="an"),
    S("tanwin_in", "« ine »", "kasratayn", "Deux kasras : « ine ».",
      [dict(ar=c + IN, others=[c + I, c + I + "ي", c + UN]) for c in "بتدرسفقلمن"], api="in"),
    S("allah", "{ar|اللَّهُ}", None, "Il se lit à sa façon : un « a » long s'entend sans s'écrire.", mots("اللَّهُ | إِنْ شَاءَ اللَّهُ | مَا شَاءَ اللَّهُ | الْحَمْدُ لِلَّهِ"), False, api=phonetique("اللَّهُ")),
]
