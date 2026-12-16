#!/usr/bin/env python3
"""Aide à écrire les mots cliquables d'un chapitre (docs/dialogues.md § 5).

Pour chaque réplique des dialogues du chapitre, liste ses mots (numérotés comme `Gloss.w`) et, pour chacun, la carte
de vocabulaire qui lui ressemble (même lettres une fois ôtés voyelles, article, préfixes و ف ب ل ك أ et pronoms
collés), avec le chapitre où elle est enseignée :
  ✓ t1/l05   déjà enseigné avant ce chapitre        = enseigné dans ce chapitre
  ?          aucune carte trouvée (mot nouveau, ou forme conjuguée : à juger soi-même)
  ≈          ressemblance par les lettres seulement (voyelles différentes : souvent un autre mot)
La ressemblance est grossière : elle aide à choisir, elle ne décide pas. Les mots déjà annotés sont marqués ★.

Usage : python3 tools/mots_dialogues.py medine-t2 l01 [--compact]   (--compact : une ligne par réplique ;
✓ sans marque = enseigné avant)
"""
import json
import re
import sys
from pathlib import Path

CONTENU = Path(__file__).resolve().parent.parent / "app/src/main/assets/content/ar"
HARAKAT = re.compile("[ً-ْٰـ]")
PONCT = "،.؟!:؛«»\"()…"
PREFIXES = ["وال", "فال", "بال", "كال", "لل", "ال", "و", "ف", "ب", "ل", "ك", "أ", "س"]
SUFFIXES = ["كما", "هما", "كم", "كن", "هم", "هن", "ها", "نا", "ني", "ه", "ك", "ي", "ون", "ين", "ان", "ات", "وا",
            "تم", "تن", "ت", "ة", "ا"]


def nu(t: str) -> str:
    t = HARAKAT.sub("", t).strip(PONCT + " ")
    for a, b in (("أ", "ا"), ("إ", "ا"), ("آ", "ا"), ("ٱ", "ا"), ("ى", "ي"), ("ة", "ه")):
        t = t.replace(a, b)
    return t


FIN = re.compile("[\u064B-\u0650\u0652]+$")  # tanwin, voyelle brève ou sukūn final (le cas)
VPREF = ["وَال", "فَال", "بِال", "كَال", "لِل", "ال", "وَ", "فَ", "بِ", "لِ", "كَ", "أَ", "سَ"]


def nv(t: str) -> str:
    """Forme vocalisée sans la ponctuation, sans le cas final, l'article et la shadda de lettre solaire ôtés."""
    t = t.strip(PONCT + " ").replace("\u0640", "")
    t = FIN.sub("", t)
    if t.startswith("ال"):
        t = t[2:].lstrip("\u0652")
        t = t[0] + t[1:].replace("\u0651", "", 1) if len(t) > 1 and t[1] == "\u0651" else t
    return t


def vformes(mot: str) -> set[str]:
    out = {nv(mot)}
    brut = mot.strip(PONCT + " ")
    for p in VPREF:
        if brut.startswith(p) and len(brut) > len(p) + 2:
            out.add(nv(brut[len(p):] if not p.endswith("ال") else "ال" + brut[len(p):]))
    return out


def formes(mot: str) -> set[str]:
    """Le mot et ses formes sans préfixes ni suffixes (au plus un de chaque, puis l'article)."""
    base = nu(mot)
    out = {base}
    for p in [""] + [nu(x) for x in PREFIXES]:
        if p and not base.startswith(p):
            continue
        sans_p = base[len(p):]
        if len(sans_p) < 2:
            continue
        out.add(sans_p)
        for s in [nu(x) for x in SUFFIXES]:
            if sans_p.endswith(s) and len(sans_p) - len(s) >= 2:
                out.add(sans_p[: -len(s)])
                out.add(sans_p[: -len(s)] + "ه")  # tāʾ marbūṭa devant un pronom : سَاعَتُكَ → سَاعَة
    return out


def cartes() -> list[tuple[str, str, str, str, str]]:
    """(niveau, chapitre, id, arabe, français) de chaque carte, dans l'ordre du parcours."""
    cours = json.loads((CONTENU / "course.json").read_text(encoding="utf-8"))
    out = []
    for niveau in cours["levels"]:
        lv = json.loads((CONTENU / niveau / "level.json").read_text(encoding="utf-8"))
        for chap in lv["chapters"]:
            f = CONTENU / niveau / chap / "items.json"
            if f.exists():
                for e in json.loads(f.read_text(encoding="utf-8")):
                    for ar in [e["ar"]] + ([e["plural"]] if e.get("plural") else []):
                        out.append((niveau, chap, e["id"], ar, e["fr"]))
    return out


def main() -> int:
    niveau, chap = sys.argv[1], sys.argv[2]
    cours = json.loads((CONTENU / "course.json").read_text(encoding="utf-8"))
    ordre = []
    for niv in cours["levels"]:
        ordre += [(niv, c) for c in json.loads((CONTENU / niv / "level.json").read_text(encoding="utf-8"))["chapters"]]
    rang = {k: i for i, k in enumerate(ordre)}
    ici = rang[(niveau, chap)]
    index: dict[str, tuple] = {}
    vindex: dict[str, tuple] = {}
    for niv, c, ident, ar, fr in cartes():
        if " " in ar.strip():
            continue
        cle = nu(ar)
        for k in {cle, cle[2:] if cle.startswith("ال") else cle}:
            if k not in index or rang[(niv, c)] < rang[(index[k][0], index[k][1])]:
                index[k] = (niv, c, ident, fr)
        k = nv(ar)
        if k not in vindex or rang[(niv, c)] < rang[(vindex[k][0], vindex[k][1])]:
            vindex[k] = (niv, c, ident, fr)
    racine = CONTENU / niveau / chap
    chapitre = json.loads((racine / "chapter.json").read_text(encoding="utf-8"))
    for section in chapitre["sections"]:
        for act in section["activities"]:
            d = json.loads((racine / f"{act}.json").read_text(encoding="utf-8"))
            for s in d["screens"]:
                if s["type"] != "dialogue":
                    continue
                print(f"\n## {s['id']} — {s['title']}")
                for i, l in enumerate(s["lines"]):
                    annotes = {g["w"] for g in l.get("glosses", [])}
                    if "--compact" in sys.argv:
                        print(f"[{i}] {l['fr']}")
                    else:
                        print(f"\n[{i}] {s['speakers'][l['speaker']]['name']} : {l['ar']}\n    {l['fr']}")
                    compact = "--compact" in sys.argv
                    morceaux = []
                    for w, mot in enumerate(l["ar"].split(" ")):
                        trouve, approx = None, False
                        for f in sorted(vformes(mot), key=len, reverse=True):
                            if f in vindex:
                                trouve = vindex[f]
                                break
                        if not trouve:
                            for f in sorted(formes(mot), key=len, reverse=True):
                                if f in index:
                                    trouve, approx = index[f], True
                                    break
                        if trouve:
                            r = rang[(trouve[0], trouve[1])]
                            signe = "✓" if r < ici else ("=" if r == ici else "après")
                            info = (f"{signe}{'≈' if approx else ' '} {trouve[0].replace('medine-', '')}/{trouve[1]} "
                                    f"{trouve[2]} « {trouve[3]} »")
                        else:
                            info = "?"
                        if compact:
                            court = "✓" if trouve and info.startswith("✓ ") else ("?" if not trouve else info.split(" ")[0])
                            morceaux.append(f"{w}:{mot}{'' if court == '✓' else '[' + court + (' ' + trouve[3][:25] if trouve and court != '?' else '') + ']'}")
                        else:
                            print(f"    {'★' if w in annotes else ' '}{w:2d} {mot:22s} {info}")
                    if compact:
                        print("    " + "  ".join(morceaux))
    return 0


if __name__ == "__main__":
    sys.exit(main())
