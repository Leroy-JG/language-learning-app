#!/usr/bin/env python3
"""Les dessins des « pages d'histoire » (docs/design.md) : Pétra et deux cartes, à la façon des vieux atlas arabes.

    npm pack world-atlas@2.0.2 && tar -xzf world-atlas-2.0.2.tgz        les côtes (Natural Earth, domaine public), hors du dépôt
    python3 tools/pages_histoire.py package/land-50m.json               écrit petra.svg, traces.svg et voyage.svg dans tools/illustrations/
    node tools/images_mots.js --illustrations petra traces voyage       puis leurs images dans l'app

Des encres de manuscrit : lapis pour les mers et le ciel, parchemin, terre cuite, or et émeraude. Formes pleines, sans contour ni visage ; la
moitié droite d'une forme est plus foncée. Les cartes n'ont aucune frontière : seulement des côtes, des fleuves, un peu de relief et les noms du texte.
"""
import json
import math
import random
import re
import sys
from pathlib import Path

ICI = Path(__file__).resolve().parent
SORTIE = ICI / "illustrations"
L, H = 400, 240

MER, VAGUE, RIVAGE, FLEUVE, NOM_DE_MER = "#2F6594", "#6FA8CB", "#8FBEDA", "#5E9AC2", "#D6E8F3"
TERRE, COTE, DUNE = "#F3E6C8", "#C9A768", "#DCC48F"
OR, OR2, EMERAUDE, ENCRE = "#E3B24A", "#C9971C", "#0B7A4B", "#4A3620"

# Des fleuves, à un dixième de degré près (longitude, latitude).
EUPHRATE = [(38.9, 37.6), (38.0, 36.75), (38.3, 36.1), (39.0, 35.95), (40.14, 35.33), (41.0, 34.45), (42.35, 34.13), (43.3, 33.4), (44.4, 32.48), (45.28, 31.33),
            (46.26, 31.05), (47.43, 31.0), (48.0, 30.4), (48.55, 29.9)]
TIGRE = [(41.0, 37.7), (42.2, 37.2), (43.13, 36.34), (43.68, 34.6), (44.4, 33.3), (45.82, 32.5), (47.15, 31.84), (47.43, 31.0)]
NIL = [(32.9, 24.1), (32.64, 25.7), (32.7, 26.15), (31.7, 26.55), (31.18, 27.18), (30.75, 28.1), (31.1, 29.1), (31.25, 30.05)]
HAUT_NIL = [(32.5, 15.6), (33.6, 16.6), (34.0, 17.7), (33.7, 18.9), (32.5, 19.2), (31.2, 18.4), (30.5, 19.1), (30.4, 20.0), (31.3, 21.8), (32.9, 24.1)]
ROSETTE = [(31.25, 30.05), (30.8, 30.6), (30.4, 31.45)]
DAMIETTE = [(31.25, 30.05), (31.2, 30.8), (31.85, 31.5)]
JOURDAIN = [(35.6, 32.75), (35.55, 31.76)]
MER_MORTE = [(35.55, 31.76), (35.60, 31.5), (35.57, 31.25), (35.47, 31.05), (35.40, 31.2), (35.42, 31.5)]
TIBERIADE = [(35.60, 32.90), (35.65, 32.80), (35.58, 32.70), (35.52, 32.82)]


# ---------------------------------------------------------------- les côtes

def anneaux(fichier: Path) -> list:
    """Les contours des terres d'un fichier TopoJSON, en longitude et latitude."""
    d = json.loads(fichier.read_text(encoding="utf-8"))
    (sx, sy), (tx, ty), arcs = d["transform"]["scale"], d["transform"]["translate"], []
    for a in d["arcs"]:
        x = y = 0
        ligne = []
        for dx, dy in a:
            x, y = x + dx, y + dy
            ligne.append((x * sx + tx, y * sy + ty))
        arcs.append(ligne)

    def anneau(ids):
        out = []
        for i in ids:
            a = arcs[i] if i >= 0 else arcs[~i][::-1]
            out += a if not out else a[1:]
        return out

    terres = d["objects"]["land"]["geometries"]
    return [anneau(r) for g in terres for p in (g["arcs"] if g["type"] == "MultiPolygon" else [g["arcs"]]) for r in p]


def coupe(poly, x0, y0, x1, y1):
    """La partie d'un polygone qui tient dans un rectangle (Sutherland et Hodgman)."""
    en_x = lambda v: lambda a, b: (v, a[1] + (b[1] - a[1]) * (v - a[0]) / (b[0] - a[0]))
    en_y = lambda v: lambda a, b: (a[0] + (b[0] - a[0]) * (v - a[1]) / (b[1] - a[1]), v)
    for dedans, croise in ((lambda p: p[0] >= x0, en_x(x0)), (lambda p: p[0] <= x1, en_x(x1)), (lambda p: p[1] >= y0, en_y(y0)), (lambda p: p[1] <= y1, en_y(y1))):
        out = []
        for a, b in zip(poly[-1:] + poly[:-1], poly):
            if dedans(a) != dedans(b):
                out.append(croise(a, b))
            if dedans(b):
                out.append(b)
        poly = out
        if not poly:
            break
    return poly


def aire(p):
    return abs(sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(p[-1:] + p[:-1], p))) / 2


def simplifie(p, tolerance):
    """Moins de points, sans que le contour s'écarte de plus de [tolerance] (Douglas et Peucker)."""
    def ligne(q):
        garde, pile = {0, len(q) - 1}, [(0, len(q) - 1)]
        while pile:
            i, j = pile.pop()
            (ax, ay), (bx, by) = q[i], q[j]
            n = math.dist(q[i], q[j])
            loin, k = max(((abs((bx - ax) * (ay - y) - (ax - x) * (by - ay)) / n if n > 1e-6 else math.dist(q[i], (x, y)), m) for m, (x, y) in enumerate(q[i + 1:j], i + 1)), default=(0, 0))
            if loin > tolerance:
                garde.add(k)
                pile += [(i, k), (k, j)]
        return [q[i] for i in sorted(garde)]

    k = max(range(len(p)), key=lambda i: math.dist(p[0], p[i]))
    return ligne(p[:k + 1])[:-1] + ligne(p[k:] + p[:1])[:-1]


class Vue:
    """La page : [centre] au milieu, [k] unités par degré de latitude."""

    def __init__(self, centre, k, parallele):
        self.centre, self.k, self.c = centre, k, math.cos(math.radians(parallele))

    def __call__(self, lon, lat):
        return L / 2 + (lon - self.centre[0]) * self.c * self.k, H / 2 - (lat - self.centre[1]) * self.k

    def tous(self, points):
        return [self(*p) for p in points]

    def terres(self, cotes, tolerance, mini):
        morceaux = [coupe(self.tous(r), -6, -6, L + 6, H + 6) for r in cotes]
        return "".join(chemin(simplifie(p, tolerance)) for p in morceaux if len(p) > 2 and aire(p) > mini)


# ---------------------------------------------------------------- les formes

def chemin(p, ferme=True):
    return "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in p) + ("Z" if ferme else "")


def plein(p, couleur, plus=""):
    return f'<path d="{p if isinstance(p, str) else chemin(p)}" fill="{couleur}"{plus}/>'


def ligne(p, couleur, epaisseur, plus=""):
    return f'<path d="{p if isinstance(p, str) else chemin(p, False)}" fill="none" stroke="{couleur}" stroke-width="{epaisseur}" stroke-linecap="round" stroke-linejoin="round"{plus}/>'


def courbe(pts, n=8):
    """Une courbe qui passe par tous ces points."""
    q, out = [pts[0]] + pts + [pts[-1]], []
    for a, b, c, d in zip(q, q[1:], q[2:], q[3:]):
        out += [tuple(.5 * (2 * b[i] + (c[i] - a[i]) * t + (2 * a[i] - 5 * b[i] + 4 * c[i] - d[i]) * t * t + (3 * b[i] - a[i] - 3 * c[i] + d[i]) * t ** 3) for i in (0, 1)) for t in (j / n for j in range(n))]
    return out + [pts[-1]]


def boucle(pts, n=8):
    return courbe(pts + pts[:1], n)


def losange(x, y, r, a=OR, b=OR2, penche=12):
    """Un point de calame, un peu penché."""
    t = math.radians(penche)
    p = [(x + r * math.sin(t + i * math.pi / 2), y - r * math.cos(t + i * math.pi / 2)) for i in range(4)]
    return plein(p, a) + plein(p[:3], b)


def trait(p, largeur, angle):
    """Un trait de calame : un bec large, tenu toujours au même angle, qui suit [p]."""
    dx, dy = largeur / 2 * math.cos(math.radians(angle)), -largeur / 2 * math.sin(math.radians(angle))
    return [(x + dx, y + dy) for x, y in p] + [(x - dx, y - dy) for x, y in p[::-1]]


def vagues(pas, haut, long, graine, vides):
    """Les petites vagues des mers ; pas sous les noms ([vides])."""
    r, d, y, n = random.Random(graine), "", 6, 0
    while y < H:
        x = -20 + n % 2 * 21 + r.uniform(-3, 3)
        while x < L:
            v = long * r.uniform(.8, 1.2)
            if not any(a - v < x < b and e - 4 < y < f + 4 for a, e, b, f in vides):
                d += f"M{x:.1f} {y:.1f}q{v / 4:.1f} {-haut * 2:.1f} {v / 2:.1f} 0t{v / 2:.1f} 0"
            x += v + r.uniform(24, 34)
        y, n = y + pas, n + 1
    return ligne(d, VAGUE, 1.3, ' opacity=".55"')


def monts(pts, t):
    s = ""
    for i, (x, y) in enumerate(pts):
        r = t * (1 if i % 2 else .82)
        droite = f"Q{x + r * .55:.1f} {y - r * 1.35:.1f} {x + r:.1f} {y:.1f}"
        s += plein(f"M{x - r:.1f} {y:.1f}Q{x - r * .55:.1f} {y - r * 1.35:.1f} {x:.1f} {y - r * 1.5:.1f}{droite}Z", "#C98F62") + plein(f"M{x:.1f} {y - r * 1.5:.1f}{droite}H{x:.1f}Z", "#A96C45")
    return s


def dunes(pts, couleur=DUNE):
    return ligne("".join(f"M{x - 9:.1f} {y:.1f}q9 -6 18 0" for x, y in pts), couleur, 1.8)


def nom(xy, texte, taille, couleur=ENCRE, halo=TERRE, bord=5, tourne=0, espace=0):
    """Un nom sur la carte, cerné de la couleur du parchemin pour rester lisible ; sur la mer, sans rien autour."""
    x, y = (round(v, 1) for v in xy)
    autour = f' stroke="{halo}" stroke-width="{bord}" stroke-linejoin="round" paint-order="stroke"' if halo else ""
    return (f'<text x="{x}" y="{y}" font-family="&apos;Baloo 2&apos;" font-weight="{700 if halo else 600}" font-size="{taille}" letter-spacing="{espace}" fill="{couleur}" '
            f'text-anchor="middle"{autour}' + (f' transform="rotate({tourne} {x} {y})"' if tourne else "") + f">{texte}</text>")


def mer(xy, texte, taille, tourne=0):
    return nom(xy, texte, taille, NOM_DE_MER, None, tourne=tourne)


def rose(x, y, r):
    s = ""
    for i in range(4):
        a = math.radians(i * 90)
        u, v, long = (math.sin(a), -math.cos(a)), (math.cos(a), math.sin(a)), r * (1 if i % 2 == 0 else .8)
        for cote, couleur in ((1, OR), (-1, OR2)):
            s += plein([(x + u[0] * long, y + u[1] * long), (x + v[0] * r * .2 * cote, y + v[1] * r * .2 * cote), (x, y)], couleur)
    return s + f'<circle cx="{x}" cy="{y}" r="{r * .1:.1f}" fill="{MER}"/>'


def chameau(x, y, t):
    """Le chameau de Loura (tools/images_mots/camel.svg), les pieds en (x, y) ; sans son licol, qu'on prendrait en si petit pour un œil."""
    corps = re.search(r"<svg[^>]*>(.*)</svg>", (ICI / "images_mots/camel.svg").read_text(encoding="utf-8"), re.S)[1].replace("d38_5", "selle")
    corps = re.sub(r'<path d="M10 16[^>]*/>$', "", corps)
    return f'<g transform="translate({x - t / 2:.1f} {y - t * .94:.1f}) scale({t / 64:.3f})">{corps}</g>'


def svg(corps, defs=""):
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {L} {H}"><defs>{defs}</defs>{corps}</svg>\n'


def fond(vue, cotes, tolerance, mini, houle, bords, fleuves):
    d = vue.terres(cotes, tolerance, mini)
    s = f'<rect width="{L}" height="{H}" fill="{MER}"/>' + houle + ligne(d, RIVAGE, bords[0], ' opacity=".45"')
    s += f'<path d="{d}" fill="{TERRE}" fill-rule="evenodd" stroke="{COTE}" stroke-width="{bords[1]}" stroke-linejoin="round"/>'
    return s + "".join(ligne(courbe(vue.tous(f)), FLEUVE, e) for f, e in fleuves)


# ---------------------------------------------------------------- les trois dessins

def traces(cotes) -> str:
    """Les plus anciennes traces de l'arabe : du sud de la Syrie et de la Jordanie au nord-ouest de l'Arabie."""
    v = Vue((38.2, 31.0), 21.5, 31.0)
    s = fond(v, cotes, .35, 3, vagues(13, 1.5, 15, 3, [(36, 52, 132, 72)]), (7, 1.6), ((EUPHRATE, 2.4), (TIGRE, 2.2), (NIL, 2.6), (ROSETTE, 1.8), (DAMIETTE, 1.8), (JOURDAIN, 1.6)))
    for chaine, t in (([(35.95, 34.2), (36.2, 34.55)], 6), ([(33.75, 28.45), (34.1, 28.75), (33.55, 28.95)], 6), ([(32.7, 27.2), (33.1, 26.6), (33.5, 25.95)], 6.5),
                      ([(36.2, 36.95), (36.75, 37.0), (37.35, 36.95)], 7), ([(45.9, 36.0), (46.5, 35.4), (47.2, 34.8), (47.9, 34.2), (48.7, 33.6)], 8), ([(38.6, 24.9), (39.1, 24.4)], 6)):
        s += monts(v.tous(chaine), t)
    s += dunes(v.tous([(41.2, 29.4), (42.3, 29.2), (45.3, 27.0), (46.2, 26.6), (29.4, 29.2), (29.0, 28.2), (44.6, 30.0)]))
    # La région : une plage de points de calame, plus petits vers les bords ; elle n'a pas de limite nette.
    zone = boucle(v.tous([(36.6, 33.25), (37.7, 33.1), (38.6, 31.9), (39.3, 30.2), (39.6, 28.3), (38.9, 26.6), (37.7, 26.7), (36.5, 28.0), (35.5, 29.6), (35.75, 31.4)]), 10)

    def dedans(x, y):
        return sum((a[1] > y) != (b[1] > y) and x < (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]) + a[0] for a, b in zip(zone[-1:] + zone[:-1], zone)) % 2 == 1

    s += plein(zone, OR, ' opacity=".30"')
    jx, jy = v(37.45, 30.95)
    for i in range(-40, 60):
        for j in range(-40, 60):
            x, y = 200 + (i + j) * 7.0875, 120 + (i - j) * 6.75
            if dedans(x, y) and not (abs(x - jx) < 44 and -17 < y - jy < 8):
                s += losange(x, y, 1.7 + min(2.3, min(math.dist((x, y), p) for p in zone) * .11))
    s += plein(boucle(v.tous(MER_MORTE), 6), MER) + plein(boucle(v.tous(TIBERIADE), 6), MER)
    s += nom(v(38.9, 34.75), "Syrie", 18) + nom((jx, jy), "Jordanie", 17, halo="#EED6A2", bord=4) + nom(v(43.2, 27.6), "Arabie", 21, espace=1)
    s += mer(v(31.9, 33.45), "Méditerranée", 14.5) + mer(v(35.35, 26.55), "mer Rouge", 11.5, tourne=57)
    return svg(s + chameau(*v(41.6, 25.75), 40) + rose(30, 205, 19))


def voyage(cotes) -> str:
    """L'arabe, du Moyen-Orient à l'Afrique du Nord : un seul trait de calame, parti du Hedjaz, qui finit par la pointe dorée du logo."""
    v = Vue((23.6, 28.2), 6.35, 29)
    s = fond(v, cotes, .3, 1.6, vagues(12, 1.2, 12, 5, [(180, 76, 262, 94)]), (5, 1.2), ((EUPHRATE, 1.4), (TIGRE, 1.3), (NIL, 1.6), (HAUT_NIL, 1.6), (ROSETTE, 1), (DAMIETTE, 1)))
    for chaine, t in (([(-6.0, 30.0), (-4.0, 30.8)], 5), ([(4.6, 22.0), (6.6, 21.6)], 5), ([(20.6, 21.4), (22.3, 20.9)], 5), ([(47.2, 34.9), (49.3, 33.2), (51.4, 31.4)], 5.5),
                      ([(43.6, 16.6), (44.5, 15.2)], 4.6), ([(31, 38.2), (34, 38.0), (37, 38.6)], 5)):
        s += monts(v.tous(chaine), t)
    s += dunes(v.tous([(-3, 25.6), (0.6, 24.2), (24.6, 24.4), (27.4, 25.4), (26.0, 17.0), (46.8, 26.0), (-9, 20.5), (1, 18.6), (11, 17.2), (27, 18.6)]))
    route = courbe(v.tous([(41.0, 23.4), (39.4, 26.6), (36.6, 29.4), (32.4, 30.5), (26.5, 30.0), (20.0, 29.9), (13.6, 31.2), (8.0, 33.0), (2.2, 34.1), (-3.0, 33.8), (-6.9, 32.7)]), 20)
    bec = len(route) - 26
    s += plein(trait(route[:bec - 3], 14, 62), EMERAUDE) + plein(trait(route[bec:], 14, 62), OR)
    s += nom(v(9.5, 26.4), "Afrique du Nord", 17) + nom(v(48.4, 20.4), "Moyen-Orient", 15) + mer(v(27.4, 33.35), "Méditerranée", 11.5)
    return svg(s + chameau(*v(13.0, 19.0), 36))


def petra(_cotes=None) -> str:
    """Le Trésor de Pétra, vu du fond du défilé."""
    clair, demi, ombre, noir, lumiere, relief = "#EDA98A", "#D98A6A", "#8A3B2B", "#5E2318", "#F8D3B8", "#C67857"
    ombre2, cx, sol = "#7A3225", 200, 212

    def bloc(x0, y0, x1, y1, a=clair, b=demi):
        """De la pierre taillée : claire à gauche de l'axe, plus foncée à droite."""
        s = plein(f"M{x0} {y0}H{min(x1, cx)}V{y1}H{x0}Z", a) if x0 < cx else ""
        return s + (plein(f"M{max(x0, cx)} {y0}H{x1}V{y1}H{max(x0, cx)}Z", b) if x1 > cx else "")

    def colonne(x, y0, y1, w):
        s = ""
        for g, couleur in ((-1, lumiere), (1, clair)):
            s += plein(f"M{x + g * w / 2} {y0 + 7}H{x}V{y1 - 3}H{x + g * w / 2}Z", couleur)
            s += plein(f"M{x + g * w / 2} {y0 + 7.4}L{x + g * w * .86:.1f} {y0 + 2}H{x}V{y0 + 7.4}Z", couleur)
        return s + plein(f"M{x - w * .95:.1f} {y0}H{x + w * .95:.1f}V{y0 + 2.2}H{x - w * .95:.1f}Z", clair) + plein(f"M{x - w * .8:.1f} {y1 - 3.2}H{x + w * .8:.1f}V{y1}H{x - w * .8:.1f}Z", clair)

    def couches(paroi, x0, x1, couleurs, graine):
        """Les couches du grès, qui s'écartent en venant vers nous."""
        r, s, y = random.Random(graine), "", -60
        xs = [x0 + (x1 - x0) * i / 5 for i in range(6)]
        au = lambda x, yy: 176 + (yy - 176) * (1 + .62 * (abs(x - 200) - 90) / 110)
        while y < 300:
            h, k, a, e = r.uniform(6, 14), r.choice(couleurs), [r.uniform(-5, 5) for _ in xs], [r.uniform(-2, 2) for _ in xs]
            haut = courbe([(x, au(x, y + a[i])) for i, x in enumerate(xs)])
            bas = courbe([(x, au(x, y + h + a[i] + e[i])) for i, x in enumerate(xs)])
            s += plein(haut + bas[::-1], k)
            y += h + r.uniform(4, 11)
        return f'<g clip-path="url(#{paroi})">{s}</g>'

    # Le ciel, la falaise, et la niche creusée pour la façade.
    s = f'<rect width="{L}" height="{H}" fill="{MER}"/>' + "".join(losange(x, y, r) for x, y, r in ((168, 6, 1.6), (236, 7, 2.2)))
    crete = courbe([(60, 30), (100, 24), (124, 27), (139, 15), (158, 19), (181, 11), (205, 14), (228, 8), (247, 19), (262, 16), (284, 25), (312, 21), (340, 30)], 10)
    s += plein(crete + [(340, 240), (60, 240)], "#C96A4C")
    for y, k in ((40, "#BE6044"), (66, "#D27A5B"), (96, "#BE6044"), (131, "#D27A5B"), (160, "#BE6044"), (188, "#D27A5B")):
        r = random.Random(y)
        q = courbe([(90 + 44 * i, y + r.uniform(-5, 5)) for i in range(6)])
        s += plein(q + [(x, yy + 5 + 3 * math.sin(x / 19)) for x, yy in q[::-1]], k)
    s += plein(f"M134 36Q134 30 140 30H260Q266 30 266 36V{sol}H134Z", "#B4573C") + plein(f"M{cx} 30H260Q266 30 266 36V{sol}H{cx}Z", "#A24A33")
    # L'étage du bas : six colonnes, le portique dans l'ombre, la porte, le fronton.
    y0, y1 = 128, sol
    s += bloc(140, y0 + 10, 260, y1) + bloc(163, y0 + 12, 237, y1, ombre, ombre2) + bloc(191, y1 - 46, 209, y1, noir, "#4A1A12") + plein(f"M188 {y1 - 49}H212V{y1 - 45.5}H188Z", demi)
    s += plein(f"M145.5 {y1 - 44}H158V{y1 - 8}H145.5Z", demi) + plein(f"M242 {y1 - 44}H254.5V{y1 - 8}H242Z", relief)
    s += "".join(colonne(x, y0 + 11, y1 - 4, 6.4) for x in (143, 165.5, 184.5, 215.5, 234.5, 257))
    s += bloc(138, y1 - 4, 262, y1, lumiere, clair) + bloc(136, y0 + 3, 264, y0 + 11) + bloc(134.5, y0, 265.5, y0 + 3.4, lumiere, clair)
    s += plein(f"M160 {y0}L200 {y0 - 17}L240 {y0}Z", clair) + plein(f"M200 {y0 - 17}L240 {y0}H200Z", demi) + plein(f"M171 {y0 - 1.6}L200 {y0 - 13}L229 {y0 - 1.6}Z", ombre, ' opacity=".55"')
    s += losange(200, y0 - 5.4, 3.2, lumiere, clair, 0)
    # L'étage du haut : deux pavillons sous un demi-fronton, et au milieu la rotonde et son urne.
    h0, h1 = 62, y0 - 15
    s += bloc(140, h1, 161, y0) + bloc(239, h1, 260, y0) + plein(f"M161 {h1}H178L161 {y0 - 1}Z", clair) + plein(f"M239 {h1}H222L239 {y0 - 1}Z", demi)
    s += bloc(140, h0 + 10, 260, h1, ombre, ombre2) + bloc(138, h1 - 3, 262, h1 + 1.5, lumiere, clair)
    for g, mur, pierre, arete in ((-1, demi, clair, lumiere), (1, relief, demi, clair)):
        a, b = sorted((cx + g * 58, cx + g * 33))
        s += plein(f"M{a + 4} {h0 + 16}H{b - 4}V{h1 - 3}H{a + 4}Z", mur) + plein(f"M{(a + b) / 2 - 4} {h0 + 22}H{(a + b) / 2 + 4}V{h1 - 6}H{(a + b) / 2 - 4}Z", ombre)
        s += colonne(cx + g * 55, h0 + 11, h1 - 3, 5.4) + colonne(cx + g * 36.5, h0 + 11, h1 - 3, 5.4)
        s += plein(f"M{a - 2} {h0 + 5}H{b + 2}V{h0 + 11.5}H{a - 2}Z", pierre) + plein(f"M{a - 3} {h0 + 3}H{b + 3}V{h0 + 5.6}H{a - 3}Z", arete)
        loin, pres = cx + g * 61, cx + g * 31
        s += plein(f"M{loin} {h0 + 3}L{pres} {h0 - 10}V{h0 + 3}Z", pierre) + plein(f"M{loin} {h0 + 3}L{pres} {h0 - 10}V{h0 - 7.4}L{cx + g * 55} {h0 + 3}Z", arete)
    s += bloc(184, h0 + 12, 216, h1 - 3, demi, relief) + bloc(193, h0 + 20, 207, h1 - 3, ombre, ombre2) + colonne(185.5, h0 + 10, h1 - 3, 5.4) + colonne(214.5, h0 + 10, h1 - 3, 5.4)
    s += bloc(180, h0 + 4, 220, h0 + 11) + bloc(178.5, h0 + 2, 221.5, h0 + 4.6, lumiere, clair)
    u = h0 - 17.6
    for g, toit, urne in ((-1, clair, lumiere), (1, demi, clair)):
        x = lambda d: cx + g * d
        s += plein(f"M{x(19)} {h0 + 2}Q{x(10)} {h0 - 3} {x(4.5)} {h0 - 15}H{cx}V{h0 + 2}Z", toit)
        s += plein(f"M{cx} {u}H{x(2.5)}Q{x(6.5)} {u - 5} {x(5.5)} {u - 9}Q{x(4.5)} {u - 11.5} {x(2)} {u - 12}V{u - 14.5}H{cx}Z", urne)
    s += plein(f"M194 {h0 - 15}H206V{u}H194Z", lumiere)
    # Le sable, puis les deux parois du défilé, la gauche plus claire.
    s += plein(f"M0 {sol}H400V240H0Z", "#EBC790") + plein(f"M136 {sol}H264L282 220H150Z", "#D9B074") + dunes([(236, 229), (268, 234), (196, 232)], "#D3A768")
    gauche = courbe([(133, -8), (121, 14), (123, 40), (113, 70), (116, 104), (106, 136), (109, 170), (101, 204), (92, 226), (84, 248)], 10)
    droite = courbe([(262, -8), (281, 16), (284, 46), (292, 72), (288, 108), (297, 140), (294, 172), (304, 206), (314, 228), (322, 248)], 10)
    g, d = chemin(gauche + [(-6, 246), (-6, -6)]), chemin(droite + [(406, 246), (406, -6)])
    s += plein(g, "#7A3022") + couches("gauche", -10, 130, ["#8F3E2C", "#A04A33", "#6A271B", "#B4573C"], 4)
    s += plein(d, "#64251A") + couches("droite", 270, 410, ["#77301F", "#863A28", "#551D13", "#94442F"], 9)
    s += ligne(gauche, "#D9775A", 2.2) + ligne(droite, "#B4573C", 2.2) + ligne("M128 233.5H176", "#C99F62", 3) + chameau(150, 235, 46)
    return svg(s, f'<clipPath id="gauche"><path d="{g}"/></clipPath><clipPath id="droite"><path d="{d}"/></clipPath>')


def main() -> None:
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    cotes = anneaux(Path(sys.argv[1]))
    for dessin in (petra, traces, voyage):
        (SORTIE / f"{dessin.__name__}.svg").write_text(dessin(cotes), encoding="utf-8")
        print(dessin.__name__)


if __name__ == "__main__":
    main()
