# Tome de Médine 4, révision 1 (`medine-t4.r01`)

Premier des **quatre chapitres de révision de fin de tome** (niveau `medine-t4`), placé après le chapitre 17 : dossier `medine-t4/r01/`, libellé « Révision 1 » (champ `label`), `number` 17 (celui du dernier cours ; non contrôlé pour un chapitre à libellé, et masqué par le libellé), `immersion` 7. Aucun changement de `core/` ni de l'app : du contenu, la ligne `"r01"` de `medine-t4/level.json` et deux formules arabes ajoutées à la table de `tools/consignes_arabes.py` (`Touche le verbe invariable.` → `عَيِّنِ الْفِعْلَ الْمَبْنِيَّ.` et `Touche le nom au génitif.` → `عَيِّنِ الِاسْمَ الْمَجْرُورَ.`).

## Support

Un PDF de diapositives (« Livre de Médine, Révision 1 », 46 pages dont deux de titre, une de logo et une de droits) : **uniquement le rappel de `الْمَبْنِيُّ وَالْمُعْرَبُ`**, première moitié : `الْمَبْنِيُّ` (définition, `كُلُّ الْحُرُوفِ مَبْنِيٌّ`), l'arbre des trois sortes de mots invariables, les dix familles de particules, les verbes invariables (le passé et ses trois fins, l'impératif, le présent avec un nūn), les sept sortes de noms invariables (démonstratifs et leur tableau, interrogatifs, relatifs et leur tableau, nombre composé, noms de condition et leur tableau, pronoms isolés, collés, tableaux de `كَتَبَ`). Aucun exercice, aucun mot nouveau.

## Plan du chapitre (10 activités, 103 écrans)

| Partie | Activités |
|---|---|
| L'invariable | `revue-1` (définition, les sept sortes de noms invariables de cette révision, tri particule / verbe / nom) |
| Les particules | `revue-2` (les dix familles) |
| Les verbes | `revue-3` (lesquels sont invariables), **`grammar-1`** (le passé : fatha, sukūn ou damma), **`grammar-2`** (l'impératif : sukūn ou chute du nūn ; le présent avec les deux nūns) |
| Les noms | `revue-4` (démonstratifs), `revue-5` (interrogatifs et relatifs), `revue-6` (nombre composé, noms de condition), `revue-7` (pronoms) |
| Bilan | `quiz` (16 écrans) |

## Ce qui est nouveau

Presque tout a déjà été enseigné (tome 3, chapitre 1 ; tome 4, chapitres 1 et 10 ; tomes 1 et 2) : les activités `revue-*` sont des `review` sans carte et reprennent les phrases du professeur en blocs `rappel` (arabe d'abord) quand tous leurs mots sont enseignés (vérifié par script). **Deux points de grammaire n'avaient jamais été enseignés** (vérifié par recherche dans tout le contenu : `ضَمِيرُ رَفْعٍ مُتَحَرِّكٌ`, `مَبْنِيٌّ عَلَى السُّكُونِ` pour un passé en `تَ`, `عَلَى الضَّمِّ` pour `كَتَبُوا`, `مَبْنِيٌّ عَلَى حَذْفِ النُّونِ` pour l'impératif) ; ils forment les deux activités `grammar` :

- `grammar-1` : le passé est invariable sur la fatha (rien d'attaché, le `تْ` du féminin, l'alif du duel : `كَتَبَ`, `كَتَبَتْ`, `كَتَبَا`), sur le sukūn (un pronom sujet qui porte une voyelle : `كَتَبْتَ`, `كَتَبْنَا`, `كَتَبْنَ`) ou sur la damma (le wāw du pluriel : `كَتَبُوا`). Les trois phrases d'analyse sont celles du professeur ; le résumé arabe est sa règle (`RES`).
- `grammar-2` : l'impératif est invariable sur la marque du jussif de son présent (`اُكْتُبْ` sur le sukūn, `اُكْتُبُوا` sur la chute du nūn) ; la même règle donne `اُكْتُبِي`, `اُكْتُبَا`, `اُدْعُ`, `اُكْتُبْنَ` (ajout classique certain, signalé dans l'astuce) ; le présent est invariable sur la fatha avec le nūn d'insistance **qui touche directement le verbe** (précision du chapitre 16 ajoutée) et sur le sukūn avec le nūn des femmes.

## Écarts avec le PDF et choix faits

- Le professeur écrit `هَذَا` sans l'alif suscrit : on écrit `هٰذَا` (convention du projet).
- **La liste des sept noms invariables** de cette révision (démonstratifs, interrogatifs, relatifs, nombre composé, noms de condition, certains adverbes, pronoms) remplace les noms-verbes du tome 3 par les noms de condition : une note de `revue-1` le dit (les deux listes sont justes).
- Le professeur dit `كُلُّ الْحُرُوفِ مَبْنِيٌّ` (prédicat au singulier) : citation conservée.
- Le tableau du professeur dit « sauf le duel » pour les démonstratifs et les relatifs : `revue-4` et `revue-5` le disent ; `أَيٌّ` (variable) est signalé parmi les noms de condition.
- Les exercices de saisie précisent le nombre et le genre quand le français ne le dit pas (« plusieurs hommes », « à un homme »), et acceptent la variante avec pronom explicite (`نَحْنُ كَتَبْنَا`).
- Un chapitre de révision est normalement sans nouveauté ; celui-ci garde le libellé « Révision 1 » (voulu par l'utilisateur) malgré ses deux `grammar`, comme `medine-t2.r01`.

## Relecture

Trois relecteurs indépendants (arabe et fidélité aux PDF ; exercices ; français et pédagogie), chaque remarque vérifiée avant correction. Corrigé : le tableau « le présent avec un nūn » (précisé : le nūn d'insistance ou le nūn des femmes), « tous les noms de condition sont invariables » (sauf `أَيٌّ`), « ils deux » → « eux deux », le nūn d'insistance sans « directement » (note et vrai/faux), « le démonstratif est invariable » (sauf au duel), des réponses justes ajoutées (`مَا كَتَبَ`, variantes avec pronom, `فِي الْفَصْلِ ثَلَاثَةَ عَشَرَ طَالِبًا`), une carte de tri (`إِيَّاهُ`, qui contient le `هُ` collé) remplacée par `أَنْتَ`.
