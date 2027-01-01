#!/usr/bin/env python3
"""La police de l'écriture phonétique : `app/src/main/res/font/phonetique.ttf`, les seuls symboles dont « L'alphabet arabe » a besoin.

    npm pack @expo-google-fonts/andika            (Andika, de SIL International, licence OFL)
    python3 tools/lire/police_phonetique.py chemin/vers/Andika_400Regular.ttf

Baloo 2 n'a ni ʔ, ni ʕ, ni ː : le téléphone les prendrait dans une autre police, au milieu du mot. Les symboles gardés sont ceux de
`ReadingValidator.IPA`. L'OFL réserve le nom « Andika » à la police d'origine : la nôtre, réduite, en porte un autre.
"""
import sys
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont

SYMBOLES = "abdfhijklmnqrstuwxzðħɣʃʒʔʕθˤː ,[]o"
SORTIE = Path(__file__).resolve().parent.parent.parent / "app/src/main/res/font/phonetique.ttf"


def main() -> int:
    police = TTFont(sys.argv[1])
    manque = [c for c in SYMBOLES if ord(c) not in police.getBestCmap()]
    if manque:
        print("absents de la police :", manque)
        return 1
    o = subset.Options()
    o.name_IDs, o.layout_features, o.hinting, o.notdef_outline = [0, 1, 2, 3, 4, 5, 6, 13, 14], ["kern"], False, True
    s = subset.Subsetter(o)
    s.populate(text=SYMBOLES)
    s.subset(police)
    for n in police["name"].names:
        if n.nameID in (1, 3, 4, 6):
            n.string = {1: "Phonetique", 3: "Phonetique-Regular", 4: "Phonetique Regular", 6: "Phonetique-Regular"}[n.nameID]
    police.save(SORTIE)
    print(SORTIE.name, SORTIE.stat().st_size, "octets,", len(TTFont(SORTIE).getBestCmap()), "symboles")
    return 0


if __name__ == "__main__":
    sys.exit(main())
