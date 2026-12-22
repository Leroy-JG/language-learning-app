#!/usr/bin/env python3
"""Écoute la première voyelle des enregistrements : la voix dit parfois « a » au lieu de « i » (« aḥmarra » pour اِحْمَرَّ).

    ./gradlew -p core audioManifest && python3 tools/voyelles_audio.py     liste les mots mal dits (numpy et ffmpeg)

Pour les refaire : `python3 tools/generate_audio.py --voyelles`.

Une voyelle se reconnaît à ses deux premières résonances (formants F1 et F2, en hertz). Mesuré le 22 décembre sur les mots
qui commencent par une hamza écrite, que la voix lit toujours bien : « i » = F1 entre 230 et 490, F2 au-dessus de 1650 ;
« a » = F1 au-dessus de 500, F2 sous 1700 ; « u » = F1 entre 300 et 550, F2 sous 1100. Les fautes trouvées touchent
surtout l'alif de liaison devant une lettre de la gorge (ح, ع), où la voix lisait le modèle « af… » (أَحْمَرُ, أَعْرَجُ).
"""
import json
import re
import subprocess
import sys
import unicodedata
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

FATHA, DAMMA, KASRA = "\u064e", "\u064f", "\u0650"
HZ = 16000


def attendue(texte: str) -> str | None:
    """« i » ou « u » quand le texte commence par l'une de ces voyelles ; None sinon (le « a » n'est pas contrôlé)."""
    m = re.match("[«(\\s]*[أإا]([" + FATHA + DAMMA + KASRA + "])", unicodedata.normalize("NFC", texte))
    return {DAMMA: "u", KASRA: "i"}.get(m[1]) if m else None


def _formants(np, x, ordre=16):
    """Les résonances d'une trame (prédiction linéaire), de la plus grave à la plus aiguë."""
    x = np.append(x[0], x[1:] - 0.97 * x[:-1]) * np.hamming(len(x))
    r = np.correlate(x, x, "full")[len(x) - 1:len(x) + ordre]
    a, e = np.zeros(ordre + 1), r[0]
    a[0] = 1
    if e <= 0:
        return []
    for i in range(1, ordre + 1):
        k = -(r[i] + np.dot(a[1:i], r[1:i][::-1])) / e
        b = a.copy()
        for j in range(1, i):
            b[j] = a[j] + k * a[i - j]
        b[i] = k
        a, e = b, e * (1 - k * k)
    z = np.roots(a)
    z = z[np.imag(z) > 0.01]
    f, largeur = np.angle(z) * HZ / (2 * np.pi), -np.log(np.abs(z)) * HZ / np.pi
    return sorted(q for q, w in zip(f, largeur) if q > 180 and w < 500)


def _voise(np, x) -> float:
    """Entre 0 (souffle : ḥ, s, sh) et 1 (voyelle)."""
    x = x - x.mean()
    e = np.dot(x, x)
    return float((np.correlate(x, x, "full")[len(x) - 1:] / e)[40:230].max()) if e > 0 else 0.0


def debut(son: Path) -> tuple[int, int] | None:
    """F1 et F2 de la voyelle de départ : les 45 premières millisecondes de voix, avant la consonne."""
    import numpy as np
    brut = subprocess.run(["ffmpeg", "-v", "error", "-i", str(son), "-t", "1", "-ar", str(HZ), "-ac", "1", "-f", "f32le", "-"],
                          capture_output=True).stdout
    x, n = np.frombuffer(brut, np.float32), 400
    if len(x) < 2 * n:
        return None
    force = np.array([np.sqrt(np.mean(x[i:i + n] ** 2)) for i in range(0, len(x) - n, 80)])
    depart, trames = int(np.argmax(force > 0.12 * force.max())), []
    for i in range(depart, min(depart + 16, len(force))):
        trame = x[i * 80:i * 80 + n]
        q = _formants(np, trame)
        if len(q) < 2 or _voise(np, trame) < 0.45 or q[0] > 850 or q[1] > 2350:
            if len(trames) >= 3:
                break
            continue
        trames.append(q[:2])
    if len(trames) < 3:
        return None
    m = np.median(np.array(trames[:9]), axis=0)
    return int(m[0]), int(m[1])


def mal_dite(voyelle: str, mesure: tuple[int, int] | None) -> bool:
    """Seuils prudents : aucun mot à hamza écrite n'est signalé. Un « u » devant un nūn (اُنْصُرْ) garde un F1 moyen."""
    if mesure is None:
        return False
    f1, f2 = mesure
    return f1 > 520 and f2 < 1600 if voyelle == "i" else f1 > 640 or (f1 < 390 and f2 > 1600)


def _un(args: tuple[str, str, str]) -> tuple[str, str, tuple[int, int] | None]:
    chemin, texte, voyelle = args
    return chemin, texte, debut(Path(chemin))


def fautes(entrees: list[tuple[str, str]], processus: int = 4) -> list[tuple[str, str, tuple[int, int]]]:
    """Parmi des (fichier, texte), ceux dont la première voyelle est mal dite."""
    travail = [(f, t, v) for f, t in entrees if (v := attendue(t))]
    voyelles = {f: v for f, _, v in travail}
    with ProcessPoolExecutor(processus) as pool:
        return [(f, t, m) for f, t, m in pool.map(_un, travail, chunksize=25) if mal_dite(voyelles[f], m)]


def main() -> int:
    import generate_audio as g
    manifeste = json.loads(g.MANIFESTE.read_text(encoding="utf-8"))
    presents = [(str(f), e["text"]) for e in manifeste if (f := g.fichier(e)) is not None]
    trouvees = fautes(presents)
    for f, texte, (f1, f2) in trouvees:
        print(f"{Path(f).name} « {texte} » : F1 {f1}, F2 {f2}")
    print(f"{sum(1 for _, t in presents if attendue(t))} enregistrements écoutés, {len(trouvees)} mal dits.")
    return 1 if trouvees else 0


if __name__ == "__main__":
    sys.exit(main())
