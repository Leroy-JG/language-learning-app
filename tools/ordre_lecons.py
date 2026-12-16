#!/usr/bin/env python3
"""Ordre des leçons d'un chapitre : alterner les sortes de leçons sans rien placer avant ce dont il a besoin.

Règle (demande de l'utilisateur, 16 décembre) : dans un chapitre, jamais trois leçons de la même sorte à la suite
(sauf les révisions), jamais deux dialogues à la suite ; si c'est vraiment impossible sans placer une leçon avant ce
dont elle a besoin, on le garde, mais on l'évite au mieux.

Garanties de l'ordre proposé (déplacements « vers plus tard » seulement) :
- une règle (grammar), une révision (review), une écoute (listening) et le bilan (quiz) ne bougent pas les uns par
  rapport aux autres, et tout ce qui venait après une règle reste après elle (une leçon peut avoir besoin d'une règle
  vue avant elle) ;
- une leçon d'exercices (practice) ou un dialogue peuvent seulement être repoussés (on ne les avance jamais) ;
- une leçon de vocabulaire peut être repoussée seulement si aucune des leçons qu'elle saute n'emploie ses mots
  (cartes présentées : arabe sans voyelles, avec ou sans article et petits mots collés) ;
- une leçon d'exercices qui porte sur un texte (elle cite un écran du dialogue, ou son titre parle du « texte »)
  reste après ce dialogue ;
- l'ordre des dialogues entre eux, des exercices entre eux et des leçons de vocabulaire entre elles est gardé.
Une leçon de vocabulaire avancée devant une règle n'est jamais proposée ici : c'est une décision à prendre à la
main, en lisant la leçon (option --avancer, voir plus bas).

Usage :
  python3 tools/ordre_lecons.py                 # bilan de tous les cours
  python3 tools/ordre_lecons.py medine-t2 l27   # détail d'un chapitre, ordre proposé
  python3 tools/ordre_lecons.py --ecrire        # écrit l'ordre proposé dans les chapter.json
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"
LETTER = {"vocabulary": "V", "grammar": "G", "practice": "P", "dialogue": "D", "review": "R",
          "quiz": "Q", "test": "T", "exam": "E", "listening": "L"}
HARAKAT = re.compile("[\u064B-\u0652\u0670\u0640]")
AR_WORD = re.compile("[\u0621-\u064A\u0671\u064B-\u0652\u0670]+")
PREFIXES = ("وَال", "فَال", "بِال", "كَال", "لِل", "وال", "فال", "بال", "كال", "لل", "ال", "و", "ف", "ب", "ل", "ك")


def bare(s):
    s = HARAKAT.sub("", s)
    return s.replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ٱ", "ا").replace("ى", "ي").replace("ة", "ه")


def forms(word):
    """Formes d'un mot sans voyelles : tel quel et sans article ou petit mot collé."""
    w = bare(word)
    out = {w}
    for p in ("وال", "فال", "بال", "كال", "لل", "ال", "و", "ف", "ب", "ل", "ك"):
        if w.startswith(p) and len(w) - len(p) >= 3:
            out.add(w[len(p):])
    return out


def strings(node):
    if isinstance(node, str):
        yield node
    elif isinstance(node, dict):
        for v in node.values():
            yield from strings(v)
    elif isinstance(node, list):
        for v in node:
            yield from strings(v)


class Act:
    def __init__(self, cid, d, items):
        self.id = d["id"]
        self.short = d["id"].split(".")[-1]
        self.type = d["type"]
        self.letter = LETTER[self.type]
        self.title = d["title"]
        text = list(strings(d["screens"]))
        self.tokens = set()
        for t in text:
            for w in AR_WORD.findall(t):
                self.tokens |= forms(w)
        raw = json.dumps(d, ensure_ascii=False)
        self.refs = set(re.findall(r'"(?:item|target)": "([wp]:[^"]+)"', raw)) | set(re.findall(r'"([wp]:[^"]+)"', raw))
        self.presented = set()
        for s in d["screens"]:
            if s["type"] == "present" and s.get("item"):
                self.presented.add(s["item"])
        self.words = set()
        for iid in self.presented:
            it = items.get(iid)
            if not it or it["kind"] != "word":
                continue
            for part in [it["ar"]] + ([it["plural"]] if it.get("plural") else []):
                for w in AR_WORD.findall(part):
                    self.words |= {f for f in forms(w) if len(f) >= 3}
        self.screen_ids = {s["id"] for s in d["screens"]}
        self.text_refs = set(re.findall(r'"dialogue": "([^"]+)"', raw))
        self.about_text = bool(re.search(r"\btexte\b", self.title, re.I))


def uses(b, a):
    """b emploie-t-il les mots présentés par la leçon de vocabulaire a ?"""
    if b.refs & a.presented:
        return True
    return bool(b.tokens & a.words)


def load(level, cid):
    d = ROOT / level / cid
    chapter = json.loads((d / "chapter.json").read_text())
    items = {it["id"]: it for it in json.loads((d / "items.json").read_text())} if (d / "items.json").exists() else {}
    # Les mots des chapitres précédents ne comptent pas : seul le vocabulaire de ce chapitre crée une dépendance.
    acts = []
    for s in chapter["sections"]:
        for a in s["activities"]:
            acts.append(Act(cid, json.loads((d / f"{a}.json").read_text()), items))
    return chapter, acts


def edges(acts):
    """Arêtes « a doit rester avant b » (indices de l'ordre d'origine)."""
    n = len(acts)
    must = set()
    fixed = {"G", "R", "L", "Q", "T", "E"}
    for i in range(n):
        a = acts[i]
        for j in range(i + 1, n):
            b = acts[j]
            if a.letter in fixed:
                must.add((i, j))  # rien ne recule devant une règle, une révision, une écoute, le bilan
            elif a.letter == b.letter:
                must.add((i, j))  # même sorte : ordre gardé
            elif a.letter == "V" and uses(b, a):
                must.add((i, j))
            elif a.letter == "D" and b.letter == "P" and (b.text_refs & a.screen_ids or b.about_text):
                must.add((i, j))
            elif a.letter == "D" and b.letter in fixed:
                pass  # un dialogue peut passer après une règle venue plus tard : il n'en avait pas besoin
    # Ce qui est « fixe » ne passe pas devant ce qui était avant lui ? Non : seuls les déplacements vers plus tard
    # sont permis ; donc si i < j et que j est fixe, i peut aller après j (rien ne dépend de i)… sauf si j dépend de i.
    for j in range(n):
        b = acts[j]
        if b.letter in fixed:
            for i in range(j):
                a = acts[i]
                if a.letter in fixed:
                    must.add((i, j))
                elif a.letter == "V" and uses(b, a):
                    must.add((i, j))
                elif a.letter == "D" and b.letter == "G":
                    pass
                elif a.letter in ("P", "D") and b.letter in ("Q", "T", "E", "L"):
                    must.add((i, j))  # le bilan et l'écoute restent à la fin
                elif a.letter == "V" and b.letter in ("Q", "T", "E", "L"):
                    must.add((i, j))
    return must


def cost(seq):
    bad = 0
    for i in range(len(seq)):
        if i >= 2 and seq[i] == seq[i - 1] == seq[i - 2] and seq[i] not in "RQTE":
            bad += 1
        if i >= 1 and seq[i] == seq[i - 1] == "D":
            bad += 1
    return bad


def best_order(acts):
    n = len(acts)
    must = edges(acts)
    preds = {j: {i for (i, k) in must if k == j} for j in range(n)}
    letters = [a.letter for a in acts]
    best = [None, None]
    # Recherche en largeur limitée (faisceau) : état = (placés, suite des lettres), coût = fautes + déplacements.
    beam = [(0, 0, (), frozenset())]
    for step in range(n):
        nxt = {}
        for bad, moved, order, placed in beam:
            for j in range(n):
                if j in placed or not preds[j] <= placed:
                    continue
                seq = "".join(letters[k] for k in order) + letters[j]
                b2 = bad + (cost(seq[-3:]) - cost(seq[-3:-1]) if len(seq) >= 2 else 0)
                m2 = moved + abs(j - step)
                key = (placed | {j}, seq[-2:])
                cand = (b2, m2, order + (j,), placed | {j})
                if key not in nxt or (cand[0], cand[1]) < (nxt[key][0], nxt[key][1]):
                    nxt[key] = cand
        beam = sorted(nxt.values(), key=lambda c: (c[0], c[1]))[:4000]
    bad, moved, order, _ = beam[0]
    return [acts[k] for k in order], bad


def chapters():
    course = json.loads((ROOT / "course.json").read_text())
    for level in course["levels"]:
        for cid in json.loads((ROOT / level / "level.json").read_text())["chapters"]:
            yield level, cid


def main(argv):
    write = "--ecrire" in argv
    args = [a for a in argv if not a.startswith("--")]
    targets = [(args[0], args[1])] if len(args) >= 2 else list(chapters())
    total_before = total_after = 0
    for level, cid in targets:
        chapter, acts = load(level, cid)
        before = cost("".join(a.letter for a in acts))
        order, after = best_order(acts)
        total_before += before
        total_after += after
        if len(args) >= 2 or after or before:
            print(f"{level} {cid}: {''.join(a.letter for a in acts)} ({before}) -> {''.join(a.letter for a in order)} ({after})")
        if len(args) >= 2:
            for a in order:
                print(f"   {a.letter} {a.short:12} {a.title}")
    print(f"fautes : {total_before} avant, {total_after} après")


if __name__ == "__main__":
    main(sys.argv[1:])
