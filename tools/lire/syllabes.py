#!/usr/bin/env python3
"""Fait dire à la voix de l'app chaque syllabe du cours « Lire l'arabe » (« ba », « bâ », « boun »…), seule et en entier.

Règle de l'utilisateur (29 décembre) : une syllabe est vraiment dite par la voix, jamais un morceau coupé dans un mot, où la voyelle est trop courte pour qu'on
l'entende.

    python3 tools/lire/syllabes.py --essai --sec     l'essai des façons de demander, sur quelques lettres : ce qui serait demandé
    python3 tools/lire/syllabes.py --essai           les demande, dans tools/lire/voix/syllabes/ (il faut la clé de la voix, docs/alphabet.md § 6)
"""
import argparse
import base64
import json
import os
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path[:0] = [str(RACINE / "tools"), str(RACINE / "tools/ecoute"), str(RACINE / "tools/lire")]
import sons  # noqa: E402

ESSAIS = sons.PRISES / "syllabes"
API = {"b": "b", "t": "t", "th": "θ", "j": "dʒ", "H": "ħ", "x": "x", "d": "d", "dh": "ð", "r": "r", "z": "z", "s": "s", "sh": "ʃ", "S": "sˤ", "D": "dˤ", "T": "tˤ", "Z": "ðˤ",
       "3": "ʕ", "gh": "ɣ", "f": "f", "q": "q", "k": "k", "l": "l", "m": "m", "n": "n", "h": "h", "w": "w", "y": "j", "?": "ʔ"}
SUPPORT = {"a": "أْ", "i": "ئْ", "u": "ؤْ"}  # la hamza qui ferme la syllabe, écrite selon la voyelle d'avant


def lettre(l: str, v: str) -> str:
    return "إ" if l == "أ" and v[0] == "i" else l


def ecrit(l: str, v: str) -> str:
    """La syllabe telle que le cours l'écrit : « بَ », « بَا », « بٌ »."""
    if v in sons.BREVES:
        return lettre(l, v) + sons.BREVES[v]
    if v in sons.LONGUES:
        return "آ" if l == "أ" and v == "aa" else lettre(l, v) + sons.LONGUES[v]
    return ("ء" if l == "أ" else l) + sons.TANWIN[v] + ("ا" if v == "an" and l != "أ" else "")


def recettes(l: str, son: str, v: str) -> dict[str, tuple[str, str | None]]:
    """Les façons de demander une syllabe : (texte, prononciation imposée en alphabet phonétique)."""
    s, api = ecrit(l, v), API[son]
    if v in sons.BREVES:
        trio = "، ".join(ecrit(l, w) for w in "aiu") + "."
        r = {"nue": (s, None), "point": (s + ".", None), "cri": (s + "!", None), "fermee": (s + SUPPORT[v], None), "souffle": (s + "هْ", None),
             "trois": (f"{s}، {s}، {s}.", None), "api": (s, api + v), "api-fermee": (s, api + v + "ʔ")}
        return r | ({"trio": (trio, None)} if v == "a" else {})
    if v in sons.LONGUES:
        return {"nue": (s, None), "point": (s + ".", None), "api": (s, api + v[0] + "ː")}
    return {"nue": (s, None), "noun": (lettre(l, v) + sons.BREVES[v[0]] + "نْ", None), "noun-point": (lettre(l, v) + sons.BREVES[v[0]] + "نْ.", None)}


def essai() -> list[tuple[str, str, str | None, int]]:
    """(fichier, texte, prononciation, vitesse) : huit lettres pour les brèves, quatre pour les longues et les tanwins."""
    out = []
    for nom, l, son in sons.LETTRES:
        for v in "aiu" if l in "بدسكعهضم" else "":
            out += [(f"{nom}-{v}.{r}.{t:+d}", x, api, t) for r, (x, api) in recettes(l, son, v).items() for t in (-30, -15, 0)]
        for v in ("aa", "ii", "uu") if l in "بدسك" else ():
            out += [(f"{nom}-{v}.{r}.{t:+d}", x, api, t) for r, (x, api) in recettes(l, son, v).items() for t in (-45, -30, -15)]
        for v in ("un", "an", "in") if l in "بدسك" else ():
            out += [(f"{nom}-{v}.{r}.{t:+d}", x, api, t) for r, (x, api) in recettes(l, son, v).items() for t in (-30, -15, 0)]
    return out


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
            entree["customPronunciations"] = {"pronunciations": [{"phrase": texte, "phoneticEncoding": "PHONETIC_ENCODING_IPA", "pronunciation": api}]}
        corps = {"input": entree, "voice": {"languageCode": "ar-XA", "name": voix},
                 "audioConfig": {"audioEncoding": "LINEAR16", "sampleRateHertz": sons.HZ, "speakingRate": round(1 + lenteur / 100, 3)}}
        for essai_ in range(6):
            compteur.reserver(len(texte))  # chaque demande compte, même refusée
            r = session.post(URL, json=corps, timeout=60, headers={"X-Goog-Api-Key": cle, "User-Agent": "audio-tool"})
            if r.status_code == 200:
                y = np.frombuffer(base64.b64decode(r.json()["audioContent"])[44:], np.int16).astype(np.float64)
                sons.webm(y, ESSAIS / f"{nom}.webm", "64k")  # tel que la voix le dit, silences compris
                return None
            if r.status_code not in (429, 500, 502, 503, 504):
                return f"{nom} « {texte} » {api or ''} : {r.status_code} {r.text[:200]}"
            import time
            time.sleep(4 * (essai_ + 1))
        return f"{nom} : trop d'échecs"

    with ThreadPoolExecutor(6) as pool:
        rates = [r for r in pool.map(une, a_faire) if r]
    (ESSAIS / "refus.json").write_text(json.dumps(rates, ensure_ascii=False, indent=0), encoding="utf-8")
    print(len(a_faire) - len(rates), "enregistrées ;", len(rates), "refusées", *rates[:5], sep="\n  " if rates else " ")
    return 1 if rates else 0


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--essai", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    a = p.parse_args()
    if a.essai:
        return demander(essai(), a.sec)
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
