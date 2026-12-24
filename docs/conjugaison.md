# Module de conjugaison : conception

Demande de l'utilisateur (17 décembre) : un module pour apprendre et réviser la conjugaison, étape par étape.
Maquette des écrans validée par l'utilisateur (canevas « Loura — maquette du module de conjugaison ») ;
fonctionnement et catalogue des exercices ci-dessous, validés avant l'étape 1. Étapes 1 à 4 faites (§ 7 à 10).

## 1. Où il se trouve

- **Réviser › Conjugaison** : troisième onglet, à côté de Vocabulaire et Grammaire. En haut la « Conjugaison du
  jour », dessous « Mes verbes » (trois barres : acquis, à revoir, à travailler, pas encore étudié).
- **La carte d'un verbe** (recherche dans Réviser) : bouton « Voir la conjugaison » (verbes seulement).
- **Dans un dialogue**, la bulle d'un verbe cliquable : lien « Voir la conjugaison ».
- **Le tableau d'un verbe** : onglets Passé, Présent, Impératif ; lettres ajoutées à la racine en couleur ; les
  personnes pas encore enseignées sont grisées « pas encore vu » ; chaque forme se fait entendre ; bouton
  « S'entraîner sur ce verbe ».
- Rien dans Apprendre.

## 2. Le moteur : la répétition espacée de l'app (FSRS)

- Même moteur que le vocabulaire et la grammaire (`review/Fsrs.kt`). Une carte réussie revient de plus en plus
  tard ; une carte ratée revient vite.
- **L'app note seule** (pas de boutons « facile / difficile ») : juste du premier coup → `GOOD` ; juste après une
  erreur, ou avec une remarque → `HARD` ; faux → `AGAIN`.
- Une séance libre (« S'entraîner sur ce verbe », « Réviser encore ») ne repousse jamais une date de révision
  plus tard que ne le ferait la séance du jour ; elle peut seulement avancer une carte ratée.

## 3. Les cartes : la règle, pas chaque forme par cœur

- **Cartes « terminaison »** : une par famille de verbe × temps × personne (ex. « verbe sain, présent, tu (une
  femme) » → تَـ…ـِينَ). À chaque passage l'exercice prend **un verbe différent** de la famille parmi ceux que
  l'utilisateur a vus. Familles, dans l'ordre du tome 2 : sain (`السَّالِمُ`), puis `الْمِثَالُ`, `الْأَجْوَفُ`,
  `النَّاقِصُ`, `الْمُضَعَّفُ`, `الْمَهْمُوزُ` (et plus tard les mesures augmentées du tome 4, si l'utilisateur
  le demande). Verbe sain : 31 cartes (13 passé, 13 présent, 5 impératif) ; au plus environ 190 en tout.
- **Cartes « verbe »** : ce qui ne se devine pas, surtout la voyelle du présent (كَتَبَ يَكْتُبُ, ذَهَبَ يَذْهَبُ,
  جَلَسَ يَجْلِسُ) ; une ou deux par verbe.
- **Déblocage selon le parcours** : un verbe n'existe qu'une fois vu dans une leçon ; une famille, un temps ou une
  personne (le duel, par exemple) qu'une fois la leçon qui l'enseigne faite. Les verbes déjà tous connus ne
  forment pas une avalanche : au plus 5 cartes nouvelles par jour.
- « Mes verbes » : les barres d'un verbe résument ses cartes « verbe » et les cartes « terminaison » de sa famille
  pour les temps où il a été vu.

## 4. Le catalogue des exercices (fixé dès le début)

Chaque exercice fait travailler une ou plusieurs cartes ; sa durée estimée sert au budget de la séance (§ 5).
Le niveau dépend de la stabilité de la carte, comme pour le vocabulaire (`RECOGNITION_UNTIL` = 4 jours,
`TYPING_FROM` = 15 jours) : une carte nouvelle ou ratée repart au niveau 1.

| # | Exercice | Écran de l'app réutilisé | Niveau | Cartes | Durée estimée |
|---|---|---|---|---|---|
| 1 | **Qui fait l'action ?** Une forme → la personne (4 choix) | `mcq` | 1 | 1 | 10 s |
| 2 | **Écoute** : on entend une forme → la personne (4 choix) | `mcq` (audio) | 1 | 1 | 10 s |
| 3 | **Vrai ou faux** : « نَكْتُبُ = nous écrivons » | `true_false` | 1 | 1 | 8 s |
| 4 | **Trie** : 6 formes à ranger en Passé / Présent / Impératif | `sort` | 1 | 0 (ne note rien) | 30 s |
| 5 | **Conjugue** : verbe + temps + personne → la forme (4 choix) | `mcq` | 2 | 1 | 10 s |
| 6 | **Associe** : 4 personnes ↔ 4 formes | `match` | 2 | 4 | 25 s |
| 7 | **La phrase du cours** : une phrase des leçons, le verbe en blanc (4 choix) | `fill_gap` | 2 | 1 | 15 s |
| 8 | **Le présent du verbe** : جَلَسَ → يَجْلِسُ (3 choix : u, i, a) | `mcq` | 2 | 1 (carte verbe) | 10 s |
| 9 | **Construis la forme** : début + racine + fin, en étiquettes | `build` (nouvelle variante) | 2–3 | 1 | 15 s |
| 10 | **Écris la forme** au clavier arabe | `typing` | 3 | 1 | 25 s |
| 11 | **Remplis le tableau** : 3 à 5 cases vides | `fill_table` | 3 | 3–5 | 40 s |
| 12 | **Repère l'erreur** : un tableau de 5 lignes, une forme est à la mauvaise personne | `spot` (variante tableau) | 3 | 5 | 20 s |
| 13 | **Mémory** : paires personne ↔ forme | `memory` | moment ludique | 0 (ne note rien) | 40 s |

Règles :
- Une séance mélange les exercices de son niveau (jamais deux fois de suite le même) ; le Mémory n'apparaît qu'en
  fin de séance, au plus une fois, si le temps le permet.
- Écrans à **coder en plus** : la variante « étiquettes » de `build` (début / racine / fin, l'app assemble la
  forme) et la variante « tableau » de `spot`. Tout le reste existe déjà dans le lecteur d'exercices.
- Les exercices 7 (phrase du cours) ne prennent que des phrases **déjà publiées et relues** des leçons, où une seule
  personne est possible (sujet ou interlocuteur explicite, comme `أَيْنَ تَذْهَبُونَ يَا إِخْوَانُ؟`).

## 5. La durée d'une séance : 5 minutes au plus

- La **Conjugaison du jour** est un bloc de **5 minutes au plus** (`CONJUGATION_DAILY_SECONDS = 5 * 60`), calculé
  comme les blocs du vocabulaire (12 min) et de la grammaire (8 min) : cartes en retard d'abord, puis nouvelles
  cartes (5 au plus par jour), jusqu'à remplir le budget avec les durées du § 4 (plus 8 s par erreur).
- **Garde-fou** : si une séance dépasse quand même 5 minutes réelles (temps d'étude compté par `StudyClock`), elle
  s'arrête à la fin de l'exercice en cours ; ce qui reste reste pour plus tard.
- Dans **« Tout réviser »** (23 décembre), les formes du jour se mélangent aux mots et aux points de grammaire : toutes celles du bloc,
  sans les deux jeux, et sans l'arrêt à 5 minutes (`ConjugationPlanner.fullSession`, `docs/charge-revisions.md`).
- **Réviser plus**, comme pour le vocabulaire et la grammaire : à la fin, « Réviser les N autres formes du jour ›»
  lance un nouveau bloc de 5 minutes au plus ; « S'entraîner sur ce verbe » propose Courte (2 min), 5 min ou
  10 min.

## 6. Le contenu juste à 100 % (règle n° 1)

- Les tableaux sont **calculés par un outil** à partir des règles de chaque famille, puis **recoupés avec toutes
  les formes déjà présentes dans les leçons** ; chaque écart est vérifié à la main ; les verbes particuliers sont
  marqués à la main ; relecture par des relecteurs indépendants (`relecteur-arabe`).
- Les formes sont **toujours vocalisées** (sans voyelles, كتبت vaut quatre personnes).
- **Formes identiques à deux personnes** (تَكْتُبُ = « tu (un homme) » et « elle » ; تَكْتُبَانِ = « vous deux »
  et « elles deux ») : dans « Qui fait l'action ? », « Écoute » et « Vrai ou faux », soit on ne les donne pas, soit
  toutes les personnes justes sont acceptées ; jamais une bonne réponse refusée.
- Les étiquettes françaises disent toujours qui : « vous (des hommes) », « vous (des femmes) », « vous (deux) ».
- Au clavier (exercice 10) et dans le tableau (11), les voyelles sont **obligatoires seulement quand les lettres
  ne suffisent pas** à distinguer la personne (كَتَبْتُ / كَتَبْتَ / كَتَبْتِ / كَتَبَتْ, champ `harakat`) ;
  sinon elles sont facultatives, avec une remarque si elles sont fausses.
- Les mauvaises réponses proposées sont de vraies confusions (même verbe, autre personne ou autre temps) ; aucune
  n'est une forme juste pour la question posée.

## 7. Étape 1 : les tableaux (fait le 17 décembre)

- **Les verbes** : tous les éléments `w:…` des Tomes de Médine (tomes 1 à 4) dont la traduction commence par
  « il … » et qui sont un passé « il » : **609 verbes** (mesures I à XI, quadrilitères `فَعْلَلَ`, `تَفَعْلَلَ`,
  `اِفْعَلَلَّ`), chacun relié à son élément et au chapitre où il est présenté. Les cours bonus (`sarf-1`,
  `sarf-2`, `ajroumiya`) ne sont pas inclus pour l'instant.
- **L'outil** `tools/conjugaison.py` calcule les 31 formes à partir du passé et du présent « il » et de la famille
  (règles du tome 2, cours 26 à 31 : creux, doublé, assimilé, défectueux, lafīf, hamza et son support ; mesures
  augmentées ; deux hamzas qui se suivent au début, la seconde sans voyelle, donnent une voyelle longue : `آ` ou `أُو`,
  « je donne » se dit `أُوتِي`) et écrit `app/src/main/assets/content/ar/conjugaison.json` (`--ecrire`). Le présent « il » vient de
  la note de l'élément (« Présent : … »), de la règle de la mesure pour les verbes augmentés, ou de
  `tools/conjugaison_verbes.json` (présents de la mesure I sans note, recoupés avec le contenu et au dictionnaire ;
  verbes exclus : impersonnels `وَجَبَ`, `جَازَ`, `حَانَ`, `أَمْكَنَ`, `اِنْبَغَى`, et les verbes de commencement
  `طَفِقَ` et `شَرَعَ` (« il a commencé à », seulement au passé dans ce sens) ; sans impératif : `كَادَ`, `أَوْشَكَ`,
  `وَدَّ` et 25 verbes dont le sujet est une chose ou qui disent un état (`اِنْكَسَرَ`, `غَرَبَ`, `سَالَ`, `تَمَّ`,
  `جَمُلَ`, `شَاءَ`…) ; un second présent juste est une variante (`شَمَّ` : `يَشُمُّ` et `يَشَمُّ` avec `شَمِمْتُ` ;
  `طَبَخَ` : `يَطْبُخُ` et `يَطْبَخُ` (`يَطْبِخُ`, publié en v0.1.945, était faux : corrigé à l'étape 3), `حَلَبَ`, `قَاسَ`, `اِسْتَحْيَا` : `يَسْتَحِي`…).
- **Orthographe retenue** (celle du contenu de l'app) : la voyelle puis la shadda ; l'alif de liaison avec sa
  voyelle (`اُكْتُبْ`) ; `جَاءُوا` (variante `جَاؤُوا`) ; `قَرَؤُوا` (variante `قَرَءُوا`) ; l'impératif du doublé
  `رُدَّ` (variante `اُرْدُدْ`) ; `اِسْأَلْ` (variante `سَلْ`) ; `اِئْتِ` ; `آكُلُ`. Les variantes sont des réponses
  acceptées, jamais refusées.
- **Contrôles** : (1) les tableaux du contenu (lignes « pronom + forme » des astuces et des `fill_table`) :
  764 formes identiques, aucun écart de conjugaison (les écarts restants sont des passifs, des subjonctifs ou
  d'autres verbes) ; (2) toutes les formes cherchées dans le contenu (`--controle`) : environ 3 100 retrouvées
  telles quelles, les autres écarts relus (autres mots aux mêmes lettres) ; (3) trois relectures indépendantes (corrigé : l'impératif `أَيْقِظْ`, l'impératif `أَرِ` de `أَرَى`, le passé
  `وَدِدْتُ`, des mesures et des racines mal étiquetées ; ajouté : des seconds présents et des verbes sans impératif) ;
  (4) `validateContent` vérifie le fichier (`core/.../conjugation/Conjugation.kt`).
- **Pas de traduction française de chaque forme** : 610 verbes conjugués en français feraient trop d'erreurs
  possibles ; l'app dira la personne (« nous », « tu (une femme) ») et le sens du verbe (« écrire »).

## 8. Étape 2 : la consultation (22 décembre)

- **Réviser › Conjugaison** (`ui/conjugation/ConjugationTab.kt`) : les verbes appris (ceux dont l'élément a sa carte
  de révision), dans l'ordre du parcours ; recherche en français, en arabe, ou par une forme conjuguée (`يكتبون`).
  Pas encore de pastille ni de « Conjugaison du jour » : elles viennent avec les cartes, à l'étape 3.
- **Le tableau** (`ui/conjugation/VerbSheet.kt`) : une feuille glissante (et non un écran à part comme sur la
  maquette) pour s'ouvrir de partout sans quitter la leçon. Une ligne par personne ; ce qui marque la personne est en
  couleur ; toucher une forme la fait entendre (voix du téléphone tant que les formes ne sont pas enregistrées,
  étape 4) ; les seconds présents et impératifs justes sont montrés (« aussi … »).
- **Les liens** « Voir la conjugaison » : carte d'un verbe (Réviser › Vocabulaire) et bulle d'un verbe dans un
  dialogue ; la forme touchée est montrée même si sa leçon n'est pas faite. Le verbe d'un mot de dialogue est retrouvé par son analyse et ses lettres (`ConjugationIndex.ofGloss`) :
  les verbes au passif, sans tableau (`لَيْسَ`, `يُمْكِنُ`…) ou douteux n'ont pas de lien.
- **« pas encore vu »** (`ConjugationUnlock`) : une forme s'ouvre une fois faite la leçon qui l'enseigne, ou une
  leçon plus avancée du parcours. Passé : « il » d'emblée, « elle » avec `medine-t1.l12.grammar-2`, le reste avec
  `medine-t2.l02.grammar-4` ; présent : `medine-t2.l11.grammar-4` ; impératif : `medine-t2.l14.grammar-2` ; puis la
  leçon de la famille (tome 2, cours 26 à 29) pour les formes dont elle change les lettres. Un verbe augmenté qui se
  conjugue comme un verbe sain (`حَاوَلَ`) n'attend pas sa famille. Sous le tableau, une phrase dit quelle leçon
  ouvrira les formes grisées.
- `conjugaison.json` est lu juste après le cours (`ContentRepository.conjugations`), pour ne pas retarder le démarrage.

## 9. Étape 3 : l'entraînement (22 décembre)

Moteur (`core/.../conjugation/`, testé sur les 609 verbes par `ConjugationTrainingTest`) :

- **`ConjugationDeck.kt`** : les cartes. Clés définitives : `conj:<famille>:<temps>:<personne>`
  (`conj:salim:present:anti`) et `conj:<élément>` pour le présent d'un verbe (`conj:w:jalasa`) ; sorte de carte
  `CardKind.CONJUGATION`. Le passé d'un verbe comme `وَصَلَ` se conjugue comme un verbe sain : il est dans la famille
  « sain ». Les verbes augmentés comptent dès que la leçon de leur mesure est faite (`MEASURE_LESSONS`). `رَأَى` et
  `وَقَى` (impératif d'une seule lettre) restent hors des cartes « terminaison ». En tout : 169 terminaisons.
- **`ConjugationExercises.kt`** : les 13 exercices du § 4. Une personne à qui la forme convient aussi n'est jamais
  proposée comme mauvaise réponse ; « Vrai ou faux » dit « `نَكْتُبُ` va avec « nous » » ; « Trie » ne note rien
  (reconnaître le temps ne prouve pas qu'on sait la personne) ; « La phrase du cours » reprend 261 phrases à trou déjà
  publiées dont tous les choix sont des formes d'un même verbe ; « Construis la forme » écarte les formes où la
  terminaison se fond dans le verbe (`سَكَنَّ`, `مِتُّ`) ; « Écoute » attend une voix arabe et des choix aux lettres
  différentes ; `هُمَا` n'est pas dans le tableau à remplir (il vaut deux personnes).
- **« Le présent du verbe »** : les mauvais présents viennent de `wrongPresents` (`conjugaison.json`), calculés par
  l'outil puis relus par deux relecteurs. Tout présent attesté, même rare, a été retiré des mauvaises réponses
  (`faux_present_exclu`, `faux_presents: false` dans `tools/conjugaison_verbes.json`) : 268 verbes ont l'exercice.
- **`ConjugationPlanner.kt`** : les séances. Bloc du jour : cartes dues, puis 5 nouvelles au plus (3 terminaisons pour
  2 présents ; une carte nouvelle passe deux fois), 300 s estimées au plus. « Réviser plus » : les autres formes dues,
  sinon de nouvelles cartes et les plus fragiles. Séance d'un verbe : 2, 5 ou 10 minutes. Jamais deux fois de suite le
  même exercice ; un tri au milieu et un Mémory à la fin s'il reste du temps.
- **`ConjugationGrader`** : une carte pas encore due ne s'enregistre que ratée ; une paire ratée vaut `HARD` ; chaque
  case d'un tableau a sa note ; « Repère l'erreur » raté ne touche que la ligne fausse.
- **Les barres** d'un verbe : son présent et les terminaisons de sa famille déjà travaillés.

App : `ui/conjugation/ConjugationSession.kt` (séance, arrêtée après l'exercice en cours quand le temps est écoulé, au
plus une minute comptée par écran ; à la fin, « À retenir » liste les formes ratées), `ConjugationTab.kt` (bandeau,
« Réviser les N autres formes », pastilles), `VerbSheet.kt` (« S'entraîner sur ce verbe », depuis Réviser seulement).
Champs d'écran réservés à cet entraînement, refusés dans les cours par la validation : `listen` (question), `labels`
(spot), `parts` (build). Le temps d'étude a une quatrième sorte (`conjugationMillis`), et les cartes entrent dans la
sauvegarde comme les autres ; la conjugaison compte dans la série des révisions, pas dans les missions des badges.

## 10. Étape 4 : les voix (22 décembre)

- Toutes les formes des tableaux (17 152 formes différentes, dont 766 déjà enregistrées avec les leçons) ont leur audio :
  `Conjugations.recorded`, voix par défaut du cours (`m1`), même fabrication que les autres (`docs/comprehension-orale.md`
  § 5). Les variantes (« aussi … ») sont écrites, jamais lues : pas d'audio. Coût : environ 163 000 caractères, dans le
  million gratuit du mois ; poids : environ 60 Mo de plus dans l'APK.
- L'exercice « Écoute » ne dépend plus de la voix du téléphone quand toutes les formes des verbes appris sont
  enregistrées (`canListen`, `ConjugationSession.kt`). Restent lues par le téléphone : les phrases à trou des leçons.
- Contrôle (`generate_audio.py --suspects --refaire`) : 412 mots seuls beaucoup trop longs ou courts, ou avec un blanc au
  milieu, refaits (surtout des formes conjuguées, quelques mots des leçons et des dialogues). Durées et blancs sont
  mesurés ; personne n'a écouté les 17 152 formes une à une.
- Une forme corrigée dans `conjugaison.json` donne un nouveau nom de fichier : relancer `audioManifest`, puis
  `generate_audio.py` et `--nettoyer`. `validateContent` signale les formes sans audio (avertissement).

## 11. Les étapes

1. **Les tableaux** (fait, § 7) : données et outil, recoupement, relecture.
2. **La consultation** (faite, § 8) : l'onglet Conjugaison, « Mes verbes », le tableau d'un verbe, les liens depuis la carte
   d'un mot et la bulle d'un dialogue.
3. **L'entraînement** (fait, § 9) : les cartes, les 13 exercices, la séance du jour de 5 minutes et « Réviser plus ».
4. **Les finitions** (fait, § 10) : audio des formes (voix Google), pas de badges (pas demandés).
