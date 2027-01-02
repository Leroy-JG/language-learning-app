"""Ajoute la consigne en arabe (`instructionAr`) aux consignes écrites à la main d'un chapitre du tome 3 (ou du tome 4 : `LURATA_NIVEAU=medine-t4` ; ou du cours bonus de sarf : `LURATA_NIVEAU=sarf-1`).

Usage (depuis la racine du dépôt) :
    python3 tools/consignes_arabes.py l04 l05 l06 l07            # affiche seulement (rien n'est écrit)
    python3 tools/consignes_arabes.py l04 l05 l06 l07 --ecrire   # écrit `instructionAr` dans les fichiers
    ... --ecrire --remplacer   # recalcule aussi les `instructionAr` déjà écrites si la table a changé

Principe (voir docs/plan-immersion-arabe-t3.md) : correspondance EXACTE entre une consigne française connue et sa
consigne arabe, écrite une fois pour toutes dans CONSIGNES ci-dessous et relue par des relecteurs indépendants.
Une consigne absente de la table reste en français (elle porte une information, ou son arabe n'est pas
assez sûr) : on n'invente jamais une phrase arabe pour une consigne nouvelle. Pour en ajouter une, l'écrire dans
la table, la faire relire, puis relancer le script. Les fichiers sont réécrits avec la même mise en forme
(`generateur_contenu.dump`), donc seule la ligne `instructionAr` change.
"""
import json
import os
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
os.environ.setdefault("LURATA_NIVEAU", "medine-t3")
os.environ.setdefault("LURATA_CHAPITRE", "04")
import generateur_contenu as g  # noqa: E402

NIVEAU = os.environ.get("LURATA_NIVEAU", "medine-t3")  # medine-t4 pour le tome 4
RACINE = pathlib.Path(__file__).resolve().parent.parent / ("app/src/main/assets/content/ar/" + NIVEAU)
NB = chr(0xA0)  # espace insécable

# Lexique : un terme de grammaire, ses formes déclinées (déjà vocalisées) pour les phrases de consigne.
# « اسْمَ الْفَاعِلِ » : objet de عَيِّنْ / اُكْتُبْ (accusatif) ; pluriel d'un nom annexé (أَسْمَاءَ …).
PARTICIPE_ACTIF = "اسْمَ الْفَاعِلِ"
PARTICIPE_PASSIF = "اسْمَ الْمَفْعُولِ"
NOM_OUTIL = "اسْمَ الْآلَةِ"
NOM_LIEU = "اسْمَ الْمَكَانِ"
NOM_TEMPS = "اسْمَ الزَّمَانِ"
VERBE_CREUX = "الْفِعْلَ الْأَجْوَفَ"
PASSIF = "الْمَبْنِيِّ لِلْمَجْهُولِ"      # « le passif », après إِلَى / مِنْ : génitif
PASSIF_ACC = "الْمَبْنِيَّ لِلْمَجْهُولِ"  # « passif », adjectif d'un nom à l'accusatif

CONSIGNES = {
    # ---- repérer (spot) : « Touche … » = عَيِّنْ
    "Touche le participe actif.": f"عَيِّنِ {PARTICIPE_ACTIF}.",
    "Touche le participe passif.": f"عَيِّنِ {PARTICIPE_PASSIF}.",
    "Touche le nom d'outil.": f"عَيِّنِ {NOM_OUTIL}.",
    "Touche le nom de lieu.": f"عَيِّنِ {NOM_LIEU}.",
    "Touche le nom de temps.": f"عَيِّنِ {NOM_TEMPS}.",
    "Touche le nom de lieu ou de temps.": "عَيِّنِ اسْمَ الْمَكَانِ أَوِ الزَّمَانِ.",
    "Touche le verbe creux.": f"عَيِّنِ {VERBE_CREUX}.",
    "Touche le verbe creux au passif.": f"عَيِّنِ {VERBE_CREUX} {PASSIF_ACC}.",
    "Touche les participes actifs.": "عَيِّنْ أَسْمَاءَ الْفَاعِلِينَ.",
    "Touche les participes passifs.": "عَيِّنْ أَسْمَاءَ الْمَفْعُولِينَ.",
    "Touche les noms d'outil.": "عَيِّنْ أَسْمَاءَ الْآلَةِ.",
    "Touche les noms de lieu.": "عَيِّنْ أَسْمَاءَ الْمَكَانِ.",
    # ---- écrire (typing) : « Écris … » = اُكْتُبْ
    "Écris le nom de lieu de ce verbe.": f"اُكْتُبِ {NOM_LIEU} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le participe actif de ce verbe.": f"اُكْتُبِ {PARTICIPE_ACTIF} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le participe actif tiré de ce verbe.": f"اُكْتُبِ {PARTICIPE_ACTIF} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le participe passif tiré de ce verbe au passif.": f"اُكْتُبِ {PARTICIPE_PASSIF} مِنْ هٰذَا الْفِعْلِ {PASSIF}.",
    "Écris le présent de ce verbe.": "اُكْتُبِ الْمُضَارِعَ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le présent passif de ce verbe.": f"اُكْتُبِ الْمُضَارِعَ {PASSIF_ACC} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le passé passif de ce verbe.": f"اُكْتُبِ الْمَاضِيَ {PASSIF_ACC} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le nom de lieu ou de temps de ce verbe.": "اُكْتُبِ اسْمَ الْمَكَانِ أَوِ الزَّمَانِ مِنْ هٰذَا الْفِعْلِ.",
    # ---- palier 3 (chapitres 8 à 12) : seuls les termes enseignés (voir docs/sources-immersion-t3.md)
    "Touche l'adverbe de temps.": "عَيِّنْ ظَرْفَ الزَّمَانِ.",
    "Touche l'adverbe de lieu.": "عَيِّنْ ظَرْفَ الْمَكَانِ.",
    "Touche l'adverbe de temps invariable.": "عَيِّنْ ظَرْفَ الزَّمَانِ الْمَبْنِيَّ.",
    "Touche l'adverbe de lieu invariable.": "عَيِّنْ ظَرْفَ الْمَكَانِ الْمَبْنِيَّ.",
    "Touche les deux adverbes de temps.": "عَيِّنْ ظَرْفَيِ الزَّمَانِ.",
    "Touche le nom indéfini.": "عَيِّنِ النَّكِرَةَ.",
    "Touche les noms définis.": "عَيِّنِ الْمَعَارِفَ.",
    "Touche le relatif.": "عَيِّنِ الِاسْمَ الْمَوْصُولَ.",
    "Touche le premier terme de l'annexion.": "عَيِّنِ الْمُضَافَ.",
    "Touche le second terme de l'annexion.": "عَيِّنِ الْمُضَافَ إِلَيْهِ.",
    "Touche le lien.": "عَيِّنِ الرَّابِطَ.",
    "Touche le verbe au présent.": "عَيِّنِ الْفِعْلَ الْمُضَارِعَ.",
    "Écris le pluriel de ce nom.": "اُكْتُبْ جَمْعَ هٰذَا الِاسْمِ.",
    "Écris le passé de ce verbe.": "اُكْتُبِ الْمَاضِيَ مِنْ هٰذَا الْفِعْلِ.",
    # ---- classements (sort) : la question posée, avec les termes enseignés ; « X ou Y ? » = أَ + X + أَمْ + Y
    # (la hamza d'interrogation précède أَمْ : forme stricte, comme أَصَحِيحٌ أَمْ خَطَأٌ؟)
    "Passé ou présent ?": "أَمَاضٍ أَمْ مُضَارِعٌ؟",
    "Passé, présent ou impératif ?": "أَمَاضٍ أَمْ مُضَارِعٌ أَمْ أَمْرٌ؟",
    "Masculin ou féminin ?": "أَمُذَكَّرٌ أَمْ مُؤَنَّثٌ؟",
    "Phrase nominale ou phrase verbale ?": "أَجُمْلَةٌ اسْمِيَّةٌ أَمْ جُمْلَةٌ فِعْلِيَّةٌ؟",
    "Cet adverbe dit-il le temps ou le lieu ?": "أَهٰذَا الظَّرْفُ ظَرْفُ زَمَانٍ أَمْ ظَرْفُ مَكَانٍ؟",
    "Quelle sorte de prédicat est-ce ?": "مَا نَوْعُ الْخَبَرِ؟",
    # ---- palier 4 (chapitres 13 à 17) : seuls les termes enseignés
    "Touche le verbe de la condition.": "عَيِّنْ فِعْلَ الشَّرْطِ.",
    "Touche le verbe de la condition ({ar|فِعْلُ الشَّرْطِ}).": "عَيِّنْ فِعْلَ الشَّرْطِ.",
    "Touche le verbe de la réponse.": "عَيِّنِ الْفِعْلَ فِي جَوَابِ الشَّرْطِ.",
    "Touche le verbe de la réponse ({ar|جَوَابُ الشَّرْطِ}).": "عَيِّنِ الْفِعْلَ فِي جَوَابِ الشَّرْطِ.",
    "Touche la réponse ({ar|جَوَابُ الشَّرْطِ}).": "عَيِّنْ جَوَابَ الشَّرْطِ.",
    "Touche l'outil de condition.": "عَيِّنْ أَدَاةَ الشَّرْطِ.",
    "Touche le nom d'action.": "عَيِّنِ الْمَصْدَرَ.",
    "Touche le verbe au passé.": "عَيِّنِ الْفِعْلَ الْمَاضِيَ.",
    "Touche l'impératif.": "عَيِّنْ فِعْلَ الْأَمْرِ.",
    "Touche le prédicat de {ar|كَانَ}.": "عَيِّنْ خَبَرَ كَانَ.",
    "Touche le prédicat de {ar|صَارَ}.": "عَيِّنْ خَبَرَ صَارَ.",
    "Touche le prédicat de {ar|أَصْبَحَ}.": "عَيِّنْ خَبَرَ أَصْبَحَ.",
    # ---- Al-Ajroumiya, chapitre 23 : le nom de lā et l'appel
    "Touche le nom de {ar|لَا}.": "عَيِّنِ اسْمَ لَا.",
    "Touche le nom interpellé.": "عَيِّنِ الْمُنَادَى.",
    "Touche la particule d'appel.": "عَيِّنْ حَرْفَ النِّدَاءِ.",
    # ---- Al-Ajroumiya, chapitre 24 : le complément de cause et le complément d'accompagnement
    "Touche le complément d'accompagnement.": "عَيِّنِ الْمَفْعُولَ مَعَهُ.",
    "Quel wāw trouve-t-on ?": "مَا نَوْعُ الْوَاوِ؟",
    # ---- Al-Ajroumiya, chapitre 25 : les mots au génitif
    "Touche le mot au génitif par une préposition.": "عَيِّنِ الِاسْمَ الْمَجْرُورَ بِحَرْفِ الْجَرِّ.",
    "Touche le mot au génitif par l'annexion.": "عَيِّنِ الِاسْمَ الْمَجْرُورَ بِالْإِضَافَةِ.",
    "Touche le mot au génitif parce qu'il suit un autre mot au génitif.": "عَيِّنِ الِاسْمَ الْمَجْرُورَ بِالتَّبَعِيَّةِ.",
    "Touche tous les mots au génitif.": "عَيِّنِ الْكَلِمَاتِ الْمَجْرُورَةَ كُلَّهَا.",
    "Touche l'annexé.": "عَيِّنِ الْمُضَافَ.",
    "Quelle préposition exprime ce sens ?": "أَيُّ حَرْفِ جَرٍّ يُفِيدُ هٰذَا الْمَعْنَى؟",
    "Quelle préposition trouve-t-on dans cette phrase ?": "أَيُّ حَرْفِ جَرٍّ فِي هٰذِهِ الْجُمْلَةِ؟",
    "Quelle est la lettre du serment ?": "مَا حَرْفُ الْقَسَمِ؟",
    "Écris le participe **actif** de ce verbe.": f"اُكْتُبِ {PARTICIPE_ACTIF} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le participe **passif** de ce verbe.": f"اُكْتُبِ {PARTICIPE_PASSIF} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le **présent** de ce verbe.": "اُكْتُبِ الْمُضَارِعَ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le **présent** de ce verbe (3ᵉ personne du masculin).": "اُكْتُبِ الْمُضَارِعَ مِنْ هٰذَا الْفِعْلِ لِلْغَائِبِ الْمُذَكَّرِ.",
    # ---- tome 4, chapitre 1 (palier 4) : seuls les termes enseignés au tome 3 ou dans le chapitre, avant l'exercice
    "Touche le verbe transitif.": "عَيِّنِ الْفِعْلَ الْمُتَعَدِّيَ.",
    "Touche les mots invariables.": "عَيِّنِ الْكَلِمَاتِ الْمَبْنِيَّةَ.",
    "Touche le verbe invariable.": "عَيِّنِ الْفِعْلَ الْمَبْنِيَّ.",
    "Touche le nom au génitif.": "عَيِّنِ الِاسْمَ الْمَجْرُورَ.",
    # ---- Al-Ajroumiya, chapitre 10 : les verbes et les outils de l'accusatif (formules sûres seulement)
    "Cette fatḥa est-elle apparente ou sous-entendue ?": "أَهٰذِهِ الْفَتْحَةُ ظَاهِرَةٌ أَمْ مُقَدَّرَةٌ؟",
    "Sur quoi cet impératif est-il construit ?": "عَلَامَ بُنِيَ فِعْلُ الْأَمْرِ؟",
    "Cet outil met-il le présent à l'accusatif ?": "أَتَنْصِبُ هٰذِهِ الْأَدَاةُ الْفِعْلَ الْمُضَارِعَ؟",
    "Le verbe est-il à l'accusatif ?": "هَلِ الْفِعْلُ مَنْصُوبٌ؟",
    "Dans quel groupe est cet outil ?": "فِي أَيِّ قِسْمٍ هٰذِهِ الْأَدَاةُ؟",
    "Quel outil est dans cette phrase ?": "مَا الْأَدَاةُ فِي هٰذِهِ الْجُمْلَةِ؟",
    "Touche l'outil de l'accusatif.": "عَيِّنِ النَّاصِبَ.",
    # ---- Al-Ajroumiya, chapitre 3 : l'iʿrāb, le sous-entendu, le bināʾ
    "Touche le nom maqṣoūr (qui finit par un alif).": "عَيِّنِ الِاسْمَ الْمَقْصُورَ.",
    "Touche le mot qui contient le pronom à la place du génitif.": "عَيِّنِ الْكَلِمَةَ الَّتِي فِيهَا ضَمِيرٌ فِي مَحَلِّ جَرٍّ.",
    "Le changement de la fin est-il prononcé ou sous-entendu ?": "أَلَفْظِيٌّ هٰذَا التَّغْيِيرُ أَمْ تَقْدِيرِيٌّ؟",
    "Quelle est la cause du sous-entendu ?": "مَا سَبَبُ التَّقْدِيرِ؟",
    "Ce mot est-il invariable ou variable ?": "أَمَبْنِيَّةٌ هٰذِهِ الْكَلِمَةُ أَمْ مُعْرَبَةٌ؟",
    "Touche le nom dont le cas est local.": "عَيِّنِ الِاسْمَ الَّذِي إِعْرَابُهُ مَحَلِّيٌّ.",
    "Touche le mot dont la marque est une lettre.": "عَيِّنِ الْكَلِمَةَ الَّتِي تُعْرَبُ بِالْحُرُوفِ.",
    "Touche le complément d'objet indirect.": "عَيِّنِ الْمَفْعُولَ بِهِ غَيْرَ الصَّرِيحِ.",
    "Touche le verbe de la famille de {ar|كَانَ}.": "عَيِّنِ الْفِعْلَ مِنْ أَخَوَاتِ كَانَ.",
    "Touche le prédicat de {ar|أَمْسَى}.": "عَيِّنْ خَبَرَ أَمْسَى.",
    "Touche le verbe qui a reçu la hamza de transitivation.": "عَيِّنِ الْفِعْلَ الَّذِي دَخَلَتْ عَلَيْهِ هَمْزَةُ التَّعْدِيَةِ.",
    "Touche les mots dont on doit se garder.": "عَيِّنِ الْمُحَذَّرَ مِنْهُ.",
    "Touche le mot dont on doit se garder.": "عَيِّنِ الْمُحَذَّرَ مِنْهُ.",
    "Touche ce dont on doit se garder.": "عَيِّنِ الْمُحَذَّرَ مِنْهُ.",
    "Ce mot est-il variable ou invariable ?": "أَهٰذِهِ الْكَلِمَةُ مُعْرَبَةٌ أَمْ مَبْنِيَّةٌ؟",
    "Ce verbe est-il variable ou invariable ?": "أَهٰذَا الْفِعْلُ مُعْرَبٌ أَمْ مَبْنِيٌّ؟",
    "Cette marque est-elle de base ou secondaire ?": "أَهٰذِهِ الْعَلَامَةُ أَصْلِيَّةٌ أَمْ فَرْعِيَّةٌ؟",
    "Le verbe de cette phrase est-il intransitif ou transitif ?": "أَفِعْلُ هٰذِهِ الْجُمْلَةِ لَازِمٌ أَمْ مُتَعَدٍّ؟",
    "Combien de compléments d'objet le verbe a-t-il ?": "كَمْ مَفْعُولًا بِهِ يَطْلُبُ الْفِعْلُ؟",
    "Ce verbe dit-il le matin ou le soir ?": "أَيَدُلُّ هٰذَا الْفِعْلُ عَلَى الصَّبَاحِ أَمْ عَلَى الْمَسَاءِ؟",
    "Ce nom prend-il une lettre ou une marque de base ?": "أَيُعْرَبُ هٰذَا الِاسْمُ بِالْحُرُوفِ أَمْ بِالْعَلَامَاتِ الْأَصْلِيَّةِ؟",
    # ---- tome 4, chapitre 2 (palier 5) : seuls les termes enseignés au tome 3 ou dans le chapitre, avant l'exercice
    "Dépouillé ou augmenté ?": "أَمُجَرَّدٌ أَمْ مَزِيدٌ فِيهِ؟",
    # ---- sarf-1, chapitre 8 : le nom jāmid et le nom mushtaq (termes enseignés dans le chapitre, avant l'exercice)
    "Djāmid ou mouchtaq ?": "أَجَامِدٌ أَمْ مُشْتَقٌّ؟",
    "Touche le nom djāmid.": "عَيِّنِ الِاسْمَ الْجَامِدَ.",
    "Touche le nom non dérivé.": "عَيِّنِ الِاسْمَ الْجَامِدَ.",
    "Touche le nom mushtaq.": "عَيِّنِ الِاسْمَ الْمُشْتَقَّ.",
    "Écris les deux participes de ces verbes.": "اُكْتُبِ اسْمَيِ الْفَاعِلِ وَالْمَفْعُولِ مِنْ هٰذِهِ الْأَفْعَالِ.",
    "Participe actif ou participe passif ?": "أَفَاعِلٌ أَمْ مَفْعُولٌ؟",
    "La demande ou la réponse ?": "أَطَلَبٌ هٰذَا أَمْ جَوَابٌ؟",
    "Quelle mesure ?": "مَا الْوَزْنُ؟",
    "Touche le verbe de la mesure {ar|فَاعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ فَاعَلَ.",
    "Touche les verbes de la mesure {ar|فَاعَلَ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ فَاعَلَ.",
    "Touche le verbe de la réponse à la demande.": "عَيِّنِ الْفِعْلَ فِي جَوَابِ الطَّلَبِ.",
    "Touche le verbe de la mesure {ar|اِنْفَعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِنْفَعَلَ.",
    "Écris le verbe de résultat de ce verbe.": "اُكْتُبْ مُطَاوِعَ هٰذَا الْفِعْلِ.",
    "Écris l'impératif de ce verbe.": "اُكْتُبْ فِعْلَ الْأَمْرِ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le participe passif de ce verbe.": f"اُكْتُبِ {PARTICIPE_PASSIF} مِنْ هٰذَا الْفِعْلِ.",
    "Écris le nom d'action de ce verbe.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ.",
    "Voici un verbe. Écris son nom d'action.": "هٰذَا فِعْلٌ. اُكْتُبْ مَصْدَرَهُ.",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فِعَالَةٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فِعَالَةٍ.",
    "Écris le nom d'action de ce verbe, de la mesure {ar|فِعَالٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فِعَالٍ.",
    # ---- tome 4, chapitre 6 (palier 6) : sur le modèle des formules du chapitre 5
    "Touche le verbe de la mesure {ar|اِفْتَعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْتَعَلَ.",
    "Touche tous les verbes de la mesure {ar|اِفْتَعَلَ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ اِفْتَعَلَ.",
    "Touche le verbe de la mesure {ar|تَفَاعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ تَفَاعَلَ.",
    "Écris ce verbe à la mesure {ar|اِفْتَعَلَ}.": "اُكْتُبْ هٰذَا الْفِعْلَ عَلَى وَزْنِ اِفْتَعَلَ.",
    "Écris ce verbe à la mesure {ar|فَعْلَلَ}.": "اُكْتُبْ هٰذَا الْفِعْلَ عَلَى وَزْنِ فَعْلَلَ.",
    "Touche le verbe qui imite un son.": "عَيِّنِ الْفِعْلَ الَّذِي يَحْكِي صَوْتًا.",
    "Touche le verbe de la mesure {ar|اِفْعَلَّ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْعَلَّ.",
    "Touche les verbes de la mesure {ar|اِفْعَلَّ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ اِفْعَلَّ.",
    "Touche le verbe de la mesure {ar|اِفْعَالَّ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْعَالَّ.",
    "Touche tous les verbes de la mesure {ar|اِفْعَالَّ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ اِفْعَالَّ.",
    "Touche le prédicat de {ar|عَسَى}.": "عَيِّنْ خَبَرَ عَسَى.",
    "Touche le prédicat de {ar|عَسَى} (deux mots).": "عَيِّنْ خَبَرَ عَسَى (كَلِمَتَانِ).",
    # ---- tome 4, chapitre 8 (palier 6) : sur le même modèle
    "Touche le verbe de la mesure {ar|اِسْتَفْعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِسْتَفْعَلَ.",
    "Touche tous les verbes de la mesure {ar|اِسْتَفْعَلَ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ اِسْتَفْعَلَ.",
    "Touche le verbe à l'accusatif.": "عَيِّنِ الْفِعْلَ الْمَنْصُوبَ.",
    "Touche le 1ᵉʳ complément d'objet.": "عَيِّنِ الْمَفْعُولَ بِهِ الْأَوَّلَ.",
    "Touche la particule qui met le verbe à l'accusatif.": "عَيِّنِ النَّاصِبَ.",
    # ---- tome 4, chapitre 9 (palier 7) : le verbe de quatre lettres, le pronom de séparation
    "Touche le verbe de quatre lettres.": "عَيِّنِ الْفِعْلَ الرُّبَاعِيَّ.",
    "Touche le verbe de la mesure {ar|اِفْعَلَلَّ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْعَلَلَّ.",
    "Touche le pronom de séparation.": "عَيِّنْ ضَمِيرَ الْفَصْلِ.",
    "Touche le nom appelé.": "عَيِّنِ الْمُنَادَى.",
    "Touche le nom d'action d'un verbe de quatre lettres.": "عَيِّنْ مَصْدَرَ فِعْلٍ رُبَاعِيٍّ.",
    "Touche le verbe à l'impératif.": "عَيِّنْ فِعْلَ الْأَمْرِ.",
    "Écris la mesure de ce verbe.": "اُكْتُبْ وَزْنَ هٰذَا الْفِعْلِ.",
    # sarf-1, chapitre 2 : la question du professeur (exercice 1)
    "Quelles sont les mesures de ces verbes au passé, au présent et à l'impératif ?": "مَا أَوْزَانُ هٰذِهِ الْأَفْعَالِ فِي الْمَاضِي وَالْمُضَارِعِ وَالْأَمْرِ؟",
    "Quelles sont les mesures de ce verbe au passé, au présent et à l'impératif ?": "مَا أَوْزَانُ هٰذَا الْفِعْلِ فِي الْمَاضِي وَالْمُضَارِعِ وَالْأَمْرِ؟",
    # sarf-1, chapitre 3 : le verbe augmenté d'une lettre (l'exercice du professeur : « فِي الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ »)
    "Quelles sont les mesures de ces verbes au passé et au présent ?": "مَا أَوْزَانُ هٰذِهِ الْأَفْعَالِ فِي الْمَاضِي وَالْمُضَارِعِ؟",
    "Touche le verbe de la mesure {ar|فَعَّلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ فَعَّلَ.",
    "Touche le verbe de la mesure {ar|أَفْعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ أَفْعَلَ.",
    "Écris le présent, l'impératif et le nom d'action de ces verbes.": "اُكْتُبِ الْمُضَارِعَ وَالْأَمْرَ وَالْمَصْدَرَ مِنْ هٰذِهِ الْأَفْعَالِ.",
    "Écris le présent, l'impératif et le nom d'action de ce verbe.": "اُكْتُبِ الْمُضَارِعَ وَالْأَمْرَ وَالْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le présent et l'impératif de ces verbes.": "اُكْتُبِ الْمُضَارِعَ وَالْأَمْرَ مِنْ هٰذِهِ الْأَفْعَالِ.",
    "Écris le présent de chaque verbe.": "اُكْتُبِ الْمُضَارِعَ مِنْ هٰذِهِ الْأَفْعَالِ.",
    # sarf-1, chapitre 4 : les tableaux à remplir (les formes d'un verbe) et la consigne du professeur (exercice 1)
    "Écris les mesures du présent, de l'impératif et du nom d'action.": "اُكْتُبْ أَوْزَانَ الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ.",
    "Conjugue ces verbes au présent, à l'impératif et au nom d'action.": "صَرِّفْ هٰذِهِ الْأَفْعَالَ فِي الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ.",
    "Conjugue ce verbe au présent, à l'impératif et au nom d'action.": "صَرِّفْ هٰذَا الْفِعْلَ فِي الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ.",
    "Passé, présent ou nom d'action ?": "أَمَاضٍ أَمْ مُضَارِعٌ أَمْ مَصْدَرٌ؟",
    "Touche le verbe de la mesure {ar|تَفَعَّلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ تَفَعَّلَ.",
    "Trois lettres de racine, ou quatre ?": "أَثُلَاثِيٌّ أَمْ رُبَاعِيٌّ؟",
    "Le présent, ou le nom d'action ?": "أَمُضَارِعٌ أَمْ مَصْدَرٌ؟",
    "Écris le pluriel de ce nom, sur la mesure {ar|فَعْلَى}.": "اُكْتُبْ جَمْعَ هٰذَا الِاسْمِ عَلَى وَزْنِ فَعْلَى.",
    # ---- tome 4, chapitre 10 (palier 7) : les pronoms
    "Ce mot est-il un pronom isolé, ou contient-il un pronom collé ?": "أَهٰذِهِ الْكَلِمَةُ ضَمِيرٌ مُنْفَصِلٌ أَمْ فِيهَا ضَمِيرٌ مُتَّصِلٌ؟",
    "Touche le pronom isolé.": "عَيِّنِ الضَّمِيرَ الْمُنْفَصِلَ.",
    "Touche le mot qui contient un pronom collé.": "عَيِّنِ الْكَلِمَةَ الَّتِي فِيهَا ضَمِيرٌ مُتَّصِلٌ.",
    "Quel pronom collé ce verbe contient-il ?": "أَيُّ ضَمِيرٍ مُتَّصِلٍ فِي هٰذَا الْفِعْلِ؟",
    "Touche le verbe qui contient la noūn des femmes.": "عَيِّنِ الْفِعْلَ الَّذِي فِيهِ نُونُ النِّسْوَةِ.",
    "Touche le pronom isolé de l'accusatif.": "عَيِّنْ ضَمِيرَ النَّصْبِ الْمُنْفَصِلَ.",
    "Touche le pronom isolé du nominatif.": "عَيِّنْ ضَمِيرَ الرَّفْعِ الْمُنْفَصِلَ.",
    "Touche le nom d'action annexé à celui qui fait l'action.": "عَيِّنِ الْمَصْدَرَ الْمُضَافَ إِلَى فَاعِلِهِ.",
    "Mets le complément d'objet avant le verbe.": "قَدِّمِ الْمَفْعُولَ بِهِ عَلَى الْفِعْلِ.",
    "Écris le nom d'action, sur la mesure {ar|فَعِيلٌ}.": "اُكْتُبِ الْمَصْدَرَ عَلَى وَزْنِ فَعِيلٍ.",
    "Les deux pronoms sont-ils du même rang ?": "هَلِ الضَّمِيرَانِ مِنْ رُتْبَةٍ وَاحِدَةٍ؟",
    "De quelle personne s'agit-il ?": "مِنْ أَيِّ رُتْبَةٍ هٰذَا الضَّمِيرُ؟",
    "Présent ou impératif ?": "أَمُضَارِعٌ أَمْ أَمْرٌ؟",
    # ---- tome 4, chapitre 11 (palier 7) : le complément absolu
    "Touche le complément de temps ou de lieu.": "عَيِّنِ الْمَفْعُولَ فِيهِ.",
    "Touche le complément absolu.": "عَيِّنِ الْمَفْعُولَ الْمُطْلَقَ.",
    "Touche le substitut du complément absolu.": "عَيِّنِ النَّائِبَ عَنِ الْمَفْعُولِ الْمُطْلَقِ.",
    "Renforcer, compter ou préciser la sorte ?": "أَتَأْكِيدٌ أَمْ عَدَدٌ أَمْ نَوْعٌ؟",
    "Quel substitut est-ce ?": "مَا نَوْعُ النَّائِبِ؟",
    "Touche le quasi-maṣdar.": "عَيِّنِ اسْمَ الْمَصْدَرِ.",
    "Touche le nom d'unité.": "عَيِّنِ اسْمَ الْمَرَّةِ.",
    "Touche les deux noms d'action.": "عَيِّنِ الْمَصْدَرَيْنِ.",
    "Écris le nom d'unité de ce verbe.": "اُكْتُبِ اسْمَ الْمَرَّةِ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le nom de manière de ce verbe.": "اُكْتُبِ اسْمَ الْهَيْئَةِ مِنْ هٰذَا الْفِعْلِ.",
    "Écris le nom d'action à mīm de ce verbe.": "اُكْتُبِ الْمَصْدَرَ الْمِيمِيَّ مِنْ هٰذَا الْفِعْلِ.",
    "Touche le complément de cause.": "عَيِّنِ الْمَفْعُولَ لِأَجْلِهِ.",
    "Touche le mot coordonné.": "عَيِّنِ الْمَعْطُوفَ.",
    "Touche la particule d'exhortation ou de reproche.": "عَيِّنْ حَرْفَ التَّحْضِيضِ وَالتَّنْدِيمِ.",
    "Écris le singulier de ce nom.": "اُكْتُبْ مُفْرَدَ هٰذَا الِاسْمِ.",
    # ---- tome 4, chapitre 13 (palier 7) : la précision
    "Touche la précision.": "عَيِّنِ التَّمْيِيزَ.",
    "Touche les deux précisions.": "عَيِّنِ التَّمْيِيزَيْنِ.",
    "Précision de la chose ou précision du rapport ?": "أَهٰذَا تَمْيِيزُ الذَّاتِ أَمْ تَمْيِيزُ النِّسْبَةِ؟",
    "Un nombre, une capacité ou un poids ?": "أَعَدَدٌ أَمْ مَكِيلٌ أَمْ مَوْزُونٌ؟",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فُعْلٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فُعْلٍ.",
    # ---- cours bonus sarf-2, « Révision 3 » : les noms d'action du verbe de trois lettres (même tournure que « sur la mesure {ar|فُعْلٌ} »)
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فُعُولٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فُعُولٍ.",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فُعَالٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فُعَالٍ.",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فَعْلٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فَعْلٍ.",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فَعَلٌ}.": "اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فَعَلٍ.",
    "Touche le nom d'action à mīm du verset.": "عَيِّنِ الْمَصْدَرَ الْمِيمِيَّ فِي الْآيَةِ.",
    "Touche le nom d'action à mīm d'un verbe de plus de trois lettres.": "عَيِّنِ الْمَصْدَرَ الْمِيمِيَّ مِنْ غَيْرِ الْفِعْلِ الثُّلَاثِيِّ.",
    # ---- cours bonus sarf-2, support 6 : les sens de فَعَّلَ et de فَاعَلَ
    "Quel sens de {ar|فَعَّلَ} ?": "مَا مَعْنَى فَعَّلَ هُنَا؟",
    "Quel sens de {ar|فَاعَلَ} ?": "مَا مَعْنَى فَاعَلَ هُنَا؟",
    # ---- cours bonus sarf-2, support 7 : les sens des cinq mesures à deux lettres (même tournure)
    "Quel sens de {ar|اِفْتَعَلَ} ?": "مَا مَعْنَى اِفْتَعَلَ هُنَا؟",
    "Quel sens de {ar|تَفَعَّلَ} ?": "مَا مَعْنَى تَفَعَّلَ هُنَا؟",
    "Quel sens de {ar|تَفَاعَلَ} ?": "مَا مَعْنَى تَفَاعَلَ هُنَا؟",
    # ---- cours bonus sarf-2, support 8 : les sens de اِسْتَفْعَلَ et les mesures à trois lettres ajoutées (même tournure)
    "Quel sens de {ar|اِسْتَفْعَلَ} ?": "مَا مَعْنَى اِسْتَفْعَلَ هُنَا؟",
    "Touche le verbe de la mesure {ar|اِفْعَوْعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْعَوْعَلَ.",
    "Touche tous les verbes de la mesure {ar|تَفَعَّلَ}.": "عَيِّنِ الْأَفْعَالَ الَّتِي عَلَى وَزْنِ تَفَعَّلَ.",
    "Écris le verbe de docilité de ce verbe.": "اُكْتُبْ مُطَاوِعَ هٰذَا الْفِعْلِ.",
    # ---- cours bonus sarf-2, support 9 : les verbes rattachés au verbe de quatre lettres augmenté (même tournure)
    "Quel sens de {ar|تَفَعْلَلَ} ?": "مَا مَعْنَى تَفَعْلَلَ هُنَا؟",
    "Quel sens de {ar|اِفْعَلَلَّ} ?": "مَا مَعْنَى اِفْعَلَلَّ هُنَا؟",
    "Touche le verbe de la mesure {ar|تَفَوْعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ تَفَوْعَلَ.",
    "Touche le verbe de la mesure {ar|تَفَيْعَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ تَفَيْعَلَ.",
    "Le verbe est-il de la mesure {ar|تَفَعْلَلَ} ou rattaché ?": "أَهُوَ عَلَى وَزْنِ تَفَعْلَلَ أَمْ مُلْحَقٌ بِهِ؟",
    "À quel modèle est-il rattaché ?": "بِأَيِّ وَزْنٍ أُلْحِقَ؟",
    "Écris la phrase avec un verbe rattaché.": "اُكْتُبِ الْجُمْلَةَ بِفِعْلٍ مُلْحَقٍ.",
    "Écris la phrase avec {ar|ظَنَّ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ ظَنَّ.",
    "Écris la phrase avec {ar|أَعْلَمَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ أَعْلَمَ.",
    "Écris la phrase avec {ar|أَجْلَسَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ أَجْلَسَ.",
    "Écris la phrase avec {ar|أَذْهَبَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ أَذْهَبَ.",
    "Écris la phrase avec {ar|أَعْطَى}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ أَعْطَى.",
    "Écris la phrase avec {ar|اِنْفَتَحَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ اِنْفَتَحَ.",
    "Écris la phrase avec {ar|تَعِبَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ تَعِبَ.",
    "Écris la phrase avec {ar|جَلَسَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ جَلَسَ.",
    "Écris la phrase avec {ar|ذَهَبَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ ذَهَبَ.",
    "Écris la phrase avec {ar|رَجَعَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ رَجَعَ.",
    "Écris la phrase avec {ar|شَرِبَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ شَرِبَ.",
    "Écris la phrase avec {ar|ضَرَبَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ ضَرَبَ.",
    "Écris la phrase avec {ar|نَبَحَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ نَبَحَ.",
    "Écris la phrase avec {ar|صَبَرَ}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ صَبَرَ.",
    "Écris la phrase avec {ar|وَعَى}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ وَعَى.",
    "Écris la phrase avec {ar|دَعَا}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ دَعَا.",
    "Écris la phrase avec {ar|مَشَى}.": "اُكْتُبِ الْجُمْلَةَ بِالْفِعْلِ مَشَى.",
    "Touche le verbe à hamza.": "عَيِّنِ الْفِعْلَ الْمَهْمُوزَ.",
    "Touche le verbe doublé.": "عَيِّنِ الْفِعْلَ الْمُضَعَّفَ.",
    "Touche le verbe incomplet.": "عَيِّنِ الْفِعْلَ النَّاقِصَ.",
    "Touche le verbe défectueux.": "عَيِّنِ الْفِعْلَ الْمُعْتَلَّ.",
    "Écris le verbe de docilité de ce verbe, de la mesure {ar|اِفْعَنْلَلَ}.": "اُكْتُبْ مُطَاوِعَ هٰذَا الْفِعْلِ عَلَى وَزْنِ اِفْعَنْلَلَ.",
    "A-t-il un complément d'objet ?": "أَلَهُ مَفْعُولٌ بِهِ؟",
    "Que dit le verbe de la phrase ?": "مَاذَا يَقُولُ الْفِعْلُ فِي هٰذِهِ الْجُمْلَةِ؟",
    "Le verbe en {ar|فَعَّلَ} a-t-il le même sens que son verbe de trois lettres ?": "أَمَعْنَى هٰذَا الْفِعْلِ مِثْلُ مَعْنَى فِعْلِهِ الثُّلَاثِيِّ أَمْ لَا؟",
    # ---- tome 4, chapitre 14 (palier 7) : l'état (formules du livre : « عَيِّنِ الْحَالَ وَصَاحِبَهَا », « عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ »)
    "Touche l'état.": "عَيِّنِ الْحَالَ.",
    "Touche les deux états.": "عَيِّنِ الْحَالَيْنِ.",
    "Touche le propriétaire de l'état.": "عَيِّنْ صَاحِبَ الْحَالِ.",
    "Touche la phrase d'état.": "عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ.",
    "Touche la phrase d'état (deux mots).": "عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ (كَلِمَتَانِ).",
    "Touche la phrase d'état (trois mots).": "عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ (ثَلَاثُ كَلِمَاتٍ).",
    # ---- cours bonus Al-Ajroumiya, chapitre 21 : l'adverbe et l'état
    "Vague ou précis ?": "أَهٰذَا مُبْهَمٌ أَمْ مُخْتَصٌّ؟",
    "Quel est le lien ?": "مَا الرَّابِطُ؟",
    "Adverbe ou état ?": "أَهٰذَا ظَرْفٌ أَمْ حَالٌ؟",
    # ---- tome 4, chapitre 15 (palier 7) : l'exception (termes du livre : « عَيِّنِ الْمُسْتَثْنَى وَالْمُسْتَثْنَى مِنْهُ »)
    "Touche le mot exclu.": "عَيِّنِ الْمُسْتَثْنَى.",
    "Touche le mot d'où l'on exclut.": "عَيِّنِ الْمُسْتَثْنَى مِنْهُ.",
    "Touche l'outil d'exception.": "عَيِّنْ أَدَاةَ الِاسْتِثْنَاءِ.",
    "Touche l'outil d'exception (deux mots).": "عَيِّنْ أَدَاةَ الِاسْتِثْنَاءِ (كَلِمَتَانِ).",
    "Exception liée ou coupée ?": "أَهٰذَا الِاسْتِثْنَاءُ مُتَّصِلٌ أَمْ مُنْقَطِعٌ؟",
    "Exception complète ou vidée ?": "أَهٰذَا الِاسْتِثْنَاءُ تَامٌّ أَمْ مُفَرَّغٌ؟",
    "Exception affirmative ou non affirmative ?": "أَهٰذَا الِاسْتِثْنَاءُ مُوجَبٌ أَمْ غَيْرُ مُوجَبٍ؟",
    # ---- tome 4, chapitre 16 (palier 7) : le nūn d'insistance (le livre dit : « أَكِّدِ الْأَفْعَالَ الْآتِيَةَ بِنُونِ التَّوْكِيدِ الثَّقِيلَةِ »)
    "Touche le verbe qui porte le noūn d'insistance.": "عَيِّنِ الْفِعْلَ الَّذِي لَحِقَتْهُ نُونُ التَّوْكِيدِ.",
    "Écris ce verbe avec le noūn d'insistance lourd.": "أَكِّدْ هٰذَا الْفِعْلَ بِنُونِ التَّوْكِيدِ الثَّقِيلَةِ.",
    "Complète avec le verbe qui porte le noūn d'insistance.": "أَكْمِلْ بِالْفِعْلِ الَّذِي لَحِقَتْهُ نُونُ التَّوْكِيدِ.",
    "Complète avec la réponse du serment.": "أَكْمِلْ بِجَوَابِ الْقَسَمِ.",
    # ---- tome 4, chapitre 17 (palier 7) : le diptote (le livre dit : « عَيِّنِ الْمَمْنُوعَ مِنَ الصَّرْفِ فِيمَا يَأْتِي »)
    "Touche le diptote.": "عَيِّنِ الْمَمْنُوعَ مِنَ الصَّرْفِ.",
    "Touche les deux diptotes.": "عَيِّنِ الْمَمْنُوعَيْنِ مِنَ الصَّرْفِ.",
    "Touche le nom diptote.": "عَيِّنِ الِاسْمَ الْمَمْنُوعَ مِنَ الصَّرْفِ.",
    "Touche les noms diptotes.": "عَيِّنِ الْأَسْمَاءَ الْمَمْنُوعَةَ مِنَ الصَّرْفِ.",
    "Touche les noms propres.": "عَيِّنِ الْأَعْلَامَ.",
    "Réponds en arabe.": "أَجِبْ بِالْعَرَبِيَّةِ.",
    # ---- sarf-1, chapitre 6 : le verbe de quatre lettres (même modèle que les formules du tome 4, chapitres 6 à 9)
    "Touche le verbe de la mesure {ar|فَعْلَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ فَعْلَلَ.",
    "Touche le verbe de la mesure {ar|تَفَعْلَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ تَفَعْلَلَ.",
    "Présent, impératif ou nom d'action ?": "أَمُضَارِعٌ أَمْ أَمْرٌ أَمْ مَصْدَرٌ؟",
    # sarf-1, chapitre 7 : même modèle que les formules des chapitres 6 et 9
    "Touche le verbe de la mesure {ar|اِفْعَنْلَلَ}.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَى وَزْنِ اِفْعَنْلَلَ.",
    # ajroumiya, chapitre 1 : les trois sortes de mots, les temps du verbe (palier 7, même modèle que les formules des tomes 3 et 4)
    "Touche le verbe.": "عَيِّنِ الْفِعْلَ.",
    "Touche la particule.": "عَيِّنِ الْحَرْفَ.",
    "Touche les noms.": "عَيِّنِ الْأَسْمَاءَ.",
    "Touche la particule réservée aux verbes.": "عَيِّنِ الْحَرْفَ الَّذِي يَخْتَصُّ بِالْأَفْعَالِ.",
    "Quelle sorte de mot ?": "مَا نَوْعُ الْكَلِمَةِ؟",
    "Quel temps ?": "مَا زَمَانُ الْفِعْلِ؟",
    "Quelle sorte de particule ?": "مَا نَوْعُ الْحَرْفِ؟",
    "Écris le verbe.": "اُكْتُبِ الْفِعْلَ.",
    # ajroumiya, chapitre 2 : les signes du nom, du verbe et de la particule
    "Touche la préposition.": "عَيِّنْ حَرْفَ الْجَرِّ.",
    "Touche les particules.": "عَيِّنِ الْحُرُوفَ.",
    "Touche le mot qui a un tanwīn.": "عَيِّنِ الْكَلِمَةَ الَّتِي فِيهَا تَنْوِينٌ.",
    "Touche le nom à qui l'on attribue le jugement.": "عَيِّنِ الِاسْمَ الَّذِي نُسِبَ إِلَيْهِ الْحُكْمُ.",
    "Quel signe a ce nom ?": "مَا عَلَامَةُ هٰذَا الِاسْمِ؟",
    "Ce signe fait reconnaître quelle sorte de mot ?": "هٰذِهِ عَلَامَةُ أَيِّ نَوْعٍ مِنَ الْكَلِمَةِ؟",
    # ajroumiya, chapitre 4 : les marques de l'iʿrāb et la damma
    "Touche le verbe au jussif.": "عَيِّنِ الْفِعْلَ الْمَجْزُومَ.",
    "Touche le mot au nominatif.": "عَيِّنِ الْكَلِمَةَ الْمَرْفُوعَةَ.",
    "Touche le mot dont la marque du nominatif est la ḍamma.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ رَفْعِهَا الضَّمَّةُ.",
    "Touche le présent dont la marque du nominatif est la ḍamma.": "عَيِّنِ الْفِعْلَ الْمُضَارِعَ الَّذِي عَلَامَةُ رَفْعِهِ الضَّمَّةُ.",
    # ---- Al-Ajroumiya, chapitre 5 : les marques de remplacement du nominatif
    "Touche le mot dont la marque du nominatif est le wāw.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ رَفْعِهَا الْوَاوُ.",
    "Touche les mots dont la marque du nominatif est le wāw.": "عَيِّنِ الْكَلِمَاتِ الَّتِي عَلَامَةُ رَفْعِهَا الْوَاوُ.",
    "Touche le mot dont la marque du nominatif est l'alif.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ رَفْعِهَا الْأَلِفُ.",
    "Touche le verbe dont la marque du nominatif est le maintien du noūn.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَامَةُ رَفْعِهِ ثُبُوتُ النُّونِ.",
    "Quelle marque du nominatif ?": "مَا عَلَامَةُ الرَّفْعِ؟",
    "Au nominatif, ce mot prend-il la ḍamma ou une lettre ?": "أَعَلَامَةُ رَفْعِهَا ضَمَّةٌ أَمْ حَرْفٌ؟",
    "Au nominatif, ce nom prend-il la ḍamma ou le wāw ?": "أَعَلَامَةُ رَفْعِ هٰذَا الِاسْمِ الضَّمَّةُ أَمِ الْوَاوُ؟",
    "Cette condition est-elle générale ou particulière ?": "أَهٰذَا الشَّرْطُ عَامٌّ أَمْ خَاصٌّ؟",
    "Pronom sujet ou marque du nominatif ?": "أَضَمِيرُ فَاعِلٍ هٰذَا أَمْ عَلَامَةُ إِعْرَابٍ؟",
    # ---- Al-Ajroumiya, chapitre 6 : les marques de l'accusatif
    "Touche le mot à l'accusatif.": "عَيِّنِ الْكَلِمَةَ الْمَنْصُوبَةَ.",
    "Touche le mot dont la marque de l'accusatif est l'alif.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ نَصْبِهَا الْأَلِفُ.",
    "Touche le mot dont la marque de l'accusatif est la kasra.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ نَصْبِهَا الْكَسْرَةُ.",
    "Touche le mot dont la marque de l'accusatif est le yā'.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ نَصْبِهَا الْيَاءُ.",
    "Touche le verbe dont la marque de l'accusatif est la suppression du noūn.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَامَةُ نَصْبِهِ حَذْفُ النُّونِ.",
    "Touche le duel.": "عَيِّنِ الْمُثَنَّى.",
    "Duel ou pluriel masculin sain ?": "أَمُثَنًّى هٰذَا أَمْ جَمْعُ الْمُذَكَّرِ السَّالِمِ؟",
    "Ce nom est-il au singulier ou un pluriel brisé ?": "أَهٰذَا الِاسْمُ مُفْرَدٌ أَمْ جَمْعُ تَكْسِيرٍ؟",
    "Ce nom est-il au nominatif ou à l'accusatif ?": "أَهٰذَا الِاسْمُ مَرْفُوعٌ أَمْ مَنْصُوبٌ؟",
    "Ce verbe est-il au nominatif ou à l'accusatif ?": "أَهٰذَا الْفِعْلُ مَرْفُوعٌ أَمْ مَنْصُوبٌ؟",
    "Où la fatḥa marque-t-elle l'accusatif ?": "فِي أَيِّ مَوْضِعٍ تَكُونُ الْفَتْحَةُ عَلَامَةً لِلنَّصْبِ؟",
    "Quelle est la marque de l'accusatif de ce mot ?": "مَا عَلَامَةُ نَصْبِ هٰذِهِ الْكَلِمَةِ؟",
    "Ce verbe est à l'accusatif : quelle est sa marque ?": "هٰذَا الْفِعْلُ مَنْصُوبٌ، فَمَا عَلَامَةُ نَصْبِهِ؟",
    "Si ce mot est à l'accusatif, quelle est sa marque ?": "إِنْ كَانَتْ هٰذِهِ الْكَلِمَةُ مَنْصُوبَةً فَمَا عَلَامَةُ نَصْبِهَا؟",
    # ---- Al-Ajroumiya, chapitre 7 : les marques du génitif
    "Touche le mot au génitif.": "عَيِّنِ الْكَلِمَةَ الْمَجْرُورَةَ.",
    "Touche les mots au génitif.": "عَيِّنِ الْكَلِمَاتِ الْمَجْرُورَةَ.",
    "Touche le mot dont la marque du génitif est le yā'.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ جَرِّهَا الْيَاءُ.",
    "Touche le nom dont la marque du génitif est le yā'.": "عَيِّنِ الِاسْمَ الَّذِي عَلَامَةُ جَرِّهِ الْيَاءُ.",
    "Touche le mot dont la marque du génitif est la fatḥa.": "عَيِّنِ الْكَلِمَةَ الَّتِي عَلَامَةُ جَرِّهَا الْفَتْحَةُ.",
    "Si ce mot est au génitif, quelle est sa marque ?": "إِنْ كَانَتْ هٰذِهِ الْكَلِمَةُ مَجْرُورَةً فَمَا عَلَامَةُ جَرِّهَا؟",
    "Quelle est la marque du génitif de ce mot ?": "مَا عَلَامَةُ جَرِّ هٰذِهِ الْكَلِمَةِ؟",
    "Ce duel prend-il l'alif ou le yā' ?": "أَعَلَامَةُ هٰذَا الْمُثَنَّى الْأَلِفُ أَمِ الْيَاءُ؟",
    # ---- Al-Ajroumiya, chapitre 8 : le tanwin et le diptote
    "Quel est l'état de ce nom ?": "مَا حَالُ هٰذَا الِاسْمِ؟",
    "Quel est ce tanwīn ?": "أَيُّ تَنْوِينٍ هٰذَا؟",
    "De quelle sorte est ce tanwīn ?": "مَا نَوْعُ هٰذَا التَّنْوِينِ؟",
    "Féminin réel ou figuré ?": "أَحَقِيقِيٌّ هٰذَا الْمُؤَنَّثُ أَمْ مَجَازِيٌّ؟",
    "Quel alif du féminin ce nom porte-t-il ?": "أَيُّ أَلِفِ تَأْنِيثٍ فِي هٰذَا الِاسْمِ؟",
    "Quelle est la raison de forme de ce nom propre ?": "مَا الْعِلَّةُ اللَّفْظِيَّةُ فِي هٰذَا الْعَلَمِ؟",
    "Ce nom propre est-il détourné ?": "أَهٰذَا الْعَلَمُ مَعْدُولٌ؟",
    "Touche l'adjectif diptote.": "عَيِّنِ الصِّفَةَ الْمَمْنُوعَةَ مِنَ الصَّرْفِ.",
    "Touche le nom propre détourné.": "عَيِّنِ الْعَلَمَ الْمَعْدُولَ.",
    "Touche le nombre détourné.": "عَيِّنِ الْعَدَدَ الْمَعْدُولَ.",
    "Quelle est la marque du jussif de ce verbe ?": "مَا عَلَامَةُ جَزْمِ هٰذَا الْفِعْلِ؟",
    "Ce verbe est-il à finale saine ou à finale défectueuse ?": "أَهٰذَا الْفِعْلُ صَحِيحُ الْآخِرِ أَمْ مُعْتَلُّ الْآخِرِ؟",
    "Touche le verbe dont la marque du jussif est le soukoūn.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَامَةُ جَزْمِهِ السُّكُونُ.",
    "Touche le verbe dont la marque du jussif est la suppression de la lettre défectueuse.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَامَةُ جَزْمِهِ حَذْفُ حَرْفِ الْعِلَّةِ.",
    "Touche le verbe dont la marque du jussif est la suppression du noūn.": "عَيِّنِ الْفِعْلَ الَّذِي عَلَامَةُ جَزْمِهِ حَذْفُ النُّونِ.",
    "Ce verbe est-il au nominatif ou au jussif ?": "أَهٰذَا الْفِعْلُ مَرْفُوعٌ أَمْ مَجْزُومٌ؟",
    "Ce mot varie-t-il par les voyelles ou par les lettres ?": "أَتُعْرَبُ هٰذِهِ الْكَلِمَةُ بِالْحَرَكَاتِ أَمْ بِالْحُرُوفِ؟",
    "Touche les mots dont la marque est une lettre.": "عَيِّنِ الْكَلِمَاتِ الَّتِي تُعْرَبُ بِالْحُرُوفِ.",
    "Quelle est la lettre défectueuse finale du présent ?": "أَيُّ حَرْفِ عِلَّةٍ فِي آخِرِ هٰذَا الْفِعْلِ؟",
    "Quelle est la marque du dernier mot de la phrase ?": "مَا عَلَامَةُ إِعْرَابِ آخِرِ كَلِمَةٍ فِي هٰذِهِ الْجُمْلَةِ؟",
    "Écris chaque mot à l'accusatif, puis au génitif.": "اُكْتُبْ كُلَّ كَلِمَةٍ مَنْصُوبَةً ثُمَّ مَجْرُورَةً.",
    "Écris chaque nom à l'accusatif, puis au génitif.": "اُكْتُبْ كُلَّ اسْمٍ مَنْصُوبًا ثُمَّ مَجْرُورًا.",
    "Écris chaque verbe à l'accusatif, puis au jussif.": "اُكْتُبْ كُلَّ فِعْلٍ مَنْصُوبًا ثُمَّ مَجْزُومًا.",
    # ajroumiya, chapitre 11 : les outils du jussif
    "Un seul verbe, ou deux ?": "أَيَجْزِمُ فِعْلًا وَاحِدًا أَمْ فِعْلَيْنِ؟",
    "Touche l'outil qui met le verbe au jussif.": "عَيِّنِ الْجَازِمَ.",
    "L'outil met-il le présent à l'accusatif ou au jussif ?": "أَتَنْصِبُ هٰذِهِ الْأَدَاةُ الْفِعْلَ الْمُضَارِعَ أَمْ تَجْزِمُهُ؟",
    "Interdiction ou prière ?": "أَنَهْيٌ هٰذَا أَمْ دُعَاءٌ؟",
    "Le temps, le lieu ou la manière ?": "أَلِلزَّمَانِ أَمْ لِلْمَكَانِ أَمْ لِلْكَيْفِيَّةِ؟",
    "Une personne, le temps ou le lieu ?": "أَلِلْعَاقِلِ أَمْ لِلزَّمَانِ أَمْ لِلْمَكَانِ؟",
    "Avec quelle personne ?": "أَمَعَ الْغَائِبِ أَمْ مَعَ الْمُتَكَلِّمِ أَمْ مَعَ الْمُخَاطَبِ؟",
    # ajroumiya, chapitre 12 : le nominatif et le sujet du verbe
    "Touche le sujet du verbe.": "عَيِّنِ الْفَاعِلَ.",
    "Touche le nom de {ar|كَانَ}.": "عَيِّنِ اسْمَ كَانَ.",
    "Ce rôle est-il au nominatif ou à l'accusatif ?": "أَهٰذِهِ الْوَظِيفَةُ مَرْفُوعَةٌ أَمْ مَنْصُوبَةٌ؟",
    "Quelle est la marque du nominatif du sujet ?": "مَا عَلَامَةُ رَفْعِ الْفَاعِلِ؟",
    "Le sujet apparent a pour marque…": "مَا عَلَامَةُ رَفْعِ الْفَاعِلِ الظَّاهِرِ؟",
    "Le pronom sujet est-il visible ou caché ?": "أَهٰذَا الضَّمِيرُ بَارِزٌ أَمْ مُسْتَتِرٌ؟",
    "Le sujet de ce verbe est-il visible ou caché ?": "أَضَمِيرُ فَاعِلِ هٰذَا الْفِعْلِ بَارِزٌ أَمْ مُسْتَتِرٌ؟",
    "Le sujet de ce verbe est…": "أَضَمِيرُ فَاعِلِ هٰذَا الْفِعْلِ بَارِزٌ أَمْ مُسْتَتِرٌ؟",
    "Le sujet du verbe est-il un nom apparent ou un pronom ?": "أَيَكُونُ الْفَاعِلُ اسْمًا ظَاهِرًا أَمْ ضَمِيرًا؟",
    "Le sujet du verbe est-il apparent ou est-il un pronom ?": "أَيَكُونُ الْفَاعِلُ اسْمًا ظَاهِرًا أَمْ ضَمِيرًا؟",
    "De quelle sorte est le sujet du verbe ?": "مَا نَوْعُ فَاعِلِ هٰذَا الْفِعْلِ؟",
    "Le sujet du verbe porte-t-il la marque du nominatif, ou est-il à la place du nominatif ?": "أَيَكُونُ الْفَاعِلُ مَرْفُوعًا أَمْ فِي مَحَلِّ الرَّفْعِ؟",
    "L'action vient-elle du sujet, ou l'état est-il en lui ?": "أَيَقَعُ الْفِعْلُ مِنَ الْفَاعِلِ أَمْ يَقُومُ بِهِ؟",
    "Ce pronom désigne celui qui parle, celui à qui l'on parle ou celui dont on parle ?": "أَهٰذَا الضَّمِيرُ لِلْمُتَكَلِّمِ أَمْ لِلْمُخَاطَبِ أَمْ لِلْغَائِبِ؟",
    # ajroumiya, chapitre 13 : le substitut du sujet
    "Touche le substitut du sujet.": "عَيِّنِ النَّائِبَ عَنِ الْفَاعِلِ.",
    "Touche le verbe au passif.": "عَيِّنِ الْفِعْلَ الْمَبْنِيَّ لِلْمَجْهُولِ.",
    "Touche le complément d'objet.": "عَيِّنِ الْمَفْعُولَ بِهِ.",
    "Touche le verbe dont le substitut est un pronom visible.": "عَيِّنِ الْفِعْلَ الَّذِي نَائِبُ فَاعِلِهِ ضَمِيرٌ بَارِزٌ.",
    "Le pronom est-il collé ou isolé ?": "أَهٰذَا الضَّمِيرُ مُتَّصِلٌ أَمْ مُنْفَصِلٌ؟",
    "Quel est le pronom sujet de ce verbe ?": "مَا ضَمِيرُ الْفَاعِلِ فِي هٰذَا الْفِعْلِ؟",
    "Touche le verbe dont le sujet est le wāw du groupe.": "عَيِّنِ الْفِعْلَ الَّذِي فَاعِلُهُ وَاوُ الْجَمَاعَةِ.",
    "Touche le verbe dont le sujet est un pronom visible.": "عَيِّنِ الْفِعْلَ الَّذِي فَاعِلُهُ ضَمِيرٌ بَارِزٌ.",
    "Touche le mot qui contient le pronom sujet.": "عَيِّنِ الْكَلِمَةَ الَّتِي فِيهَا ضَمِيرُ الْفَاعِلِ.",
    "Touche le verbe dont le sujet est un pronom collé.": "عَيِّنِ الْفِعْلَ الَّذِي فَاعِلُهُ ضَمِيرٌ مُتَّصِلٌ.",
    "Touche le verbe dont le sujet est caché.": "عَيِّنِ الْفِعْلَ الَّذِي فَاعِلُهُ ضَمِيرٌ مُسْتَتِرٌ.",
    "Touche le verbe qui porte le tāʾ du féminin.": "عَيِّنِ الْفِعْلَ الَّذِي فِيهِ تَاءُ التَّأْنِيثِ.",
    "Le tāʾ du féminin est-il obligatoire ou permis ?": "أَتَاءُ التَّأْنِيثِ وَاجِبَةٌ أَمْ جَائِزَةٌ؟",
    "La phrase est-elle juste ou fausse ?": "أَهٰذِهِ الْجُمْلَةُ صَحِيحَةٌ أَمْ غَيْرُ صَحِيحَةٍ؟",
    "Écris le présent de chaque pronom.": "اُكْتُبِ الْمُضَارِعَ لِكُلِّ ضَمِيرٍ.",
    "Écris le passé de chaque pronom.": "اُكْتُبِ الْمَاضِيَ لِكُلِّ ضَمِيرٍ.",
    # ajroumiya, chapitre 14 : le sujet et le prédicat
    "Touche le sujet de la phrase nominale.": "عَيِّنِ الْمُبْتَدَأَ.",
    "Touche l'agent prononcé.": "عَيِّنِ الْعَامِلَ اللَّفْظِيَّ.",
    "Agent prononcé ou agent de sens ?": "أَهٰذَا عَامِلٌ لَفْظِيٌّ أَمْ مَعْنَوِيٌّ؟",
    "Que fait cet agent ?": "مَاذَا يَفْعَلُ هٰذَا الْعَامِلُ؟",
    "Que change cet agent ?": "مَاذَا يُغَيِّرُ هٰذَا الْعَامِلُ؟",
    "Préposition et son nom, ou adverbe ?": "أَهٰذَا جَارٌّ وَمَجْرُورٌ أَمْ ظَرْفٌ؟",
    "Au nominatif, ou à la place du nominatif ?": "أَهٰذَا مَرْفُوعٌ أَمْ فِي مَحَلِّ رَفْعٍ؟",
    "Défini ou indéfini ?": "أَهٰذَا مَعْرِفَةٌ أَمْ نَكِرَةٌ؟",
    "Le prédicat est une phrase nominale ou verbale ?": "أَهٰذَا الْخَبَرُ جُمْلَةٌ اسْمِيَّةٌ أَمْ فِعْلِيَّةٌ؟",
    "Sujet ou prédicat ?": "أَهٰذَا مُبْتَدَأٌ أَمْ خَبَرٌ؟",
    "Nom apparent ou pronom ?": "أَهٰذَا اسْمٌ ظَاهِرٌ أَمْ ضَمِيرٌ؟",
    # Al-Ajroumiya, chapitre 15 (kāna et ses sœurs)
    "Touche le prédicat.": "عَيِّنِ الْخَبَرَ.",
    "Touche le verbe.": "عَيِّنِ الْفِعْلَ.",
    "Touche le verbe (sans le {ar|مَا}).": "عَيِّنِ الْفِعْلَ دُونَ مَا.",
    "Touche le nom de {ar|مَا بَرِحَ}.": "عَيِّنِ اسْمَ مَا بَرِحَ.",
    "Touche le nom de {ar|بَاتَ}.": "عَيِّنِ اسْمَ بَاتَ.",
    "Quel verbe ?": "أَيُّ فِعْلٍ يَدُلُّ عَلَى هٰذَا؟",
    "Dans quelle famille ?": "فِي أَيِّ قِسْمٍ هٰذِهِ الْكَلِمَةُ؟",
    "Quelle famille ?": "فِي أَيِّ قِسْمٍ هٰذِهِ الْكَلِمَةُ؟",
    "Quelle condition ?": "مَا شَرْطُهُ؟",
    "Quelle conjugaison ?": "أَيُّ تَصَرُّفٍ هٰذَا؟",
    "Que dit cette phrase ?": "مَاذَا تَقُولُ هٰذِهِ الْجُمْلَةُ؟",
    "{ar|ظَلَّ} ou {ar|بَاتَ} ?": "أَظَلَّ هٰذَا أَمْ بَاتَ؟",
    "« kāna » incomplet ou complet ?": "أَنَاقِصٌ هٰذَا الْفِعْلُ أَمْ تَامٌّ؟",
    # ---- chapitre 16 d'ajroumiya (inna et ses sœurs)
    "Touche le nom de {ar|إِنَّ}.": "عَيِّنِ اسْمَ إِنَّ.",
    "Touche le nom de {ar|لَكِنَّ}.": "عَيِّنِ اسْمَ لَكِنَّ.",
    "Touche le prédicat de {ar|لَعَلَّ}.": "عَيِّنْ خَبَرَ لَعَلَّ.",
    "Quelle lettre ?": "أَيُّ حَرْفٍ هٰذَا؟",
    # ---- chapitre 17 d'ajroumiya (ẓanna et ses sœurs)
    "Touche le premier complément d'objet.": "عَيِّنِ الْمَفْعُولَ بِهِ الْأَوَّلَ.",
    "Touche le deuxième complément d'objet.": "عَيِّنِ الْمَفْعُولَ بِهِ الثَّانِيَ.",
    # ---- chapitre 18 d'ajroumiya (les suiveurs : l'adjectif et la coordination)
    "Touche le suiveur.": "عَيِّنِ التَّابِعَ.",
    "Touche l'adjectif.": "عَيِّنِ النَّعْتَ.",
    "Touche le nom défini.": "عَيِّنِ الْمَعْرِفَةَ.",
    "Touche la lettre de coordination.": "عَيِّنْ حَرْفَ الْعَطْفِ.",
    "Touche le pronom qui revient sur le relatif.": "عَيِّنِ الْعَائِدَ.",
    # ---- chapitre 19 d'ajroumiya (la confirmation et le substitutif)
    "Touche le mot qui confirme.": "عَيِّنِ الْمُؤَكِّدَ.",
    "Touche le mot confirmé.": "عَيِّنِ الْمُؤَكَّدَ.",
    "Touche le substitutif.": "عَيِّنِ الْبَدَلَ.",
    # ---- chapitre 20 d'ajroumiya (le complément d'objet, les pronoms, le complément absolu)
    "Du même mot ou de même sens ?": "أَلَفْظِيٌّ هٰذَا أَمْ مَعْنَوِيٌّ؟",
    "Touche les deux compléments d'objet.": "عَيِّنِ الْمَفْعُولَيْنِ.",
    "Combien de compléments d'objet le verbe demande-t-il ici ?": "كَمْ مَفْعُولًا بِهِ يَطْلُبُ هٰذَا الْفِعْلُ؟",
    "Quelle sorte de complément d'objet est-ce ?": "أَيُّ نَوْعٍ مِنَ الْمَفْعُولِ بِهِ هٰذَا؟",
    "Le complément d'objet est-il avant le verbe ou après ?": "أَيَأْتِي الْمَفْعُولُ بِهِ بَعْدَ الْفِعْلِ أَمْ يَسْبِقُهُ؟",
    "Quelle est la marque de l'accusatif du complément d'objet ?": "مَا عَلَامَةُ نَصْبِ الْمَفْعُولِ بِهِ؟",
    "Range chaque mot : est-ce un suiveur ?": "أَهٰذَا تَابِعٌ أَمْ لَا؟",
    "Le mot contient-il un pronom collé, ou est-il un pronom isolé ?": "أَفِي هٰذِهِ الْكَلِمَةِ ضَمِيرٌ مُتَّصِلٌ أَمْ هِيَ ضَمِيرٌ مُنْفَصِلٌ؟",
    "Touche le pronom isolé.": "عَيِّنِ الضَّمِيرَ الْمُنْفَصِلَ.",
    "Le mot dit-il le temps, ou seulement l'événement ?": "أَيَدُلُّ هٰذَا عَلَى الْحَدَثِ مَعَ الزَّمَانِ أَمْ عَلَى الْحَدَثِ وَحْدَهُ؟",
    "Que fait le nom d'action à l'accusatif ?": "أَيُؤَكِّدُ عَامِلَهُ أَمْ يُبَيِّنُ نَوْعَهُ أَمْ يُبَيِّنُ عَدَدَهُ؟",
    "À quoi sert le nom d'action à l'accusatif ?": "أَيُؤَكِّدُ عَامِلَهُ أَمْ يُبَيِّنُ نَوْعَهُ أَمْ يُبَيِّنُ عَدَدَهُ؟",
    "Quelle sorte de substitut ?": "أَيُّ نَوْعٍ مِنَ النَّائِبِ هٰذَا؟",
    "Touche le mot qui renforce le verbe.": "عَيِّنِ الْمُؤَكِّدَ لِلْفِعْلِ.",
    "Touche le mot qui prend la place du complément absolu.": "عَيِّنِ النَّائِبَ عَنِ الْمَفْعُولِ الْمُطْلَقِ.",
    "Le verbe est-il dit, ou le nom d'action prend-il sa place ?": "أَيُذْكَرُ الْفِعْلُ أَمْ يَنُوبُ عَنْهُ الْمَصْدَرُ؟",
    # ---- chapitre 22 d'ajroumiya (la précision et l'exception)
    "Liée ou coupée ?": "أَهٰذَا الِاسْتِثْنَاءُ مُتَّصِلٌ أَمْ مُنْقَطِعٌ؟",
    "Complète ou incomplète ?": "أَهٰذَا الِاسْتِثْنَاءُ تَامٌّ أَمْ نَاقِصٌ؟",
    "Une lettre, un nom ou un verbe ?": "أَهٰذَا حَرْفٌ أَمِ اسْمٌ أَمْ فِعْلٌ؟",
}

# Une consigne dont le terme arabe n'est enseigné qu'à partir d'un chapitre n'est écrite qu'à partir de celui-ci.
A_PARTIR_DE = {
    "Touche le diptote.": "l17",
    "Touche les deux diptotes.": "l17",
    "Touche le nom diptote.": "l17",
    "Touche les noms diptotes.": "l17",
    "Touche les noms propres.": "l17",
    "Réponds en arabe.": "l17",
    "Touche le verbe qui porte le noūn d'insistance.": "l16",
    "Écris ce verbe avec le noūn d'insistance lourd.": "l16",
    "Complète avec le verbe qui porte le noūn d'insistance.": "l16",
    "Complète avec la réponse du serment.": "l16",
    "Touche le verbe de la condition.": "l15",
    "Touche le verbe de la condition ({ar|فِعْلُ الشَّرْطِ}).": "l15",
    "Touche le verbe de la réponse.": "l15",
    "Touche le verbe de la réponse ({ar|جَوَابُ الشَّرْطِ}).": "l15",
    "Touche la réponse ({ar|جَوَابُ الشَّرْطِ}).": "l15",
    "Touche l'outil de condition.": "l15",
    "Touche le prédicat de {ar|صَارَ}.": "l17",
    "Touche le prédicat de {ar|أَصْبَحَ}.": "l17",
    "Touche le verbe de la mesure {ar|اِنْفَعَلَ}.": "l05",
    "Écris le verbe de résultat de ce verbe.": "l05",
    "Touche le verbe de la mesure {ar|اِفْتَعَلَ}.": "l06",
    "Touche tous les verbes de la mesure {ar|اِفْتَعَلَ}.": "l06",
    "Écris ce verbe à la mesure {ar|اِفْتَعَلَ}.": "l06",
    "Touche le verbe de la mesure {ar|اِفْعَلَّ}.": "l07",
    "Touche les verbes de la mesure {ar|اِفْعَلَّ}.": "l07",
    "Touche le verbe de la mesure {ar|اِفْعَالَّ}.": "l07",
    "Touche tous les verbes de la mesure {ar|اِفْعَالَّ}.": "l07",
    "Touche le prédicat de {ar|عَسَى}.": "l07",
    "Touche le prédicat de {ar|عَسَى} (deux mots).": "l07",
    "Touche le verbe de la mesure {ar|اِسْتَفْعَلَ}.": "l08",
    "Touche tous les verbes de la mesure {ar|اِسْتَفْعَلَ}.": "l08",
    "Touche le verbe à l'accusatif.": "l08",
    "Touche le 1ᵉʳ complément d'objet.": "l08",
    "Touche la particule qui met le verbe à l'accusatif.": "l08",
    "Touche le verbe de quatre lettres.": "l09",
    "Touche le verbe de la mesure {ar|اِفْعَلَلَّ}.": "l09",
    "Touche le pronom de séparation.": "l09",
    "Touche le nom d'action d'un verbe de quatre lettres.": "l09",
    "Ce mot est-il un pronom isolé, ou contient-il un pronom collé ?": "l10",
    "Touche le pronom isolé.": "l10",
    "Touche le mot qui contient un pronom collé.": "l10",
    "Quel pronom collé ce verbe contient-il ?": "l10",
    "Touche le verbe qui contient la noūn des femmes.": "l10",
    "Touche le pronom isolé de l'accusatif.": "l10",
    "Touche le pronom isolé du nominatif.": "l10",
    "Touche le nom d'action annexé à celui qui fait l'action.": "l10",
    "Mets le complément d'objet avant le verbe.": "l10",
    "Écris le nom d'action, sur la mesure {ar|فَعِيلٌ}.": "l10",
    "Les deux pronoms sont-ils du même rang ?": "l10",
    "De quelle personne s'agit-il ?": "l10",
    "Présent ou impératif ?": "l10",
    "Touche le complément de temps ou de lieu.": "l11",
    "Touche le complément absolu.": "l11",
    "Touche le substitut du complément absolu.": "l11",
    "Renforcer, compter ou préciser la sorte ?": "l11",
    "Quel substitut est-ce ?": "l11",
    "Touche le quasi-maṣdar.": "l11",
    "Touche le nom d'unité.": "l11",
    "Touche les deux noms d'action.": "l11",
    "Écris le nom d'unité de ce verbe.": "l11",
    "Écris le nom de manière de ce verbe.": "l11",
    "Écris le nom d'action à mīm de ce verbe.": "l11",
    "Touche le complément de cause.": "l12",
    "Touche le mot coordonné.": "l12",
    "Touche la particule d'exhortation ou de reproche.": "l12",
    "Écris le singulier de ce nom.": "l12",
    "Touche la précision.": "l13",
    "Touche les deux précisions.": "l13",
    "Précision de la chose ou précision du rapport ?": "l13",
    "Un nombre, une capacité ou un poids ?": "l13",
    "Écris le nom d'action de ce verbe, sur la mesure {ar|فُعْلٌ}.": "l13",
    "Touche l'état.": "l14",
    "Touche les deux états.": "l14",
    "Touche le propriétaire de l'état.": "l14",
    "Touche la phrase d'état.": "l14",
    "Touche la phrase d'état (deux mots).": "l14",
    "Touche la phrase d'état (trois mots).": "l14",
    "Touche le mot exclu.": "l15",
    "Touche le mot d'où l'on exclut.": "l15",
    "Touche l'outil d'exception.": "l15",
    "Touche l'outil d'exception (deux mots).": "l15",
    "Exception liée ou coupée ?": "l15",
    "Exception complète ou vidée ?": "l15",
    "Exception affirmative ou non affirmative ?": "l15",
}

# « Écris le nom d'outil de ce verbe, sur le modèle {ar|مِفْعَلَةٌ}. » : le modèle est repris tel quel.
MODELE = re.compile(r"^Écris le nom d'outil de ce verbe, sur le modèle \{ar\|([^}]+)\}\.$")
# Le modèle cité, au génitif : il complète وَزْنِ (« sur le modèle de … »).
MODELES_OUTIL = {"مِفْعَلٌ": "مِفْعَلٍ", "مِفْعَالٌ": "مِفْعَالٍ", "مِفْعَلَةٌ": "مِفْعَلَةٍ"}


def arabe_pour(francais: str, chapitre: str = "l99"):
    """La consigne arabe qui correspond exactement à [francais] dans ce chapitre, ou None."""
    clef = francais.replace(NB, " ")
    if not NIVEAU.startswith("medine"):
        chapitre = "l99"  # cours bonus (sarf-1…) : tout ce qu'enseignent les tomes 3 et 4 est déjà connu
    if chapitre < A_PARTIR_DE.get(clef, "l00"):
        return None
    if clef in CONSIGNES:
        return CONSIGNES[clef]
    m = MODELE.match(clef)
    if m and m.group(1) in MODELES_OUTIL:
        return f"اُكْتُبِ {NOM_OUTIL} مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ {MODELES_OUTIL[m.group(1)]}."
    return None


def traiter(chapitre: str, ecrire: bool, remplacer: bool = False):
    faits, restes = 0, {}
    for chemin in sorted((RACINE / chapitre).glob("*.json")):
        if chemin.name in ("chapter.json", "items.json"):
            continue
        brut = chemin.read_text(encoding="utf-8")
        donnees = json.loads(brut)
        change = False
        for ecran in donnees.get("screens", []):
            fr = ecran.get("instruction")
            if not fr:
                continue
            deja = "instructionAr" in ecran
            if deja and not remplacer:
                continue
            ar = arabe_pour(fr, chapitre)
            if ar is None:
                restes[fr] = restes.get(fr, 0) + 1
                continue
            if deja:
                if ecran["instructionAr"] == ar:
                    continue
                ecran["instructionAr"] = ar
            else:
                neuf = {}
                for k, v in ecran.items():
                    neuf[k] = v
                    if k == "instruction":
                        neuf["instructionAr"] = ar
                ecran.clear()
                ecran.update(neuf)
            faits += 1
            change = True
        if change and ecrire:
            chemin.write_text(g.dump(g.conv(donnees)) + "\n", encoding="utf-8")
    return faits, restes


def main():
    ecrire = "--ecrire" in sys.argv
    remplacer = "--remplacer" in sys.argv
    chapitres = [a for a in sys.argv[1:] if not a.startswith("--")]
    if not chapitres:
        sys.exit(__doc__)
    for chapitre in chapitres:
        faits, restes = traiter(chapitre, ecrire, remplacer)
        verbe = "écrites" if ecrire else "à écrire"
        print(f"{chapitre} : {faits} consignes arabes {verbe} ; {sum(restes.values())} restent en français")
        for fr, n in sorted(restes.items(), key=lambda x: -x[1])[:60]:
            print(f"    {n:3d} × {fr}")


if __name__ == "__main__":
    main()
