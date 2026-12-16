#!/usr/bin/env python3
"""Écrit les mots cliquables (`glosses`) dans les dialogues (docs/dialogues.md § 5).

Entrée : un fichier JSON
  { "<id de l'écran dialogue>": { "<n° de la réplique>": [ [w, "sens", "codes", "note facultative"], ... ], ... } }
Pour chaque écran nommé, les mots cliquables des répliques citées sont remplacés (une réplique absente garde les
siens), et l'écran reçoit `"translation": false` (plus de traduction entière à partir du tome 2).
Le mot n° w est vérifié (il existe ; on affiche le mot pour contrôle avec --voir).

Usage : python3 tools/ecrire_gloses.py gloses.json [--voir] [--garder-traduction]
--garder-traduction : la case « Traduction » reste (tome 1 : les mots cliquables s'ajoutent à la traduction entière,
demande de l'utilisateur du 16 décembre).
"""
import json
import sys
from pathlib import Path

CONTENU = Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"


def fin_du_tableau(texte: str, debut: int) -> int:
    """Indice du « ] » qui ferme le tableau ouvert à texte[debut] == « [ » (en sautant les chaînes)."""
    profondeur, i, chaine = 0, debut, False
    while True:
        c = texte[i]
        if chaine:
            if c == "\\":
                i += 1
            elif c == '"':
                chaine = False
        elif c == '"':
            chaine = True
        elif c in "[{":
            profondeur += 1
        elif c in "]}":
            profondeur -= 1
            if profondeur == 0:
                return i
        i += 1


def ligne_json(l: dict) -> str:
    tete = ", ".join(f'"{k}": {json.dumps(l[k], ensure_ascii=False)}' for k in ("speaker", "ar", "fr"))
    if not l.get("glosses"):
        return "        { " + tete + " }"
    gl = []
    for g in l["glosses"]:
        champs = [f'"w": {g["w"]}', f'"fr": {json.dumps(g["fr"], ensure_ascii=False)}',
                  f'"tags": {json.dumps(g["tags"], ensure_ascii=False)}']
        if g.get("note"):
            champs.append(f'"note": {json.dumps(g["note"], ensure_ascii=False)}')
        gl.append("          { " + ", ".join(champs) + " }")
    return "        { " + tete + ', "glosses": [\n' + ",\n".join(gl) + "\n        ] }"


def main() -> int:
    spec = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
    voir = "--voir" in sys.argv
    garder = "--garder-traduction" in sys.argv
    par_fichier: dict[Path, dict] = {}
    for ecran in spec:
        niveau, chap, rest = ecran.split(".", 2)
        activite = rest.split("#")[0]
        par_fichier.setdefault(CONTENU / niveau / chap / f"{activite}.json", {})[ecran] = spec[ecran]
    for f, ecrans in par_fichier.items():
        texte = f.read_text(encoding="utf-8")
        donnees = json.loads(texte)
        for ecran_id, repliques in ecrans.items():
            ecran = next(s for s in donnees["screens"] if s["id"] == ecran_id)
            for n, gloses in repliques.items():
                ligne = ecran["lines"][int(n)]
                mots = ligne["ar"].split(" ")
                ligne["glosses"] = []
                for g in sorted(gloses, key=lambda x: x[0]):
                    w, sens, codes = g[0], g[1], g[2]
                    if w >= len(mots):
                        raise SystemExit(f"{ecran_id} [{n}] : pas de mot n° {w} dans « {ligne['ar']} »")
                    if voir:
                        print(f"{ecran_id} [{n}] {w} {mots[w]} = « {sens} » ({codes})" + (f" — {g[3]}" if len(g) > 3 else ""))
                    gl = {"w": w, "fr": sens, "tags": codes}
                    if len(g) > 3 and g[3]:
                        gl["note"] = g[3]
                    ligne["glosses"].append(gl)
            # Réécrit le tableau « lines » de cet écran, et ajoute "translation": false après son titre.
            pos = texte.index(f'"id": "{ecran_id}"')
            debut = texte.index('"lines": [', pos) + len('"lines": ')
            fin = fin_du_tableau(texte, debut)
            corps = "[\n" + ",\n".join(ligne_json(l) for l in ecran["lines"]) + "\n      ]"
            texte = texte[:debut] + corps + texte[fin + 1:]
            if not garder and '"translation": false' not in texte[pos:texte.index('"lines": [', pos)]:
                titre = texte.index('"title": ', pos)
                fin_ligne = texte.index("\n", titre)
                texte = texte[:fin_ligne + 1] + '      "translation": false,\n' + texte[fin_ligne + 1:]
        verif = json.loads(texte)
        for ecran_id in ecrans:
            a = next(s for s in verif["screens"] if s["id"] == ecran_id)
            b = next(s for s in donnees["screens"] if s["id"] == ecran_id)
            assert a["lines"] == b["lines"] and (garder or a["translation"] is False), ecran_id
        f.write_text(texte, encoding="utf-8")
        print(f"{f.relative_to(CONTENU)} : {len(ecrans)} dialogue(s) écrit(s).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
