#!/usr/bin/env python3
"""Tableaux de conjugaison du module « Conjugaison » (docs/conjugaison.md, étape 1).

Pour chaque verbe enseigné dans les Tomes de Médine (élément `w:…` dont la traduction commence par « il … »), l'outil
calcule les 31 formes : passé (13 personnes), présent (13) et impératif (5), à partir du passé et du présent à la
3e personne du masculin singulier (« il ») et de la famille du verbe. Les règles sont celles du tome 2 (cours 26 à 31)
et du grand tableau `أَقْسَامُ الْفِعْلِ` du professeur.

Contrôles :
  - le présent « il » vient de la note de l'élément (« Présent : … ») ou du contenu ; sinon il est fixé à la main
    dans `tools/conjugaison_verbes.json` (champ `present`) ;
  - chaque forme calculée est recherchée dans tout le contenu (`--controle`) : formes confirmées, et formes du contenu
    qui ont les mêmes lettres qu'une forme calculée mais d'autres voyelles (à regarder une par une).

  python3 tools/conjugaison.py --inventaire        liste les verbes retenus, leur famille et la source du présent
  python3 tools/conjugaison.py --controle          confronte les formes calculées au contenu
  python3 tools/conjugaison.py --verbe كَتَبَ       affiche le tableau d'un verbe
  python3 tools/conjugaison.py --ecrire            écrit app/src/main/assets/content/ar/conjugaison.json
"""
import argparse
import collections
import json
import os
import re
import sys

RACINE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENU = os.path.join(RACINE, 'app/src/main/assets/content/ar')
MAIN = os.path.join(RACINE, 'tools/conjugaison_verbes.json')
SORTIE = os.path.join(CONTENU, 'conjugaison.json')

F, D, K, S, SH = '\u064E', '\u064F', '\u0650', '\u0652', '\u0651'
VOY = {F, D, K}
MARQUES = set('\u064B\u064C\u064D\u064E\u064F\u0650\u0651\u0652\u0670')
FAIBLES = 'وي'
HAMZAS = 'ءأإؤئآ'

# Les 13 personnes, dans l'ordre du tableau du professeur (« je » d'abord), et les 5 de l'impératif.
PERSONNES = ['ana', 'nahnu', 'anta', 'anti', 'antuma', 'antum', 'antunna', 'huwa', 'hiya', 'huma', 'huma_f', 'hum', 'hunna']
IMPERATIF = ['anta', 'anti', 'antuma', 'antum', 'antunna']
PRONOMS = {'ana': 'أَنَا', 'nahnu': 'نَحْنُ', 'anta': 'أَنْتَ', 'anti': 'أَنْتِ', 'antuma': 'أَنْتُمَا', 'antum': 'أَنْتُمْ',
           'antunna': 'أَنْتُنَّ', 'huwa': 'هُوَ', 'hiya': 'هِيَ', 'huma': 'هُمَا', 'huma_f': 'هُمَا', 'hum': 'هُمْ', 'hunna': 'هُنَّ'}
PREFIXE = {'ana': 'أ', 'nahnu': 'ن', 'anta': 'ت', 'anti': 'ت', 'antuma': 'ت', 'antum': 'ت', 'antunna': 'ت',
           'huwa': 'ي', 'hiya': 'ت', 'huma': 'ي', 'huma_f': 'ت', 'hum': 'ي', 'hunna': 'ي'}


# ------------------------------------------------------------------ lettres et voyelles
def lettres(mot):
    """« كَتَبَ » → [['ك', 'َ'], ['ت', 'َ'], ['ب', 'َ']] (la lettre et ses marques, la shadda d'abord ; une hamza
    devient « ء », son support est recalculé à l'écriture)."""
    out = []
    for ch in mot:
        if ch in MARQUES and out:
            out[-1][1] += ch
        elif ch not in MARQUES:
            out.append(['ء' if ch in 'أإؤئ' else ch, ''])
    for x in out:
        x[1] = (SH if SH in x[1] else '') + ''.join(c for c in x[1] if c != SH)
    return out


def canon(mot):
    """Ordre des marques normalisé (shadda puis voyelle), pour comparer deux écritures."""
    b = _brut(mot)
    if b and b[0][0] == 'ا':
        b[0][1] = ''                                  # alif de liaison : اُكْتُبْ = اكْتُبْ
    return ''.join(c + m for c, m in b)


def _brut(mot):
    out = []
    for ch in mot:
        if ch in MARQUES and out:
            out[-1][1] += ch
        elif ch not in MARQUES:
            out.append([ch, ''])
    for x in out:
        x[1] = (SH if SH in x[1] else '') + ''.join(c for c in sorted(x[1]) if c != SH)
    return out


def ecrire(tok):
    """Assemble les lettres et place la hamza sur son support (règles de l'orthographe courante)."""
    t = [list(x) for x in tok]
    out = []
    for i, (c, m) in enumerate(t):
        if c != 'ء':
            out.append([c, m])
            continue
        own = next((v for v in m if v in VOY or v == S), '')
        prev = t[i - 1] if i else None
        nxt = t[i + 1] if i + 1 < len(t) else None
        if prev is None:
            if own == F and nxt is not None and nxt[0] == 'ا' and not nxt[1]:
                out.append(['آ', ''])           # أَ + ا → آ : آخِذْ
                t[i + 1] = ['', '']
                continue
            out.append(['إ' if own == K else 'أ', m])
            continue
        pc, pm = prev
        pv = next((v for v in pm if v in VOY), '')
        long_ = pc in 'اوي' and pv == '' and S not in pm
        if prev[0] in 'ءأ' and own == S and pv == F and i == 1:
            # Deux hamzas : أَ + ءْ → آ (آكُلُ).
            out[-1] = ['آ', '']
            continue
        if prev[0] in 'ءأ' and own == S and pv == D and i == 1:
            # Deux hamzas : أُ + ءْ → أُو (أُوتِي, « je donne », comme أُوثِرُ).
            out.append(['و', ''])
            continue
        if nxt is None or (own in ('', S) and nxt is None):
            # Hamza finale : son support suit la voyelle d'avant.
            seat = 'ء' if long_ or pv == '' else {F: 'أ', D: 'ؤ', K: 'ئ'}[pv]
        elif own == S:
            seat = {F: 'أ', D: 'ؤ', K: 'ئ'}.get(pv, 'ء')
        elif long_ and pc == 'ا':
            seat = 'ئ' if own == K else 'ء'      # جَاءُوا (hamza sur la ligne, choix de l'app), جَائِي
        elif long_ and pc == 'ي':
            seat = 'ئ'
        elif long_ and pc == 'و':
            seat = 'ء'
        elif K in (own, pv):
            seat = 'ئ'
        elif D in (own, pv):
            seat = 'ؤ'
        else:
            seat = 'أ'
        if seat == 'أ' and own == F and nxt is not None and nxt[0] == 'ا' and nxt[1] == '':
            out.append(['آ', ''])               # قَرَآ, يَقْرَآنِ
            t[i + 1] = ['', '']
            continue
        out.append([seat, m])
    # Ordre des marques du contenu de l'app : la voyelle puis la shadda (رَدَّ).
    return ''.join(c + ''.join(x for x in m if x != SH) + (SH if SH in m else '') for c, m in out if c)


def sans_voyelles(mot):
    return ''.join(ch for ch in mot if ch not in MARQUES)


def voyelle(m):
    return next((v for v in m if v in VOY), '')


def avec(tok, i, marque):
    """Copie de tok où la lettre i porte `marque` (la shadda est gardée)."""
    t = [list(x) for x in tok]
    t[i][1] = (SH if SH in t[i][1] else '') + marque
    return t


def plus(tok, *suite):
    t = [list(x) for x in tok]
    for s in suite:
        t += lettres(s) if isinstance(s, str) else s
    return t


def finale(tok, marque):
    return avec(tok, len(tok) - 1, marque)


# ------------------------------------------------------------------ analyse d'un verbe
MESURES = ['I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'Q', 'QII', 'QIV']


def mesure_et_racine(passe):
    """Mesure et racine (3 ou 4 lettres) d'un passé « il » vocalisé ; None si la forme n'est pas reconnue (ou si
    c'est un passif : تُوُفِّيَ)."""
    p = _brut(passe)
    if voyelle(p[0][1]) == D:
        return None
    s = ''.join(c for c, _ in p)
    n = len(p)
    sh = [SH in m for _, m in p]
    v = [voyelle(m) for _, m in p]
    su = [S in m for _, m in p]
    r = None
    if s.startswith('است') and n == 5 and sh[4]:
        return 'X', [p[3][0], p[4][0], p[4][0]]          # اِسْتَعَدَّ
    if s.startswith('ان') and n == 4 and v[0] == K and sh[3]:
        return 'VII', [p[2][0], p[3][0], p[3][0]]       # اِنْشَقَّ
    if s.startswith('انت') and n >= 5 and v[0] == K:
        # اِنْتَظَرَ : mesure VIII d'une racine en ن (le ت est l'infixe), pas VII.
        if p[3][0] == 'ا':
            return 'VIII', ['ن', 'و', p[4][0]]
        return 'VIII', ['ن', p[3][0], p[4][0] if p[4][0] not in 'ىا' else 'ي']
    if s.startswith('ا') and n == 4 and v[0] == K and su[1] and sh[3] and p[2][0] in 'تطد':
        return 'VIII', [p[1][0], p[3][0], p[3][0]]       # اِشْتَدَّ, اِضْطَرَّ
    if s.startswith('ا') and n == 5 and v[0] == K and su[1] and sh[4] and not s.startswith('است'):
        if p[3][0] == 'ا':
            return 'XI', [p[1][0], p[2][0], p[4][0]]     # اِحْمَارَّ
        return 'QIV', [p[1][0], p[2][0], p[3][0], p[4][0]]  # اِطْمَأَنَّ, اِقْشَعَرَّ
    if s.startswith('است') and n >= 6:
        r = ('X', p[3][0], p[4][0], p[5][0])
        if n == 6 and sh[5]:
            r = ('X', p[3][0], p[5][0], p[5][0])     # اِسْتَعَدَّ
        elif n == 6 and p[4][0] == 'ا':
            r = ('X', p[3][0], 'و', p[5][0])         # اِسْتَطَاعَ (le milieu est à fixer : و ou ي)
        elif n == 6 and p[5][0] in 'ىا':
            r = ('X', p[3][0], p[4][0], 'ي')
        elif n == 7:
            r = ('X', p[3][0], p[4][0], p[5][0])
    elif s.startswith('ان') and n >= 5 and v[0] == K:
        if n == 5 and sh[4]:
            r = ('VII', p[2][0], p[4][0], p[4][0])
        elif n == 5 and p[3][0] == 'ا':
            r = ('VII', p[2][0], 'و', p[4][0])
        else:
            r = ('VII', p[2][0], p[3][0], p[4][0] if p[4][0] not in 'ىا' else 'ي')
    elif s.startswith('ا') and n >= 5 and v[0] == K and n == 5 and su[1] and p[2][0] in 'تطد' and not sh[2]:
        r1 = p[1][0]
        if sh[4]:
            r = ('VIII', r1, p[4][0], p[4][0])
        elif p[3][0] == 'ا':
            r = ('VIII', r1, 'و', p[4][0])
        else:
            r = ('VIII', r1, p[3][0], p[4][0] if p[4][0] not in 'ىا' else 'ي')
    elif s.startswith('ا') and n == 5 and v[0] == K and sh[2] and p[2][0] in 'ت':
        r = ('VIII', 'و', p[3][0], p[4][0])          # اِتَّصَلَ (و → ت)
    elif s.startswith('ا') and n == 5 and v[0] == K and su[1] and sh[4]:
        r = ('VIII', p[1][0], p[3][0], p[4][0]) if p[2][0] in 'تطد' else ('IX', p[1][0], p[2][0], p[4][0])
    elif s.startswith('ا') and n == 4 and v[0] == K and su[1] and sh[3]:
        r = ('IX', p[1][0], p[2][0], p[3][0])        # اِحْمَرَّ
    elif s.startswith('ت') and n >= 4 and sh[2]:
        r = ('V', p[1][0], p[2][0], p[3][0] if p[3][0] not in 'ىا' else 'ي')
    elif s.startswith('ت') and n >= 5 and p[2][0] == 'ا' and v[0] == F:
        r = ('VI', p[1][0], p[3][0], p[4][0] if p[4][0] not in 'ىا' else 'ي')
    elif s.startswith('ت') and n == 5 and su[2]:
        r = ('QII', p[1][0], p[2][0], p[3][0], p[4][0])
    elif s[0] == 'أ' and n == 4 and su[1]:
        r = ('IV', p[1][0], p[2][0], p[3][0] if p[3][0] not in 'ىا' else 'ي')
    elif s[0] == 'أ' and n == 4 and p[2][0] == 'ا':
        r = ('IV', p[1][0], 'و', p[3][0])            # أَرَادَ (milieu à fixer)
    elif s[0] == 'أ' and n == 3 and sh[2]:
        r = ('IV', p[1][0], p[2][0], p[2][0])        # أَحَبَّ
    elif n == 4 and p[1][0] == 'ا' and v[0] == F:
        r = ('III', p[0][0], p[2][0], p[3][0] if p[3][0] not in 'ىا' else 'ي')
    elif n == 3 and sh[1]:
        r = ('II', p[0][0], p[1][0], p[2][0] if p[2][0] not in 'ىا' else 'ي')
    elif n == 4 and su[1] and not any(sh):
        r = ('Q', p[0][0], p[1][0], p[2][0], p[3][0])
    elif n == 3 and p[1][0] == 'ا':
        r = ('I', p[0][0], 'و', p[2][0])             # قَالَ (milieu à fixer)
    elif n == 3 and p[2][0] in 'ىا':
        r = ('I', p[0][0], p[1][0], 'و' if p[2][0] == 'ا' else 'ي')
    elif n == 4 and p[2][0] == 'ي' and v[1] == K and v[3] == F and p[3][0] == 'ي':
        r = None
    elif n == 3 and v[1] == K and p[2][0] == 'ي':
        r = ('I', p[0][0], p[1][0], 'ي')             # نَسِيَ
    elif n == 2 and sh[1]:
        r = ('I', p[0][0], p[1][0], p[1][0])         # رَدَّ
    elif n == 3:
        r = ('I', p[0][0], p[1][0], p[2][0])
    if r is None:
        return None
    return r[0], [x if x not in 'أإؤئ' else 'ء' for x in r[1:]]


def famille(mes, racine):
    """Famille du verbe selon sa racine (tome 2, cours 26 à 31)."""
    r = racine
    faibles = [i for i, x in enumerate(r[:3]) if x in FAIBLES]
    if len(r) == 3 and r[1] == r[2] and r[1] not in FAIBLES:
        return 'mudaaf'                                 # وَدَّ : doublé (la règle des doublés l'emporte)
    if len(r) == 4:
        return 'salim' if 'ء' not in r else 'mahmuz'
    if faibles == [0, 2]:
        return 'lafif_mafruq'
    if faibles == [1, 2]:
        return 'lafif_maqrun'
    if faibles == [0]:
        return 'mithal'
    if faibles == [1]:
        return 'ajwaf'
    if faibles == [2]:
        return 'naqis'
    if r[1] == r[2]:
        return 'mudaaf'
    if 'ء' in r:
        return 'mahmuz'
    return 'salim'


def present_regle(mes, passe):
    """Présent « il » d'un verbe augmenté, d'après sa mesure (règle sûre) ; None pour la mesure I."""
    p = lettres(passe)
    n = len(p)
    last_alif = p[-1][0] in 'ىا' and not p[-1][1]
    if mes == 'I':
        return None

    if mes in ('II', 'III', 'Q'):
        t = [list(x) for x in p]
        i = n - 2
        t[i][1] = (SH if SH in t[i][1] else '') + K
        if last_alif:
            t = t[:-1]
            return ecrire([['ي', D]] + t) + 'ي'
        return ecrire([['ي', D]] + finale(t, D))
    if mes == 'IV':
        t = [list(x) for x in p[1:]]
        if len(t) == 2:                           # أَحَبَّ → يُحِبُّ
            return ecrire([['ي', D]] + [[t[0][0], K], [t[1][0], SH + D]])
        if t[1][0] == 'ا':                         # أَرَادَ → يُرِيدُ (toujours ي à la mesure IV)
            return ecrire([['ي', D], [t[0][0], K], ['ي', ''], [t[2][0], D]])
        t[1][1] = K
        if t[0][0] in 'وي' and S in t[0][1]:
            t[0] = ['و', '']                      # أَوْشَكَ → يُوشِكُ ; أَيْقَظَ → يُوقِظُ
        if last_alif:
            return ecrire([['ي', D]] + t[:-1]) + 'ي'
        return ecrire([['ي', D]] + finale(t, D))
    if mes in ('V', 'VI', 'QII'):
        t = [list(x) for x in p]
        if last_alif:
            return ecrire([['ي', F]] + t[:-1]) + 'ى'
        return ecrire([['ي', F]] + finale(t, D))
    if mes in ('VII', 'VIII', 'X', 'IX', 'XI'):
        t = [list(x) for x in p[1:]]                 # sans l'alif de liaison
        if SH in t[-1][1] and mes != 'IX':         # اِشْتَدَّ → يَشْتَدُّ ; اِسْتَعَدَّ → يَسْتَعِدُّ
            if mes == 'X':
                t[-2][1] = K
            return ecrire([['ي', F]] + finale(t, D))
        if mes == 'IX':
            return ecrire([['ي', F]] + finale(t, D))
        if len(t) >= 2 and t[-2][0] == 'ا':          # اِخْتَارَ → يَخْتَارُ ; اِسْتَطَاعَ → يَسْتَطِيعُ
            if mes == 'X':                            # toujours ي à la mesure X
                t[-3][1] = K
                t[-2] = ['ي', '']
            return ecrire([['ي', F]] + finale(t, D))
        if last_alif:
            t = t[:-1]
            t[-1][1] = K
            return ecrire([['ي', F]] + t) + 'ي'
        t[-2][1] = (SH if SH in t[-2][1] else '') + K
        return ecrire([['ي', F]] + finale(t, D))
    return None


# Milieu d'un verbe creux augmenté (le passé ne le montre pas) : rempli par conjugaison_verbes.json.
REGLES_MILIEU = {}


# ------------------------------------------------------------------ conjugaison
def conjuguer(v):
    """v : dict avec past, present (« il »), mes, racine, famille, voy_passe (voyelle de la 2e radicale au passé,
    mesure I). Renvoie {'past': {personne: forme}, 'present': {...}, 'imperative': {...}, 'variants': {...}}."""
    mes, fam = v['mes'], v['famille']
    P = lettres(v['past'])
    R = lettres(v['present'])
    pre_v = voyelle(R[0][1])          # F (يَـ) ou D (يُـ)
    stem = [list(x) for x in R[1:]]   # présent sans le préfixe
    out = {'past': {}, 'present': {}, 'imperative': {}, 'variants': {}}
    past, pres, imp = out['past'], out['present'], out['imperative']

    def_pass = None
    if P[-1][0] == 'ا' and not P[-1][1] and fam in ('naqis', 'lafif_maqrun', 'lafif_mafruq'):
        def_pass = 'aw' if v['racine'][2] == 'و' and mes == 'I' else 'ay'
    elif P[-1][0] == 'ى':
        def_pass = 'ay'
    elif fam in ('naqis', 'lafif_maqrun', 'lafif_mafruq') and P[-1][0] == 'ي' and voyelle(P[-2][1]) == K:
        def_pass = 'iya'
    def_pres = None
    if fam in ('naqis', 'lafif_maqrun', 'lafif_mafruq') or def_pass:
        lastc = R[-1][0]
        def_pres = {'و': 'u', 'ي': 'i', 'ى': 'a', 'ا': 'a'}.get(lastc)

    creux = fam in ('ajwaf',) and mes in ('I', 'IV', 'VII', 'VIII', 'X') and any(c == 'ا' for c, _ in P[1:-1]) \
        or (mes == 'I' and len(P) == 3 and P[1][0] == 'ا')
    double = SH in P[-1][1] and mes in ('I', 'IV', 'VII', 'VIII', 'X', 'IX', 'XI', 'QIV')

    # ---- passé
    if def_pass:
        base = [list(x) for x in P[:-1]] if def_pass != 'iya' else [list(x) for x in P[:-1]]
        b = base
        past['huwa'] = v['past']
        if def_pass == 'aw':
            past['hiya'] = ecrire(plus(finale(b, F), 'تْ'))
            past['huma'] = ecrire(plus(finale(b, F), 'وَا'))
            past['huma_f'] = ecrire(plus(finale(b, F), 'تَا'))
            past['hum'] = ecrire(plus(finale(b, F), 'وْا'))
            past['hunna'] = ecrire(plus(finale(b, F), 'وْنَ'))
            cons = plus(finale(b, F), 'وْ')
        elif def_pass == 'ay':
            past['hiya'] = ecrire(plus(finale(b, F), 'تْ'))
            past['huma'] = ecrire(plus(finale(b, F), 'يَا'))
            past['huma_f'] = ecrire(plus(finale(b, F), 'تَا'))
            past['hum'] = ecrire(plus(finale(b, F), 'وْا'))
            past['hunna'] = ecrire(plus(finale(b, F), 'يْنَ'))
            cons = plus(finale(b, F), 'يْ')
        else:
            past['hiya'] = ecrire(plus(finale(b, K), 'يَتْ'))
            past['huma'] = ecrire(plus(finale(b, K), 'يَا'))
            past['huma_f'] = ecrire(plus(finale(b, K), 'يَتَا'))
            past['hum'] = ecrire(plus(finale(b, D), 'وا'))
            past['hunna'] = ecrire(plus(finale(b, K), 'ينَ'))
            cons = plus(finale(b, K), 'ي')
        for pers, suf in [('anta', 'تَ'), ('anti', 'تِ'), ('antuma', 'تُمَا'), ('antum', 'تُمْ'), ('antunna', 'تُنَّ'), ('ana', 'تُ'), ('nahnu', 'نَا')]:
            past[pers] = ecrire(plus(cons, suf))
    else:
        sv = [list(x) for x in P]          # radical devant une terminaison à voyelle
        if creux:
            # Devant une terminaison sans voyelle, la voyelle longue tombe : قُلْ، بِعْ، نِمْ ; أَرَدْ، اِخْتَرْ.
            i = next(j for j in range(1, len(P) - 1) if P[j][0] == 'ا')
            sc = [list(x) for x in P[:i]] + [list(P[i + 1])]
            if mes == 'I':
                sc[i - 1][1] = D if v['present_long'] == 'و' else K
        elif double:
            # Devant une terminaison sans voyelle, les deux lettres se séparent : رَدَدْتُ، أَحْبَبْتُ، اِسْتَعْدَدْتُ.
            sc = [list(x) for x in P]
            last = sc[-1]
            last[1] = last[1].replace(SH, '')
            if mes == 'I':
                sc[-1][1] = v.get('voy_passe') or F
            elif mes in ('IV', 'X', 'QIV'):
                sc[-2][1] = S                         # أَحْبَبْتُ, اِسْتَعْدَدْتُ, اِطْمَأْنَنْتُ
                sc[-1][1] = F
            else:
                sc[-1][1] = F
            sc.append([last[0], ''])
        else:
            sc = [list(x) for x in P]
        past['huwa'] = ecrire(finale(sv, F))
        past['hiya'] = ecrire(plus(finale(sv, F), 'تْ'))
        past['huma'] = ecrire(plus(finale(sv, F), 'ا'))
        past['huma_f'] = ecrire(plus(finale(sv, F), 'تَا'))
        past['hum'] = ecrire(plus(finale(sv, D), 'وا'))
        lastc = sc[-1][0]
        for pers, suf in [('hunna', 'نَ'), ('anta', 'تَ'), ('anti', 'تِ'), ('antuma', 'تُمَا'), ('antum', 'تُمْ'),
                          ('antunna', 'تُنَّ'), ('ana', 'تُ'), ('nahnu', 'نَا')]:
            t = finale(sc, S)
            # Deux lettres semblables se fondent : سَكَتُّ (ت + تُ), سَكَنَّا (ن + نَا).
            if lastc == suf[0] and lastc in 'تن':
                t = [list(x) for x in t[:-1]] + [[lastc, SH + suf[1]]] + lettres(suf[2:])
                past[pers] = ecrire(t)
            else:
                past[pers] = ecrire(plus(t, suf))

    # ---- présent
    def pref(pers):
        c = PREFIXE[pers]
        return [['ء' if c == 'أ' else c, pre_v]]

    if def_pres:
        b = [list(x) for x in stem[:-1]]
        for pers in PERSONNES:
            pr = pref(pers)
            if def_pres == 'u':
                end = {'anti': (K, 'ينَ'), 'antuma': (D, 'وَانِ'), 'huma': (D, 'وَانِ'), 'huma_f': (D, 'وَانِ'),
                       'antum': (D, 'ونَ'), 'hum': (D, 'ونَ'), 'antunna': (D, 'ونَ'), 'hunna': (D, 'ونَ')}.get(pers, (D, 'و'))
            elif def_pres == 'i':
                end = {'anti': (K, 'ينَ'), 'antuma': (K, 'يَانِ'), 'huma': (K, 'يَانِ'), 'huma_f': (K, 'يَانِ'),
                       'antum': (D, 'ونَ'), 'hum': (D, 'ونَ'), 'antunna': (K, 'ينَ'), 'hunna': (K, 'ينَ')}.get(pers, (K, 'ي'))
            else:
                end = {'anti': (F, 'يْنَ'), 'antuma': (F, 'يَانِ'), 'huma': (F, 'يَانِ'), 'huma_f': (F, 'يَانِ'),
                       'antum': (F, 'وْنَ'), 'hum': (F, 'وْنَ'), 'antunna': (F, 'يْنَ'), 'hunna': (F, 'يْنَ')}.get(pers, (F, 'ى'))
            pres[pers] = ecrire(plus(pr, finale(b, end[0]), end[1]))
        if def_pres == 'u':
            ends = [(D, ''), (K, 'ي'), (D, 'وَا'), (D, 'وا'), (D, 'ونَ')]
        elif def_pres == 'i':
            ends = [(K, ''), (K, 'ي'), (K, 'يَا'), (D, 'وا'), (K, 'ينَ')]
        else:
            ends = [(F, ''), (F, 'يْ'), (F, 'يَا'), (F, 'وْا'), (F, 'يْنَ')]
        istem = b
        for pers, (vv, suf) in zip(IMPERATIF, ends):
            imp[pers] = imperatif(v, istem, vv, suf)
    else:
        sv = stem
        if creux:
            i = next(j for j in range(len(stem) - 1) if stem[j][0] in 'اوي' and not stem[j][1])
            sc = [list(x) for x in stem[:i]] + [list(stem[i + 1])]
        elif double:
            sc = [list(x) for x in stem]
            last = sc[-1]
            lastv = voyelle(sc[-2][1]) or K
            last[1] = ''
            if mes in ('I', 'IV', 'X', 'QIV'):
                sc[-2][1] = S                         # يَرْدُدْنَ, يُحْبِبْنَ, يَطْمَئْنِنَّ
                sc[-1][1] = lastv
            else:
                sc[-1][1] = K
            sc.append([last[0], ''])
        else:
            sc = stem
        for pers in PERSONNES:
            pr = pref(pers)
            if pers in ('antunna', 'hunna'):
                pres[pers] = ecrire(nun(plus(pr, finale(sc, S)), 'نَ'))
            else:
                vv, suf = {'anti': (K, 'ينَ'), 'antuma': (F, 'انِ'), 'huma': (F, 'انِ'), 'huma_f': (F, 'انِ'),
                           'antum': (D, 'ونَ'), 'hum': (D, 'ونَ')}.get(pers, (D, ''))
                pres[pers] = ecrire(plus(pr, finale(sv, vv), suf))
        if double:
            imp['anta'] = imperatif(v, sv, F, '')
            out['variants']['imperative.anta'] = [imperatif(v, sc, S, '')]
        else:
            imp['anta'] = imperatif(v, sc, S, '')
        imp['anti'] = imperatif(v, sv, K, 'ي')
        imp['antuma'] = imperatif(v, sv, F, 'ا')
        imp['antum'] = imperatif(v, sv, D, 'وا')
        imp['antunna'] = imperatif(v, sc, S, 'نَ')    # (le ن final et celui de « vous, femmes » se fondent : اُسْكُنَّ)
    # Impératifs particuliers de la mesure I (tome 2, cours 14 et 31).
    if mes == 'I' and v['past'] in IMPERATIFS_COURTS:
        court = IMPERATIFS_COURTS[v['past']]
        for pers in IMPERATIF:
            imp[pers] = ecrire(plus(lettres(court), {'anta': '', 'anti': 'ي', 'antuma': 'ا', 'antum': 'وا', 'antunna': 'نَ'}[pers])) if pers != 'anta' else ecrire(finale(lettres(court), S))
            if pers != 'anta':
                imp[pers] = ecrire(plus(finale(lettres(court), {'anti': K, 'antuma': F, 'antum': D, 'antunna': S}[pers]), {'anti': 'ي', 'antuma': 'ا', 'antum': 'وا', 'antunna': 'نَ'}[pers]))
    return out


# كُلْ، خُذْ، مُرْ : la hamza tombe (tome 2, cours 14 et 31).
IMPERATIFS_COURTS = {'أَكَلَ': 'كُل', 'أَخَذَ': 'خُذ', 'أَمَرَ': 'مُر'}


def nun(tok, suf):
    """Ajoute le نَ de « elles / vous (femmes) » ; après un ن final les deux se fondent : يَسْكُنَّ، سَكَنَّ."""
    if suf.startswith('ن') and tok and tok[-1][0] == 'ن':
        t = [list(x) for x in tok]
        t[-1][1] = SH + voyelle(suf[1:]) if len(suf) > 1 else SH
        return t + lettres(suf[2:])
    return plus(tok, suf)


def imperatif(v, stem, vv, suf):
    """Impératif : le présent sans son préfixe ; une alif de liaison si la première lettre est sans voyelle
    (اُكْتُبْ، اِجْلِسْ، اِنْتَظِرْ), أَ pour la mesure IV (أَسْرِعْ)."""
    t = nun(finale(stem, vv), suf)
    if v['mes'] == 'IV':
        P = lettres(v['past'])
        if len(P) > 1 and P[1][0] in 'وي' and S in P[1][1] and t and t[0][0] == 'و' and not t[0][1]:
            t = [[P[1][0], S]] + t[1:]               # أَيْقَظَ : يُوقِظُ mais أَيْقِظْ (le و ne vient que de la damma)
        t = [['ء', F]] + t
        if voyelle(t[1][1]) == '' and S not in t[1][1] and t[1][0] in 'اوي':
            pass
        return ecrire(t)
    if S in t[0][1] or (not voyelle(t[0][1]) and SH not in t[0][1] and t[0][0] != 'ء'):
        if v['mes'] == 'I':
            # La voyelle de l'alif de liaison suit celle de la 2e radicale au présent : يَدْعُو → اُدْعِي ; يَمْشِي → اِمْشُوا.
            R = lettres(v['present'])
            i = 1 if SH in R[-1][1] and len(R) == 3 else 2   # verbe doublé : la voyelle est sur la 1re radicale (يَرُدُّ)
            w = D if len(R) > i and voyelle(R[i][1]) == D else K
        else:
            w = K
        return ecrire([['ا', w]] + t)                  # اِئْتِ : la hamza après l'alif de liaison
    return ecrire(t)


# ------------------------------------------------------------------ inventaire
def lire_cours():
    course = json.load(open(os.path.join(CONTENU, 'course.json')))
    for lv in course['levels']:
        L = json.load(open(os.path.join(CONTENU, lv, 'level.json')))
        for ch in L['chapters']:
            yield lv, ch


def corpus():
    AR = re.compile('[\u0621-\u0652\u0670\u0640]+')
    cnt = collections.Counter()
    where = {}

    def walk(x, f):
        if isinstance(x, str):
            for t in AR.findall(x):
                t = canon(t)
                cnt[t] += 1
                where.setdefault(t, f)
        elif isinstance(x, list):
            for y in x:
                walk(y, f)
        elif isinstance(x, dict):
            for y in x.values():
                walk(y, f)
    for lv, ch in lire_cours():
        d = os.path.join(CONTENU, lv, ch)
        for fn in sorted(os.listdir(d)):
            if fn.endswith('.json'):
                walk(json.load(open(os.path.join(d, fn))), f'{lv}.{ch}')
    return cnt, where


def inventaire(niveaux=('medine-t1', 'medine-t2', 'medine-t3', 'medine-t4')):
    main = json.load(open(MAIN)) if os.path.exists(MAIN) else {}
    REGLES_MILIEU.update({k: v['milieu'] for k, v in main.items() if isinstance(v, dict) and 'milieu' in v})
    vus = {}
    verbes = []
    for lv, ch in lire_cours():
        if lv not in niveaux:
            continue
        p = os.path.join(CONTENU, lv, ch, 'items.json')
        if not os.path.exists(p):
            continue
        for it in json.load(open(p)):
            if it['kind'] != 'word' or not re.match(r'^il ', it['fr']):
                continue
            ar = it['ar']
            fin_ = _brut(ar)[-1] if ar else ['', '']
            if ar in vus or ' ' in ar or not (F in fin_[1] or fin_[0] in 'ىا'):
                continue
            vus[ar] = True
            note = it.get('note') or ''
            m = re.search(r'[Pp]résent\s*:?\s*\{ar\|([^}]+)\}', note)
            verbes.append(dict(item=it['id'], chapitre=f'{lv}.{ch}', past=ar, fr=it['fr'], present_note=m.group(1) if m else None))
    return verbes, main


def preparer(v, main, cnt):
    """Complète un verbe : mesure, racine, famille, présent « il » et sa source ; None si exclu."""
    m = main.get(v['past'], {})
    if m.get('exclu'):
        return None
    mr = mesure_et_racine(v['past'])
    if not mr:
        return None
    mes, racine = mr
    racine = ['ء' if x in 'أإؤئ' else x for x in racine]
    if 'mesure' in m:
        mes = m['mesure']
    if mes == 'I' and len(racine) == 3 and v['past'] and len(_brut(v['past'])) == 3 and _brut(v['past'])[1][0] == 'ا':
        pres = m.get('present') or v.get('present_note') or ''
        long_ = [c for c, mm in _brut(pres)[1:-1] if c in 'وي' and not mm]
        if long_:
            racine[1] = long_[0]                    # قَالَ يَقُولُ → و ; بَاعَ يَبِيعُ → ي
    if 'milieu' in m:
        racine[1] = m['milieu']
    if 'racine' in m:
        racine = list(m['racine'])
    fam = m.get('famille') or famille(mes, racine)
    v.update(mes=mes, racine=racine, famille=fam)
    regle = present_regle(mes, v['past']) if not v['past'].startswith('آ') else None
    if m.get('present'):
        v['present'], v['source'] = m['present'], 'à la main'
    elif v.get('present_note') and ' ' not in v['present_note']:
        v['present'], v['source'] = v['present_note'], 'note'
    elif regle:
        v['present'], v['source'] = regle, 'règle'
    else:
        v['present'], v['source'] = None, None
    if v['present'] and regle and v['source'] != 'règle' and canon(regle) != canon(v['present']):
        v['ecart_regle'] = regle
    if v['present']:
        R = lettres(v['present'])
        longs = [c for c, mm in R[1:-1] if c in 'اوي' and not mm]
        v['present_long'] = longs[0] if longs else None
        if mes == 'I' and len(R) >= 3:
            v['voy_passe'] = voyelle(lettres(v['past'])[1][1]) if fam != 'mudaaf' else (K if voyelle(R[1][1]) == F else F)
    return v


def charger():
    verbes, main = inventaire()
    cnt, where = corpus()
    out = []
    for v in verbes:
        w = preparer(v, main, cnt)
        if w:
            out.append(w)
    return out, cnt, where


PROCLITIQUES = ['', 'وَ', 'فَ', 'لِ', 'سَ', 'لَ']


def bruit(tok, f_, tps):
    """Écarts qui ne sont pas des erreurs de conjugaison : nom (tanwin, tā' marbūṭa), passif, mode (subjonctif,
    apocopé, nūn d'insistance), alif de liaison écrite sans voyelle."""
    if any(c in tok for c in '\u064B\u064C\u064D') or tok.endswith('ة'):
        return True
    a, b = _brut(tok), _brut(f_)
    if len(a) != len(b):
        return False
    if tok.endswith('نَّ') or tok.endswith('نْ') and not f_.endswith('نْ'):
        return True
    if [SH in m for _, m in a] != [SH in m for _, m in b]:
        return True                                   # autre mot (shadda ailleurs) : نَزَّلَ, قَدَمِي
    if a[0][0] == 'ا' and b[0][0] == 'ا' and [x for x in a[1:]] == [x for x in b[1:]]:
        return True
    va, vb = voyelle(a[0][1]), voyelle(b[0][1])
    if tps == 'past' and va == D and vb == F:
        return True                                   # passif : كُتِبَ
    if tps == 'present' and va == D and vb == F:
        return True                                   # passif : يُكْتَبُ
    if tps == 'present' and va == vb == D and len(a) > 2 and voyelle(a[-2][1]) == F and voyelle(b[-2][1]) == K:
        return True                                   # passif : يُكْرَمُ
    if S in a[0][1] or (not voyelle(a[0][1]) and a[0][0] not in 'اأإآ'):
        return True                                   # morceau de mot (proclitique mal coupé)
    return False


def controle(verbes, cnt, where):
    """Confronte les formes calculées au contenu : formes confirmées, et formes du contenu qui ont les mêmes lettres
    qu'une forme calculée mais d'autres voyelles (hors dernière voyelle : subjonctif, apocopé)."""
    tables = {}
    par_sq = collections.defaultdict(set)
    for v in verbes:
        t = conjuguer(v)
        tables[v['past']] = t
        for tps in ('past', 'present', 'imperative'):
            for pers, f_ in t[tps].items():
                par_sq[sans_voyelles(f_)].add(canon(f_))
        for vs in t['variants'].values():
            for f_ in vs:
                par_sq[sans_voyelles(f_)].add(canon(f_))
    # Index du contenu par squelette (sans voyelles), avec ou sans proclitique.
    idx = collections.defaultdict(list)
    for tok, n in cnt.items():
        for pc in PROCLITIQUES:
            if pc and not tok.startswith(pc):
                continue
            rest = tok[len(pc):]
            if sans_voyelles(rest) in par_sq:
                idx[sans_voyelles(rest)].append((rest, tok, n))

    def sans_finale(mot):
        b = _brut(mot)
        b[-1][1] = ''
        return ''.join(c + m for c, m in b)
    total = confirmes = 0
    rapport = []
    for v in verbes:
        t = tables[v['past']]
        lignes = []
        for tps in ('past', 'present', 'imperative'):
            for pers, f_ in t[tps].items():
                total += 1
                sq = sans_voyelles(f_)
                hits = sum(n for rest, tok, n in idx.get(sq, []) if canon(rest) == canon(f_))
                if hits:
                    confirmes += 1
                autres = sorted({(rest, where[tok]) for rest, tok, n in idx.get(sq, [])
                                 if canon(rest) not in par_sq[sq] and canon(sans_finale(rest)) not in {canon(sans_finale(x)) for x in par_sq[sq]}
                                 and not bruit(rest, f_, tps)})
                if autres:
                    lignes.append(f'    {tps}.{pers} {f_} ≠ ' + ', '.join(f'{a} ({w})' for a, w in autres[:4]))
        if lignes:
            rapport.append(f"{v['past']} ({v['chapitre']})\n" + '\n'.join(lignes))
    print('\n'.join(rapport))
    print(f'{len(verbes)} verbes, {total} formes, {confirmes} trouvées telles quelles dans le contenu ; {len(rapport)} verbes à regarder')


def variantes(t, m):
    """Formes aussi justes que la forme retenue : hamza sur la ligne ou sur un wāw devant « ū » (قَرَؤُوا / قَرَءُوا,
    جَاءُوا / جَاؤُوا), et celles données à la main (اِسْأَلْ / سَلْ)."""
    out = {k: list(v) for k, v in t['variants'].items()}
    for tps in ('past', 'present', 'imperative'):
        for pers, f_ in t[tps].items():
            alt = []
            if 'ؤُو' in f_:
                alt.append(f_.replace('ؤُو', 'ءُو'))
                if 'َؤُو' in f_:
                    alt.append(f_.replace('َؤُو', 'َأُو'))      # تَقْرَأُونَ, écrit aussi ainsi dans l'app
            if 'اءُو' in f_:
                alt.append(f_.replace('اءُو', 'اؤُو'))
            if alt:
                out.setdefault(f'{tps}.{pers}', []).extend(alt)
    for k, v in (m.get('variants') or {}).items():
        out.setdefault(k, []).extend(v)
    return out


def variantes_present(v, m, t, var):
    """Un second présent juste (`present_variante`, ex. اِسْتَحْيَا : يَسْتَحِي) : ses formes s'ajoutent aux variantes."""
    if not m.get('present_variante'):
        return
    w = dict(v)
    w['present'] = m['present_variante']
    R = lettres(w['present'])
    longs = [c for c, mm in R[1:-1] if c in 'اوي' and not mm]
    w['present_long'] = longs[0] if longs else None
    if v['mes'] == 'I' and v['famille'] == 'mudaaf':
        w['voy_passe'] = K if voyelle(R[1][1]) == F else F    # شَمَّ يَشَمُّ → شَمِمْتُ
    t2 = conjuguer(w)
    for tps in ('past', 'present', 'imperative'):
        if tps == 'imperative' and m.get('imperatif') is False:
            continue
        for pers, f_ in t2[tps].items():
            if f_ != t[tps][pers]:
                var.setdefault(f'{tps}.{pers}', []).append(f_)


def faux_presents(v, m, var):
    """Mauvaises réponses de l'exercice « Le présent du verbe » (mesure I) : le présent « il » avec une autre voyelle au
    milieu (يَكْتِبُ), ou avec le wāw gardé (يَوْصِلُ). Aucune n'est un présent juste : un second présent est une variante,
    et les voyelles qui existent aussi (dialecte ancien, homonyme) sont exclues à la main (`faux_present_exclu`)."""
    if v['mes'] != 'I' or m.get('faux_presents') is False:
        return []
    juste = conjuguer(v)['present']['huwa']
    r, fam = v['racine'], v['famille']
    if 'ء' in r[1:] or (fam == 'mahmuz' and r[0] != 'ء') or fam == 'lafif_mafruq':
        return []
    exclu = m.get('faux_present_exclu', '')
    p = [list(x) for x in lettres(juste)]
    out = []
    if fam == 'ajwaf':                                              # يَقُولُ → يَقِيلُ, يَقَالُ
        for vv, long in ((D, 'و'), (K, 'ي'), (F, 'ا')):
            if vv not in exclu:
                out.append(ecrire([p[0], [p[1][0], vv], [long, ''], p[3]]))
    elif fam in ('naqis', 'lafif_maqrun'):                          # يَرْمِي → يَرْمُو, يَرْمَى
        for vv, long in ((D, 'و'), (K, 'ي'), (F, 'ى')):
            if vv not in exclu and not (fam == 'lafif_maqrun' and vv == D):
                out.append(ecrire(p[:2] + [[p[2][0], vv], [long, '']]))
    elif fam == 'mudaaf':                                           # يَرُدُّ → يَرِدُّ, يَرَدُّ
        out = [ecrire([p[0], [p[1][0], vv], p[2]]) for vv in (D, K, F) if vv not in exclu]
    elif fam == 'mithal':                                           # يَصِلُ → يَوْصِلُ, يَصَلُ
        bon = voyelle(p[1][1])
        out = [ecrire([p[0], ['و', S], p[1], p[2]]), ecrire([p[0], [p[1][0], K if bon == F else F], p[2]])]
    else:                                                           # يَكْتُبُ → يَكْتِبُ, يَكْتَبُ
        out = [ecrire(p[:2] + [[p[2][0], vv], p[3]]) for vv in (D, K, F) if vv not in exclu]
    justes = {canon(juste)} | {canon(x) for x in var.get('present.huwa', [])}
    return [x for x in out if canon(x) not in justes]


def ecrire_sortie(verbes, main):
    out = []
    for v in verbes:
        m = main.get(v['past'], {})
        t = conjuguer(v)
        imp = None if m.get('imperatif') is False else [t['imperative'][p] for p in IMPERATIF]
        var = variantes(t, m)
        variantes_present(v, m, t, var)
        if imp is None:
            var = {k: x for k, x in var.items() if not k.startswith('imperative.')}
        e = {'item': v['item'], 'chapter': v['chapitre'], 'measure': v['mes'], 'root': v['racine'], 'family': v['famille'],
             'past': [t['past'][p] for p in PERSONNES], 'present': [t['present'][p] for p in PERSONNES]}
        if imp is not None:
            e['imperative'] = imp
        if var:
            e['variants'] = var
        faux = faux_presents(v, m, var)
        if faux:
            e['wrongPresents'] = faux
        out.append(e)
    doc = {'formatVersion': 1,
           '_note': 'Fichier écrit par tools/conjugaison.py --ecrire (ne pas modifier à la main). Personnes : ' + ', '.join(PERSONNES)
                    + ' ; impératif : ' + ', '.join(IMPERATIF) + '. Voir docs/conjugaison.md.',
           'verbs': out}
    with open(SORTIE, 'w', encoding='utf-8') as fh:
        fh.write('{\n "formatVersion": 1,\n "_note": ' + json.dumps(doc['_note'], ensure_ascii=False) + ',\n "verbs": [\n')
        fh.write(',\n'.join('  ' + json.dumps(e, ensure_ascii=False) for e in out))
        fh.write('\n ]\n}\n')
    print(f'{len(out)} verbes écrits dans {os.path.relpath(SORTIE, RACINE)}')


def main_():
    ap = argparse.ArgumentParser()
    ap.add_argument('--inventaire', action='store_true')
    ap.add_argument('--controle', action='store_true')
    ap.add_argument('--verbe')
    ap.add_argument('--ecrire', action='store_true')
    a = ap.parse_args()
    verbes, cnt, where = charger()
    if a.verbe:
        for v in verbes:
            if canon(v['past']) == canon(a.verbe):
                print(json.dumps({k: v[k] for k in ('item', 'chapitre', 'mes', 'racine', 'famille', 'present', 'source')}, ensure_ascii=False))
                t = conjuguer(v)
                for tps in ('past', 'present', 'imperative'):
                    print(tps)
                    for pers, f_ in t[tps].items():
                        print(f'  {PRONOMS[pers]:>8}  {f_}  ({cnt.get(canon(f_), 0)})')
                print(t['variants'])
        return
    if a.ecrire:
        ecrire_sortie(verbes, json.load(open(MAIN)))
        return
    if a.controle:
        controle(verbes, cnt, where)
        return
    if a.inventaire:
        c = collections.Counter((v['mes'], v['famille']) for v in verbes)
        for k, n in sorted(c.items()):
            print(k, n)
        print(len(verbes), 'verbes ;', sum(1 for v in verbes if not v['present']), 'sans présent')
        print(collections.Counter(v['source'] for v in verbes))
        for v in verbes:
            if v.get('ecart_regle'):
                print('ÉCART règle/note', v['past'], v['present'], v['ecart_regle'])


if __name__ == '__main__':
    main_()
