# Tome de Médine 3 : vue d'ensemble

Niveau `medine-t3` (« Tome de Médine 3 »). Dossiers et ids en `lNN` (le numéro du cours), `number` = ordre d'affichage (« Chapitre N »), comme pour le tome 2.

## État

| Cours | Dossier | Chapitre affiché | Contenu | Doc |
|---|---|---|---|---|
| 1 | `l01` | 1 | `الْمَبْنِيُّ وَالْمُعْرَبُ` : variable et invariable, marques de l'`إِعْرَابُ` des noms et des verbes | `docs/sources-t3-lecon-1.md` |
| 2 | `l02` | 2 | `الْحَالُ` : l'état (mot ou phrase), `وَاوُ الْحَالِ`, `وَاوُ الْقَسَمِ`, `وَاوُ الْعَطْفِ`, `لَعَلَّ`, le texte du livre | `docs/sources-t3-lecon-2.md` |
| 3 | `l03` | 3 | `الْفِعْلُ الْمَبْنِيُّ لِلْمَجْهُولِ` : le passif, le substitut du sujet (`نَائِبُ الْفَاعِلِ`), ses voyelles et son accord, le tableau de `سُئِلَ`, les mois de l'hégire, `إِمَّا`, le texte du livre | `docs/sources-t3-lecon-3.md` |

Les cours suivants ne sont pas encore fournis (le cours 3 est le dernier publié ; les exercices 9 à 13 du cours 2 et 7 à 9 et 11 à 17 du cours 3 manquent dans les PDF). Pour en ajouter un : suivre `.claude/skills/nouvelle-lecon/SKILL.md` (partie « Tome 3 »), puis ajouter le dossier à la fin de `chapters` dans `medine-t3/level.json` et une ligne au tableau ci-dessus.

## Particularités du tome 3

- Les supports sont des diapositives (comme au tome 2), avec des pages du livre : zoomer les pages du livre (`pdftoppm -r 220 -f N -l N -png`) pour lire les harakat.
- Le cours 1 reprend beaucoup du tome 1 et du tome 2 : avant d'écrire, chercher chaque terme dans le contenu (`python3 tools/deja_enseigne.py` ne voit que les éléments `present` ; un terme peut aussi être dans une astuce).
- Les ids d'éléments (`w:` / `p:`) restent uniques dans tout le cours : un mot déjà présent en `w:xxx` reçoit `w:xxx-2` s'il s'agit d'un autre mot de même écriture (`w:amil-2`, `w:naba-2`).
- Pas de défi ni d'examen pour l'instant (`level_validated` ne s'affiche que lorsque l'examen d'un tome est réussi).
