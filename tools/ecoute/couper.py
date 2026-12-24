#!/usr/bin/env python3
"""Coupe le blanc au début des enregistrements : le mot doit s'entendre dès qu'on le touche.

    python3 tools/ecoute/couper.py             compte les fichiers concernés
    python3 tools/ecoute/couper.py --ecrire    les coupe

`generate_audio.py` coupe déjà ce blanc à l'enregistrement ; cet outil sert pour les sons plus anciens.

La voix de Google commence souvent par un souffle très faible (33 dB sous la voix) qui s'éteint en 0,3 à 1 seconde avant
le mot : le filtre de `generate_audio.py` ne le voit pas comme un silence. On coupe au creux, juste avant que le son ne
remonte, avec 30 ms de marge : l'attaque du mot (un h, un f, le voisement d'un b) reste entière. Les paquets Opus sont
recopiés tels quels, sans nouvelle compression.
"""
import argparse
import os
import subprocess
import sys
import tempfile
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np

AUDIOS = Path(__file__).resolve().parents[2] / "app/src/main/assets/audio"
HZ = 16000
MINIMUM = 0.12  # en dessous, le blanc ne se remarque pas
MARGE = 0.03


def ecouter(son: Path | str) -> np.ndarray:
    """Le son décodé, 16 000 mesures par seconde."""
    brut = subprocess.run(["ffmpeg", "-v", "error", "-nostdin", "-i", str(son), "-ac", "1", "-ar", str(HZ), "-f", "s16le", "-"],
                          capture_output=True, check=True).stdout
    return np.frombuffer(brut, np.int16).astype(np.float32)


def niveaux(x: np.ndarray, hz: int = HZ) -> np.ndarray:
    """Force du son toutes les 10 ms, en décibels (sans les graves, qui ne sont pas de la voix)."""
    pas = hz // 100
    if len(x) < 2 * pas:
        return np.zeros(0)
    y = np.append(x[0], x[1:] - 0.95 * x[:-1])
    n = len(y) // pas
    p = (y[:n * pas].reshape(n, pas) ** 2).mean(1)
    p = np.convolve(np.pad(p, 1, "edge"), np.ones(3) / 3, "valid")
    return 10 * np.log10(p + 1e-3)


def debut(e: np.ndarray) -> float:
    """Combien de secondes couper au début (0 : rien)."""
    if len(e) < 20:
        return 0.0
    fort = np.where(e > e.max() - 28)[0]
    if len(fort) == 0 or fort[0] < 5:
        return 0.0
    avant = e[:fort[0]]
    creux = np.where(avant <= avant.min() + 4)[0][-1]
    s = creux / 100 - MARGE
    return round(s, 2) if s >= MINIMUM else 0.0


def couper(son: Path, s: float, sortie: Path) -> None:
    # `-ss` après `-i` : placé avant, il recule jusqu'au début du bloc et ne coupe parfois presque rien (318 sons sur 7 697).
    subprocess.run(["ffmpeg", "-v", "error", "-nostdin", "-y", "-i", str(son), "-ss", f"{s:.2f}", "-map", "0:a", "-c", "copy",
                    "-avoid_negative_ts", "make_zero", "-f", "webm", str(sortie)], check=True)


def ecouter_lot(sons: list[Path]) -> list[np.ndarray]:
    """Plusieurs sons décodés par une seule commande : quatre fois plus rapide qu'un par un."""
    with tempfile.TemporaryDirectory() as d:
        cmd = ["ffmpeg", "-v", "error", "-nostdin", "-y"]
        for f in sons:
            cmd += ["-i", str(f)]
        for k in range(len(sons)):
            cmd += ["-map", f"{k}:a", "-ac", "1", "-ar", str(HZ), "-f", "s16le", f"{d}/{k}.raw"]
        subprocess.run(cmd, check=True, capture_output=True)
        return [np.fromfile(f"{d}/{k}.raw", np.int16).astype(np.float32) for k in range(len(sons))]


def lot(travail: tuple[list[Path], bool]) -> list[tuple[str, float]]:
    sons, ecrire = travail
    r = []
    for son, x in zip(sons, ecouter_lot(sons)):
        s = debut(niveaux(x))
        if s and ecrire:
            essai = son.with_suffix(".part")
            couper(son, s, essai)
            essai.replace(son)
        r.append((son.name, s))
    return r


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--ecrire", action="store_true")
    a = p.parse_args()
    sons = sorted(AUDIOS.glob("*.webm"))
    with ProcessPoolExecutor(os.cpu_count() or 4) as pool:
        r = [x for l in pool.map(lot, [(sons[k:k + 40], a.ecrire) for k in range(0, len(sons), 40)]) for x in l if x[1]]
    print(f"{len(sons)} sons, {len(r)} avec un blanc au début (en tout {sum(s for _, s in r):.0f} s)" + (", coupés." if a.ecrire else "."))
    return 0


if __name__ == "__main__":
    sys.exit(main())
