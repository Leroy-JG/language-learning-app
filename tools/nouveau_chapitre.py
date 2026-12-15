#!/usr/bin/env python3
"""Crée le squelette d'un chapitre (chapter.json avec un bilan, items.json vide) et l'ajoute à level.json.

Tomes de Médine : python3 tools/nouveau_chapitre.py 5 "Titre français" "الدَّرْسُ الْخَامِسُ"
                  (niveau = LURATA_NIVEAU, par défaut medine-t1 ; ex. medine-t3)
Cours à plan (ex. sarf-1, ajroumiya) : LURATA_NIVEAU=sarf-1 python3 tools/nouveau_chapitre.py 3
                  (ou, pour un chapitre de révision du plan : LURATA_NIVEAU=ajroumiya python3 tools/nouveau_chapitre.py r01 ;
                   titres, numéro, libellé et palier d'immersion viennent de tools/<niveau>_plan.json ;
                   le chapitre est inséré à sa place dans l'ordre du plan, `exam` restant le dernier ;
                   les titres arabes marqués `ar_a_confirmer` sont à vérifier sur le PDF du chapitre)

Les activités (grammar-N.json, vocab-N.json…) restent à écrire : voir docs/content-format.md §8-9
et copier un fichier du chapitre précédent comme modèle.
"""
import json, os, pathlib, sys

niveau_nom = os.environ.get("LURATA_NIVEAU", "medine-t1")
depot = pathlib.Path(__file__).resolve().parent.parent
racine = depot / ("app/src/main/assets/content/ar/" + niveau_nom)
plan_f = depot / f"tools/{niveau_nom}_plan.json"

plan_ordre = None  # ordre des dossiers dans le plan (cours à plan seulement)
if len(sys.argv) == 2 and plan_f.exists():
    arg = sys.argv[1]
    plan = json.loads(plan_f.read_text(encoding="utf-8"))
    entree = next((c for c in plan["chapters"] if str(c["partie"]) == arg or c["dossier"] == arg), None)
    if entree is None:
        sys.exit(f"Aucun chapitre « {arg} » dans {plan_f.name}")
    n = entree["partie"]
    plan_ordre = [c["dossier"] for c in plan["chapters"]]
    nom = entree["dossier"]
    titre_fr, titre_ar = entree["fr"], entree["ar"]
    numero, label, immersion = entree["number"], entree.get("label"), plan.get("immersion", 0)
    source = entree.get("source") or plan.get("source_chapitre", "Introduction au sarf, partie {n}").format(n=n)
    if entree.get("ar_a_confirmer"):
        print("ATTENTION : titre arabe provisoire, à vérifier sur le PDF :", titre_ar)
elif len(sys.argv) == 4:
    n, titre_fr, titre_ar = int(sys.argv[1]), sys.argv[2], sys.argv[3]
    nom = f"l{n:02d}"
    numero, label, immersion = n, None, 0
    source = f"Tome de Médine {niveau_nom[-1]}, leçon {n}"
else:
    sys.exit(__doc__)

dossier = racine / nom
if dossier.exists():
    sys.exit(f"{dossier} existe déjà")
dossier.mkdir()
chapitre = {
    "id": f"{niveau_nom}.{nom}", "number": numero,
    "title": {"ar": titre_ar, "fr": titre_fr},
}
if label:
    chapitre["label"] = label
chapitre.update({"summary": "À écrire : une seule phrase qui dit à quoi sert le chapitre (120 signes au plus).", "description": "À écrire.", "source": source})
if immersion:
    chapitre["immersion"] = immersion
chapitre["sections"] = [{"title": "À écrire", "activities": ["grammar-1", "vocab-1"]},
                        {"title": "Bilan du chapitre", "activities": ["quiz"]}]
(dossier / "chapter.json").write_text(json.dumps(chapitre, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
(dossier / "items.json").write_text("[]\n", encoding="utf-8")
niveau_f = racine / "level.json"
niveau = json.loads(niveau_f.read_text(encoding="utf-8"))
if plan_ordre is not None:
    niveau["chapters"].append(nom)
    niveau["chapters"].sort(key=lambda d: plan_ordre.index(d) if d in plan_ordre else len(plan_ordre))
elif "exam" in niveau["chapters"]:
    niveau["chapters"].insert(niveau["chapters"].index("exam"), nom)
else:
    niveau["chapters"].append(nom)
niveau_f.write_text(json.dumps(niveau, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("Créé", dossier)
