#!/usr/bin/env python3
"""Distribue les voix des personnages des dialogues (décision de l'utilisateur, 15 décembre).

Règle capitale : dans un même dialogue, deux personnages n'ont jamais la même voix (la validation le refuse).
Ensuite, autant que possible, un personnage garde la même voix dans toute l'app (le professeur a toujours la voix
principale, m1).

Les voix (`course.json`, 16 décembre) : les 30 voix arabes « Chirp 3 HD » de Google (« arabe générique », toutes
validées à l'écoute par l'utilisateur), 16 voix d'hommes (m1 à m16) et 14 voix de femmes (f1 à f14). Les voix
d'Azure sont abandonnées (accents de pays, « hidha » pour هٰذَا, fins de phrase sans voyelle).
Le genre d'un personnage est celui de sa voix actuelle (m ou f).

Les écoutes (`listening`) ne sont pas touchées : leurs voix sont déjà distinctes.

Usage : python3 tools/distribution_voix.py [--ecrire]   (sans --ecrire : affiche seulement les changements)
"""
import hashlib
import json
import re
import sys
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent
CONTENU = RACINE / "app/src/main/assets/content/ar"

# Clé de voix -> famille. Chez Azure, plusieurs voix avaient le même rythme et la même mélodie ; les voix de Google
# sont toutes différentes : chacune est sa propre famille.
HOMMES = {f"m{i}": f"m{i}" for i in range(1, 17)}
FEMMES = {f"f{i}": f"f{i}" for i in range(1, 15)}

# Personnages qui reviennent souvent : une voix fixe (les autres : une voix tirée de leur nom).
FIXES = {
    "Le professeur": "m1", "L'enseignant": "m1", "Le nouvel enseignant": "m1",
    "Ḥâmid": "m2", "ʿAlî": "m3", "Aḥmad": "m4", "Ibrâhîm": "m5", "Mouḥammad": "m6",
    "Le narrateur": "m7", "Le récit": "m7", "Récit": "m7",
    "Yâssir": "m9", "Saʿîd": "m10", "Le surveillant": "m8", "Hichâm": "m11",
    "Maryam": "f1", "Souʿâd": "f2", "Âmina": "f3",
    # Les autres personnages déjà entendus gardent leur voix (elle était tirée de leur nom, avant que les prénoms s'écrivent à la française).
    "Aboû Bakr": "m16", "Al-Barâʾ": "m15", "Al-Ḥassane": "m3", "Al-Ḥârith": "m13", "An-Nouʿmâne": "m6", "Aïyoûb": "m13",
    "Bachîr": "m10", "Barâʾ": "m8", "Bilâl": "m8", "Chouʿaïb": "m1", "Châh": "m8", "Djamâl": "m5", "Djaʿfar": "m2", "Djâbir": "m14",
    "Faïṣṣal": "m12", "Ghâlib": "m11", "Houmâyoûne": "m4", "Hâchim": "m11", "Hâroûne": "m12", "Idrîss": "m5", "Isḥâq": "m13",
    "Khâlid": "m6", "Laïlâ": "f13", "Le père d'Ibrâhîm": "m15", "Mahdî": "m7", "Manṣoûr": "m15", "Marwâne": "m12", "Masʿoûd": "m1",
    "Maʿdîkarib": "m11", "Maḥmoûd": "m10", "Moudjâhid": "m3", "Moukhtâr": "m2", "Mouʿâwiya": "m11", "Mouṣṭafâ": "m11",
    "Moûssâ": "m12", "Mâdjid": "m16", "Mâlik": "m13", "Nouʿmâne": "m12", "Noûḥ": "m16", "Nâʾif": "m12", "Oumm Aḥmad": "f3",
    "Oussâma": "m5", "Salmâ": "f8", "Yazîd": "m9", "Yaʿqoûb": "m9", "Yaḥyâ": "m12", "Yoûnouss": "m10", "Yoûssouf": "m6",
    "Zakariyyâ": "m15", "Zaïd": "m1", "Zaïnab": "f5", "Zoubaïr": "m5", "Zouhaïr": "m13", "al-Ḥassane": "m15", "al-Ḥoussaïne": "m1",
    "az-Zoubaïr": "m3", "Âdam": "m1", "ʿAbbâss": "m10", "ʿAbd Allâh": "m12", "ʿAbd al-Hâdî": "m2", "ʿAbd ar-Razzâq": "m11",
    "ʿAbd ar-Raḥmâne": "m12", "ʿAbd as-Salâm": "m3", "ʿAdnâne": "m14", "ʿAmmâr": "m8", "ʿOubaïd": "m1", "ʿOubaïd Allâh": "m3",
    "ʿOukkâcha": "m4", "ʿOukâcha": "m11", "ʿOumar": "m15", "ʿOuthmâne": "m10", "ʿÂrif": "m13", "ʿÂʾicha": "f9", "Ḥassane": "m15",
    "Ḥoussaïne": "m15", "Ḥâmid et ʿAbbâss": "m3", "Ḥârith": "m3",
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
