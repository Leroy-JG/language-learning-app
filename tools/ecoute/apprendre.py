#!/usr/bin/env python3
"""Apprend le modèle d'écoute sur les enregistrements de l'app : `modele-<voix>.npz` (environ 8 minutes, 4 cœurs).

    ./gradlew -p core audioManifest && python3 tools/ecoute/apprendre.py Charon
"""
import json
import sys
import time

import numpy as np

import juge as J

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
            g = [x.T @ d + 1e-5 * p[0], d.sum(0), h.T @ z, z.sum(0)]
            t += 1
            for q in range(4):
                m[q] = 0.9 * m[q] + 0.1 * g[q]
                v[q] = 0.999 * v[q] + 0.001 * g[q] ** 2
                p[q] -= (pas * (m[q] / (1 - 0.9 ** t)) / (np.sqrt(v[q] / (1 - 0.999 ** t)) + 1e-8)).astype(np.float32)
    return p
