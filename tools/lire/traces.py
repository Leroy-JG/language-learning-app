#!/usr/bin/env python3
"""Le tracé de chaque lettre, dans l'ordre et dans le sens où on l'écrit, pour le cours « L'alphabet arabe » (docs/alphabet.md).

    python3 tools/lire/traces.py              écrit app/src/main/assets/content/lire/traces.json
    python3 tools/lire/traces.py --planches D  dessine en plus chaque tracé (départ, numéros, flèches), à contrôler à l'œil

Le contour vient de la police de l'app (Noto Naskh), forme par forme, telle que le téléphone l'affiche. Le milieu du trait est calculé
(squelette) ; l'ordre et le sens sont écrits ici, à la main, puis vérifiés forme par forme sur la planche fléchée du calligraphe Mamoun
Sakkal, en naskh elle aussi (docs/alphabet.md § 9). En général : la boucle tourne dans le sens des aiguilles d'une montre, un trait debout
se fait de haut en bas (de bas en haut quand la lettre est attachée à celle d'avant), le petit trait du kāf, la barre du ṭāʾ et la hamza
viennent après le corps, les points toujours à la fin.

Bibliothèques : fonttools, uharfbuzz, numpy, scipy, scikit-image, networkx (et Pillow pour les planches).
"""
import argparse
import json
from pathlib import Path

import networkx as nx
import numpy as np
import uharfbuzz as hb
from fontTools.pens.recordingPen import DecomposingRecordingPen, RecordingPen
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.svgLib.path import parse_path
from fontTools.ttLib import TTFont
from scipy.ndimage import distance_transform_edt, gaussian_filter, gaussian_filter1d
from scipy.spatial import cKDTree
from skimage.draw import polygon2mask
from skimage.measure import approximate_polygon, find_contours
from skimage.morphology import skeletonize

RACINE = Path(__file__).resolve().parent.parent.parent
POLICE = RACINE / "app/src/main/res/font/noto_naskh_arabic_regular.ttf"
SORTIE = RACINE / "app/src/main/assets/content/lire/traces.json"
Z = "\u200d"  # liant sans chasse : donne la forme attachée
MODELES = {"seule": "{0}", "debut": "{0}" + Z, "milieu": Z + "{0}" + Z, "fin": Z + "{0}"}
ORPHELINES = "ادذرزو"

# Un point : (x, y) rejoint par le squelette ; « r » : point exact (un bout de trait coupé net) ; « c » : la plume repart en arrière.
R, C = "r", "c"
CORPS = {
    # ---- seule
    "uni0627": [[(137, -662, R), (117, -585), (126, -60), (125, -8, R)]],
    "uni066E": [[(686, -408, R), (663, -322), (697, -200), (690, -140), (350, -40), (95, -180), (97, -250), (97, -279, R)]],
    "uni062D": [[(84, -262, R), (190, -340), (380, -275), (525, -272), (585, -272, R, C), (525, -272), (383, -272), (360, -232), (120, 50), (350, 245),
                 (580, 200), (612, 195, R)]],
    "uni062F": [[(272, -388, R), (258, -325), (343, -130), (338, -82), (160, -40), (60, -75), (52, -112, R)]],
    "uni0631": [[(258, -337, R), (240, -265), (314, -60), (120, 160), (25, 142), (-8, 138, R)]],
    "uni0633": [[(922, -335, R), (900, -255), (935, -70), (890, -42), (715, -80), (745, -225), (775, -246, R, C), (745, -225), (715, -80), (600, -40),
                 (512, -40), (476, -140), (499, -226, R, C), (476, -140), (508, -45), (515, 50), (250, 217), (92, 60), (100, -20), (106, -47, R)]],
    "uni0635": [[(552, -64), (575, -105), (865, -312), (1018, -180), (715, -38), (552, -62), (500, -64), (474, -140), (498, -226, R, C), (474, -140),
                 (500, -62), (512, 40), (245, 217), (92, 60), (100, -20), (106, -47, R)]],
    "uni0637": [[(222, -54), (245, -100), (288, -180), (540, -312), (690, -190), (400, -38), (222, -52), (85, -92), (56, -104, R)],
                [(262, -665, R), (239, -560), (284, -180)]],
    "uni0639": [[(352, -390, R), (235, -420), (115, -360), (108, -280), (235, -160), (310, -175), (440, -238), (458, -268, R, C), (440, -238), (310, -175),
                 (235, -160), (210, -110), (133, 60), (365, 243), (590, 200), (616, 193, R)]],
    "uni06A1": [[(752, -255), (720, -245), (600, -210), (515, -300), (560, -410), (625, -435), (745, -310), (755, -255), (775, -180), (765, -130), (350, -40),
                 (95, -180), (97, -250), (98, -279, R)]],
    "uni066F": [[(555, -90), (515, -78), (400, -42), (295, -140), (360, -280), (415, -295), (548, -150), (557, -90), (570, -20), (560, 60), (270, 218), (90, 80),
                 (100, -20), (106, -47, R)]],
    "kafDotlessar": [[(445, -665, R), (425, -560), (478, -130), (475, -85), (430, -50), (200, -40), (75, -47), (30, -52, R)]],
    "miniKehehar": [[(124, -369, R), (90, -380), (35, -320), (60, -292), (125, -278), (20, -205), (0, -214, R)]],
    "uni0644": [[(462, -662, R), (440, -560), (512, -20), (505, 60), (250, 217), (95, 60), (102, -20), (107, -47, R)]],
    "uni0645": [[(122, -203, R), (140, -230), (245, -302), (385, -165), (391, -140), (385, -98), (365, -92), (130, -70), (92, -35), (88, 0), (112, 220), (118, 285, R)]],
    "uni06BA": [[(498, -225, R), (473, -140), (515, 30), (505, 70), (250, 217), (92, 60), (100, -20), (107, -47, R)]],
    "uni0648": [[(392, -82), (345, -72), (245, -45), (140, -130), (215, -280), (262, -295), (378, -160), (393, -82), (397, -40), (200, 160), (75, 135), (44, 122, R)]],
    "uni0649": [[(574, -266, R), (545, -278), (505, -295), (325, -95), (430, -12), (565, 42), (250, 217), (92, 60), (100, -20), (106, -47, R)]],
    "uni06D5": [[(168, -378, R), (200, -334), (225, -322), (328, -175), (320, -108), (200, -45), (95, -130), (100, -190), (180, -308), (200, -330)]],
    "uni0621": [[(297, -168, R), (302, -205), (245, -242), (120, -135), (180, -35), (300, -45), (400, -57, R, C), (300, -45), (180, -35), (165, -13), (90, 5), (62, 14, R)]],
    # ---- au début d'un mot
    "uni066E.init": [[(186, -372, R), (163, -290), (196, -150), (190, -100), (110, -55), (40, -42), (0, -37, R)]],
    "uni066E.init.wide": [[(253, -372, R), (232, -290), (265, -150), (258, -95), (150, -52), (40, -42), (0, -37, R)]],
    "uni062D.init": [[(85, -235, R), (185, -296), (420, -178), (430, -160), (530, -153), (582, -152, R, C), (530, -153), (430, -160), (405, -130), (200, -55), (40, -38),
                      (0, -37, R)]],
    "uni0633.init": [[(570, -340, R), (545, -255), (580, -110), (572, -65), (535, -42), (360, -80), (400, -235), (420, -245, R, C), (400, -235), (360, -80), (240, -40),
                      (115, -63), (165, -170), (187, -180, R, C), (165, -170), (115, -63), (40, -45), (0, -37, R)]],
    "uni0635.init": [[(228, -68), (245, -110), (535, -312), (692, -190), (400, -38), (230, -65), (135, -90), (165, -175), (184, -190, R, C), (165, -175), (135, -90), (40, -47),
                      (0, -37, R)]],
    "uni0637.init": [[(122, -45), (128, -100), (178, -178), (430, -322), (583, -200), (400, -75), (122, -42), (40, -38), (0, -37, R)],
                     [(150, -668, R), (127, -560), (172, -180)]],
    "uni0639.init": [[(353, -288, R), (330, -305), (230, -330), (108, -272), (98, -190), (150, -108), (170, -65), (230, -62), (430, -98), (468, -118, R, C), (430, -98),
                      (230, -62), (170, -62), (150, -45), (40, -38), (0, -37, R)]],
    "uni06A1.init": [[(325, -238), (295, -228), (175, -195), (85, -270), (130, -395), (195, -420), (318, -290), (327, -238), (345, -170), (335, -110), (200, -55), (40, -38),
                      (0, -37, R)]],
    "uni0643.init": [[(24, -398), (110, -358), (300, -190), (312, -150), (305, -118), (200, -65), (40, -38), (0, -37, R)],
                     [(385, -622, R), (355, -607), (50, -462), (26, -438), (22, -405)]],
    "uni0644.init": [[(125, -668, R), (98, -590), (130, -150), (122, -90), (75, -52), (25, -38), (0, -37, R)]],
    "uni0645.init": [[(125, -95), (250, -60), (330, -42), (358, -62), (368, -120), (280, -290), (135, -145), (125, -95), (90, -78), (35, -48), (0, -37, R)]],
    "uni0647.init": [[(165, -432, R), (200, -358), (248, -342), (305, -328), (425, -120), (415, -45), (380, -24), (220, -70), (207, -85), (152, -85), (140, -115), (72, -190),
                      (140, -330), (198, -357), (247, -340), (265, -230), (225, -115), (207, -85), (152, -85), (138, -62), (45, -44), (0, -37, R)]],
    # ---- au milieu d'un mot
    "uni066E.medi": [[(306, -37, R), (270, -44), (145, -87), (195, -205), (223, -220, R, C), (195, -205), (145, -87), (40, -45), (0, -37, R)]],
    "uni066E.medi.wide": [[(373, -37, R), (335, -44), (213, -88), (265, -208), (291, -220, R, C), (265, -208), (213, -88), (45, -42), (0, -37, R)]],
    "uni062D.medi": [[(680, -37, R), (640, -40), (500, -65), (452, -130), (440, -150), (415, -190), (185, -296), (85, -235, R, C), (185, -296), (415, -190), (440, -168), (530, -163),
                      (578, -160, R, C), (530, -163), (440, -168), (405, -138), (200, -55), (40, -38), (0, -37, R)]],
    "uni0633.medi": [[(676, -37, R), (640, -43), (525, -82), (580, -240), (599, -254, R, C), (580, -240), (525, -82), (430, -42), (348, -55), (400, -232), (421, -245, R, C),
                      (400, -232), (348, -55), (230, -40), (115, -63), (165, -172), (188, -180, R, C), (165, -172), (115, -63), (40, -44), (0, -37, R)]],
    "uni0635.medi": [[(792, -37, R), (755, -44), (648, -95), (400, -38), (230, -65), (245, -110), (535, -312), (692, -190), (650, -97), (400, -38), (230, -65), (135, -90),
                      (165, -175), (184, -190, R, C), (165, -175), (135, -90), (40, -47), (0, -37, R)]],
    "uni0637.medi": [[(643, -37, R), (605, -44), (510, -98), (400, -75), (122, -42), (128, -100), (178, -178), (430, -322), (583, -200), (515, -105), (400, -75), (122, -42),
                      (40, -38), (0, -37, R)], [(150, -668, R), (127, -560), (172, -180)]],
    "uni0639.medi": [[(427, -37, R), (385, -39), (265, -65), (250, -95), (210, -95), (195, -125), (90, -245), (82, -272), (220, -332), (335, -245), (265, -115), (250, -95),
                      (210, -95), (190, -75), (40, -40), (0, -37, R)]],
    "uni06A1.medi": [[(400, -37, R), (355, -39), (260, -50), (250, -67), (130, -67), (115, -100), (68, -170), (215, -330), (310, -190), (265, -105), (250, -67), (130, -67),
                      (118, -48), (40, -39), (0, -37, R)]],
    "uni0643.medi": [[(472, -37, R), (435, -45), (305, -98), (312, -150), (300, -190), (120, -352), (30, -400, R, C), (120, -352), (300, -190), (312, -150), (305, -98),
                      (270, -95), (40, -39), (0, -37, R)], [(415, -622, R), (385, -606), (50, -450), (29, -432), (28, -402)]],
    "uni0644.medi": [[(257, -37, R), (220, -45), (130, -65), (103, -585), (133, -668, R, C), (103, -585), (130, -65), (35, -44), (0, -37, R)]],
    "uni0645.medi": [[(430, -37, R), (392, -46), (340, -75), (336, -98), (300, -175), (268, -280), (232, -297), (160, -250), (90, -160), (88, -128), (105, -70), (200, -52),
                      (285, -37), (335, -72, C), (285, -37), (200, -52), (105, -70), (93, -54), (30, -42), (0, -37, R)]],
    "uni0647.medi": [[(395, -37, R), (350, -38), (282, -28), (300, 20), (345, 60), (345, 115), (240, 167), (110, 70), (100, 0), (97, -60), (120, -200), (210, -340),
                      (262, -350), (285, -200), (275, -125), (230, -88), (205, -38), (90, -35), (45, -38), (0, -37, R)]],
    # ---- à la fin d'un mot
    "uni0627.fina": [[(270, -37, R), (225, -45), (140, -85), (112, -590), (142, -668, R)]],
    "uni066E.fina": [[(833, -37, R), (790, -45), (665, -100), (712, -202), (736, -208, R, C), (712, -202), (665, -100), (350, -40), (95, -180), (97, -250), (98, -279, R)]],
    "uni062D.fina": [[(681, -37, R), (635, -42), (500, -75), (440, -175), (430, -200), (385, -252), (180, -315), (85, -262, R, C), (180, -315), (385, -252), (410, -225), (530, -228),
                      (580, -226, R, C), (530, -228), (410, -225), (375, -195), (120, 80), (320, 245), (535, 198), (565, 190, R)]],
    "uni062F.fina": [[(489, -37, R), (450, -47), (360, -87), (350, -130), (268, -335), (286, -390, R, C), (268, -335), (350, -130), (360, -87), (345, -75), (160, -40), (60, -75),
                      (52, -112, R)]],
    "uni0631.fina": [[(420, -37, R), (380, -47), (328, -55), (240, -265), (258, -337, R, C), (240, -265), (312, -80), (328, -55), (310, -35), (120, 160), (25, 142),
                      (-8, 138, R)]],
    "uni0633.fina": [[(1032, -37, R), (995, -45), (875, -82), (930, -245), (953, -254, R, C), (930, -245), (875, -82), (780, -42), (700, -55), (755, -235), (776, -247, R, C),
                      (755, -235), (700, -55), (600, -40), (512, -40), (476, -140), (498, -226, R, C), (476, -140), (508, -42), (515, 50), (250, 217), (92, 60), (100, -20),
                      (106, -47, R)]],
    "uni0635.fina": [[(1114, -37, R), (1075, -44), (970, -92), (720, -38), (552, -60), (575, -105), (865, -312), (1018, -180), (975, -95), (720, -38), (552, -60), (500, -65),
                      (474, -140), (498, -226, R, C), (474, -140), (500, -62), (512, 40), (245, 217), (92, 60), (100, -20), (106, -47, R)]],
    "uni0637.fina": [[(791, -37, R), (750, -44), (648, -95), (400, -38), (222, -50), (245, -100), (288, -180), (540, -312), (690, -190), (655, -98), (400, -38), (222, -50),
                      (85, -92), (56, -104, R)], [(262, -665, R), (239, -560), (284, -180)]],
    "uni0639.fina": [[(492, -37, R), (445, -40), (300, -72), (283, -92), (255, -95), (125, -250), (130, -295), (260, -330), (378, -250), (300, -115), (283, -92),
                      (255, -95), (130, 60), (330, 243), (505, 200), (533, 190, R)]],
    "uni06A1.fina": [[(833, -37, R), (790, -41), (680, -58), (665, -80), (565, -80), (545, -120), (500, -190), (645, -345), (740, -205), (680, -115), (665, -80), (565, -80),
                      (550, -60), (350, -40), (95, -180), (97, -250), (98, -279, R)]],
    "uni066F.fina": [[(657, -38, R), (610, -38), (560, -40), (400, -55), (295, -140), (360, -280), (415, -302), (548, -160), (562, -60), (565, -30), (560, 60), (270, 218),
                      (90, 80), (100, -20), (106, -47, R)]],
    "kafDotlessar.fina": [[(752, -37, R), (710, -44), (618, -75), (597, -590), (625, -668, R, C), (597, -590), (618, -75), (350, -40), (92, -140), (97, -195), (99, -220, R)]],
    "uni0644.fina": [[(604, -37, R), (570, -44), (515, -47), (440, -560), (462, -662, R, C), (440, -560), (505, -60), (505, 60), (250, 217), (95, 60), (102, -20), (107, -47, R)]],
    "uni0645.fina": [[(547, -37, R), (510, -48), (455, -75), (430, -150), (385, -282), (350, -297), (262, -250), (225, -222), (207, -150), (206, -115), (260, -78), (400, -37),
                      (455, -78, C), (430, -150), (385, -282), (350, -297), (262, -250), (225, -222), (165, -207), (100, -145), (90, -90), (124, 220), (130, 285, R)]],
    "uni06BA.fina": [[(602, -37, R), (565, -45), (505, -47), (473, -140), (498, -225, R, C), (473, -140), (505, -47), (515, 30), (250, 217), (92, 60), (100, -20), (107, -47, R)]],
    "uni0647.fina": [[(467, -37, R), (425, -44), (340, -90), (333, -130), (318, -312), (342, -415, R, C), (315, -318), (250, -305), (100, -175), (105, -135), (245, -85), (310, -113),
                      (333, -125)]],
    "uni0648.fina": [[(484, -38, R), (440, -38), (390, -38), (250, -50), (142, -150), (210, -285), (265, -302), (390, -130), (395, -60), (200, 160), (75, 135), (44, 122, R)]],
    "uni0649.fina": [[(706, -37, R), (665, -40), (510, -50), (500, -38), (525, 8), (625, 55), (630, 100), (290, 217), (92, 80), (100, -20), (106, -47, R)]],
    # ---- لا : la police en dessine les deux lettres à part
    "uni0644.init.rlig": [[(110, -682, R), (88, -615), (95, -480), (103, -380), (92, -300), (60, -230), (0, -150), (-80, -90), (-135, -72, R)]],
    "uni0627.fina.rlig": [[(70, -500, R), (115, -443), (145, -432), (300, -300), (360, -232), (440, -110), (445, -85), (400, -53), (250, -40), (185, -38), (142, -37, R)]],
    "uni0644.medi.rlig": [[(326, -37, R), (290, -42), (240, -52), (198, -85), (192, -200), (180, -415), (168, -585), (200, -668, R, C), (168, -585), (135, -410), (100, -250),
                           (0, -75), (-100, -38), (-225, -20), (-245, -20, R)]],
    "uni0627.fina.rlig.2": [[(70, -490, R), (115, -430), (145, -418), (225, -310), (290, -180), (313, -125), (322, -95, R)]],
    # ---- posés sur une autre lettre, une fois son corps écrit
    "uni0654": [[(112, -868, R), (107, -890), (75, -907), (40, -893), (12, -850), (13, -830), (48, -810), (62, -795), (115, -800), (136, -812, R, C), (115, -800), (62, -795),
                 (50, -778), (8, -757), (-6, -742, R)]],
    "uni0653": [[(266, -812, R), (250, -803), (160, -778), (70, -794), (5, -767), (-12, -757, R)]],
}
# La hamza de dessous est la même, plus bas.
CORPS["uni0655"] = [[(x, y + 965, *z) for x, y, *z in s] for s in CORPS["uni0654"]]
SIGNES = ("uni0653", "uni0654", "uni0655")

# Là où la main ne fait pas comme l'imprimé : attaché à la lettre d'avant, le mîm a sa boucle sous la ligne, d'un seul geste. Des points (x, y, demi-épaisseur), dans l'ordre.
A_LA_MAIN = {
    "م.milieu": [(438, -37, 37), (375, -39, 37), (318, -52, 36), (262, -82, 34), (216, -98, 33), (166, -78, 33), (124, -22, 33), (118, 42, 34), (152, 98, 35), (212, 116, 35), (268, 86, 34),
                 (290, 24, 33), (272, -44, 33), (216, -98, 33), (158, -88, 35), (92, -50, 37), (40, -38, 37), (-8, -37, 37)],
    "م.fin": [(585, -37, 37), (520, -39, 37), (462, -52, 36), (406, -84, 34), (356, -104, 33), (306, -84, 33), (264, -28, 33), (258, 36, 34), (292, 92, 35), (352, 110, 35), (408, 80, 34),
              (430, 18, 33), (412, -50, 33), (356, -104, 33), (272, -112, 34), (188, -78, 35), (136, -8, 34), (120, 90, 32), (126, 190, 30), (138, 285, 27)],
}

_tt = TTFont(str(POLICE))
_glyphes = _tt.getGlyphSet()
_noms = _tt.getGlyphOrder()
_fonte = hb.Font(hb.Face(hb.Blob.from_file_path(str(POLICE))))


def mise_en_forme(texte: str) -> list[tuple[str, int, int]]:
    """Les glyphes de [texte], avec leur place, comme sur le téléphone."""
    b = hb.Buffer()
    b.add_str(texte)
    b.direction, b.script, b.language = "rtl", "Arab", "ar"
    hb.shape(_fonte, b, {})
    out, x = [], 0
    for i, p in zip(b.glyph_infos, b.glyph_positions):
        nom = _noms[i.codepoint]
        if nom != "space":
            out.append((nom, x + p.x_offset, -p.y_offset))
        x += p.x_advance
    return out


def contours(nom: str, dx: int = 0, dy: int = 0) -> list[list]:
    rec = DecomposingRecordingPen(_glyphes)
    _glyphes[nom].draw(TransformPen(rec, (1, 0, 0, -1, dx, dy)))
    cs: list[list] = []
    for op, a in rec.value:
        if op == "moveTo":
            cs.append([(op, a)])
        else:
            cs[-1].append((op, a))
    return cs


def polygone(c, n: int = 12) -> np.ndarray:
    pts, last = [], None
    for op, a in c:
        if op in ("moveTo", "lineTo"):
            pts.append(a[0])
            last = a[0]
        elif op == "curveTo":
            p0, (p1, p2, p3) = last, a
            for i in range(1, n + 1):
                t = i / n
                pts.append(tuple((1 - t) ** 3 * p0[k] + 3 * (1 - t) ** 2 * t * p1[k] + 3 * (1 - t) * t * t * p2[k] + t**3 * p3[k] for k in (0, 1)))
            last = p3
        elif op == "qCurveTo":
            a = list(a)
            arcs = [(a[i], a[i + 1] if i == len(a) - 2 else tuple((a[i][k] + a[i + 1][k]) / 2 for k in (0, 1))) for i in range(len(a) - 1)]
            for c1, e in arcs:
                p0 = last
                for i in range(1, n + 1):
                    t = i / n
                    pts.append(tuple((1 - t) ** 2 * p0[k] + 2 * (1 - t) * t * c1[k] + t * t * e[k] for k in (0, 1)))
                last = e
    return np.array(pts, float)


ECH, MARGE = 0.5, 60


class Corps:
    """Un corps de lettre : son image, son squelette, l'épaisseur du trait en chaque point."""

    def __init__(self, nom: str) -> None:
        polys = [polygone(c) for c in contours(nom)]
        tous = np.concatenate(polys)
        self.x0, self.y0 = tous.min(0) - MARGE
        x1, y1 = tous.max(0) + MARGE
        forme = (int((y1 - self.y0) * ECH) + 1, int((x1 - self.x0) * ECH) + 1)
        m = np.zeros(forme, int)
        for q in polys:
            aire = np.sum(q[:, 0] * np.roll(q[:, 1], -1) - np.roll(q[:, 0], -1) * q[:, 1])
            m += polygon2mask(forme, np.c_[(q[:, 1] - self.y0) * ECH, (q[:, 0] - self.x0) * ECH]) * (1 if aire > 0 else -1)
        self.masque = m != 0
        self.distance = distance_transform_edt(self.masque) / ECH
        os_ = skeletonize(self.masque)
        ys, xs = np.nonzero(os_)
        self.pts = np.c_[xs / ECH + self.x0, ys / ECH + self.y0]
        self.arbre = cKDTree(self.pts)
        self.graphe = nx.Graph()
        for i, j in self.arbre.query_pairs(1.5 / ECH):
            self.graphe.add_edge(i, j, weight=float(np.hypot(*(self.pts[i] - self.pts[j]))))

    def rayon(self, p) -> float:
        x, y = int(round((p[0] - self.x0) * ECH)), int(round((p[1] - self.y0) * ECH))
        h, w = self.distance.shape
        return float(self.distance[min(max(y, 0), h - 1), min(max(x, 0), w - 1)])

    def chemin(self, a, b) -> np.ndarray:
        """Du point [a] au point [b] en suivant le milieu du trait ; tout droit si l'un des deux est un point exact."""
        if R in a[2:] or R in b[2:]:
            return np.array([a[:2], b[:2]], float)
        da, i = self.arbre.query(a[:2])
        db, j = self.arbre.query(b[:2])
        if da > 30 or db > 30:
            raise SystemExit(f"point trop loin du trait : {a if da > 30 else b} ({max(da, db):.0f})")
        n = nx.shortest_path(self.graphe, i, j, weight="weight")
        droit = float(np.hypot(*(self.pts[i] - self.pts[j])))
        long_ = float(np.sum(np.hypot(*np.diff(self.pts[n], axis=0).T)))
        if long_ > 3.2 * droit + 60:
            raise SystemExit(f"détour entre {a} et {b} : {long_:.0f} pour {droit:.0f}")
        return self.pts[n]


def regulier(p: np.ndarray, pas: float) -> np.ndarray:
    d = np.r_[0, np.cumsum(np.hypot(*np.diff(p, axis=0).T))]
    garde = np.r_[True, np.diff(d) > 1e-6]
    p, d = p[garde], d[garde]
    n = max(2, int(round(d[-1] / pas)) + 1)
    t = np.linspace(0, d[-1], n)
    return np.c_[np.interp(t, d, p[:, 0]), np.interp(t, d, p[:, 1])]


def trait(corps: Corps, spec: list, pas: float = 22) -> list[list[int]]:
    """Le trait décrit par [spec] : des points [x, y, demi-épaisseur], lissés sauf aux rebroussements."""
    morceaux, cours = [], [spec[0]]
    for q in spec[1:]:
        cours.append(q)
        if C in q[2:]:
            morceaux.append(cours)
            cours = [q]
    morceaux.append(cours)
    out: list[list[int]] = []
    for m in morceaux:
        brut = np.concatenate([corps.chemin(a, b) for a, b in zip(m, m[1:])])
        fin = regulier(brut, 4)
        # Lissage : le squelette fait de petits crochets aux croisements ; les deux bouts ne bougent pas.
        s = 5.0
        liss = np.c_[gaussian_filter1d(fin[:, 0], s, mode="nearest"), gaussian_filter1d(fin[:, 1], s, mode="nearest")]
        k = np.clip(np.minimum(np.arange(len(fin)), np.arange(len(fin))[::-1]) / (2.5 * s), 0, 1)[:, None]
        liss = fin * (1 - k) + liss * k
        for x, y in regulier(liss, pas)[1 if out else 0:]:
            out.append([int(round(x)), int(round(y)), int(round(max(14.0, corps.rayon((x, y)))))])
    return out


def svg(cs: list[list]) -> str:
    p = SVGPathPen(None, ntos=lambda v: str(round(v)))
    for c in cs:
        for op, a in c:
            getattr(p, op)(*a)
    return p.getCommands()


_corps: dict[str, Corps] = {}
_traits: dict[str, list] = {}


def traits_du(nom: str) -> list:
    if nom not in _traits:
        c = _corps.setdefault(nom, Corps(nom))
        _traits[nom] = [trait(c, s) for s in CORPS[nom]]
    return _traits[nom]


def forme(texte: str) -> dict:
    """Le dessin complet d'une forme : son contour, ses traits dans l'ordre, puis ses points."""
    contour, traits, points, corps = [], [], [], []
    for nom, dx, dy in mise_en_forme(texte):
        cs = contours(nom, dx, dy)
        contour += cs
        if nom.startswith(("dot", "twodots", "threedots")):
            for c in cs:
                q = polygone(c)
                x, y = (q.min(0) + q.max(0)) / 2
                points.append([int(round(x)), int(round(y)), int(round((q.max(0) - q.min(0)).max() / 2))])
        else:
            corps.append((nom, dx, dy))
    # Le corps d'abord, le petit kāf ou la hamza ensuite ; et de droite à gauche : le lām avant l'alif dans لا.
    for nom, dx, dy in sorted(corps, key=lambda c: (c[0] == "miniKehehar" or c[0] in SIGNES, -c[1])):
        if nom not in CORPS:
            raise SystemExit(f"« {texte} » : le geste de {nom} n'est pas écrit")
        traits += [[[x + dx, y + dy, r] for x, y, r in t] for t in traits_du(nom)]
    tout = np.concatenate([polygone(c) for c in contour])
    (x0, y0), (x1, y1) = tout.min(0), tout.max(0)
    d = {"contour": svg(contour), "cadre": [int(x0), int(y0), int(x1 - x0), int(y1 - y0)], "traits": traits}
    if points:
        # Les points se posent de droite à gauche, les deux du bas d'abord pour ث et ش (l'app accepte n'importe quel ordre).
        bas = max(p[1] for p in points)
        d["points"] = sorted(points, key=lambda p: (bas - p[1] > 45, -p[0]))
    return d


def a_la_main(nom: str) -> dict:
    """Une forme dessinée par nous ([A_LA_MAIN]) : la courbe qui passe par ses points, et le contour d'une plume ronde qui la suit, coupé net aux liaisons comme dans la police."""
    p = np.array(A_LA_MAIN[nom], float)
    q = np.vstack([2 * p[0] - p[1], p, 2 * p[-1] - p[-2]])
    t = np.linspace(0, 1, 24, endpoint=False)[:, None]
    courbe = np.concatenate([0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t**2 + (3 * b - a - 3 * c + d) * t**3) for a, b, c, d in zip(q, q[1:], q[2:], q[3:])] + [p[-1:]])
    x0, y0, k = -60, -260, 4
    masque = np.zeros((k * 640, k * 720), bool)
    yy, xx = np.mgrid[: masque.shape[0], : masque.shape[1]]
    for x, y, r in courbe:
        u, v, w = (x - x0) * k, (y - y0) * k, r * k
        a, b, c, d = int(v - w - 1), int(v + w + 2), int(u - w - 1), int(u + w + 2)
        masque[max(a, 0) : b, max(c, 0) : d] |= (xx[max(a, 0) : b, max(c, 0) : d] - u) ** 2 + (yy[max(a, 0) : b, max(c, 0) : d] - v) ** 2 <= w * w
    masque &= (xx / k + x0 >= p[-1][0] if p[-1][1] < 0 else True) & (xx / k + x0 <= p[0][0])  # une liaison finit droit
    if p[-1][1] > 0:
        masque &= yy / k + y0 <= p[-1][1]
    contour = []
    for c in find_contours(np.pad(gaussian_filter(masque.astype(float), 3), 1), 0.5):
        c = approximate_polygon(c, 1.6)[:-1, ::-1] / k + (x0 - 1 / k, y0 - 1 / k)
        contour.append("M" + "L".join(f"{round(float(x))} {round(float(y))}" for x, y in c) + "Z")
    s = np.r_[0, np.cumsum(np.hypot(*np.diff(courbe[:, :2], axis=0).T))]
    n = max(2, round(s[-1] / 22) + 1)
    trait = [[int(round(float(np.interp(u, s, courbe[:, j])))) for j in range(3)] for u in np.linspace(0, s[-1], n)]
    ys, xs = np.where(masque)
    g, h, d, b = xs.min() / k + x0, ys.min() / k + y0, xs.max() / k + x0, ys.max() / k + y0
    return {"contour": "".join(contour), "cadre": [int(round(g)), int(round(h)), int(round(d - g)), int(round(b - h))], "traits": [trait]}


def tout() -> dict:
    formes: dict[str, dict] = {}
    for l in "ابتثجحخدذرزسشصضطظعغفقكلمنهوي":
        for nom, modele in MODELES.items():
            if l in ORPHELINES and nom in ("debut", "milieu"):
                continue
            # Seule à la fin d'un mot, la hāʾ est ronde ; le téléphone ne la dessine ainsi qu'avec ce signe-là.
            formes[f"{l}.{nom}"] = forme("\u06d5" if l == "ه" and nom == "seule" else modele.format(l))
    formes["ة.seule"], formes["ة.fin"] = forme("ة"), forme(Z + "ة")
    formes["ى.seule"], formes["ى.fin"] = forme("ى"), forme(Z + "ى")
    formes |= {f"{h}.seule": forme(h) for h in "ءأإآؤ"}
    formes["ئ.debut"] = forme("ئ" + Z)
    formes["لا.seule"], formes["لا.fin"] = forme("لا"), forme(Z + "لا")
    for nom in A_LA_MAIN:
        formes[nom] = a_la_main(nom) | {"imprime": forme(MODELES[nom.split(".")[1]].format(nom[0]))}
    return formes


def planches(formes: dict, dossier: Path) -> None:
    import colorsys

    from PIL import Image, ImageDraw, ImageFont

    dossier.mkdir(parents=True, exist_ok=True)
    noms, w, h, cols = list(formes), 430, 400, 5
    for debut in range(0, len(noms), 15):
        lot = noms[debut : debut + 15]
        img = Image.new("RGB", (w * cols, h * 3), "white")
        d = ImageDraw.Draw(img)
        for i, n in enumerate(lot):
            f = formes[n]
            x0, y0, lw, lh = f["cadre"]
            k = min((w - 60) / lw, (h - 80) / lh, 0.62)
            ox, oy = (i % cols) * w + (w - lw * k) / 2, (i // cols) * h + 50 + (h - 80 - lh * k) / 2
            pos = lambda p: (ox + (p[0] - x0) * k, oy + (p[1] - y0) * k)
            nom, dx, dy = None, 0, 0
            encre = RecordingPen()
            parse_path(f["contour"], encre)
            cs, cours = [], []
            for op, a in encre.value:
                cours.append((op, a))
                if op in ("closePath", "endPath"):
                    cs.append(cours)
                    cours = []
            aires = [(q, sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(q, q[1:] + q[:1]))) for q in ([pos(p) for p in polygone(c)] for c in cs)]
            dehors = max(aires, key=lambda x: abs(x[1]))[1] > 0  # le plus grand contour est plein ; ceux qui tournent dans l'autre sens sont des trous
            for q, aire in sorted(aires, key=lambda x: -abs(x[1])):
                d.polygon(q, fill=(214, 214, 214) if (aire > 0) == dehors else "white")
            for t, tr in enumerate(f["traits"]):
                q = [pos(p) for p in tr]
                for j, (a, b) in enumerate(zip(q, q[1:])):
                    u = j / max(1, len(q) - 2)
                    coul = tuple(int(255 * v) for v in colorsys.hsv_to_rgb(0.36 * (1 - u), 0.95, 0.8))
                    d.line([a, b], fill=coul, width=4)
                    if j % 5 == 3:
                        v = np.array(b) - np.array(a)
                        v = v / (np.hypot(*v) or 1)
                        o = np.array([-v[1], v[0]])
                        s = np.array(b) + o * (6 if t % 2 == 0 else -6)
                        d.polygon([tuple(s + v * 9), tuple(s - v * 5 + o * 6), tuple(s - v * 5 - o * 6)], fill=coul)
                x, y = q[0]
                d.ellipse([x - 11, y - 11, x + 11, y + 11], fill=(20, 90, 200))
                d.text((x, y), str(t + 1), fill="white", font=ImageFont.load_default(16), anchor="mm")
            for j, p in enumerate(f.get("points", [])):
                x, y = pos(p)
                d.ellipse([x - 9, y - 9, x + 9, y + 9], fill=(170, 60, 160))
                d.text((x, y), str(j + 1), fill="white", font=ImageFont.load_default(13), anchor="mm")
            d.text(((i % cols) * w + 8, (i // cols) * h + 6), n, fill="black", font=ImageFont.truetype(str(POLICE), 26))
            d.rectangle([(i % cols) * w, (i // cols) * h, (i % cols + 1) * w, (i // cols + 1) * h], outline=(230, 230, 230))
        img.save(dossier / f"traces-{debut // 15}.png")


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--planches", type=Path)
    a = p.parse_args()
    formes = tout()
    SORTIE.parent.mkdir(parents=True, exist_ok=True)
    lignes = ",\n".join(f'{json.dumps(n, ensure_ascii=False)}:{json.dumps(f, ensure_ascii=False, separators=(",", ":"))}' for n, f in formes.items())
    SORTIE.write_text("{\n" + lignes + "\n}\n", encoding="utf-8")
    print(f"{len(formes)} formes, {sum(len(f['traits']) for f in formes.values())} traits ; {SORTIE.stat().st_size // 1024} Ko")
    if a.planches:
        planches(formes, a.planches)


if __name__ == "__main__":
    main()
