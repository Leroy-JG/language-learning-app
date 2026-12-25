# Plan : l'immersion en arabe du tome 4 (niveau « B2 »)

> **Statut : plan validé par l'utilisateur (réponses du 7 novembre, § 8) ; étape A du code livrée avec le chapitre 2 (palier 5, voir `docs/sources-t4-lecon-2.md`) ; étape B livrée avec le chapitre 4 (palier 6, voir `docs/sources-t4-lecon-4.md`) ; étape C livrée (minimale) avec le chapitre 8, qui est au palier 7 ; chapitres 5 à 7 écrits au palier 6.** Il prolonge `docs/plan-immersion-arabe-t3.md` (paliers 1 à 4, faits et publiés)
> et les choix de `docs/sources-immersion-t3.md`. Revu par un relecteur indépendant avant d'être proposé. Les phrases arabes de ce document sont des **exemples** :
> elles passent par la règle n° 1 (relecteurs indépendants) avant d'entrer dans l'app.

## En bref

- **But** : comme un cursus B2 (Busuu), l'élève lit, comprend et répond **en arabe** ; le français n'est jamais le premier texte à l'écran, sauf pour la traduction d'un mot nouveau et pour une règle vraiment nouvelle.
- **Trois paliers de plus** (5, 6, 7) après le palier 4 du tome 3. Le chapitre 1 du tome 4 est déjà au palier 4.
- **Cible de bascule : le chapitre 5** (palier 7). Elle est confirmée seulement quand trois étapes de code sont livrées et que les chapitres 2 à 4 ont été relus : si le professeur fournit des cours très denses, on décale d'un chapitre, sans toucher au code.
- **Trois étapes de code** (A « les règles en arabe », B « les mots en arabe », C « le français seulement si besoin »), chacune livrée à part, avec un APK à essayer sur ton téléphone.
- **Rien de ce qui n'est pas certain à 100 % n'est écrit en arabe** (règle n° 1) : une règle sans résumé arabe sûr garde son français ; la quantité d'arabe est donc **limitée par la certitude**, pas par une cible.

### Ce que tu verras sur ton téléphone

| Palier | Chapitres | Nouveauté visible |
|---|---|---|
| 4 (comme la fin du tome 3) | 1 | consignes, titres, questions du texte en arabe ; résumés arabes ; **questions de vocabulaire « B2 »** (synonyme, contraire, pluriel) |
| 5 « les règles en arabe » | 2 et 3 | les rappels de règles (révision) s'ouvrent en **arabe**, le français derrière « FR » ; une règle nouvelle reste en français, avec son résumé arabe |
| 6 « les mots en arabe » | 4 | chaque carte de vocabulaire montre l'arabe, puis ses **synonymes, contraires et pluriel** en arabe, puis la traduction française |
| 7 « le français seulement si besoin » | 5 et la suite | tout le cadre est en arabe ; le français n'apparaît d'office que dans les trois cas du § 4 |

## 1. Où en est-on (fin du tome 3)

Le tome 3 a installé quatre paliers, réglés **chapitre par chapitre** (`"immersion"` dans `chapter.json`, 0 à 4) :

| Palier | Chapitres du tome 3 | Ce qui est en arabe | Volume réel |
|---|---|---|---|
| 1 | 1 à 3 | la consigne **par défaut** de chaque type d'exercice (arabe, français dessous) | ≈ 2 360 écrans, sans toucher au contenu |
| 2 | 4 à 7 | consigne arabe + « FR » ; consignes écrites à la main (`instructionAr`) ; titres de parties (`titleAr`) ; énoncés des questions sur les textes (`prompt.ar` + `hint`) | 165 consignes sur 274 ; 16 énoncés de textes |
| 3 | 8 à 12 | idem + choix arabes repris du texte ; résumé arabe `الْخُلَاصَةُ` (bloc `resume`) | 43 consignes sur 174 ; 19 énoncés ; **6 résumés** |
| 4 | 13 à 17 | idem + vrai/faux arabes (`statement.ar` + `fr` derrière « FR »), mot d'encouragement arabe rare, grand défi | 40 consignes sur 175 ; 22 énoncés ; **2 résumés** |

Deux enseignements pilotent le plan :

- **La quantité d'arabe écrite à la main est faible et reste faible**, parce que chaque phrase doit être certaine : le tome 3 a écarté plusieurs résumés pour doute.
- **La ligne arabe en tête des corrections a été écartée** au tome 3 (`docs/sources-immersion-t3.md`) : le dépôt ne contient pas la formulation du professeur, et en écrire une pour chaque correction représenterait des centaines de phrases à vérifier une à une.

Resté **en français** à la fin du tome 3 : les astuces (≈ 500), les cartes de vocabulaire (traduction, notes, exemples), les corrections, les consignes qui portent une information, les questions de grammaire sur les textes.

*(25 décembre : le réglage « Consignes des exercices » dont parle ce plan a été retiré à la demande de l'utilisateur ; le palier décide seul.)*

Le code actuel : `Immersion.styleFor` traite **tous les paliers de 2 à 4 de la même façon** (consigne arabe, français derrière « FR ») ; la différence entre ces paliers est dans le contenu écrit à la main. Le réglage de l'utilisateur (Paramètres › « Consignes des exercices » : *Selon le chapitre* / *Français* / *Arabe*) peut tout forcer. Dans Réviser, les consignes par défaut sont **toujours en français** en mode *Selon le chapitre* (une séance mélange des chapitres).

## 2. L'objectif du tome 4

Un cursus **B2** : l'élève lit, comprend et répond en arabe ; le français n'est là que là où il est **nécessaire pour comprendre**. Le tome 4 doit y arriver vite, mais **par marches** : chaque marche est testée sur le téléphone et relue avant la suivante.

Le bon point d'appui : le **livre du professeur est lui-même entièrement en arabe**. Ses tableaux de vocabulaire donnent pour chaque mot le singulier, le pluriel, le **synonyme** (`مُرَادِف`) et le **contraire** (`ضِدّ`) ; ses exercices sont des consignes arabes. L'app peut donc faire ce que fait un manuel B2 : définir un mot par un autre mot arabe plutôt que par sa traduction.

## 3. L'échelle : trois nouveaux paliers

| Palier | Nom | Chapitres | L'élève voit |
|---|---|---|---|
| 4 | (tome 3) | 1 | comme à la fin du tome 3, plus des questions de vocabulaire en arabe |
| 5 | **les règles en arabe** | 2 et 3 | les astuces de **rappel** s'ouvrent en arabe (français derrière « FR ») ; une règle **nouvelle** reste en français la première fois, suivie de son résumé arabe quand il est sûr |
| 6 | **les mots en arabe** | 4 | la carte d'un mot montre l'arabe, ses synonymes, contraires et pluriel en arabe, puis la traduction française ; des exercices de vocabulaire arabe → arabe |
| 7 | **le français seulement si besoin** | 5 et la suite (défis et grand défi compris) | tout le cadre en arabe ; le français n'est jamais le premier texte, sauf dans les cas du § 4 |

**Le palier 7 se définit par critère, pas par un numéro.** Il commence au premier chapitre qui suit la livraison des étapes A, B et C **et** la relecture des chapitres 2 à 4 : **cible, le chapitre 5**. Pourquoi viser 5 : un chapitre par marche (2–3, puis 4) laisse le temps de tester et de relire sans traîner ; le tome 3 a mis 17 chapitres pour monter de 0 à 4, le tome 4 monte de 4 à 7 en 4 chapitres, ce qui est rapide mais demande que le code suive. Si l'une des marches prend du retard, le champ `immersion` des chapitres se règle (aucun code) et la bascule glisse d'un chapitre.

## 4. La règle du « français nécessaire » (palier 7)

Le français reste **affiché d'office** dans **trois** cas seulement :

1. **La traduction d'un mot nouveau**, sur sa carte, après l'arabe, les synonymes et le pluriel. Exemple : la carte de `بَاهِرٌ` montre `بَاهِرٌ`, `رَائِعٌ`, `جَمِيلٌ`, puis « éblouissant ».
2. **Une règle de grammaire vraiment nouvelle, la première fois** : l'explication est en français, suivie d'un résumé arabe quand il est sûr. Les rappels et les chapitres suivants la citent en arabe.
3. **Un exercice dont le but est la traduction** : écrire en arabe une phrase donnée en français (énoncé français par nature). On en garde peu au palier 7 ; on préfère « donne le contraire », « complète avec le synonyme », « réponds en arabe ».

Tout le reste est en **arabe en premier**, le français derrière « FR » : consignes, titres, questions et choix sur les textes, vrai/faux, bilans, défis, rappels de règles. Le bouton « FR » reste partout et le réglage de Paramètres permet de tout remettre en français (il n'existe **pas** de réglage « jamais de français » : ce serait incompatible avec les deux premiers cas).

Cas qui seront tranchés **dans le contenu** (3 exemples) :

- **Un mot sans synonyme ni contraire dans le tableau du professeur** (beaucoup de noms concrets) : la carte montre l'arabe, son pluriel et une **phrase arabe d'exemple** (le champ `example` existe déjà), puis la traduction ; jamais une définition inventée.
- **Une question de grammaire sur un texte** (« quel est le cas de X ? ») : l'énoncé est arabe **seulement si** les termes employés sont enseignés ; sinon il reste en français.
- **La correction d'un exercice** : jusqu'au palier 6, comme aujourd'hui (la réponse juste en arabe, puis l'explication en français). **Au palier 7**, la correction montre d'abord la **réponse juste en arabe**, et l'explication en français s'ouvre sur un appui (« Pourquoi ? ») : le français n'est plus le premier texte, mais il reste à un appui, sans qu'on écrive une explication arabe pour chaque exercice (une ligne arabe systématique a été écartée au tome 3 et ne revient pas).

*Note interne, pas une règle pour l'élève* : une consigne dont l'arabe n'est pas sûr à 100 % reste en français. C'est une limite de l'auteur.

## 5. Ce que l'exercice B2 ajoute (contenu)

- **Questions de vocabulaire arabes** : `مَا مُرَادِفُ بَاهِرٍ؟`, `مَا ضِدُّ إِثْمٍ؟`, `مَا جَمْعُ إِثْمٍ؟`. Réponses prises dans le tableau du professeur (à vérifier **sur les PDF**, que le dépôt ne contient pas : relecteur + lecture visuelle), **un seul** mot de la liste du professeur parmi les choix, distracteurs écrits **à la main** (jamais les distracteurs automatiques de l'app, qui pourraient être un autre synonyme ou un autre pluriel du même mot). Elles démarrent **dès le chapitre 1** (`مُرَادِفٌ` y est enseigné ; `ضِدٌّ`, `جَمْعٌ`, `مُفْرَدٌ` l'étaient déjà).
- **Réponses courtes en arabe** : saisie (`typing`) à **liste de réponses fermée** (une réponse attendue, ou deux ou trois formulations prévues) ; jamais une phrase libre, car une réponse juste non prévue serait refusée et apprendrait une faute.
- **Compréhension des textes** : énoncés **et** choix en arabe repris du texte, avec une réponse unique (déjà pratiqué au palier 3 et 4).
- **Verbes d'ordre de la « classe 2 »** : seulement ceux qui **commandent un exercice réel de l'app** : `أَعْرِبْ` (analyse), `اِسْتَخْرِجْ` (relève), `صَحِّحْ` (corrige), `حَوِّلْ` (transforme). Un verbe est enseigné (`present` + `match`) **le chapitre où il sert pour la première fois**. `قَارِنْ`, `عَلِّلْ`, `لَخِّصْ`, `اِشْرَحْ` ne correspondent à aucun exercice (l'app ne corrige pas un texte libre) : ils ne sont pas enseignés comme consignes.

## 6. Ce que le code doit apprendre (compilé sur GitHub Actions uniquement)

Chaque étape est **une livraison** (un push, un APK) et le contenu qui en dépend n'est écrit **qu'après** elle. Aucune ne touche à la progression (champs facultatifs, pas de migration de base) ni aux tomes 1 à 3 (le comportement des paliers 0 à 4 est testé inchangé).

| Étape | Palier | Ce que tu verras | Ce qu'il faut (technique) |
|---|---|---|---|
| **A · Les règles en arabe** | 5 | des rappels de règles qui s'ouvrent en arabe | `Immersion.MAX` jusqu'à 7 et ses tests ; un **nouveau bloc d'astuce bilingue** (arabe + français derrière « FR », comme `resume`) : on n'ajoute **pas** un champ `ar` à chaque paragraphe |
| **B · Les mots en arabe** | 6 | la carte d'un mot montre ses synonymes, contraires, pluriel en arabe | champs `synonyme` et `contraire` (listes) sur les éléments, à côté de `plural` ; affichage sur la carte ; **aucun nouveau type d'exercice** (une `question` à énoncé arabe suffit) ; règle de validation : un QCM de vocabulaire n'accepte pas deux mots de la même liste comme choix |
| **C · Le français seulement si besoin** | 7 | tout le cadre en arabe, français derrière « FR » | le français passe derrière « FR » pour les blocs qui ont un équivalent arabe ; règle de validation du palier 7 ; mise à jour du texte d'aide du réglage « Consignes des exercices » (qui dit « au fil du tome 3 ») |

À faire **avec** ces étapes, pas après :

- **Réviser** : aujourd'hui la séance force des consignes françaises (mode *Selon le chapitre*). **Décision** : chaque exercice de révision suit le palier de **son chapitre d'origine** (le mode Français/Arabe de Paramètres l'emporte toujours) ; les cartes de vocabulaire de la séance montrent les synonymes, contraires et pluriels si l'étape B est livrée.
- **Contrôle du lexique** : le plan du tome 3 annonçait un avertissement quand une consigne emploie un mot pas encore enseigné ; **il n'a pas été livré** (le validateur ne contrôle que la vocalisation). On l'ajoute (avertissement, puis erreur), sinon le « lexique fermé » ne repose que sur la relecture.
- **Audio** : tout texte arabe nouveau (résumés, synonymes, exemples) entre dans la liste des audios attendus (`audioManifest`) ; à vérifier avant l'étape A.
- **Tests** pour chaque étape (validateur, paliers, lecture du nouveau JSON) ; **outils** (`generateur_contenu.py`, `lire_chapitre.py`, `preview_content.py`, `controle_qualite.py`, `consignes_arabes.py`) et **documents** (`content-format.md`, `carte-du-code.md`, la procédure `nouvelle-lecon`) mis à jour avec les nouveaux champs.

Le contenu des chapitres 2 et suivants peut s'écrire **avant** l'étape A au palier 4 (ce qui marche déjà), puis être « monté » au palier 5 quand l'étape A est livrée (les champs sont facultatifs).

## 7. Le chapitre 1 : fait

Le chapitre 1 est au **palier 4** (livré avec ce plan, en relecture) : `"immersion": 4`, titres de parties arabes, **18 nouvelles formules** de consignes dans la table de `tools/consignes_arabes.py`, questions du texte en arabe avec aide française, **cinq résumés arabes** (phrases du professeur ou paraphrases directes), le mot `مُرَادِفٌ` et **six questions de vocabulaire B2** (synonyme, contraire, pluriel). Ce qui reste en français : les règles nouvelles, les cartes de vocabulaire, les corrections, les questions de grammaire. Détail : `docs/sources-t4-lecon-1.md`.

## 8. Décisions et réponses de l'utilisateur

**Décisions prises (modifiables)** :

1. Paliers 4 (ch. 1), 5 (ch. 2–3), 6 (ch. 4), 7 (ch. 5 et suivants, si les critères du § 3 sont remplis).
2. La traduction d'un mot nouveau reste d'office sur la carte, même au palier 7.
3. Les règles nouvelles sont expliquées en français la première fois, puis résumées en arabe quand le résumé est sûr.
4. Les défis et le grand défi suivent le palier du chapitre qui les précède.
5. L'interface de l'app (menus, boutons, messages) reste en français.
6. Le contenu s'écrit avec le palier cible ; le code des étapes A, B, C est livré avant le chapitre qui en a besoin.

**Réponses de l'utilisateur (7 novembre) et décisions qui en découlent** :

1. **Règles nouvelles** : **en français la première fois**, même au palier 7 (validé), puis résumées en arabe quand le résumé est sûr.
2. **Corrections** : laissé à Claude. Décision : réponse juste **en arabe d'abord**, explication française sur un appui au palier 7 (§ 4) ; avant, comme aujourd'hui. Pédagogiquement : l'élève comprend ses erreurs grâce à l'explication, sans qu'elle soit le premier texte.
3. **Réviser** : laissé à Claude. Décision : chaque exercice suit le palier de son chapitre d'origine (§ 6).
4. **Bascule** : laissée à Claude. Décision : **cible au chapitre 5**, confirmée par les critères du § 3 (étapes A, B, C livrées, chapitres 2 à 4 relus).
5. **Synonymes et contraires** : les PDF des cours suivants seront « du même type » que le cours 1. Or ses tableaux de vocabulaire ont des **cases vides** (`صُدَاعٌ`, `سُعَالٌ`, `الِامْتِحَانُ النِّصْفِيُّ`, `التَّحْذِيرُ` n'ont ni synonyme ni contraire). Décision : la carte d'un mot **sans** synonyme ni contraire n'a que l'arabe, le pluriel et une phrase d'exemple ; la définition arabe ne se rencontre que là où le professeur la donne.

**Fait (étape A)** : le chapitre 2 est écrit **au palier 5**, avec le code de l'étape A : nouveau bloc d'astuce `rappel` (arabe d'abord, français derrière « FR », réservé aux chapitres du palier 5 et plus), `Immersion.MAX` = 7, `Immersion.rulesInArabic`, tests. Les quatre activités de rappel (`review`) du chapitre 2 s'ouvrent sur des blocs `rappel` (les mots du professeur) ; les règles nouvelles (`قَدْ`, `ذَوُو`/`أُولُو`, `لَكِنْ`) restent en français, avec un résumé arabe quand il est sûr. **Réviser** (le palier du chapitre d'origine pour chaque exercice) est reporté à l'étape C : il ne concerne que les consignes, pas les blocs `rappel`, que Réviser ne montre pas.

**Fait (chapitre 3)** : le chapitre 3 est écrit au palier 5 (`docs/sources-t4-lecon-3.md`) : deux activités de rappel `review` à blocs `rappel` (l'arbre des verbes augmentés, le nom de lieu et de temps), les règles nouvelles en français avec un résumé arabe quand il est sûr (cinq mesures, un `تَ` supprimé, `لَمَّا`, `الِاخْتِصَاصُ`), questions de vocabulaire « B2 » (synonyme, contraire, pluriel) tirées des tableaux du professeur.

**Fait (étape B, chapitre 4)** : le chapitre 4 est écrit **au palier 6** (`docs/sources-t4-lecon-4.md`) et livre le code : champs `synonyms` et `antonyms` (listes de textes arabes vocalisés) sur les éléments, à côté de `plural` ; `Immersion.WORDS_IN_ARABIC_FROM = 6` et `Immersion.wordsInArabic` ; la carte d'un mot (`PresentContent`) montre **l'arabe d'abord** (le mot, puis `جَمْعٌ`, `مُرَادِفٌ`, `ضِدٌّ` en arabe avec le français à côté), **puis** la traduction, le genre, la note et l'exemple ; un mot sans synonyme ni contraire n'a que l'arabe, le pluriel (s'il en a un) et l'exemple. Le validateur refuse un synonyme ou un contraire non vocalisé, en double, à la fois synonyme et contraire, ou égal au mot ; `audioManifest` les compte. **Pas fait** : la règle de validation « un QCM de vocabulaire n'accepte pas deux mots de la même liste comme choix » (les questions « B2 » du chapitre 4 sont relues à la main : un seul mot de la liste du professeur parmi les choix) ; l'onglet Réviser montre les synonymes et contraires d'un mot dans sa liste, mais ses séances restent au palier 0 (étape C).

**Fait (chapitre 5)** : le chapitre 5 est écrit **au palier 6** (`docs/sources-t4-lecon-5.md`) : la bascule au palier 7 est **reportée** (le code de l'étape C n'est pas livré ; le plan prévoit ce glissement, § 3). **Prochaine étape** : le code de l'étape C (le français passe derrière « FR » pour les blocs qui ont un équivalent arabe ; règle de validation du palier 7 ; Réviser selon le palier du chapitre d'origine) avec le chapitre 5 (palier 7), si les chapitres 2 à 4 ont été relus.

**Fait (chapitre 6)** : le chapitre 6 est écrit **au palier 6** (`docs/sources-t4-lecon-6.md`) : la bascule au palier 7 est **reportée une seconde fois** (l'étape C du code reste à livrer ; décision de la conversation du chapitre 6 : un chapitre dense (375 écrans) ne se mêle pas à une livraison Compose non compilable ici). Le chapitre est aussi riche en arabe que possible sans le code de l'étape C : cartes « arabe d'abord », blocs `rappel` et `resume` (phrases du professeur), consignes arabes (quatre formules nouvelles), questions de vocabulaire « B2 », questions du texte en arabe avec `hint`. **Prochaine étape** : l'étape C seule (ou avec le chapitre 7), puis la bascule au palier 7 au chapitre 7 si les chapitres 2 à 6 ont été relus.

**Fait (chapitre 7)** : le chapitre 7 est écrit **au palier 6** (`docs/sources-t4-lecon-7.md`) : la bascule au palier 7 est **reportée une troisième fois** (l'étape C du code n'existe toujours pas). Le chapitre emploie tout ce que le palier 6 permet sans code nouveau : cartes « arabe d'abord » (synonymes, contraires, pluriel du tableau du professeur), blocs `rappel` (`revue-1`, `grammar-7`) et `resume` (phrases du professeur sur `اِفْعَلَّ`, `اِفْعَالَّ`, `عَسَى`, `رَأَى`), cinq formules ajoutées à la table de `tools/consignes_arabes.py`, `titleAr`, questions de vocabulaire « B2 » (contraire de `تَمَكَّنَ`, `خَفِيَ`, `اِعْوَجَّ` ; synonyme de `سَخِرَ`), questions du texte en arabe avec `hint`. **Prochaine étape** : l'étape C seule (ou avec le chapitre 8), puis la bascule au palier 7 au chapitre 8 si les chapitres 2 à 7 ont été relus.

**Fait (chapitre 8, étape C)** : le chapitre 8 est écrit **au palier 7** (`docs/sources-t4-lecon-8.md`), premier chapitre du parcours à ce palier. Le code de l'étape C est livré **dans un commit séparé** (CI verte avant de passer le chapitre au palier 7) : `Immersion.EXPLANATION_ON_DEMAND_FROM = 7`, `Immersion.explanationOnDemand` (réglage « Arabe » = oui, « Français » = non), `LocalExplanationOnDemand`, et dans le panneau de correction un bouton « Pourquoi ? » qui ouvre l'explication française (la réponse juste, en arabe, reste affichée d'office). Les autres blocs qui ont un équivalent arabe étaient déjà derrière « FR » depuis les paliers 5 et 6. **Pas livré** : Réviser selon le palier du chapitre d'origine, la règle de validation du palier 7 (aucune n'a paru utile) et le contrôle automatique du lexique des consignes. **Prochaine étape** : écrire les chapitres suivants au palier 7, puis, si l'utilisateur le veut, Réviser par palier d'origine.

**Fait (chapitres 9 et 10)** : les chapitres 9 (`docs/sources-t4-lecon-9.md`) et 10 (`docs/sources-t4-lecon-10.md`) sont écrits au palier 7, sans code nouveau ; le chapitre 10 ajoute treize formules à la table de `tools/consignes_arabes.py`. **Reste à livrer** : Réviser selon le palier du chapitre d'origine, contrôle automatique du lexique des consignes.

**Fait (chapitre 11)** : le chapitre 11 est écrit au palier 7 (`docs/sources-t4-lecon-11.md`), sans code nouveau ; onze formules ajoutées à la table de `tools/consignes_arabes.py` (compléments, nom d'unité, nom de manière, nom d'action à mīm), résumés et rappels repris des phrases du professeur, questions de vocabulaire « B2 » (synonymes, contraires, pluriel du tableau). **Reste à livrer** : Réviser selon le palier du chapitre d'origine, contrôle automatique du lexique des consignes.

**Fait (chapitres 12 et 13)** : les chapitres 12 (`docs/sources-t4-lecon-12.md`) et 13 (`docs/sources-t4-lecon-13.md`) sont écrits au palier 7, sans code nouveau ; cinq formules arabes ajoutées pour le chapitre 13 (`عَيِّنِ التَّمْيِيزَ.`, `عَيِّنِ التَّمْيِيزَيْنِ.`, `أَهٰذَا تَمْيِيزُ الذَّاتِ أَمْ تَمْيِيزُ النِّسْبَةِ؟`, `أَعَدَدٌ أَمْ مَكِيلٌ أَمْ مَوْزُونٌ؟`, `اُكْتُبِ الْمَصْدَرَ مِنْ هٰذَا الْفِعْلِ عَلَى وَزْنِ فُعْلٍ.`), résumés et rappels repris des phrases du professeur (définition de la précision, ses deux sortes, la règle du génitif), questions de vocabulaire « B2 » (pluriel de `مِقْدَارٌ` et `سِعْرٌ`, synonyme et contraire de `بَهْجَةٌ`, contraire de `أَبْهَمَ`). **Reste à livrer** : Réviser selon le palier du chapitre d'origine, contrôle automatique du lexique des consignes.

**Fait (chapitre 14)** : le chapitre 14 est écrit au palier 7 (`docs/sources-t4-lecon-14.md`), sans code nouveau ; quatre formules arabes ajoutées à la table de `tools/consignes_arabes.py` (`عَيِّنِ الْحَالَ.`, `عَيِّنِ الْحَالَيْنِ.`, `عَيِّنْ صَاحِبَ الْحَالِ.`, `عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ.`, la dernière reprenant l'expression du livre), résumés et rappels repris des phrases du professeur (la définition de l'état, ses deux principes, les justifications, le lien), questions de vocabulaire « B2 » (synonyme de `قَاعِدٌ`, singulier de `أُلُوفٌ`, pluriels de `شَاعِرٌ` et `رَحِمٌ`). **Reste à livrer** : Réviser selon le palier du chapitre d'origine, contrôle automatique du lexique des consignes.

**Fait (chapitre 15)** : le chapitre 15 est écrit au palier 7 (`docs/sources-t4-lecon-15.md`), sans code nouveau ; six formules arabes ajoutées à la table de `tools/consignes_arabes.py` (`عَيِّنِ الْمُسْتَثْنَى.`, `عَيِّنِ الْمُسْتَثْنَى مِنْهُ.`, `عَيِّنْ أَدَاةَ الِاسْتِثْنَاءِ.` et les trois questions `أَهٰذَا الِاسْتِثْنَاءُ مُتَّصِلٌ أَمْ مُنْقَطِعٌ؟` / `تَامٌّ أَمْ مُفَرَّغٌ؟` / `مُوجَبٌ أَمْ غَيْرُ مُوجَبٍ؟`), résumés et rappels repris des phrases du professeur (la définition, les trois éléments, les trois couples de classements, les trois situations du cas), questions de vocabulaire « B2 » (contraires de `أَمَةٌ`, `حُضُورٌ`, `تَامٌّ` ; synonymes de `رَسَبَ` et `صَحَّحَ` ; pluriels de `أَمَةٌ` et `بَغْلَةٌ`). **Reste à livrer** : Réviser selon le palier du chapitre d'origine, contrôle automatique du lexique des consignes.

**Fait (décembre, code)** : les deux points restants sont livrés. **Réviser selon le palier du chapitre d'origine** : dans une séance de vocabulaire, chaque exercice suit le palier du chapitre où son mot est présenté (`Immersion.levelOfItem`, `ActivityScreen.kt`, `Player(immersionOf = …)`) ; le réglage « Consignes des exercices » garde la priorité. **Contrôle du lexique des consignes** : `tools/controle_lexique_consignes.py`, lancé par la CI (`--strict`), signale tout mot d'une `instructionAr` ou d'un `titleAr` absent de l'arabe du contenu déjà vu (comparaison sans voyelles, avec ou sans les petits mots collés) ; sur 421 consignes, 4 mots signalés, tous justes et admis (`ACCEPTES` : `يُؤَكِّدُ` et `تُعْرَبُ`, verbes d'un nom d'action déjà vu ; `النَّصُّ` et `التَّدْرِيبَاتُ`, titres de section toujours affichés avec leur titre français).

## 9. Risques et parades

| Risque | Parade |
|---|---|
| Une faute d'arabe dans une consigne, un résumé, un synonyme (règle n° 1) | lexique fermé (avec le contrôle automatique du § 6), table de consignes relue par modèle, résumés limités aux phrases **du professeur** ou certaines à 100 %, relecteurs indépendants, lecture visuelle des PDF pour les synonymes et contraires |
| Une réponse juste non prévue refusée (saisie libre) | réponses courtes à liste fermée ; sinon QCM |
| Un QCM de vocabulaire dont deux choix sont justes | un seul mot de la liste du professeur parmi les choix, distracteurs écrits à la main ; contrôle de validation à l'étape B |
| L'élève décroche au palier 7 | trois marches, « FR » partout, réglage « Toujours en français », bascule décalable |
| Réviser reste en français ou change de sens | décision du § 6 (palier du chapitre d'origine), testé sur téléphone |
| Trop de code non compilable ici | étapes A, B, C séparées, relecture des imports et des logs de la CI à chaque push |
| Le tome 4 du professeur n'est connu que par son cours 1 | le plan ne dépend d'aucun chapitre précis : la bascule se décide par critère (§ 3) |
| Une règle sans résumé arabe sûr | elle garde son français : la quantité d'arabe est limitée par la certitude, pas par un objectif |
