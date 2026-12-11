"""Contrôle du lexique des compréhensions orales (docs/comprehension-orale.md § 4).

Usage (depuis la racine du dépôt) :
    python3 tools/controle_lexique_ecoutes.py            # toutes les écoutes
    python3 tools/controle_lexique_ecoutes.py medine-t4  # celles d'un niveau
    python3 tools/controle_lexique_ecoutes.py --strict   # code de sortie 1 si une écoute enfreint la règle
    python3 tools/controle_lexique_ecoutes.py --mots medine-t3.l06.ecoute   # tous les mots de l'écoute, un par ligne :
        connu (déjà vu tel quel, ou avec un petit mot collé devant), proche (rapproché d'un mot vu seulement en ôtant
        une terminaison : à vérifier à la main, « شَعَرْتُ » n'est pas « شَعْرٌ »), admis (ADMIS) ou NOUVEAU

Règle : une écoute (ses lignes, et l'arabe de ses questions) n'emploie que des mots déjà rencontrés par l'élève à
ce point du parcours, plus **6 mots nouveaux au plus**. Chaque mot nouveau doit figurer dans le `glossary` de la
transcription et être enseigné plus tard dans les tomes 1 à 4 (`medine-t1` à `medine-t4`).

Un mot est « connu » s'il apparaît **avant** l'écoute (ordre de `course.json`, des `level.json`, puis des parties
et des activités de `chapter.json`) dans l'arabe du contenu : éléments présentés, phrases des exercices, textes,
termes `{ar|…}` des explications. Ne comptent pas : les consignes et les titres arabes, et les autres écoutes
(entendues sans le texte, elles n'enseignent rien). La comparaison se fait sans voyelles, avec ou sans les petits
mots collés (fonctions reprises de `controle_lexique_consignes.py`) : une forme conjuguée ou déclinée d'un mot connu
peut être signalée à tort ; on l'admet alors dans `ADMIS`, avec sa justification, après vérification.
"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from controle_lexique_consignes import CHAMPS_CONSIGNE, MOT, PREFIXES, RACINE, SUFFIXES, formes, nu, textes  # noqa: E402

TOMES = ["medine-t1", "medine-t2", "medine-t3", "medine-t4"]
MAX_NOUVEAUX = 6

# Formes vérifiées à la main : id de l'écoute -> {forme sans voyelles : raison}. Une forme admise n'est pas un mot
# nouveau : c'est une forme d'un mot déjà enseigné que la comparaison automatique ne reconnaît pas.
ADMIS: dict[str, dict[str, str]] = {
    "medine-t3.l06.ecoute": {
        "سنخرج": "سَ du futur + نَخْرُجُ, présent de خَرَجَ (tome 1, chapitre 4)",
        "تنتظر": "présent de اِنْتَظَرَ (tome 1, chapitre 17) : « elle attend »",
        "تتاخروا": "لَا تَتَأَخَّرُوا : interdiction (tome 2), verbe تَأَخَّرَ (tome 1, révision 1)",
        "تحملوا": "لَا تَحْمِلُوا : interdiction (tome 2), verbe حَمَلَ (tome 3, chapitre 2)",
        "يجدني": "يَجِدُ, présent de وَجَدَ (tome 1, révision 2 ; tome 2, cours 26), + نِي",
        "ونرجع": "وَ + نَرْجِعُ, présent de رَجَعَ (tome 1, chapitre 8 ; « سَنَرْجِعُ », tome 2, chapitre 12)",
        "فتستطيعون": "فَ + تَسْتَطِيعُونَ, présent de اِسْتَطَاعَ (« أَسْتَطِيعُ », « أَتَسْتَطِيعُ » : tome 3, chapitre 3)",
    },
    "medine-t3.l12.ecoute": {
        "ونبقى": "وَ + نَبْقَى, présent de بَقِيَ (tome 2, chapitre 17 ; son présent يَبْقَى, tome 2, cours 28)",
        "نرجع": "présent de رَجَعَ (tome 1, chapitre 8 ; « سَنَرْجِعُ », tome 2, chapitre 12)",
        "وسامشي": "وَ + سَ du futur + أَمْشِي, présent de مَشَى (tome 1, chapitre 17)",
    },
    "medine-t3.l14.ecoute": {
        "تعرض": "présent de عَرَضَ (tome 3, chapitre 6), à côté de يَعْرِضُ et أَعْرِضُ",
    },
    "medine-t4.l01.ecoute": {
        "يوقظني": "يُوقِظُ, présent de أَيْقَظَ, donné avec le mot (tome 3, chapitre 14), + نِي",
    },
    "medine-t4.l06.ecoute": {
        "ترتفع": "présent de اِرْتَفَعَ (tome 4, chapitre 6) : « elle monte »",
        "نستمع": "présent de اِسْتَمَعَ (tome 4, chapitre 6) : « nous écoutons »",
    },
    "medine-t4.l08.ecoute": {
        "تجعله": "أَنْ تَجْعَلَهُ : présent de جَعَلَ (tome 4, chapitre 8) à l'accusatif après أَنْ, + هُ",
    },
    "medine-t4.l12.ecoute": {
        "وساعلم": "وَ + سَ du futur + أُعَلِّمُ, présent de عَلَّمَ (tome 4, chapitre 10)",
        "تتعلم": "présent de تَعَلَّمَ (tome 2, chapitre 17 ; « تَتَعَلَّمُ », tome 2, chapitre 18)",
    },
    "medine-t4.l15.ecoute": {
        "وسيعطي": "وَ + سَ du futur + يُعْطِي, présent de أَعْطَى (tome 3, chapitre 8 ; son présent, tome 3, chapitre 17)",
    },
}


def activites_dans_l_ordre(niveaux):
    """(niveau, chapitre, code, données) de chaque activité, dans l'ordre du parcours."""
    cours = json.loads((RACINE / "course.json").read_text(encoding="utf-8"))
    for niveau in cours["levels"]:
        if niveau not in niveaux:
            continue
        level = json.loads((RACINE / niveau / "level.json").read_text(encoding="utf-8"))
        for chap in level["chapters"]:
            dossier = RACINE / niveau / chap
            chapitre = json.loads((dossier / "chapter.json").read_text(encoding="utf-8"))
            items = json.loads((dossier / "items.json").read_text(encoding="utf-8"))
            yield niveau, chap, "items", items
            for section in chapitre["sections"]:
                for code in section["activities"]:
                    yield niveau, chap, code, json.loads((dossier / f"{code}.json").read_text(encoding="utf-8"))


def mots_du_contenu(data):
    for cle, texte in textes(data):
        if cle not in CHAMPS_CONSIGNE:
            yield from MOT.findall(texte)


def est_ecoute(data) -> bool:
    return isinstance(data, dict) and data.get("type") == "listening"


def arabe_de_l_ecoute(activite):
    """L'arabe entendu ou lu par l'élève avant la transcription : les lignes et les questions."""
    for ecran in activite["screens"]:
        t = ecran["type"]
        if t == "listening":
            for ligne in ecran["lines"]:
                yield "ligne", ligne["ar"]
        elif t in ("question", "multi"):
            if "ar" in ecran["prompt"]:
                yield "question", ecran["prompt"]["ar"]
            for c in ecran["choices"]:
                if "ar" in c:
                    yield "choix", c["ar"]
        elif t == "typing":
            yield "question", ecran["question"]


def glossaire(activite):
    for ecran in activite["screens"]:
        if ecran["type"] == "transcript":
            return [g["ar"] for g in ecran.get("glossary", [])]
    return []


def tetes(mot: str) -> set[str]:
    """Le mot nu, et le mot sans un petit mot collé devant ni l'article (« وَهَلْ » → « هل », « بِالسَّمَكِ » → « سمك »)."""
    base = nu(mot)
    resultat = {base}
    for p in PREFIXES:
        p = nu(p)
        if base.startswith(p) and len(base) - len(p) >= 2:
            resultat.add(base[len(p):])
    for t in list(resultat):
        for art in ("ال", "لل"):
            if t.startswith(art) and len(t) - len(art) >= 2:
                resultat.add(t[len(art):])
    return resultat


def cle(mot: str) -> set[str]:
    """Les formes d'un mot qui servent à le reconnaître : ses têtes (ci-dessus), et ses formes sans terminaison d'au
    moins trois lettres. Un reste de deux lettres après une terminaison ôtée (« مل » tiré de « مُلَوَّنٌ » comme de
    « مَلَأَ ») rapprocherait des mots qui n'ont rien à voir."""
    return tetes(mot) | {f for f in formes(mot) if len(f) >= 3}


def cle_connue(mot: str) -> set[str]:
    """Les formes qu'un mot **déjà vu** rend connues : le mot nu, le mot sans l'article (et la lettre collée devant
    l'article : « بِالسَّمَكِ » → « سمك »), et leurs formes sans terminaison d'au moins trois lettres. On n'y ôte jamais
    une lettre seule du début : « بَارِزٌ » ferait connaître « ارز » et « أَرُزٌّ » (jamais enseigné) passerait pour connu.
    Une forme d'un mot connu avec une lettre collée devant (« وَهَلْ ») est reconnue par `cle`, côté écoute."""
    base = nu(mot)
    tetes_sures = {base}
    for art in ("ال", "لل", "وال", "فال", "بال", "كال", "وبال", "فبال", "ولل", "فلل"):
        if base.startswith(art) and len(base) - len(art) >= 2:
            tetes_sures.add(base[len(art):])
    resultat = set(tetes_sures)
    # Jusqu'à deux terminaisons, comme `formes` : « لَحِقَتْهُ » = لَحِقَ + تْ + هُ.
    for _ in range(2):
        for t in list(resultat):
            for suf in SUFFIXES + ["ت", "تم", "تن"]:
                if t.endswith(suf) and len(t) - len(suf) >= 3:
                    resultat.add(t[: -len(suf)])
    return resultat


def main(args):
    strict = "--strict" in args
    detail = None
    if "--mots" in args:
        detail = args[args.index("--mots") + 1]
    cours = json.loads((RACINE / "course.json").read_text(encoding="utf-8"))
    voulus = [a for a in args if not a.startswith("--") and a != detail] or cours["levels"]

    # Tout le contenu, dans l'ordre, pour savoir ce qui est connu avant chaque écoute et ce qui vient après.
    sequence = list(activites_dans_l_ordre(cours["levels"]))
    fautes = 0
    connus: set[str] = set()
    vus: set[str] = set()  # les têtes des mots déjà vus, sans terminaison ôtée : un mot qui y est est sûrement connu
    for i, (niveau, chap, code, data) in enumerate(sequence):
        if not est_ecoute(data):
            for mot in mots_du_contenu(data):
                connus |= cle_connue(mot)
                vus |= cle_connue(mot)
            continue
        if niveau not in voulus:
            continue
        ident = data["id"]
        admis = ADMIS.get(ident, {})
        nouveaux: dict[str, str] = {}  # forme nue -> mot tel qu'écrit
        tous: list[str] = []
        for _, texte in arabe_de_l_ecoute(data):
            for mot in MOT.findall(texte):
                tous.append(mot)
                if cle(mot) & connus or nu(mot) in admis:
                    continue
                # « شَاطِئٌ » et « الشَّاطِئِ » sont un seul mot nouveau.
                if not any(cle(mot) & cle(e) for e in nouveaux.values()):
                    nouveaux[nu(mot)] = mot
        if detail == ident:
            for mot in tous:
                if nu(mot) in admis:
                    etat = "admis"
                elif tetes(mot) & vus:
                    etat = "connu"
                else:
                    etat = "proche" if cle(mot) & connus else "NOUVEAU"
                print(f"{etat:8} {mot}")
            return 0
        gloss = {nu(g): g for g in glossaire(data)}
        gloss_formes = set().union(*(cle(g) for g in gloss.values())) if gloss else set()
        # Où chaque mot nouveau est-il enseigné ensuite (tomes 1 à 4, hors écoutes) ?
        ensuite = {}
        for niveau2, chap2, code2, data2 in sequence[i + 1:]:
            if niveau2 not in TOMES or est_ecoute(data2):
                continue
            for mot in mots_du_contenu(data2):
                f = cle_connue(mot)
                for n, ecrit in nouveaux.items():
                    if n not in ensuite and f & cle(ecrit):
                        ensuite[n] = f"{niveau2}/{chap2}/{code2}"
        problemes = []
        if len(nouveaux) > MAX_NOUVEAUX:
            problemes.append(f"{len(nouveaux)} mots nouveaux (au plus {MAX_NOUVEAUX})")
        for n, ecrit in nouveaux.items():
            if n not in ensuite:
                problemes.append(f"« {ecrit} » n'est enseigné nulle part ensuite dans les tomes 1 à 4")
            if not cle(ecrit) & gloss_formes:
                problemes.append(f"« {ecrit} » manque au glossaire de la transcription")
        for n, g in gloss.items():
            if not any(cle(g) & cle(e) for e in nouveaux.values()):
                problemes.append(f"« {g} » est au glossaire mais n'est pas nouveau (déjà vu avant l'écoute)")
        lignes = [l for e in data["screens"] if e["type"] == "listening" for l in e["lines"]]
        n_mots = sum(len([w for w in l["ar"].split() if MOT.search(w)]) for l in lignes)
        print(f"{ident} : {n_mots} mots, {len(lignes)} lignes, {len(nouveaux)} mot(s) nouveau(x)"
              + (f", {len(admis)} forme(s) admise(s)" if admis else ""))
        for n, ecrit in nouveaux.items():
            print(f"    nouveau : « {ecrit} »" + (f" (enseigné : {ensuite[n]})" if n in ensuite else ""))
        for p in problemes:
            print(f"    ERREUR : {p}")
        fautes += len(problemes)
    print(f"{fautes} erreur(s).")
    return 1 if strict and fautes else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
