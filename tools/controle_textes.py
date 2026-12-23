#!/usr/bin/env python3
"""Contrôle des textes affichés dans les cours (tous les niveaux d'un coup, 2 secondes).

Usage : python3 tools/controle_textes.py [--strict]   (--strict : code de sortie 1 s'il y a une erreur ; lancé par la CI)

1. Notes de travail : un texte de l'app s'adresse à quelqu'un qui n'a que l'app. Il ne parle pas du
   support du professeur (PDF, diapositive, page, « leçon N »), de ce qu'on a trouvé ailleurs (« le
   professeur ne le traduit pas, le sens est celui des dictionnaires ») ni de ce qu'on a laissé de côté
   (« il n'y a pas d'exercice dessus »). Ces remarques se notent dans `docs/sources-….md`.
2. Renvois : « chapitre N » est le numéro **affiché** (`number` / `label` de `chapter.json`), pas le
   dossier. Le chapitre doit exister et être déjà passé, sauf si le texte l'annonce (« tu verras »…).
"""
import json, pathlib, re, sys

RACINE = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"
NOTES = [
    (r"\bPDF\b|[Dd]iapo(?:sitive)?s?\b|\bpages? \d", "parle du support du professeur (PDF, diapositive, page)"),
    (r"\b(?:leçons?|cours) \d", "« leçon N » / « cours N » : l'app dit « chapitre N »"),
    (r"\bl'app\b|\bl'APK\b", "parle de l'app : écrire « ici »"),
    (r"(?:sans|cités? sans) (?:la |le |les )?tradu(?:ction|ire)\b|\bne (?:la |le |les )?traduit (?:pas|ni)\b",
     "dit qu'il manque une traduction : la donner si elle est sûre, sinon ne rien dire"),
    (r"(?:celui|ceux) des dictionnaires\b|\bselon la grammaire\)", "dit d'où vient le sens ou la vocalisation"),
    (r"[Ee]n plus du professeur|hors du livre|pas un passage du livre", "compare le texte au support"),
    (r"pas d'exercice dessus|en faire d'exercice|fait pas d'exercice|[Aa]ucun exercice (?:de ce cours|ne porte|ne le porte)",
     "parle de la fabrication des exercices"),
    (r"\bTODO\b|à trancher|\brelecteurs?\b|\b(?:Précision|Explication) d'oral|on (?:a pris|prend)(?: ici)? un (?:verbe|exemple)|"
     r"n'a pas de carte|[Ll]a carte ne garde|a été ajoutée? :|croix rouge", "note de travail"),
]
PLUS_TARD = re.compile(r"\bverra|\bverras|retrouveras|étudieras|découvriras|apprendras|\bauras\b|plus tard|plus loin|"
                       r"viendra|prochain|\bsera(?:it)?\b|\bseront\b|suivant|à venir|annonce|\bvoir l")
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

def niveau_vise(avant, apres, niveau):
    """« tome 3, chapitre 7 », « au tome 4 (chapitre 7) », « chapitre 4 de la Morphologie 1 » ; sinon, le même cours."""
    avant = re.sub(r"\([^()]*\)", "", avant).split(". ")[-1]
    noms = re.findall(r"tome (\d)|Morphologie (\d)", avant) or re.findall(r"^.{0,12}?(?:tome (\d)|Morphologie (\d))", apres)
    if not noms: return niveau
    tome, morpho = noms[-1]
    return f"medine-t{tome}" if tome else f"sarf-{morpho}"

erreurs = []
fichiers = [(None, None, RACINE / "course.json")] + [(n, None, RACINE / n / "level.json") for n in dict.fromkeys(n for n, _ in chapitres)]
fichiers += [(n, ici, f) for (n, d), ici in chapitres.items() for f in sorted((RACINE / n / d).glob("*.json"))]
for niveau, ici, f in fichiers:
    for ou, t in textes(lire(f), f.stem):
        def signaler(m, quoi):
            extrait = t[max(0, m.start() - 60):m.end() + 40].replace("\u00a0", " ")
            erreurs.append(f"{f.relative_to(RACINE)} {ou.split('.')[-1]} : {quoi}\n    …{extrait}…")
        t2 = t.replace("\u00a0", " ")
        for motif, quoi in NOTES:
            for m in re.finditer(motif, t2): signaler(m, quoi)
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
erreurs = list(dict.fromkeys(erreurs))
print("\n".join(erreurs + [f"{len(erreurs)} erreur(s) dans les textes."]))
sys.exit(1 if erreurs and "--strict" in sys.argv else 0)
