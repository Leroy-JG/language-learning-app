#!/usr/bin/env python3
"""Vérifier l'app avec des relecteurs séparés, sans clé ni quota : prépare leurs fichiers, puis compare.

    python3 tools/relecture_aveugle.py preparer DOSSIER [--cours medine-t4/l15]     DOSSIER hors du dépôt
    python3 tools/relecture_aveugle.py comparer DOSSIER saisies                     les écarts avec la solution
    python3 tools/relecture_aveugle.py comparer DOSSIER regles                      les fautes signalées

`preparer` écrit DOSSIER/in (ce que lisent les relecteurs), DOSSIER/sol (les solutions : ne jamais les leur montrer) et
DOSSIER/consigne_essai.txt, DOSSIER/consigne_textes.txt. Lancer ensuite des sous-agents `relecteur-arabe` d'un autre modèle que
celui qui a écrit le contenu (paramètre `model` de l'outil Agent), chacun avec 4 à 8 fichiers ; chacun écrit dans DOSSIER/out/<sorte>_<n>.txt.

Deux façons de vérifier :
- les exercices sont refaits à l'aveugle (une réponse juste que l'app refuse se voit aussi) ;
- les textes sont relus avec des fautes glissées exprès (environ une entrée sur quarante) : `comparer` dit combien ont été retrouvées.
Vérifier à la main chaque écart et chaque signalement : la plupart des écarts viennent du relecteur.
Essai du 24 décembre : 91 % des 623 fautes retrouvées, 42 vrais signalements sur 24 400 textes (docs/roadmap.md).
"""
import argparse
import json
import random
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import second_lecteur as L  # noqa: E402

LETTRES = "abcdefghijklmnopqrstuvwxyz"
TEXTES = ("regles", "explications", "fiches", "dialogues")
FORMATS = {
    "saisies": "numéro|réponse|autre réponse juste et courante (arabe sans voyelles, sauf « [voyelles exigées] »)",
    "ordres": "numéro|lettres dans l'ordre (cab)|autre ordre juste… (certaines étiquettes sont des pièges)",
    "mots": "numéro|numéros des mots à toucher (2,5)",
    "tris": "numéro|une lettre de catégorie par carte, dans l'ordre des cartes (AABCA)",
    "analyses": "numéro|une lettre par question, dans l'ordre, tous les mots à la suite (bacab)",
    "tableaux": "numéro|case 1|case 2… (avec les voyelles)",
    "trous": "numéro|trou 1|trou 2… (avec les voyelles)",
    "paires": "numéro|une lettre par élément 1, 2, 3… (cabd)",
    "choix": "numéro|la ou les lettres justes (B, ou ACD si plusieurs réponses sont permises)",
}
CONSIGNE_ESSAI = """ESSAI À L'AVEUGLE. Tu joues un excellent élève francophone (niveau professeur d'arabe classique, nahw et sarf).
Les énoncés sont donnés SANS les solutions ; un programme comparera. But : trouver les exercices faux, ambigus, ou dont une réponse juste serait refusée.
- Réponds de tête, à TOUTES les questions. N'ouvre aucun autre fichier que les tiens (jamais « sol » ni le dépôt), n'écris pas de script pour répondre.
- Lis chaque fichier en entier, puis ajoute aussitôt tes réponses dans ton fichier de sortie, une ligne par question. À la fin, vérifie qu'aucun numéro ne manque.
- Énoncé faux ou ambigu : réponds au mieux et finis la ligne par « |?? raison très courte ».
- Pas des fautes : la voyelle finale écrite en fin de phrase, « nominatif / accusatif » dit d'un verbe, هٰذَا avec un petit alif.
Formats : """ + " ; ".join(f"{k} = {v}" for k, v in FORMATS.items()) + "\n"
CONSIGNE_TEXTES = """RELECTURE. Tu es professeur d'arabe classique (nahw et sarf) et correcteur de français, très rigoureux.
Des fautes ont été glissées exprès (environ une entrée sur quarante) et il reste peut-être de vraies fautes : trouve-les TOUTES, on comptera.
- Chaque entrée, mot par mot : voyelles, tanwin, shadda, hamza, cas selon la fonction, accord, genre ; sens exact du français ; la règle est-elle vraie, l'exemple l'illustre-t-il ?
- Pas des fautes : la voyelle finale en fin de phrase, la hamza de liaison écrite avec sa voyelle au début, « nominatif / accusatif » dit d'un verbe, « le professeur dit », « // » et « = ».
- Seulement ce qui est FAUX, pas les préférences de style. N'ouvre aucun autre fichier que les tiens (jamais « sol » ni le dépôt).
Après chaque fichier, ajoute à ta sortie : numéro|ce qui est faux → la bonne forme|sûr ou probable, puis la ligne « # NOM_DU_FICHIER lu ».
Le numéro est celui écrit au début de l'entrée, jamais la position dans le fichier.
"""
CONTRAIRES = [("masculin", "féminin"), ("singulier", "pluriel"), ("nominatif", "accusatif"), ("génitif", "accusatif"), ("damma", "fatha"), ("fatha", "kasra"),
              ("sujet", "complément"), ("passé", "présent"), ("défini", "indéfini"), ("avant", "après"), ("première", "dernière"), ("deux", "trois"), ("trois", "quatre"),
              ("transitif", "intransitif"), ("invariable", "variable"), ("actif", "passif")]


def net(t: str | None) -> str:
    return re.sub(r"\s+", " ", (t or "").replace("\u00a0", " ").replace("**", "")).strip()


def questions(s: list[dict], it: dict[str, dict], h: random.Random) -> dict[str, list[tuple]]:
    """Pour chaque sorte d'exercice : (énoncé, solution, id)."""
    r: dict[str, list[tuple]] = {k: [] for k in FORMATS}
    par_id = {x["id"]: x for x in s}
    for x in L.saisies(s):
        r["saisies"].append((net(x["q"]) + (" [voyelles exigées]" if par_id[x["id"]].get("harakat") else ""), x["ok"], x["id"]))
    for x in L.exercices(s):
        r["choix"].append((net(x["q"]) + " || " + " ".join(f"{L.LETTRES[k]}) {o}" for k, o in enumerate(x["o"])), "".join(x["ok"]), x["id"]))
    for x in s:
        t, fr, consigne = x["type"], net(L.texte(x.get("fr"))), net(L.propre(x.get("instruction")))
        if t == "order":
            e = list(x["answers"][0]) + list(x.get("distractors") or [])
            h.shuffle(e)
            r["ordres"].append((f"« {fr} » {consigne} : " + " ".join(f"{LETTRES[k]}) {w}" for k, w in enumerate(e)), {"t": e, "ok": x["answers"]}, x["id"]))
        elif t == "spot":
            r["mots"].append((f"{consigne} : " + " ".join(f"{k}){w}" for k, w in enumerate(x["words"], 1)) + f" ({fr})", [k + 1 for k in x["answers"]], x["id"]))
        elif t == "sort":
            c = list(x["cards"])
            h.shuffle(c)
            cartes = [net(it[z["item"]]["ar"] if z.get("item") in it else L.texte(z)) for z in c]
            r["tris"].append((f"{consigne} | " + " ; ".join(f"{LETTRES[k].upper()}) {net(L.texte(z))}" for k, z in enumerate(x["categories"])) + " | "
                              + " ; ".join(f"{k}) {z}" for k, z in enumerate(cartes, 1)), "".join(LETTRES[z["category"]].upper() for z in c), x["id"]))
        elif t == "analysis":
            blocs, sol = [], ""
            for c in x["targets"]:
                pas = []
                for p in c["steps"]:
                    o = list(range(len(p["choices"])))
                    h.shuffle(o)
                    pas.append(net(L.texte(p["ask"])) + " " + " ".join(f"{LETTRES[k]}) {net(L.texte(p['choices'][z]))}" for k, z in enumerate(o)))
                    sol += LETTRES[o.index(p["answer"])]
                blocs.append(f"« {x['words'][c['word']]} » : " + " / ".join(pas))
            r["analyses"].append((f"{consigne} {' '.join(x['words'])} ({fr}) ⇒ " + " || ".join(blocs), sol, x["id"]))
        elif t == "fill_table":
            sol, lignes = [], []
            for ligne in x["rows"]:
                cases = []
                for z in ligne["cells"]:
                    if z.get("given") is None:
                        sol.append(z["answers"])
                    cases.append(net(L.texte(z["given"])) if z.get("given") is not None else f"__{len(sol)}__")
                lignes.append(" | ".join(cases))
            r["tableaux"].append((f"{consigne} [" + " | ".join(net(L.texte(c)) for c in x["columns"]) + "] " + " // ".join(lignes), sol, x["id"]))
        elif t == "match" and x.get("mode") != "sing-plur":
            mots = [it[z] for z in x["items"]]
            o = list(range(len(mots)))
            h.shuffle(o)
            r["paires"].append((" ; ".join(f"{k}) {z['ar']}" for k, z in enumerate(mots, 1)) + " | " + " ; ".join(f"{LETTRES[k]}) {net(L.propre(mots[z]['fr']))}" for k, z in enumerate(o)),
                                "".join(LETTRES[o.index(k)] for k in range(len(mots))), x["id"]))
        elif t == "fill_gap" and len(x["gaps"]) > 1:
            q = x["sentence"]
            for k in range(len(x["gaps"])):
                q = q.replace("{%d}" % k, f"__{k + 1}__")
            r["trous"].append((f"{consigne} {q} ({fr}) | choix : " + " ; ".join(x["options"]), [g["answers"] for g in x["gaps"]], x["id"]))
    return r


def fausser(t: str, h: random.Random) -> tuple[str, str] | None:
    """Une faute glissée exprès : un mot français remplacé par son contraire, ou une voyelle changée."""
    c = [(a, b, m) for a, b in CONTRAIRES for m in re.finditer(rf"\b{a}\b", t)]
    if c and h.random() < .45:
        a, b, m = h.choice(c)
        return t[:m.start()] + b + t[m.end():], f"{a} → {b}"
    return L.planter(t, h)


def ecrire(dossier: Path, sorte: str, lignes: list[str], solution: dict, taille: int = 30000) -> None:
    (dossier / "sol" / f"{sorte}.json").write_text(json.dumps(solution, ensure_ascii=False), encoding="utf-8")
    blocs: list[list[str]] = [[]]
    for ligne in lignes:
        if blocs[-1] and sum(map(len, blocs[-1])) + len(ligne) > taille:
            blocs.append([])
        blocs[-1].append(ligne)
    for k, b in enumerate(blocs):
        (dossier / "in" / f"{sorte}_{k:02d}.txt").write_text("\n".join(b) + "\n", encoding="utf-8")
    print(f"{sorte} : {len(lignes)} entrées, {len(blocs)} fichier(s)")


def preparer(dossier: Path, cours: str | None) -> None:
    for d in ("in", "sol", "out"):
        (dossier / d).mkdir(parents=True, exist_ok=True)
    (dossier / "consigne_essai.txt").write_text(CONSIGNE_ESSAI, encoding="utf-8")
    (dossier / "consigne_textes.txt").write_text(CONSIGNE_TEXTES, encoding="utf-8")
    s, it, h = L.ecrans(cours), L.elements(cours), random.Random(41)
    for sorte, q in questions(s, it, h).items():
        if q:
            ecrire(dossier, sorte, [f"{n}. {z[0]}" for n, z in enumerate(q, 1)], {n: {"id": i, "s": sol, "q": e} for n, (e, sol, i) in enumerate(q, 1)})
    for sorte in TEXTES:
        vus: dict[str, str] = {}
        for e in L.entrees(sorte, s, it):
            vus.setdefault(net(e["t"]), e["id"])
        lignes, sol = [], {}
        for n, (t, i) in enumerate(((t, i) for t, i in vus.items() if len(t) > 11), 1):
            f = fausser(t, h) if h.random() < (.3 if sorte == "dialogues" else .025) else None
            lignes.append(f"{n}. {f[0] if f else t}")
            sol[n] = {"id": i, "t": t, "f": f[1] if f else None}
        if lignes:
            ecrire(dossier, sorte, lignes, sol)


def comparer(dossier: Path, sorte: str) -> None:
    sol = {int(k): v for k, v in json.loads((dossier / "sol" / f"{sorte}.json").read_text(encoding="utf-8")).items()}
    rep: dict[int, list[str]] = {}
    lus: set[str] = set()
    for f in sorted((dossier / "out").glob(f"{sorte}_*.txt")):
        texte = f.read_text(encoding="utf-8")
        lus |= set(re.findall(r"# (\S+?)(?:\.txt)? lu", texte))
        for m in re.finditer(r"^\s*(\d+)\s*\|(.*)$", texte, re.M):
            rep[int(m[1])] = [z.strip() for z in m[2].split("|")]
    if sorte in TEXTES:
        numeros = {int(m) for f in lus if (p := dossier / "in" / f"{f}.txt").exists() for m in re.findall(r"^(\d+)\. ", p.read_text(encoding="utf-8"), re.M)}
        glissees = {n for n in numeros if sol[n]["f"]}
        for n in sorted(set(rep) - glissees):
            print(n, sol[n]["id"] if n in sol else "?", "|", " | ".join(rep[n]))
        print(f"{sorte} : {len(numeros)} entrées lues ; fautes glissées retrouvées {len(glissees & set(rep))}/{len(glissees)} ; {len(set(rep) - glissees)} signalements à vérifier")
        print("manquées :", [sol[n]["f"] for n in sorted(glissees - set(rep))][:20])
        return
    ecarts = 0
    for n, v in sol.items():
        if n not in rep:
            continue
        r, juste = rep[n], v["s"]
        dits = [z for z in r if z and not z.startswith("??")]
        if sorte == "saisies":
            faux = [z for z in dits if L.ecrit(z) not in {L.ecrit(a) for a in juste}]
        elif sorte == "ordres":
            suites = [[juste["t"][LETTRES.index(c)] for c in z if LETTRES.index(c) < len(juste["t"])] for z in dits if re.fullmatch("[a-z]+", z)]
            faux = [" ".join(z) for z in suites if z not in juste["ok"]]
        elif sorte in ("tableaux", "trous"):
            faux = [f"{k + 1} : {r[k] if k < len(r) else ''}" for k, a in enumerate(juste) if L.ecrit(r[k] if k < len(r) else "") not in {L.ecrit(z) for z in a}]
        elif sorte == "mots":
            faux = [] if sorted(re.findall(r"\d+", r[0])) == sorted(map(str, juste)) else [r[0]]
        else:
            faux = [] if re.sub("[^A-Za-z]", "", r[0]) == juste else [r[0]]
        if faux or any(z.startswith("??") for z in r):
            ecarts += bool(faux)
            attendu = juste["ok"][:2] if sorte == "ordres" else juste[:3] if isinstance(juste, list) else juste
            print(n, v["id"], "|", v["q"][:400], "| lecteur :", " / ".join(faux) or "d'accord", "| app :", attendu, "|", " ".join(z for z in r if z.startswith("??")))
    print(f"{sorte} : {len(rep)} réponses sur {len(sol)} ; {ecarts} écarts")


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("action", choices=("preparer", "comparer"))
    p.add_argument("dossier", type=Path)
    p.add_argument("sorte", nargs="?", choices=(*FORMATS, *TEXTES))
    p.add_argument("--cours", help="un cours ou un chapitre : medine-t4, medine-t4/l15")
    a = p.parse_args()
    if a.action == "preparer":
        preparer(a.dossier, a.cours)
    elif a.sorte:
        comparer(a.dossier, a.sorte)
    else:
        p.error("quelle sorte comparer ?")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
