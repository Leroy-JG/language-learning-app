"""Texte arabe vocalisé → suite de sons attendus, telle que la voix doit la dire (voyelle finale prononcée).

Sons : une lettre ou deux par consonne (`?` = hamza, `3` = ʿayn, `H S D T Z` = ḥ ṣ ḍ ṭ ẓ, `th dh sh gh` ; doublée = écrite deux
fois), voyelles brèves `a i u`, longues `aa ii uu` ; `phones` rend une liste de mots, `None` = pause possible (ponctuation).
Tient compte de l'alif de liaison, des lettres solaires, du tanwin et des mots écrits sans leur alif (هٰذَا, لَكِنْ, اللَّه).
"""
import re,sys,unicodedata
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent))
from voyelles_audio import a_dire  # noqa: E402
A,U,I,SK,SH,TA,TU,TI,DG='\u064e','\u064f','\u0650','\u0652','\u0651','\u064b','\u064c','\u064d','\u0670'
C={'ء':'?','أ':'?','إ':'?','ؤ':'?','ئ':'?','ب':'b','ت':'t','ث':'th','ج':'j','ح':'H','خ':'x','د':'d','ذ':'dh','ر':'r','ز':'z','س':'s','ش':'sh','ص':'S','ض':'D','ط':'T','ظ':'Z','ع':'3','غ':'gh','ف':'f','ق':'q','ك':'k','ل':'l','م':'m','ن':'n','ه':'h','ة':'t','و':'w','ي':'y'}
EMPH={'S','D','T','Z','q','x','gh','r'}
V={A:'a',U:'u',I:'i'}; T={TA:('a','n'),TU:('u','n'),TI:('i','n')}
def unites(w):
    R=[]
    for ch in w:
        if ch in 'ـ': continue
        if ch=='\u0671': ch='ا'
        if ch in (A,U,I,SK,SH,TA,TU,TI,DG):
            if R: R[-1][1].add(ch)
        elif 'ء'<=ch<='ي': R.append([ch,set()])
    return R
def mot(w,debut):
    X=unites(w); sq=''.join(x[0] for x in X); P=[]; i=0; n=len(X)
    def nu(k): return k<n and not (X[k][1]&{A,U,I,SK,SH,TA,TU,TI})
    while i<n:
        l,m=X[i]
        if l=='آ': P+=['?','aa']; i+=1; continue
        if l=='ا':
            if i==0 or (i==1 and sq[0] in 'وفبكلأ' and X[0][1]&{A,I} and (X[1][1]&{A,U,I} or (n>2 and X[2][0]=='ل' and X[1][1]==set())) and not (n>2 and X[2][1]&{A,U,I} and X[2][0]!='ل')):
                v=next((V[x] for x in (A,U,I) if x in m),None)
                if i==0 and debut: P+=['?',v or ('a' if n>1 and X[1][0]=='ل' else 'i')]
                i+=1; continue
            i+=1; continue
        if l=='ى' and not (m&{A,U,I,SH,TA}): i+=1; continue
        c=C.get(l)
        if c is None: i+=1; continue
        if l=='ل' and nu(i) and i+1<n and SH in X[i+1][1]: i+=1; continue       # article devant une lettre solaire
        P+=[c,c] if SH in m else [c]
        t=next((T[x] for x in (TA,TU,TI) if x in m),None)
        if t: P+=list(t); i+=1; continue
        v=next((V[x] for x in (A,U,I) if x in m),None)
        if DG in m: P.append('aa'); i+=1; continue
        if v is None: i+=1; continue
        j=i+1
        if v=='a':
            if j+1<n and X[j][0]=='ا' and nu(j) and SK in X[j+1][1]: P.append('a'); i=j+1; continue   # وَابْنُ, فَاكْتُبْ
            if j<n and X[j][0]=='ا' and nu(j) and not(j==1 and sq[0] in 'وفبكل' and n>2 and (X[2][0]=='ل' and (nu(2) or SK in X[2][1]) )): P.append('aa'); i=j+1; continue
            if j<n and X[j][0]=='ى' and not (X[j][1]&{TA}) : P.append('aa'); i=j+1; continue
            if j<n and X[j][0]=='ى': P+=['a','n']; i=j+1; continue
            if l=='ل' and SH in m and j<n and X[j][0]=='ه' and re.search('لله$|لله[مُ]?$|^لله|الله',sq) : P.append('aa'); i=j; continue
            P.append('a'); i=j; continue
        if v=='u':
            if j<n and X[j][0]=='و' and (nu(j) or SK in X[j][1]) and not re.match('^(او|اؤ)',''.join('ا' if z=='أ' else z for z in sq[:2])+'x' if False else 'zz'):
                court=i==0 and re.match('^أول(ئك|و|ي|و|ئكم|ائك)',sq) or i==1 and re.match('^.أول(ئك|و|ي)',sq)
                P.append('u' if court else 'uu'); i=j+1; continue
            P.append('u'); i=j; continue
        if v=='i':
            if j<n and X[j][0]=='ي' and (nu(j) or SK in X[j][1]): P.append('ii'); i=j+1; continue
            P.append('i'); i=j; continue
    # mots écrits sans l'alif qu'on entend
    s=' '.join(P)
    if re.search('^(ا?ل|و|ف)?لكن',sq) or sq.startswith(('لكن','ولكن','فلكن')): s=s.replace('l a k i n','l aa k i n',1)
    if re.match('^(أ|و|ب|ل|ف|ك)?هؤلاء',sq): s=re.sub(r'h a \?','h aa ?',s,count=1)
    if 'رحمن' in sq: s=s.replace('H m a n','H m aa n')
    if re.match('^(و|أ|ف)?أول(ئك)',sq): s=re.sub(r'l a \?','l aa ?',s)
    if re.match('^(و|ف|ب|ل|ك|أ)?(هذا|هذه|هذان|ذلك|هكذا|كذلك|ذلكم)',sq): s=re.sub(r'\bh a dh','h aa dh',s,count=1); s=re.sub(r'dh a l i k','dh aa l i k',s,count=1); s=re.sub(r'h a k a dh','h aa k a dh',s,count=1)
    if re.match('^(و|ف|أ|ب|ل|ك)?إله',sq): s=re.sub(r'\? i l a h','? i l aa h',s,count=1)
    return s.split()
def phones(texte):
    """liste de mots ; chaque mot = liste de sons ; None = pause possible (ponctuation)"""
    t=unicodedata.normalize('NFC',texte); R=[]; debut=True
    t=re.sub('(عَمْر[\u064b-\u0652]?)و(?![\u0621-\u0652])',r'\1',t)   # le و de عَمْرٌو ne se prononce pas
    for k in re.findall('[\u0621-\u0652\u0670\u0671ـ]+|[،؛:.؟!…«»()\\-–—]+',t):
        if re.match('[\u0621-\u064a\u0671]',k):
            p=mot(a_dire(k) if debut else k,debut)   # a_dire : la voyelle d'un alif de liaison en tête (اسْجُدُوا : u ; الْتَحَقَ : i)
            if not debut and R and R[-1] and k[0] in 'ا\u0671' and R[-1][-1] in('aa','ii','uu'): R[-1][-1]={'aa':'a','ii':'i','uu':'u'}[R[-1][-1]]
            if p: R.append(p); debut=False
        elif re.search('[،؛:.؟!…]',k): R.append(None); debut=True
    return [x for x in R]
def nuance(P):
    """voyelles colorées par une consonne emphatique voisine : a -> a+"""
    Q=[]
    for i,p in enumerate(P):
        if p in('a','i','u','aa','ii','uu') and ((i and P[i-1] in EMPH) or (i+1<len(P) and P[i+1] in EMPH)): Q.append(p+'+')
        else: Q.append(p)
    return Q
if __name__=='__main__':
    for w in 'كِتَابٌ|الشَّمْسُ|اِحْمَرَّ|اُكْتُبُوا|يَدْعُو|دَعَوْا|مُدَرِّسُونَ|قَاضٍ|مُسْتَشْفًى|أُولٰئِكَ|هٰذِهِ|لَكِنَّ|فِي الْبَيْتِ|بِسْمِ اللَّهِ الرَّحْمٰنِ الرَّحِيمِ|وَالْكِتَابُ|بِالْقَلَمِ|لِلَّهِ|مِائَةٌ|أُولَى|أُوتِي|رَأَى|مَرْأَةٌ|اِمْرَأَةٌ|خِرِّيجٌ|آمَنَ|قُرْآنٌ|وَاسِعٌ|فَاتِحٌ|بَابٌ|لَاعِبٌ|كَاتِبٌ|هَؤُلَاءِ|سَمَاءٌ|شَيْءٌ|يَوْمٌ|حَيَّا|مَشَيْنَا|وَابْنُ|فَاكْتُبْ'.split('|'): print(w,'→',' | '.join(' '.join(x) if x else '#' for x in phones(w)))
