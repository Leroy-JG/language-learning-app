#!/usr/bin/env python3
"""Écoute la première voyelle des enregistrements : la voix dit parfois « a » au lieu de « i » (« aḥmarra » pour اِحْمَرَّ).

    ./gradlew -p core audioManifest && python3 tools/voyelles_audio.py     liste les mots mal dits (numpy et ffmpeg)

Pour les refaire : `python3 tools/generate_audio.py --voyelles`.
Si la voix résiste (douze prises n'ont rien donné pour quatre formes de اِعْتَمَرَ et de اِعْتَذَرَ) :

    python3 tools/voyelles_audio.py --raccord 964bae818b12e78e6ac8 20ac1aeb4905f1da812d     (à réparer, bien dit)

prend le début d'un autre mot qui commence pareil, dit par la même voix à la même hauteur, et le raccorde dans le silence
qui précède le ت (ou une autre consonne qui coupe le souffle).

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

# Chaque voix a son timbre : F1 et F2 de son « a », médianes de ses enregistrements (22 décembre). Les seuils sont réglés
# sur Charon, la voix des mots, et suivent ces repères pour les voix des dialogues.
A_DE_CHARON = (576, 1447)
A_DES_VOIX = {
    "Achernar": (790, 2053), "Achird": (657, 1678), "Algenib": (557, 1530), "Algieba": (512, 1512), "Alnilam": (668, 1691),
    "Aoede": (770, 2026), "Autonoe": (712, 1817), "Despina": (868, 2033), "Enceladus": (551, 1526), "Fenrir": (697, 1696),
    "Iapetus": (574, 1623), "Kore": (816, 1727), "Laomedeia": (764, 1841), "Leda": (790, 1900), "Orus": (656, 1639),
    "Puck": (688, 1754), "Pulcherrima": (741, 1739), "Rasalgethi": (687, 1646), "Sadachbia": (594, 1507),
    "Sadaltager": (637, 1584), "Schedar": (640, 1596), "Sulafat": (835, 1843), "Umbriel": (669, 1612),
    "Vindemiatrix": (799, 1783), "Zephyr": (793, 1985), "Zubenelgenubi": (622, 1445),
}


# Noms à alif de liaison dont la troisième lettre peut porter la damma du nominatif : ils commencent toujours par « i ».
NOMS_EN_I = ("اسْم", "ابْن", "امْر", "اثْن")


def a_dire(texte: str) -> str:
    """Le texte envoyé à Google : un alif de liaison en tête s'y écrit comme une hamza (اِحْمَرَّ → إِحْمَرَّ).

    Au début d'une phrase les deux se prononcent pareil, mais la voix lisait parfois l'alif « a », sur le modèle
    de أَحْمَرُ (22 décembre). L'article et le reste du texte ne changent pas, ni le nom du fichier.
    """
    texte = unicodedata.normalize("NFC", texte)
    # Le و du prénom عَمْرٌو ne se prononce pas : une voix (Algenib) lisait « ʿamrū » (24 décembre).
    texte = re.sub("(عَمْر[\u064b-\u0652]?)و(?![\u0621-\u0652])", r"\1", texte)
    m = re.match("([«(\\s]*)ا([\u064e-\u0650]?)(?=[\u0621-\u064a][\u064b-\u0650]*[\u0651\u0652])", texte)
    if not m:
        return texte
    mot, voyelle = texte[m.start(2) - 1:], m[2]
    if not voyelle:
        if mot.startswith("ال") and not re.match("الْت[\u064e\u0650]", mot):
            return texte  # l'article
        ordre = re.match("ا[\u0621-\u064a]\u0652[\u0621-\u064a]\u064f", mot) and not mot.startswith(NOMS_EN_I)
        voyelle = "\u064f" if ordre else "\u0650"  # اُكْتُبْ, mais اِسْمُهُ
    return m[1] + ("إ" if voyelle == "\u0650" else "أ") + voyelle + texte[m.end():]


def attendue(texte: str) -> str | None:
    """« i » ou « u » quand le texte commence par l'une de ces voyelles ; None sinon (le « a » n'est pas contrôlé)."""
    m = re.match("[«(\\s]*[أإ]([" + FATHA + DAMMA + KASRA + "])", a_dire(texte))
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


def mal_dite(voyelle: str, mesure: tuple[int, int] | None, voix: str) -> bool:
    """Seuils prudents : aucun mot à hamza écrite n'est signalé. Un « u » devant un nūn (اُنْصُرْ) garde un F1 moyen."""
    if mesure is None:
        return False
    a = A_DES_VOIX.get(voix.split("-")[-1], A_DE_CHARON)
    f1, f2 = mesure[0] * A_DE_CHARON[0] / a[0], mesure[1] * A_DE_CHARON[1] / a[1]
    return f1 > 520 and f2 < 1600 if voyelle == "i" else f1 > 640 or (f1 < 390 and f2 > 1600)


def _un(args: tuple[str, str, str]) -> tuple[str, str, tuple[int, int] | None]:
    chemin, texte, voyelle = args
    return chemin, texte, debut(Path(chemin))


def fautes(entrees: list[tuple[str, str, str]], processus: int = 4) -> list[tuple[str, str, tuple[int, int]]]:
    """Parmi des (fichier, texte, voix), ceux dont la première voyelle est mal dite."""
    travail = [(f, t, v) for f, t, _ in entrees if (v := attendue(t))]
    voyelles, voix = {f: v for f, _, v in travail}, {f: x for f, _, x in entrees}
    with ProcessPoolExecutor(processus) as pool:
        return [(f, t, m) for f, t, m in pool.map(_un, travail, chunksize=25) if mal_dite(voyelles[f], m, voix[f])]


def raccorder(cible: Path, donneur: Path) -> None:
    """Remplace le début de `cible` par celui de `donneur`, au milieu du premier silence après la voyelle."""
    import numpy as np
    hz, pas = 24000, 120

    def lire(f: Path):
        brut = subprocess.run(["ffmpeg", "-v", "error", "-i", str(f), "-ar", str(hz), "-ac", "1", "-f", "f32le", "-"],
                              capture_output=True, check=True).stdout
        x = np.frombuffer(brut, np.float32).copy()
        db = 20 * np.log10(np.sqrt((x[:len(x) // pas * pas].reshape(-1, pas) ** 2).mean(1) + 1e-12) / np.abs(x).max())
        depart = int(np.argmax(db > -28))
        i = depart + 12
        while not (db[i:i + 6] < -31).all():        # 30 ms de silence, au moins 60 ms après le début de la voix
            i += 1
            if i > len(db) - 6:
                raise SystemExit(f"{f.name} : pas de silence où raccorder")
        fin = i + int(np.argmax(db[i:] > -31))
        voix = np.sqrt((x[(i - 12) * pas:i * pas] ** 2).max())
        return x, depart * pas, (i + fin) * pas // 2, voix

    (x, dx, cx, vx), (y, dy, cy, vy) = lire(cible), lire(donneur)
    tete, queue, n = y[max(0, dy - dx):cy + 48] * (vx / vy), x[cx - 48:], 96      # la voix part au même moment qu'avant
    pente = np.linspace(0, 1, n, dtype=np.float32)
    son = np.concatenate([tete[:-n], tete[-n:] * (1 - pente) + queue[:n] * pente, queue[n:]])
    sortie = cible.with_suffix(".raccord.webm")
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(hz), "-ac", "1", "-i", "-", "-codec:a", "libopus",
                    "-b:a", "32k", "-application", "audio", str(sortie)], input=son.astype(np.float32).tobytes(), check=True)
    sortie.replace(cible)


def main() -> int:
    if sys.argv[1:2] == ["--raccord"]:
        dossier = Path(__file__).resolve().parent.parent / "app/src/main/assets/audio"
        cible, donneur = (dossier / f"{x}.webm" for x in sys.argv[2:4])
        raccorder(cible, donneur)
        print(cible.name, "→", debut(cible))
        return 0
    import generate_audio as g
    manifeste = json.loads(g.MANIFESTE.read_text(encoding="utf-8"))
    presents = [(str(f), e["text"], e["voice"]) for e in manifeste if (f := g.fichier(e)) is not None]
    trouvees = fautes(presents)
    for f, texte, (f1, f2) in trouvees:
        print(f"{Path(f).name} « {texte} » : F1 {f1}, F2 {f2}")
    print(f"{sum(1 for _, t, _ in presents if attendue(t))} enregistrements écoutés, {len(trouvees)} mal dits.")
    return 1 if trouvees else 0


if __name__ == "__main__":
    sys.exit(main())
