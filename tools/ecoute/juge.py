#!/usr/bin/env python3
"""Juge la prononciation d'un enregistrement : dit, son par son, si la voix prononce bien le texte vocalisé.

Principe (24 décembre) : le texte vocalisé donne la suite de sons attendue (`prononciation.py`) ; un modèle acoustique,
appris sur les enregistrements de l'app, découpe le son en consonnes et voyelles ; quatre petits réseaux écoutent alors
chaque morceau sans connaître le texte et répondent : quelle voyelle (a, i, u) ? quelle consonne ? doublée ou simple ?
longue ou brève ? Une réponse contraire au texte, donnée avec assurance, est une faute de la voix (« walidta » pour وُلِدْتَ).
Justesse mesurée sur des mots jamais vus pendant l'apprentissage : voyelle 99 %, doublement 99 %, consonne 96 %, longueur 94 %.

Le modèle ne connaît que les sons de l'arabe littéraire : un `ج` dit « g », à l'égyptienne (« gamaʿa »), il l'entendait comme un `ج` (30 décembre, trouvé par
l'utilisateur). Le frottement de l'air se mesure donc à part (`frottement`) : un « dj » frotte 30 millièmes de seconde et plus, un « g » s'ouvre d'un coup.
"""
import ctypes
import subprocess
from pathlib import Path

import numpy as np

from couper import debut, ecouter, niveaux
from prononciation import nuance, phones

ICI = Path(__file__).resolve().parent
HZ, FENETRE, PAS, POINTS = 16000, 400, 160, 512
CONSONNES = "? b t th j H x d dh r z s sh S D T Z 3 gh f q k l m n h w y".split()
VOYELLES = ["a", "i", "u", "aa", "ii", "uu"]
SONS = CONSONNES + VOYELLES + [v + "+" for v in VOYELLES]
RANG = {p: i for i, p in enumerate(SONS)}
CASE = {c: i for i, c in enumerate(["#"] + CONSONNES + VOYELLES)}
ETATS = 3 * len(SONS) + 2
SILENCE, PAUSE = ETATS - 2, ETATS - 1


def _filtres(nb: int = 26, bas: int = 80, haut: int = 7600) -> np.ndarray:
    mel = lambda f: 2595 * np.log10(1 + f / 700)
    hz = lambda m: 700 * (10 ** (m / 2595) - 1)
    b = np.floor((POINTS + 1) * hz(np.linspace(mel(bas), mel(haut), nb + 2)) / HZ).astype(int)
    f = np.zeros((nb, POINTS // 2 + 1))
    for i in range(nb):
        a, c, d = b[i], b[i + 1], b[i + 2]
        f[i, a:c] = (np.arange(a, c) - a) / max(1, c - a)
        f[i, c:d] = (d - np.arange(c, d)) / max(1, d - c)
    return f


_BANC = _filtres()
_COS = np.sqrt(2 / 26) * np.cos(np.pi * np.outer(np.arange(13), np.arange(26) + 0.5) / 26)
_HAMMING = np.hamming(FENETRE)


def _pente(c: np.ndarray, k: int = 2) -> np.ndarray:
    p = np.pad(c, ((k, k), (0, 0)), "edge")
    return sum(i * (p[k + i:len(p) - k + i] - p[k - i:len(p) - k - i]) for i in range(1, k + 1)) / (2 * sum(i * i for i in range(1, k + 1)))


def sature(x: np.ndarray) -> bool:
    """Vrai quand le son est écrêté : la voix de Google rend parfois un mot beaucoup trop fort, qui grésille."""
    return len(x) > 0 and float((np.abs(x) > 32700).mean()) > 0.002


def traits(x: np.ndarray) -> np.ndarray:
    """39 mesures (MFCC et leurs pentes) toutes les 10 ms."""
    x = x[int(debut(niveaux(x)) * HZ):] / 32768  # sans le blanc du début, qui fausserait le découpage
    if len(x) < FENETRE:
        x = np.pad(x, (0, FENETRE - len(x)))
    y = np.append(x[0], x[1:] - 0.97 * x[:-1])
    trames = np.lib.stride_tricks.sliding_window_view(y, FENETRE)[::PAS][:1 + (len(y) - FENETRE) // PAS] * _HAMMING
    c = np.log(np.abs(np.fft.rfft(trames, POINTS)) ** 2 / POINTS @ _BANC.T + 1e-8) @ _COS.T
    d = _pente(c)
    return np.hstack([c, d, _pente(d)]).astype(np.float32)


def suite(mots: list) -> tuple[list[int], list[int]]:
    """Les états du modèle pour une phrase, et ceux qu'on peut sauter (silences, milieu d'un son très court)."""
    plat = nuance([s for m in mots if m for s in m])
    etats, facultatifs, k = [SILENCE], [1], 0
    for w, m in enumerate(mots):
        if m is None:
            etats.append(PAUSE)
            facultatifs.append(1)
            continue
        for _ in m:
            b = 3 * RANG[plat[k]]
            etats += [b, b + 1, b + 2]
            facultatifs += [0, 1, 0]
            k += 1
        if w < len(mots) - 1 and mots[w + 1] is not None:
            etats.append(PAUSE)
            facultatifs.append(1)
    return etats + [SILENCE], facultatifs + [1]


def _bibliotheque() -> ctypes.CDLL:
    lib = ICI / "viterbi.so"
    if not lib.exists() or lib.stat().st_mtime < (ICI / "viterbi.c").stat().st_mtime:
        subprocess.run(["gcc", "-O3", "-march=native", "-ffast-math", "-fopenmp", "-shared", "-fPIC", "-o", str(lib), str(ICI / "viterbi.c")], check=True)
    return ctypes.CDLL(str(lib))


_LIB = None


def aligner(ll: np.ndarray, etats: list[int], facultatifs: list[int]) -> tuple[float, np.ndarray]:
    global _LIB
    _LIB = _LIB or _bibliotheque()
    ll = np.ascontiguousarray(ll, np.float32)
    seq, opt = np.asarray(etats, np.int32), np.asarray(facultatifs, np.uint8)
    foff, voff = np.array([0, len(ll)], np.int64), np.array([0, len(seq)], np.int64)
    note, chemin, qui = np.empty(1, np.float32), np.empty(len(ll), np.int32), np.zeros(1, np.int32)
    p = lambda a, t: a.ctypes.data_as(ctypes.POINTER(t))
    _LIB.lot(p(ll, ctypes.c_float), ll.shape[1], p(foff, ctypes.c_long), p(seq, ctypes.c_int), p(opt, ctypes.c_ubyte), p(voff, ctypes.c_long),
             p(qui, ctypes.c_int), ctypes.c_long(1), p(note, ctypes.c_float), p(chemin, ctypes.c_int), p(foff, ctypes.c_long))
    return float(note[0]), chemin


def morceaux(f: np.ndarray, ll: np.ndarray, mots: list) -> tuple[list[dict], np.ndarray, float]:
    """Découpe le son et décrit chaque consonne et chaque voyelle (mesures dans le morceau et juste autour)."""
    etats, facultatifs = suite(mots)
    _, chemin = aligner(ll, etats, facultatifs)
    plat = [s for m in mots if m for s in m]
    debuts = [n for n, s in enumerate(etats) if s < SILENCE and s % 3 == 0]
    compte = np.bincount(chemin, minlength=len(etats))
    dit = max(1, sum(compte[n] + compte[n + 1] + compte[n + 2] for n in debuts))
    fort, long_ = f[:, 0].max(), len(f)
    sortie, mesures, q = [], [], 0
    while q < len(plat):
        s = plat[q]
        double = s not in VOYELLES and q + 1 < len(plat) and plat[q + 1] == s
        pas = 2 if double else 1
        t = np.where((chemin >= debuts[q]) & (chemin <= debuts[q + pas - 1] + 2))[0]
        if len(t):
            d, g = t[0], t[-1]
            dedans = [int(round(d + (g - d) * r)) for r in (0, 0.25, 0.5, 0.75, 1)]
            autour = [max(0, d - 3), max(0, d - 1), min(long_ - 1, g + 1), min(long_ - 1, g + 3)]
            avant = CASE[plat[q - 1]] if q else 0
            apres = CASE[plat[q + pas]] if q + pas < len(plat) else 0
            mesures.append(np.concatenate([f[dedans][:, :26].ravel(), f[autour][:, :13].ravel(),
                                           [np.log(g - d + 1.0), np.log(dit / len(plat)), float(q + pas >= len(plat)), fort / 20]]))
            sortie.append({"rang": q, "son": s, "double": double, "avant": avant, "apres": apres, "trames": (int(d), int(g))})
        q += pas
    vrai = float(np.mean([ll[t, etats[chemin[t]]] for t in range(long_)]))
    return sortie, np.array(mesures, np.float32), vrai


FROTTE = 30  # ms : en dessous, un `ج` s'entend « g »


def frottement(x: np.ndarray, de: float, a: float, marge: int = 6) -> int:
    """Combien de temps l'air frotte (en ms) entre deux instants du son (en secondes) : l'aigu (3 300 à 7 400 Hz) y domine les formants d'une voyelle (450 à 2 600 Hz ; plus bas,
    c'est la voix qui continue pendant la consonne), à [marge] décibels près."""
    t = np.lib.stride_tricks.sliding_window_view(np.pad(x / 32768, 96), 192)[::80] * np.hanning(192)
    p, hz = np.abs(np.fft.rfft(t, 512)) ** 2, np.fft.rfftfreq(512, 1 / HZ)
    aigu, formants = (10 * np.log10(p[:, (hz > b) & (hz < h)].sum(1) + 1e-9) for b, h in ((3300, 7400), (450, 2600)))
    i, j = max(0, int(de * 200) - 4), min(len(t), int(a * 200) + 6)
    if j <= i:
        return 0
    fond, haut = np.percentile(aigu[max(0, i - 60):j + 60], 3), aigu[max(0, i - 40):j + 40].max()
    n = best = 0
    for ok in (aigu[i:j] - formants[i:j] > -marge) & (aigu[i:j] > fond + 9) & (aigu[i:j] > haut - 30):
        n = n + 1 if ok else 0
        best = max(best, n)
    return best * 5


def durs(x: np.ndarray, m: list[dict], strict: bool = False) -> list[tuple[str, str, str, float]]:
    """Les `ج` dits « g » dans un son découpé par `morceaux`. [strict], pour choisir une nouvelle prise : il faut aussi un frottement net (devant une consonne, `اِجْلِسْ`, la voix
    s'ouvre parfois d'un coup, avec un peu de souffle)."""
    t0, dits = debut(niveaux(x)), []
    for a in (a for a in m if a["son"] == "j"):
        ici = t0 + a["trames"][0] / 100, t0 + a["trames"][1] / 100 + 0.025
        ms = frottement(x, *ici)
        dits.append((a["rang"], min(ms, 2 * frottement(x, *ici, marge=3)) if strict else ms))
    return [("djim", f"j n° {r}", "g", ms / 100) for r, ms in dits if ms < FROTTE]


def _un(n: int, k: int) -> np.ndarray:
    v = np.zeros(n, np.float32)
    v[k] = 1
    return v


# Ce que pèse chaque sorte de faute dans la note : une voyelle fausse change le mot, une longueur s'entend moins.
POIDS = {"voyelle": 1.0, "consonne": 0.6, "double": 0.8, "longue": 0.4}


def a_refaire(note: dict) -> bool:
    """Une faute donnée avec assurance suffit ; les hésitations du juge (consonnes voisines, longueur) ne comptent pas."""
    seuils = {"voyelle": 0.15, "consonne": 0.02, "double": 0.1, "longue": 0.05 if " " not in note.get("texte", "") else 0.005}
    return any(f[3] < seuils.get(f[0], 1.0) for f in note["fautes"])


class Juge:
    """`modele-<voix>.npz` (une voix) ou `modele-tous.npz` (toutes, chacune ramenée à la même moyenne et au même écart)."""

    def __init__(self, modele: Path | str, voix: str | None = None) -> None:
        z = np.load(modele)
        self.voix = None
        if voix is not None and "voix" in z.files:
            n = list(z["voix"]).index(voix)
            self.voix = (z["voix_moy"][n], z["voix_ect"][n])
        self.nom = ""
        self.z = {k: z[k].astype(np.float32) if z[k].dtype.kind == "f" else z[k] for k in z.files if not k.startswith("voix")}
        mu, var, w = (z[k].astype(np.float64) for k in ("mu", "var", "w"))
        self.nb = int(z["M"])
        self.mu, self.inv = mu.astype(np.float32), (1 / var).astype(np.float32)
        self.cte = (np.log(np.maximum(w, 1e-6)) - 0.5 * (np.log(2 * np.pi * var).sum(1) + (mu * mu / var).sum(1))).astype(np.float32)

    def etats(self, f: np.ndarray) -> np.ndarray:
        g = (f * f) @ (-0.5 * self.inv).T + f @ (self.mu * self.inv).T + self.cte
        g = g.reshape(len(f), ETATS, self.nb)
        m = g.max(2)
        return (m + np.log(np.exp(g - m[:, :, None]).sum(2))).astype(np.float32)

    def _reseau(self, nom: str, x: np.ndarray) -> np.ndarray:
        s = np.maximum(x @ self.z[nom + "_W1"] + self.z[nom + "_b1"], 0) @ self.z[nom + "_W2"] + self.z[nom + "_b2"]
        s = np.exp(s - s.max(1, keepdims=True))
        return s / s.sum(1, keepdims=True)

    def juger(self, son: Path | str, texte: str, strict: bool = False) -> dict:
        """note (0 = parfait, plus c'est bas, plus c'est mauvais), fautes, vraisemblance moyenne, et la consonne la moins sûre (de 0 à 1)."""
        x = ecouter(son)
        f = traits(x)
        if self.voix:
            f = (f - self.voix[0]) / self.voix[1]
        ll = self.etats(f)
        mots = phones(texte)
        while mots and mots[-1] is None:
            mots.pop()
        while mots and mots[0] is None:
            mots.pop(0)
        if not mots or len(f) < 2 * sum(len(m) for m in mots if m):
            return {"note": -99.0, "fautes": [("trop court", "", "", 0.0)], "vrai": -99.0, "nette": 0.0}
        m, mesures, vrai = morceaux(f, ll, mots)
        nc = len(CASE)
        base = np.hstack([(mesures - self.z["moy"]) / self.z["ect"], np.array([np.concatenate([_un(nc, a["avant"]), _un(nc, a["apres"])]) for a in m])])
        fautes, note = ([("saturé", "", "", 0.0)], -5.0) if sature(x) else ([], 0.0)
        for faute in durs(x, m, strict):
            fautes.append(faute)
            note -= 5 * (1 - 100 * faute[3] / FROTTE)
        nette = 1.0
        for nom, ligne, quoi, attendu, classes in self._questions(m, base):
            p = self._reseau(nom, ligne)
            for k, (a, att) in enumerate(zip(quoi, attendu)):
                pa = float(p[k, att])
                note += max(np.log(max(pa, 1e-6)), -7.0) * POIDS[nom]
                nette = min(nette, pa) if nom == "consonne" else nette
                if p[k].argmax() != att:
                    fautes.append((nom, f"{a['son']} n° {a['rang']}", classes[int(p[k].argmax())], round(pa, 3)))
        return {"note": round(float(note), 2), "fautes": fautes, "vrai": round(vrai, 2), "nette": round(nette, 2)}

    def _questions(self, m: list[dict], base: np.ndarray):
        v = [k for k, a in enumerate(m) if a["son"] in VOYELLES]
        c = [k for k, a in enumerate(m) if a["son"] not in VOYELLES]
        if v:
            q = np.array([VOYELLES.index(m[k]["son"]) % 3 for k in v])
            yield "voyelle", base[v], [m[k] for k in v], q, ["a", "i", "u"]
            yield "longue", np.hstack([base[v], np.eye(3, dtype=np.float32)[q]]), [m[k] for k in v], [int(len(m[k]["son"]) == 2) for k in v], ["brève", "longue"]
        if c:
            yield "consonne", base[c], [m[k] for k in c], [CONSONNES.index(m[k]["son"]) for k in c], CONSONNES
            yield "double", np.hstack([base[c], np.eye(len(CASE), dtype=np.float32)[[CASE[m[k]["son"]] for k in c]]]), [m[k] for k in c], [int(m[k]["double"]) for k in c], ["simple", "double"]
