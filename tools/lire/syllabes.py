#!/usr/bin/env python3
"""Fait dire à la voix de l'app chaque syllabe du cours « L'alphabet arabe » (« ba », « bā », « boune »…), seule et en entier.

Règle de l'utilisateur (29 décembre) : une syllabe est vraiment dite par la voix, jamais un morceau coupé dans un mot, où la voyelle est trop courte pour qu'on
l'entende ; et parfois la voyelle seule (« a », « i », « ou »).

    python3 tools/lire/syllabes.py --sec        ce qui serait demandé, sans rien envoyer
    python3 tools/lire/syllabes.py --demander   chaque syllabe de treize à quinze façons, dans tools/lire/voix/syllabes/ (il faut la clé de la voix, docs/alphabet.md § 6)
    python3 tools/lire/syllabes.py --demander --encore "dad-i zza-i"   d'autres façons pour celles-là, quand aucune ne convient
    python3 tools/lire/syllabes.py --garder     garde les meilleures : app/src/main/assets/audio/lire/, content/lire/sons.json, et leur recette dans tools/lire/voix/syllabes.json

Pourquoi tant de façons : demandée telle quelle, une syllabe sort souvent fausse (« مَ » : un bruit ; « بِ » : presque « ba »). La prononciation imposée en alphabet
phonétique (`api`) donne des « i » et des « ou » justes, mais pas les lettres de la gorge ni les lettres lourdes, que la voix dit mieux dans une courte liste (`trois`, `trio`).

Comment une lecture est choisie :
1. le juge phonétique (tools/ecoute, formé sur cette voix) y entend la bonne consonne et la bonne voyelle ;
2. la voyelle a sa couleur à elle (ses deux premiers formants), celle qu'elle a après cette lettre dans les mots que la voix dit bien : « i » n'est pas « é » ;
3. elle dure ce qu'il faut : 0,18 s pour une brève, plus du double pour une longue. Coupées dans des mots, les brèves n'avaient que 0,06 à 0,11 s de voix pleine,
   et les longues à peine plus ;
4. elle s'éteint doucement, et sa mélodie redescend : rien de sec ni de crié.
5. après une lettre lourde (`ص ض ط ظ`), le « i » part de très bas : c'est à cela qu'on entend « ṣi » et non « si » ;
6. rien de plus que la syllabe : l'utilisateur a entendu « alif » pour « a » et « ga » pour « dja » (30 décembre), que le juge laissait passer. On compare donc la syllabe
   à la même suivie d'autre chose, on cherche un creux dans la voyelle, et un `ج` doit frotter (« dj »), pas s'ouvrir d'un coup (« g »).
"""
import argparse
import base64
import json
import os
import shutil
import sys
import time
from collections import defaultdict
from concurrent.futures import ProcessPoolExecutor, ThreadPoolExecutor
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path[:0] = [str(RACINE / "tools"), str(RACINE / "tools/ecoute"), str(RACINE / "tools/lire")]
import sons  # noqa: E402
from enregistrer import NOMS, attente_consonne_voyelle, melodie, niveau  # noqa: E402

ESSAIS = sons.PRISES / "syllabes"
API = {"b": "b", "t": "t", "th": "θ", "j": "dʒ", "H": "ħ", "x": "x", "d": "d", "dh": "ð", "r": "r", "z": "z", "s": "s", "sh": "ʃ", "S": "sˤ", "D": "dˤ", "T": "tˤ", "Z": "ðˤ",
       "3": "ʕ", "gh": "ɣ", "f": "f", "q": "q", "k": "k", "l": "l", "m": "m", "n": "n", "h": "h", "w": "w", "y": "j", "?": "ʔ"}


def lettre(l: str, v: str) -> str:
    return "إ" if l == "أ" and v[0] == "i" else l


def ecrit(l: str, v: str) -> str:
    """La syllabe telle que le cours l'écrit : « بَ », « بَا », « بٌ »."""
    if v in sons.BREVES:
        return lettre(l, v) + sons.BREVES[v]
    if v in sons.LONGUES:
        return "آ" if l == "أ" and v == "aa" else lettre(l, v) + sons.LONGUES[v]
    return ("ء" if l == "أ" else l) + sons.TANWIN[v] + ("ا" if v == "an" and l != "أ" else "")


def recettes(l: str, son: str, v: str) -> list[tuple[str, str, str | None, tuple[int, ...]]]:
    """Les façons de demander une syllabe : (nom, texte, prononciation imposée en alphabet phonétique, vitesses). Dans une liste, on ne garde que la dernière."""
    s, api = ecrit(l, v), API[son]
    if v in sons.BREVES:
        trio = "، ".join(ecrit(l, w) for w in {"a": "iua", "i": "uai", "u": "aiu"}[v]) + "."
        return [("api", s, api + v, (-25, -15, -5)), ("api-point", s + ".", api + v, (-20, -8)), ("nue", s, None, (-25, -15, -5)), ("point", s + ".", None, (-20, -8)),
                ("trois", f"{s}، {s}، {s}.", None, (-25, -15, -5)), ("trio", trio, None, (-20, -8))]
    if v in sons.LONGUES:
        longue = api + v[0] + "ː"
        return [("api", s, longue, (-45, -55)), ("api-longue", s, longue + "ː", (-35, -45, -55)), ("api-double", s, longue + v[0], (-45,)), ("nue", s, None, (-45, -55)),
                ("etiree", s + s[-1], None, (-40, -50)), ("point", s + ".", None, (-50,)), ("trois", f"{s}، {s}، {s}.", None, (-40, -50))]
    n = lettre(l, v) + sons.BREVES[v[0]] + "نْ"  # le tanwīn ne se dit pas toujours en fin de phrase ; « boune » écrit avec un noūn, si
    return [("api", n, api + v[0] + "n", (-25, -12)), ("noun", n, None, (-25, -12)), ("noun-point", n + ".", None, (-25, -12)), ("trois", f"{n}، {n}، {n}.", None, (-25, -12))]


def recettes_encore(l: str, son: str, v: str) -> list[tuple[str, str, str | None, tuple[int, ...]]]:
    """D'autres façons et d'autres vitesses, quand aucune des premières ne convient. `vite` : la voix ne sait pas dire « ḍḥi » ni « ḍi » seuls, mais elle dit bien
    « ḍḥī » et « ḍī » ; dite sans traîner, la longue devient brève, avec la bonne lettre. `nom` : le nom de la lettre, un silence, puis la syllabe, qu'on garde."""
    s, nue, nom = ecrit(l, v), lettre(l, v), "هَمْزَةْ" if l == "أ" else NOMS[l]
    if v in sons.BREVES:
        longue = ecrit(l, v + v)
        trio = "، ".join(ecrit(l, w + w) for w in {"a": "iua", "i": "uai", "u": "aiu"}[v]) + "."
        r = [("vite", longue, None, (-20, -15, -10, -5, 0, 5, 10, 20)), ("vite-point", longue + ".", None, (-20, -15, -10, -5, 0, 7, 15)),
             ("nom", f"{nom}. {s}.", None, (-25, -15, -5)), ("nom-vite", f"{nom}. {longue}.", None, (-20, -12, -4, 4, 12)), ("vite-trois", f"{longue}، {longue}، {longue}.", None, (-22, -16, -10, -4, 5, 20)), ("vite-trio", trio, None, (-24, -18, -12, -5, 3, 10)), ("vite-api", longue, API[son] + v + "ː", (0, 20)), ("point", s + ".", None, (-28, -14, 0)), ("nue", s, None, (-20, -10)), ("trois", f"{s}، {s}، {s}.", None, (-20, -10, 0)), ("trio", None, None, (-25, -14))]
        if l == "ج":  # la voix le dit souvent « g » : trois façons d'écrire « dj » en alphabet phonétique
            r += [(f"api-dj{i}", s, dj + v, (-25, -12, 0)) for i, dj in enumerate(("ʒ", "d͡ʒ", "ʤ"), 1)]
        return [(n, x or next(y for m, y, _, _ in recettes(l, son, v) if m == n), a, k) for n, x, a, k in r]
    if v in sons.LONGUES:
        trio = "، ".join(ecrit(l, w + w) for w in {"a": "iua", "i": "uai", "u": "aiu"}[v[0]]) + "."
        return [("nom", f"{nom}. {s}.", None, (-30, -38, -46, -54)), ("nue", s, None, (-35, -40, -50, -60)), ("point", s + ".", None, (-40, -45, -55)), ("etiree", s + s[-1], None, (-35, -45, -55)), ("etiree-point", s + s[-1] + ".", None, (-40, -50)),
                ("trois", f"{s}، {s}، {s}.", None, (-30, -35, -40, -45, -55)), ("trio", trio, None, (-30, -35, -40, -45, -50, -55)), ("api", s, API[son] + v[0] + "ː", (-40, -50))]
    n, longue = nue + sons.BREVES[v[0]] + "نْ", nue + sons.LONGUES[v[0] * 2] + "نْ"
    trio = "، ".join(lettre(l, w) + sons.BREVES[w] + "نْ" for w in {"a": "iua", "i": "uai", "u": "aiu"}[v[0]]) + "."
    return [("nom", f"{nom}. {n}.", None, (-25, -15, -5)), ("nom-vite", f"{nom}. {longue}.", None, (-12, 0, 12)), ("noun", n, None, (-30, -18, -5)), ("noun-point", n + ".", None, (-32, -18, -5)), ("trois", f"{n}، {n}، {n}.", None, (-32, -18, -5)), ("trio", trio, None, (-25, -12, 0)),
            ("tanwin", s + ".", None, (-25, -10)), ("vite", longue, None, (-20, -12, -6, 0, 7, 15)), ("vite-point", longue + ".", None, (-20, -10, 0, 10)), ("vite-trois", f"{longue}، {longue}، {longue}.", None, (-20, -10, 0, 10))]


def seules() -> list[tuple[str, str, str | None, int]]:
    """La voyelle seule."""
    out = []
    for v, s in (("a", "أَ"), ("i", "إِ"), ("u", "أُ")):
        for nom, texte, api, vitesses in (("api", s, v, (-35, -25, -15, -5)), ("api-point", s + ".", v, (-25, -12)), ("api-hamza", s, "ʔ" + v, (-25, -12)), ("nue", s, None, (-25, -12)), ("trois", f"{s}، {s}، {s}.", None, (-25, -12))):
            out += [(f"voy-{v}.{nom}.{t:+d}", texte, api, t) for t in vitesses]
    return out


def longues_seules() -> list[tuple[str, str, str | None, int]]:
    """La voyelle longue seule (« aaa », « ouou », « iii ») : le son de `ا`, et le second rôle de `و` et de `ي` (demande de l'utilisateur, 31 décembre : on entendait « na » pour alif).
    Demandée de beaucoup de façons : il la faut tenue, douce au départ, et qui chante."""
    out = []
    for v, s, appel in (("a", "آ", "أَلِفْ"), ("i", "إِي", "يَاءْ"), ("u", "أُو", "وَاوْ")):
        longue, l = v + "ː", s[-1] if v != "a" else "ا"
        for nom, texte, api, vitesses in (
            ("api", s, longue, (-20, -30, -40, -50)), ("api-point", s + ".", longue, (-25, -35, -45, -55)), ("api-longue", s, longue + "ː", (-25, -35, -45)), ("api-point-longue", s + ".", longue + "ː", (-20, -30, -40)),
            ("api-double", s, longue + v, (-25, -35, -45)), ("api-point-double", s + ".", longue + longue, (-15, -25, -35)), ("api-hamza", s, "ʔ" + longue + "ː", (-25, -35, -45)), ("nue", s, None, (-20, -25, -30)),
            ("point", s + ".", None, (-20, -25, -30, -35)), ("etiree", s + l, None, (-20, -25, -30)), ("etiree-point", s + l + ".", None, (-20, -30, -45)), ("tres-etiree", s + l + l + ".", None, (-15, -25, -35)),
            ("trois", f"{s}، {s}، {s}.", None, (-20, -25)), ("nom", f"{appel}. {s}.", None, (-20, -25, -35, -45)), ("nom-etiree", f"{appel}. {s}{l}.", None, (-20, -30, -40))):
            out += [(f"voy-{v}{v}.{nom}.{t:+d}", texte, api, t) for t in vitesses]
    return out


# Ce qui se lit à l'écran sans jamais se faire entendre : les autres réponses, les cases d'une chasse, les morceaux d'un mot.
MUETS = {"others", "choices", "cells", "parts", "extra", "pairs"}


def utiles() -> list[tuple[str, str, str, str]]:
    """Les syllabes que les leçons et les fiches font entendre : (fichier, lettre, son, voyelle)."""
    def valeurs(x):
        if isinstance(x, str):
            yield x
        for y in (v for k, v in x.items() if k not in MUETS) if isinstance(x, dict) else x if isinstance(x, list) else ():
            yield from valeurs(y)

    dites = {v for f in (sons.ASSETS / "content/lire").glob("*.json") if f.name != "sons.json" for v in valeurs(json.loads(f.read_text(encoding="utf-8")))}
    dites |= {sons.COMME[d] for d in dites & sons.COMME.keys()}
    return [(f"{nom}-{v}", l, son, v) for nom, l, son in sons.LETTRES for v in (*sons.BREVES, *sons.LONGUES, *sons.TANWIN) if ecrit(l, v) in dites]


def encore(noms: str) -> list[tuple[str, str, str | None, int]]:
    """D'autres lectures de ces syllabes (« dad-i zza-i ») ; « voy-a » : de la voyelle seule."""
    out = [(f"{f}.{r}.{t:+d}", texte, api, t) for f, l, son, v in utiles() if f in noms.split() for r, texte, api, vitesses in recettes_encore(l, son, v) for t in vitesses]
    for v, s in (("a", "أَ"), ("i", "إِ"), ("u", "أُ")):
        if f"voy-{v}" in noms.split():
            out += [(f"voy-{v}.{r}.{t:+d}", texte, api, t) for f, l, son, w in [("", "أ", "?", v)] for r, texte, api, vitesses in recettes_encore(l, son, w) for t in vitesses]
            out += [(f"voy-{v}.api-claire.{t:+d}", s, {"a": "æ", "i": "i", "u": "u"}[v], t) for t in (-30, -20, -10, 0)]
    return out


def toutes() -> list[tuple[str, str, str | None, int]]:
    """(fichier, texte, prononciation, vitesse)"""
    return seules() + [(f"{f}.{r}.{t:+d}", texte, api, t) for f, l, son, v in utiles() for r, texte, api, vitesses in recettes(l, son, v) for t in vitesses]


def demander(liste: list[tuple[str, str, str | None, int]], sec: bool) -> int:
    a_faire = [x for x in liste if not (ESSAIS / f"{x[0]}.webm").exists()]
    print(len(a_faire), "syllabes à demander,", sum(len(x[1]) for x in a_faire), "caractères")
    if sec:
        return 0
    import requests
    from generate_audio import URL, Compteur

    ESSAIS.mkdir(parents=True, exist_ok=True)
    session, compteur, cle = requests.Session(), Compteur(), os.environ.get("GOOGLE_TTS_KEY", "cle-ajoutee-par-le-proxy")
    voix = sons.VOIX.split("|")[1]

    def une(x: tuple[str, str, str | None, int]) -> str | None:
        nom, texte, api, lenteur = x
        entree = {"text": texte}
        if api:
            entree["customPronunciations"] = {"pronunciations": [{"phrase": texte.rstrip("."), "phoneticEncoding": "PHONETIC_ENCODING_IPA", "pronunciation": api}]}
        corps = {"input": entree, "voice": {"languageCode": "ar-XA", "name": voix},
                 "audioConfig": {"audioEncoding": "LINEAR16", "sampleRateHertz": sons.HZ, "speakingRate": round(1 + lenteur / 100, 3)}}
        for essai_ in range(6):
            compteur.reserver(len(texte))  # chaque demande compte, même refusée
            r = session.post(URL, json=corps, timeout=60, headers={"X-Goog-Api-Key": cle, "User-Agent": "audio-tool"})
            if r.status_code == 200:
                y = np.frombuffer(base64.b64decode(r.json()["audioContent"])[44:], np.int16).astype(np.float64)
                sons.webm(y, ESSAIS / f"{nom}.webm", "48k")  # tel que la voix le dit, silences compris
                return None
            if r.status_code not in (429, 500, 502, 503, 504):
                return f"{nom} « {texte} » {api or ''} : {r.status_code} {r.text[:200]}"
            time.sleep(4 * (essai_ + 1))
        return f"{nom} : trop d'échecs"

    with ThreadPoolExecutor(10) as pool:
        rates = [r for r in pool.map(une, a_faire) if r]
    (ESSAIS / "refus.json").write_text(json.dumps(rates, ensure_ascii=False, indent=0), encoding="utf-8")
    print(len(a_faire) - len(rates), "enregistrées ;", len(rates), "refusées", *rates[:5], sep="\n  " if rates else " ")
    return 1 if rates else 0


# ---------------------------------------------------------------- le choix

# Les voyelles longues seules, choisies une par une parmi 117 lectures (31 décembre) : trois « chants » pareils, qui montent puis redescendent, d'une demi-seconde pleine. Le second
# auditeur y entend une voyelle longue et aucune consonne ; `voy-uu.nue`, la mieux notée par le calcul, tirait vers « ô ». Le creux que `creux` relève dans « iii » n'en est pas un :
# le son grave de la voix y passe sous le filtre.
CHOISIES = {"voy-aa": "voy-aa.api-double.-45", "voy-ii": "voy-ii.api-double.-45", "voy-uu": "voy-uu.tres-etiree.-35"}
# Écartées : la syllabe fermée par une hamza (« بَأْ », sèche et criée) ou par un « h » (« بَهْ », qu'on entend).
ECARTEES = {"fermee", "api-fermee", "souffle", "cri"}
# Les seconds auditeurs (deux petits modèles gratuits, qui ne savent pas quelle syllabe ils entendent) y entendent une autre voyelle que la bonne.
REFUSEES = set("""
ayn-i.nom.-15 ayn-i.vite.+10 ayn-u.nom-vite.-20 dad-i.vite-trio.+10 dal-i.point.-15 dhal-i.vite-point.+0 fa-i.trois.-25 ha-i.nom-vite.+4
ha-i.vite-trio.-18 hamza-a.point.-20 hha-i.trois.-25 kha-a.nue.-5 qaf-i.nue.-25 qaf-i.trio.-20 sad-a.trois.-15 voy-a.point.+0 voy-a.point.-14
voy-a.vite-trio.-24 waw-i.api-point.-20 zza-a.trois.-15
""".split())
# Une brève presque longue, ou une longue presque brève : dans une manche de 60 secondes, c'est parfois à la longueur seule qu'on répond (« ka » ou « kā »).
REFUSEES |= set("sad-ii.trio.-35 zza-ii.nom.-38 kaf-uu.api.-40 kha-uu.point.-40 nun-u.vite-trois.-16 ya-u.trois.-15 zay-u.api-point.-20 kaf-i.nue.-15".split())
# La voix dit plusieurs choses, séparées par un silence : on garde la dernière syllabe, dont la mélodie redescend.
LISTES = {"trois": 3, "trio": 3, "vite-trois": 3, "vite-trio": 3, "nom": 2, "nom-vite": 2, "nom-etiree": 2}
DUREE = {"brève": 0.18, "longue": 0.42, "tanwin": 0.30}  # la voyelle, et le « n » d'un tanwīn avec elle
LOURDES, GORGE = "صضطظ", "حع"


def sorte(v: str) -> str:
    return "brève" if v in sons.BREVES else "longue" if v in sons.LONGUES else "tanwin"


def couleur(l: str, v: str) -> tuple[float, float]:
    """Les deux premiers formants de la voyelle après cette lettre, relevés dans les mots que la voix dit bien (médianes de 168 syllabes). Le « a », un peu plus ouvert
    que dans un mot (où il est à 545) : seul, il doit s'entendre clairement."""
    if v[0] == "a":
        return (600, 1040) if l in LOURDES + "ق" else (610, 1180) if l in "رو" else (690, 1400) if l in GORGE + "أ" else (620, 1500)
    if v[0] == "i":
        return (320, 1700) if l in LOURDES else (450, 1800) if l == "ع" else (390, 1900) if l in "حخق" else (310, 1960)
    return (370, 850)


def segments(y: np.ndarray) -> list[tuple[int, int]]:
    """Ce que la voix dit d'un seul tenant, entre deux silences de plus de 0,11 s."""
    n = niveau(y)
    p = np.where(n > n.max() - 38)[0]
    return [(max(0, g[0] * 120 - 960), g[-1] * 120 + 1700) for g in np.split(p, np.where(np.diff(p) > 22)[0] + 1) if len(g) > 8 and n[g].max() > n.max() - 16]


def resserrer(z: np.ndarray) -> np.ndarray:
    """Ôte le presque silence que la voix laisse parfois avant la consonne, jusqu'à une seconde : on toucherait la syllabe sans rien entendre. Une consonne soufflée (« f », « h »)
    est faible, mais aiguë : on la cherche sur le son éclairci."""
    clair, plein = (n - np.percentile(n, 98) for n in map(niveau, (np.append(z[0], z[1:] - 0.95 * z[:-1]), z)))
    voyelle = np.where(plein > -10)[0][0]
    entendu = np.where((clair[:voyelle + 1] > -33) | (plein[:voyelle + 1] > -28))[0]
    debut = len(entendu) - 1
    while debut and entendu[debut] - entendu[debut - 1] <= 14:
        debut -= 1
    z = z[max(0, entendu[debut] * 120 - 480):].copy()
    z[:96] *= np.linspace(0, 1, 96)
    return z


def en_trop(sortie: Path, base: list[str], voyelle: float) -> dict[str, list]:
    """Ce que le modèle d'écoute entend après la syllabe, s'il a le droit d'y ajouter une consonne ou une autre syllabe : quoi, et de combien il le préfère. Seulement ce qui
    commence une fois la voyelle partie ([voyelle], en secondes) : avant, c'est la consonne elle-même. « gorge » : les sons qui ressemblent à la fin d'une voyelle."""
    from couper import debut, niveaux
    from juge import CONSONNES, SILENCE, aligner, ecouter, suite, traits

    j, x = sons._juge, ecouter(sortie)
    f = traits(x)
    ll, t0 = j.etats((f - j.voix[0]) / j.voix[1] if j.voix else f), debut(niveaux(x))
    note = aligner(ll, *suite([base]))[0]
    out = {"trop": ["", 0], "gorge": ["", 0]}
    for c in CONSONNES:
        for w in ("a", "i", "u", None):
            etats, facultatifs = suite([base + [c] + ([w] if w else [])])
            total, chemin = aligner(ll, etats, facultatifs)
            ou = "gorge" if c in "3 ? H h w y".split() else "trop"
            if total - note <= max(40, out[ou][1]):
                continue
            ajout = np.where(chemin >= [i for i, e in enumerate(etats) if e < SILENCE and e % 3 == 0][len(base)])[0]
            if len(ajout) and t0 + ajout[0] * 0.01 - voyelle > 0.06:
                out[ou] = [c + ("." + w if w else ""), round(total - note)]
    return out


def creux(y: np.ndarray) -> list[float]:
    """La plus forte remontée du son après un creux, dans la voyelle, en décibels, et où (en ms) : une voyelle seule ne fait que baisser."""
    from scipy.signal import butter, sosfiltfilt

    z = sosfiltfilt(butter(4, [200, 3200], "bandpass", fs=sons.HZ, output="sos"), y.astype(float))
    n = 20 * np.log10(np.sqrt(np.convolve(z * z, np.ones(600) / 600, "same")[::120]) + 1)
    n -= np.percentile(n, 98)
    fort = np.where(n > -10)[0]
    g = max(np.split(fort, np.where(np.diff(fort) > 6)[0] + 1), key=len)
    t = n[g[0]:np.where(n > -20)[0][-1] + 1]
    haut, bas, remontee, ou = -99.0, 99.0, 0.0, 0
    for i, v in enumerate(t):
        haut = max(haut, v)
        if haut - v > 1.5 or bas < 99:
            bas = min(bas, v)
        if bas < 99 and v - bas > remontee:
            remontee, ou = v - bas, i * 5
    return [round(float(remontee), 1), ou]


def frottement(y: np.ndarray) -> list[float]:
    """Avant la voyelle, l'air qui frotte : combien de temps (ms), avec quelle force (dB, face à l'aigu de la voyelle), et où est le bruit (Hz). « dj » : 50 ms et plus vers 4 000 Hz ;
    « g » : un claquement vers 2 000 Hz."""
    from scipy.signal import butter, sosfiltfilt

    def bande(b: list[int]) -> np.ndarray:
        z = sosfiltfilt(butter(4, b, "bandpass", fs=sons.HZ, output="sos"), y.astype(float))
        return 10 * np.log10(np.convolve(z * z, np.ones(240) / 240, "same")[::60] + 1)

    grave, aigu = bande([150, 1000]), bande([2200, 7500])
    fort = np.where(grave > np.percentile(grave, 97) - 8)[0]
    g = max(np.split(fort, np.where(np.diff(fort) > 8)[0] + 1), key=len)
    de = max(0, g[0] - 80)
    s = aigu[de:g[0] + 4] - np.percentile(aigu[g], 80)
    k = len(s) - 1
    while k > 0 and s[k - 1] > -22:
        k -= 1
    w = y[(de + k) * 60:max((de + k) * 60 + 240, (g[0] - 2) * 60)].astype(float)
    p, hz = np.abs(np.fft.rfft(w * np.hanning(len(w)), 4096)) ** 2, np.fft.rfftfreq(4096, 1 / sons.HZ)
    q = (hz > 500) & (hz < 9000)
    return [round((len(s) - k) * 2.5, 1), round(float(s[k:].mean()), 1), round(float((hz[q] * p[q]).sum() / max(p[q].sum(), 1e-9)))]


def rejet(m: dict) -> str | None:
    """Pourquoi cette lecture n'ira jamais dans l'app, même faute de mieux ; None si elle est bonne."""
    if m["fautes"]:
        return "une autre consonne ou une autre voyelle"
    remontee = m["creux"][0] if m["creux"][1] > (160 if m["lettre"] == "ر" else 100) else 0.0  # un « r » roulé fait ses creux au début
    if m["trop"][1] >= 110 or m["gorge"][1] >= 250 and (remontee >= 2.5 or len(m["v"]) == 1 and m["gorge"][0][0] in "?hH"):
        return "une syllabe de trop"
    if remontee >= (4 if len(m["v"]) == 1 else 5):
        return "un creux dans la voyelle"
    if m["lettre"] == "ج" and not (m["frotte"][0] >= 45 and m["frotte"][1] >= 0 and m["frotte"][2] >= 3200):
        return "« g » au lieu de « dj »"
    return None


def mesurer(prise: Path) -> dict | None:
    """Une lecture prête pour l'app, et ce qu'on y entend ; None si la voix n'a pas dit une syllabe."""
    import parselmouth

    nom, recette, vitesse = prise.stem.split(".")
    id_, v = nom.rsplit("-", 1)
    l, son = next(((l, s) for n, l, s in sons.LETTRES if n == id_), ("أ", "?"))
    y = sons.pcm(prise)
    dits = segments(y) if np.abs(y).max() > 300 else []
    if len(dits) != LISTES.get(recette, 1):
        return None
    z = resserrer(y[slice(*dits[-1])])
    z[-720:] *= np.linspace(1, 0, 720)
    n = niveau(z)
    n = n - np.percentile(n, 98)
    fort = np.where(n > -10)[0]
    g = max(np.split(fort, np.where(np.diff(fort) > 4)[0] + 1), key=len)
    a, b = g[0] * 0.005, g[-1] * 0.005 + 0.01
    f = parselmouth.Sound(z / 32768, sons.HZ).to_formant_burg(0.005, 5, 5000, 0.025)
    coeur = [(f.get_value_at_time(1, x), f.get_value_at_time(2, x)) for x in np.linspace(a + 0.3 * (b - a), a + 0.7 * (b - a), 9)]
    depart = float(np.nanmean([f.get_value_at_time(2, a + x) for x in (0.008, 0.015, 0.025)]))
    haut, trois_quarts, fin = melodie(z)
    attente, consonne, _ = attente_consonne_voyelle(z)
    z = sons.finir(z)
    sortie = prise.with_suffix(".fini.webm")
    sons.webm(z, sortie)
    signe = sons.LONGUES[v] if v in sons.LONGUES else sons.BREVES[v[0]] + ("ن" if len(v) == 2 else "")
    q = sons._juge.juger(sortie, lettre(l, v) + signe)
    base = [son] + ([v] if v in sons.BREVES or v in sons.LONGUES else [v[0], "n"])
    return en_trop(sortie, base, a + 0.08) | {"creux": creux(z), "frotte": frottement(z)} | {"prise": prise.stem, "nom": nom, "lettre": l, "v": v, "recette": recette, "vitesse": int(vitesse), "f": str(sortie), "voyelle": b - a, "consonne": float(consonne),
            "extinction": float(np.where(n > -32)[0][-1] * 0.005 - b), "f1": float(np.nanmedian([x[0] for x in coeur])), "f2": float(np.nanmedian([x[1] for x in coeur])), "depart": depart,
            "melodie": [round(haut, 1), round(trois_quarts, 1), round(fin, 1)], "note": q["note"], "nette": q["nette"],
            # « longue » ne compte pas : le juge a appris sur des mots, où une voyelle seule paraît toujours longue. Sa durée est mesurée ici.
            "fautes": [list(map(str, x[:3])) for x in q["fautes"] if x[0] != "longue"]}


def ecart_de_couleur(m: dict) -> float:
    """À quel point la voyelle s'éloigne de la sienne ; plus claire encore qu'elle, elle ne perd rien."""
    f1, f2 = couleur(m["lettre"], m["v"])
    d1, d2 = float(np.log(m["f1"] / f1)), float(np.log(m["f2"] / f2))
    if m["v"][0] == "a":
        return abs(min(d1, 0.0)) / 0.25 + abs(d2) / 0.2 + max(0.0, d1 - 0.35) / 0.25
    return max(0.0, d1) / 0.25 + (max(0.0, -d2) if m["v"][0] == "i" else max(0.0, d2)) / 0.2


def score(m: dict) -> float:
    """Plus il est bas, mieux c'est."""
    haut, trois_quarts, fin = m["melodie"]
    s = 6.0 * len(m["fautes"]) + 3 * max(0.0, 0.9 - m["nette"]) + ecart_de_couleur(m)
    s += 2.5 * abs(float(np.log(m["voyelle"] / DUREE[sorte(m["v"])])))
    # Une brève et une longue de la même lettre ne doivent jamais se confondre.
    s += 10 * max(0.0, m["voyelle"] - 0.24) if m["v"] in sons.BREVES else 10 * max(0.0, 0.33 - m["voyelle"]) if m["v"] in sons.LONGUES else 0.0
    s += 15 * max(0.0, 0.06 - m["extinction"]) + 4 * max(0.0, m["consonne"] - 0.18)
    if m["lettre"] in LOURDES and m["v"][0] == "i":
        # Une lettre lourde s'entend au départ de la voyelle : le « i » part de très bas (deuxième formant vers 1 250 Hz ; 1 850 après une lettre légère).
        s += 5 * max(0.0, float(np.log(m["depart"] / 1400)))
    # Le modèle hésite avec une syllabe de plus : pas assez pour la refuser, mais une autre lecture vaut mieux.
    s += max(0.0, m["trop"][1] - 40) / 60 + max(0.0, m["gorge"][1] - 120) / 150
    return s + 0.12 * max(0.0, fin + 4) + 0.06 * max(0.0, trois_quarts) + 0.15 * max(0.0, haut - 12)


def combien(l: str, v: str) -> int:
    """Combien de lectures différentes d'un même son : l'oreille apprend le son, pas l'enregistrement."""
    return {"brève": 3 if l in sons.PROCHES else 2, "longue": 2 if l in sons.PROCHES else 1, "tanwin": 1}[sorte(v)]


def choisir(lectures: list[dict], n: int) -> list[dict]:
    """Les [n] meilleures, demandées autrement l'une de l'autre ; une deuxième n'est gardée que si elle vaut presque la première."""
    gardees: list[dict] = []
    for m in sorted((x for x in lectures if not rejet(x)), key=score) or sorted(lectures, key=score)[:1]:
        pareille = any(m["recette"] == g["recette"] and abs(m["vitesse"] - g["vitesse"]) < 5 for g in gardees)
        if gardees and (pareille or score(m) > max(score(gardees[0]) + 0.8, 1.5)):
            continue
        gardees.append(m)
        if len(gardees) == n:
            break
    return gardees


def garder() -> int:
    """Écoute chaque lecture, garde les meilleures, et refait la liste des sons de l'app."""
    prises = [f for f in sorted(ESSAIS.glob("*.webm")) if not f.stem.endswith(".fini") and f.stem.split(".")[1] not in ECARTEES and f.stem not in REFUSEES]
    par_nom: dict[str, list[dict]] = defaultdict(list)
    with ProcessPoolExecutor(4, initializer=sons._pret) as ex:
        for m in ex.map(mesurer, prises, chunksize=8):
            if m:
                par_nom[m["nom"]].append(m)
    return ecrire(par_nom)


def ecrire(par_nom: dict[str, list[dict]]) -> int:
    index = {"nom:" + l: [f] for l, f in sons.noms().items()}
    faits, manque = {}, []
    for nom, l, v in [(f"voy-{v}", "", v) for v in (*sons.BREVES, *sons.LONGUES)] + [(f, l, v) for f, l, _, v in utiles()]:
        gardees = [m for m in par_nom[nom] if m["prise"] == CHOISIES[nom]] if nom in CHOISIES else choisir(par_nom[nom], combien(l or "ا", v))
        if not gardees or nom not in CHOISIES and rejet(gardees[0]):
            manque.append(nom)
        cle = ecrit(l, v) if l else (sons.SEULES | sons.LONGUES_SEULES)[v]
        for i, m in enumerate(gardees, 1):
            f = f"{nom}{i if len(gardees) > 1 else ''}"
            shutil.copyfile(m["f"], sons.DOSSIER / f"{f}.webm")
            index.setdefault(cle, []).append(f)
            faits[f] = {"lecture": m["prise"], "voyelle_ms": round(m["voyelle"] * 1000), "score": round(score(m), 2)}
    index |= {autre: index[son] for autre, son in sons.COMME.items()}
    gardes = {f for fichiers in index.values() for f in fichiers}
    for f in sons.DOSSIER.glob("*.webm"):
        if f.stem not in gardes:
            f.unlink()
    sons.INDEX.write_text(json.dumps(index, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    (sons.PRISES / "syllabes.json").write_text(json.dumps(faits, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    print(len(index), "sons,", len(gardes), "fichiers,", sum(f.stat().st_size for f in sons.DOSSIER.glob("*.webm")) // 1024, "Ko ; sans lecture sûre :", " ".join(manque) or "aucun")
    return 1 if manque else 0


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    p.add_argument("--encore", default="", metavar="SYLLABES", help="avec --demander ou --sec : d'autres lectures de ces syllabes")
    p.add_argument("--longues", action="store_true", help="avec --demander ou --sec : seulement les trois voyelles longues dites seules")
    p.add_argument("--garder", action="store_true")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(longues_seules() if a.longues else encore(a.encore) if a.encore else toutes(), a.sec)
    if a.garder:
        return garder()
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
