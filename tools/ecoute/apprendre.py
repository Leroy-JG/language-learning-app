#!/usr/bin/env python3
"""Écoute tous les enregistrements de l'app, note chacun, et remet à jour le modèle d'écoute (environ 10 minutes, 4 cœurs).

    ./gradlew -p core audioManifest
    python3 tools/ecoute/apprendre.py --sortie /tmp/ecoute

Écrit dans le dossier de sortie `notes.json` (pour chaque son : sa note et ses fautes) et `a-refaire.json` (les noms des
sons à redemander, pour `refaire.py`), et remplace `modele-Charon.npz` et `modele-tous.npz`.

Deux modèles : « Charon » (la voix des mots, 22 000 sons) et « tous » (les 26 voix des dialogues, chacune ramenée à la même
moyenne et au même écart). Les notes viennent d'une validation croisée : les sons sont partagés en cinq paquets, et chaque
paquet est jugé par des réseaux qui ne l'ont jamais entendu. Une voix qui se trompe ne peut donc pas s'être « apprise ».
"""
import argparse
import json
import os
import sys
import time
from concurrent.futures import ProcessPoolExecutor
from multiprocessing import get_context
from pathlib import Path

import numpy as np

import juge as J
from couper import HZ, debut, ecouter_lot, niveaux
from prononciation import phones

sys.path.insert(0, str(J.ICI.parent))
import generate_audio as g  # noqa: E402

PLIS = 5
RECHANGE = J.ICI / "voix-de-rechange.json"
CLASSES = {"voyelle": 3, "longue": 2, "consonne": len(J.CONSONNES), "double": 2}


def reseau(a: np.ndarray, y: np.ndarray, sorties: int, tours: int = 7, caches: int = 160, graine: int = 0) -> list[np.ndarray]:
    """Un réseau à une couche cachée, descente « Adam », un cinquième des neurones éteints au hasard à chaque pas."""
    r = np.random.default_rng(graine)
    p = [r.normal(0, 1 / np.sqrt(a.shape[1]), (a.shape[1], caches)).astype(np.float32), np.zeros(caches, np.float32),
         np.zeros((caches, sorties), np.float32), np.zeros(sorties, np.float32)]
    m, v, t = [np.zeros_like(x) for x in p], [np.zeros_like(x) for x in p], 0
    for e in range(tours):
        ordre, pas = r.permutation(len(a)), 2e-3 * 0.6 ** e
        for k in np.array_split(ordre, max(1, len(ordre) // 256)):
            x = a[k]
            s = x @ p[0] + p[1]
            garde = (r.random(s.shape) < 0.8) / 0.8
            h = (np.maximum(s, 0) * garde).astype(np.float32)
            z = h @ p[2] + p[3]
            z = np.exp(z - z.max(1, keepdims=True))
            z /= z.sum(1, keepdims=True)
            z[np.arange(len(k)), y[k]] -= 1
            z /= len(k)
            d = (z @ p[2].T) * (s > 0) * garde
            grad = [x.T @ d + 1e-5 * p[0], d.sum(0), h.T @ z, z.sum(0)]
            t += 1
            for q in range(4):
                m[q] = 0.9 * m[q] + 0.1 * grad[q]
                v[q] = 0.999 * v[q] + 0.001 * grad[q] ** 2
                p[q] -= (pas * (m[q] / (1 - 0.9 ** t)) / (np.sqrt(v[q] / (1 - 0.999 ** t)) + 1e-8)).astype(np.float32)
    return p


def mesurer(fichiers: list[str]) -> list[tuple[np.ndarray, bool]]:
    r = []
    for x in ecouter_lot([Path(f) for f in fichiers]):
        r.append((J.traits(x).astype(np.float16), J.sature(x)))
    return r


def attendu(texte: str) -> list:
    mots = phones(texte)
    while mots and mots[-1] is None:
        mots.pop()
    while mots and mots[0] is None:
        mots.pop(0)
    return mots


_JUGE: J.Juge | None = None


def decouper(travail: tuple[str, list[tuple[np.ndarray, str]]]) -> list:
    """Le découpage de quelques sons par le modèle, et les états traversés (pour réapprendre ses moyennes)."""
    global _JUGE
    modele, sons = travail
    if _JUGE is None or _JUGE.nom != modele:
        _JUGE = J.Juge(modele, None)
        _JUGE.nom = modele
    r = []
    for f, texte in sons:
        f, mots = f.astype(np.float32), attendu(texte)
        if not mots or len(f) < 2 * sum(len(m) for m in mots if m):
            r.append(None)
            continue
        ll = _JUGE.etats(f)
        etats, facultatifs = J.suite(mots)
        _, chemin = J.aligner(ll, etats, facultatifs)
        r.append((J.morceaux(f, ll, mots), np.asarray(etats, np.int16)[chemin]))
    return r


def djim(travail: tuple[str, list[dict]]) -> list[tuple]:
    """Les `ج` dits « g » : le modèle ne les entend pas, le frottement de l'air se mesure (`juge.frottement`)."""
    fichier, morceaux = travail
    return J.durs(J.ecouter(fichier), morceaux)


def reapprendre(nom: Path, f: np.ndarray, etats: np.ndarray, plancher: np.ndarray) -> None:
    """Un tour de plus pour les moyennes et les écarts du modèle, à partir du nouveau découpage."""
    z = dict(np.load(nom))
    nb = int(z["M"])
    mu, var = z["mu"].astype(np.float64), z["var"].astype(np.float64)
    for e in range(J.ETATS):
        x = f[etats == e].astype(np.float64)
        if len(x) < 40 * nb:
            continue
        a, b = e * nb, (e + 1) * nb
        d = -0.5 * (((x[:, None, :] - mu[a:b]) ** 2 / var[a:b]).sum(2) + np.log(var[a:b]).sum(1)) + np.log(np.maximum(z["w"][a:b], 1e-6))
        q = d.argmax(1)
        for k in range(nb):
            y = x[q == k]
            if len(y) >= 15:
                mu[a + k], var[a + k] = y.mean(0), np.maximum(y.var(0), plancher)
                z["w"][a + k] = len(y) / len(x)
    z["mu"], z["var"] = mu.astype(np.float32), var.astype(np.float32)
    np.savez_compressed(nom, **z)


def noter(nom: str, sons: list[dict], dossier: Path, pool: ProcessPoolExecutor, voix: dict | None) -> dict[str, dict]:
    t0 = time.time()
    modele = dossier / f"modele-{nom}.npz"
    np.savez(modele, **{k: v for k, v in np.load(J.ICI / f"modele-{nom}.npz").items() if not k.startswith("voix")})
    if voix:
        for s in sons:
            m, e = voix[s["voix"]]
            s["f"] = ((s["f"].astype(np.float32) - m) / e).astype(np.float16)
    for tour in range(3):
        copie = dossier / f"modele-{nom}-{tour}.npz"
        copie.write_bytes(modele.read_bytes())
        lots = [(str(copie), [(s["f"], s["texte"]) for s in sons[k:k + 60]]) for k in range(0, len(sons), 60)]
        r = [x for l in pool.map(decouper, lots) for x in l]
        copie.unlink()
        if tour < 2:
            ok = [k for k, x in enumerate(r) if x]
            f = np.vstack([sons[k]["f"] for k in ok])
            reapprendre(modele, f, np.concatenate([r[k][1] for k in ok]), 0.02 * f.astype(np.float32).var(0))
        print(f"  {nom} : découpage {tour + 1}/3, {time.time() - t0:.0f} s", flush=True)
    quoi, mesures, qui = [], [], []
    for k, x in enumerate(r):
        if x:
            quoi += x[0][0]
            mesures.append(x[0][1])
            qui += [k] * len(x[0][0])
    x, qui = np.vstack(mesures), np.array(qui)
    moy, ect, nc = x.mean(0), x.std(0) + 1e-6, len(J.CASE)
    contexte = np.zeros((len(x), 2 * nc), np.float32)
    contexte[np.arange(len(x)), [a["avant"] for a in quoi]] = 1
    contexte[np.arange(len(x)), nc + np.array([a["apres"] for a in quoi])] = 1
    base, j = np.hstack([(x - moy) / ect, contexte]).astype(np.float32), J.Juge(modele, None)
    z = dict(np.load(modele))
    z.update(moy=moy.astype(np.float32), ect=ect.astype(np.float32))
    if voix:
        noms = sorted(voix)
        z.update(voix=np.array(noms), voix_moy=np.array([voix[v][0] for v in noms], np.float32), voix_ect=np.array([voix[v][1] for v in noms], np.float32))
    notes = {s["nom"]: {"texte": s["texte"], "voix": s["voix"], "note": -5.0 if s["sature"] else 0.0, "vrai": round(r[k][0][2], 1) if r[k] else -99.0,
                        "fautes": [["saturé", "", "", 0.0]] if s["sature"] else [] if r[k] else [["trop court", "", "", 0.0]]} for k, s in enumerate(sons)}
    rang = {id(a): qui[k] for k, a in enumerate(quoi)}
    for question, ligne, morceaux, juste, classes in j._questions(quoi, base):
        juste, son = np.array(juste), np.array([rang[id(a)] for a in morceaux])
        p = np.zeros((len(ligne), CLASSES[question]), np.float32)
        for pli in range(PLIS):
            ici = (son * 7919) % PLIS == pli
            for n, v in zip(("W1", "b1", "W2", "b2"), reseau(ligne[~ici], juste[~ici], CLASSES[question], graine=pli)):
                j.z[f"{question}_{n}"] = v
            p[ici] = j._reseau(question, ligne[ici])
        for n, v in zip(("W1", "b1", "W2", "b2"), reseau(ligne, juste, CLASSES[question])):
            z[f"{question}_{n}"] = v.astype(np.float16) if n.startswith("W") else v
        print(f"  {nom} : {question}, justesse {100 * (p.argmax(1) == juste).mean():.1f} %, {time.time() - t0:.0f} s", flush=True)
        for k, (a, bon) in enumerate(zip(morceaux, juste)):
            e, pa = notes[sons[son[k]]["nom"]], float(p[k, bon])
            e["note"] += max(np.log(max(pa, 1e-6)), -7.0) * J.POIDS[question]
            if p[k].argmax() != bon:
                e["fautes"].append([question, f"{a['son']} n° {a['rang']}", classes[int(p[k].argmax())], round(pa, 3)])
    avec = [k for k, x in enumerate(r) if x and any(a["son"] == "j" for a in x[0][0])]
    for k, fautes in zip(avec, pool.map(djim, [(sons[k]["fichier"], r[k][0][0]) for k in avec], chunksize=20)):
        e = notes[sons[k]["nom"]]
        e["note"] -= sum(5 * (1 - 100 * f[3] / J.FROTTE) for f in fautes)
        e["fautes"] += [list(f) for f in fautes]
    np.savez_compressed(J.ICI / f"modele-{nom}.npz", **z)
    modele.unlink()
    return notes


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--sortie", type=Path, required=True)
    a = p.parse_args()
    a.sortie.mkdir(parents=True, exist_ok=True)
    manifeste, t0 = json.loads(g.MANIFESTE.read_text(encoding="utf-8")), time.time()
    dite_par = json.loads(RECHANGE.read_text(encoding="utf-8")) if RECHANGE.exists() else {}  # mots dits par une autre voix (`refaire.py`)
    sons = [{"nom": n, "texte": e["text"], "voix": dite_par.get(n, e["voice"]), "fichier": str(f)}
            for e in manifeste if (f := g.fichier(e)) and (n := Path(e["file"]).stem)]
    os.environ.update(OPENBLAS_NUM_THREADS="1", OMP_NUM_THREADS="1")
    with ProcessPoolExecutor(os.cpu_count() or 4, mp_context=get_context("spawn")) as pool:  # un fil de calcul chacun
        lots = [[s["fichier"] for s in sons[k:k + 40]] for k in range(0, len(sons), 40)]
        for s, (f, sat) in zip(sons, (x for l in pool.map(mesurer, lots) for x in l)):
            s["f"], s["sature"] = f, sat
        print(f"{len(sons)} sons écoutés, {time.time() - t0:.0f} s", flush=True)
        voix = {}
        for v in sorted({s["voix"] for s in sons}):
            f = np.vstack([s["f"] for s in sons if s["voix"] == v]).astype(np.float32)
            f = f[f[:, 0] > np.percentile(f[:, 0], 30)]
            voix[v] = (f.mean(0), f.std(0) + 1e-6)
        mots = [s for s in sons if s["voix"].endswith("Charon")]
        notes = noter("Charon", [dict(s) for s in mots], a.sortie, pool, None)
        autres = [s for s in sons if not s["voix"].endswith("Charon")]
        n2 = noter("tous", autres + [dict(s) for s in mots[::6]], a.sortie, pool, voix)
        notes.update({s["nom"]: n2[s["nom"]] for s in autres})
    refaire = sorted((n for n, e in notes.items() if J.a_refaire(e)), key=lambda n: notes[n]["note"])
    (a.sortie / "notes.json").write_text(json.dumps(notes, ensure_ascii=False) + "\n", encoding="utf-8")
    (a.sortie / "a-refaire.json").write_text(json.dumps(refaire, indent=0) + "\n", encoding="utf-8")
    print(f"{len(notes)} sons notés, {len(refaire)} à refaire, {time.time() - t0:.0f} s")
    return 0


if __name__ == "__main__":
    sys.exit(main())
