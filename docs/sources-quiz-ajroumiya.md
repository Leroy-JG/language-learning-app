# Le grand défi d'« Al-Ajroumiya » (`ajroumiya/exam`), examen final maison

Cours bonus `ajroumiya` (plan : `docs/ajroumiya-vue-densemble.md`, § 10). **Le professeur n'a donné aucun quiz ni examen pour ce cours** : cet examen est **écrit par nous**,
dans le style des examens des tomes de Médine et de `sarf-1` (`docs/sources-quiz-sarf1.md`, `docs/content-format.md` § 9.15). Aucune clé de réponse n'existe : chaque réponse est établie par la grammaire,
vérifiée contre ce que **le cours de l'app enseigne** (fiches `docs/sources-ajroumiya-lecon-N.md`), puis relue par trois relecteurs indépendants (arabe ; exercices et fidélité au cours ; français et traduction).

## Place et règles

| Dossier | Libellé | Placé | Palier d'immersion | Questions | Points |
|---|---|---|---|---|---|
| `exam` | Le grand défi (valide le cours) | **après `l25`, à la fin du cours** | 7 | 84 | 100 |

- `number` 25 (celui de `l25`, le dernier chapitre numéroté), `label` « Le grand défi ». Une seule partie, une seule activité `exam` (`ajroumiya.exam.exam#1` à `#84`).
- **Règles d'un défi noté** (§ 9.15) : une seule tentative par question, voyelles toujours affichées, note sur 20, **réussi à 12/20** (60 % des points). Que des écrans `question` (2 à 12 choix) et `multi` (tout ou rien, 2 ou 3 points) :
  **pas de `fill_table` ni d'écran « analyse »** dans un défi noté ; les questions d'analyse des chapitres deviennent des questions à choix dont les choix ne diffèrent que par la fonction, le cas ou la marque (jamais deux à la fois).
- **Énoncés en arabe** (`prompt.ar`), avec leur traduction française dans `hint` (derrière « FR »). Les formules reprennent celles du matn et du cours (`كَمْ …؟`, `مَا إِعْرَابُ …؟`, `لِمَاذَا …؟`, `مَا عَلَامَةُ …؟`). Une question (`إِيَّاكِ ضَرَبْتُ`) a quatre choix **en français**, parce que ce sont des sens.
- **Interface** : le niveau porte `"bonus": true` : badge « Cours validé » et message « Tu as validé ce cours ! » (code déjà livré avec `sarf-1`).
- Le fichier est généré par un script Python (hors du dépôt) avec `tools/generateur_contenu.py` ; l'ordre des choix est mélangé à l'exécution, l'ordre du fichier n'a pas d'importance.

## Contenu : treize parties, dans l'ordre du cours

| Partie | Chapitres | Questions | Points | Ce qui est demandé |
|---|---|---|---|---|
| 1. L'énoncé et ses trois parties | `l01`, `l02` | 6 | 7 | un énoncé parmi des groupes de mots, la condition qui manque à `كِتَابُ زَيْدٍ`, la définition du verbe, l'impératif, les cinq signes du nom, les signes du verbe (`multi`) |
| 2. L'iʿrāb et le bināʾ | `l03`, `l04` | 9 | 11 | définition de l'iʿrāb, ses quatre sortes, les cas des noms (`multi`), les trois causes du sous-entendu (`الثِّقَلُ`, `التَّعَذُّرُ`, `الْمُنَاسَبَةُ`), le bināʾ, un nom invariable, les quatre places de la damma |
| 3. Les marques du nominatif | `l05` | 7 | 9 | le wāw (deux places), l'alif du duel, le nūn des cinq verbes, les cinq noms (`multi`, 3 points), le yā' de « mon », un des cinq verbes, le nūn des femmes |
| 4. Les marques de l'accusatif | `l06` | 6 | 7 | les cinq marques, l'alif des cinq noms, le yā' du duel, la kasra du pluriel féminin sain, la chute du nūn, le yā' (`multi`), `إِنَّ الْمُسْلِمِينَ` |
| 5. Les marques du génitif | `l07` | 3 | 3 | les trois places de la kasra, le diptote à la fatha, un nom propre qui prend la fatha |
| 6. Le tanwin et le diptote | `l08` | 5 | 5 | les quatre tanwin, le tanwin de `مُسْلِمَاتٌ`, les deux raisons de sens, `يَزِيدُ`, `مَصَابِيحُ` |
| 7. Le jussif et le résumé | `l09` | 3 | 5 | la suppression de la lettre défectueuse, la chute du nūn, les sortes de mots qui varient par les lettres (`multi`, 3 points) |
| 8. Les verbes et les outils | `l10`, `l11` | 7 | 10 | la fatha du passé selon le livre, les quatre lettres du présent (`multi`, 3 points), les dix outils de l'accusatif, ceux qui en font partie (`multi`), `لَمْ`, un outil de deux verbes, la réponse liée par `فَ` |
| 9. Le sujet et le prédicat | `l12`–`l14` | 5 | 5 | les sept mots au nominatif, le substitut du sujet, le prédicat, ses sortes, le sujet indéfini permis |
| 10. `كَانَ`, `إِنَّ`, `ظَنَّ` | `l15`–`l17` | 5 | 6 | le prédicat de `كَانَ`, ses sœurs (`multi`), le nom de `إِنَّ`, les six lettres, le second complément de `ظَنَّ` |
| 11. Les suiveurs | `l18`, `l19` | 7 | 10 | les quatre suiveurs (`multi`, 3 points), les cinq sortes de défini, quels mots sont définis (`multi`), les dix lettres de coordination, `ثُمَّ`, la confirmation, le substitutif du tout et d'une partie |
| 12. Les mots à l'accusatif | `l20`–`l24` | 14 | 14 | les quinze accusatifs, le complément d'objet, le complément absolu, `إِيَّاكِ ضَرَبْتُ`, l'adverbe de temps et de lieu, l'état, la précision, l'exception (accusatif, nominatif, génitif après `غَيْرَ`), `لَا` de négation du genre, le nom interpellé (nom propre simple), le complément de cause et d'accompagnement |
| 13. Les mots au génitif | `l25` | 7 | 8 | les trois sortes, les trois causes sur trois phrases, le sens de `بِ`, les lettres du serment (`multi`), l'annexion avec `لِ` et avec `مِنْ` |

## Choix faits

- **Les chiffres sont ceux du cours** : « cinq signes du nom » (le génitif, le tanwin, l'article, les prépositions avec les lettres du serment, l'attribution `الْإِسْنَادُ`), « quatre tanwin », « dix outils de l'accusatif », « sept mots au nominatif », « cinq sortes de défini », « dix lettres de coordination », « quinze mots à l'accusatif » ; chaque chiffre est vérifié dans les chapitres.
- **Les `multi` ont leur liste exacte** : les cinq noms (`أَبُوكَ`, `أَخُوكَ`, `حَمُوكَ`, `فُوكَ`, `ذُو مَالٍ`, avec `عَمُّكَ` et `اِبْنُكَ` en mauvais choix, 3 points), les lettres du serment, les quatre sortes qui varient par les lettres, les quatre suiveurs. Les mauvais choix ne sont jamais des éléments que le cours enseigne comme justes (par exemple `هُنَّ` n'est pas proposé, le sixième des cinq noms `هَنُوكَ` n'est pas proposé).
- **Aucune question sur ce qui se discute** : les controverses signalées dans les chapitres (le tāʾ du serment, `رُبَّ` du peu ou du beaucoup, la forme du passif de `بَاعَ`, `مُذْ` et `مُنْذُ`) ne sont pas posées.
- **Pas de choix identiques sans harakat** : une question sur `مُسْلِمِينَ` et `مُسْلِمَيْنِ` (même squelette) est posée avec des choix français (« un duel », « un pluriel masculin sain »).
- **Une question n'en trahit pas une autre** : la définition du bināʾ n'est pas un mauvais choix de la question sur l'iʿrāb (remplacée par un changement du sens des mots).
- **Mots d'exemple** : tous sont des mots ou des phrases déjà enseignés (matn, exemples du professeur ou phrases des exercices) ; aucun mot nouveau, aucune carte (`items.json` est vide).
- **Écarts d'une première version** (84 questions gardées sur 124 écrites) : 40 questions ont été retirées pour tenir la durée d'un défi (une passe de 100 points) ; les parties dont les questions étaient les plus nombreuses (le génitif, l'accusatif) ont été allégées, pas supprimées.

## Relectures

Trois relecteurs indépendants (arabe ; exercices et fidélité au cours ; français et traduction). Remarques **vérifiées une à une** avant correction.

- **Aucune erreur d'arabe ni de réponse désignée** n'a été trouvée par le relecteur arabe (harakat, accord des nombres, formules, citations du matn).
- **Reprises** :
  - l'explication des cinq signes du nom omettait l'attribution `الْإِسْنَادُ` (le professeur compte les lettres du serment avec les prépositions) ;
  - l'explication de `جَاءَ الْقَاضِي` disait que le yā' « précède » la damma (c'est lui qui devrait la porter) ;
  - « `حَتَّى` met le présent à l'accusatif » contredisait le cours (c'est un `أَنْ` caché qui agit) : la question demande maintenant « parmi les dix outils du livre » ;
  - les mauvais choix `رَجُلٌ قَائِمٌ` et `طَالِبٌ جَالِسٌ` (deux mots, lisibles comme un nom suivi d'un adjectif) remplacés par des phrases nominales complètes sans raison : `طَالِبٌ فِي الْفَصْلِ`, `رَجُلٌ فِي الدَّارِ` ;
  - le mauvais choix « état » de `كَانَ زَيْدٌ قَائِمًا` (défendable avec `كَانَ` complet) remplacé par `نَعْتٌ مَنْصُوبٌ` ;
  - six explications donnaient la réponse de la question suivante (liste des endroits de la damma, des dix outils, des défini, des quatre iʿrāb, des cinq verbes, nombre de mots à l'accusatif) : réécrites sans énumération ;
  - termes alignés sur le cours : `نَائِبُ الْفَاعِلِ`, `بَدَلُ الْبَعْضِ مِنَ الْكُلِّ`, `بَدَلُ الشَّيْءِ مِنَ الشَّيْءِ`, `بَدَلُ الْغَلَطِ` ;
  - français : « outil… il met au jussif » (et non « elle jussivent »), « passé simple », la phrase sur le wāw de `يَكْتُبُونَ` (« ils »), trois explications précisées ;
  - le test de `core` qui compte les quiz notés du cours passe de 44 à 45 ;
  - les points : le `multi` des quatre lettres du présent passe à 3 points (comme les autres `multi` à six choix et quatre bonnes réponses) ; l'adverbe de lieu et le nom interpellé (les deux manques signalés) sont rétablis, trois questions très faciles sont retirées.
- **Gardé tel quel** : « quinze mots à l'accusatif » (le schéma du professeur : onze plus quatre suiveurs) ; `لَا رَجُلَ` : « elle met le nom à l'accusatif, sans tanwin » (le matn ; les Basriens disent « invariable sur la fatha », la question demande ce que fait `لَا`) ; `بَدَلٌ` pour `جَاءَ زَيْدٌ أَخُوكَ` (l'exemple du livre) ; les choix de `أَحْمَدُ` / `مُحَمَّدٌ` / `عَلِيٌّ` (le tanwin visible désigne un peu la réponse, mais la question porte sur la marque).
- **Notions du cours sans question** (volontaire) : les douze pronoms, les douze outils de la condition et leurs sens, le détail des cinq verbes, les trois états du nom après `لَا`.
