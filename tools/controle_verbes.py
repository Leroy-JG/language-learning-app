import sys, re, collections, importlib.util, io, contextlib, json
spec = importlib.util.spec_from_file_location("lint", sys.argv[1])
sys.argv = [sys.argv[1], sys.argv[2], "__none__"]
lint = importlib.util.module_from_spec(spec)
with contextlib.redirect_stdout(io.StringIO()):
    spec.loader.exec_module(lint)
C="[ء-غف-ي]"
MARKS=lint.MARKS
def skel(w): return "".join(c for c in w if c not in MARKS)
# présent forme I sain : يَ C1 ْ C2 v C3 ُ
pres=re.compile(rf"^(?:[وفلس]َ|لِ|سَ)?([يتن])َ({C})ْ({C})([َُِ])({C})(?:[َُْ]|ُونَ|ُوا|ِينَ|ِي|َانِ|َا|ْنَ)?(?:هُ|هَا|هُمْ|نِي|نَا|كَ|كِ)?$")
imp=re.compile(rf"^(?:[وف]َ)?ا([ُِ]?)({C})ْ({C})([َُِ])({C})(?:ْ|ِ|ِي|ُوا|َا|ْنَ)(?:هُ|هَا|هُمْ|نِي|نَا)?$")
past=re.compile(rf"^(?:[وفأ]َ)?({C})َ({C})([َُِ])({C})(?:َ|َتْ|َتِ|ُوا|ْتُ|ْتَ|ْتِ|ْنَا|ْتُمْ|ْنَ|َا|َتَا)(?:هُ|هَا|هُمْ|نِي|نَا|كَ|كِ)?$")
byroot=collections.defaultdict(lambda: collections.defaultdict(list))
for where,text,kind,src in lint.texts:
    if kind!="ok": continue
    for w in re.split(r"[\s؟،؛.!:()«»…\"'?,;/\[\]=+→←↔*\-–—]+", text):
        m=pres.match(w)
        if m: byroot[m.group(2)+m.group(3)+m.group(5)]["pres:"+m.group(4)].append(where)
        m=imp.match(w)
        if m: byroot[m.group(2)+m.group(3)+m.group(5)]["imp:"+m.group(3+1)].append(where)
        m=past.match(w)
        if m: byroot[m.group(1)+m.group(2)+m.group(4)]["past:"+m.group(3)].append(where)
N={"َ":"a","ُ":"u","ِ":"i"}
for root,d in sorted(byroot.items()):
    pv={k[5:] for k in d if k.startswith("pres:")}
    iv={k[4:] for k in d if k.startswith("imp:")}
    pa={k[5:] for k in d if k.startswith("past:")}
    flag=[]
    if len(pv)>1: flag.append("présent")
    if len(iv)>1: flag.append("impératif")
    if pv and iv and pv!=iv: flag.append("présent≠impératif")
    if len(pa)>1: flag.append("passé")
    if flag:
        print(root, flag, {k.replace(k[-1],N[k[-1]]):(len(v),v[0]) for k,v in d.items()})
