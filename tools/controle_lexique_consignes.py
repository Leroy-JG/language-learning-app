"""Contrôle du lexique des consignes arabes (`instructionAr`, `titleAr`).

Usage (depuis la racine du dépôt) :
    python3 tools/controle_lexique_consignes.py            # tout le cours
    python3 tools/controle_lexique_consignes.py medine-t4  # un niveau
    python3 tools/controle_lexique_consignes.py --strict   # code de sortie 1 s'il reste un mot inconnu

Principe (docs/plan-immersion-arabe-t3.md § 4, docs/plan-immersion-arabe-t4.md § 6) : une consigne arabe n'emploie
que des mots déjà rencontrés par l'élève. Un mot d'une consigne est « connu » s'il apparaît, au même chapitre ou
avant (ordre de `course.json` puis des `level.json`), dans l'arabe du contenu lui-même : éléments présentés
(`items.json`), phrases des exercices, termes `{ar|…}` des explications. Les consignes et les titres arabes ne
comptent pas (sinon un mot jamais enseigné se justifierait par sa propre consigne).

La comparaison se fait sans voyelles, avec ou sans les petits mots collés (« وَ », « فَ », « بِ », « لِ », « الـ »,
la hamza de question, les pronoms suffixes) : un mot signalé est donc vraiment absent du contenu, mais un mot
« connu » peut l'être sous une autre forme. Le résultat est un avertissement à vérifier à la main, pas une preuve.
"""
import json
import pathlib
import re
import sys

RACINE = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"
CHAMPS_CONSIGNE = {"instructionAr", "titleAr"}

# Mots vérifiés à la main et admis (forme sans voyelles -> raison). N'ajouter un mot ici qu'après avoir vérifié
# qu'il est juste et compréhensible à ce point du parcours.
ACCEPTES = {
    "يؤكد": "verbe du nom d'action تَأْكِيدٌ, déjà vu (complément absolu) ; le français reste sur un appui",
    "تعرب": "verbe du nom d'action إِعْرَابٌ (tome 3, chapitre 1) ; le français reste sur un appui",
    "النص": "titre de section, toujours affiché avec son titre français",
    "التدريبات": "titre de section, toujours affiché avec son titre français",
}

HARAKAT = re.compile("[ً-ْٰـ]")  # voyelles, shadda, sukun, alif suscrit, tatwil
MOT = re.compile("[ء-يً-ْٰٱـ]+")
PREFIXES = ["وَ", "فَ", "بِ", "لِ", "كَ", "سَ", "أَ", "لَ"]
SUFFIXES = ["هما", "هم", "هن", "كم", "كن", "نا", "ها", "ه", "ك", "ي", "ان", "ين", "ون", "ات", "ة", "ا", "و"]


def nu(mot: str) -> str:
    """Le mot sans voyelles, avec les alifs et la hamza unifiés."""
    m = HARAKAT.sub("", mot)
    m = m.replace("ٱ", "ا").replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
    return m


def formes(mot: str) -> set[str]:
    """Le mot nu et ses formes sans les petits mots collés (au plus un préfixe, l'article, un suffixe)."""
    base = nu(mot)
    resultat = {base}
    tetes = {base}
    for p in PREFIXES:
        p = nu(p)
        if base.startswith(p) and len(base) - len(p) >= 2:
            tetes.add(base[len(p):])
    for t in list(tetes):
        for art in ("ال", "لل"):
            if t.startswith(art) and len(t) - len(art) >= 2:
                tetes.add(t[len(art):])
    resultat |= tetes
    # Jusqu'à deux terminaisons : « لَحِقَتْهُ » = لَحِقَ + تْ + هُ.
    for _ in range(2):
        for t in list(resultat):
            for s in SUFFIXES + ["ت", "تم", "تن"]:
                if t.endswith(s) and len(t) - len(s) >= 2:
                    resultat.add(t[: -len(s)])
    return resultat


def textes(valeur, cle=None):
    """Toutes les chaînes d'un JSON, avec la clé qui les porte."""
    if isinstance(valeur, str):
        yield cle, valeur
    elif isinstance(valeur, list):
        for v in valeur:
            yield from textes(v, cle)
    elif isinstance(valeur, dict):
        for k, v in valeur.items():
            yield from textes(v, k)


def chapitres(niveaux_voulus):
    cours = json.loads((RACINE / "course.json").read_text(encoding="utf-8"))
    for niveau in cours["levels"]:
        level = json.loads((RACINE / niveau / "level.json").read_text(encoding="utf-8"))
        for chap in level["chapters"]:
            yield niveau, chap, niveau in niveaux_voulus


def main(args):
    strict = "--strict" in args
    cours = json.loads((RACINE / "course.json").read_text(encoding="utf-8"))
    voulus = [a for a in args if not a.startswith("--")] or cours["levels"]
    connus: set[str] = set()
    inconnus = {}  # mot -> (première consigne, lieu)
    for niveau, chap, voulu in chapitres(voulus):
        dossier = RACINE / niveau / chap
        fichiers = sorted(dossier.glob("*.json"))
        consignes = []
        for f in fichiers:
            data = json.loads(f.read_text(encoding="utf-8"))
            # Une compréhension orale s'entend sans le texte : ses mots ne sont pas enseignés.
            ecoute = isinstance(data, dict) and data.get("type") == "listening"
            for cle, texte in textes(data):
                if cle in CHAMPS_CONSIGNE:
                    consignes.append((f"{niveau}/{chap}/{f.name}", texte))
                elif not ecoute:
                    for mot in MOT.findall(texte):
                        connus |= formes(mot)
        if not voulu:
            continue
        for lieu, texte in consignes:
            for mot in MOT.findall(texte):
                if not formes(mot) & (connus | ACCEPTES.keys()) and nu(mot) not in inconnus:
                    inconnus[nu(mot)] = (mot, texte, lieu)
    # Où le mot apparaît-il plus tard (pour juger s'il est enseigné après, ou jamais) ?
    plus_tard = {}
    for niveau, chap, _ in chapitres(cours["levels"]):
        for f in sorted((RACINE / niveau / chap).glob("*.json")):
            data = json.loads(f.read_text(encoding="utf-8"))
            if isinstance(data, dict) and data.get("type") == "listening":
                continue
            for cle, texte in textes(data):
                if cle in CHAMPS_CONSIGNE:
                    continue
                for mot in MOT.findall(texte):
                    for n in inconnus:
                        if n not in plus_tard and formes(mot) & formes(inconnus[n][0]):
                            plus_tard[n] = f"{niveau}/{chap}/{f.name}"
    for nu_mot, (mot, texte, lieu) in sorted(inconnus.items(), key=lambda x: x[1][2]):
        ensuite = plus_tard.get(nu_mot)
        print(f"{lieu} : « {mot} » dans « {texte} »" + (f" (vu plus tard : {ensuite})" if ensuite else " (jamais vu ailleurs)"))
    print(f"{len(inconnus)} mot(s) de consigne absents du contenu déjà vu.")
    return 1 if strict and inconnus else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
