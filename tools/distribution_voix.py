#!/usr/bin/env python3
"""Distribue les voix des personnages des dialogues (décision de l'utilisateur, 15 décembre).

Règle capitale : dans un même dialogue, deux personnages n'ont jamais la même voix (la validation le refuse).
Ensuite, autant que possible :
  - deux personnages d'un même dialogue n'ont pas deux voix d'une même « famille » (voix d'Azure qui ont le même
    rythme et la même mélodie, mesurés le 15 décembre ; elles ne diffèrent que par le timbre) ;
  - un personnage garde la même voix dans toute l'app (le professeur a toujours la voix principale, m1).

Les voix (`course.json`) : 13 voix d'hommes (m1 à m13) et 8 voix de femmes (f1 à f8), choisies après écoute par
l'utilisateur ; écartées : les voix syriennes (lisent mal l'arabe vocalisé), omanaise et tunisiennes (fins de mots).
Le genre d'un personnage est celui de sa voix actuelle (m ou f).

Les écoutes (`listening`) ne sont pas touchées : leurs voix sont déjà distinctes et enregistrées.

Usage : python3 tools/distribution_voix.py [--ecrire]   (sans --ecrire : affiche seulement les changements)
"""
import hashlib
import json
import re
import sys
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent
CONTENU = RACINE / "app/src/main/assets/content/ar"

# Clé de voix -> famille (même rythme et même mélodie chez Azure).
HOMMES = {
    "m1": "A",   # ar-SA-HamedNeural (voix principale de l'app)
    "m2": "B",   # ar-AE-HamdanNeural
    "m3": "C",   # ar-QA-MoazNeural
    "m4": "E",   # ar-BH-AliNeural
    "m5": "F",   # ar-EG-ShakirNeural
    "m6": "D",   # ar-KW-FahedNeural
    "m7": "G",   # ar-LY-OmarNeural
    "m8": "B",   # ar-LB-RamiNeural
    "m9": "C",   # ar-IQ-BasselNeural
    "m10": "D",  # ar-MA-JamalNeural
    "m11": "C",  # ar-YE-SalehNeural
    "m12": "B",  # ar-DZ-IsmaelNeural
    "m13": "C",  # ar-JO-TaimNeural
}
FEMMES = {
    "f1": "Z",   # ar-SA-ZariyahNeural
    "f2": "Fa",  # ar-AE-FatimaNeural
    "f3": "L",   # ar-BH-LailaNeural
    "f4": "R",   # ar-IQ-RanaNeural
    "f5": "N",   # ar-KW-NouraNeural
    "f6": "S",   # ar-EG-SalmaNeural
    "f7": "Ay",  # ar-OM-AyshaNeural
    "f8": "Am",  # ar-QA-AmalNeural
}

# Personnages qui reviennent souvent : une voix fixe (les autres : une voix tirée de leur nom).
FIXES = {
    "Le professeur": "m1", "L'enseignant": "m1", "Le nouvel enseignant": "m1",
    "Ḥāmid": "m2", "ʿAlī": "m3", "Aḥmad": "m4", "Ibrāhīm": "m5", "Muḥammad": "m6",
    "Le narrateur": "m7", "Le récit": "m7", "Récit": "m7",
    "Yāsir": "m9", "Saʿīd": "m10", "Le surveillant": "m8", "Hishām": "m11",
    "Maryam": "f1", "Suʿād": "f2", "Āmina": "f3",
}


def preferee(nom: str, genre: str) -> str:
    pool = list(HOMMES if genre == "m" else FEMMES)
    if nom in FIXES and FIXES[nom][0] == genre:
        return FIXES[nom]
    h = int(hashlib.md5(nom.encode("utf-8")).hexdigest(), 16)
    return pool[h % len(pool)]


def distribuer(speakers: dict, frequence: dict) -> dict:
    """Clé du locuteur -> nouvelle voix, toutes différentes."""
    ordre = sorted(speakers, key=lambda k: (-frequence[speakers[k]["name"]], k))
    pris: set[str] = set()
    familles: set[str] = set()
    out = {}
    for k in ordre:
        nom, genre = speakers[k]["name"], speakers[k]["voice"][0]
        table = HOMMES if genre == "m" else FEMMES
        pool = list(table)
        pref = preferee(nom, genre)
        # Le pool, en commençant par la voix préférée.
        i = pool.index(pref)
        candidats = pool[i:] + pool[:i]
        libres = [v for v in candidats if v not in pris]
        if not libres:
            raise SystemExit(f"plus de voix {genre} libre pour {nom}")
        autre_famille = [v for v in libres if table[v] not in familles]
        choix = pref if pref in autre_famille else (autre_famille[0] if autre_famille else libres[0])
        out[k] = choix
        pris.add(choix)
        familles.add(table[choix])
    return out


def main() -> int:
    ecrire = "--ecrire" in sys.argv
    fichiers = sorted(CONTENU.glob("*/*/*.json"))
    dialogues = []
    frequence: dict[str, int] = {}
    for f in fichiers:
        try:
            d = json.loads(f.read_text(encoding="utf-8"))
        except json.JSONDecodeError:
            continue
        if not isinstance(d, dict):
            continue
        for s in d.get("screens", []):
            if s.get("type") == "dialogue":
                dialogues.append((f, s))
                for sp in s["speakers"].values():
                    frequence[sp["name"]] = frequence.get(sp["name"], 0) + 1

    changements: dict[Path, dict[str, dict]] = {}
    total = 0
    for f, s in dialogues:
        nouvelles = distribuer(s["speakers"], frequence)
        for k, v in nouvelles.items():
            if s["speakers"][k]["voice"] != v:
                total += 1
        changements.setdefault(f, {})[s["id"]] = nouvelles
    print(f"{len(dialogues)} dialogues, {total} voix changées.")
    if not ecrire:
        for f, s in dialogues[:12]:
            print(s["id"], {s["speakers"][k]["name"]: v for k, v in changements[f][s["id"]].items()})
        return 0

    for f, par_ecran in changements.items():
        texte = f.read_text(encoding="utf-8")
        # Les blocs « speakers » sont dans l'ordre des écrans ; on les reprend un par un.
        d = json.loads(texte)
        ecrans = [s for s in d["screens"] if "speakers" in s]
        blocs = []  # (début, fin) du contenu de chaque objet « speakers », sur une ou plusieurs lignes
        for m in re.finditer(r'"speakers": \{', texte):
            profondeur, i = 1, m.end()
            while profondeur:
                profondeur += {"{": 1, "}": -1}.get(texte[i], 0)
                i += 1
            blocs.append((m.end(), i - 1))
        if len(blocs) != len(ecrans):
            raise SystemExit(f"{f} : blocs speakers inattendus")
        morceaux, fin = [], 0
        for (debut, bout), ecran in zip(blocs, ecrans):
            morceaux.append(texte[fin:debut])
            corps = texte[debut:bout]
            if ecran["id"] in par_ecran:
                for k, v in par_ecran[ecran["id"]].items():
                    corps, n = re.subn(rf'("{re.escape(k)}": \{{ "name": "[^"]*", "voice": ")[a-z0-9]+(")',
                                       rf"\g<1>{v}\g<2>", corps)
                    if n != 1:
                        raise SystemExit(f"{f} {ecran['id']} : locuteur {k} introuvable")
            morceaux.append(corps)
            fin = bout
        morceaux.append(texte[fin:])
        nouveau = "".join(morceaux)
        verif = json.loads(nouveau)
        for s in verif["screens"]:
            if s["id"] in par_ecran:
                assert {k: sp["voice"] for k, sp in s["speakers"].items()} == par_ecran[s["id"]], s["id"]
        f.write_text(nouveau, encoding="utf-8")
    print("Écrit.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
