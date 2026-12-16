#!/usr/bin/env python3
"""Ordre des leçons d'un chapitre : alterner les sortes de leçons sans rien placer avant ce dont il a besoin.

Règle (demande de l'utilisateur, 16 décembre) : dans un chapitre, jamais trois leçons de la même sorte à la suite
(sauf les révisions), jamais deux dialogues à la suite ; si c'est vraiment impossible sans placer une leçon avant ce
dont elle a besoin, on le garde, mais on l'évite au mieux.

Garanties de l'ordre proposé :
- les règles (grammar) gardent leur ordre entre elles, et les révisions (review), l'écoute (listening) et le bilan
  (quiz, défis) restent à leur place relative ; l'ordre des dialogues entre eux et des leçons de vocabulaire entre elles est gardé
  (les exercices peuvent changer d'ordre : chacun vient après ce dont il a besoin) ;
- un dialogue reste après tout ce qui le précédait (il ne peut qu'être repoussé) ;
- une leçon B reste après une leçon A qui la précédait quand B emploie une forme arabe (mot vocalisé, sans sa
  dernière voyelle) que le cours montre pour la première fois dans A, ou un mot présenté par A (leçon de vocabulaire :
  arabe sans voyelles, avec ou sans article, pluriel compris) ;
- une leçon reste après une règle venue avant elle si son titre en reprend un mot du titre (« le passif »,
  « l'impératif ») ;
- une leçon d'exercices sur un texte (elle cite un écran du dialogue, ou son titre parle du « texte ») reste après ce
  dialogue.
Ces contrôles automatiques ne voient pas tout (une règle appliquée à des mots nouveaux) : chaque ordre proposé se
relit à la main avant d'être écrit (détail d'un chapitre : la liste des leçons avancées devant une règle).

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
        self.stems = stems_of(d)
        self.text_refs = set(re.findall(r'"dialogue": "([^"]+)"', raw))
        self.about_text = bool(re.search(r"\btexte\b", self.title, re.I))
        french = " ".join(strings(d["screens"]))
        self.is_sequel = bool(re.search(r"suite de l.exercice|\(suite\)", french, re.I))
        self.mentions_text = bool(re.search(r"\b(le|du|ce|au|dans le) texte\b", french, re.I))


def uses(b, a):
    """b emploie-t-il les mots présentés par la leçon a ? (même avec une terminaison collée : سَيِّدَتِي pour سَيِّدٌ)"""
    if b.refs & a.presented:
        return True
    if b.tokens & a.words:
        return True
    return any(t.startswith(w) and len(t) - len(w) <= 4 for w in a.words if len(w) >= 3 for t in b.tokens)


VOWELS = set("\u064B\u064C\u064D\u064E\u064F\u0650\u0651\u0652")


def stem(word):
    """Forme vocalisée d'un mot sans sa dernière voyelle (cas, mode) : « بِيعَ » → « بِيع »."""
    w = word.replace("\u0640", "")
    while w and w[-1] in VOWELS:
        w = w[:-1]
    return w


STOP = {"exercice", "exercices", "leçon", "lecon", "phrases", "texte", "questions", "verbe", "verbes", "livre",
        "mots", "nouveaux", "nouvelles", "autres", "encore", "toutes", "tous", "entre", "avant", "après", "apres",
        "chapitre", "réponses", "reponses", "rappel", "revoir", "ensemble", "comment", "quand", "deux", "trois",
        "quatre", "cinq", "noms", "nom", "sens", "forme", "formes", "fin", "première", "premiere", "lettre", "lettres"}


def exercise_key(title):
    """Numéros d'exercice d'un titre (« Exercices 7 et 8 : … » → {7, 8}) et racine du titre sans sa partie entre
    parenthèses (« Exercice 5 (1 à 3) » et « Exercice 5 (suite) » ont la même racine)."""
    t = re.sub(r"\{ar\|[^}]*\}", "", title)
    head = t.split(":")[0]
    nums = set()
    m = re.match(r"\s*Exercices?\s+([\d\s,età-]+)", head)
    if m:
        part = m.group(1)
        for a_, b_ in re.findall(r"(\d+)\s*à\s*(\d+)", part):
            nums |= set(range(int(a_), int(b_) + 1))
        nums |= {int(x) for x in re.findall(r"\d+", part)}
    root = re.sub(r"\s*\([^)]*\)\s*$", "", t).strip().lower()
    return nums, root


def same_exercise(a, b):
    na, ra = exercise_key(a.title)
    nb, rb = exercise_key(b.title)
    return bool(na & nb) or ra == rb or b.is_sequel


def keywords(title):
    t = re.sub(r"\{ar\|[^}]*\}", " ", title.lower())
    words = set(re.findall(r"[a-zàâäçéèêëîïôöùûüœ'-]+", t))
    out = set()
    for w in words:
        w = w.split("'")[-1].strip("-")
        if len(w) >= 5 and w not in STOP:
            out.add(w)
    return out


_INTRO = None


def intro_index():
    """Pour chaque forme vocalisée, l'activité du cours où elle apparaît la première fois (ordre d'origine)."""
    global _INTRO
    if _INTRO is not None:
        return _INTRO
    first = {}
    for level, cid in chapters():
        d = ROOT / level / cid
        chapter = json.loads((d / "chapter.json").read_text())
        for sec in chapter["sections"]:
            for a in sec["activities"]:
                act = json.loads((d / f"{a}.json").read_text())
                for t in strings(act["screens"]):
                    for w in AR_WORD.findall(t):
                        first.setdefault(stem(w), act["id"])
    _INTRO = first
    return first


def stems_of(act_json):
    out = set()
    for t in strings(act_json["screens"]):
        for w in AR_WORD.findall(t):
            out.add(stem(w))
    return out


BONUS = {"sarf-1", "sarf-2", "ajroumiya"}
CONSTRAINTS = Path(__file__).resolve().parent / "ordre_contraintes.json"


def manual_constraints(level, cid):
    """Paires « A reste avant B » décidées à la main après relecture (tools/ordre_contraintes.json)."""
    if not CONSTRAINTS.exists():
        return []
    return json.loads(CONSTRAINTS.read_text()).get(f"{level}/{cid}", [])


def edges(acts, level=None, cid=None):
    """Arêtes « a doit rester avant b » (indices de l'ordre d'origine)."""
    first = intro_index()
    n = len(acts)
    must = set()
    fixed = {"R", "L", "Q", "T", "E"}
    for i in range(n):
        a = acts[i]
        introduced = {k for k in a.stems if first.get(k) == a.id}
        for j in range(i + 1, n):
            b = acts[j]
            if a.letter in fixed or b.letter in fixed:
                must.add((i, j))
            elif a.letter == b.letter and (a.letter != "P" or same_exercise(a, b)):
                must.add((i, j))  # même sorte : ordre gardé ; pour les exercices, seulement les parties d'un même exercice
            elif a.letter == "D" and b.mentions_text:
                must.add((i, j))  # « dans le texte, tu as lu… » : la leçon reste après le dialogue
            elif b.letter == "D":
                must.add((i, j))  # un dialogue ne passe devant rien de ce qui le précédait
            elif a.words and uses(b, a):
                must.add((i, j))
            elif b.refs & a.presented:
                must.add((i, j))  # un mot présenté par a (même dans une leçon de règle) est employé par b
            elif b.stems & introduced:
                must.add((i, j))
            elif a.letter == "G" and keywords(a.title) & keywords(b.title):
                must.add((i, j))
            elif a.letter == "D" and b.letter == "P" and (b.text_refs & a.screen_ids or b.about_text):
                must.add((i, j))
    # Cours bonus (Al-Ajroumiya, Morphologie) : chaque leçon d'exercices fait la synthèse des règles qui la précèdent
    # (relecture du 16 décembre) ; elle ne passe donc devant aucune règle.
    if level in BONUS:
        for i in range(n):
            for j in range(i + 1, n):
                if acts[i].letter == "G" and acts[j].letter == "P":
                    must.add((i, j))
    index = {a.short: k for k, a in enumerate(acts)}
    for before, after in manual_constraints(level, cid):
        must.add((index[before], index[after]))
    return must


def advanced(order, acts):
    """Leçons placées devant une règle qui les précédait : à relire à la main."""
    pos = {a.id: k for k, a in enumerate(order)}
    out = []
    for j, b in enumerate(acts):
        for i in range(j):
            a = acts[i]
            if a.letter == "G" and b.letter != "G" and pos[b.id] < pos[a.id]:
                out.append((b, a))
    return out


def load(level, cid):
    d = ROOT / level / cid
    chapter = json.loads((d / "chapter.json").read_text())
    items = {it["id"]: it for it in json.loads((d / "items.json").read_text())} if (d / "items.json").exists() else {}
    acts = []
    for sec in chapter["sections"]:
        for a in sec["activities"]:
            acts.append(Act(cid, json.loads((d / f"{a}.json").read_text()), items))
    return chapter, acts


def cost(seq):
    bad = 0
    for i in range(len(seq)):
        if i >= 2 and seq[i] == seq[i - 1] == seq[i - 2] and seq[i] not in "RQTE":
            bad += 1
        if i >= 1 and seq[i] == seq[i - 1] == "D":
            bad += 1
    return bad


def best_order(acts, level=None, cid=None):
    n = len(acts)
    must = edges(acts, level, cid)
    preds = {j: {i for (i, k) in must if k == j} for j in range(n)}
    letters = [a.letter for a in acts]
    best = [None, None]
    # Recherche en largeur limitée (faisceau) : état = (placés, suite des lettres), coût = fautes + déplacements.
    # État : (fautes, inversions, déplacement, ordre, placés). Les inversions comptent les leçons de même sorte placées
    # dans le désordre (les exercices peuvent changer d'ordre, mais on garde celui du livre autant que possible).
    beam = [(0, 0, 0, (), frozenset())]
    for step in range(n):
        nxt = {}
        for bad, inv, moved, order, placed in beam:
            for j in range(n):
                if j in placed or not preds[j] <= placed:
                    continue
                seq = "".join(letters[k] for k in order) + letters[j]
                b2 = bad + (cost(seq[-3:]) - cost(seq[-3:-1]) if len(seq) >= 2 else 0)
                i2 = inv + sum(1 for k in placed if k > j and letters[k] == letters[j])
                m2 = moved + abs(j - step)
                key = (placed | {j}, seq[-2:])
                cand = (b2, i2, m2, order + (j,), placed | {j})
                if key not in nxt or cand[:3] < nxt[key][:3]:
                    nxt[key] = cand
        beam = sorted(nxt.values(), key=lambda c: c[:3])[:3000]
    bad, inv, moved, order, _ = beam[0]
    return [acts[k] for k in order], bad


def chapters():
    course = json.loads((ROOT / "course.json").read_text())
    for level in course["levels"]:
        for cid in json.loads((ROOT / level / "level.json").read_text())["chapters"]:
            yield level, cid


def write_order(level, cid, chapter, order):
    """Réécrit les parties de chapter.json dans le nouvel ordre : une partie par suite de leçons de la même partie
    d'origine (les titres des parties ne s'affichent plus dans Apprendre, mais ils restent dans le contenu)."""
    section_of = {}
    for sec in chapter["sections"]:
        for a in sec["activities"]:
            section_of[a] = sec
    out = []
    for act in order:
        code = act.id.split(".")[-1]
        sec = section_of[code]
        if out and out[-1]["_src"] is sec:
            out[-1]["activities"].append(code)
        else:
            new = {k: v for k, v in sec.items() if k != "activities"}
            new["activities"] = [code]
            new["_src"] = sec
            out.append(new)
    for o in out:
        del o["_src"]
    chapter["sections"] = out
    path = ROOT / level / cid / "chapter.json"
    path.write_text(json.dumps(chapter, ensure_ascii=False, indent=2) + "\n")


def main(argv):
    write = "--ecrire" in argv
    args = [a for a in argv if not a.startswith("--")]
    targets = [(args[0], args[1])] if len(args) >= 2 else list(chapters())
    total_before = total_after = 0
    for level, cid in targets:
        chapter, acts = load(level, cid)
        before = cost("".join(a.letter for a in acts))
        order, after = best_order(acts, level, cid)
        total_before += before
        total_after += after
        if len(args) >= 2 or after or before:
            print(f"{level} {cid}: {''.join(a.letter for a in acts)} ({before}) -> {''.join(a.letter for a in order)} ({after})")
        if len(args) >= 2:
            for a in order:
                print(f"   {a.letter} {a.short:12} {a.title}")
            for b, a in advanced(order, acts):
                print(f"   ! {b.short} passe devant la règle {a.short} ({a.title})")
        if write and after < before:
            write_order(level, cid, chapter, order)
    print(f"fautes : {total_before} avant, {total_after} après")


if __name__ == "__main__":
    main(sys.argv[1:])
