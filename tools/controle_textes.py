#!/usr/bin/env python3
"""Contrôle des textes affichés dans les cours (tous les niveaux d'un coup, 5 secondes).

Usage : python3 tools/controle_textes.py [--strict]   (--strict : code de sortie 1 s'il y a une erreur ; lancé par la CI)

1. Notes de travail : un texte de l'app s'adresse à quelqu'un qui n'a que l'app. Il ne parle pas du
   support du professeur (PDF, diapositive, page, « leçon N »), de ce qu'on a trouvé ailleurs (« le
   professeur ne le traduit pas, le sens est celui des dictionnaires ») ni de ce qu'on a laissé de côté
   (« il n'y a pas d'exercice dessus »). Ces remarques se notent dans `docs/sources-….md`.
2. Renvois : « chapitre N » est le numéro **affiché** (`number` / `label` de `chapter.json`), pas le
   dossier. Le chapitre doit exister et être déjà passé, sauf si le texte l'annonce (« tu verras »…).
3. Numéros : « la phrase 8 » ne veut rien dire si l'écran ne numérote pas ses phrases.
4. Arabe : deux passages `{ar|…}` que seule une espace sépare s'affichent comme un seul, de droite à gauche. Bien pour une racine
   (`{ar|ك} {ar|ت} {ar|ب}`) ou un couple passé et présent ; sinon, un mot ou un signe entre eux.
5. Exercices « réponds » (`typing`, `ask: question`) : `fr` s'affiche sous la bonne réponse, c'est donc **sa** traduction, pas celle de la
   question ni celle du verbe de départ (« il est parti » sous {ar|يَنْصَرِفُ}). 232 corrigées le 25 décembre.
6. Ordre mélangé : l'app mélange les réponses, les étiquettes à placer et les cartes à ranger. Une explication cite donc les mots, jamais
   leur place (« la deuxième phrase est fausse », « les trois premiers ont le tanwin »). 42 corrigées le 26 décembre.
7. Réglages : un cours ne renvoie pas aux Paramètres, un réglage peut changer ou disparaître (une fiche en citait un, retiré la veille).
8. Tableaux à remplir : une case « présent » ou « impératif » accepte toutes les formes justes que connaît `conjugaison.json`
   ({ar|اِقْشَعِرَّ}, mais aussi {ar|اِقْشَعْرِرْ}). Quatre cases en refusaient une.
9. Termes de grammaire : un seul nom français par notion, celui que le cours explique. Un synonyme venu d'un autre manuel (« attribut » pour
   « prédicat ») fait croire à l'élève que c'est autre chose. 70 textes corrigés le 26 décembre, liste `TERMES`.
10. Longueur : une bonne réponse une fois et demie plus longue que toutes les autres se devine sans réfléchir. Le détail va dans
   l'explication, ou une mauvaise réponse est étoffée (en restant clairement fausse). Un millier de questions corrigées le 26 décembre. La
   dernière ligne mesure l'astuce « cliquer sur la plus longue » : elle gagnait 60 % des questions, elle ne doit plus dépasser la moitié.
11. Intentions (« L'alphabet arabe » et ses textes d'interface) : ce que l'utilisateur demande dans une consigne (rassurer, avancer pas à pas) se
   vit, il ne s'écrit pas. Ni « une par une », ni « prends ton temps », ni annonce de la suite (« Ensuite : … », « tu la verras plus tard »).
   Règle de l'utilisateur, 28 décembre, « pour tout le temps ».
12. Mots arabes en lettres latines, prénoms et noms propres compris : écrits pour qu'un Français les lise juste, « kitāboune », « -oune », « soukoūn »,
    « Yoūssouf » (un « s » seul entre deux voyelles se lirait « z »), « Khālid », comme dans « L'alphabet arabe » ; jamais « kitābun » ni « -un », qu'il lirait « 1 »
    (règle de l'utilisateur, 31 décembre et 1er janvier). Une voyelle longue porte une barre, jamais un accent circonflexe (sur le « u » seul : « oū ») ; les lettres
    lourdes, un point dessous, « ḍḥ » pour {ar|ظ}, même dans « ḍamma » (et « fatḥa », avec le ḥ) : règle du 2 janvier. Contrôlé aussi dans « L'alphabet arabe » et `strings.xml`. Une traduction de verset recopiée garde les noms du site (« Musa », « Yusuf »). Le champ `translit`
    garde l'écriture savante : l'app la récrit elle-même (`FrenchReading`).
13. Prononciation : on dit comment une lettre se prononce, jamais comment elle ne se prononce pas (« Elle se dit « ou », jamais « u » » : « dire que ça se prononce « ou »
    suffit largement », règle de l'utilisateur, 1er janvier). Une lettre muette, un soukoûn ou un geste « sans la voix » se disent, eux.
14. Manches de 60 secondes : aucun texte ne dit combien il y a de questions (demande de l'utilisateur, 1er janvier) ; l'élève ne l'apprend qu'en répondant à toutes.
"""
import json, pathlib, re, sys, unicodedata

RACINE = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"
NOTES = [
    (r"\bPDF\b|[Dd]iapo(?:sitive)?s?\b|\bpages? \d", "parle du support du professeur (PDF, diapositive, page)"),
    (r"\b(?:leçons?|cours) \d", "« leçon N » / « cours N » : l'app dit « chapitre N »"),
    (r"\bl'app\b|\bl'APK\b", "parle de l'app : écrire « ici »"),
    (r"(?:sans|cités? sans) (?:la |le |les )?tradu(?:ction|ire)\b|\bne (?:la |le |les )?traduit (?:pas|ni)\b",
     "dit qu'il manque une traduction : la donner si elle est sûre, sinon ne rien dire"),
    (r"(?:celui|ceux) des dictionnaires\b|\bselon la grammaire\)", "dit d'où vient le sens ou la vocalisation"),
    (r"[Ee]n plus du professeur|hors du livre|pas un passage du livre", "compare le texte au support"),
    (r"dans le tableau du professeur\)|comme dans le tableau du professeur|ce que donne le tableau du professeur|"
     r"[Ll]e professeur ne donne (?:ici )?que (?:l'exemple|\w+ exemples)", "compare le texte au support"),
    (r"on l'adapte\b|[Ll]a correction (?:puisse|sache)|pas d'exercice dessus|en faire d'exercice|fait pas d'exercice|[Aa]ucun exercice (?:de ce cours|ne porte|ne le porte)",
     "parle de la fabrication des exercices"),
    (r"\bTODO\b|à trancher|\brelecteurs?\b|\b(?:Précision|Explication) d'oral|on (?:a pris|prend)(?: ici)? un (?:verbe|exemple)|"
     r"n'a pas de carte|[Ll]a carte ne garde|a été ajoutée? :|croix rouge", "note de travail"),
    (r"\bParamètres\b|\b[Rr]églages?\b", "renvoie à un réglage de l'app, qui peut changer ou disparaître"),
]
TERMES = [
    (r"\battributs?\b", "prédicat"),
    (r"\b[Ss]uffixes?\b|\b[Pp]réfixes?\b", "pronom affixe (tome 1), pronom collé, lettre du présent, terminaison"),
    (r"\bpronoms? (?:attachés?|séparés?)\b", "pronom collé, pronom isolé"),
    (r"\b[Nn]oms? appelés?\b(?! \{ar)", "nom interpellé"),
    (r"\b(?:le|un|son|du) remplaçant\b(?! du sujet)", "substitutif ({ar|الْبَدَلُ}), substitut du sujet"),
    (r"\blettres? de maladie\b", "lettre défectueuse"),
    (r"\bverbes? assimilés?\b", "verbe {ar|مِثَالٌ}"),
    (r"\bnoms? d'agents?\b|\bnoms? de patients?\b", "participe actif, participe passif"),
    (r"\bradica(?:l|le|ux|les)\b", "lettre de la racine"),
    (r"\bcompléments? d[eu] nom\b(?! d)", "second terme de l'annexion"),
]
NOTES += [(motif, f"terme de grammaire que le cours n'explique pas ; le nom habituel : {nom}") for motif, nom in TERMES]
INTENTIONS = [
    (r"\bune? par une?\b(?!\s*mot)|\bpas à pas\b|\bpetit à petit\b|\bpeu à peu\b|\bsans (?:se|te) presser|\b[Pp]rends ton temps|\b[Pp]as de panique|"
     r"\b[Nn]e t'inquiète|\b[Rr]assure-toi|\b[Nn]ormal\b|\b[Pp]as parfait|\b[Tt]u y es presque|\bfaciles?\b|\bjamais tout(?:es)?\b", "une intention : elle doit se sentir, pas s'écrire"),
    (r"^Ensuite\b|\bprochaine leçon\b|\btu (?:le |la |les )?(?:verras|apprendras|découvriras)\b|\bbientôt\b|(?<!de plus en )\bplus tard\b(?!$)|\bt'attend(?:ent)?\b|"
     r"\b[Ii]l (?:te )?reste\b(?! ouvert| près| clair)", "annonce la suite"),
]
PAS_COMME_CA = re.compile(
    r"(?:\b[Jj]amais|\bet non(?: pas)?|, (?:non|pas)|\b[Cc]e n'est pas(?: le| la| un| une)?) «|\b[Ll]e français n'a pas\b|\bn'existe pas en français\b")
SE_PRONONCE = re.compile(r"\b(?:se (?:dit|lit|prononce)|prononc\w+|son de|au son)\b")
NOMBRE_DE_QUESTIONS = re.compile(r"\b(?:20|[Vv]ingt)\b|%\d?\$?d questions?\b|\bsur %")
# Un mot arabe se reconnaît à l'un de ces signes ; ceux qui n'en ont pas sont nommés un par un.
MOT_ARABE = re.compile(r"[\w'·-]*[āīūĀĪŪʿʾḥṣḍṭẓḤṢḌṬẒ][\w'·-]*")
A_LA_FRANCAISE = [
    (r"[ẓẒ]", "« ḍḥ »"), (r"[ōŌ]", "« oū », la barre sur le « u » seul"), (r"(?<![oO])[uUūŪ]", "« ou », « oū »"), (r"[sS]h", "« ch »"), (r"(?<![dD])[jJ]", "« dj »"),
    (r"(?<!ʿ)a[yw](?![aāiīoeéw])", "« aï », « aou »"), (r"[aāiīïoūe][sṣ](?=[aāiīïoū])", "« ss » entre deux voyelles"),
]
# Un mot arabe ne porte jamais d'accent circonflexe (« Jâhiliyah » vient d'une traduction de verset recopiée) ; les mots français qui en ont un, par leur début. Un mot français qui manque s'ajoute ici.
CHAPEAU = re.compile("[âîûÂÎÛ]")
CIRCONFLEXE = re.compile(r"[\w'·]*[âîûÂÎÛ]\w*")
CIRCONFLEXE_FRANCAIS = re.compile(
    r"(?:\w*')?(?:Jâhiliyah\b|(?:ré|dis|com|re)?(?:ap)?paraît|(?:re|mé)?connaît|(?:dé|com)?plaît|(?:re)?naît|(?:ac|dé)?croît|maîtr|(?:dé|en|ren)?chaîn|(?:en|r?ent)?traîn|traîtr|boît|aîné|dîn|abîm|(?:ra)?fraîch|îles?\b|"
    r"cloître|faîte|ânes?\b|ânon|âg[eé]|âmes?\b|âpre|grâce|disgrâce|bâti|bâton|bâill|re?lâch|lâch|châti|blâm|hât(?:e|é|a|i)(?!ni)|râl|mâles?\b|mâch|fâch|gât|dégât|pât[eéi]|pâl|château|tâch|câbl|crâne|théâtr|plâtr|"
    r"idolâtr|(?:dé)?goût|coût|jeûn|sûr|dûe?s?\b|brûl|mûr|bûch|embûche|août|croût|voût|soûl|flût|affût|fût\b|eût\b|\w+[âîû](?:mes|tes)\b|\w+[aâ]tres?\b)", re.I)
SANS_SIGNE = [
    (r"(?<![\w*])-(?:un|in|an)\b", "« -oune », « -ine », « -ane »"), (r"\b[Ss]hadda\b", "« chadda »"), (r"\b[Mm]ushtaq\b", "« mouchtaq »"),
    (r"\blay(?:sa|ta)\b|\blaïsa\b", "« laïssa », « laïta »"), (r"\b[Tt]humma\b", "« thoumma »"), (r"\b[Ss][āa]kin\b", "« sākine »"), (r"\b[Mm]adrasa", "« madrassa »"),
    (r"\b[Mm]oudarris(?!s)", "« moudarrissoune »"), (r"\b[Ss]unna\b", "« Sounna »"), (r"(?!Ḥidjāzīs)\b\w*[āīū]s\b", "« ss » au bout d'un mot : « Idrīss »"),
    (r"\b(?:Zayd|Zaynab|Umm|Muslim|Zuhayr|Zubayr|Anas|Najd|Rajab|Quraysh|Hurayra|Ruqayya|Hubal|Jahannam|Bayram|Burda|Kulthoum|Yoūsouf|Oūsāma|Ousāma|Moūsā)\b", "un prénom à la française"),
    (r"\b(?:[Ff]atha|[Dd]amma)(?:s|tayn)?\b", "« fatḥa », « ḍamma »"), (r"\b(?:[Tt]anwins?|[Ss]arf(?!-\d)|[Nn]ahw|[Hh]arakat|[Ww]asl)\b", "« tanwīn », « ṣarf », « naḥw », « ḥarakāt », « waṣl »"),
]
PLUS_TARD = re.compile(r"\bverra|\bverras|retrouveras|étudieras|découvriras|apprendras|\bauras\b|plus tard|plus loin|"
                       r"viendra|prochain|\bsera(?:it)?\b|\bseront\b|suivant|à venir|annonce|\bvoir l")
PHRASE = re.compile(r"\b[Pp]hrases? (\d+)((?:(?:, | et | à )\d+)*)(?! ?:)")
SUITE = re.compile(r"(\+ )?(\{ar\|[^}]*\}(?: \{ar\|[^}]*\})+)( \+)?")
RENVOI = re.compile(r"\b(chapitres?|[Rr]évision) (\d+)((?:(?:, | et | à | ou )\d+)*)")

def lire(f): return json.loads(f.read_text(encoding="utf-8"))

rangs, chapitres = {}, {}          # (niveau, « Chapitre 3 ») -> place dans le cours ; (niveau, dossier) -> sa place
for niveau in lire(RACINE / "course.json")["levels"]:
    for place, d in enumerate(lire(RACINE / niveau / "level.json")["chapters"]):
        ch = lire(RACINE / niveau / d / "chapter.json")
        chapitres[niveau, d] = place
        rangs[niveau, ch.get("label") or f"Chapitre {ch['number']}"] = place

def textes(o, ou):
    """Chaque texte, avec l'identifiant le plus proche (écran, élément ou activité)."""
    if isinstance(o, dict):
        ou = o.get("id") if isinstance(o.get("id"), str) else ou
        for k, v in o.items():
            if k != "source": yield from textes(v, ou)   # « source » n'est jamais affiché
    elif isinstance(o, list):
        for v in o: yield from textes(v, ou)
    elif isinstance(o, str): yield ou, o

def dits(o, ou, cle=""):
    """Chaque texte français affiché, sans l'arabe ni l'écriture savante de `translit`."""
    if isinstance(o, dict):
        ou = o.get("id") if isinstance(o.get("id"), str) else ou
        for k, v in o.items(): yield from dits(v, ou, k)
    elif isinstance(o, list):
        for v in o: yield from dits(v, ou, cle)
    elif isinstance(o, str) and cle not in ("source", "translit", "ar", "id", "introduces", "image") and not re.match(r"[a-z]{1,8}:\S+$", o): yield ou, re.sub(r"\{ar\|[^}]*\}", "◆", o)

def mal_ecrits(t):
    """Les mots arabes qu'un Français lirait de travers : (le passage, comment l'écrire)."""
    for m in MOT_ARABE.finditer(t):
        mot = re.sub(r"^(?:[Qq]u'|quasi-)", "", m[0])
        if mot.lower() in ("fatḥatayn", "ḍammatayn"): continue  # le nom du signe, comme « kasratayn »
        for motif, bien in A_LA_FRANCAISE:
            if re.search(motif, mot):
                yield m, bien
                break
    for motif, bien in SANS_SIGNE:
        for m in re.finditer(motif, t): yield m, bien
    for m in CIRCONFLEXE.finditer(t) if CHAPEAU.search(t) else ():
        if not CIRCONFLEXE_FRANCAIS.match(m[0]) or m[0] == "âne" and t[max(0, m.start() - 1):m.start()] == "-": yield m, "une barre, « ā », « ī », « oū »"

def cases_lues(o, ou):
    """Les cases des colonnes « Lecture » et « Se prononce » : rien n'y rappelle l'écriture savante, « zaydun » par exemple."""
    if isinstance(o, dict):
        ou = o.get("id") if isinstance(o.get("id"), str) else ou
        for i in [i for i, h in enumerate(o.get("header") or []) if re.fullmatch(r"Lecture|(?:Se|On) prononce|Se lit", h)] if o.get("type") == "table" else ():
            for r in o["rows"]: yield ou, re.sub(r"\{ar\|[^}]*\}|\*\*", "", r[i])
        for v in o.values(): yield from cases_lues(v, ou)
    elif isinstance(o, list):
        for v in o: yield from cases_lues(v, ou)

def montre(t):
    """Le numéro qu'un texte affiche : « (5) … », « 5. … », une case « 5 », « Phrase 5 : … »."""
    m = re.match(r"\**(?:\(?(\d{1,2})[).]|(\d{1,2})\**$|Phrase (\d{1,2}) :)", t)
    return m and int(m[1] or m[2] or m[3])

def mal_separes(m):
    """Vrai si ces passages arabes collés ne forment ni une suite de lettres, ni un couple passé et présent."""
    mots = re.findall(r"\{ar\|([^}]*)\}", m[2])
    if all(len(re.sub("[\u064b-\u0652\u0670]", "", x)) == 1 for x in mots): return len(mots) == 2 and bool(m[1] or m[3])
    return not (len(mots) == 2 and mots[1].startswith(("يَ", "يُ")))

def traduit_la_question(e):
    """Vrai si `fr`, montré sous la bonne réponse, est visiblement la traduction d'autre chose."""
    fr, consigne = (re.sub(r"\{ar\|[^}]*\}", "", e.get(c) or "").replace("\u00a0", " ").strip() for c in ("fr", "instruction"))
    if bool(re.search(r"\?(?: ?\([^)]*\))?$", fr)) != e["answers"][0].strip().endswith("؟"): return True
    if "؟" not in e["answers"][0] and re.search(r"\?.*\w", fr): return True   # « Que veut-il ? Un stylo. »
    return bool(re.match(r"(?:il|elle) (?:a|s'est|s'en est|est devenu|est parti)\b(?!.*→)", fr)
                and re.search(r"\b(?:présent|impératif|nom d'action|participe|pluriel)\b|la mesure de", consigne) and "passé" not in consigne)

RANG = r"(?:(?:premi[eè]re?|deuxième|seconde?|troisième|quatrième|derni[eè]re?)s?|[1-9](?:ᵉʳ|ʳᵉ|ᵉ))"
PLACE = {
    "question": rf"\b{RANG} (?:phrase|réponse|proposition|option|choix)|\b[Ss]eule? la? ?(?:le )?premi[eè]re?\b",
    "sort": rf"\b{RANG} (?:phrase|réponse|carte)|\b(?:deux|trois|quatre|cinq|six) (?:premi|derni)[eè]re?s\b(?! lettres)|\b[Dd]ans la {RANG},",
    "fill_gap": r"\b(?:deux|trois) premi[eè]re?s\b(?! lettres| phrases)",
}
PLACE |= {"multi": PLACE["question"], "match": PLACE["sort"], "memory": PLACE["sort"]}

def montre_une_place(e):
    """Le passage de l'explication qui désigne une réponse par sa place, alors que l'app mélange les réponses."""
    if e["type"] not in PLACE or e.get("shuffle") is False: return None
    return re.search(PLACE[e["type"]], (e.get("explain") or "").replace("\u00a0", " "))

nfc = lambda t: unicodedata.normalize("NFC", t)
choix = lambda c: c.get("fr") or c["ar"]
def longueurs(e):
    """Signes affichés de chaque réponse, sans les voyelles de l'arabe."""
    return [len(re.sub(r"\{ar\||[}\u064b-\u0652\u0670*]", "", choix(c))) for c in e["choices"]]

def trop_longue(e):
    """La bonne réponse se voit-elle à sa longueur ?"""
    autres = longueurs(e)
    juste = autres.pop(e["answer"])
    return juste >= 1.5 * max(autres) and juste - max(autres) >= 8

def gagne(e):
    """Chance de gagner en choisissant la plus longue réponse."""
    tailles = longueurs(e)
    return (tailles[e["answer"]] == max(tailles)) / tailles.count(max(tailles))

VERBES = {nfc(v["past"][7]): v for v in lire(RACINE / "conjugaison.json")["verbs"]}

def formes_refusees(e):
    """Cases d'un tableau de conjugaison qui refusent une forme juste : (verbe, formes manquantes)."""
    for ligne in e.get("rows", []):
        cases = ligne["cells"]
        verbe = VERBES.get(nfc(cases[0].get("given") or cases[0]["answers"][0]))
        for colonne, case in zip(e["columns"], cases) if verbe else ():
            temps, personne = ("present", 7) if "مُضَارِع" in colonne else ("imperative", 0) if "أَمْر" in colonne else (None, 0)
            acceptees = {nfc(x) for x in case.get("answers", [])}
            if not temps or not verbe.get(temps) or nfc(verbe[temps][personne]) not in acceptees: continue   # passif, mesure
            autres = verbe.get("variants", {}).get(f"{temps}.{'huwa' if personne else 'anta'}", [])
            if manque := [x for x in autres if nfc(x) not in acceptees]: yield cases[0].get("given"), manque

def niveau_vise(avant, apres, niveau):
    """« tome 3, chapitre 7 », « au tome 4 (chapitre 7) », « chapitre 4 de la Morphologie 1 » ; sinon, le même cours."""
    avant = re.sub(r"\([^()]*\)", "", avant).split(". ")[-1]
    noms = re.findall(r"tome (\d)|Morphologie (\d)", avant) or re.findall(r"^.{0,12}?(?:tome (\d)|Morphologie (\d))", apres)
    if not noms: return niveau
    tome, morpho = noms[-1]
    return f"medine-t{tome}" if tome else f"sarf-{morpho}"

erreurs = []
astuce = []
fichiers = [(None, None, RACINE / "course.json")] + [(n, None, RACINE / n / "level.json") for n in dict.fromkeys(n for n, _ in chapitres)]
fichiers += [(n, ici, f) for (n, d), ici in chapitres.items() for f in sorted((RACINE / n / d).glob("*.json"))]
for niveau, ici, f in fichiers:
    contenu = lire(f)
    for e in contenu.get("screens", []) if isinstance(contenu, dict) else []:
        if e["type"] == "typing" and e["ask"] == "question" and e.get("answers") and traduit_la_question(e):
            erreurs.append(f"{f.relative_to(RACINE)} {e['id'].split('.')[-1]} : `fr` doit traduire la réponse {e['answers'][0]}\n    …{e['fr']}…")
        for verbe, manque in formes_refusees(e) if e["type"] == "fill_table" else ():
            erreurs.append(f"{f.relative_to(RACINE)} {e['id'].split('.')[-1]} : le tableau refuse une forme juste de {verbe} : {', '.join(manque)}")
        if e["type"] == "question" and all(c.get("fr") for c in e["choices"]): astuce.append((gagne(e), 1 / len(e["choices"])))
        if e["type"] == "question" and trop_longue(e):
            erreurs.append(f"{f.relative_to(RACINE)} {e['id'].split('.')[-1]} : la bonne réponse se devine à sa longueur : « {choix(e['choices'][e['answer']])} »")
        if m := montre_une_place(e):
            erreurs.append(f"{f.relative_to(RACINE)} {e['id'].split('.')[-1]} : l'ordre est mélangé, citer les mots plutôt que « {m[0]} »")
    for ou, t in dits(contenu, f.stem):
        for m, bien in mal_ecrits(t):
            erreurs.append(f"{f.relative_to(RACINE)} {ou.split('.')[-1]} : prononciation à écrire pour un Français ({bien}) : « {m[0]} »\n    …{t[max(0, m.start() - 60):m.end() + 40]}…")
    for ou, t in cases_lues(contenu, f.stem):
        if m := re.search(r"(?<!o)u\b|(?:[ai]|(?<!o)u|ou)n\b|sh|(?<!d)j|a[yw]", t):
            erreurs.append(f"{f.relative_to(RACINE)} {ou.split('.')[-1]} : lecture à écrire pour un Français (« zaïdoune », « makkatou ») : « {t} »")
    affiches = {montre(t.replace("\u00a0", " ")) for _, t in textes(lire(f), f.stem)}
    for ou, t in textes(lire(f), f.stem):
        def signaler(m, quoi):
            extrait = t[max(0, m.start() - 60):m.end() + 40].replace("\u00a0", " ")
            erreurs.append(f"{f.relative_to(RACINE)} {ou.split('.')[-1]} : {quoi}\n    …{extrait}…")
        t2 = t.replace("\u00a0", " ")
        if SE_PRONONCE.search(t2):
            for m in PAS_COMME_CA.finditer(t2): signaler(m, "dit comment ça ne se prononce pas : dire comment ça se prononce suffit")
        for motif, quoi in NOTES:
            for m in re.finditer(motif, t2): signaler(m, quoi)
        for m in PHRASE.finditer(t2) if not re.match(r"Exercice \d", t2) else ():
            if not {int(x) for x in re.findall(r"\d+", m[0])} <= affiches: signaler(m, "numéro de phrase que l'écran ne montre pas")
        for m in SUITE.finditer(t2):
            if mal_separes(m): signaler(m, "deux passages arabes que rien ne sépare : en faire un seul, ou mettre un mot ou un signe entre eux")
        for m in RENVOI.finditer(t2) if ici is not None else ():
            if t2[:m.start()].endswith("Bilan du "): continue
            vise = niveau_vise(t2[:m.start()], t2[m.end():], niveau)
            nums = [int(m[2])] + [int(x) for x in re.findall(r"\d+", m[3])]
            for n in nums:
                place = rangs.get((vise, f"{'Chapitre' if m[1].startswith('chap') else 'Révision'} {n}"))
                if place is None: signaler(m, f"renvoi à un chapitre qui n'existe pas ({vise}, {m[1]} {n})")
                elif vise == niveau and place == ici and len(nums) == 1 and m[1] == "chapitre" and " " in t2[:m.start()].strip():
                    signaler(m, "renvoi au chapitre où l'on est")
                elif vise == niveau and place > ici and not PLUS_TARD.search(t2[max(0, m.start() - 90):m.end() + 60]):
                    signaler(m, "renvoi à un chapitre qui vient plus loin, sans le dire")
LIRE = RACINE.parent / "lire"
interface = (RACINE.parent.parent.parent / "res/values/strings.xml").read_text(encoding="utf-8")
textes_lire = [(f.name, ou, t) for f in sorted(LIRE.glob("c[0-9][0-9].json")) + [LIRE / "lettres.json"] for ou, t in textes(lire(f), f.stem)]
textes_lire += [("strings.xml", nom, t.replace("\\u00A0", " ").replace("\\'", "'")) for nom, t in
                re.findall(r'<string name="((?:reading|speed|world|settings_world)_\w+)"[^>]*>([^<]*)</string>', interface)]
# Les nombres (« %d bonnes réponses ») : chaque forme d'un pluriel se contrôle sous le nom du texte.
textes_lire += [("strings.xml", nom, t.replace("\\u00A0", " ").replace("\\'", "'")) for nom, formes in
                re.findall(r'<plurals name="((?:reading|speed)_\w+)">(.*?)</plurals>', interface, re.S) for t in re.findall(r"<item[^>]*>([^<]*)</item>", formes)]
latins = [(f.name, ou, t) for f in sorted(LIRE.glob("c[0-9][0-9].json")) + [LIRE / "lettres.json"] for ou, t in dits(lire(f), f.stem)]
latins += [("strings.xml", nom, re.sub(r"\{ar\|[^}]*\}", "◆", t.replace("\\'", "'"))) for nom, t in re.findall(r'<string name="(\w+)"[^>]*>([^<]*)</string>', interface)]
for fichier, ou, t in latins:
    for m, bien in mal_ecrits(t): erreurs.append(f"{fichier} {ou} : prononciation à écrire pour un Français ({bien}) : « {m[0]} »\n    …{t[max(0, m.start() - 60):m.end() + 40]}…")
for fichier, ou, t in textes_lire:
    for motif, quoi in INTENTIONS:
        for m in re.finditer(motif, t): erreurs.append(f"{fichier} {ou} : {quoi} : « {m[0]} »\n    …{t[max(0, m.start() - 60):m.end() + 40]}…")
    for m in PAS_COMME_CA.finditer(t.replace("\u00a0", " ")): erreurs.append(f"{fichier} {ou} : dit comment ça ne se prononce pas, dire comment ça se prononce suffit : « {t[:90]} »")
    if ou.startswith("speed_") and NOMBRE_DE_QUESTIONS.search(t): erreurs.append(f"{fichier} {ou} : dit combien de questions a une manche : « {t} »")
    for m in re.finditer(r"«[^»]*oun\b[^»]*»", t): erreurs.append(f"{fichier} {ou} : « oune », pas « oun » : {m[0]}")
plus_longue, hasard = (round(100 * sum(x) / len(x)) for x in zip(*astuce))
if plus_longue > 50: erreurs.append(f"Choisir toujours la plus longue réponse gagne {plus_longue} % des questions : c'est trop.")
erreurs = list(dict.fromkeys(erreurs))
print("\n".join(erreurs + [f"{len(erreurs)} erreur(s) dans les textes. Choisir toujours la plus longue réponse : {plus_longue} % (au hasard : {hasard} %)."]))
sys.exit(1 if erreurs and "--strict" in sys.argv else 0)
