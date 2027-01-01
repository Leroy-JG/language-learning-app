#!/usr/bin/env python3
"""La bouche en coupe du cours « L'alphabet arabe » : une seule tête, où la langue, l'épiglotte et les cordes vocales bougent.

    python3 tools/lire/bouche.py              écrit app/src/main/assets/content/lire/bouche.json
    python3 tools/lire/bouche.py --planche F   dessine en plus toutes les positions dans une page HTML, à contrôler à l'œil

Dessin fait pour Loura. Les proportions ont été contrôlées sur deux modèles anatomiques du conduit vocal, sans rien en copier
(docs/alphabet.md § 9). La langue est une courbe fermée de 15 points, les mêmes pour toutes les positions : l'app passe de l'une à
l'autre en déplaçant ces points.
"""
import argparse
import json
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent.parent
SORTIE = RACINE / "app/src/main/assets/content/lire/bouche.json"
CADRE = [1000, 860]

# ---- Ce qui ne bouge pas (tracés SVG)
FIXE = {
    # Le profil : nez, lèvre du haut, lèvre du bas, menton, cou.
    "tete": "M262 0 C250 62 150 122 84 182 C52 212 50 250 84 262 C112 272 142 260 164 274 C178 284 170 306 160 324 C152 340 138 348 124 362 "
            "C100 384 98 418 122 434 C146 448 184 446 206 436 L214 500 C190 484 150 478 130 494 C106 514 114 546 142 560 C164 572 168 592 156 616 "
            "C136 656 138 712 180 738 C236 770 344 756 424 786 C468 804 484 826 488 860 L1000 860 L1000 0 Z",
    # Les vertèbres du cou, à peine marquées.
    "vertebres": "M872 356 C900 350 950 350 976 356 C986 382 986 418 976 444 C950 450 900 450 872 444 C864 418 864 382 872 356 Z "
                 "M868 474 C896 468 946 468 972 474 C982 500 982 536 972 562 C946 568 896 568 868 562 C860 536 860 500 868 474 Z "
                 "M862 592 C890 586 940 586 966 592 C976 618 976 654 966 680 C940 686 890 686 862 680 C854 654 854 618 862 592 Z "
                 "M856 710 C884 704 934 704 960 710 C970 736 970 772 960 798 C934 804 884 804 856 798 C848 772 848 736 856 710 Z",
    # L'air : la bouche, la gorge et la trachée, d'un seul tenant.
    "air": "M60 430 L122 434 C146 448 184 446 206 436 C216 430 220 414 222 396 L268 402 C284 398 292 384 306 370 C336 338 380 306 440 296 "
           "C500 287 570 290 622 306 C672 322 700 350 712 392 C718 416 716 440 730 450 C746 458 758 442 760 420 C762 390 764 352 776 330 "
           "L798 330 C812 420 812 560 802 660 C796 700 780 716 776 750 L772 860 L668 860 L666 770 C662 730 640 706 640 680 C600 690 520 690 460 670 "
           "C400 650 330 640 296 606 L284 566 L226 560 C222 540 222 520 214 500 C190 484 150 478 130 494 L60 500 Z",
    "nez": "M172 262 C190 206 214 150 262 96 C330 60 470 44 590 62 C690 78 760 120 790 190 C800 236 800 280 796 306 C774 292 742 276 700 262 "
           "C620 238 470 232 372 246 C300 256 226 268 206 282 C188 284 174 276 172 262 Z",
    # Le palais dur (l'os), puis le voile du palais et la luette.
    "os": "M250 330 C262 300 300 284 372 272 C450 260 560 262 618 276 C622 284 618 290 606 290 C560 276 480 274 430 284 C376 296 336 324 304 358 "
          "C284 376 262 372 252 356 C248 346 248 338 250 330 Z",
    "voile": "M612 268 C680 270 742 288 786 308 C798 314 800 330 790 336 C776 344 768 368 764 400 C762 428 758 452 740 456 C722 458 716 436 712 402 "
             "C704 354 672 322 612 304 C604 296 604 274 612 268 Z",
    "levre_haut": "M124 362 C100 384 98 418 122 434 C146 448 184 446 206 436 C214 418 208 396 190 382 C170 368 146 360 124 362 Z",
    "levre_bas": "M130 494 C106 514 114 546 142 560 C168 556 196 540 214 500 C190 484 150 478 130 494 Z",
    "machoire": "M238 598 C262 590 284 606 290 634 C296 668 282 706 256 712 C226 716 206 688 210 654 C212 628 220 604 238 598 Z",
    "dent_haut": "M222 386 C234 378 256 380 268 394 C268 424 258 454 240 464 C230 468 224 458 222 440 C220 424 220 404 222 386 Z",
    "dent_bas": "M226 570 C224 546 228 516 240 506 C250 500 258 510 264 524 C272 542 280 558 286 578 C270 588 240 586 226 570 Z",
}

# ---- La langue : 15 points, de la base sous la pointe jusqu'au plancher de la bouche, en passant par la pointe, le dos et la racine.
REPOS = [(322, 612), (296, 574), (286, 540), (312, 508), (376, 484), (456, 462), (540, 456), (620, 474), (680, 522), (706, 586), (700, 640),
         (664, 684), (570, 704), (460, 690), (376, 660)]
LANGUES = {
    "repos": REPOS,
    # ث ذ : la pointe passe juste sous les dents du haut.
    "entre_dents": [(330, 604), (272, 550), (208, 494), (240, 470), (344, 474), (446, 460), (540, 458), (622, 478), (680, 526), (706, 588), (700, 640),
                    (664, 684), (570, 704), (460, 690), (380, 656)],
    # ر : la pointe se lève derrière les dents du haut.
    "pointe_levee": [(352, 604), (316, 536), (286, 462), (296, 402), (352, 420), (430, 462), (532, 472), (620, 486), (682, 530), (706, 588), (700, 640),
                     (664, 684), (570, 704), (464, 690), (392, 656)],
    # خ غ : l'arrière de la langue monte vers le voile du palais.
    "arriere_haut": [(330, 616), (308, 584), (302, 554), (330, 524), (394, 494), (476, 452), (566, 402), (648, 380), (706, 420), (724, 500), (712, 600),
                     (668, 682), (570, 704), (464, 692), (382, 664)],
    # ق : l'arrière de la langue se colle tout au fond, contre la luette.
    "luette": [(330, 618), (310, 590), (306, 562), (336, 534), (402, 508), (486, 474), (576, 432), (668, 396), (734, 424), (752, 504), (730, 600),
               (674, 682), (574, 704), (466, 692), (384, 664)],
    # ح ع : la racine de la langue recule, la gorge se serre.
    "gorge_serree": [(332, 616), (310, 586), (304, 554), (330, 526), (394, 504), (474, 488), (560, 482), (642, 498), (710, 540), (764, 606), (752, 654),
                     (692, 688), (580, 704), (466, 692), (384, 664)],
    # س, puis ت د : la même pointe que les lettres lourdes, la langue à plat.
    "plate_s": [(330, 612), (292, 566), (268, 512), (288, 446), (356, 440), (446, 438), (540, 446), (622, 472), (682, 524), (706, 588), (700, 640),
                (664, 684), (570, 704), (462, 690), (380, 660)],
    "plate_t": [(344, 606), (306, 540), (278, 470), (274, 406), (336, 404), (436, 428), (536, 446), (622, 474), (682, 524), (706, 588), (700, 640),
                (664, 684), (570, 704), (464, 690), (386, 658)],
    # ك : l'arrière de la langue contre le voile du palais, plus en avant que ق.
    "palais": [(330, 616), (308, 584), (302, 554), (330, 520), (396, 484), (478, 432), (558, 362), (632, 316), (694, 348), (722, 450), (710, 590),
               (668, 682), (570, 704), (464, 692), (382, 664)],
    # ص : la pointe comme pour un « s », le milieu se creuse, l'arrière se lève.
    "creuse_s": [(330, 612), (292, 566), (268, 512), (288, 446), (350, 446), (440, 470), (536, 448), (630, 424), (704, 462), (734, 540), (722, 620),
                 (674, 684), (572, 704), (464, 692), (382, 660)],
    # ط ض : la pointe collée derrière les dents du haut, l'arrière levé.
    "creuse_t": [(344, 606), (306, 540), (278, 470), (274, 406), (330, 410), (430, 462), (532, 450), (628, 424), (704, 462), (734, 540), (722, 620),
                 (674, 684), (572, 704), (466, 692), (388, 658)],
    # ظ : la pointe au bord des dents, l'arrière levé.
    "creuse_dents": [(330, 604), (272, 550), (208, 494), (240, 468), (340, 466), (436, 476), (534, 450), (630, 424), (704, 462), (734, 540), (722, 620),
                     (674, 684), (572, 704), (464, 692), (380, 656)],
}
EPIGLOTTE = {
    "repos": [(664, 690), (690, 640), (716, 596), (728, 600), (722, 646), (694, 704)],
    "gorge_serree": [(680, 696), (724, 664), (762, 622), (772, 632), (758, 676), (708, 712)],
}

# ---- Le chemin de l'air, de la trachée aux lèvres.
BAS = [(720, 860), (720, 790)]
AIR = {
    "repos": [*BAS, (742, 690), (756, 590), (742, 500), (676, 420), (590, 378), (470, 374), (370, 412), (290, 462), (220, 478), (60, 466)],
    "entre_dents": [*BAS, (742, 690), (756, 590), (742, 500), (676, 420), (590, 376), (470, 372), (370, 408), (296, 440), (236, 464), (60, 466)],
    "arriere_haut": [*BAS, (748, 690), (764, 590), (758, 490), (708, 398), (640, 346), (540, 340), (430, 376), (330, 440), (220, 478), (60, 466)],
    "gorge_serree": [*BAS, (766, 690), (786, 622), (766, 520), (692, 432), (590, 384), (470, 380), (370, 416), (290, 462), (220, 478), (60, 466)],
    "plate": [*BAS, (742, 690), (756, 590), (742, 500), (676, 420), (590, 372), (470, 364), (370, 386), (300, 408), (236, 474), (60, 466)],
    "creuse": [*BAS, (752, 690), (768, 590), (752, 490), (686, 392), (590, 370), (470, 386), (370, 400), (300, 410), (236, 474), (60, 466)],
}

# ---- Ce que montre chaque lettre.
#   voix : la gorge vibre ; geste : « souffle » (l'air passe), « arret » (il est bloqué puis lâché), « tape » (la pointe bat) ;
#   zones : où ça se passe [x, y, rayon] ; mot : où ça se passe, dit sous le dessin quand il est seul (l'indice d'une carte).
LETTRES = {
    "ث": dict(langue="entre_dents", air="entre_dents", geste="souffle", voix=False, zones=[(232, 474, 46)], mot="entre les dents"),
    "ذ": dict(langue="entre_dents", air="entre_dents", geste="souffle", voix=True, zones=[(232, 474, 46)], mot="entre les dents"),
    "ر": dict(langue="pointe_levee", air="repos", geste="tape", voix=True, zones=[(296, 396, 46)], mot="derrière les dents"),
    "خ": dict(langue="arriere_haut", air="arriere_haut", geste="souffle", voix=False, zones=[(712, 398, 52)], mot="au fond du palais"),
    "غ": dict(langue="arriere_haut", air="arriere_haut", geste="souffle", voix=True, zones=[(712, 398, 52)], mot="au fond du palais"),
    "ق": dict(langue="luette", air="arriere_haut", geste="arret", voix=None, zones=[(738, 436, 50)], mot="contre la luette"),
    "ح": dict(langue="gorge_serree", air="gorge_serree", geste="souffle", voix=False, zones=[(784, 622, 52)], mot="au milieu de la gorge"),
    "ع": dict(langue="gorge_serree", air="gorge_serree", geste="souffle", voix=True, zones=[(784, 622, 52)], mot="au milieu de la gorge"),
    "ه": dict(langue="repos", air="repos", geste="souffle", voix=False, zones=[(720, 776, 56)], mot="en bas de la gorge"),
    "ء": dict(langue="repos", air="repos", geste="arret", voix=None, zones=[(720, 776, 56)], mot="en bas de la gorge"),
    "س": dict(langue="plate_s", air="plate", geste="souffle", voix=False, zones=[(278, 440, 44)], mot="la langue à plat"),
    "ت": dict(langue="plate_t", air="plate", geste="arret", voix=False, zones=[(276, 402, 44)], mot="la langue à plat"),
    "د": dict(langue="plate_t", air="plate", geste="arret", voix=True, zones=[(276, 402, 44)], mot="la langue à plat"),
    "ك": dict(langue="palais", air="arriere_haut", geste="arret", voix=False, zones=[(652, 332, 50)], mot="contre le palais"),
    "ص": dict(langue="creuse_s", air="creuse", geste="souffle", voix=False, zones=[(278, 440, 44), (690, 440, 52)], mot="l'arrière de la langue se lève"),
    "ض": dict(langue="creuse_t", air="creuse", geste="arret", voix=True, zones=[(276, 402, 44), (690, 440, 52)], mot="l'arrière de la langue se lève"),
    "ط": dict(langue="creuse_t", air="creuse", geste="arret", voix=None, zones=[(276, 402, 44), (690, 440, 52)], mot="l'arrière de la langue se lève"),
    "ظ": dict(langue="creuse_dents", air="creuse", geste="souffle", voix=True, zones=[(232, 474, 44), (690, 440, 52)], mot="l'arrière de la langue se lève"),
}


def boucle(p: list, tension: float = 1 / 6) -> str:
    """Courbe fermée qui passe par tous les points (Catmull-Rom)."""
    n = len(p)
    s = f"M{p[0][0]} {p[0][1]}"
    for i in range(n):
        a, b, c, d = p[i - 1], p[i], p[(i + 1) % n], p[(i + 2) % n]
        c1 = (b[0] + (c[0] - a[0]) * tension, b[1] + (c[1] - a[1]) * tension)
        c2 = (c[0] - (d[0] - b[0]) * tension, c[1] - (d[1] - b[1]) * tension)
        s += f" C{c1[0]:.1f} {c1[1]:.1f} {c2[0]:.1f} {c2[1]:.1f} {c[0]} {c[1]}"
    return s + "Z"


def ligne(p: list, tension: float = 1 / 6) -> str:
    """Courbe ouverte qui passe par tous les points."""
    q = [p[0], *p, p[-1]]
    s = f"M{p[0][0]} {p[0][1]}"
    for i in range(1, len(q) - 2):
        a, b, c, d = q[i - 1], q[i], q[i + 1], q[i + 2]
        s += (f" C{b[0] + (c[0] - a[0]) * tension:.1f} {b[1] + (c[1] - a[1]) * tension:.1f} "
              f"{c[0] - (d[0] - b[0]) * tension:.1f} {c[1] - (d[1] - b[1]) * tension:.1f} {c[0]} {c[1]}")
    return s


def cordes(ecart: float) -> str:
    """Les cordes vocales : deux replis qui se rapprochent dans la trachée ; [ecart] de 0 (collés) à 1 (ouverts)."""
    m, e = 720, 4 + 34 * ecart
    return (f"M664 750 C676 752 {m - e - 14} 758 {m - e} 770 C{m - e + 2} 776 {m - e - 6} 782 {m - e - 20} 784 C690 788 676 792 664 800 Z "
            f"M778 750 C766 752 {m + e + 14} 758 {m + e} 770 C{m + e - 2} 776 {m + e + 6} 782 {m + e + 20} 784 C750 788 766 792 778 800 Z")


NOMS = [("lèvres", 28, 330, 108, 392), ("dents", 60, 620, 228, 548), ("palais", 480, 392, 480, 300), ("luette", 846, 262, 748, 430),
        ("gorge", 868, 590, 806, 560), ("cordes vocales", 850, 720, 770, 772)]


def dessin(lettre: str | None, nuit: bool, noms: bool = False) -> str:
    F = FIXE
    d = LETTRES.get(lettre, dict(langue="repos", air=None, geste=None, voix=None, zones=[], mot=""))
    fond, encre = ("#1A221D", "#fff") if nuit else ("#FFFDF8", "#2B2A26")
    ep = EPIGLOTTE.get(d["langue"], EPIGLOTTE["repos"])
    s = f'''<svg viewBox="0 0 1000 860" style="background:{fond}"><path d="{F['tete']}" fill="#E8C6A2"/><path d="{F['vertebres']}" fill="#F3DFC6"/>
<path d="{F['nez']}" fill="#F3DFC6"/><path d="{F['air']}" fill="{fond}"/><path d="{F['machoire']}" fill="#F6E9D6"/><path d="{F['os']}" fill="#F6E9D6"/>'''
    for x, y, r in d["zones"]:
        s += f'<circle cx="{x}" cy="{y}" r="{r}" fill="#E5BE5C" opacity=".55"/>'
    s += f'''<path d="{boucle(LANGUES[d['langue']])}" fill="#C4533F"/><path d="{F['voile']}" fill="#D98E7A"/><path d="{boucle(ep)}" fill="#D98E7A"/>
<path d="{cordes(0 if lettre == 'ء' else .28 if d['voix'] else 1)}" fill="#D98E7A"/>
<path d="{F['levre_haut']}" fill="#C97868"/><path d="{F['levre_bas']}" fill="#C97868"/>
<path d="{F['dent_haut']}" fill="#fff" stroke="#C9B69B" stroke-width="3"/><path d="{F['dent_bas']}" fill="#fff" stroke="#C9B69B" stroke-width="3"/>'''
    if d["air"]:
        s += f'<path d="{ligne(AIR[d["air"]])}" fill="none" stroke="#2F6DA8" stroke-width="13" stroke-linecap="round" stroke-dasharray="2 30"/>'
    for x, y, r in d["zones"]:
        s += f'<circle cx="{x}" cy="{y}" r="{r}" fill="none" stroke="#E0A92E" stroke-width="9"/>'
    if d["voix"]:
        s += "".join(f'<path d="M{640 - k * 26} {742 - k * 6} q{-20 - k * 4} {30 + k * 6} 0 {60 + k * 12}" fill="none" stroke="#0B7A4B" stroke-width="10" stroke-linecap="round"/>' for k in range(3))
    if noms:
        for t, x, y, x2, y2 in NOMS:
            s += f'<line x1="{x + (0 if x > 700 else 50)}" y1="{y - 10}" x2="{x2}" y2="{y2}" stroke="{encre}" stroke-width="3"/><text x="{x}" y="{y}" font-size="40" fill="{encre}">{t}</text>'
        s += '<text x="470" y="600" font-size="44" fill="#fff" font-weight="700">langue</text>'
    return s + "</svg>"


def planche(fichier: Path) -> None:
    cases = [f"<div><b>les noms</b>{dessin(None, False, True)}</div>", f"<div><b>nuit</b>{dessin('ص', True)}</div>"]
    cases += [f"<div><b>{l}</b> {v['mot']}{dessin(l, False)}</div>" for l, v in LETTRES.items()]
    fichier.write_text('<!doctype html><meta charset="utf-8"><style>body{margin:0;display:grid;grid-template-columns:repeat(4,1fr);gap:6px;font:16px sans-serif;background:#fff}'
                       "div{border:1px solid #ddd}svg{display:block;width:100%}</style>" + "".join(cases), encoding="utf-8")


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--planche", type=Path)
    a = p.parse_args()
    SORTIE.parent.mkdir(parents=True, exist_ok=True)
    donnees = {"cadre": CADRE, "fixe": FIXE, "langues": LANGUES, "epiglotte": EPIGLOTTE, "air": AIR, "lettres": LETTRES}
    SORTIE.write_text(json.dumps(donnees, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    if a.planche:
        planche(a.planche)


if __name__ == "__main__":
    main()
