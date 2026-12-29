#!/usr/bin/env python3
"""Fait dire à la voix de l'app chaque syllabe du cours « Lire l'arabe » (« ba », « bâ », « boun »…), seule et en entier.

Règle de l'utilisateur (29 décembre) : une syllabe est vraiment dite par la voix, jamais un morceau coupé dans un mot, où la voyelle est trop courte pour qu'on
l'entende ; et parfois la voyelle seule (« a », « i », « ou »).

    python3 tools/lire/syllabes.py --sec        ce qui serait demandé, sans rien envoyer
    python3 tools/lire/syllabes.py --demander   chaque syllabe de treize à quinze façons, dans tools/lire/voix/syllabes/ (il faut la clé de la voix, docs/alphabet.md § 6)

Pourquoi tant de façons : demandée telle quelle, une syllabe sort souvent fausse (« مَ » : un bruit ; « بِ » : presque « ba »). La prononciation imposée en alphabet
phonétique (`api`) donne des « i » et des « ou » justes, mais pas les lettres de la gorge ni les lettres lourdes, que la voix dit mieux dans une courte liste (`trois`, `trio`).
"""
import argparse
import base64
import json
import os
import sys
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path[:0] = [str(RACINE / "tools"), str(RACINE / "tools/ecoute"), str(RACINE / "tools/lire")]
import sons  # noqa: E402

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
    n = lettre(l, v) + sons.BREVES[v[0]] + "نْ"  # le tanwin ne se dit pas toujours en fin de phrase ; « boun » écrit avec un noûn, si
    return [("api", n, api + v[0] + "n", (-25, -12)), ("noun", n, None, (-25, -12)), ("noun-point", n + ".", None, (-25, -12)), ("trois", f"{n}، {n}، {n}.", None, (-25, -12))]


def seules() -> list[tuple[str, str, str | None, int]]:
    """La voyelle seule."""
    out = []
    for v, s in (("a", "أَ"), ("i", "إِ"), ("u", "أُ")):
        for nom, texte, api, vitesses in (("api", s, v, (-35, -25, -15, -5)), ("api-point", s + ".", v, (-25, -12)), ("api-hamza", s, "ʔ" + v, (-25, -12)), ("nue", s, None, (-25, -12)), ("trois", f"{s}، {s}، {s}.", None, (-25, -12))):
            out += [(f"voy-{v}.{nom}.{t:+d}", texte, api, t) for t in vitesses]
    return out


def utiles() -> list[tuple[str, str, str, str]]:
    """Les syllabes que les leçons et les fiches font entendre : (fichier, lettre, son, voyelle)."""
    def valeurs(x):
        if isinstance(x, str):
            yield x
        for y in x.values() if isinstance(x, dict) else x if isinstance(x, list) else ():
            yield from valeurs(y)

    dites = {v for f in (sons.ASSETS / "content/lire").glob("*.json") if f.name != "sons.json" for v in valeurs(json.loads(f.read_text(encoding="utf-8")))}
    return [(f"{nom}-{v}", l, son, v) for nom, l, son in sons.LETTRES for v in (*sons.BREVES, *sons.LONGUES, *sons.TANWIN) if ecrit(l, v) in dites]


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


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(toutes(), a.sec)
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
