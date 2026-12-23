# Défis du tome 3 (quiz du professeur), repris des formulaires collés par l'utilisateur

Même principe que `docs/sources-quiz.md` (tome 1) et `docs/sources-quiz-t2.md` (tome 2) : les QCM viennent des formulaires du
professeur, collés par l'utilisateur dans la conversation (pas de PDF). Aucune clé de réponse n'a été fournie : chaque réponse a
été établie par la grammaire, puis relue par trois relecteurs indépendants. Règles des défis : `docs/content-format.md` §9.15
(une seule tentative, voyelles toujours affichées, note sur 20, réussi à 12/20). Le tome 3 a un grand défi final (`exam`), placé après le chapitre 17 : sa réussite valide le tome.

## Place dans le parcours

| Dossier | Libellé | Placé après | Points (professeur) |
|---|---|---|---|
| `q01` | Défi 1 | chapitre 1 (`l01`) | 200 |
| `q02` | Défi 2 | chapitre 2 (`l02`) | 100 |
| `q03` | Défi 3 | chapitre 3 (`l03`) | 100 |
| `q04` | Défi 4 | chapitre 4 (`l04`) | 100 |
| `q05` | Défi 5 | chapitre 5 (`l05`) | 105 (voir plus bas) |
| `q06` | Défi 6 | chapitre 6 (`l06`) | 100 |
| `q07` | Défi 7 | chapitre 7 (`l07`) | 100 |
| `q08` | Défi 8 | chapitre 9 (`l09`) | 100 |
| `q09` | Défi 9 | chapitre 11 (`l11`) | 100 |
| `q10` | Défi 10 | chapitre 13 (`l13`) | 100 |
| `q11` | Défi 11 | chapitre 15 (`l15`) | 100 |
| `exam` | Le grand défi (valide le tome 3) | chapitre 17 (fin du tome) | 100 |

Les dossiers `q01` à `q07` ont leur `number` égal au chapitre après lequel ils sont placés (`label` « Défi N », donc hors du
contrôle de numérotation). Les suivants s'ajoutent après le chapitre demandé dans `medine-t3/level.json` ; `exam` (`number` 17, `label` « Le grand défi ») est le dernier.

## Décision de l'utilisateur : des questions avant la leçon qui les enseigne

La morphologie (présent et nom d'action des modèles `تَفَعَّلَ`, `اِفْتَعَلَ`, `اِنْفَعَلَ`, `تَفَاعَلَ`, `اِسْتَفْعَلَ`, `اِفْعَلَّ`,
`فَعْلَلَ`, `تَفَعْلَلَ`, `اِفْعَنْلَلَ`, `اِفْعَلَلَّ`, leurs sens, les trois modèles du passé, `مُجَرَّدٌ` / `مَزِيدٌ`, les définitions de
`الصَّرْفُ` et de `النَّحْوُ`) est enseignée par le professeur dans ses cours, mais l'app ne la traite qu'au chapitre 16
(`الْمِيزَانُ الصَّرْفِيُّ`, seulement `فَاعَلَ`, `فَعَّلَ`, `أَفْعَلَ` ; les autres modèles y sont seulement nommés). **L'utilisateur a choisi de
tout poser aux places qu'il a indiquées, même pour des notions pas encore enseignées dans l'app** (« c'est le professeur qui a
conçu ces défis et les a placés là »). C'est une exception voulue à la règle « rien d'exigé avant d'être enseigné » : les
explications de la correction donnent la forme, un exemple et le nom d'action. Les cours qui enseigneront ces modèles
pourront reprendre ces explications.

## Réécritures pour que la réponse soit unique et vraie

- **Voyelles et fautes du formulaire** : toutes les formes sont vocalisées ; `حَرْفٌ زَائِدَةٌ` du formulaire est écrit `حَرْفٌ زَائِدٌ` ;
  `الْيَاءُ مُشَدَّدَةً` (le formulaire accorde mal « يكون ») est écrit `أَنْ تَكُونَ الْيَاءُ` ; `فِعِلِ` est devenu `فِعِلَ` ; `يًستَفِعلُ` est
  `يَسْتَفِعْلُ` ; `عَمرٌو` est `عَمْرٌو` ; `سَنَابل` est `سَنَابِلُ` ; `مَسْعَى` est `مَسْعًى` (le nom de lieu de `سَعَى`) et son
  mauvais choix `مَسْعِيَ` ; `مَوءُودٌ` est `مَوْءُودٌ`.
- **Défi 1, trois conditions du manqūṣ** : le formulaire propose six choix pour « trois conditions ». Les trois conditions sont celles de
  la définition du chapitre 1 : un `ي` fixe, sans shadda, précédé d'une kasra. « Être au singulier » n'en fait pas partie (c'est
  d'ailleurs faux pour des pluriels brisés comme `جَوَارٍ`).
- **Défi 1, « la fatha se voit… »** : posée en `multi` (`ي` et `و` ; sur `ى` la fatha est sous-entendue), comme enseigné au chapitre 1.
- **Défi 1, « quatre noms à marques secondaires »** : réponses `الْمُثَنَّى`, `جَمْعُ الْمُذَكَّرِ السَّالِمُ`, `جَمْعُ الْمُؤَنَّثِ السَّالِمُ` et
  `الْمَمْنُوعُ مِنَ الصَّرْفِ` ; les cinq noms (qui ont aussi des marques secondaires) ne figurent pas dans la liste du professeur, la consigne le dit.
- **Défi 1, `الْإِعْرَابُ الْمُقَدَّرُ` dans les verbes** : les verbes à finale défectueuse (les cinq verbes ont des marques secondaires visibles).
- **Défi 2, `ما أنواع الواو`** : la consigne est « sortes de wāw étudiées dans le cours » (`الْعَطْفِ`, `الْحَالِ`, `الْقَسَمِ`) ; « wāw de
  l'insistance » et « wāw du remplacement » ne sont pas des wāw du cours.
- **Défi 2, `فَعِلَ` → `يَفْعَلُ`** : posé « le plus souvent » (il y a des exceptions comme `وَرِثَ يَرِثُ`). `فَعُلَ` → `يَفْعُلُ` (la règle de ce modèle ; de rares verbes ont une variante, l'explication le dit).
- **Défi 2, `ضَرَبَ زَيْدٌ يَاسِرًا قَائِمًا`** : la phrase est donnée avec « debout » ; `قَائِمًا` est l'état (de l'un ou de l'autre).
- **Défi 3, `مُفَاعَلَةً`** : un autre nom d'action de `فَاعَلَ` existe (`فِعَالٌ`) mais n'est pas proposé ; l'explication le dit. `فَعَّلَ` a aussi
  `تَفْعِلَةٌ` pour les verbes à finale défectueuse ou à hamza finale (non proposé).
- **Défi 3, vocabulaire corrigé** : `قَبَضَ` « Empoigné » (participe) est devenu « Saisir, empoigner » ; « Sombre » est devenu « L'obscurité »
  (en face de `وُضُوحٌ`, un nom) ; « Étranglé » reste en mauvais choix pour `مَوْءُودٌ`.
- **Défi 4 et 5, sens des modèles** : les sens des modèles se recoupent selon les grammairiens. Pour qu'aucun bon élève ne soit
  pénalisé, la liste du formulaire a été ajustée :
  - `اِفْتَعَلَ` : `الْمُطَاوَعَةُ` et `الِاتِّخَاذُ` (le choix `الطَّلَبُ`, que certains grammairiens attribuent aussi à `اِفْتَعَلَ`, **a été retiré** ; `التَّكَلُّفُ` est le sens de `تَفَعَّلَ`) ;
  - `اِنْفَعَلَ` : `الْمُطَاوَعَةُ` seulement (les quatre choix du formulaire sont gardés) ;
  - `تَفَعَّلَ` : `الْمُطَاوَعَةُ`, `الِاتِّخَاذُ` (`تَوَسَّدَ`) et `التَّكَلُّفُ` ; le choix `الطَّلَبُ`, discuté, a été remplacé par un sens d'un autre modèle (`الدَّلَالَةُ عَلَى قُوَّةِ اللَّوْنِ`) ;
  - `اِسْتَفْعَلَ` : `الطَّلَبُ` et `الْمُصَادَفَةُ` ; `تَفَاعَلَ` : `التَّظَاهُرُ بِشَيْءٍ` et `الْمُشَارَكَةُ` ; `اِفْعَلَّ` : `الدَّلَالَةُ عَلَى قُوَّةِ اللَّوْنِ`.
  **À confirmer avec le professeur** : la clé exacte de ses sens (notamment si `الِاتِّخَاذُ` est attendu pour `تَفَعَّلَ` et `الطَّلَبُ` pour `اِفْتَعَلَ`).
- **Défi 5, `أَرَى`** : l'écriture est celle du verbe au passé (« il a montré ») et du présent « je vois » ; la consigne précise « au passé,
  3ᵉ personne du masculin singulier ». `قَحْطٌ` n'avait pas de points dans le formulaire (le total est alors 105 au lieu de 100) : 5 points.
- **Défi 6, `ما أوزان اسم المكان والزمان`** : posé pour « un verbe de trois lettres sans lettre ajoutée » (réponses `مَفْعَلٌ` et `مَفْعِلٌ`) ;
  `مُفْعَلٌ` est un modèle des verbes augmentés (chapitre 16), donc faux ici.
- **Défi 7** : reprend en un seul défi les questions de morphologie des défis 3 à 6 (les mêmes formes) ; `اِفْعِلَّالًا` (nom d'action de
  `اِفْعَلَلَّ`, `اِقْشِعْرَارًا`) et `اِفْعِلَالًا` (celui de `اِفْعَلَّ`, `اِحْمِرَارًا`) sont deux réponses différentes. Le formulaire « الفعل هو نوعان
  اثنان » est posé « selon le nombre de lettres de sa racine » (trois ou quatre lettres) pour qu'il n'y ait qu'une réponse.
- **Vocabulaire** : fautes de français du formulaire corrigées (« Nourir » → « Nourrir », « Brûler », « Reconnaître ») ; les mots sont
  vocalisés (`عِقَابٌ`, `بَشَرٌ`, `حُلْقُومٌ`, `أَوْقَدَ`…).

## Défis 8 à 11 et grand défi (formulaires reçus ensuite)

- **Défi 8 (chapitre 9), « ajoute le `ي` de “mon” »** : les consignes sont écrites en français (« Ajoute le `ي` de « mon » à `قَلَمَانِ` »), car le signe `+` est interdit dans un texte arabe. Le choix `قَلَمَايْ` (sukūn sur le `ي`) du formulaire est **retiré** : il existe dans une lecture du Coran (`مَحْيَايْ`, Nāfiʿ), alors que le cours (chapitre 9) enseigne la fatha (`كِتَابَايَ`).
- **Défi 8, noms définis** : le choix `اسْمُ الِاسْتِفْهَامِ` du formulaire est **retiré** (le classement des noms d'interrogation est discuté, voir `docs/sources-t3-lecon-8.md`) ; restent les cinq noms définis (nom propre, démonstratif, relatif, nom annexé à un défini, pronom), le nom annexé à un indéfini et `الصَّرْفُ` en mauvais choix.
- **Défi 8, `اسْمُ التَّفْضِيلِ`** : compté parmi les noms dérivés (c'est le nom de comparaison, `أَكْبَرُ`) ; il n'est pas enseigné dans l'app avant ce défi, l'explication le définit (choix de l'utilisateur de tout poser).
- **Défi 8, vocabulaire** : `مُصِبَة` du formulaire est `مُصِيبَةٌ` ; `قَرَّ عَيْنُهُ` est `قَرَّتْ عَيْنُهُ` (`عَيْنٌ` est féminin).
- **Défi 9 (chapitre 11), `مَنْ زَيْدٌ؟` remplacé par `مَا اسْمُكَ؟`** : quand les deux mots sont définis, les grammairiens acceptent deux analyses de `مَنْ زَيْدٌ؟` (l'interrogatif sujet, selon Sībawayh, ou prédicat). La question est donc posée sur `مَا اسْمُكَ؟`, vue au chapitre 11 (prédicat `مَا`, sujet `اسْمُكَ`, comme `مَنْ أَنْتَ؟`). `أَيْنَ زَيْدٌ؟` : sujet `زَيْدٌ` ; `مَتَى الدَّرْسُ؟` : sujet `الدَّرْسُ`. **À confirmer avec le professeur** si sa question `مَنْ زَيْدٌ؟` doit être reprise telle quelle.
- **Défi 9, « en principe »** : posé en `multi` (défini **et** au début de la phrase), la question du formulaire pouvant se lire des deux façons.
- **Défi 10 (chapitre 13)** : « marque du jussif » = sukūn, chute du `نُونٌ`, chute de la lettre défectueuse ; le lām de l'ordre a, **d'habitude**, la kasra (la fatha existe dans certains parlers) et, « d'après le professeur », en général un sukūn après `وَ`, `فَ` et `ثُمَّ` (la kasra reste possible après `ثُمَّ`) ; adverbe de temps : vague **et** précis à l'accusatif ; adverbe de lieu : seulement le vague. Les formulaires disent « نصب الفعل المضارع » (faute) : corrigé en `تَجْزِمُ`. Les accords du formulaire (`حَرْفٌ جَازِمَةٌ`) sont corrigés.
- **Défi 11 (chapitre 15)** : « outils de la condition » est posé « qui mettent deux verbes au jussif » (`كُلَّمَا`, `إِذَا`… sont des outils de la condition sans jussif). Les quatre combinaisons sont posées pour « un verbe simple, sans `فَ` » (une réponse à l'impératif est possible, mais liée par `فَ`). Le `فَ` : « verbe ordinaire, sans négation » (les neuf cas du chapitre 15 incluent `لَنْ`, `مَا` et le verbe figé). L'analyse de `أَيَّ دَرْسٍ تَحْفَظْ` porte sur `تَحْفَظْ` (jussif, après `أَيٌّ`).
- **Grand défi** : 47 questions, 100 points ; les questions déjà posées dans les défis sont reprises à l'identique avec les points de l'examen. Le formulaire met le `س` seul parmi les outils de la condition (devenu `سَ`). Nom de relation : `مَلِكَةٌ` → `مَلَكِيٌّ` (la kasra de la deuxième lettre d'un nom de la forme `فَعِلٌ` ou `فَعِلَةٌ` devient une fatha : `نَمِرٌ` → `نَمَرِيٌّ`) ; `مُصْطَفَى` → `مُصْطَفِيٌّ`. La question « qu'est-ce qui tombe » est posée en `multi` (l'alif final d'un nom de plus de quatre lettres, le `ة`, le `ي` du manqūṣ de plus de quatre lettres ; pas le `د`). Les deux propositions sont au génitif (`أَلِفُ الْمَقْصُورِ الزَّائِدِ عَلَى أَرْبَعَةِ أَحْرُفٍ`, `يَاءُ الْمَنْقُوصِ الزَّائِدِ عَلَى أَرْبَعَةِ أَحْرُفٍ`) : c'est le nom, et non la lettre, qui a plus de quatre lettres.
- **Message de fin d'examen** : « Tu as validé le tome 1 ! » était écrit en dur (même pour le tome 2) ; il dit maintenant « Tu as validé ce tome ! Mabrouk ! ».
- **Grand défi, `مَلِكَةٌ` → `مَلَكِيٌّ`** : la règle « kasra → fatha » des noms `فَعِلٌ` / `فَعِلَةٌ` n'est pas enseignée au chapitre 14 ; elle n'est donnée que dans l'explication de la correction (l'autre choix garde le `ة`, donc la question reste réussissable).
