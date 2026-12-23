# Défis du tome 4 (quiz du professeur), repris des formulaires collés par l'utilisateur

Même principe que `docs/sources-quiz.md` (tome 1), `docs/sources-quiz-t2.md` (tome 2) et `docs/sources-quiz-t3.md` (tome 3) : les QCM viennent des formulaires du
professeur, collés par l'utilisateur dans la conversation (pas de PDF). Aucune clé de réponse n'a été fournie : chaque réponse a
été établie par la grammaire, vérifiée contre ce que **le cours de l'app enseigne** (fiches `docs/sources-t4-lecon-N.md` et chapitres), puis relue par trois
relecteurs indépendants. Règles des défis : `docs/content-format.md` §9.15 (une seule tentative, voyelles toujours
affichées, note sur 20, réussi à 12/20). Le tome 4 a un grand défi final (`exam`) : sa réussite valide le tome.

## Place dans le parcours

| Dossier | Libellé | Placé après | Palier d'immersion | Questions | Points (professeur) |
|---|---|---|---|---|---|
| `q01` | Défi 1 | chapitre 2 (`l02`) | 5 | 19 | 100 |
| `q02` | Défi 2 | chapitre 4 (`l04`) | 6 | 17 | 100 |
| `q03` | Défi 3 | chapitre 6 (`l06`) | 6 | 19 | 105 (voir plus bas) |
| `q04` | Défi 4 | chapitre 8 (`l08`) | 7 | 20 | 100 |
| `q05` | Défi 5 | chapitre 10 (`l10`) | 7 | 20 | 100 |
| `q06` | Défi 6 | chapitre 12 (`l12`) | 7 | 19 | 100 |
| `q07` | Défi 7 | chapitre 14 (`l14`) | 7 | 19 | 100 |
| `q08` | Défi 8 | chapitre 16 (`l16`) | 7 | 15 | 100 |
| `exam` | Le grand défi (valide le tome 4) | **après `r04`, à la fin du tome** | 7 | 96 | 102 (voir plus bas) |

- **Place du grand défi** : l'utilisateur ne l'a pas précisée. Il est placé en dernier, après les quatre révisions (comme aux tomes 2 et 3, où il ferme le tome). Son `number` est 17, celui de `r04`.
- Les dossiers `q01` à `q08` ont leur `number` égal au chapitre après lequel ils sont placés (`label` « Défi N », donc hors du contrôle de numérotation).
- **Palier d'immersion** : chaque défi prend le palier du chapitre qui le précède (plan `docs/plan-immersion-arabe-t4.md`, § 4 : « les défis et le grand défi suivent le palier du chapitre qui les précède »). Les énoncés sont **ceux du professeur, en arabe** (`prompt.ar`), avec leur traduction française derrière « FR » (`hint`) ; les choix gardent la forme du professeur (arabe, ou français pour le vocabulaire). Les questions de vocabulaire suivent le modèle du tome 3 : `مَا مَعْنَى كَلِمَةِ …؟`.

## Principes (hérités des tomes 2 et 3)

- **Des questions parfois avant la leçon qui les enseigne** : décision de l'utilisateur au tome 3 (« c'est le professeur qui a conçu ces défis et les a placés là »). Au tome 4, les questions de **grammaire** portent presque toutes sur les chapitres déjà vus ; le reste (tomes 1 à 3 : marques du cas, mesures du verbe, jussif) est repris des défis du tome 3, et les explications de la correction donnent la forme et un exemple.
- **Le vocabulaire** : la plupart des mots des formulaires ne sont pas enseignés dans l'app (ils viennent des textes du livre). Ils sont posés tels quels ; la correction donne le sens et, souvent, le mot opposé. Ceux qui l'étaient déjà (au tome 3 : `سِرَاجٌ`, `نَالَ`, `صَارَ`, `اِسْتَوَى`, `عَصَمَ`, `نَبَعَ`, `أَوَى`) sont repris à l'identique.
- **Questions déjà posées** : une question identique à celle d'un défi précédent (marques du cas, définitions du verbe, mesures) est reprise telle quelle dans les défis suivants et dans le grand défi, avec les points du formulaire. Les questions de morphologie communes avec le tome 3 reprennent ses choix et ses explications déjà relus.
- **Questions « plusieurs réponses » à une seule bonne réponse** : quand le professeur écrit « les verbes … » (pluriel) avec une seule bonne réponse, la question est un `multi` : la réponse est exactement un choix (ex. « quels verbes sont de la mesure `فَاعَلَ` ? »).

## Réécritures pour que la réponse soit unique et vraie

**Fautes de frappe et voyelles** : toutes les formes sont vocalisées. `إِيَاي` est `إِيَّايَ` ; `حَرُ امتِناعٍ` est `حَرْفُ اِمْتِنَاعٍ` ; `الَمبنِيُّ` est `الْمَبْنِيُّ` ; `المُستَنَى لَه` est `الْمُسْتَثْنَى لَهُ` ; `حَرفٌ نَافِيةٌ` est `حَرْفُ نَفْيٍ` ; `مُحَرَمًا` est `مُحَرَّمًا` (le hadith) ; `أُفسَدَ` est `أَفْسَدَ` (« corrompre ») ; `خَرِبَتْ المَدِينَةُ` est `خَرِبَتِ الْمَدِينَةُ` ; `الَّذِي المُؤكِدُ` est `الْمُؤَكِّدُ` ; `طَلَبَة` est `طَلَبَةَ` (accusatif de la spécification) ; `تَكتُبِنَ` est `تَكْتُبِينَ`, `يَكتبُونَ` est `يَكْتُبُونَ`.
**Mot du formulaire sans rapport** : `الصَّرفُ` collé comme septième choix des conditions des cinq noms est le titre de la section suivante : écarté.

### Défi 1
- **« Les noms à marques secondaires »** : comme les cinq noms figurent dans la liste du professeur, ils sont une réponse (5 réponses : duel, pluriel masculin sain, pluriel féminin sain, diptote, cinq noms). Le verbe « sans rien d'ajouté à sa fin » et les cinq verbes sont des verbes : la question dit « noms ».
- **Conditions des cinq noms** : singulier, `مُكَبَّرَةٌ` (pas au diminutif), annexé à un mot autre que le `ي` de « mon ».
- **« Le verbe est de deux sortes »** : posé « selon le nombre de lettres de sa racine » (trois ou quatre), comme au tome 3.
- **« Combien de groupes pour le verbe augmenté de trois lettres »** : 3 (une, deux, trois lettres).

### Défi 2
- **`مَا إِعْرَابُ رَجُلَ` / `طَالِبَ`** : `رَجُلَ` est `مَبْنِيٌّ عَلَى مَا يُنْصَبُ بِهِ فِي مَحَلِّ نَصْبٍ` ; `طَالِبَ` (annexé) est `مَنْصُوبٌ` avec la fatha, comme au chapitre 4.
- **États du nom de `لَا`** : `مُفْرَدٌ` et `مُضَافٌ` (les deux du cours). « Pluriel » n'est pas une situation à part (un pluriel est un nom simple) ; le troisième cas du professeur (le nom qui ressemble à un nom annexé) n'est pas proposé, la correction le dit.
- **Sens de `تَفَاعَلَ`** : le formulaire propose `الْمُشَارَكَةُ`, `التَّكَلُّفُ`, `الْمُطَاوَعَةُ`. Or `الْمُطَاوَعَةُ` est aussi un sens de `تَفَاعَلَ` pour certains grammairiens, et `التَّظَاهُرُ` (le sens enseigné au chapitre 4) n'est pas proposé. La question est posée en `multi` (comme au tome 3) : `الْمُشَارَكَةُ` et `التَّظَاهُرُ بِشَيْءٍ` ; mauvais choix : `الطَّلَبُ` (sens de `اِسْتَفْعَلَ`).
- **Sens de `تَفَعَّلَ`** : `الْمُطَاوَعَةُ` (le formulaire propose `الْمُشَارَكَةُ`, sens de `تَفَاعَلَ`). Question gardée telle quelle.

### Défi 3
- **Sens de `اِفْتَعَلَ`** : le formulaire propose `الْمُطَاوَعَةُ` ou `الْمُشَارَكَةُ`. `الْمُشَارَكَةُ` existe aussi pour `اِفْتَعَلَ` (`اِخْتَصَمُوا`, `اِقْتَتَلُوا`) : le choix est **remplacé** par `الدَّلَالَةُ عَلَى قُوَّةِ اللَّوْنِ` (sens de `اِفْعَلَّ`), comme le tome 3 l'avait fait pour `الطَّلَبُ`.
- **Sens de `اِنْفَعَلَ`** : `الْمُطَاوَعَةُ` (seule réponse possible parmi les trois choix).
- **Verbes de la mesure `اِفْتَعَلَ`** : deux listes. Première : `اِضْطَرَبَ` et `اِفْتَقَرَ` (`اِنْفَتَحَ` est de la mesure `اِنْفَعَلَ`). Seconde : `اِصْطَبَرَ`, `اِدَّكَرَ` (de `ذَكَرَ`) et `اِضْطَرَّ` (de `ضَرَّ`) ; `اِنْضَرَبَ` n'existe pas.
- **`مَا إِعْرَابُ مَرِيضًا`** : `مَفْعُولٌ بِهِ ثَانٍ` (comme au chapitre 6) ; `خَبَرُ ظَنَّ` est faux dans ce cours.
- **`خَرِبَتِ الْمَدِينَةُ` sans points** : le formulaire n'a pas de points pour cette question (le total est alors 100 + 5 = 105). Elle en reçoit 5, comme `قَحْطٌ` au défi 5 du tome 3.
- **`ظَنَّ`** : posé « sens **habituel** » (« penser que ») ; dans quelques versets le contexte lui donne un sens proche de la certitude, la correction le dit.
- **`أَيْقَنَ`, `طَغَى`, `تَمَتَّعَ`, `تَفَطَّرَ`** : sens du dictionnaire ; `طَغَى` est écrit avec `ى` (graphie usuelle ; le formulaire a `طَغَا`, forme rare du même verbe).

### Défi 4
- **Outils qui mettent le verbe à l'accusatif** : `أَنْ`, `لَنْ`, `كَيْ`, `إِذَنْ` (`لَمْ` et `لَمَّا` sont des jussifs, `قَدْ` et `إِذَا` ne changent pas le cas).
- **Conditions de `إِذَنْ`** : en tête de phrase, rien entre elle et le verbe, verbe au futur (chapitre 8). Les cas où un serment ou `لَا` s'intercale ne sont pas posés.
- **`جَعَلَ`** : les deux questions précisent le sens « rendre » (`بِمَعْنَى صَيَّرَ`) : `جَعَلَ` « créer » n'a qu'un complément, et `جَعَلَ` « penser » est un verbe de l'esprit. `ظَنَّ وَرَأَى` est posé « `رَأَى` du cœur » (`رَأَى الْقَلْبِيَّةُ`, chapitre 7).
- **Verbe de trois lettres augmenté de trois lettres** : posé « dans ce cours, deux mesures » (`اِسْتَفْعَلَ`, `اِفْعَالَّ`) ; il en existe d'autres (`اِفْعَوْعَلَ`, `اِفْعَوَّلَ`), la correction le dit.
- **Sens de `اِفْعَلَّ`** : le formulaire propose `الدَّلَالَةُ عَلَى الْعُيُوبِ` **et** `الدَّلَالَةُ عَلَى قُوَّةِ اللَّوْنِ` : les deux sont justes (chapitre 7), la question est un `multi` à deux réponses. Sens de `اِسْتَفْعَلَ` : `الطَّلَبُ` et `الْمُصَادَفَةُ` (comme au tome 3).
- **`جُنَّ جُنُونُهُ`** : le formulaire oppose « être possédé par un djinn » à « perdre la tête ». Les deux se disent de ce verbe (le premier est l'origine de la forme passive). Le choix « possédé par un djinn » est **retiré** et remplacé par « il a retrouvé la raison » ; la bonne réponse est « il a perdu la tête (fou de rage) ».
- **`الْفِعْلُ اِسْتَحْيَا`** : deux sens, « avoir de la pudeur » et « laisser en vie » (Coran 2:49).
- **`أَرَاحَ`** : « soulager, reposer ».

### Défi 5
- **Pronoms** : isolés = 2 sortes (nominatif, accusatif) ; collés = 3 sortes (nominatif, accusatif, génitif), comme les diapositives du chapitre 10. Les pronoms isolés de l'accusatif sont ceux de `إِيَّا` ; `كَ`, `هُ`, `تُ` sont des pronoms collés.
- **`رَبِّ`** : le formulaire propose sept formes ; les cinq justes sont celles du livre (`رَبِّ`, `رَبِّيْ`, `رَبَّ`, `رَبَّا`, `رَبِّيَ`), le choix à damma (`رَبُّ`, signalé par certains grammairiens) est **remplacé** par `رَبِّا`, et `رَبُّو` est faux. La question précise « nom appelé » (`يَا رَبِّ`), comme la note du chapitre 9.
- **Pronom de séparation** : « sans place dans l'analyse » (choix du professeur) ; l'autre choix « état » est faux.
- **Sens de `فَعْلَلَ`** : `جَعْلُ شَيْءٍ فِي شَيْءٍ` et `اِخْتِصَارُ كَلَامٍ` ; `الْمُطَاوَعَةُ` est un sens de `تَفَعْلَلَ`.
- **Mesures du verbe de quatre lettres** : « une mesure pour le dépouillé » ; « une lettre ajoutée : `تَفَعْلَلَ` » (question posée au singulier) ; « deux lettres ajoutées : `اِفْعَلَلَّ` et `اِفْعَنْلَلَ` ». Noms d'action (tous passés au nominatif le 23 décembre, `فَعْلَلَةٌ`, dans les quiz des tomes 3 et 4 : c'est la réponse à une question, pas la troisième forme d'une liste `فَعْلَلَ يُفَعْلِلُ فَعْلَلَةً`) : `فَعْلَلَةً`, `تَفَعْلُلًا`, `اِفْعِنْلَالًا`, `اِفْعِلَّالًا` (repris du tome 3).
- **`سَامَ`** : « faire subir » (`سَامَهُ الْعَذَابَ`).

### Défi 6
- **Quatre définitions** (complément d'objet, de temps et de lieu, de cause, absolu) : les mêmes quatre choix, une réponse chacune.
- **Substituts du complément absolu** : le formulaire propose `لَفْظُ "جَمِيعٍ"` à côté de `كُلّ وَبَعْض`. Le cours (chapitre 11) ne cite que `كُلٌّ`, `بَعْضٌ` et `أَيٌّ` ; la place de `جَمِيعٌ` est discutée : le choix est **retiré** (comme au tome 3 pour un choix discuté). Restent `كُلٌّ وَبَعْضٌ`, le démonstratif, le nom d'action de même sens et le nombre (justes) et `الْحَالُ` (faux).
- **`لِأَجْلِهِ` quand une condition manque** : « on le met au génitif avec `لِ` » (comme le chapitre 12). Le choix « on met le nom d'action au nominatif » est faux.
- **Trois conditions** : `قَلْبِيٌّ`, `عِلَّةٌ`, même sujet et même moment (chapitre 12).

### Défi 7
- **« Le propriétaire de l'état peut être `مَعْرِفَةً` »** : le formulaire écrit « défini » ; c'est une faute (le défini est la règle, la question n'aurait pas de sens). La question est posée « **indéfini** » (`نَكِرَةً`). Les justifications du cours (chapitre 14) : après une négation, une interdiction ou une question ; l'état passe devant (`تَأَخَّرَ عَنِ الْحَالِ`, le propriétaire vient après l'état) ; le nom est précisé par un adjectif ou une annexion. Les choix `تَقَدَّمَ عَلَى الْحَالِ` et `لَمْ يُخَصَّصْ…` sont faux. Le formulaire écrit `بَعْدَ نَهْيٍ وَنَفْيٍ` : écrit `نَفْيٍ أَوْ نَهْيٍ` (c'est un « ou »).
- **« On peut mettre la précision au génitif sauf… »** (les quatre choix sont à l'accusatif : le mot exclu d'une phrase affirmative) : `تَمْيِيزُ الْعَدَدِ` **et** `تَمْيِيزُ النِّسْبَةِ` (la diapositive du chapitre 13 dit « sauf la précision du rapport et celle du nombre »). Question en `multi`.
- **`هٰذَا بَابٌ حَدِيدًا`** : le nom de la matière dont la chose est faite ; le professeur la compte comme une précision et le génitif est permis : « Vrai » (`بَابٌ مِنْ حَدِيدٍ`, `بَابُ حَدِيدٍ`). L'explication dit que certains grammairiens y voient plutôt un état invariable. La notion n'est pas enseignée au chapitre 13 (choix du professeur).
- **`شَرَعَ` et `بَوَّأَ`** : le formulaire pose les mêmes deux choix « commencer / établir ». `شَرَعَ` peut aussi vouloir dire « établir (une loi) » : la question est donc posée avec la phrase `شَرَعَ فِي الْعَمَلِ` (« il s'est mis au travail »). `بَوَّأَ` : « établir, installer » (Coran 10:93).
- **`عَالِمًا`** (`سَأَلَ الْمُدَرِّسَ الْيَوْمَ طَالِبُ عِلْمٍ عَالِمًا`) : un état (dérivé, d'un propriétaire indéfini précisé par l'annexion).

### Défi 8
- **Éléments de l'exception** : `أَدَاةُ الِاسْتِثْنَاءِ`, `الْمُسْتَثْنَى`, `الْمُسْتَثْنَى مِنْهُ` (`الْمُسْتَثْنَى لَهُ` et `الْمُسْتَثْنَى عَلَيْهِ` sont faux).
- **Les trois exemples** : le formulaire emploie `الطُّلَّابُ` et `الْمُدَرِّس` ; or le professeur n'est pas un étudiant, donc l'exception serait **coupée** (accusatif obligatoire, comme le cours le dit au chapitre 15) et la clé du professeur (« les deux formes ») serait fausse. Le mot exclu est remplacé par `زَيْد` (de la même espèce que les étudiants), dans les trois phrases. Le dernier mot est écrit **sans voyelle finale** (`زَيْد`) pour ne pas donner la réponse ; l'explication donne la forme. *(Trouvé par la relecture des réponses.)*
- **`نُونُ التَّوْكِيدِ` et les verbes** : la forme de base est écrite en entier (`يَكْتُبُونَ`, `تَكْتُبِينَ`, `تَكْتُبَانِ`) ; « n'est pas l'un des cinq verbes » est compris comme « la nūn est collée directement » (verbe construit sur la fatha).
- **« Ce qui se passe quand la nūn s'ajoute aux cinq verbes »** : la nūn de l'indicatif tombe ; le pronom tombe, sauf l'alif ; la dernière lettre reçoit la voyelle qui convient au pronom supprimé (« `تُفْتَحُ آخِرُ الْفِعْلِ` » est faux).

### Grand défi (96 questions, 102 points)
- **Les 100 points du professeur** : deux questions ont été coupées en deux (voir ci-dessous), d'où 102 points : la note reste calculée sur 20.
- **`الْمَبْنِيَّاتُ` et `الْمُعْرَبَاتُ`** : la liste du formulaire compte 19 éléments, or un `multi` en accepte 12 au plus. Chaque question est coupée en **deux parties** (éléments 1 à 10 et 11 à 19) : quatre questions de 1 point au lieu de deux (sans les appeler « première » et « seconde partie » : depuis le 22 décembre, l'app mélange les questions de l'examen). Les éléments sont classés ainsi : **invariables** = le verbe au passé, l'impératif, le présent avec la nūn d'insistance collée directement ou la nūn du féminin pluriel, les démonstratifs, le nombre composé, les noms d'interrogation, les noms de condition, les pronoms, les relatifs, les particules ; **variables** = le présent avec l'alif du duel ou le wāw du pluriel, le mot exclu, les compléments (de cause, absolu, d'objet), la précision, l'état. Les exceptions (le duel des démonstratifs et des relatifs, `اِثْنَا عَشَرَ`, `أَيٌّ`) sont dites dans la correction.
- **`أَدَوَاتُ الشَّرْطِ` qui mettent deux verbes au jussif** : comme au tome 3, la question est posée « qui mettent deux verbes au jussif » (`كُلَّمَا` et `إِذَا` sont des outils de la condition sans jussif).
- **Les outils de la condition qui sont des particules** : `إِنْ` et `إِذْمَا` (comme au tome 3).
- **`الْجَوَازِمُ` du formulaire** : « qui mettent le verbe à l'accusatif » est une faute ; l'option juste est `تَجْزِمُ`.
- **`الْمَنْصُوبَاتُ`** : `الْمُسْتَثْنَى` y est compté (le plus souvent à l'accusatif).
- **Démonstratifs** : pluriel de ce qui n'est pas raisonnable : `تِلْكَ` (éloigné), `هٰذِهِ` (proche) ; pluriel des êtres raisonnables : `أُولٰئِكَ`, `هٰؤُلَاءِ`.
- **Vocabulaire** : mots du tome 3 repris tels quels ; `سِرَاجٌ`, `نَالَ`, `صَارَ`, `اِسْتَوَى`, `عَصَمَ`, `نَبَعَ`, `أَوَى`, et les mots des défis 1 à 7 (`نَدِمَ`, `تَشَاوَرَ`).

## Arbitrages (décidés sur la grammaire, sans solliciter le professeur)

Quand le formulaire du professeur est ambigu ou fautif, la question est réécrite pour que la réponse désignée soit **vraie** et que **aucun autre choix ne le soit** ; une faute d'inattention du formulaire n'est pas reprise.

1. **Sens de `تَفَاعَلَ` (défi 2)** : les sens reconnus sont la participation (`الْمُشَارَكَةُ`), le fait de faire semblant (`التَّظَاهُرُ`) et, pour certains, la docilité. Le choix `الْمُطَاوَعَةُ` du formulaire est donc discutable, et `التَّظَاهُرُ` (enseigné au chapitre 4) manque. Décision : `multi` avec `الْمُشَارَكَةُ` et `التَّظَاهُرُ بِشَيْءٍ` justes, `الطَّلَبُ` faux (sens de `اِسْتَفْعَلَ`) : aucune réponse défendable n'est refusée.
2. **Sens de `اِفْتَعَلَ` (défi 3)** : `الْمُشَارَكَةُ` est aussi un sens de `اِفْتَعَلَ` (`اِخْتَصَمُوا`, `اِقْتَتَلُوا`) : garder ce choix comme faux serait faux. Décision : le remplacer par `الدَّلَالَةُ عَلَى قُوَّةِ اللَّوْنِ` (sens de `اِفْعَلَّ`), réponse `الْمُطَاوَعَةُ`.
3. **`جُنَّ جُنُونُهُ` (défi 4)** : l'expression veut dire « il a perdu la tête ». « Être possédé par un djinn » est l'étymologie de la forme passive, pas le sens de l'expression : ce choix est retiré (une réponse « fausse » discutable ne doit pas figurer).
4. **Propriétaire de l'état (défi 7)** : « le propriétaire de l'état peut être défini » n'a pas de sens (le défini est la règle) : la question porte sur le propriétaire **indéfini**, et la réponse suit les justifications du chapitre 14 (négation / interdiction / question ; l'état passe devant ; précisé par un adjectif ou une annexion).
5. **`لَفْظُ جَمِيعٍ` (défi 6)** : les grammairiens citent `جَمِيعٌ` à côté de `كُلٌّ` parmi les mots qui peuvent remplacer le nom d'action, mais pas tous, et le cours ne le cite pas. Mettre ce choix, juste ou faux, ne peut pas se justifier : il est retiré. Les quatre autres réponses (kull/baʿḍ, démonstratif, nom d'action synonyme, nombre) sont certaines et `الْحَالُ` est certainement faux.
6. **Autres corrections de fond (relectures)** : défi 8, exception **coupée** si le mot exclu n'est pas de la même espèce (le professeur n'est pas un étudiant) : exemples réécrits avec `زَيْد` ; `رَبُّ` à damma remplacé par `رَبِّا` ; `طَغَى` ; `إِلَّا` suivi de l'accusatif ; « négation ou interdiction ».
