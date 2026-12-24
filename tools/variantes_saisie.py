#!/usr/bin/env python3
"""Autres façons justes d'écrire une phrase : propose des réponses à ajouter aux exercices `typing` (docs/content-format.md § 9.7).

    python3 tools/variantes_saisie.py --cours medine-t4/l15            montre les propositions
    python3 tools/variantes_saisie.py --cours medine-t4/l15 --ecrire   les ajoute dans `answers`

L'app enseigne souvent deux mots pour le même sens (خَلْفَ et وَرَاءَ, مُدَرِّسٌ et مُعَلِّمٌ, جَاءَ et أَتَى). Un élève qui écrit l'autre ne doit pas
lire « Ce n'est pas ça ». Un mot n'est remplacé que si la traduction française le permet (`GROUPES`), et jamais quand elle dit
quel mot employer (« avec … », « utilise … »).

Le pronom sujet est proposé aussi (« J'ai lu » : قَرَأْتُ ou أَنَا قَرَأْتُ).

À la main ensuite, phrase par phrase : les tournures (يَخَافُنِي ou يَخَافُ مِنِّي, « Si » avec إِنْ ou إِذَا), et le contraire : si
l'exercice porte sur un mot précis, le dire dans `fr` (« (avec {ar|ذَوُو}) »). Ne pas écrire pour un verset, un ḥadīth ou une
définition : relire les propositions avant `--ecrire`.
"""
import argparse
import json
import re
import sys
import unicodedata
from collections import defaultdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import second_lecteur as L  # noqa: E402

SOLAIRES = "تثدذرزسشصضطظلن"
MAXIMUM = 90


def nfc(t: str) -> str:
    return unicodedata.normalize("NFC", t)


def nu(t: str) -> str:
    """Le texte sans voyelles, sans ponctuation, hamza de l'alif confondue : ce que l'app compare."""
    t = re.sub("[\u064b-\u0652\u0670\u0640]", "", t)
    return re.sub(r"\s+", " ", re.sub("[^\u0621-\u064a ]", "", re.sub("[أإآ]", "ا", t))).strip()


def tige(mot: str, a: str, b: str) -> str | None:
    """Remplace la tige `a` par `b`, article (lettre solaire ou lunaire) et particules collées compris."""
    m = re.match("^((?:وَ|فَ|أَ)?(?:بِ|كَ)?)(ال\u0652?|لِل\u0652?|)(.*)$", mot)
    avant, article, r = m[1], m[2], m[3]
    if article and "\u0651" in r[1:3]:
        r = r[0] + r[1:3].replace("\u0651", "") + r[3:]
    if not r.startswith(a):
        m = re.match("^((?:وَ|فَ|أَ)?(?:بِ|كَ|لِ)?)(.*)$", mot)
        avant, article, r = m[1], "", m[2]
        if not r.startswith(a):
            return None
    r = b + r[len(a):]
    if article:
        base = "لِل" if article.startswith("لِ") else "ال"
        r = base + r[0] + "\u0651" + r[1:] if r[0] in SOLAIRES else base + "\u0652" + r
    return nfc(avant + r)


def T(*tiges: str):
    """Des noms de même déclinaison : seule la tige change."""
    def f(mot: str) -> list[str]:
        for a in tiges:
            r = [x for b in tiges if b != a and (x := tige(mot, a, b))]
            if r:
                return r
        return []
    return f


def M(*lignes: str):
    """Des formes entières, interchangeables à l'intérieur de chaque ligne."""
    d = defaultdict(list)
    for ligne in lignes:
        w = nfc(ligne).split()
        for a in w:
            d[a] += [b for b in w if b != a]

    def f(mot: str) -> list[str]:
        return next(([p + x for x in d[mot[len(p):]]] for p in ("", "وَ", "فَ", "أَ", "لَ") if mot.startswith(p) and mot[len(p):] in d), [])
    return f


def U(*paires: str):
    """Des formes entières, dans un seul sens : la première peut devenir les suivantes."""
    d = {nfc(p).split()[0]: nfc(p).split()[1:] for p in paires}
    return lambda mot: d.get(mot, [])


def sauf(regle, motif: str):
    """La règle, sauf si le résultat contient `motif`."""
    return lambda mot: [x for x in regle(mot) if not re.search(motif, x)]


# (nom, ce que la traduction doit contenir, règle)
GROUPES = [
    ("debout", "debout", T("قَائِم", "وَاقِف")),
    ("derrière", "derrière", M("خَلْفَ وَرَاءَ")),
    ("devant", "devant", M("أَمَامَ قُدَّامَ")),
    ("revenir", r"reven|revien|rentr|retourn", M("رَجَعَ عَادَ", "رَجَعَتْ عَادَتْ", "رَجَعَتِ عَادَتِ", "رَجَعْتُ عُدْتُ", "رَجَعْتَ عُدْتَ", "رَجَعْنَ عُدْنَ", "رَجَعْنَا عُدْنَا", "رَجَعُوا عَادُوا", "يَرْجِعُ يَعُودُ", "يَرْجِعَ يَعُودَ", "يَرْجِعْ يَعُدْ", "يَرْجِعُوا يَعُودُوا", "أَرْجِعُ أَعُودُ", "تَرْجِعُ تَعُودُ", "تَرْجِعْ تَعُدْ", "أَرْجِعْ أَعُدْ", "اِرْجِعْ عُدْ")),
    ("venir", r"\bven|vien", M("جَاءَ أَتَى حَضَرَ", "جَاءَتْ أَتَتْ حَضَرَتْ", "جَاءَتِ أَتَتِ حَضَرَتِ", "جِئْتُ أَتَيْتُ حَضَرْتُ", "جِئْتَ أَتَيْتَ حَضَرْتَ", "جَاءُوا أَتَوْا حَضَرُوا", "يَأْتِ يَجِئْ يَحْضُرْ", "يَأْتِي يَجِيءُ يَحْضُرُ")),
    ("échouer", "échou", M("فَشِلَ رَسَبَ أَخْفَقَ", "يَرْسُبْ يَفْشَلْ يُخْفِقْ", "تَرْسُبْ تَفْشَلْ تُخْفِقْ")),
    ("parler", r"\bparl", M("تَكَلَّمَ تَحَدَّثَ", "يَتَكَلَّمُ يَتَحَدَّثُ", "أَتَكَلَّمُ أَتَحَدَّثُ", "تَتَكَلَّمْ تَتَحَدَّثْ")),
    ("envoyer", "envoy", M("أَرْسَلَ بَعَثَ", "أَرْسَلْتُ بَعَثْتُ")),
    ("examen", "examen", M("الِاخْتِبَارِ الِامْتِحَانِ", "الِاخْتِبَارُ الِامْتِحَانُ", "الِاخْتِبَارَ الِامْتِحَانَ", "اِخْتِبَارُنَا اِمْتِحَانُنَا", "الِاخْتِبَارَيْنِ الِامْتِحَانَيْنِ")),
    ("chambre", r"chambre|pièce", T("غُرْفَ", "حُجْرَ")),
    ("maison", "maison", T("بَيْت", "مَنْزِل")),
    ("enfant", r"\benfants?\b", T("طِفْل", "وَلَد")),
    ("enseignant", r"enseignant|professeur|maître", T("مُدَرِّس", "مُعَلِّم")),
    ("professeur (titre)", "professeur", sauf(lambda t: next(([x] for a in ("مُدَرِّس", "مُعَلِّم") if (x := tige(t,a,"أُسْتَاذ"))), []), "ُون|ِين|َيْن")),
    ("étudiants", r"étudiants|élèves", M("الطُّلَّابُ الطَّلَبَةُ", "الطُّلَّابَ الطَّلَبَةَ", "الطُّلَّابِ الطَّلَبَةِ", "طُلَّابٌ طَلَبَةٌ", "طُلَّابًا طَلَبَةً", "طُلَّابٍ طَلَبَةٍ", "بِطُلَّابٍ بِطَلَبَةٍ")),
    ("célèbre", "célèbre", T("شَهِير", "مَشْهُور")),
    ("prix", r"prix|coût", T("ثَمَن", "سِعْر")),
    ("marcher", "march", M("مَشَى سَارَ", "مَشَيْتُ سِرْتُ", "مَشَيْنَا سِرْنَا", "يَمْشِي يَسِيرُ", "يَمْشِ يَسِرْ", "يَمْشِيَ يَسِيرَ", "تَمْشِيَ تَسِيرَ")),
    ("assis (état)", r"\bassise?s?\b", T("جَالِس", "قَاعِد")),
    ("s'asseoir", r"assis|assie|assey|assoi|asseoir", M("جَلَسَ قَعَدَ", "جَلَسَتْ قَعَدَتْ", "جَلَسَتِ قَعَدَتِ", "جَلَسْتُ قَعَدْتُ", "نَجْلِسُ نَقْعُدُ", "نَجْلِسْ نَقْعُدْ", "أَجْلِسُ أَقْعُدُ", "تَجْلِسَ تَقْعُدَ", "يَجْلِسْ يَقْعُدْ", "تَجْلِسِي تَقْعُدِي")),
    ("pourquoi", "Pourquoi", M("لِمَاذَا لِمَ")),
    ("avoir", r"\bai\b|\bas-tu\b|\ba\b|avons|avez", M("عِنْدِي لَدَيَّ", "عِنْدَكَ لَدَيْكَ", "عِنْدَهَا لَدَيْهَا", "عِنْدَهُ لَدَيْهِ", "عِنْدَنَا لَدَيْنَا")),
    ("mais", r"\bmais\b", lambda t: [t[2:]] if re.match("وَل[\u064e\u0670]كِن[\u064e\u0650]\u0651", t) else ["وَ" + t] if re.match("ل[\u064e\u0670]كِن[\u064e\u0650]\u0651", t) else []),
    ("faim", "faim", M("جَوْعَانُ جَائِعٌ", "جَوْعَانَ جَائِعًا", "جَوْعَى جَائِعَةٌ")),
    ("paresseux", "paresseu", U("كَسْلَانُ كَسُولٌ", "الْكَسْلَانُ الْكَسُولُ", "الْكَسْلَانِ الْكَسُولِ", "بِكَسْلَانَ بِكَسُولٍ", "كَسْلَانَ كَسُولًا")),
    ("célibataire", "célibataire", U("عَزَبٌ أَعْزَبُ")),
    ("meilleur", "meilleur", U("أَحْسَنُ أَفْضَلُ خَيْرٌ")),
    ("banque", "banque", U("الْمَصْرِفُ الْبَنْكُ")),
    ("gens", r"\bgens\b", U("الْقَوْمُ النَّاسُ", "الْقَوْمَ النَّاسَ", "بِالْقَوْمِ بِالنَّاسِ")),
    ("voir", r"\bvu\b", M("رَأَيْتُ شَاهَدْتُ", "رَأَيْتَ شَاهَدْتَ")),
    ("étudie", r"^Étudie", U("تَعَلَّمْ اُدْرُسْ", "تَعَلَّمِ اُدْرُسِ")),
    ("réussir", "réuss", U("يُفْلِحُونَ يَنْجَحُونَ", "يُفْلِحُوا يَنْجَحُوا", "يُفْلِحَ يَنْجَحَ", "يُفْلِحْ يَنْجَحْ")),
    ("journal", r"journa", U("الصُّحُفُ الْجَرَائِدُ", "الصُّحُفَ الْجَرَائِدَ", "صَحِيفَةٍ جَرِيدَةٍ")),
    ("dictionnaire", "dictionnaire", T("مُعْجَم", "قَامُوس")),
    ("content", r"content|ravi|heureu", T("مَسْرُور", "سَعِيد", "فَرِح")),
    ("devenir", r"deven", M("صَارَ أَصْبَحَ", "صَارَتْ أَصْبَحَتْ", "أَصْبَحْتُ صِرْتُ", "أَصْبَحُوا صَارُوا")),
    ("savoir", r"\bsu\b", M("عَرَفْتُ عَلِمْتُ")),
    ("serpent", "serpent", U("الْحَيَّةَ الثُّعْبَانَ")),
    ("anglais", "anglai", lambda t: [t.replace("كِلِيز", "جِلِيز")] if "نْكِلِيز" in t else [t.replace("جِلِيز", "كِلِيز")] if "نْجِلِيز" in t else []),
]
FAMILLE = r"frère|sœur|\bfils\b|\bfilles?\b|oncle|tante|père|mère|portes"
# Versets, ḥadīths, définitions, et une odeur (elle ne « vient » pas comme une personne : pas de حَضَرَ) : jamais touchés.
TELS_QUELS = set("""
    ajroumiya.l05.grammar-5#8 ajroumiya.l11.grammar-5#10 ajroumiya.l11.grammar-8#11 ajroumiya.l11.grammar-9#10 medine-t2.l06.vocab-4#13
    medine-t2.l19.vocab-5#11 medine-t2.l26.grammar-6#11 medine-t2.l26.practice-8#9 medine-t2.l29.practice-1#6 medine-t2.r04.vocab-5#13
    medine-t3.l01.grammar-6#9 medine-t3.l10.practice-3#ecrire-1 medine-t3.l13.practice-5#10 medine-t3.l14.grammar-4#12 medine-t3.l14.practice-2#10
    medine-t3.l14.practice-3#10 medine-t3.l15.practice-4#10 medine-t3.l15.practice-4#2 medine-t3.l15.practice-5#12 medine-t3.l15.practice-6#10
    medine-t3.l15.practice-6#9 medine-t3.l16.practice-1#7 medine-t3.l17.dialogue-2#11 medine-t4.l01.vocab-3#13 medine-t4.l06.practice-6#7
    medine-t4.l10.practice-2#8 medine-t4.l11.practice-6#9 medine-t4.l13.practice-4#8 medine-t4.l15.practice-2#10 medine-t4.l15.practice-6#10
    medine-t4.l16.practice-3#9
""".split())
IMPOSE = r"\bMets\b|Transform|Fais entrer|Ajoute|Écris la phrase|Dis la même|Remplace|même chose|\b[Aa]vec\b|comme|Complète|[Ee]mploie|[Uu]tilise"


def permis(nom: str, condition: str, fr: str) -> bool:
    if nom == "avoir" and re.search(FAMILLE, fr):  # le livre : لِي أَخٌ, pas عِنْدِي ; les portes d'une école : لَهَا
        return False
    if nom == "maison" and "Allah" in fr or nom == "parler" and re.search("langues|français", fr):
        return False
    return bool(re.search(condition, fr))


def variantes(x: dict) -> list[str]:
    if x["id"] in TELS_QUELS:
        return []
    fr = L.texte(x.get("fr")) + " " + L.propre(x.get("hint"))
    consigne = L.propre(x.get("instruction"))
    if x.get("question"):
        if re.search(IMPOSE, consigne + " " + L.propre(x.get("hint"))):
            return []
        fr += " " + consigne
    impose = {m for z in re.findall(r"[(\[][^)\]]*[)\]]", fr) for m in nu(z).split()}
    impose |= {m[2:] for m in impose if m.startswith("ال")}
    cle = nfc if x.get("harakat") else nu
    vus, r = {cle(a) for a in x["answers"]}, []
    for nom, condition, regle in GROUPES:
        if not permis(nom, condition, fr):
            continue
        for phrase in (x["answers"] + r)[:60]:
            mots = phrase.split(" ")
            choix = []
            for k, mot in enumerate(mots):
                m = re.match(r"^(.*?)([.،:!؟…]*)$", nfc(mot))
                autres = [] if k and mots[k - 1] == "يَا" and nom.startswith(("enseignant", "professeur")) else regle(m[1])
                if {nu(m[1]), nu(m[1]).removeprefix("ال")} & impose:
                    autres = []
                choix.append([a + m[2] for a in autres])
            for z in range(max(map(len, choix), default=0)):
                t = nfc(" ".join(c[min(z, len(c) - 1)] if c else mot for c, mot in zip(choix, mots)))
                if cle(t) not in vus:
                    vus.add(cle(t))
                    r.append(t)
    return r[:MAXIMUM]


# Le pronom sujet, écrit ou non : « J'ai salué Aḥmad », سَلَّمْتُ عَلَى أَحْمَدَ ou أَنَا سَلَّمْتُ عَلَى أَحْمَدَ. Dans l'ordre des tableaux de conjugaison.
PRONOMS = "أَنَا نَحْنُ أَنْتَ أَنْتِ أَنْتُمَا أَنْتُمْ أَنْتُنَّ هُوَ هِيَ هُمَا هُمَا هُمْ هُنَّ".split()
SUJETS = [(r"(moi, )?(je |j['’])", {0}), (r"nous ", {1}), (r"(toi, )?tu ", {2, 3}), (r"vous ", {4, 5, 6}), (r"il ", {7}), (r"elle ", {8}),
          (r"ils ", {9, 11}), (r"elles ", {10, 12}), (r"(eux|elles) deux ", {9, 10})]
IMPERSONNEL = (r"il (n['’]y a|y a|faut|ne faut|fallait|fait|convient|ne convient|suffit|reste|manque|semble|me semble|pleut|a plu|existe|se peut|s['’]agit|"
               r"est (interdit|permis|possible|obligatoire|défendu|nécessaire|bon|mieux|préférable|temps|facile|difficile|recommandé|déconseillé)\b)")
PARTICULES = {"مَا", "لَمْ", "لَنْ", "لَا", "قَدْ", "سَوْفَ", "لَمَّا"}
COLLES = "هُ|هَا|هُمَا|هُمْ|هُنَّ|كَ|كِ|كُمَا|كُمْ|كُنَّ|نِي"
SUJET_DIT = nfc("[\u064f\u064c]\u0651?$|ُونَ$|َانِ$|ُوهُ$|ُوهَا$|^(أَبُو|أَخُو|ذُو)|^(أَبِي|أُمِّي|أَخِي|أُخْتِي|زَمِيلِي|زَمِيلَتِي|صَدِيقِي)$")
FORMES: dict[str, set[int]] = {}


def personnes(mot: str, avant: list[str]) -> set[int]:
    """Les personnes que ce verbe peut dire (vide : ce n'est pas un verbe connu)."""
    if not FORMES:
        for v in json.loads((L.CONTENU / "conjugaison.json").read_text(encoding="utf-8"))["verbs"]:
            for temps in ("past", "present"):
                for n, forme in enumerate(v[temps]):
                    FORMES.setdefault(nfc(forme), set()).add(n)
    m = nfc(re.sub("[.،؟!:]+$", "", mot))
    if m in PRONOMS or re.match("عِنْد|لَدَي|عَلَي|إِلَي", m):  # le pronom est déjà là ; « j'ai » n'est pas un verbe
        return set()
    k = set(FORMES.get(m, set())) | (FORMES.get(m[2:], set()) if m.startswith("سَ") else set())
    if k:
        return k
    if z := re.search(f"[\u0652\u0651](تُ|تَ|تِ|تُمَا|تُمْ|تُنَّ|نَا)({COLLES})?$", m):
        return {{"تُ": 0, "نَا": 1, "تَ": 2, "تِ": 3, "تُمَا": 4, "تُمْ": 5, "تُنَّ": 6}[z[1]]}
    outils = set(avant) & (PARTICULES - {"مَا", "قَدْ"})
    if outils or m.startswith("سَ"):
        p = m if outils else m[2:]
        if p.endswith("نِي"):  # « me » (تَجِدُنِي) ou un féminin (تَحْزَنِي) : on ne tranche pas
            return set()
        pluriel, duel = re.search("ُوا$|ُونَ$|َوْا$|َوْنَ$", p), re.search("ا$|انِ$", p)
        if p[0] in "أآ":
            return {0}
        if p[0] == "ن":
            return {1}
        if p[0] == "ي":
            return {11} if pluriel else {9} if duel else {12} if re.search("\u0652نَ$|ينَ$|ونَ$", p) else {7}
        if p[0] == "ت":
            return {5} if pluriel else {4, 10} if duel else {3} if re.search("ِي$|ِينَ$", p) else {6} if re.search("\u0652نَ$", p) else {2, 8}
    z = re.match(f"(.*?)({COLLES}|نَا)$", m)
    return set(FORMES.get(nfc(z[1]), set())) if z else set()


def avec_pronom(x: dict) -> list[str]:
    fr = L.texte(x.get("fr")).strip()
    if x["id"] in TELS_QUELS or x.get("ask") == "audio" or x.get("sentence") or "→" in fr:
        return []
    debut = re.sub(r"^(non|oui|si)[,.!]? ", "", fr.lower().lstrip("« "))
    if re.search(r"pronom|[Éé]cris (le|ce|ces) verbe|au passé|au futur|présent|impératif|forme", L.propre(x.get("instruction"))) or re.match(IMPERSONNEL, debut):
        return []
    sujet = next((k for motif, k in SUJETS if re.match(motif, debut)), set())
    cle = nfc if x.get("harakat") else nu
    vus, r = {cle(a) for a in x["answers"]}, []
    for a in x["answers"][:40]:
        m = re.match("(لَا[،.] |نَعَمْ[،.] |بَلَى[،.] )?(.*)$", nfc(a))
        mots, i = m[2].split(" "), 0
        while i < len(mots) - 1 and mots[i] in PARTICULES:
            i += 1
        k = personnes(mots[i], mots[:i]) & sujet
        if not k or len(mots) == 1 and x.get("ask") == "question" and not fr.endswith("."):
            continue
        if min(k) > 6 and any(re.search(SUJET_DIT, re.sub("[.،؟!:]+$", "", z)) for z in mots[i + 1:i + 4]):
            continue  # le sujet est déjà dit : أَرَادَ حَامِدٌ, ذَهَبَتْ أُمُّ إِبْرَاهِيمَ
        pronom, reste = PRONOMS[min(k)], m[2]
        if re.match("ا[\u0650\u064f]", reste):  # la hamza de liaison tombe : أَنَا اشْتَرَيْتُ
            reste, pronom = "ا" + reste[2:], {"أَنْتُمْ": "أَنْتُمُ", "هُمْ": "هُمُ"}.get(pronom, pronom)
        t = nfc((m[1] or "") + pronom + " " + reste)
        if cle(t) not in vus:
            vus.add(cle(t))
            r.append(t)
    return r


def ajouter(texte: str, ident: str, plus: list[str]) -> str:
    """Ajoute les réponses dans `answers` sans toucher au reste du fichier."""
    debut = texte.index(f'"id": "{ident}"')
    o = k = texte.index("[", texte.index('"answers"', debut))
    profondeur, chaine = 0, False
    while True:
        c = texte[k]
        if chaine:
            if c == "\\":
                k += 1
            elif c == '"':
                chaine = False
        elif c == '"':
            chaine = True
        elif c in "[]":
            profondeur += 1 if c == "[" else -1
            if not profondeur:
                break
        k += 1
    vieux = texte[o:k + 1]
    liste = [json.dumps(t, ensure_ascii=False) for t in json.loads(vieux) + plus]
    if "\n" in vieux:
        marge, fin = re.search(r'\n(\s*)"', vieux)[1], re.search(r"\n(\s*)\]$", vieux)[1]
        neuf = "[\n" + ",\n".join(marge + t for t in liste) + "\n" + fin + "]"
    else:
        espace = " " if vieux.startswith("[ ") else ""
        neuf = "[" + espace + ", ".join(liste) + espace + "]"
    return texte[:o] + neuf + texte[k + 1:]


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--cours", help="un cours ou un chapitre : medine-t4, medine-t4/l15")
    p.add_argument("--ecrire", action="store_true")
    a = p.parse_args()
    questions = reponses = 0
    for f in sorted(L.CONTENU.glob("*/*/*.json")):
        if a.cours and not str(f.relative_to(L.CONTENU)).startswith(a.cours.rstrip("/") + "/"):
            continue
        texte = f.read_text(encoding="utf-8")
        d = json.loads(texte)
        for x in d.get("screens", []) if isinstance(d, dict) else []:
            if x["type"] != "typing" or not x.get("answers") or not x.get("fr") or x.get("ask") == "audio" or x.get("sentence"):
                continue
            plus = variantes(x) if " " in x["answers"][0] else []
            plus += avec_pronom({**x, "answers": x["answers"] + plus})
            if plus:
                questions, reponses = questions + 1, reponses + len(plus)
                print(f"{x['id']} | {L.texte(x['fr'])} | {x['answers'][0]} → " + " / ".join(plus))
                texte = ajouter(texte, x["id"], plus)
        if a.ecrire:
            f.write_text(texte, encoding="utf-8")
    print(f"{questions} questions, {reponses} réponses {'ajoutées' if a.ecrire else 'proposées'}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
