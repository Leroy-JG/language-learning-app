"""Simulation de la charge de révision du vocabulaire (FSRS-5 de l'app, paramètres par défaut).

Hypothèses : 15,7 mots nouveaux par heure de leçon (3 258 mots pour environ 207 h de leçons) ; 80 % des
mots appris sans faute ; chaque carte due est revue le jour même (sauf plafond `cap_min`), retrouvée avec la
probabilité prévue par FSRS ; durée d'un exercice d'après `TimeEstimate` (QCM 10 s, écriture 25 s, plus 8 s
après une erreur). Les mots redemandés pendant les leçons ne sont pas comptés (la charge réelle est un peu
plus faible). Voir docs/charge-revisions.md.
"""
import random, math, statistics
from math import exp
w=[0.40255,1.18385,3.173,15.69105,7.1949,0.5345,1.4604,0.0046,1.54575,0.1192,1.01925,1.9395,0.11,0.29605,2.2698,0.2315,2.9898,0.51655,0.6621]
F=19/81;D=-0.5
def R(t,s): return (1+F*max(0,t)/s)**D
def idiff(g): return w[4]-exp(w[5]*(g-1))+1
cl=lambda d:min(10,max(1,d))
def nd(d,g): return cl(w[7]*idiff(4)+(1-w[7])*(d+(-w[6]*(g-3))*(10-d)/9))
def rec(d,s,r,g):
    hp=w[15] if g==2 else 1
    return s*(1+exp(w[8])*(11-d)*s**(-w[9])*(exp((1-r)*w[10])-1)*hp)
def forget(d,s,r):
    return min(w[11]*d**(-w[12])*((s+1)**w[13]-1)*exp((1-r)*w[14]), s/exp(w[17]*w[18]))
def iv(s): return min(365,max(1,round(s/F*(0.9**(1/D)-1))))
WORDS_PER_HOUR=3258/207.6
def temps(card,ok):
    s=card['s']
    if card['g']==1 or s<15: t=10
    else: t=(25*2+10)/3
    return t+(0 if ok else 8)
def run(lesson_min, days=365, cap_min=None, new_cap=None, seed=1, total_words=3258):
    rnd=random.Random(seed)
    cards=[]; pending=0.0; introduced=0; waiting=0
    out=[]
    for day in range(days):
        # nouveaux mots de la leçon
        if introduced+waiting < total_words:
            pending+=WORDS_PER_HOUR*lesson_min/60
            k=int(pending); pending-=k
            k=min(k,total_words-introduced-waiting); waiting+=k
        n=waiting if new_cap is None else min(waiting,new_cap)
        waiting-=n; introduced+=n
        for _ in range(n):
            g=3 if rnd.random()<0.8 else 2
            s=w[g-1]; cards.append({'s':s,'d':cl(idiff(g)),'last':day,'due':day+iv(s),'g':g})
        due=[c for c in cards if c['due']<=day]
        due.sort(key=lambda c:R(day-c['last'],c['s']))
        secs=0; done=0
        for c in due:
            if cap_min is not None and secs>=cap_min*60: break
            r=R(day-c['last'],c['s']); ok=rnd.random()<r; g=3 if ok else 1
            secs+=temps(c,ok); done+=1
            el=day-c['last']
            c['s']=max(0.01,rec(c['d'],c['s'],r,g) if ok else forget(c['d'],c['s'],r))
            c['d']=nd(c['d'],g); c['last']=day; c['due']=day+iv(c['s']); c['g']=g
        backlog=len(due)-done
        solid=sum(1 for c in cards if c['s']>=21 and R(day-c['last'],c['s'])>=0.85)
        out.append(dict(day=day,cards=done,min=secs/60,backlog=backlog,known=len(cards),waiting=waiting,solid=solid))
    return out
