import json,glob,re,unicodedata,sys
C={'ب':'b','ت':'t','ث':'th','ج':'j','ح':'ḥ','خ':'kh','د':'d','ذ':'dh','ر':'r','ز':'z','س':'s','ش':'sh','ص':'ṣ','ض':'ḍ','ط':'ṭ','ظ':'ẓ','ع':'ʿ','غ':'gh','ف':'f','ق':'q','ك':'k','ل':'l','م':'m','ن':'n','ه':'h','و':'w','ي':'y','ة':'t','ء':'ʾ','أ':'ʾ','إ':'ʾ','ؤ':'ʾ','ئ':'ʾ'}
MARKS=set("ًٌٍَُِّْٰ")
SOLAR=set("تثدذرزسشصضطظلن")
def split(w):
    out=[]
    for c in w:
        if c in MARKS and out: out[-1][1]+=c
        elif c not in MARKS: out.append([c,''])
    return out
def tr_word(w, first):
    L=split(w); n=len(L); o=''; i=0
    # préfixe + article
    while i<n:
        c,m=L[i]
        nx=L[i+1] if i+1<n else ('','')
        pv=L[i-1] if i>0 else ('','')
        if c=='ا' and i==0 and nx[0]=='ل' and not m and n>2 and (nx[1]=='' or 'ْ' in nx[1]) :
            # article en tête
            o+='al-' if first else 'l-'
            if nx[1]=='' and L[i+2][0] in SOLAR and 'ّ' in L[i+2][1]:
                # assimilation : on marque par X
                L[i+2][1]=L[i+2][1].replace('ّ','')
                o=o[:-2]+C[L[i+2][0]]+'-'
            i+=2; continue
        if c=='ا' and i>0 and nx[0]=='ل' and not m and i<=2 and n>i+2 and pv[1] and pv[1][-1] in 'َُِ' and (nx[1]=='' or 'ْ' in nx[1]):
            # bi-l-, wa-l-
            o+='-l-'
            if nx[1]=='' and L[i+2][0] in SOLAR and 'ّ' in L[i+2][1]:
                L[i+2][1]=L[i+2][1].replace('ّ','')
                o=o[:-2]+C[L[i+2][0]]+'-'
            i+=2; continue
        if c=='ا':
            if i==0:
                if 'َ' in m: o+='a'
                elif 'ِ' in m: o+='i'
                elif 'ُ' in m: o+='u'
                else: o+='(i)'  # wasla nue
            elif 'ً' in pv[1]: pass
            elif pv[0]=='و' and i==n-1 and not pv[1]: pass  # alif de واو الجماعة
            elif pv[0]=='و' and i==n-1 and 'ْ' in pv[1]: pass
            elif 'َ' in pv[1] or 'ٰ' in pv[1]:
                o+='~'  # allonge
            else: o+='(i)' if not m else ''
            if i>0 and m:
                o+={'َ':'a','ِ':'i','ُ':'u'}.get(m[-1],'')
            i+=1; continue
        if c=='آ': o+=('ʾā'); i+=1; continue
        if c=='ى':
            if 'ً' in pv[1]: pass
            else: o+='~'
            i+=1; continue
        if c in 'وي' and not m and i>0:
            if c=='و' and 'ُ' in pv[1]: o+='~'; i+=1; continue
            if c=='ي' and 'ِ' in pv[1]: o+='~'; i+=1; continue
        if c in C:
            base=C[c]
            if c in 'أإ' and i==0: base=''
            if c=='ة' and not m: base='h'
            if 'ّ' in m: base=base+base
            o+=base
            for x in m:
                if x=='َ': o+='a'
                elif x=='ُ': o+='u'
                elif x=='ِ': o+='i'
                elif x=='ً': o+='an'
                elif x=='ٌ': o+='un'
                elif x=='ٍ': o+='in'
                elif x=='ٰ': o+='~'
        else:
            o+=c
        i+=1
    o=re.sub(r'(?<![aiu])~','ā',o); o=re.sub(r'a~','ā',o); o=re.sub(r'u~','ū',o); o=re.sub(r'i~','ī',o)
    return o
def tr(s):
    s=unicodedata.normalize('NFC',s)
    ws=[w for w in re.split(r'[\s]+',re.sub(r'[؟،؛.!:()«»…?,;]','',s)) if w]
    return ' '.join(tr_word(w,i==0) for i,w in enumerate(ws))
def norm(t):
    t=unicodedata.normalize('NFC',t.lower())
    t=re.sub(r"[\s\-‑.,;:!?()«»…'’]",'',t)
    t=t.replace('(i)l(i)','li').replace('(i)','').replace('،','').replace('lilāh','lillāh').replace('llah','llāh')
    return t
n=0;bad=0
for f in sorted(glob.glob('medine-t*/*/items.json') + glob.glob('sarf-*/*/items.json') + glob.glob('ajroumiya/*/items.json')):
    for e in json.load(open(f,encoding='utf-8')):
        if not e.get('translit'): continue
        n+=1
        a=norm(tr(e['ar'])); b=norm(e['translit'])
        if a!=b:
            # tolérances : hamza initiale, wasla
            a2=a.replace('ʾ','').replace('ʿ','ʿ'); b2=b.replace('ʾ','')
            if a2==b2: continue
            bad+=1
            print(f"{f.split('/')[0][-2:]}.{f.split('/')[1]} {e['id']} | {e['ar']} | {e['translit']} | auto: {tr(e['ar'])}")
print(n,bad,file=sys.stderr)
