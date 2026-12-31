"""Fabrique les bruitages de l'app (res/raw/sfx_*.wav) : « le bois et la plume », choix de l'utilisateur du 23 décembre.

Des petits coups de bois et un trait de plume sur le papier, calculés de bout en bout : aucun instrument de musique, aucun
enregistrement, aucune licence tierce.

    python3 tools/make_sounds.py [app/src/main/res/raw]

Le hasard est fixé : l'outil redonne toujours exactement les mêmes sons.
"""
import sys
import wave
from math import cos, pi, sin
from pathlib import Path

import numpy as np

RATE = 44100
hasard = np.random.default_rng(7)


def silence(duree):
    return np.zeros(int(RATE * duree))


def filtre(x, frequence, largeur, genre):
    """Un filtre du second ordre : passe-bande (« bande ») ou passe-bas (« bas »)."""
    w = 2 * pi * frequence / RATE
    al, c = sin(w) / (2 * largeur), cos(w)
    b = (al, 0, -al) if genre == "bande" else ((1 - c) / 2, 1 - c, (1 - c) / 2)
    a0, a1, a2 = 1 + al, -2 * c / (1 + al), (1 - al) / (1 + al)
    b0, b1, b2 = (k / a0 for k in b)
    y = np.zeros_like(x)
    x1 = x2 = y1 = y2 = 0.0
    for n in range(len(x)):
        v = b0 * x[n] + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2, x1 = x1, x[n]
        y2, y1 = y1, v
        y[n] = v
    return y


def bois(hauteur, duree, chaud=1.0, choc=0.35):
    """Un coup sur une lame de bois : quelques vibrations qui s'éteignent vite, et le petit choc du début."""
    t = np.arange(int(RATE * duree)) / RATE
    s = np.zeros_like(t)
    for rang, force, tenue in ((1, 1.0, 0.085 * chaud), (2.76, 0.30, 0.030 * chaud), (3.98, 0.22, 0.020), (5.4, 0.12, 0.012), (9.8, 0.05, 0.006)):
        s += force * np.sin(2 * np.pi * hauteur * rang * t + hasard.uniform(0, 0.4)) * np.exp(-t / tenue)
    c = filtre(hasard.normal(size=len(t)) * np.exp(-t / 0.0022), min(3200, hauteur * 4), 0.8, "bande")
    s = s / np.max(np.abs(s)) + choc * c / (np.max(np.abs(c)) + 1e-9)
    s[:44] *= np.linspace(0, 1, 44)
    return s


def plume(duree, debut, fin):
    """Un trait de plume : un souffle dont la hauteur glisse de [debut] à [fin], avec le grain du papier."""
    n, bloc = int(RATE * duree), 512
    souffle, y, fenetre = hasard.normal(size=n), np.zeros(n), np.hanning(2 * bloc)
    q = np.maximum(np.fft.rfftfreq(2 * bloc, 1 / RATE), 20)
    for i in range(0, n - 2 * bloc, bloc):
        f = debut * (fin / debut) ** (i / n)
        bande = np.exp(-0.5 * (np.log(q / f) / 0.42) ** 2)
        y[i:i + 2 * bloc] += np.fft.irfft(np.fft.rfft(souffle[i:i + 2 * bloc] * fenetre) * bande)
    grain = np.convolve(np.repeat(hasard.uniform(0.5, 1, n // 160 + 2), 160)[:n], np.ones(90) / 90, "same")
    u = np.linspace(0, 1, n)
    y = y * grain * np.minimum(1, u / 0.12) * np.minimum(1, (1 - u) / 0.45) ** 1.4
    return y / np.max(np.abs(y))


def pose(piste, son, depart, force=1.0):
    """Ajoute [son] à la piste ; il s'éteint en douceur : coupé net, il ferait un petit clic."""
    son = son.copy()
    k = min(int(RATE * 0.09), len(son) // 2)
    son[-k:] *= np.cos(np.linspace(0, np.pi / 2, k)) ** 2
    i = int(RATE * depart)
    n = min(len(son), len(piste) - i)
    piste[i:i + n] += force * son[:n]


def ecrire(chemin, s, sommet, fondu=0.03):
    """Ajoute les échos d'une petite pièce, règle la force ([sommet]) et enregistre."""
    n = int(RATE * 0.16)
    echos = filtre(np.random.default_rng(3).normal(size=n) * np.exp(-np.arange(n) / (n / 5)), 3500, 0.7, "bas")
    echos[:int(RATE * 0.004)] = 0
    s = s + 0.10 * np.convolve(s, echos / np.sqrt(np.sum(echos ** 2)))[:len(s)]
    s = s - np.mean(s)
    s = s / np.max(np.abs(s)) * sommet
    k = int(RATE * fondu)
    s[-k:] *= np.linspace(1, 0, k)
    with wave.open(str(chemin), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes((np.clip(s, -1, 1) * 32767).astype("<i2").tobytes())


def main(dossier):
    out = Path(dossier)
    # Bonne réponse : le geste de la coche (un trait court, un trait long qui monte), sur deux coups de bois clairs.
    s = silence(0.62)
    pose(s, bois(784, 0.3), 0, 0.8)
    pose(s, bois(1175, 0.42, 1.25), 0.105, 1)
    pose(s, plume(0.085, 2600, 2000), 0, 0.10)
    pose(s, plume(0.26, 2100, 4600), 0.105, 0.16)
    ecrire(out / "sfx_correct.wav", s, 0.62)
    # Erreur : deux coups de bois sourds qui descendent, sans rien de sec.
    s = silence(0.55)
    pose(s, bois(262, 0.3, 0.75, 0.12), 0, 0.9)
    pose(s, bois(196, 0.4, 0.95, 0.10), 0.15, 1)
    ecrire(out / "sfx_wrong.wav", s, 0.56)
    # Paire trouvée : un seul petit coup.
    s = silence(0.22)
    pose(s, bois(988, 0.22, 0.8), 0, 1)
    ecrire(out / "sfx_pair.wav", s, 0.45)
    # Fin de leçon : quatre coups de bois qui montent, deux traits de plume, puis le sceau posé sur la page.
    s = silence(1.75)
    for i, (hauteur, depart) in enumerate(((587, 0), (784, 0.13), (988, 0.26), (1175, 0.39))):
        pose(s, bois(hauteur, 0.4, 1.15), depart, 0.62 + 0.06 * i)
    pose(s, plume(0.42, 1700, 4200), 0.33, 0.16)
    pose(s, plume(0.20, 3800, 2200), 0.74, 0.08)
    pose(s, bois(196, 0.6, 1.8, 0.5), 0.98, 1.0)
    pose(s, bois(392, 0.5, 1.6, 0.2), 0.98, 0.55)
    pose(s, bois(784, 0.6, 2.2, 0.1), 0.985, 0.5)
    pose(s, bois(1175, 0.7, 2.4, 0.05), 0.99, 0.42)
    ecrire(out / "sfx_complete.wav", s, 0.62, 0.08)
    # Une manche de 60 secondes. Le départ : le sablier se retourne (le bois du socle), et le sable se met à couler.
    s = silence(0.60)
    pose(s, bois(330, 0.3, 0.9, 0.45), 0, 0.85)
    pose(s, bois(523, 0.35, 1.0, 0.30), 0.12, 1)
    pose(s, plume(0.42, 1500, 5200), 0.10, 0.20)
    ecrire(out / "sfx_start.wav", s, 0.60)
    # Les dernières secondes : un tout petit coup, à peine posé.
    s = silence(0.10)
    pose(s, bois(1568, 0.10, 0.35, 0.10), 0, 1)
    ecrire(out / "sfx_tick.wav", s, 0.22, 0.02)
    # Le temps est écoulé : deux coups graves, comme le socle qu'on repose.
    s = silence(0.75)
    pose(s, bois(392, 0.35, 1.0, 0.35), 0, 0.8)
    pose(s, bois(196, 0.6, 1.7, 0.45), 0.17, 1)
    pose(s, plume(0.30, 3600, 1500), 0.02, 0.10)
    ecrire(out / "sfx_time.wav", s, 0.60, 0.06)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "app/src/main/res/raw")
