# Immersion en arabe du tome 3 : choix de contenu

Plan, paliers et principes : `docs/plan-immersion-arabe-t3.md` et `docs/pedagogie.md` §3 bis. Ce fichier garde l'historique des choix faits à chaque étape.

## Étape 2 : palier 1 (chapitres 1 à 3, défis 1 à 3)

- `immersion: 1` : la consigne **par défaut** de chaque type d'exercice (`strings.xml`, `consigne_ar_*`) s'affiche en arabe, le français juste dessous. Les consignes écrites à la main restent en français.
- « Les mots de la classe » (`medine-t3/l01`, `classe-1` et `classe-2`) : 13 éléments (onze verbes d'ordre à l'impératif masculin singulier, `حَرْفٌ` « une lettre », `زَوْجٌ` « une paire »). Détail : `docs/sources-t3-lecon-1.md`.
- Les deux `match` de ces activités ont une consigne française explicite : la consigne arabe par défaut donnerait `صِلْ` et `زَوْجٌ`.
- `صَحِيحٌ أَمْ خَطَأٌ؟` devient `أَصَحِيحٌ أَمْ خَطَأٌ؟` : la hamza d'interrogation est enseignée au tome 1 et la forme avec `أَ` est irréprochable.

## Étape 3 : palier 2 (chapitres 4 à 7, défis 4 à 7)

- `immersion: 2` : consigne arabe, le français derrière « FR ».
- **Consignes écrites à la main** : 165 sur 274 ont un `instructionAr`, par correspondance exacte (`tools/consignes_arabes.py`, table `CONSIGNES`) : « Touche … » = `عَيِّنْ …`, « Écris … de ce verbe » = `اُكْتُبِ … مِنْ هٰذَا الْفِعْلِ`. Restent en français : les classements (« Fatha ou kasra ? », « Qui fait ? Qui subit ? »), les consignes qui portent une information (un sens entre « », un indice) et « Réponds comme dans le texte ».
- **Pluriels** : `أَسْمَاءُ الْفَاعِلِينَ`, `أَسْمَاءُ الْمَفْعُولِينَ`, `أَسْمَاءُ الْمَكَانِ`, `أَسْمَاءُ الْآلَةِ` (relus : ce sont les pluriels usuels) ; une note les enseigne dans l'astuce de chaque chapitre avant leur emploi dans une consigne.
- **« Sur le modèle de … »** : `عَلَى وَزْنِ مِفْعَالٍ` (génitif), pas `وَزْنُهُ مِفْعَالٌ` : le pronom aurait pu se rattacher au verbe.
- **Questions sur les textes** : 16 énoncés passent en arabe (`prompt.ar`), construits avec les mots des textes, le français d'origine (ou une traduction exacte) devient `hint`. Les choix restent en français au palier 2. Trois énoncés ont un sens un peu différent de l'ancien français et leur aide dit ce que dit l'arabe : `l05/dialogue-1#4` (« Où Mahdī travaille-t-il ? », avant « où est-il conférencier »), `l06/practice-1#2` (`كَمْ مُشْتَرِكًا يَعُدُّ الْمُشْرِفُ؟` (`كَمْ` + précision à l'accusatif singulier ; la forme avec `مِنَ` était moins sûre), « Combien de participants le responsable compte-t-il ? » : une première version, « le nombre des participants », pouvait se lire 20 avec les deux absents), `l07/practice-1#2` (`مَا الْآلَاتُ الَّتِي تُرِيدُهَا أُمُّ أَحْمَدَ مِنَ السُّوقِ؟` : « outils », pas « choses », car Umm Aḥmad veut aussi du blé et des lentilles et la réponse désignée ne liste que les outils). L'aide de `l07/dialogue-2#3` dit « triche sur les mesures » (`مُطَفِّفٌ`) et celle de `l07/dialogue-1#3` « de nouvelles choses » (`أَشْيَاءَ`). Les questions de grammaire sur les textes (participes, verset) restent en français.
- **Questions du livre déjà en arabe** (9, ch. 4 à 6) : une traduction exacte en `hint`.
- **Défis** : les 17 énoncés « Quel est le sens de X ? » des défis 5 et 6 deviennent `مَا مَعْنَى كَلِمَةِ X؟` (aide : « Quel est le sens du mot X ? »). Le mot cité est **au génitif** quand c'est un nom (`بُخْلٍ`, `سَنَابِلَ`, `قَحْطٍ`…), car il complète `كَلِمَةِ` : la citation au nominatif (`مَا مَعْنَى بُخْلٌ؟`, ḥikāya) est admise, mais elle aurait pu surprendre un élève qui connaît la règle de l'annexion (chapitre 9) ; `كَلِمَةٌ` est enseigné (tome 1). Les autres formules des défis (« présent du modèle … », « nom d'action du modèle … ») restent en français : leur arabe demande des tournures moins sûres.
- **Titres de parties** (`titleAr`) : الْمُفْرَدَاتُ الْجَدِيدَةُ, النَّصُّ, التَّدْرِيبَاتُ et les titres qui sont un terme de grammaire (اِسْمُ الْفَاعِلِ, اِسْمُ الْمَفْعُولِ, الْفِعْلُ الْأَجْوَفُ, اِسْمُ الْمَكَانِ وَاسْمُ الزَّمَانِ, اِسْمُ الْآلَةِ). Les autres titres (« Le bon modèle », « Quand le verbe est spécial », « Le passif du verbe creux ») restent en français. « Bilan du chapitre » n'est pas un titre de partie visible (le bilan est une carte à part).
- Les vrais/faux sur les textes restent en français jusqu'au palier 3.
