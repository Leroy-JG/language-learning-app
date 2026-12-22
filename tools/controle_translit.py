#!/usr/bin/env python3
"""Compare la prononciation en lettres latines de chaque élément (champ `translit`) à son arabe.

    python3 tools/controle_translit.py            affiche les écarts
    python3 tools/controle_translit.py --strict   échoue s'il en reste (lancé par la CI)

La prononciation est écrite à la main ; l'outil la recalcule à partir des lettres et des harakat, mot par mot.
Convention des cours :
- toutes les terminaisons sont écrites : `kitābun`, `at-taʿrīfu` ;
- la hamza du début d'un mot n'est pas notée : `ilā`, `akhun` ; ailleurs c'est `ʾ` (et `ʿ` pour la lettre ع) ;
- l'alif de liaison se tait après une voyelle : `mā smuka`, `fī l-bayti`, `mini smin`, `zayduni l-ʿāqilu` ;
- lettres solaires : `ash-shamsu`, `aḍ-ḍammatu` ;
- un point médian sépare deux lettres qu'on lirait comme une seule : `as·halu` (أَسْهَلُ), `id·hāmma` (اِدْهَامَّ).
"""
import glob
import json
import os
import re
import sys
import unicodedata

CONTENU = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'content', 'ar')

LETTRES = {'ب': 'b', 'ت': 't', 'ث': 'th', 'ج': 'j', 'ح': 'ḥ', 'خ': 'kh', 'د': 'd', 'ذ': 'dh', 'ر': 'r', 'ز': 'z', 'س': 's',
           'ش': 'sh', 'ص': 'ṣ', 'ض': 'ḍ', 'ط': 'ṭ', 'ظ': 'ẓ', 'ع': 'ʿ', 'غ': 'gh', 'ف': 'f', 'ق': 'q', 'ك': 'k', 'ل': 'l',
           'م': 'm', 'ن': 'n', 'ه': 'h', 'و': 'w', 'ي': 'y', 'ة': 't', 'ء': 'ʾ', 'أ': 'ʾ', 'إ': 'ʾ', 'ؤ': 'ʾ', 'ئ': 'ʾ'}
FATHATAN, DAMMATAN, KASRATAN, FATHA, DAMMA, KASRA, SHADDA, SUKUN, ALIF_SUSCRIT = '\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652\u0670'
MARQUES = FATHATAN + DAMMATAN + KASRATAN + FATHA + DAMMA + KASRA + SHADDA + SUKUN + ALIF_SUSCRIT
VOYELLES = {FATHA: 'a', DAMMA: 'u', KASRA: 'i', FATHATAN: 'an', DAMMATAN: 'un', KASRATAN: 'in'}
SOLAIRES = 'تثدذرزسشصضطظلن'
PARTICULES = 'وفبلك'

# Mots dont l'écriture ne dit pas la prononciation : on les récrit d'abord comme ils se prononcent.
ORTHOGRAPHES = [('أُولَئِكَ', 'أُلَائِكَ'), ('أُولٰئِكَ', 'أُلَائِكَ'), ('أُولُو', 'أُلُو'), ('أُولِي', 'أُلِي'), ('دَاوُد', 'دَاوُود'), ('ذَلِك', 'ذٰلِك'), ('هَؤُلَاء', 'هٰؤُلَاء'),
                ('لَكِن', 'لٰكِن'), ('إِلَه', 'إِلٰه'), ('الْتِقَ', 'اِلْتِقَ'), ('اللَّه', 'اللّٰه'), ('لِلَّه', 'لِلّٰه'), ('مِائَ', 'مِئَ')]


def lettres(mot):
    """[[lettre, marques]…]"""
    out = []
    for c in mot:
        if c in MARQUES:
            if out:
                out[-1][1] += c
        else:
            out.append([c, ''])
    return out


def voyelle(marques):
    return ''.join(VOYELLES[m] for m in marques if m in VOYELLES)


def corps(L, debut):
    """La fin d'un mot, une fois les particules et l'article ôtés. `debut` : le mot ne suit pas une voyelle."""
    out, n = '', len(L)
    for i, (c, m) in enumerate(L):
        avant = L[i - 1] if i else ['', '']
        if c == 'ا':
            if i == 0:
                out += (voyelle(m) or 'i') if debut else ''
            elif FATHATAN not in avant[1] and FATHA in avant[1]:
                out += '\u0304'
        elif c == 'آ':
            out += 'ʾā'
        elif c == 'ى':
            out += '' if FATHATAN in avant[1] or ALIF_SUSCRIT in avant[1] else '\u0304'
        elif c == 'و' and i == n - 1 and not m and (DAMMATAN in avant[1] or KASRATAN in avant[1]):
            pass  # le wāw de عَمْرٌو ne se prononce pas
        elif (c == 'و' and not m and DAMMA in avant[1]) or (c == 'ي' and not m and KASRA in avant[1]):
            out += '\u0304'
        elif c == 'ة' and not m:
            pass
        else:
            son = LETTRES.get(c, '?')
            separe = '·' if i and c == 'ه' and avant[0] in 'تدسك' and SUKUN in avant[1] else ''
            longue = '' if ALIF_SUSCRIT not in m else '\u0304' if FATHA in m else 'ā'
            out += separe + (son * 2 if SHADDA in m else son) + voyelle(m) + longue
    return out


def article(L, tete):
    """L'article ou le relatif au début de `L` (son alif déjà ôté) : (texte, reste), ou None."""
    if len(L) < 2 or L[0][0] != 'ل':
        return None
    marques, (c, m) = L[0][1], L[1]
    if marques in (KASRA, DAMMA) and c == 'ا':  # الِاسْمُ : l'article suivi d'un alif de liaison
        return tete + 'l-' + voyelle(marques) + corps([['ل', SUKUN]] + L[2:], True)[1:], []
    if SHADDA in marques:  # الَّذِي
        return tete + 'll' + voyelle(marques), L[1:]
    if marques == '' and c in SOLAIRES and SHADDA in m:
        return tete + LETTRES[c] + '-', [[c, m.replace(SHADDA, '')]] + L[2:]
    return (tete + 'l-', L[1:]) if marques == SUKUN else None


def mot(ar, debut):
    """Un mot arabe en lettres latines."""
    if ar == 'الْ':
        return 'al'
    L, pre = lettres(ar), ''
    while len(L) > 3:
        c, m = L[0]
        if c in PARTICULES and m in (FATHA, KASRA) and L[1][0] == 'ا' and L[1][1] == '':
            suite = article(L[2:], '')
            if suite:
                return finir(pre + LETTRES[c] + voyelle(m) + '-' + suite[0], suite[1])
            if SUKUN in L[2][1] or SHADDA in L[2][1]:  # وَاسْمُ, وَاتَّخَذْتُ
                return finir(pre + LETTRES[c] + voyelle(m), L[2:])
        if c == 'ل' and m == KASRA and L[1][0] == 'ل' and L[1][1] in ('', SUKUN):  # لِلنَّصْبِ
            suite = article(L[1:], '')
            if suite:
                return finir(pre + 'li-' + suite[0], suite[1])
        if c in 'وف' and m == FATHA and L[1][0] == 'ل' and L[1][1] == KASRA and L[2][0] == 'ل' and L[2][1] in ('', SUKUN):
            pre, L = pre + LETTRES[c] + 'a', L[1:]
            continue
        break
    if L[0] == ['ا', ''] and len(L) > 2:
        suite = article(L[1:], 'a' if debut else '')
        if suite:
            return finir(suite[0], suite[1])
    return finir(pre, L, debut)


def finir(tete, L, debut=True):
    return unicodedata.normalize('NFC', tete + (corps(L, debut) if L else ''))


def memes_sons(calcule, ecrit):
    """La hamza n'est pas notée au début d'un mot, ni après le tiret d'une particule ou de l'article ; ailleurs, elle doit l'être."""
    morceaux = [m for m in ecrit.lower().split('-') if m]
    motif = ''.join(('ʾ?' if m[0] in 'aiuāīū' else '') + re.escape(m) for m in morceaux)
    return re.fullmatch(motif, calcule.lower().replace('-', '')) is not None


def ecarts(ar, translit):
    ar = unicodedata.normalize('NFC', ar)
    for ecrit, dit in ORTHOGRAPHES:
        ar = ar.replace(unicodedata.normalize('NFC', ecrit), unicodedata.normalize('NFC', dit))
    signes = '؟،؛.!:()«»…?,;\u00a0'
    # Un tanwin suivi d'un alif de liaison prend une kasra : زَيْدٌ الْعَاقِلُ se dit « zayduni l-ʿāqilu ».
    ar = re.sub(r'([' + FATHATAN + DAMMATAN + KASRATAN + r']ا?)(?=\s+ا)', r'\1+', ar)
    mots = [m for m in re.split(r'\s+', re.sub(r'([' + signes + '])', r' ', ar)) if m]
    latins = [m for m in re.split(r'\s+', re.sub(r'\bwa (?=\S)', 'wa-', unicodedata.normalize('NFC', translit))) if re.search(r'\w', m)]
    if len(mots) != len(latins):
        yield 'pas le même nombre de mots', len(mots), len(latins)
        return
    for i, (a, t) in enumerate(zip(mots, latins)):
        # Après une voyelle, l'alif de liaison se tait ; après une consonne il s'entend ; après une ponctuation, les deux se disent.
        precedent = latins[i - 1] if i else ''
        formes = [False] if re.search(r'[aiuāīū]$', precedent) else [True, False] if re.search(r'[^\w]$', precedent) else [True]
        t = re.sub(r'[' + signes + ']', '', t)
        attendus = [mot(a.rstrip('+'), f) + ('i' if a.endswith('+') else '') for f in formes]
        if not any(memes_sons(x, t) for x in attendus):
            yield a.rstrip('+'), t, attendus[0]
        elif re.search(r'(^|-)ʾ', t):
            yield a, t, 'la hamza du début ne se note pas'


def main():
    total = trouves = 0
    for fichier in sorted(glob.glob(os.path.join(CONTENU, '*', '*', 'items.json'))):
        contenu = json.load(open(fichier, encoding='utf-8'))
        for e in contenu['items'] if isinstance(contenu, dict) else contenu:
            if not e.get('translit'):
                continue
            total += 1
            for ecart in ecarts(e['ar'], e['translit']):
                trouves += 1
                print(os.path.relpath(os.path.dirname(fichier), CONTENU), e['id'], '|', ' | '.join(str(x) for x in ecart))
    print(f'{total} prononciations comparées à leur arabe, {trouves} écart(s).')
    sys.exit(1 if trouves and '--strict' in sys.argv else 0)


if __name__ == '__main__':
    main()
