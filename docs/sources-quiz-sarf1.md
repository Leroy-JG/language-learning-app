# Le grand défi de « Morphologie 1 » (`sarf-1/exam`), examen final maison

Cours bonus `sarf-1` (plan : `docs/sarf1-vue-densemble.md`, § 10). **Le professeur n'a donné aucun quiz ni examen pour ce cours** :
cet examen est **écrit par nous**, dans le style des examens des tomes de Médine (`docs/sources-quiz-t4.md`,
`docs/content-format.md` § 9.15). Aucune clé de réponse n'existe : chaque réponse est établie par la grammaire, vérifiée contre ce que
le **cours de l'app enseigne** (fiches `docs/sources-sarf1-lecon-1.md` à `docs/sources-sarf1-lecon-9.md`), puis relue par trois relecteurs
indépendants (arabe, exercices, français et fidélité au cours).

## Place et règles

| Dossier | Libellé | Placé | Palier d'immersion | Questions | Points |
|---|---|---|---|---|---|
| `exam` | Le grand défi (valide le cours) | **après `l09`, à la fin du cours** | 7 | 81 | 100 |

- `number` 8 (celui de `l09`, le dernier chapitre numéroté), `label` « Le grand défi ». Une seule partie, une seule activité `exam`.
- **Règles d'un défi noté** (§ 9.15) : une seule tentative par question, voyelles toujours affichées, note sur 20, **réussi à 12/20**
  (60 % des points). Que des écrans `question` (2 à 12 choix) et `multi` (tout ou rien) : **pas de `fill_table`** (réponse tout ou rien dans
  un défi noté) ; les questions de production des chapitres (conjuguer, donner la mesure) deviennent des choix de formes qui ne diffèrent
  que par une voyelle ou une lettre.
- **Énoncés en arabe** (`prompt.ar`), avec leur traduction française derrière « FR » (`hint`). Les formules reprennent celles du cours
  (`مَا وَزْنُ …؟`, `مَا مُضَارِعُ …؟`, `مَا مَصْدَرُ …؟`, `مَا مِنْ مَعَانِي …؟`) et celles du professeur (définitions du sarf et du nahw,
  du `جَامِدٌ` et du `مُشْتَقٌّ`, `الْفَرْقُ … فِي الْحَرَكَةِ قَبْلَ الْآخِرِ`, `لَا تَزِيدُ عَلَى سَبْعَةِ أَحْرُفٍ`).
- **Interface** : le badge « Tome validé » et le message « Tu as validé ce tome ! » deviennent « Cours validé » et « Tu as validé ce cours ! »
  quand `level.json` porte `"bonus": true` (champ `bonus` de `LevelFile`, `strings.xml` : `level_validated_bonus`, `end_exam_done_bonus`).
  Les tomes ne sont pas touchés.
- Le fichier est généré par un script Python (hors du dépôt) avec `tools/generateur_contenu.py` ; l'ordre des choix est mélangé à l'exécution
  (`shuffle`), l'ordre du fichier n'a pas d'importance.

## Contenu : huit parties, dans l'ordre du cours (les chapitres 4 et 5 forment une seule partie)

| Partie | Chapitres | Questions | Points | Ce qui est demandé |
|---|---|---|---|---|
| 1. Le sarf et la balance | `l01` | 7 | 8 | définition du sarf (le nahw en mauvais choix), pluriel de `مِيزَانٌ`, mesure de `كِتَابٌ`, `مَكْتَبٌ`, `زَيْدٌ` (le tanwin n'est pas une lettre), lettres ajoutées de `اِسْتَكْتَبَ`, les mots que le sarf n'étudie pas |
| 2. Le verbe dépouillé | `l02` | 8 | 9 | mesure du verbe de quatre lettres, les six portes, présent de `عَظُمَ`, mesures de `عَلِمَ` et `جَلَسَ`, `كُلْ` = `عُلْ`, dictionnaires classés par la racine, les verbes `فَعُلَ` |
| 3. Une lettre ajoutée | `l03` | 9 | 11 | mesures `فَاعَلَ` / `فَعَّلَ` (le doublement est une lettre ajoutée), nom d'action, présent, impératif, sens de `أَفْعَلَ`, `فَاعَلَ`, `قَتَّلَ` |
| 4. Deux lettres ajoutées | `l04`, `l05` | 18 | 26 | `اِفْتَعَلَ` / `اِنْفَعَلَ` (le `ن` de la racine), `ت` devenu `ط`, `تَفَاعَلَ`, `اِفْعَلَّ`, `اِفْعَالَّ`, `اِسْتَفْعَلَ`, les sens des mesures, la damma du présent, l'impératif du verbe doublé |
| 5. Le verbe de quatre lettres | `l06`, `l07` | 12 | 13 | `فَعْلَلَ`, `تَفَعْلَلَ`, `اِفْعَلَلَّ`, `اِفْعَنْلَلَ`, présent et noms d'action, `بَسْمَلَ`, les sens (`تَفَعْلَلَ`, `اِفْعَلَلَّ`, `اِفْعَنْلَلَ`), les dix lettres d'ajout |
| 6. Tous les verbes ensemble | `l07` | 6 | 7 | verbes de quatre lettres augmentés, cinq mesures à deux lettres, les quatre formes de quatre mesures |
| 7. Le sarf des noms | `l08` | 12 | 15 | `جَامِدٌ` (le `مُشْتَقٌّ` est posé par ses exemples), nom de trois, quatre, cinq lettres, minimum et maximum, les sept dérivés, mesures et sortes |
| 8. Les participes | `l09` | 9 | 11 | participes actif et passif de verbes de trois lettres, autres verbes, verbe creux, `اِحْمَرَّ`, voyelle qui les distingue, le participe passif d'un verbe intransitif |

Total : 81 questions, 100 points (le fichier donne les ids `sarf-1.exam.exam#1` à `#81`).

## Choix faits

- **Six portes, pas cinq** : la diapositive du professeur n'en montre que cinq (il omet `فَعِلَ يَفْعِلُ`, `وَرِثَ يَرِثُ`) ; l'examen suit le cours de l'app (tome 3 et chapitre 2), qui donne les six, et la correction le dit.
- **`كُلْ` = `عُلْ`** : convention classique du sarf déjà posée au chapitre 2 (on pèse le mot tel qu'il est écrit), pas une mesure « théorique » `اُفْعُلْ`.
- **Sens des mesures** : le professeur dit toujours « parmi les sens ». Les questions de sens sont posées « parmi les sens vus dans le cours » et les mauvais choix sont des sens d'**une autre** mesure du cours, jamais un sens que la mesure peut aussi avoir : par exemple `الْمُطَاوَعَةُ` n'est jamais un mauvais choix pour `أَفْعَلَ` ni pour `اِسْتَفْعَلَ`, qui peuvent aussi l'exprimer.
- **Trois lettres ajoutées** : posé « dans ce cours : deux mesures » (`اِسْتَفْعَلَ`, `اِفْعَالَّ`) ; la correction dit qu'il en existe d'autres (comme aux chapitres 5 et 8 du tome 4).
- **Impératif de `اِحْمَرَّ`** : les trois formes du verbe doublé sont toutes justes (`اِحْمَرَّ`, `اِحْمَرِّ`, `اِحْمَرِرْ`), d'où un `multi`.
- **Le nom d'action n'est pas un dérivé** : parmi les sept noms dérivés de l'examen, on ne propose pas `الْمَصْدَرُ` en mauvais choix (c'est l'origine des dérivés selon l'école de Basra, le verbe selon celle de Kūfa) ; les mauvais choix sont un verbe, un pluriel brisé et un pronom.
- **Pas de nom d'action rare** (`جِلَاسٌ`, `بِعْثَارٌ`…) en mauvais choix : une forme attestée mais absente du cours n'est jamais donnée comme fausse.
- **Ce que le sarf n'étudie pas** (partie 1) : noms invariables (`هٰذَا`) et particules (`مِنْ`, `ثُمَّ`). Les verbes figés et les mots de moins de trois lettres qui ont perdu une lettre ne sont pas posés (les listes varient selon les manuels).
- **Mots d'exemple** : tous sont des verbes ou des noms déjà enseignés (cartes des tomes ou du cours) ; aucun mot nouveau, aucune carte (`items.json` est vide).

## Relecture

Trois relecteurs indépendants (arabe, exercices, français et fidélité au cours). Les remarques vérifiées une à une et leur suite sont notées ci-dessous.

- **Remarques reprises** (toutes vérifiées avant correction) : une damma se met « sur » la lettre, pas « sous » (deux explications) ; l'explication de l'impératif de `اِنْكَسَرَ` et celle du présent de `دَحْرَجَ` situaient la kasra sur la mauvaise lettre (c'est la lettre avant la dernière) ; la question « un nom augmenté n'a pas plus de… » avait deux réponses vraies (« pas plus de sept » implique « pas plus de huit ») : le choix « huit » est retiré ; `مَفْعَلٌ` est l'une des **deux** mesures du nom de lieu (l'autre est `مَفْعِلٌ`) ; le minimum de trois lettres a l'exception de `يَدٌ` ; `اِفْعَالَّ` vient du tome 4, pas de `sarf-1` (l'énoncé le dit) ; « verbe sain » ajouté à la règle du participe actif et passif ; l'impératif de `اِحْمَرَّ` a trois formes (la damma d'accord de `مُدُّ` n'est pas posée : le choix `اِحْمَرُّ` est remplacé par `يَحْمَرُّ`) ; `اِطْمَأَنَّ` (racine parfois donnée sans hamza) est remplacé par `اِشْمَأَزَّ` ; « se forcer » (`التَّكَلُّفُ`) n'est plus mêlé à « l'effort » ; traductions alignées sur les cartes (`عَظُمَ` « il a été grand », `اِنْكَسَرَ` « il s'est cassé », `اِسْتَحْسَنَ` « il a trouvé bien », `تَغَافَلَ` « il a fait le distrait ») ; `سَافَرَ` : on ne dit plus qu'il « vient de `سَفَرَ` » (verbe non enseigné) ; l'alif de liaison est écrit `اِسْمُ` partout ; `مَا مِنْ مَعَانِي` (qui évoque une négation) devient `مَا مَعْنَى وَزْنِ` / `مَا مَعَانِي وَزْنِ` ; « un sens » et non « le sens » ; `مُجَالَسَةٌ` : la note rappelle le modèle `فِعَالٌ` du professeur.
- **Équilibre** : les deux questions jumelles « le nahw » et « le `مُشْتَقٌّ` » (deux choix, la réponse de l'une donnait l'autre) sont remplacées par les sens de `اِفْعَلَلَّ` (`الْمُبَالَغَةُ`) et `اِفْعَنْلَلَ` (`الْمُطَاوَعَةُ`), que l'examen ne couvrait pas ; la question du `جَامِدٌ` passe à trois choix.
- **Non repris** : retirer `فَقُهَ` (`فَقِهَ` « comprendre » existe, de mesure `فَعِلَ`) : l'écran affiche les voyelles ; ajouter les sens de `اِفْتَعَلَ` et de `فَعَّلَ` : l'examen est déjà long (81 questions).
