"""Les icônes des badges de « L'alphabet arabe » (docs/badges.md § 11) : de vraies lettres, tirées des polices de l'app.

    python3 tools/icones_badges_alphabet.py             (demande fonttools et uharfbuzz)

Écrit tools/icones_badges_alphabet.json, que lit tools/icones_badges.js ; lancer ensuite `node tools/centrer_icones_badges.js` et `node tools/icones_badges.js --app`.
"""
import json, math, os
import uharfbuzz as hb
from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

ICI = os.path.dirname(os.path.abspath(__file__))
POLICES = os.path.join(ICI, "../app/src/main/res/font/")
NASKH = "noto_naskh_arabic_bold.ttf"


def glyphes(texte, police, boite):
    """Le contour d'un texte, centré dans la boîte (x, y, largeur, hauteur)."""
    ttf = TTFont(POLICES + police)
    jeu, ordre = ttf.getGlyphSet(), ttf.getGlyphOrder()
    fonte = hb.Font(hb.Face(hb.Blob.from_file_path(POLICES + police)))
    tampon = hb.Buffer()
    tampon.add_str(texte)
    tampon.guess_segment_properties()
    hb.shape(fonte, tampon)

    def dessine(plume, k=1, dx=0, dy=0):
        x = 0
        for info, place in zip(tampon.glyph_infos, tampon.glyph_positions):
            jeu[ordre[info.codepoint]].draw(TransformPen(plume, (k, 0, 0, -k, dx + (x + place.x_offset) * k, dy - place.y_offset * k)))
            x += place.x_advance
    bornes = BoundsPen(jeu)
    dessine(bornes)
    x0, y0, x1, y1 = bornes.bounds
    X, Y, L, H = boite
    k = min(L / (x1 - x0), H / (y1 - y0))
    svg = SVGPathPen(jeu, ntos=lambda v: f"{v:.1f}")
    dessine(svg, k, X + (L - (x1 - x0) * k) / 2 - x0 * k, Y + (H - (y1 - y0) * k) / 2 - y0 * k)
    return svg.getCommands()


def plein(d): return {"d": d}
def trou(d): return {"d": d, "fill": "trou"}
def trait(d, w, **plus): return {"d": d, "w": w, **plus}
def place(parts, k, dx, dy): return [{**p, "t": f"translate({dx} {dy}) scale({k})"} for p in parts]
def rond(x, y, r): return f"M{x - r} {y}A{r} {r} 0 1 0 {x + r} {y}A{r} {r} 0 1 0 {x - r} {y}Z"


def point(x, y, r, a=0.35):
    """Le point de calame : un losange un peu penché."""
    return "M" + "L".join(f"{x + r * math.cos(a + k * math.pi / 2):.1f} {y + r * math.sin(a + k * math.pi / 2):.1f}" for k in range(4)) + "Z"


def anneau(n, garde=None, R=60, r=4.4, petit=1.8):
    """Un point de calame par lettre (ou par manche) ; au-delà de [garde], de tout petits points."""
    return [plein(" ".join(point(50 - R * math.sin(2 * math.pi * (i + .5) / n), 50 - R * math.cos(2 * math.pi * (i + .5) / n), r if garde is None or i < garde else petit) for i in range(n)))]


# Le sablier des manches, comme sur le chemin (LouraIcon.SANDGLASS), dans la boîte de 100.
SABLIER = [trait("M24 14L76 14", 6), trait("M24 86L76 86", 6), trait("M30 14C30 34 50 42 50 50C50 58 30 66 30 86M70 14C70 34 50 42 50 50C50 58 70 66 70 86", 6),
           plein("M38 80C40 70 50 64 50 64C50 64 60 70 62 80Z"), plein("M40 28H60C58 36 50 42 50 42C50 42 42 36 40 28Z")]
LIVRE = [plein("M14 26C26 20 40 20 48 28V82C40 74 26 74 14 80Z"), plein("M86 26C74 20 60 20 52 28V82C60 74 74 74 86 80Z")]
COEUR = "M50 88C50 88 12 64 12 38C12 24 22 15 33 15C41 15 47 20 50 26C53 20 59 15 67 15C78 15 88 24 88 38C88 64 50 88 50 88Z"

icones = {
    "mots_lus": [plein(glyphes("باب", NASKH, (10, 24, 80, 46))), trait("M16 84C34 80 66 80 84 84", 6)],
    # La coche de la manche validée, comme sous son rond sur le chemin : sans elle, la pièce serait celle d'« Un mois avec Loura ».
    "sablier_coche": [*SABLIER, trou(rond(74, 74, 25)), plein(rond(74, 74, 19)), trait("M65 74.5L71.5 81L83.5 67.5", 6, fill="trou")],
    "demi_alphabet": [*anneau(28, 14), plein(glyphes("ب", NASKH, (17, 24, 66, 56)))],
    "alphabet": [*anneau(28), plein(glyphes("ا ي", NASKH, (14, 20, 72, 62)))],
    "vingt": [plein(glyphes("20", "baloo2_extrabold.ttf", (14, 20, 72, 46))), plein(" ".join(point(50 + (i - 2) * 15, 82, 4.6) for i in range(5)))],
    "je_lis": [*LIVRE, trou(glyphes("ا ب", NASKH, (56, 33, 27, 32))), trou(glyphes("ت ج", NASKH, (16, 33, 28, 34)))],
    "sabliers": [*anneau(27), *place(SABLIER, 0.84, 8, 8)],
    "alphabet_coeur": [plein(COEUR), trou(glyphes("ب", NASKH, (28, 30, 44, 34)))],
}
with open(os.path.join(ICI, "icones_badges_alphabet.json"), "w", encoding="utf-8") as f:
    json.dump(icones, f, ensure_ascii=False, separators=(",", ":"))
    f.write("\n")
print({nom: len(parts) for nom, parts in icones.items()})
