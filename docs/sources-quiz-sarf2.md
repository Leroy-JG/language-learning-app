# Le grand défi de « Morphologie 2 » (`sarf-2/exam`), examen final maison

Cours bonus `sarf-2` (plan et état : `docs/sarf2-vue-densemble.md`). **Le professeur n'a donné aucun quiz ni examen pour ce cours** : cet examen est **écrit par nous**,
dans le style des examens de `sarf-1` (`docs/sources-quiz-sarf1.md`) et d'`ajroumiya` (`docs/sources-quiz-ajroumiya.md`), format `docs/content-format.md` § 9.15. Aucune clé de réponse n'existe : chaque réponse est établie par la grammaire,
vérifiée contre ce que **le cours de l'app enseigne** (fiches `docs/sources-sarf2-revision-N.md`), puis relue par trois relecteurs indépendants (arabe ; exercices ; français et fidélité au cours).
Écrit le 10 décembre, à la demande de l'utilisateur, une fois les onze supports transmis (« le cours sur morphologie 2 est fini »).

## Place et règles

| Dossier | Libellé | Placé | Palier d'immersion | Questions | Points |
|---|---|---|---|---|---|
| `exam` | Le grand défi (valide le cours) | **après `r11`, à la fin du cours** | 7 | 83 | 100 |

- `number` 8 (celui de `r11`, le dernier chapitre numéroté), `label` « Le grand défi ». Une seule partie, une seule activité `exam` (`sarf-2.exam.exam#1` à `#83`).
- **Règles d'un défi noté** (§ 9.15) : une seule tentative par question, voyelles toujours affichées, note sur 20, **réussi à 12/20** (60 % des points). Que des écrans `question` (2 à 12 choix) et `multi` (tout ou rien, 2 points) : pas de `fill_table` ni d'écran « analyse ».
- **Énoncés** : en arabe (`prompt.ar`) avec leur traduction dans `hint` pour les formules du cours (`مَا وَزْنُ …؟`, `مَا مُضَارِعُ …؟`, `مَا مَعْنَى … فِي …؟`, `بِأَيِّ وَزْنٍ أُلْحِقَ …؟`), en français (`prompt.fr`) pour les questions de principe.
- **Interface** : le niveau porte `"bonus": true` : badge « Cours validé » et message « Tu as validé ce cours ! » (code déjà livré avec `sarf-1`). Aucun code nouveau ; le test `TestScoringTest` compte 46 activités notées (une de plus).
- Le fichier est généré par un script Python (hors du dépôt) avec `tools/generateur_contenu.py` ; l'ordre des choix est mélangé à la génération, l'ordre du fichier n'a pas d'importance. `items.json` est vide : aucune carte nouvelle.

## Contenu : onze parties, dans l'ordre du cours

| Partie | Chapitre | Questions | Points | Ce qui est demandé |
|---|---|---|---|---|
| 1. Les portes `فَعُلَ` et `فَعِلَ` | `r01` | 5 | 7 | les exemples du sarf (`multi`), ce que disent les verbes `فَعُلَ`, les verbes `فَعِلَ` (`multi`), le nom d'action `فُعُولَةٌ`, un verbe `فَعِلَ` transitif |
| 2. La porte `فَعَلَ` | `r02` | 7 | 9 | présent de `وَعَدَ` et de `سَأَلَ`, les verbes à la damma (`multi`), la rivalité, la porte la plus large, les lettres de la gorge (`multi`), les sons |
| 3. Les noms d'action du verbe de trois lettres | `r03` | 8 | 10 | `فِعَالٌ` (`multi`), `فُعَالٌ` (`multi`), `فَعْلٌ`, nom d'unité, nom de manière, nom d'action à mīm (`مَفْعَلٌ`, `مَفْعِلٌ`, plus de trois lettres) |
| 4. Le verbe de quatre lettres `فَعْلَلَ` | `r04` | 7 | 7 | l'atteinte, l'outil, le son, « beaucoup » (`كَبْكَبَ`), `جَوْرَبَ` (`فَوْعَلَ`), `قَلْنَسَ` (`فَعْنَلَ`), le nom d'action `زِلْزَالٌ` |
| 5. Le verbe augmenté d'une lettre : `أَفْعَلَ` | `r05` | 8 | 10 | les deux sortes d'ajout, `جَلْبَبَ`, les trois moyens de reconnaître une lettre ajoutée (`multi`), les sens d'`أَفْعَلَ` (entrer dans un lieu, ôter, trouver tel, possesseur en `multi`), le principe « une lettre pour un sens » |
| 6. `فَعَّلَ` et `فَاعَلَ` | `r06` | 8 | 9 | attribuer, ôter, se diriger, abréger une phrase, « beaucoup », `ضَاعَفَ`, la succession, l'attribution (`multi`) |
| 7. Deux lettres ajoutées | `r07` | 9 | 10 | la docilité d'`اِنْفَعَلَ`, le verbe docile de `كَسَرَ`, les sens d'`اِفْتَعَلَ` (`multi`), le partage, la docilité de `فَعَّلَ`, `تَصَبَّرَ`, `تَأَثَّمَ`, `تَنَاوَمَ`, `اِعْوَجَّ` |
| 8. Trois lettres ajoutées | `r08` | 8 | 9 | les quatre mesures (`multi`), `اِسْتَحْجَرَ`, `اِسْتَرْجَعَ`, `اِسْتَقَامَ`, `اِعْشَوْشَبَ`, `اِحْمَارَّ`, la force du sens, `اِسْتَقَرَّ` |
| 9. Le verbe de quatre lettres augmenté | `r09` | 8 | 9 | les sens de `تَفَعْلَلَ` et d'`اِفْعَلَلَّ`, `اِشْمَأَزَّ`, `اِحْرَنْجَمَ`, `يَتَدَحْرَجُ`, `تَشَيْطَنَ` (`تَفَيْعَلَ`), `اِحْرَنْبَى`, les racines de quatre lettres (`multi`) |
| 10. Intransitif et transitif | `r10` | 8 | 12 | l'intransitif par la mesure (`multi`) et par le sens (`multi`), le doublement de `فَرِحَ`, les trois compléments d'`أَعْلَمَ`, la famille d'`أَعْطَى` (`multi`), les six verbes (`multi`), `رَجَعَ` transitif, le nom après une préposition |
| 11. Sain et défectueux | `r11` | 7 | 8 | `وَضَعَ` (`مِثَالٌ`), `نَوَى`, `وَقَى`, les verbes sains (`multi`), `نِمْتُ`, `وَعَيْتُ`, `يَئِسَ` |

Total : 83 questions, 100 points (`sarf-2.exam.exam#1` à `#83`).

## Choix faits

- **« Selon le professeur »** : écrit chaque fois que la réponse est un classement propre au professeur et pas une vérité universelle : `فَعُلَ` jamais transitif, `مَسِيرٌ` en `مَفْعِلٌ`, `ضَاعَفَ` sous « beaucoup » (les dictionnaires y voient surtout la participation), `اِعْتَذَرَ` sous « montrer », le nom après une préposition « à l'accusatif par sa place », `عَلِمَ` et `شَرِبَ` en `فَعِلَ` transitifs, `إِنَّ زَيْدًا جَاءَ` sous la balāgha (diapositives).
- **Aucune forme attestée mais absente du cours en mauvais choix** : ni `تَكَسَّرَ` (docile de `كَسَّرَ`), ni `مَرْجَعٌ` (variante de `مَرْجِعٌ`), ni `يَرْمُو`, ni un verbe qui existe sur plusieurs portes (`ذَهِبَ`, `قَالَ يَقِيلُ`), ni un passif.
- **Questions abandonnées** parce que plusieurs réponses étaient défendables ou que le cours ne tranche pas : le présent de `ذَهَبَ`, `فَرَّحْتُ`, la définition du rattachement `الْإِلْحَاقُ`, `دَعَتْ`, `جَاءُوا ظُلْمًا`.
- **Pas de piste de forme** : les bonnes réponses ont été raccourcies ou les mauvaises allongées quand la plus longue était la bonne (questions 20, `أَقْسَطَ`, nom de manière…).
- **Nombre de points** : la plupart des questions valent 1 point, les `multi` 2 points (3 supprimé après l'ajout du `multi` des quatre mesures du chapitre 8, ramené à 2 pour tenir 100 points).
- **`يَئِسَ`** : classé `مِثَالٌ` comme le fait le professeur (première lettre `ي`) ; la hamza de la deuxième lettre n'est pas un choix proposé, l'explication dit qu'elle ne change pas ce classement.
- **Mots d'exemple** : tous sont des verbes ou des noms déjà vus dans les chapitres du cours ou dans les tomes ; aucune carte nouvelle.

## Relecture

Trois relecteurs indépendants (arabe ; exercices ; français et fidélité au cours). Remarques vérifiées une à une avant correction.

- **Reprises** (explications fausses) : `تَشَيْطَنَ` : le `ي` se glisse après la **première** lettre de la racine (après la `فَاءُ`), pas après la deuxième ; `نِمْتُ` : l'alif tombe devant le sukūn de la **dernière lettre** du verbe (`م`), qui apparaît quand `تُ` s'attache (`تُ` porte une damma, pas un sukūn).
- **Précisions ajoutées** : `الْقَسْطُ` (l'injustice) et `الْقِسْطُ` (l'équité) ne se confondent pas (`أَقْسَطَ`) ; la hamza de `يَئِسَ` ne change pas son classement ; la voyelle de `نِمْتُ` suit le présent (`يَنَامُ`, `يَبِيعُ` → `بِعْتُ`, `يَقُولُ` → `قُلْتُ`) ; `ضَاعَفَ` posé « selon le professeur » ; l'indice de `اِحْمَارَّ` dit « très rouge, plus que `اِحْمَرَّ` » (la force du sens, comme au chapitre 8, plutôt que la remarque du tome 4) ; un mauvais choix de la question 20 allongé.
- **Ordre** : la question de l'attribution de `فَعَّلَ` est remontée avant les sens de `فَاعَلَ` (le cours traite `فَعَّلَ` en entier avant `فَاعَلَ`).
- **Non repris** : aucune ; les relecteurs n'ont trouvé aucune réponse fausse ni aucun distracteur défendable.
