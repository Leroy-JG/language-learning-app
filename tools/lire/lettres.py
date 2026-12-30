#!/usr/bin/env python3
"""Les lettres et les signes du cours « Lire l'arabe » : leur nom, leur son dit pour un Français, leur geste, leurs formes, leurs voisins.

Écrit par `python3 tools/lire/cours.py` dans content/lire/lettres.json (docs/alphabet.md § 3 et 5).
"""
from phonetique import nom as nom_api, phonetique

Z = "\u200d"  # liant sans chasse
T = "\u0640"  # trait d'attache
CERCLE = "\u25cc"  # tient la place d'une lettre, sous un signe montré seul

PLACES = {"seule": "seule", "debut": "au début d'un mot", "milieu": "au milieu d'un mot", "fin": "à la fin d'un mot"}
ORPHELINES = "ادذرزو"
ALPHABET = "ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي".split()


def L(id, ar, nom, son, mots_formes, syllabes, mots="", pres="", dessin="", geste=None, repere=None, formes=None, garde_nom=False, a_part=None, nomme=None):
    """[mots_formes] : un vrai mot par forme (seule début milieu fin ; seule fin pour une orpheline). [a_part] : ce qu'elle est, si elle
    n'est pas une des 28 lettres. [nomme] : comment la phrase la nomme (« la hamza »)."""
    if formes is None:
        noms = ("seule", "fin") if ar in ORPHELINES else ("seule", "debut", "milieu", "fin")
        montre = {"seule": ar, "debut": ar + T, "milieu": T + ar + T, "fin": T + ar}
        formes = []
        for n, m in zip(noms, mots_formes.split()):
            place = "seule, ou au début d'un mot" if ar in ORPHELINES and n == "seule" else "après une lettre qui l'attache" if ar in ORPHELINES else PLACES[n]
            formes.append(dict(id=n, show=montre[n], place=place, word=None if m == "-" else m, trace=f"{ar}.{n}"))
    d = dict(id=id, ar=ar, name=nom, called=nomme or f"la lettre {nom}", ipa=nom_api(id), rank=ALPHABET.index(ar) + 1 if ar in ALPHABET else None, aside=a_part, hint=repere, sound=son, gesture=geste, mouth=ar if geste else None, forms=formes,
             syllables=syllabes.split(), words=mots.split(), near=pres.split(), look=dessin.split(), keepsName=garde_nom)
    return {k: v for k, v in d.items() if v not in (None, False) or k in ("id",)}


LETTRES = [
    L("ba", "ب", "bâ'", "Le « b » de « bateau ».", "كِتَابٌ بَيْتٌ لَبَنٌ كَلْبٌ", "بَ بِ بُ", "بَيْنَ بَرْدٌ بَحْرٌ بَيْتٌ", "mim dal fa", "ta tha nun ya"),
    L("alif", "ا", "alif", "Seule, elle n'a pas de son. Après un « a », elle l'allonge : c'est une voyelle longue.", "دَارٌ بَابٌ", "بَا نَا لَا", "", "waw ya lam", "lam", garde_nom=True),
    L("lam", "ل", "lâm", "Le « l » de « lune ».", "رَسُولٌ لَبَنٌ قَلَمٌ جَمَلٌ", "لَ لِ لُ", "لَا لَبَنٌ لَقَبٌ", "nun ra dal", "alif kaf"),
    L("nun", "ن", "noûn", "Le « n » de « nuage ».", "لَوْنٌ نَارٌ بِنْتٌ عَيْنٌ", "نَ نِ نُ", "نَارٌ نَفَرٌ نَسَبٌ", "mim lam dal", "ba ta tha ya"),
    L("mim", "م", "mîm", "Le « m » de « maman ».", "يَوْمٌ مَسْجِدٌ شَمْسٌ قَلَمٌ", "مَ مِ مُ", "مَاءٌ مَنْ مَالٌ", "nun ba lam", "waw ha fa"),
    L("dal", "د", "dâl", "Le « d » de « dune ».", "دِيكٌ يَدٌ", "دَ دِ دُ", "دَرْسٌ دَلَّ دَفَعَ", "dad ta dhal ba", "dhal ra waw"),
    L("ta", "ت", "tâ'", "Le « t » de « tapis ».", "صَوْتٌ تَاجِرٌ كِتَابٌ بِنْتٌ", "تَ تِ تُ", "تَبِعَ تَعَبٌ تَمْرٌ تَلَا تِينٌ", "tta dal tha", "tha ba nun ya"),
    L("waw", "و", "wâw", "Le « ou » de « oui ». Elle peut aussi être une voyelle longue.", "وَلَدٌ ثَوْبٌ", "وَ وِ وُ", "وَقْتٌ وَرَقٌ وَادٍ", "fa ba mim", "ra zay qaf fa"),
    L("ya", "ي", "yâ'", "Le « y » de « yaourt ». Elle peut aussi être une voyelle longue.", "شَايٌ يَدٌ بَيْتٌ كُرْسِيٌّ", "يَ يُ يَا", "يَدٌ يَوْمٌ", "lam nun jim", "maqsura ba ta"),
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
    L("sad", "ص", "sâd", "Un son lourd : le « a » qui le suit devient plus sombre.", "قُرْصٌ صَفٌّ حِصَانٌ قَمِيصٌ", "صَ صِ صُ", "صَوْتٌ صَوْمٌ صَدْرٌ", "sin dad tha",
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
              dict(id="alif_bas", show="إ", place="sous un {ar|ا} : elle porte toujours un « i »", word="إِلَى", sound="إِ", trace="إ.seule"),
              dict(id="madda", show="آ", place="avec un « a » long : une vague sur un {ar|ا}", word="آخَرُ", sound="آ", trace="آ.seule"),
              dict(id="waw", show="ؤ", place="posée sur un {ar|و}", word="سُؤَالٌ", sound="أَ", trace="ؤ.seule"),
              dict(id="ya", show="ئ" + T, place="posée sur le corps d'un {ar|ي}, sans ses points", word="طَائِرَةٌ", sound="إِ", trace="ئ.debut")]),
    L("tamarbuta", "ة", "tâ' marboûta", "Elle se dit « t », comme {ar|ت}. Si l'on s'arrête sur le mot, il ne reste qu'un léger souffle.", "", "سَمَكَةٌ بَقَرَةٌ شَجَرَةٌ", "", "ha maqsura", "ha ta",
      garde_nom=True, nomme="la tâ' marboûta", a_part="Ce n'est pas une lettre de plus : c'est un {ar|ت} de fin de mot.",
      formes=[dict(id="seule", show="ة", place="à la fin d'un mot, après une orpheline", word="بَقَرَةٌ", trace="ة.seule"),
              dict(id="fin", show=T + "ة", place="à la fin d'un mot, attachée", word="سَمَكَةٌ", trace="ة.fin")]),
    L("maqsura", "ى", "alif maqsoûra", "Un « a » long, à la fin d'un mot. Elle ressemble à {ar|ي}, sans les points.", "", "عَلَى إِلَى هَدَى", "", "ya tamarbuta", "ya", garde_nom=True, nomme="l'alif maqsoûra", a_part="Ce n'est pas une lettre de plus : c'est un alif de fin de mot.",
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


NOMS_DES_SIGNES = {"la fatha": "fatha", "la kasra": "kasra", "la damma": "damma", "le sukoûn": "sukun", "la chadda": "shadda", "le tanwin": "tanwin"}


def S(id, nom, arabe, dit, exemples, oreille=True, api=None):
    d = dict(id=id, name=nom, ipa=api, arabicName=arabe, arabicIpa=nom_api(NOMS_DES_SIGNES[arabe]) if arabe else None, says=dit, samples=exemples, ear=oreille)
    return {k: v for k, v in d.items() if v is not None and not (k == "ear" and v)}


def syll(suffixe, autres, lettres=CONS):
    return [dict(ar=c + suffixe, others=[c + a for a in autres]) for c in lettres]


def breve(voyelle, autres, longue, lettres=CONS):
    """Une voyelle brève : d'abord sur une lettre, puis seule de temps en temps (le deuxième exemple), puis sur toutes les autres."""
    une, *suite = syll(voyelle, autres + [longue], lettres)
    return [une, dict(ar=CERCLE + voyelle, others=[CERCLE + a for a in autres])] + suite


def mots(texte):
    """« mot autre autre | mot autre autre »"""
    out = []
    for m in texte.split("|"):
        a, *b = m.split("/")
        out.append(dict(ar=a.strip(), others=[x.strip() for x in b]) if b else dict(ar=a.strip()))
    return out


SIGNES = [
    S("fatha", "le « a » court", "la fatha", "Un petit trait au-dessus : « a », une voyelle courte.", breve(A, [U, I], A + "ا"), api="a"),
    S("kasra", "le « i » court", "la kasra", "Un petit trait dessous : « i », une voyelle courte.", breve(I, [A, U], I + "ي", CONS.replace("ي", "")), api="i"),
    S("damma", "le « ou » court", "la damma", "Une petite boucle au-dessus : « ou », une voyelle courte. Jamais « u ».", breve(U, [A, I], U + "و"), api="u"),
    S("a_long", "le « a » long", None, "Le trait du « a », puis {ar|ا} : une voyelle longue, qui dure deux fois plus longtemps.", syll(A + "ا", [A, I + "ي", U + "و"]), api="aː"),
    S("tanwin_oun", "« oun »", "le tanwin", "La petite boucle du « ou », prolongée par un crochet, à la fin d'un mot : « oun ».", syll(UN, [U, A, U + "و", IN], "بنلمدترسكفجهشزحعخقثذصطضظ"), api="un"),
    S("sukun", "pas de voyelle", "le sukoûn", "Un petit rond : pas de voyelle. La lettre se dit juste après le son d'avant.",
      mots("مَنْ/مَنَ/مَنُ | مِنْ/مِنَ/مِنُ | بِنْتٌ/بِنَتٌ/بِنُتٌ | بَلْ/بَلَ/بَلُ | لَمْ/لَمَ/لَمُ | كَمْ/كَمَ/كَمُ | عَنْ/عَنَ/عَنُ | قَدْ/قَدَ/قَدُ")),
    S("ou_long", "le « ou » long", None, "La petite boucle, puis {ar|و} sans signe : une voyelle longue.", syll(U + "و", [U, A + "ا", I + "ي"]), api="uː"),
    S("i_long", "le « i » long", None, "Le trait dessous, puis {ar|ي} sans signe : une voyelle longue.", syll(I + "ي", [I, A + "ا", U + "و"]), api="iː"),
    S("ay", "« aï »", None, "Un « a » court, puis {ar|ي} avec le petit rond : « aï », comme dans « ail ».",
      mots("بَيْتٌ/بِيتٌ/بَاتٌ/بُوتٌ | لَيْسَ/لِيسَ/لَاسَ/لُوسَ | سَيْفٌ/سِيفٌ/سَافٌ/سُوفٌ | عَيْنٌ/عِينٌ/عَانٌ/عُونٌ | ضَيْفٌ/ضِيفٌ/ضَافٌ/ضُوفٌ"), api="aj"),
    S("aw", "« aou »", None, "Un « a » court, puis {ar|و} avec le petit rond : « aou », dit d'un trait.",
      mots("يَوْمٌ/يُومٌ/يَامٌ | لَوْنٌ/لُونٌ/لَانٌ/لِينٌ | نَوْمٌ/نُومٌ/نَامٌ/نِيمٌ | ثَوْبٌ/ثُوبٌ/ثَابٌ/ثِيبٌ | خَوْفٌ/خُوفٌ/خَافٌ/خِيفٌ"), api="aw"),
    S("shadda_a", "la lettre appuyée, avec « a »", "la chadda", "Un petit « w » au-dessus : on appuie sur la lettre, puis vient le « a ».",
      mots("دَلَّ/دَلَ/دَلِّ/دَلُّ | رَدَّ/رَدَ/رَدِّ/رَدُّ | مَرَّ/مَرَ/مَرِّ/مَرُّ | سُكَّرٌ/سُكَرٌ/سُكِّرٌ/سُكُّرٌ | سَلَّمَ/سَلَمَ/سَلِّمَ/سَلُّمَ")),
    S("shadda_i", "la lettre appuyée, avec « i »", "la chadda", "Avec la chadda, le trait du « i » se met le plus souvent juste sous elle, au-dessus de la lettre.",
      mots("سَيِّدٌ/سَيَّدٌ/سَيُّدٌ | جَيِّدٌ/جَيَّدٌ/جَيُّدٌ | رَتِّبْ/رَتَّبْ/رَتُّبْ/رَتِبْ | مُدَرِّسٌ/مُدَرَّسٌ/مُدَرُّسٌ/مُدَرِسٌ")),
    S("shadda_ou", "la lettre appuyée, avec « ou »", "la chadda", "On appuie sur la lettre, puis vient le « ou », ou le « oun » de la fin.",
      mots("رَبٌّ/رَبٌ/رَبَّ/رَبِّ | كُلٌّ/كُلٌ/كُلَّ/كُلِّ | جَدٌّ/جَدٌ/جَدَّ/جَدِّ | سِنٌّ/سِنٌ/سِنَّ/سِنِّ | سِرٌّ/سِرٌ/سِرَّ/سِرِّ")),
    S("petit_alif", "le petit alif", None, "Un petit {ar|ا} au-dessus : un « a » long, comme avec un vrai {ar|ا}.", mots("هٰذَا | ذٰلِكَ | هٰذِهِ | لٰكِنْ"), False, api="aː"),
    S("article_lune", "{ar|ال} : on entend le « l »", None, "Devant cette lettre, le « l » se dit : « al- ».", mots("الْبَيْتُ | الْقُرْآنُ | الْكُتُبُ | الْكَلَامُ | الْيَمَنُ | الْهِنْدُ"), False, api="ʔal"),
    S("article_soleil", "{ar|ال} : le « l » se tait", None, "Une chadda sur la lettre d'après : le « l » ne se dit pas, on appuie sur elle.",
      mots("السَّلَامُ | الطَّالِبُ | الصِّينُ | النَّبِيُّ | الرَّبِيعُ"), False),
    S("liaison", "le {ar|ا} qui disparaît", None, "Quand un mot précède, le {ar|ا} de {ar|ال} ne se dit plus : on enchaîne.",
      mots("يَوْمُ السَّبْتِ | يَوْمُ الْجُمُعَةِ | يَوْمُ الْأَحَدِ | إِلَى اللِّقَاءِ"), False),
    S("tanwin_an", "« ane »", "le tanwin", "Deux petits traits au-dessus, le plus souvent suivis d'un {ar|ا} : « ane ».",
      [dict(ar=c + AN + "ا", others=[c + A, c + A + "ا", c + UN, c + IN]) for c in "بجدرسفقلمني"], api="an"),
    S("tanwin_in", "« ine »", "le tanwin", "Deux petits traits dessous : « ine ».",
      [dict(ar=c + IN, others=[c + I, c + I + "ي", c + UN]) for c in "بتدرسفقلمن"], api="in"),
    S("allah", "{ar|اللَّهُ}", None, "Il se lit à sa façon : un « a » long s'entend sans s'écrire.", mots("اللَّهُ | إِنْ شَاءَ اللَّهُ | مَا شَاءَ اللَّهُ | الْحَمْدُ لِلَّهِ"), False, api=phonetique("اللَّهُ")),
]
