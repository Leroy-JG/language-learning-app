# Plan : passer progressivement à l'arabe dans la pédagogie du tome 3

> **Statut : plan validé par l'utilisateur ; étape 2 (mécanique + palier 1) faite, paliers 2 à 4 à venir** (voir § 6 et `docs/roadmap.md`). Établi après relecture complète du tome 3 tel qu'il est sur `main`
> (17 chapitres `l01`–`l17`, 11 défis `q01`–`q11`, le grand défi `exam`).
> Les phrases arabes de ce document sont des **propositions**, pas du contenu validé : elles passeront par la règle n° 1 (relecteurs indépendants) avant d'entrer dans l'app.

## 1. L'idée

Le tome 3 est le niveau « B1 » du parcours : l'élève lit déjà l'arabe vocalisé, connaît les termes de grammaire du professeur
(`فَاعِلٌ`, `مُبْتَدَأٌ`, `مُضَافٌ`…) et les textes du livre. C'est le moment où la classe **commence à se faire en arabe**, sans jamais laisser l'élève perdu.

Cinq principes :

1. **Arabe pour ce qui est connu, français pour ce qui est nouveau.** Une règle nouvelle est expliquée en français la première fois, puis résumée en arabe ; les consignes et les questions, elles, passent en arabe dès que leurs mots sont connus.
2. **Un mot-clé arabe puis le français en aide**, jamais l'inverse : l'arabe est affiché en premier et en grand ; le français est dessous (palier 1), derrière un bouton « FR » (paliers 2 et 3), puis seulement en aide (palier 4).
3. **Toujours un chemin de retour** : le bouton « FR » reste disponible partout, et un réglage permet de tout remettre en français.
4. **Un lexique fermé** : toutes les consignes sont bâties avec ~60 mots d'un « lexique de la classe » appris au chapitre 1 (+ les termes de grammaire déjà enseignés). Pas de phrase arabe libre dans une consigne.
5. **Le contenu du professeur ne change pas** : traductions du vocabulaire, textes du livre, corrections de grammaire restent comme ils sont (les corrections restent en français ; palier 4 ajoute seulement une ligne arabe).

## 2. Ce que la relecture du tome montre (état actuel)

| Mesure | Valeur |
|---|---|
| Écrans au total (chapitres + défis + examen) | ≈ 5 200 |
| Écrans d'exercice avec la **consigne par défaut de l'app** (français, dans `strings.xml`) | ≈ 2 360 (question 840, fill_gap 447, typing 378, order 252, true_false 212, mcq 167, match 112, build 57, multi 45, memory 6) |
| Consignes écrites à la main (`instruction`) | 794 (spot 307, typing 246, sort 222, autres 19) ; ≈ 407 formules distinctes mais ~15 modèles de phrase |
| … dont de simples **ordres** (traduisibles mécaniquement) | 616 |
| … dont consignes **avec une information** à garder (sens entre « », indice, « Réponds que… ») | 178 |
| Consignes entièrement arabes | 0 (118 contiennent un terme arabe cité dans une phrase française) |
| Questions de compréhension et vrai/faux sur les textes du livre | ≈ 197 (chapitres 2 à 17), tous en français sauf ~40 |
| Questions dont l'énoncé est déjà en arabe | 43 (4 à 5 % des questions) |
| Titres de chapitre bilingues (`title.ar` + `title.fr`) | 17 / 17 |
| Titres de sections (français seulement) | 124 |
| Astuces (`tip`) | 519, toutes en français avec termes arabes |
| Textes du livre (`dialogue`) | déjà en arabe, traduction cachée derrière un bouton « Traduction » |

Deux constats qui pilotent le plan :

- **Plus de 70 % des consignes viennent de l'app, pas du contenu.** Une seule mise à jour du code (consignes par défaut en arabe, choisies selon le chapitre) fait basculer ≈ 2 360 écrans sans toucher à un seul fichier de cours.
- **Les consignes écrites à la main sont très répétitives** (« Touche le participe actif », « Écris le nom de lieu de ce verbe », « Variable ou invariable ? »…). Un tableau de modèles + un tableau de termes (avec leurs formes déclinées déjà vocalisées) permet de les produire sans improviser, puis de les faire relire par modèle plutôt que phrase par phrase.

## 3. Les quatre paliers

Le palier est un réglage par chapitre (`"immersion": 0 à 4` dans `chapter.json`, 0 = comme aujourd'hui) : on peut le déplacer sans toucher au code.

| Palier | Chapitres | L'élève voit | Contenu à réécrire |
|---|---|---|---|
| **1. Je reconnais** | 1 à 3 | Consigne par défaut en arabe **et** en français (deux lignes). Consignes écrites à la main : inchangées. | Presque rien : le lexique de la classe (nouvelle activité au chapitre 1). |
| **2. Je comprends avec aide** | 4 à 7 | Consigne arabe en grand ; le français derrière un bouton « FR ». Titres de sections en arabe + français. Questions sur les textes : énoncé en arabe, choix en français. | 274 consignes (ch. 4–7), 42 questions de texte. |
| **3. Je comprends sans aide** | 8 à 12 | Consigne arabe seule (bouton « FR » toujours là). Questions sur les textes : énoncé **et** choix en arabe quand ils sont courts. Fin d'astuce clé : un résumé arabe `الْخُلَاصَةُ` (français sur un appui). | 174 consignes, 54 questions de texte, ≈ 25 résumés. |
| **4. Je fonctionne en arabe** | 13 à 17 | Tout le cadre en arabe : consignes, questions et vrai/faux sur les textes, introduction des exercices du livre (« Le livre te demande… » cite la consigne du livre en arabe, français sur un appui), une ligne arabe en tête des corrections (`الْجَوَابُ الصَّحِيحُ…`). Les **règles nouvelles** restent expliquées en français. | 175 consignes, 68 questions de texte, ≈ 15 résumés. |

Le coût monte avec le palier, ce qui est voulu : le palier 1 est quasi gratuit et sert à vérifier que l'idée plaît avant d'investir.

**Défis et grand défi** : leurs consignes par défaut suivent le palier du chapitre après lequel ils sont placés. Leurs énoncés viennent des formulaires du professeur, **dont certains étaient déjà en arabe** (`ما أنواع الواو`, `ما أوزان اسم المكان والزمان`, `الفعل هو نوعان اثنان`, voir `docs/sources-quiz-t3.md`) ; dans l'app ils ont été réécrits en français précis pour que la réponse soit unique (235 énoncés de question, 143 courts du type « Quel est le sens de … ? » et 137 longs, tous en français aujourd'hui). Décision : **les énoncés repassent en arabe selon le palier**, le français actuel devenant l'aide « FR » (rien de la précision n'est perdu) :
- énoncés courts (« Quel est le sens de `X` ? » → `مَا مَعْنَى X؟`) : dès le palier 2 (défi 4 et suivants) ;
- énoncés longs et conceptuels : dès le palier 3 (défis 8 à 11 et grand défi) ;
- un énoncé dont l'unicité de la réponse dépend du français (ex. le signe `+`, « selon le nombre de lettres de sa racine ») garde son français.
Les formulaires collés par l'utilisateur ne sont pas conservés dans le dépôt (seulement les notes) : le sens de chaque énoncé vient du français actuel.

## 4. Le lexique de la classe (chapitre 1)

Une courte activité au début du chapitre 1 (« Les mots de la classe », `كَلِمَاتُ الصَّفِّ`) apprend les verbes d'ordre et quelques noms, avec `present`, `match` et `mcq`, et alimente l'onglet Réviser. Le validateur vérifiera que toute consigne arabe n'utilise que ces mots, les termes de grammaire déjà enseignés et le vocabulaire des chapitres précédents.

Propositions (impératif masculin singulier, comme dans les livres ; **à faire relire**) :

| Français | Arabe | Où |
|---|---|---|
| Choisis la bonne réponse. | `اِخْتَرِ الْإِجَابَةَ الصَّحِيحَةَ.` | question |
| Coche toutes les bonnes réponses. | `اِخْتَرْ كُلَّ الْإِجَابَاتِ الصَّحِيحَةِ.` | multi |
| Complète la phrase. | `أَكْمِلِ الْجُمْلَةَ.` | fill_gap |
| Remets les mots dans l'ordre. | `رَتِّبِ الْكَلِمَاتِ.` | order |
| Associe les paires. | `صِلْ كُلَّ كَلِمَةٍ بِمَا يُنَاسِبُهَا.` | match |
| Range chaque carte dans la bonne catégorie. | `صَنِّفْ كُلَّ بِطَاقَةٍ فِي فِئَتِهَا.` | sort |
| Touche… (repérer) | `عَيِّنِ …` (verbe du professeur, déjà dans le contenu) | spot |
| Écris en arabe. | `اُكْتُبْ بِالْعَرَبِيَّةِ.` | typing |
| Écris ce que tu entends. | `اُكْتُبْ مَا تَسْمَعُ.` | typing audio |
| Réponds en arabe. | `أَجِبْ بِالْعَرَبِيَّةِ.` | typing question |
| Vrai ou faux ? | `صَحِيحٌ أَمْ خَطَأٌ؟` | true_false |
| Que veut dire ceci ? | `مَا مَعْنَى هٰذَا؟` | mcq |
| Comment le dit-on en arabe ? | `كَيْفَ نَقُولُ هٰذَا بِالْعَرَبِيَّةِ؟` | mcq |
| Qu'entends-tu ? | `مَاذَا تَسْمَعُ؟` | mcq audio |
| Qu'est-ce que c'est ? | `مَا هٰذَا؟` | mcq icône |
| Écris le mot en touchant ses lettres. | `كَوِّنِ الْكَلِمَةَ بِلَمْسِ حُرُوفِهَا بِالتَّرْتِيبِ.` | build |
| Retourne les cartes et retrouve les paires. | `اِقْلِبِ الْبِطَاقَاتِ وَابْحَثْ عَنِ الْأَزْوَاجِ.` | memory |

Autres verbes à enseigner : `صَحِّحْ` (corrige), `حَوِّلْ` (transforme), `اِمْلَأِ الْفَرَاغَ` (remplis le blanc), `اِسْتَخْرِجْ` (relève), `أَعْرِبْ` (analyse), `اِقْرَأْ`, `اِسْمَعْ`, `هَاتِ`. Plusieurs sont déjà cités dans le tome (`اُكْتُبْ`, `هَاتِ`, `عَيِّنْ`, `أَعْرِبْ`).

Exemples de consignes à modèle (le terme de grammaire est déjà enseigné, sa forme déclinée est dans le tableau de termes) :

| Aujourd'hui | Proposition |
|---|---|
| Touche le participe actif. | `عَيِّنِ اسْمَ الْفَاعِلِ.` |
| Écris le nom de lieu de ce verbe. | `اُكْتُبِ اسْمَ الْمَكَانِ مِنْ هٰذَا الْفِعْلِ.` |
| Variable ou invariable ? | `مُعْرَبٌ أَمْ مَبْنِيٌّ؟` |
| Passé ou présent ? | `مَاضٍ أَمْ مُضَارِعٌ؟` |
| Mets cette phrase au passif. | `حَوِّلِ الْجُمْلَةَ إِلَى الْمَبْنِيِّ لِلْمَجْهُولِ.` |

**Ce qui ne peut pas passer en arabe** : les ≈ 178 consignes qui portent une information (le sens à retrouver entre « », « Réponds que ton nom est Ḥāmid », l'indice « à l'accusatif : `تَسْجِيلًا` »). Elles gardent leur français (ou l'arabe pour l'ordre + le français dans le bouton « FR »), car l'exercice repose sur cette information.

## 5. Ce qu'il faut changer

### 5.1 Code (à compiler sur GitHub Actions uniquement)

| Où | Changement |
|---|---|
| `core/.../content/Model.kt` | Champs facultatifs : `instructionAr` et `hint` (traduction française d'un énoncé arabe) sur les exercices ; `immersion` (0–4) sur le chapitre ; `titleAr` sur les sections ; nouveau bloc d'astuce « résumé » (arabe + français sur un appui). Rien d'obligatoire : tomes 1 et 2 inchangés. |
| `core/.../content/Validator.kt` | `instructionAr`, `titleAr` et résumés : arabe **entièrement vocalisé** ; avertissement si un mot sort du lexique ; erreur si `immersion` hors de 0–4 ; un `hint` exigé quand l'énoncé est arabe aux paliers 2 et 3. |
| `core/src/test` | Tests du validateur et du choix de la consigne selon le palier. |
| `app/.../ui/activity/ScreenContents.kt`, `Games.kt` | `Instruction` / `GameInstruction` : choisir selon le palier et le réglage ; arabe centré en `ArabicText` (≈ 20 sp, de droite à gauche) ; bouton « FR » qui révèle la ligne française (remis à zéro à chaque écran) ; rendu du bloc « résumé ». |
| `app/src/main/res/values/strings.xml` | 16 consignes par défaut en arabe (`instruction_*_ar`) à côté des françaises (garder les espaces insécables sous forme d'échappement). |
| `app/.../data/Settings.kt`, `ui/settings/SettingsScreen.kt` | Réglage « Consignes en arabe » : *Selon le chapitre* (par défaut) / *Toujours en français* / *Toujours en arabe*. Simple SharedPreferences : **pas de migration de base**, la progression n'est pas touchée. |
| `HomeScreen` | Titre de section bilingue (arabe + français) à partir du palier 2. |

Prudence : ce code ne se compile pas ici. Petites étapes, relecture soignée des imports et des portées Compose, puis vérification des logs de la CI à chaque push. Il faudra aussi regarder le rendu sur le téléphone (alignement d'une phrase entièrement arabe, petit écran, thème sombre).

### 5.2 Contenu

| Lot | Volume | Méthode |
|---|---|---|
| Lexique de la classe (chapitre 1) | 1 activité, ≈ 20 mots (nouveaux ids, rien de renommé) | à la main |
| Consignes écrites à la main : `instructionAr` | 616 ordres simples (+ ≤ 178 à examiner) ; ch. 4–17 d'abord (623), ch. 1–3 en option (171) | script `tools/consignes_arabes.py` : modèles + tableau de termes → fichier de relecture, **jamais écrit dans le contenu sans relecture** |
| Questions et vrai/faux sur les textes | ≈ 197 (ch. 2 à 17) ; palier 2 : énoncé arabe ; palier 3–4 : choix arabes courts, extraits du texte | à la main, une réponse unique, aucune réponse arabe qui devienne juste en plus |
| Titres de sections | 124 → `titleAr` (≈ 8 titres récurrents : « Des mots nouveaux », « Le texte du livre », « Les exercices du livre », « Bilan du chapitre »…) | table fixe, relue une fois |
| Résumés arabes `الْخُلَاصَةُ` | ≈ 40 (chapitres 8 à 17) | à la main, phrases courtes avec le vocabulaire déjà connu |
| Introductions des exercices du livre | 1 par exercice du livre, palier 4 seulement | citation de la consigne du livre en arabe (+ français sur un appui) |
| Défis et examen | consignes par défaut (palier du chapitre) ; 143 énoncés courts dès le palier 2, 137 énoncés longs dès le palier 3, avec le français actuel en `hint` | modèle `مَا مَعْنَى X؟` pour les courts ; à la main, relus un par un pour les longs |

### 5.3 Documentation et procédure

`docs/pedagogie.md` (nouvelle section « Immersion progressive »), `docs/content-format.md` (nouveaux champs), `.claude/skills/nouvelle-lecon/SKILL.md` (les futurs chapitres du tome 3, puis du tome 4, naissent déjà avec leur palier et leurs `instructionAr`), `CLAUDE.md` (une ligne dans les règles), `docs/roadmap.md`, et ce plan devenu une page « sources » (`docs/sources-immersion-t3.md`).

## 6. Ordre de travail (une livraison = un push = un APK)

1. **Décisions** (§ 8) et lexique de la classe validé.
2. **Mécanique** : modèle, validateur, tests, consignes par défaut en arabe, réglage, bouton « FR », `immersion` en palier 1 sur les chapitres 1 à 3 + activité « Les mots de la classe ». L'utilisateur teste l'allure sur son téléphone.
3. **Palier 2** : script de consignes, chapitres 4 à 7, questions de texte, titres de sections. Relecture indépendante (par modèle de phrase, puis par chapitre).
4. **Palier 3** : chapitres 8 à 12, résumés arabes.
5. **Palier 4** : chapitres 13 à 17, introductions des exercices du livre, ligne arabe des corrections.
6. **Documentation et procédure**, puis (option) consignes arabes pour les chapitres 1 à 3.

Entre deux paliers, on peut s'arrêter : l'app reste cohérente, chaque palier est un réglage de chapitre.

## 7. Risques et parades

| Risque | Parade |
|---|---|
| Une faute d'arabe dans une consigne (règle n° 1) | Lexique fermé, modèles + tableau de termes déjà vocalisés, validateur, relecture par modèle puis par chapitre, vérification personnelle de chaque remarque |
| La consigne arabe change la réponse attendue ou la donne | Les consignes à information gardent leur français ; relecture « exercice » des relecteurs |
| L'élève décroche | Bouton « FR » partout, réglage « Toujours en français », palier réglable sans code, palier 1 sans perte de lecture |
| Rendu de l'arabe (alignement, taille, thème sombre) | Test sur téléphone dès l'étape 2, `ArabicText` réutilisé |
| Interface compilée seulement sur GitHub Actions | Petites livraisons, logs de la CI relus à chaque fois |
| Progression perdue | Aucun id renommé, aucune migration : seuls des champs facultatifs sont ajoutés |
| Texte français du professeur modifié par erreur | Traductions du vocabulaire et corrections non touchées ; le français actuel des défis est conservé dans `hint` ; écrans modifiés limités aux champs `instructionAr`, `hint`, `titleAr` et aux énoncés de questions (textes et défis) |

## 8. Décisions de l'utilisateur

1. **Paliers** (1–3 / 4–7 / 8–12 / 13–17) : **validés**.
2. **Défis et grand défi** : les énoncés du professeur étaient en partie en arabe ; ils repassent en arabe selon le palier (voir § 3).
3. **Mots des titres** : laissés au choix de Claude. Mots retenus, ceux de tout livre d'arabe pour étrangers, **à faire relire** : `الْمُفْرَدَاتُ الْجَدِيدَةُ` (des mots nouveaux), `النَّصُّ` (le texte du livre), `التَّدْرِيبَاتُ` (les exercices du livre), `اِخْتِبَارُ الدَّرْسِ` (bilan du chapitre), `التَّمْرِينُ الْأَوَّلُ`… (exercice 1…). Si les livres du professeur emploient d'autres mots, on les prendra.
4. **Interface de l'app** : elle reste en français ; pas d'arabe systématique dans les boutons ni les messages. On ne fait que ce qui est logique dans un livre d'exercices d'arabe de ce niveau (consignes, titres d'exercices, questions).
5. **Mots d'encouragement arabes** : oui, **très légers et rares** (quelques `أَحْسَنْتَ!` par-ci par-là, pas à chaque exercice ; par exemple à la fin d'une activité réussie, tirés au hasard avec une faible probabilité). Impératif au masculin singulier par défaut, comme dans les livres ; pas d'option au féminin pour l'instant.

Lecture à confirmer : les réponses 4 et 5 de l'utilisateur ont été comprises ainsi (interface : pas d'arabe systématique ; encouragements : oui mais rarement).
