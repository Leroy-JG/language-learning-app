# « الصَّرْفُ • Morphologie 1 », chapitre 4 : le verbe augmenté de deux lettres (1) (`sarf-1/l04`)

Cours bonus `sarf-1` (plan, décisions de l'utilisateur et état : `docs/sarf1-vue-densemble.md`), partie 4 du cours
« Introduction au sarf » du professeur. Support : un PDF de 28 diapositives (`INTRODUCTION_SARF_4.pdf`), non versionné
(droits d'auteur). Tout le contenu des tomes 1 à 4 est considéré comme enseigné.

## Numéro et place dans le parcours

- Dossier et id `l04` = numéro de la partie du professeur (`Introduction 4`), `number` 4 (plan `tools/sarf-1_plan.json`).
- **Le chapitre 3 (`l03`, une lettre ajoutée) n'est pas encore écrit** : `level.json` liste pour l'instant `l01`, `l02`, `l04`.
  Quand `l03` sera écrit, `nouveau_chapitre.py 3` l'ajoutera à la fin de la liste : **il faudra le placer à la main entre `l02` et `l04`**
  (l'ordre de `chapters` est l'ordre d'affichage). Aucun id ni dossier ne change. Le chapitre 4 ne dépend pas du chapitre 3 :
  les mesures à une lettre sont reprises ici en rappel (`revue-1`), comme le professeur le fait au début de sa partie 4.
- Palier d'immersion 7, comme tout le cours.

## Ce que dit le PDF

1. Diapositives 4 à 11 : **rappel de la partie 3** : la définition du verbe de trois lettres augmenté (`الْفِعْلُ الثُّلَاثِيُّ الْمَزِيدُ فِيهِ هُوَ الْفِعْلُ
   الَّذِي أَصْلُهُ ثَلَاثَةُ أَحْرُفٍ …` avec `كَاتَبَ`, `تَكَاتَبَ`, `اِسْتَكْتَبَ`), l'arbre (une, deux, trois lettres), puis les trois mesures à une lettre avec
   leurs quatre formes (`فَاعَلَ` : `يُفَاعِلُ`, `فَاعِلْ`, `مُفَاعَلَةً` ou `فِعَالًا` ; `فَعَّلَ` : `يُفَعِّلُ`, `فَعِّلْ`, `تَفْعِيلًا` ; `أَفْعَلَ` : `يُفْعِلُ`, `أَفْعِلْ`, `إِفْعَالًا`).
2. Diapositives 12 à 19 : les **cinq mesures à deux lettres** (`لَهُ خَمْسَةُ أَوْزَانٍ`) ; les quatre formes de `اِنْفَعَلَ`, `اِفْتَعَلَ`, `تَفَعَّلَ`
   avec trois exemples chacune (`اِنْصَرَفَ`, `اِنْفَتَحَ`, `اِنْكَسَرَ` ; `اِنْتَصَرَ`, `اِجْتَمَعَ`, `اِكْتَسَبَ` ; `تَعَلَّمَ`, `تَطَهَّرَ`, `تَطَيَّبَ`).
3. Diapositive 20 : la règle de la damma (`هٰذِهِ الْأَفْعَالُ عَدَدُ حُرُوفِهَا خَمْسَةٌ فَلَا يُضَمُّ أَوَّلُهَا فِي الْمُضَارِعِ`).
4. Diapositives 21 à 25 : les **sens** (question `مَا الْفَرْقُ بَيْنَ عَلِمَ وَتَعَلَّمَ وَتَعَالَمَ / كَسَرَ وَاِنْكَسَرَ / جَمَعَ وَاجْتَمَعَ`, puis `مِنْ مَعَانِي اِنْفَعَلَ`
   (la docilité), `اِفْتَعَلَ` (la docilité, prendre pour soi, l'effort), `تَفَعَّلَ` (la docilité, se forcer, prendre pour soi)).
5. Diapositive 26 : l'exercice 1 : `صَرِّفْ هٰذِهِ الْأَفْعَالَ فِي الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ`, sept verbes (`اِنْفَتَلَ`, `تَعَلَّقَ`, `اِقْتَتَلَ`, `اِنْحَرَجَ`,
   `تَعَظَّمَ`, `تَفَضَّلَ`, `اِفْتَكَّ`), sans corrigé.

## Choix faits

- **Un chapitre de reprise systématisée** (comme prévu à la vue d'ensemble, § 2) : presque tous les verbes d'exemple étaient déjà des cartes (tome 4, chapitres 3, 5, 6).
  Les rappels sont des activités `review` **sans nouvelle carte** (`revue-1` à `revue-8`) ; ce qui est nouveau, c'est la **production** (tableaux à remplir : pour chaque
  mesure, les quatre formes ; pour des verbes, le présent, l'impératif et le nom d'action) et la mise en ordre (les cinq mesures, la damma, les sens).
- **Plan** : `revue-1` (le verbe augmenté, l'arbre, les trois mesures à une lettre en tableau à remplir) ; `revue-2` (les cinq mesures à deux lettres) ; `revue-3`, `revue-4`,
  `revue-5` (une mesure chacune : tableau des quatre formes, tableau à remplir de la mesure, puis de deux verbes déjà enseignés qui ne sont pas ceux du professeur) ;
  `revue-6` (la damma du présent) ; `vocab-1` (huit cartes) ; `revue-7` et `revue-8` (les sens) ; `grammar-1` (conjuguer à partir de la mesure : les trois pas, le verbe doublé) ;
  `practice-1` et `practice-2` (l'exercice 1 du professeur, sept verbes) ; `quiz`.
- **Cartes nouvelles (8)** : `w:sarrafa` (`صَرَّفَ`, le verbe de la consigne du professeur, enseigné avant la première consigne qui l'emploie ; même racine que `الصَّرْفُ`),
  `w:tasabbara`, `w:takarrama` (le sens « se forcer »), `w:tawassada`, `w:taattara` (prendre pour soi), `w:taallaqa`, `w:iqtatala`, `w:taazzama` (verbes de l'exercice dont le sens est sûr).
  Les cartes ne donnent ni le présent, ni l'impératif, ni le nom d'action des verbes de l'exercice.
- **Verbes de l'exercice sans sens donné** : `اِنْفَتَلَ`, `اِنْحَرَجَ`, `اِفْتَكَّ`. Le professeur ne donne pas leur sens et je n'ai pas pu le vérifier avec certitude dans un dictionnaire
  (recherches sur `اِنْحَرَجَ` et `اِفْتَكَّ` : rien de net ; `اِنْفَتَلَ` : sens non retenu faute de certitude). La mesure et la racine se lisent sur la forme (`اِنْفَتَلَ` = `اِنْ` + `فَتَلَ` ;
  `اِنْحَرَجَ` = `اِنْ` + `ح` `ر` `ج` ; `اِفْتَكَّ` = `اِفْتَعَلَ` de la racine `ف` `ك` `ك`) : les tableaux et les explications ne s'appuient donc que sur la forme, et le chapitre le dit
  (« le professeur ne donne pas le sens de ces verbes : ici, on n'écrit que celui dont on est sûr »). **À confirmer avec le professeur** : le sens de ces trois verbes (un relecteur se demande si `اِنْحَرَجَ` n'est pas une coquille pour `اِنْحَرَفَ`, « dévier » : la diapositive 26 écrit bien un `ج`) (et, pour `اِفْتَكَّ`, que c'est bien `اِفْتَعَلَ` de `فَكَّ`).
- **Corrigé de l'exercice : tranché par la grammaire** (le PDF n'en donne pas). Présent, impératif, nom d'action : `اِنْفَتَلَ` → `يَنْفَتِلُ`, `اِنْفَتِلْ`, `اِنْفِتَالٌ` ; `تَعَلَّقَ` → `يَتَعَلَّقُ`, `تَعَلَّقْ`, `تَعَلُّقٌ` ;
  `اِقْتَتَلَ` → `يَقْتَتِلُ`, `اِقْتَتِلْ`, `اِقْتِتَالٌ` ; `اِنْحَرَجَ` → `يَنْحَرِجُ`, `اِنْحَرِجْ`, `اِنْحِرَاجٌ` ; `تَعَظَّمَ` → `يَتَعَظَّمُ`, `تَعَظَّمْ`, `تَعَظُّمٌ` ; `تَفَضَّلَ` → `يَتَفَضَّلُ`, `تَفَضَّلْ`, `تَفَضُّلٌ` ;
  `اِفْتَكَّ` (verbe doublé) → `يَفْتَكُّ`, impératif `اِفْتَكَّ`, `اِفْتَكِّ` ou `اِفْتَكِكْ`, `اِفْتِكَاكٌ`. Le nom d'action est accepté au nominatif et à l'accusatif (le professeur l'écrit à l'accusatif : `اِنْفِعَالًا`).
- **Verbe doublé** (`grammar-1`, nécessaire pour `اِفْتَكَّ`) : les deux lettres identiques se fondent au passé et au présent, restent séparées au nom d'action ; à l'impératif, il y a trois formes (fondu avec fatha ou avec kasra, ou séparé : `مُدَّ`, `مُدِّ`, `اُمْدُدْ`) ; relecteur d'arabe : le cas de la kasra était oublié, ajouté
  (règle classique du verbe doublé, déjà vue au tome 2 et au tome 4 : `اِضْطَرَّ`, `اِكْتَظَّ`). Exemples du chapitre : `اِكْتَظَّ` (carte du tome 4), `اِمْتَدَّ` (exemple du tome 4, chapitre 1).
- **Les sens** : le professeur dit « parmi les sens » : le chapitre le répète. La phrase de `اِفْتَعَلَ` est celle déjà reprise au tome 4 (chapitre 6) ; celle de `تَفَعَّلَ` est écrite
  d'après la diapositive 25 (en corrigeant sa faute, voir plus bas). La question de la diapositive 22 (`عَلِمَ` / `تَعَلَّمَ` / `تَعَالَمَ`) reprend des verbes déjà enseignés (`w:alima`, `w:taallama`, `w:taalama`).
- **La règle de la damma** (`revue-6`) : les deux phrases arabes sont celles du professeur (diapositive 20 et tome 4, chapitre 4). **Ajout (certain)** : elle vaut pour les verbes **à l'actif**
  (le présent d'un verbe au passif commence toujours par une damma).
- **Consignes arabes** : cinq formules ajoutées à `tools/consignes_arabes.py` (écrire les mesures / les formes ; la consigne du professeur `صَرِّفْ هٰذِهِ الْأَفْعَالَ فِي الْمُضَارِعِ وَالْأَمْرِ وَالْمَصْدَرِ` ;
  « passé, présent ou nom d'action ? » ; « touche le verbe de la mesure `تَفَعَّلَ` »). Les autres consignes nouvelles restent en français, comme aux chapitres 1 et 2.

## Relecture (trois relecteurs : arabe, exercices, français et pédagogie)

Arabe : aucune erreur certaine. Corrections reprises après vérification : l'impératif d'un verbe doublé a **trois** formes (`اِمْتَدَّ`, `اِمْتَدِّ`, `اِمْتَدِدْ` : la kasra était oubliée, ajoutée aux réponses de `grammar-1`, `practice-2`, `quiz` et à la note) ;
`تَعَظَّمَ` reçoit une traduction distincte de `اِسْتَكْبَرَ` (« il s'est fait grand ») pour qu'une réponse juste ne soit pas refusée ; les règles de la kasra du présent et de la damma du nom d'action sont dites « pour un verbe sain »
(et la kasra du nom d'action sur la 3ᵉ lettre du passé est ajoutée) ; « se forcer » (`التَّكَلُّفُ`) n'est plus appelé « l'effort » (c'est le sens de `اِفْتَعَلَ`) ; formulations de réponse supplémentaires pour « مَا وَزْنُ … ؟ » ;
le `ت` de `اِفْتَعَلَ` « en général » (il devient `د` ou `ط`) ; « selon le professeur » pour `اِكْتَسَبَ` ; consignes au singulier quand il n'y a qu'un verbe (deux formules ajoutées) ; la redite du bilan est remplacée ;
`اِنْفَعَلَ` est intransitif (règle classique, ajoutée) ; `تَكَرَّمَ` se dit aussi « avoir la bonté de » (usage). Non repris : les sens possibles de `اِفْتَكَّ` (« libérer ») et de `اِنْفَتَلَ` (« se détourner »), non confirmés ; l'origine de `اِتَّزَرَ` (hamza fondue), hors sujet ici.

## Fautes du PDF

- **Diapositive 5** : la racine du premier exemple est écrite `تَكَبَ` (lettres manquantes) : c'est `كَتَبَ`. Corrigée, non reprise.
- **Diapositive 23** : `اِنْفَتَحَتْ النَّافِذَةُ` (sukūn devant l'article) : l'app écrit `اِنْفَتَحَتِ النَّافِذَةُ` (comme au tome 4, chapitre 5).
- **Diapositive 25** : l'intitulé du troisième sens de `تَفَعَّلَ` dit `أَصْلُ الْفَاعِلِ` : la bonne formule est `أَصْلُ الْفِعْلِ`, comme à la diapositive 24.
- **Diapositive 22** : le troisième verbe de la question est `تَعَالَمَ` (mesure `تَفَاعَلَ`, qui vient au chapitre suivant) : le chapitre le traduit avec la carte du tome 4 (« il a fait le savant »).
- Les noms d'action sont écrits à l'accusatif sur les diapositives (`اِنْفِعَالًا`) ; l'app les écrit au nominatif dans les tableaux (une note le dit) et accepte les deux dans les saisies.

## Ce qu'il reste à faire

- Chapitre 3 (`l03`) : à écrire, puis à placer entre `l02` et `l04` dans `level.json`.
- Mettre à jour `docs/sarf1-vue-densemble.md` (tableau d'état) : fait avec ce chapitre.
