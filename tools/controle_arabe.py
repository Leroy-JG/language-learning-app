#!/usr/bin/env python3
"""Contrôle orthographique approfondi de tout l'arabe du contenu (heuristiques, à vérifier à la main).
Usage : lint_ar.py <racine contenu ar> [règle ...]
"""
import json, pathlib, re, sys, unicodedata, collections

ROOT = pathlib.Path(sys.argv[1])
ONLY = set(sys.argv[2:])

FATHATAN, DAMMATAN, KASRATAN, FATHA, DAMMA, KASRA, SHADDA, SUKUN = "ًٌٍَُِّْ"
DAGGER = "ٰ"
MARKS = set("ًٌٍَُِّْٰٕٓٔ")
VOWELS = {FATHATAN, DAMMATAN, KASRATAN, FATHA, DAMMA, KASRA, SUKUN}
TANWIN = {FATHATAN, DAMMATAN, KASRATAN}
SOLAR = set("تثدذرزسشصضطظلن")
LUNAR = set("اأإآبجحخعغفقكموهي")

def is_letter(c):
    return "ء" <= c <= "غ" or "ف" <= c <= "ي" or c == "ٱ"

def nfc(s):
    return unicodedata.normalize("NFC", s)

AR_SEG = re.compile(r"\{ar\|([^}]*)\}")
HAS_AR = re.compile("[ء-ي]")

texts = []  # (where, text, kind)  kind: ok | wrongish

def add(where, text, kind="ok"):
    if not isinstance(text, str) or not HAS_AR.search(text):
        return
    if "{ar|" in text:
        for m in AR_SEG.finditer(text):
            texts.append((where, nfc(m.group(1)), kind, "markup"))
    else:
        texts.append((where, nfc(text), kind, "plain"))

def walk(o, where, kind="ok"):
    if isinstance(o, dict):
        for k, v in o.items():
            walk(v, f"{where}.{k}", kind)
    elif isinstance(o, list):
        for i, v in enumerate(o):
            walk(v, f"{where}[{i}]", kind)
    else:
        add(where, o, kind)

def screen_texts(s, graded):
    sid = s["id"]
    t = s["type"]
    wrong = {}
    if t in ("question", "multi"):
        good = {s["answer"]} if t == "question" else set(s["answers"])
        for i, c in enumerate(s["choices"]):
            walk(c, f"{sid}.choices[{i}]", "ok" if i in good else "wrongish")
        rest = {k: v for k, v in s.items() if k != "choices"}
        walk(rest, sid)
    elif t == "fill_gap":
        good = {a for g in s["gaps"] for a in g["answers"]}
        for i, o in enumerate(s["options"]):
            add(f"{sid}.options[{i}]", o, "ok" if o in good else "wrongish")
        # phrase complète (première réponse de chaque trou)
        sent = s["sentence"]
        for i, g in enumerate(s["gaps"]):
            sent = sent.replace("{%d}" % i, g["answers"][0])
        add(f"{sid}.phrase", sent)
        rest = {k: v for k, v in s.items() if k not in ("options", "sentence")}
        walk(rest, sid)
    elif t == "order":
        for i, a in enumerate(s["answers"]):
            add(f"{sid}.answers[{i}]", " ".join(a))
        for i, d in enumerate(s.get("distractors") or []):
            add(f"{sid}.distractors[{i}]", d, "wrongish")
        rest = {k: v for k, v in s.items() if k not in ("answers", "distractors")}
        walk(rest, sid)
    elif t == "spot":
        add(f"{sid}.words", " ".join(s["words"]))
        rest = {k: v for k, v in s.items() if k != "words"}
        walk(rest, sid)
    elif t == "true_false":
        st = s["statement"]
        if st.get("ar"):
            add(f"{sid}.statement.ar", st["ar"], "ok" if s["answer"] else "wrongish")
        walk({k: v for k, v in s.items() if k != "statement"}, sid)
        add(f"{sid}.statement.fr", st["fr"], "ok" if s["answer"] else "wrongish")
    elif t in ("mcq", "match", "memory", "build", "present"):
        rest = {k: v for k, v in s.items() if k not in ("item", "items", "distractors")}
        walk(rest, sid)
    else:
        walk(s, sid)

course = json.loads((ROOT / "course.json").read_text(encoding="utf-8"))
for lv in course["levels"]:
    level = json.loads((ROOT / lv / "level.json").read_text(encoding="utf-8"))
    walk({k: v for k, v in level.items() if k != "chapters"}, lv)
    for ch in level["chapters"]:
        d = ROOT / lv / ch
        chap = json.loads((d / "chapter.json").read_text(encoding="utf-8"))
        walk(chap, f"{lv}.{ch}")
        for it in json.loads((d / "items.json").read_text(encoding="utf-8")):
            walk({k: v for k, v in it.items() if k != "id"}, f"{lv}.{ch}/{it['id']}")
        for sec in chap["sections"]:
            for code in sec["activities"]:
                a = json.loads((d / f"{code}.json").read_text(encoding="utf-8"))
                graded = a["type"] in ("test", "exam")
                add(f"{a['id']}.title", a["title"])
                for s in a["screens"]:
                    screen_texts(s, graded)

PUNCT = "؟،؛.!:()«» -…\"'?,;/[]{}=+→←↔*ـ"

def split_word(w):
    """-> liste de (lettre, signes)"""
    out = []
    for c in w:
        if c in MARKS:
            if out:
                out[-1][1] += c
            else:
                out.append([" ", c])
        else:
            out.append([c, ""])
    return [(a, b) for a, b in out]

issues = collections.defaultdict(list)

def flag(rule, where, word, text, kind):
    if ONLY and rule not in ONLY:
        return
    issues[rule].append((where, word, text, kind))

def has(marks, m):
    return m in marks

def vowel_marks(marks):
    return [m for m in marks if m in VOWELS]

PREFIX1 = set("وفبكلأتسي")

def check_word(w, where, text, kind, nxt):
    letters = split_word(w)
    if not any(is_letter(a) for a, _ in letters):
        return
    n = len(letters)
    vocalized = any(m for _, m in letters)
    if not vocalized:
        return
    has_tatweel = "ـ" in w
    for i, (c, m) in enumerate(letters):
        if not is_letter(c):
            continue
        last = i == n - 1
        prev_c, prev_m = letters[i - 1] if i > 0 else ("", "")
        next_c, next_m = letters[i + 1] if i + 1 < n else ("", "")
        vm = vowel_marks(m)
        # A. plusieurs voyelles sur une lettre
        if len(vm) > 1:
            flag("A-deux-voyelles", where, w, text, kind)
        if m.count(SHADDA) > 1:
            flag("A-deux-shadda", where, w, text, kind)
        # B. shadda sans voyelle
        if SHADDA in m and not vm and DAGGER not in m:
            flag("B-shadda-sans-voyelle", where, w, text, kind)
        # C. tanwin ailleurs qu'en fin
        if any(t in m for t in TANWIN) and not last:
            rest = "".join(a for a, _ in letters[i + 1:])
            if FATHATAN in m and rest in ("ا", "ى"):
                pass
            elif DAMMATAN in m and rest == "و":
                pass  # عَمْرٌو
            else:
                flag("C-tanwin-interne", where, w, text, kind)
        # D. fathatan final sans alif
        if FATHATAN in m and last and c not in "ةءأىا":
            flag("D-fathatan-sans-alif", where, w, text, kind)
        if FATHATAN in m and next_c == "ا" and c == "ة":
            flag("D-ta-marbuta-tanwin-alif", where, w, text, kind)
        if FATHATAN in m and next_c == "ا" and c == "ء" and prev_c == "ا":
            flag("D-hamza-apres-alif-tanwin-alif", where, w, text, kind)
        if c == "ا" and FATHATAN in m:
            flag("D-tanwin-sur-alif", where, w, text, kind)
        # E. ta marbuta
        if c == "ة":
            if not last:
                flag("E-ta-marbuta-interne", where, w, text, kind)
            if prev_c and prev_c not in "اى" and FATHA not in prev_m:
                flag("E-ta-marbuta-sans-fatha", where, w, text, kind)
        # F. hamza
        if c == "أ" and KASRA in m:
            flag("F-hamza-dessus-kasra", where, w, text, kind)
        if c == "إ" and (FATHA in m or DAMMA in m or SUKUN in m):
            flag("F-hamza-dessous-pas-kasra", where, w, text, kind)
        if c == "إ" and i > 0 and not (i == 1 and prev_c in PREFIX1) and not (i == 2 and letters[0][0] in "وف"):
            flag("F-hamza-dessous-interne", where, w, text, kind)
        if c == "آ" and m:
            flag("F-madda-avec-signe", where, w, text, kind)
        # G. alif
        if c == "ا" and i > 0:
            if m and not (FATHATAN in m):
                # alif vocalisé au milieu : seulement alif wasla après préfixe d'une lettre
                if not (i <= 2):
                    flag("G-alif-vocalise-interne", where, w, text, kind)
            ok = FATHA in prev_m or FATHATAN in prev_m or DAGGER in prev_m
            if not ok:
                if prev_c == "و" and not prev_m and i >= 2 and (DAMMA in letters[i - 2][1] or FATHA in letters[i-2][1]):
                    pass  # واو الجماعة + alif (كَتَبُوا), ou اِشْتَرَوْا sans sukun
                elif prev_c == "و" and SUKUN in prev_m and last:
                    pass  # رَمَوْا
                elif i == 1 and prev_c in PREFIX1 and (KASRA in prev_m or DAMMA in prev_m):
                    pass  # بِالـ ، لِاسْم
                elif i <= 3 and next_c == "ل" and letters[i-1][0] in "وفبكل":
                    pass  # وَبِالـ
                elif i >= 1 and KASRA in prev_m and next_c in "لسنفبمث" :
                    flag("G-alif-apres-kasra(wasla?)", where, w, text, kind)
                elif "".join(a for a, _ in letters).startswith(("مائ", "ومائ", "بمائ")):
                    pass
                else:
                    flag("G-alif-sans-fatha-avant", where, w, text, kind)
        # H. waw / ya / alif maqsura sans signe
        if c == "و" and not m and i > 0 and not has_tatweel:
            if DAMMA in prev_m:
                pass
            elif i == n - 1 and DAMMATAN in prev_m:
                pass
            else:
                flag("H-waw-nu", where, w, text, kind)
        if c == "ي" and not m and i > 0 and not has_tatweel:
            if KASRA not in prev_m:
                flag("H-ya-nu", where, w, text, kind)
        if c == "ى":
            if m and m != DAGGER:
                flag("H-alif-maqsura-avec-signe", where, w, text, kind)
            if not last:
                flag("H-alif-maqsura-interne", where, w, text, kind)
            if FATHA not in prev_m and FATHATAN not in prev_m:
                flag("H-alif-maqsura-sans-fatha", where, w, text, kind)
        # I. consonne sans signe
        if c not in "اوىيآٱء" and not m and not has_tatweel:
            if c == "ل" and i >= 1 and prev_c in "اٱ" and next_c in SOLAR and SHADDA in next_m:
                pass  # article solaire
            elif c == "ل" and i >= 1 and prev_c == "ل" and next_c in SOLAR and SHADDA in next_m:
                pass  # لِلشَّ
            elif last:
                flag("I-finale-nue", where, w, text, kind)
            else:
                flag("I-consonne-nue", where, w, text, kind)
        if c == "ء" and not m and not last:
            flag("I-hamza-nue", where, w, text, kind)
        # J. sukun
        if SUKUN in m and i == 0:
            flag("J-sukun-initial", where, w, text, kind)
        if SHADDA in m and i == 0:
            flag("J-shadda-initiale", where, w, text, kind)
        if SUKUN in m and SUKUN in next_m:
            flag("J-deux-sukun", where, w, text, kind)
        if SUKUN in m and SHADDA in m:
            flag("J-sukun-shadda", where, w, text, kind)
        if SUKUN in m and SHADDA in next_m and next_c == c:
            flag("J-sukun-avant-shadda-meme-lettre", where, w, text, kind)
    # K. article après préfixes
    base = "".join(a for a, _ in letters)
    for i, (c, m) in enumerate(letters):
        # لِل + lettre
        if c == "ل" and KASRA in m and i <= 2 and i + 2 < n and letters[i + 1][0] == "ل":
            c2, m2 = letters[i + 1]
            c3, m3 = letters[i + 2]
            if i == 0 or (i == 1 and letters[0][0] in "وفأ"):
                if c3 in SOLAR and c3 != "ل":
                    if m2 or SHADDA not in m3:
                        flag("K-lil-solaire", where, w, text, kind)
                elif c3 in LUNAR:
                    if SUKUN not in m2 and SHADDA not in m2:
                        flag("K-lil-lunaire(?)", where, w, text, kind)
    # L. rencontre de deux sukun entre mots
    if nxt:
        nl = split_word(nxt)
        if nl and nl[0][0] in "اٱ" and len(nl) > 1:
            lc, lm = letters[-1]
            if SUKUN in lm:
                flag("L-sukun-devant-wasla", where, w + " " + nxt, text, kind)
            elif lc == "ا" and n >= 2 and letters[-2][0] == "و" and SUKUN in letters[-2][1]:
                flag("L-waw-sukun-devant-wasla", where, w + " " + nxt, text, kind)

WORD_SPLIT = re.compile(r"[\s؟،؛.!:()«»…\"'?,;/\[\]=+→←↔*\-–—]+")

for where, text, kind, src in texts:
    # caractères latins dans un texte arabe « plain »
    if src == "plain" and re.search(r"[A-Za-zÀ-ÿ]", text):
        flag("Z-latin-dans-arabe", where, "", text, kind)
    if re.search(r"[?;,]", text):
        flag("Z-ponctuation-latine", where, "", text, kind)
    # découpe en segments (la ponctuation coupe la liaison)
    for seg in re.split(r"[؟،؛.!:()«»…\"'?,;/\[\]=+→←↔*–—]+", text):
        words = [x for x in re.split(r"[\s\-]+", seg) if x]
        for i, w in enumerate(words):
            nxt = words[i + 1] if i + 1 < len(words) else None
            check_word(w, where, text, kind, nxt)

order = sorted(issues)
for rule in order:
    lst = issues[rule]
    ok = [x for x in lst if x[3] == "ok"]
    print(f"\n##### {rule} : {len(lst)} (dont {len(ok)} hors distracteurs)")
    seen = collections.Counter()
    shown = 0
    limit = 400 if ONLY else 25
    for where, w, text, kind in lst:
        key = w
        seen[key] += 1
        if seen[key] > 2:
            continue
        shown += 1
        if shown > limit:
            continue
        t = text if len(text) < 90 else text[:90] + "…"
        print(f"  [{kind[0]}] {where} :: {w} :: {t}")
    if shown > limit:
        print(f"  … {shown - limit} autres formes distinctes")
