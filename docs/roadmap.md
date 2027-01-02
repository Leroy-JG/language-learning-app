# Feuille de route

## Phase bêta (depuis le 12 décembre)

L'app est considérée comme finie : l'utilisateur la teste et la fait tester par d'autres personnes.

- **Ce qui compte maintenant :** les retours des testeurs (bugs, erreurs de contenu, ce qui gêne ou manque).
  Chaque retour est vérifié, corrigé par une petite modification relue, puis publié (lien de l'APK).
- **Compiler quand le dépôt est privé :** GitHub refuse de démarrer les compilations tant que les 2 000 minutes gratuites du mois sont
  épuisées (299 compilations en décembre, environ 7 minutes chacune) ; elles reviennent début janvier. En attendant, l'utilisateur rend le
  dépôt public le temps d'une compilation. `[skip ci]` dans le message d'un commit évite une compilation inutile (`workflow_dispatch` permet
  d'en lancer une à la main). **Dernière version publiée : 1042** (2 janvier : la fenêtre « J'avais bon » une seule fois, au premier tracé du cursus ; 1040 : la barre des voyelles longues et le point des lettres lourdes, les fenêtres de badges une par une ; 1037, 1er janvier au soir : `ر`, « un « r » roulé, comme en espagnol » ; 1035 : les manches ne disent plus qu'elles ont vingt questions, l'écran de la bouche refait, la fenêtre « J'avais bon », la prochaine leçon après la plus avancée ; 1032 : « L'alphabet arabe », nouveau nom de « Lire l'arabe », ses huit badges, des manches sans compteur ; 1031 : les prénoms à la française, les manches validées ou non, « Mes badges » dans ce cursus ; 1029 : l'arabe 2 points plus grand, « kitâboune » ; 1027 : « L'alphabet arabe » : les manches de 60 secondes, chaque lettre avec son propre son ;
  1025 : la journée de 3 h à 3 h, la fenêtre du jour des cours ; 1024 : « L'alphabet arabe » : chaque lettre sous toutes ses formes).
- **31 décembre :** la journée va de 3 h à 3 h du matin dans toute l'app, et les cours ont leur fenêtre du jour, comme « L'alphabet arabe »
  (`docs/charge-revisions.md`, dernière partie).
- **31 décembre, le soir :** 27 manches de 60 secondes dans « L'alphabet arabe » (trois jeux, vingt questions, un sablier, un record ; `docs/alphabet.md` § 13) ;
  alif dit « aaa » et non « na », wâw et yâ' leur consonne puis leur voyelle longue (§ 6) ; dix mots mieux prononcés (`آهِ` par la voix Algenib : celle de Charon y met un « m », et 86 autres lectures ne valent pas mieux).
- **31 décembre, tard :** tout l'arabe s'affiche 2 points plus grand (`docs/design.md`, « Comment écrire un écran »), et les mots arabes en lettres latines s'écrivent pour un
  Français dans toute l'app, « kitâboune », « -oune », « soukoûn », au lieu de « kitābun », « -un », « sukūn » (`docs/content-format.md` § 3 bis ; plus de 5 400 textes récrits, contrôlés en CI).
  Le 1er janvier, les prénoms et les noms propres aussi (« Yoûssouf », « Khâlid » : 7 033 textes), et « ss » entre deux voyelles. La lettre de la première
  carte de « L'alphabet arabe » est au milieu de son rond, sur un vrai Android aussi (`docs/design.md`).
- **1er janvier :** une manche de 60 secondes est validée, ou non : 8 bonnes réponses à l'écoute, 12 quand c'est du texte (`docs/alphabet.md` § 13) ; le bouton « Mes badges » est aussi dans « L'alphabet arabe ».
- **1er janvier, l'après-midi :** le cursus « Lire l'arabe » s'appelle **« L'alphabet arabe »** (choix de l'utilisateur) ; huit badges à lui, et ses leçons comptent dans les badges existants (`docs/badges.md` § 11) ; pendant une
  manche, plus rien ne compte les réponses. À regarder avec ses retours : si l'annonce de plusieurs badges d'affilée, le jour où l'on finit le chapitre 1, ne fait pas trop.
- **2 janvier :** dans toute l'app, une voyelle longue porte une barre au lieu de l'accent circonflexe (« noūn », sur le « u » seul), et les lettres lourdes un point dessous, dans leur nom comme dans les mots
  (« ṣād », « ḍḥā' », « ḍamma ») ; `ح` reste « ḥ » (« fatḥa »). 15 500 textes récrits, contrôlés en CI (`docs/content-format.md` § 3 bis).
  Plusieurs badges gagnés d'un coup : un appui à côté de la fenêtre n'en ferme plus qu'un (`docs/badges.md` § 6 ter).
  La fenêtre « J'avais bon » ne s'ouvre plus qu'au premier tracé vérifié de « L'alphabet arabe », une seule fois pour toujours, et dit « l'application » (`docs/alphabet.md` § 12, règle 30).
- **1er janvier, le soir :** sept retours sur « L'alphabet arabe » (`docs/alphabet.md` § 12, règles 26 à 29) : on dit comment une lettre se prononce, jamais comment elle ne se prononce pas ; l'élève ne sait pas qu'une manche a
  vingt questions, sauf s'il répond à toutes, et le badge « Vingt sur vingt » est secret ; l'écran de la bouche n'a plus ni légende ni puces, une carte par lettre ; l'écran « Chaque lettre compte » est retiré ; la prochaine leçon
  suit la plus avancée ; une fenêtre explique « J'avais bon » à la première lettre écrite de mémoire ; un `خ` bien écrit, à la pointe arrondie, n'est plus refusé.
- **Où arrivent les retours :** directement de l'utilisateur, ou par « Signaler un problème » (e-mail préparé dans
  l'app, avec la version, le téléphone et l'exercice en cours).
- **Dernières nouveautés avant la bêta (12 décembre) :** nouveau logo (lām au bec doré) et police Baloo 2, icônes
  des cours, temps d'étude, conditions d'utilisation (`LICENSE.md`).
- **Fenêtre de présentation d'une leçon (14 décembre) :** toucher une leçon dans Apprendre ouvre d'abord une fenêtre
  (type, titre, durée, étiquette « Fait » si terminée, « Chapitre N », titre du chapitre, une phrase `summary`,
  bouton « Commencer »). Les 190 phrases sont dans les `chapter.json` ; tout nouveau chapitre doit en avoir une
  (le validateur l'exige). Réviser › « ouvrir la leçon » reste direct.
- **Badges et bloc de révision du jour : codés (15 décembre).** 186 badges (178 alors), décisions et état dans `docs/badges.md`
  (§ 10 : ce qui est codé) ; bloc de révision du jour dans `docs/charge-revisions.md` ; maquettes dans `docs/maquettes/`.
- **Dialogues (15 décembre, en cours) :** répliques enchaînées, traduction décochée, une voix par personnage (Google Chirp 3 HD depuis le 16 décembre)
  (jamais deux fois la même dans un dialogue), intonation des questions, audios en Opus ; à venir : mots cliquables
  et fin des traductions entières à partir du tome 2. Plan, décisions et état : `docs/dialogues.md`.
- **Retours du 16 décembre (fait) :** plus de texte d'introduction avant les dialogues (tomes 2 à 4) ; une illustration
  de la scène en haut des dialogues des tomes 1 et 2 (`docs/dialogues.md` § 6) ; nouvelle sorte de leçon « Exercices »
  et ordre des leçons alterné (`docs/pedagogie.md` § 3 ter) ; Apprendre : une seule carte ouverte, coche de Loura sur un
  chapitre terminé, plus de durée totale du chapitre, plus de titres de parties, reprise après la leçon la plus avancée,
  bouton flottant « Leçon suivante », nom du cours raccourci, nouveau bouton des badges ; Réviser : la série des
  révisions y est passée, recherche dans la grammaire ; mots cliquables : pointillé toujours gris. Mots cliquables du tome 1 écrits
  ; puis (17 décembre) plus de traduction entière au tome 1, tous ses mots cliquables, leur audio enregistré ; illustrations
  refaites (profondeur, personnages de dos, tenues variées, vrais palmiers, scènes de pays tempérés).
- **Module de conjugaison (en cours) :** maquette validée et fonctionnement fixé (répétition espacée
  FSRS, cartes « terminaison » par famille et cartes « verbe », 13 exercices, séance du jour de 5 minutes au plus et
  « Réviser encore ») : `docs/conjugaison.md`. Étapes 1 (tableaux de 609 verbes), 2 (consultation) et 3 (entraînement : cartes, 13 exercices, conjugaison du jour, séance sur un verbe) faites. Étape 4 faite : toutes les formes enregistrées avec les voix Google (`docs/conjugaison.md` § 10).
- **« Loura ne répond pas » à la première leçon (24 décembre) :** le lecteur audio demandait à Android la liste des 28 501 sons ;
  Android la triait très lentement en bloquant tout l'écran (confirmé sur un téléphone virtuel, `docs/poids.md` § 1). La voix arabe du
  téléphone se charge aussi en arrière-plan.
- **« Loura ne répond pas » en ouvrant un défi ou une leçon (25 décembre) :** le même blocage, signalé de nouveau. Jusqu'à la version
  984, ouvrir **n'importe quelle** leçon lançait la liste des sons, à chaque lancement de l'app ; la version 986 ne le fait plus (vérifié
  sur le téléphone virtuel, en relevant ce que fait le fil de l'affichage pendant l'ouverture). Pour qu'aucune autre lenteur d'Android ne puisse figer
  l'écran : tout ce qui touche au son (voix enregistrées, voix du téléphone, bruitages) et la composition des révisions se font hors
  du fil de l'affichage ; les calculs des mots de même sens sont faits d'avance. **Règle : ne jamais lire un fichier, attendre un
  service d'Android ou parcourir tout le cours sur le fil de l'affichage.** Contrôle : `tools/essai-telephone/essai.py pile`.
- **Retours du 25 décembre :** carte d'un chapitre terminé entourée de vert, sans coche, anneau plein ; plus d'objectif écrit sur les
  défis, le premier s'ouvre sur une fiche qui explique la règle ; réglages « Mots par séance » et « Consignes des exercices » retirés
  (l'app décide ; « Vitesse de la voix » aussi, remplacé par une tortue à côté des mots, `docs/design.md` : `docs/charge-revisions.md`, `docs/content-format.md`).
- **Suite du 25 décembre :** la tortue n'a plus d'œil et son ralenti dure 5 % de plus. « Ma régularité » (`docs/regularite.md`) : la petite fenêtre se
  ferme par une croix, compte aussi « Ce mois » et montre le temps de révision depuis Réviser ; « Voir plus » ouvre un écran entier, un mois à la fois,
  où chaque jour est un trait de calame, vert pour les leçons et doré pour la révision.
- **App allégée de 157 à 119 Mo, sans rien perdre (24 décembre) :** sons et textes rangés chacun dans un seul fichier, code inutile des
  bibliothèques retiré ; elle s'ouvre aussi plus vite. Tout est dans `docs/poids.md`.
- **La note de correction ne se lit plus toute seule (24 décembre)**, à la demande de l'utilisateur (`docs/design.md`).
- **Badge « Oreille attentive » (24 décembre) :** il se donnait dès la première leçon ; il demande maintenant les dix compréhensions orales. Un
  badge gagné n'étant jamais retiré, ceux qui l'ont déjà le gardent.
- **Grande chasse aux bugs (22 décembre) :** les 29 784 écrans des cours affichés un à un, à plusieurs tailles d'écran et de texte.
  Corrigé : le chapitre ouvert et le changement de cours arrivent en haut ; la recherche de Réviser reste sous les yeux ;
  un autre mot juste (même traduction) est accepté à l'écrit et n'est plus proposé comme mauvais choix (`Meanings.kt`) ;
  une image qui évoque seulement un mot n'est plus une question (`iconExact`) ; plus de mot coupé (tableaux
  `TipTable.kt`, Ranger, Associer, Mémoire, galeries : `FitText.kt`) ; la case d'écriture n'est plus cachée par le clavier ;
  l'arabe aligné à droite ; police Baloo 2 sans encoches ; le son s'arrête quand on quitte l'app et l'écran reste allumé
  pendant une écoute ; les rappels sonnent dans les dix minutes.
- **Nouveau design (22 décembre) :** demandes de l'utilisateur et règles dans `docs/design.md`. Plus de pastilles ni de titres en
  majuscules colorées, encadrés au titre surligné, icônes dessinées à la place des emojis, coupe au lām, textes des
  réglages et de l'accueil raccourcis, médaillon de chaque leçon = le mot arabe qu'elle enseigne (`LessonArt.kt`), lieux
  variés dans les dialogues.
- **Fait (22 décembre) : 116 enregistrements refaits.** La voix disait « a » au lieu de « i » au début de mots à alif de
  liaison (« aʿtadhara » pour اِعْتَذَرَ). 112 ont été redemandés à la voix ; quatre formes conjuguées résistaient après douze prises
  (اِعْتَمَرَا, اِعْتَمِرَا, اِعْتَمَرْتُمْ, اِعْتَذَرْتُمْ) : leur début vient d'une forme voisine, dite par la même voix à la même hauteur, raccordé
  dans le silence du ت (`tools/voyelles_audio.py --raccord`). Vérifié avec `tools/voyelles_audio.py` (une mesure, pas une écoute).
- **Fait (23 décembre) : dernière relecture complète du contenu, demandée par l'utilisateur.** Lus en entier : les règles, les
  fiches de vocabulaire, les vrai / faux et les explications d'exercices de tous les cours, et les formes de base des 609 verbes.
  Contrôlés par programme : les voyelles de tout l'arabe, les cas après les particules, les versets, l'analyse des mots des
  dialogues, les genres et les pluriels. Une centaine de textes corrigés : impératifs à damma (اُدْعُوَنَّ, اُكْتُبَنَّ), voyelle de trop
  sur l'alif de liaison au milieu d'une phrase, mauvaise place d'une voyelle dans une explication (« la lettre avant la
  dernière »), citations arabes coupées, « alif » toujours au masculin. Le même jour, seconde partie : toutes les phrases des
  exercices et des dialogues lues une à une avec leur traduction, dans les sept cours ; environ 200 écrans corrigés (français mot
  à mot, traduction incomplète, « aller » sans lieu, lettres d'un seul mot séparées, majuscules quand on parle d'Allah), plus
  28 501 enregistrements contrôlés. Puis les 4 700 questions (arabe et français) lues avec leur bonne réponse : trois
  questions fausses corrigées dans l'examen de Morphologie 2 (la mesure de `جَوْرَبَ` n'est pas la mesure à laquelle il est rattaché).
  Un seul mot pour le cas d'un verbe dans tous les cours : nominatif, accusatif, jussif (plus d'« indicatif » ni de « subjonctif »).
  Puis lus en entier : les 1 542 tris (chaque carte dans sa colonne), les 1 526 « touche le mot » et les 273 questions à
  plusieurs réponses avec leurs mauvaises réponses ; aucune erreur de classement. Sept exercices refusaient une forme permise
  par les grammairiens (`فُتِحَ الْمَكْتَبَةُ`, `مُنْذُ أُسْبُوعَانِ`, `لَا مُسْلِمُونَ`) : corrigés. Un nom cité seul porte son tanwin
  (`عَيْنٌ`, `وَزْنٌ`) ; la hamza de liaison porte sa voyelle au début d'une phrase, d'un choix ou d'une carte, jamais au milieu.
  Les mauvaises réponses des exercices à trous sont contrôlées par programme, et lues pour les familles à risque
  (accord du verbe, exception, condition, `إِنَّ` / `أَنَّ`, particules proches, formes d'un même mot).
  Les 2 682 questions à réponses françaises sont toutes lues avec leurs mauvaises réponses : aucune mauvaise réponse
  acceptable, une dizaine d'énoncés précisés. Cette lecture a fait trouver une vraie faute, passée inaperçue avant : au présent
  `يَضَعُ`, c'est le `ض` qui porte la fatha, et non le `ع` (tome 2, chapitre 25). Toutes les affirmations du même genre ont donc
  été vérifiées par programme contre les mots cités, puis lues : voyelle annoncée d'une lettre (1 300 phrases), « présent de,
  pluriel de, participe de… » (764), cas annoncé et fin du mot (2 918), mesure (305), nombres en français et en arabe (885), genre
  annoncé (307), négation et question (14 975 phrases avec leur traduction), traduction des 5 151 bulles de mots des dialogues :
  rien d'autre de faux. « 2ᵉ lettre » est devenu « 2ᵉ lettre de la racine » quand le mot commence par une lettre ajoutée.
  Ordre des mots : 877 exercices (« remets dans l'ordre » et phrases à écrire) refusaient un ordre juste et de même sens ;
  1 329 réponses ajoutées, relues une à une, avec une seule règle partout (`docs/content-format.md` § 9.6).
- **Fait (24 décembre) : seconde vérification du contenu, demandée par l'utilisateur** (« pareil, règle d'or, pas d'erreur »), avec des
  moyens différents de la première. Le contenu a été comparé à des sources extérieures : 23 264 formes arabes à un lexique arabe-anglais
  fondé sur Hans Wehr (deux fautes : `خَرِّيجٌ` pour `خِرِّيجٌ`, `شَبَعٌ` pour `شِبَعٌ`), 18 739 formes conjuguées à un conjugueur indépendant (une
  faute : `أُؤْتِي` pour `أُوتِي`), 3 258 prononciations écrites aux voyelles de l'arabe, 10 704 mots français à un dictionnaire et tous les textes
  à un correcteur de grammaire (rien), 717 pluriels au même lexique (une correction : `حَجَّاتٌ`, pluriel de `حَجَّةٌ`). Lus en entier : les 2 415 exercices à trous avec leurs mauvaises réponses (trois étaient justes
  aussi : remplacées) et les 3 228 phrases qui affirment une règle sans exception (une vingtaine nuancées : « les couleurs n'ont pas de
  tanwin » oubliait `بُنِّيٌّ`). Dans Réviser, deux mots de même sens ou de sens voisin ne sont plus
  jamais proposés ensemble : 16 paires de synonymes et 18 paires de mots voisins ajoutées (champ `near` : tenus séparés, mais ni affichés
  comme synonymes ni acceptés l'un pour l'autre, comme `دُكْتُورٌ` et `طَبِيبٌ`), et deux mots qui ont un synonyme en commun sont séparés
  (`Meanings.kt`).
  Un contrôle de grammaire par programme a passé les 31 651 phrases arabes de l'app (sans les mauvaises réponses) : chaque génitif et
  chaque accusatif doit avoir une raison dans la phrase, le mode de 9 068 verbes au présent, les accords du démonstratif, de l'adjectif et
  du verbe, la personne et le temps de 2 798 traductions : aucune faute. Dans les phrases à écrire, 129 exercices acceptent une autre
  réponse juste (`هَلْ` ou `أَ`, `سَ` ou `سَوْفَ`, `مَا` ou `لَمْ`) ou disent ce qui est attendu (`docs/content-format.md` § 9.7).
  Un relecteur indépendant a relu la liste des corrections : il a trouvé un défaut que je venais d'introduire (des mots sans rapport acceptés
  dans une saisie, comme `عَمِلَ` pour « un verbe »), corrigé avant toute publication et tenu par un test.
- **Fait (24 décembre) : troisième vérification, audios compris, demandée par l'utilisateur** (« es-tu sûr de ce que tu as corrigé ? »).
  - **Les corrections des deux premières** : les 1 192 mots changés recomparés au lexique et les 1 589 textes changés relus par un autre
    modèle (Gemini, gratuit), à qui l'on glissait des fautes exprès (35 trouvées sur 46) : aucune correction fausse.
  - **Les 10 131 exercices à choix refaits à l'aveugle**, sans voir les réponses : 9 005 par un autre modèle (`tools/second_lecteur.py`),
    les 1 126 derniers (Morphologie 1 et 2, révisions et défis du tome 4) par l'assistant qui corrige l'app, donc avec moins
    d'indépendance. Aucune bonne réponse n'est fausse. Trouvés en chemin : `طُلَّابٌ كُلُّهُمْ` (tome 4, chapitre 15 : `كُلُّهُمْ` ne renforce qu'un nom défini, donc `الطُّلَّابُ`), « substitut du
    verbe » pour « du sujet » (neuf textes d'Al-Ajroumiya), « tout autre chose que » pour « toute autre chose que », deux réponses affichées
    sans leur sujet, et 38 questions qui parlaient d'une phrase absente de l'écran (« dans ce verset », « la phrase 2 ») : elles la
    redonnent, car Réviser mélange les questions. Contrôle ajouté par programme : le nominatif là où la phrase exige un autre cas (31 749
    phrases) : rien.
  - **Les phrases à écrire en arabe** : 250 questions tirées au hasard, répondues sans voir les réponses. L'app refusait 24 réponses justes
    (« Il a peur de moi » : `يَخَافُنِي` accepté, pas `يَخَافُ مِنِّي`). Les 1 790 phrases ont été lues une à une et 1 973 réponses ajoutées dans
    611 questions : les mots de même sens que l'app enseigne (`خَلْفَ` et `وَرَاءَ`), les autres tournures, « il y a » avec `هُنَاكَ` ou
    `يُوجَدُ` (règle : `docs/content-format.md` § 9.7, outil `tools/variantes_saisie.py`). Trois exercices disent maintenant quel mot
    employer. Second essai sur 110 questions d'un autre genre (répondre à une question en arabe) : 6 réponses justes refusées, corrigées. Une faute trouvée en chemin : `عِنْدَهَا ثَلَاثَةُ أَبْوَابٍ` était accepté pour une école, alors qu'on dit `لَهَا`.
  - **L'interface** : les 31 textes arabes, les 480 textes français, les 80 images et les 178 badges relus : rien à corriger.
  - **Les 28 501 sons écoutés** (`tools/ecoute/`, `docs/comprehension-orale.md` § 5) : la voix de Google lisait mal environ 1 600 mots seuls sur 26 000,
    surtout des formes rares de conjugaison lues comme un mot courant (`وُلِدْتَ` dit « walidta », `فَهِّمِي` sans son doublement) ; dans 700 cas,
    une voyelle ou un doublement était faux. Refaits, jusqu'à huit prises par mot. Aussi : 11 mots saturés, le `و` muet de `عَمْرٌو` prononcé
    dans quatre sons, et un blanc de 0,1 à 1 seconde au début de 7 697 sons (le mot semblait en retard), coupé sans recompresser. Les phrases sont
    lues fidèlement : sur 981 écoutées à l'aveugle par Gemini, 930 sont écrites lettre pour lettre ; les 51 autres, départagées par le modèle
    d'écoute, n'ont donné que cinq sons à reprendre. Au dernier contrôle, deux
    écoutes complètes avec un modèle réappris entre les deux ne signalent ensemble que 51 mots sur 25 944 (0,2 %), dont 24 pour une voyelle
    ou un doublement ; chacune seule en signale 180 à 280, surtout des hésitations du juge. Huit mots que leur voix ne savait pas dire
    sont dits par une autre (`tools/ecoute/voix-de-rechange.json`). Le soir, une troisième
    écoute par Gemini de ces mots et un dernier passage n'en laissent que neuf douteux, essayés avec quatre autres voix sans mieux
    (`نِيُويُورْكَ`, `حَاجٌّ`, `فَهِّمْنَ`, `فَهَّمْتِ`, `اِضْطَرِبُوا`, `اللَّهْوِ`, `اِبْيَاضَّا`, `آهِ`, `الْفِعْلُ الْمُضَعَّفُ` : `tools/ecoute/a-refaire.json`). 799 488 caractères
    envoyés en décembre, plafond 900 000.
  - **La relecture indépendante de tout le reste (24 décembre au soir)**, demandée sans attendre : trente-cinq relecteurs séparés, d'un autre
    modèle, qui ne voyaient ni les solutions ni mes corrections. Les 7 800 exercices sans choix (phrases à écrire, à remettre en ordre, mots à
    toucher, cartes à ranger, analyses, tableaux, associations) refaits à l'aveugle ; les 28 100 textes (règles, explications, fiches,
    dialogues, écoutes, titres et résumés) relus avec 653 fautes glissées exprès pour mesurer leur attention : 592 retrouvées (91 % ; 96 % dans
    les règles, 97 % dans les fiches et les dialogues). Les 1 126 exercices à choix que l'assistant avait refaits lui-même l'ont été aussi. Aucune bonne réponse fausse, deux discutables (reprises) ; 45 signalements dans les textes, tous vérifiés un par un. Corrigés : une carte avec `هِنْدٌ يَكْتُبُ` pour
    `هِنْدٌ تَكْتُبُ`, « le premier `لْ` » de `فَعْلَلَ` (il a une fatha), « le `ل` doublé » de `تَلَقَّى` (c'est le `ق`), la définition du sujet
    (`يَقَعُ مِنْهُ الْفِعْلُ`), `زَيْدٌ خَارِجَ الْبَيْتِ` (complément de lieu), quelques formules arabes du professeur mal vocalisées, et une trentaine
    de consignes ou d'explications ambiguës. Les réponses justes encore refusées : 1 400 réponses écrites et 100 ordres de mots ajoutés, surtout le
    pronom sujet, facultatif (`أَنَا سَلَّمْتُ` ou `سَلَّمْتُ`). Trois changements du moteur : une remise en ordre peut laisser le pronom de côté, « la joie »
    accepte `الْبَهْجَةُ`, et deux synonymes ne peuvent plus se trouver dans la même association (contrôlé, sept associations refaites).
- **Fait (25 et 26 décembre) : quatrième vérification, demandée par l'utilisateur** (« refais une vérif de toute l'app, passe en revue tout »). Les trois
  premières avaient surtout refait les exercices ; celle-ci a cherché ce qu'elles pouvaient manquer. 1 469 écrans ou cartes changés, aucune bonne
  réponse fausse trouvée.
  - **Les 18 099 explications des corrections lues une par une** par des relecteurs indépendants à qui l'on demandait de juger chaque affirmation au mot
    près : 555 réécrites. Des explications échangées exprès mesuraient leur attention : 273 retrouvées sur 276. Un modèle gratuit (Gemini) les avait lues
    avant : il voit une explication qui parle d'un autre exercice, pas une cause mal dite. Trouvés : la mauvaise cause d'un cas (« au génitif, car c'est
    le premier terme de l'annexion » pour un mot après `فِي`), des règles trop larges (« après `مَا`, on met le passé »), la mauvaise lettre doublée,
    et une contradiction : 75 explications disaient « le sujet peut passer avant le verbe », alors que le cours enseigne le contraire.
  - **Les 3 472 fiches de leçon et les notes des 2 831 cartes**, lues de la même façon : environ 220 précisées, 118 fautes glissées retrouvées sur 126.
    Presque toujours une règle dite sans réserve qui a une exception courante (le `نَّ` d'insistance, l'impératif sans hamza, `رَضِيَ`), une forme donnée
    pour plusieurs personnes, un nom collectif traduit au singulier. Trois vraies fautes : un renvoi à un réglage retiré la veille, `جَعَلَ` (43:19) dit
    « verbe de transformation » alors que le tome 4 le traduit par « considérer », et deux tableaux qui refusaient `اِشْمَأْزِزْ` et `اِقْشَعْرِرْ`.
    Les 3 472 fiches ont ensuite été **lues une seconde fois, plus lentement, par seize autres relecteurs** (123 fautes glissées sur 128
    retrouvées), avec les présentations des chapitres : plus de faute de langue, une centaine de phrases rendues plus exactes (`سَوْفَ` dit le
    futur, pas « bientôt » ; le tāʾ du féminin est obligatoire avec le pronom « elle », pas avec « elles »).
  - **Les 4 585 notes des mots cliquables des dialogues** : aucune erreur (96 fautes glissées sur 96 retrouvées) ; le cas annoncé de 3 843 noms et la personne
    de 1 768 verbes concordent avec le mot écrit. Les versets cités dans plusieurs chapitres (52) et les pluriels annoncés (157) ont été comparés.
  - **Les corrections elles-mêmes** ont été relues, en avant / après, par des relecteurs qui ne les avaient pas faites (60 fautes glissées sur 60 retrouvées).
  - **Ce que l'app affiche vraiment** : les réponses étant mélangées, 42 explications désignaient une réponse par une place fausse (« la deuxième
    phrase ») ; 267 traductions affichées sous la bonne réponse traduisaient la question ; 50 exercices où la voyelle est tout l'enjeu l'exigent
    maintenant ; 310 réponses justes ajoutées (« ce / c'est » avec `هٰذَا` ou `ذٰلِكَ`, l'accusatif après `بِكَمْ`), 20 réponses fausses ou trop vagues retirées.
  - **Contrôles par programme jamais faits** : les 30 674 passages arabes revocalisés à l'aveugle par deux modèles (aucune faute de voyelle), les mots
    exigés avant d'avoir été vus, les questions qui contiennent leur réponse, 274 phrases sur une lettre doublée, les 28 501 sons présents, les 444 consignes et les 209 étiquettes
    d'analyse écrites en arabe et en français (une corrigée : `هَلْ … أَمْ`, alors que `أَمْ` va avec la hamza), et le nom français de 150 termes
    de grammaire dans tous les cours : 75 textes disaient « attribut » pour « prédicat », « suffixe » pour « pronom collé », « remplaçant » pour
    « substitutif », des mots que l'app n'explique pas. Aussi : quelque 800 nombres annoncés (« trois conditions ») comparés au tableau ou aux exemples qui suivent, et
    une cinquantaine de fautes courantes de l'arabe moderne cherchées dans tout l'arabe de l'app (rien). Cinq
    règles de plus dans `tools/controle_textes.py` (une réponse désignée par sa place, une traduction qui n'est pas celle de la réponse, un renvoi aux
    Paramètres, un tableau de conjugaison qui refuse une forme juste, un terme de grammaire venu d'un autre manuel).
  - **L'app elle-même** : l'essai complet sur un téléphone virtuel (Android 8) et cinq séries de 1 500 touches au hasard, sans plantage ni blocage.
  - **Laissé tel quel, au choix de l'utilisateur** : 44 questions des défis des tomes 3 et 4 demandent le sens d'un mot que l'app n'a jamais montré (« tout
    poser », repris des quiz du professeur).
- **Fait (26 décembre) : la bonne réponse ne se devine plus à sa longueur**, demandé par l'utilisateur en deux fois (« un peu corriger ça sans tout
  faire bouger ou te tromper », puis « harmonise un peu les longueurs […] le but est que l'user ne se dise pas qu'il doit cliquer sur la réponse la
  plus longue à chaque fois pour gagner »). 980 questions : la bonne réponse raccourcie (le détail est dans l'explication) ou une mauvaise étoffée ;
  rien d'autre n'a changé (mêmes questions, même bonne réponse, même nombre de choix).
  - **Mesure** : choisir toujours la plus longue réponse gagnait 60 % des questions, 44 % maintenant, 35 % au hasard. Quand une réponse dépasse
    nettement les autres, c'était la bonne 8 fois sur 10 ; c'est maintenant presque toujours une mauvaise (réponses en arabe : une fois sur trois).
  - **Vérifié** : refaites à l'aveugle par des relecteurs, 954 réponses prévues sur 958 (les 4 autres : un texte qui leur manquait, un point propre au
    professeur, deux mauvaises réponses défendables, réécrites) et 70 questions piégées exprès sur 71 repérées ; avant et après relus par d'autres (40 fautes
    glissées sur 42), une trentaine de réponses rendues plus exactes.
  - **Laissé** : sept questions aux réponses très courtes (« un nom », « un verbe », « une particule »). `tools/controle_textes.py` empêche le retour.
- **Fait (22 décembre) : textes des cours débarrassés des notes de travail** (environ 400 textes, dans tous les cours). Plus de
  « diapositive 14 », de « page 16 » ni de « le professeur ne le traduit pas » : un texte s'adresse à quelqu'un qui n'a que l'app. Une
  douzaine de renvois à un mauvais chapitre corrigés (dans Morphologie 2, « chapitre 1 » pour « révision 1 »), et le nom d'action de la mesure
  `اِفْعَوَّلَ` rétabli avec sa shadda (`اِفْعِوَّالٌ`). `tools/controle_textes.py --strict` empêche leur retour (CI).
- **Corrigé (23 décembre) : des mots arabes affichés à l'envers.** Dans environ 550 textes, des lettres ou des mots arabes séparés par une
  simple espace (`{ar|ك} {ar|ت} {ar|ب}`, `{ar|اِسْمِي} {ar|مُنِيرٌ}`) suivaient le sens du français : la racine de كَتَبَ se lisait « ب ت ك ». Ils
  forment maintenant un seul passage, lu de droite à gauche (`Markup.parse`, test compris), et une racine ne se coupe plus en fin de ligne.
  Même jour, seconde relecture des textes : « verbe doublé » réservé aux racines à deux lettres identiques, `هَيْنَمَ` (son `ي` est ajouté), renvois à
  « la phrase 8 » quand rien n'est numéroté, dernières notes de travail. Trois nouvelles règles dans `tools/controle_textes.py`.
- **Fait (23 décembre) : les choix de design de l'utilisateur.** Sept éléments décidés sans lui, avec des options tirées du logo :
  bouton au bec doré, encres de manuscrit pour les sortes de leçon, barre du bas au point de calame, 85 images des mots redessinées
  (sans contour ni visage), trait de Réviser ; l'écriture arabe et le panneau de correction restent (`docs/design.md`).
  Puis sept petits choix : bruitages de bois et de plume, chemin des leçons allégé, haut-parleur en rond plein, petite jauge en trait ; la
  barre d'avancement et les titres surlignés restent. Mode sombre
  (même jour) : les mêmes couleurs qu'en plein jour, plus aucun pastel, textes blancs ; le point doré de la barre du bas est retiré.
- **« Tout réviser » (23 décembre, codé) :** un seul bouton pour le vocabulaire, la grammaire et la conjugaison du jour, questions
  mélangées (`docs/charge-revisions.md`, dernière partie).
- **Piste, sons :** environ 7 % des enregistrements ne commencent qu'une demi-seconde après l'appui (silence au début, mesuré sur 900
  sons). On peut le couper sans réencoder (`ffmpeg -ss … -c copy`).
- **Durée totale estimée des cours :** environ 207 h 36 (12 456 minutes, `TimeEstimate`, leçons et défis, hors
  révisions) : tome 1 34 h 36, tome 2 54 h 05, tome 3 30 h 39, tome 4 35 h 30, Morphologie 1 8 h 29,
  Al-Ajroumiya 34 h 15, Morphologie 2 10 h 02.
- **« Une page d'histoire » (29 décembre)** : trois cartes à image sur l'histoire de l'arabe, au début de la deuxième leçon du tome 1 et de la première leçon des tomes 2 et 3
  (`docs/sources.md`, `docs/design.md`). Texte et places : l'utilisateur.

## Module « L'alphabet arabe » (28 décembre : écrit en entier, essayé une première fois par l'utilisateur)

L'alphabet, les voyelles et les signes, pour quelqu'un qui ne sait pas lire l'arabe ; contenu entièrement à nous, repris d'aucun site (décision
de l'utilisateur). Un monde à part, choisi au premier lancement (« Sais-tu lire l'arabe ? ») ou dans Paramètres, avec son Apprendre et son
Réviser : dix chapitres, 72 leçons, 27 manches de 60 secondes, 179 cartes, tracé au doigt avec départ et flèches, bouche en coupe. Tout est dans `docs/alphabet.md`.

Les 112 formes se tracent, vérifiées une à une sur la planche fléchée du calligraphe Mamoun Sakkal (§ 9).

Chaque lettre a son nom enregistré : le mot entier (`بَاءْ`), lu par la voix, choisi parmi des dizaines de lectures et jamais retouché (§ 6).

**Premiers retours, traités le soir même** (`docs/alphabet.md`, § 5, 6, 9 et 12) : une seule carte à la première ouverture, plus de phrases qui exhibent l'intention ni d'annonce de la suite, les noms des lettres en entier
(« bâ' »), la phonétique sous chaque lecture, des questions posées à l'oreille, les lignes de la page, la lettre écrite cinq fois, une ancienne lettre à chaque leçon, l'app qui vérifie le tracé, la place dans
l'alphabet, Réviser fermé jusqu'à la première leçon, ses deux petites fenêtres.

**Deuxième série de retours (29 décembre)** : le nom d'une lettre est un mot, que la voix lit en entier ; chaque syllabe (« ba », « bi », « bou ») est vraiment dite par la voix, avec une voyelle qu'on entend, et parfois la
voyelle seule ; une lettre mal tracée de mémoire compte comme une erreur, et la question revient à la fin (§ 6 et 9).

**Troisième série de retours (30 décembre)** : `جَ` dit « ga » et un « a » qui sonnait « alif » (sons refaits, et le `ج` de toute l'app contrôlé, § 6) ; un dessin loin de la lettre est toujours refusé, « Écris cinq
fois » compris (§ 9) ; « voyelle longue » dès `ا`, les deux rôles de `و` et `ي` (§ 4) ; « Réussi, avec une erreur » quand on s'est corrigé en route ; un mot entier à écrire au doigt à la fin de presque chaque leçon.

**Quatrième série de retours (30 décembre, chapitres 1 et 2)** : deux bonnes lettres refusées, un `ن` et un `ل` au long trait de liaison (la vérification du tracé est réécrite, et ses dessins sont devenus des tests) ; les gestes de `م` et de
`ج ح خ` attachés refaits d'après son image et les manuels (§ 9) ; « Écris cinq fois » n'est plus vérifié, et vaut pour **chaque forme** de chaque lettre ; 186 questions de plus sur les lettres sous leurs formes ; après chaque
orpheline, la forme que prend la lettre suivante ; une ouverture au bilan de chaque chapitre ; les signes par leur nom arabe, avec seize noms enregistrés (§ 4, 6 et 12).

Reste à faire :
- la suite de son essai ; la vérification du tracé par de vraies mains ;
- une écoute complète des sons par une oreille compétente ;
- dans les dialogues, cinq répliques ont un silence de 1,5 à 2 secondes entre deux phrases (`لَا. لَمْ نَجِدْهَا يَا شَيْخُ.`, `نَعَمْ. أَنَا طَالِبٌ جَدِيدٌ.`, `لَا. أَنَا زَائِرٌ.`…) ;
  à redemander avec le prochain lot de sons.

## Fait

- **Moteur :** le contenu est en JSON, un validateur fait échouer le build si le contenu est incohérent, et 14 types d'écrans fonctionnent.
  - Parmi eux, 4 mini-jeux : ranger, repérer, écrire lettre par lettre, mémoire.
  - Les astuces ont 7 sortes de blocs, dont comparer, décomposer, galerie et encadrés à ton.
  - Le guide de conception est `docs/pedagogie.md`.
- **Tome de Médine 2 :** le niveau `medine-t2` existe ; les leçons 1 à 21, la « Révision 1 », le chapitre 22 (cours 22 et 23, dossier `medine-t2.r02`, ex-« Révision 2 », `docs/sources-t2-revision-2.md`) le chapitre 23 (cours 24, dossier `medine-t2.l24`, `docs/sources-t2-lecon-24.md`), le chapitre 24 (cours 25, dossier `medine-t2.l25`, `docs/sources-t2-lecon-25.md`) le chapitre 31 (semaine de révision 2, dossier `medine-t2.r03`, `docs/sources-t2-revision-3.md` : le présent aux trois états, les cinq verbes, les verbes à finale défectueuse, `النَّوَاصِبُ` et `الْجَوَازِمُ` en rappel, les deux exercices de conjugaison du professeur, le texte du livre « Qui a brisé les idoles ? » en trois activités et quatorze mots nouveaux) le chapitre 32 (semaine de révision 2, suite, dossier `medine-t2.r04`, `docs/sources-t2-revision-4.md` : les cinq accusatifs, `إِنَّ` et `كَانَ` et leurs sœurs, le complément, l'adverbe, la précision et les nombres en rappel, les textes du livre « Ibrāhīm brise les idoles », « Qui a fait cela ? » et « Qui est mon Seigneur ? » en quatre dialogues, vingt-sept éléments nouveaux) le chapitre 30 (cours 31, dossier `medine-t2.l31`, `docs/sources-t2-lecon-31.md` : le verbe à hamza `الْفِعْلُ الْمَهْمُوزُ`, `كُلْ` / `خُذْ` / `رَأَى` / `سَلْ`, les deux hamzas, le grand tableau des sortes de verbes, `دَلَّ` et `اِلْتَقَى`, texte du livre « Un bon dictionnaire », l'adjectif qui suit son nom, exercices 1 à 3 en quatre activités) le chapitre 29 (cours 30, dossier `medine-t2.l30`, `docs/sources-t2-lecon-30.md` : le verbe sain `الْفِعْلُ الصَّحِيحُ` et ses trois sortes, le verbe modèle `ذَهَبَ` (passé, présent, impératif au duel, pronoms `هُمَا` / `كُمَا`), `وَفَّقَ` et `اِنْتَهَى`, texte du livre « Deux jumeaux à l'institut » en deux activités, exercices 1 à 8 en huit activités) le chapitre 28 (cours 29, dossier `medine-t2.l29`, `docs/sources-t2-lecon-29.md` : le verbe doublé `الْمُضَعَّفُ`, la shadda qui reste ou se défait au passé, au présent, au jussif (deux façons) et à l'impératif, `قَطُّ` et `أَبَدًا`, `أَلْيَنُ` et `أَطْيَبُ`, texte du livre en deux activités, exercices 1 à 14 en onze activités) le chapitre 27 (cours 28, dossier `medine-t2.l28`, `docs/sources-t2-lecon-28.md` : le verbe à finale défectueuse `النَّاقِصُ`, la lettre qui tombe et celle qui revient au passé, au présent, au jussif et à l'impératif, texte du livre en deux activités, exercices 1 à 21 en quinze activités) le chapitre 26 (cours 27, dossier `medine-t2.l27`, `docs/sources-t2-lecon-27.md` : le verbe creux, ses trois groupes, la chute de l'alif au passé, au présent, au jussif et à l'impératif, `لَقَدْ`, `يَنْبَغِي`, texte du livre en trois activités, exercices 1 à 34 en dix-sept activités) et le chapitre 25 (cours 26, dossier `medine-t2.l26`, `docs/sources-t2-lecon-26.md` : le verbe défectueux, ses quatre familles et `الْمِثَالُ`, le comparatif des racines doublées, le diminutif, `هَا أَنَا ذَا`, `يَجِبُ عَلَيْنَا`, texte du livre « Le portefeuille d'Aḥmad », exercices 1 à 10) sont publiés : la leçon 1 (`medine-t2.l01` : la phrase nominale 2, `إِنَّ` et ses sœurs, cent et mille, `بِ`, `أَمْ`, texte du livre, `docs/sources-t2-lecon-1.md`), la leçon 2 (`medine-t2.l02` : le verbe, les pronoms sujets collés du passé, `لَيْسَ`, `docs/sources-t2-lecon-2.md`) et la leçon 3 (`medine-t2.l03` : les nombres de 11 à 19, le comparatif et le superlatif `أَفْعَلُ التَّفْضِيلِ`, `لَكِنَّ`, `كَأَنَّ`, `بَلَى`, texte du livre, `docs/sources-t2-lecon-3.md`) la leçon 4 (`medine-t2.l04` : la négation avec `مَا`, `أَمَا`, `لِأَنَّ`, exercices 6 et 7 de `لَكِنَّ` / `كَأَنَّ`, texte du livre, `docs/sources-t2-lecon-4.md`), la leçon 5 (`medine-t2.l05` : le verbe intransitif et transitif, le complément d'objet direct, `docs/sources-t2-lecon-5.md`) la leçon 6 (`medine-t2.l06` : `نَعَمْ` / `بَلَى`, `ظَنَّ` + `أَنَّ`, `جَوْعَانُ` / `جَوْعَى`, nombres de 11 à 20 en exercice, texte du livre, `docs/sources-t2-lecon-6.md`) et la leçon 7 (`medine-t2.l07` : `كَانَ`, la rencontre de deux sukūn, le complément avant le verbe avec `أَ` … `أَمْ`, les fractions, texte du livre, `docs/sources-t2-lecon-7.md`) et la leçon 8 (`medine-t2.l08` : les pronoms compléments collés, un verbe avec sujet et complément collés, le rappel des pronoms sujets, exercices 1, 2 et 8 du livre, `docs/sources-t2-lecon-8.md`) et la leçon 9 (`medine-t2.l09` : les pronoms relatifs, `أَ` + article, `بِمَ` / `مِمَّ`, `كَمْ` et `عِدَّةُ`, l'exclamation, pays et capitales, texte du livre, `docs/sources-t2-lecon-9.md`) et la leçon 10 (`medine-t2.l10` : les dizaines de 20 à 90, les nombres de 21 à 99 et l'accord avec le dénombré, les nombres ordinaux, l'heure, l'usine et les mesures, texte du livre, `docs/sources-t2-lecon-10.md`) et la leçon 11 (`medine-t2.l11` : le présent et ses lettres `أَنَيْتُ`, les douze formes, le pronom apparent ou caché, le futur `سَ` / `سَوْفَ`, la négation `مَا` / `لَا`, texte du livre « Dans le bus », `docs/sources-t2-lecon-11.md`) et la leçon 12 (`medine-t2.l12` : le verbe variable ou invariable (`مُعْرَبٌ` / `مَبْنِيٌّ`), les trois états du présent (`رَفْعٌ` / `نَصْبٌ` / `جَزْمٌ` avec `لَنْ`, `لَمْ`, `لَا`), le `ن` final de `تَكْتُبُونَ` / `تَكْتُبِينَ` / `تَكْتُبَانِ`, les verbes en `و` / `ي` / `ى`, la règle `إِنَّ` / `أَنَّ`, texte du livre (Ḥāmid, Umm Aḥmad, ses fils et ses filles), `docs/sources-t2-lecon-12.md`) et la leçon 13 (`medine-t2.l13` : les cinq verbes (`الْأَفْعَالُ الْخَمْسَةُ`) et la chute du `ن` après `لَنْ` / `لَمْ`, le verbe à finale défectueuse et ses trois états, `اِتَّصَلَ`, `سَيِّدٌ`, `سَيَّارَةُ الْأُجْرَةِ`, `أَخِيرٌ`, exercices du livre sur `ذَهَبَ` et la conjugaison, `docs/sources-t2-lecon-13.md`) et la « Révision 1 » (`medine-t2.r01`, placée après la leçon 13 : revoir le verbe (trois temps, sujet et complément, pronoms sujets collés, conjugaison), son `إِعْرَابُ`, `إِنَّ`, `كَانَ`, `لَيْسَ`, les cinq raisons de l'accusatif, les pronoms collés et les nombres ; seuls éléments nouveaux : les noms des familles de nombres et `سَاعَدَ`, `docs/sources-t2-revision-1.md`). Puis la leçon 14 (`medine-t2.l14`, placée après `r01` : l'impératif `فِعْلُ الْأَمْرِ`, ses cinq formes, la hamza de liaison, `كُلْ` / `خُذْ`, le sujet de l'impératif, texte du livre « Un scorpion dans la classe », exercices 1 à 8, `docs/sources-t2-lecon-14.md`) et la leçon 15 (`medine-t2.l15` : les `جَوَازِمُ`, le `لَا` de l'interdiction et sa différence avec le `لَا` de négation, `مَا` devant un présent, `كَادَ وَأَخَوَاتُهَا`, la hamza et la madda (`آكُلُ`), texte du livre « Non, pas maintenant ! », exercices 1 à 10, `docs/sources-t2-lecon-15.md`) et la leçon 16 (`medine-t2.l16` : les couleurs au féminin (`حَمْرَاءُ`), `آخَرُ` / `أُخْرَى`, `مَا الْمَوْصُولَةُ` et les trois `مَا`, `غَيْرُ`, le verbe `يُرِيدُ`, les noms `عَمْرٌو` et `عُمَرُ`, texte du livre « Que voulez-vous du marché ? » (deux activités), exercices 1 à 11 et 13 à 17, `docs/sources-t2-lecon-16.md`) et la leçon 17 (`medine-t2.l17` : les `النَّوَاصِبُ` (1ʳᵉ partie : `أَنْ` et le `لِ` de but, `لَامُ التَّعْلِيلِ`), le verbe `يُمْكِنُ`, `مُنْذُ`, le présent de `رَأَى`, les saisons, texte du livre (deux activités), exercices 1 à 14, `docs/sources-t2-lecon-17.md`) et la leçon 18 (`medine-t2.l18` : `كَافُ التَّشْبِيهِ` (le `كَ` de comparaison), `أَنْ` + `لَا` = `أَلَّا`, texte du livre « Ḥāmid, Āmina et leurs enfants » (deux activités), exercices 1 à 9, `docs/sources-t2-lecon-18.md`) et la leçon 19 (`medine-t2.l19` : `لَنْ النَّاصِبَةُ` (la particule qui nie le futur et met le présent à l'accusatif), les trois `نَوَاصِبُ` en tableau, texte du livre « Un livre d'Inde » (deux activités), exercices 1 à 6, vocabulaire (treize mots, cinq verbes), `docs/sources-t2-lecon-19.md`) et la leçon 20 (`medine-t2.l20` : révision de l'`إِعْرَابُ` du nom et du duel (`الْمُثَنَّى`), `أَحَدُهُمَا وَالْآخَرُ` (« l'un des deux, l'autre »), texte du livre « Les sourates et le marché » (deux activités), exercices 1 à 10 (neuf activités), vocabulaire (huit noms, quatre verbes), `docs/sources-t2-lecon-20.md`) et la leçon 21 (`medine-t2.l21` : `لَمْ` (elle nie le passé) et `لَمَّا` (« pas encore »), les trois groupes du jussif, la chute de l'alif quand deux sukūn se rencontrent dans un verbe (`أَرَدْتُ`, `قُلْتُمْ`), texte du livre « Hārūn n'est pas venu » (trois activités), exercices 1 à 12 (dix activités), vocabulaire (neuf mots, un verbe), `docs/sources-t2-lecon-21.md`). Le tome 2 a aussi ses défis (voir ci-dessous). **Le tome 2 est complet : tout ce que contiennent les PDF du professeur est publié.**
- **Tome de Médine 3 :** le niveau `medine-t3` existe ; le cours 1 (`medine-t3.l01`, chapitre 1 : `الْمَبْنِيُّ وَالْمُعْرَبُ`, variable et invariable, marques de l'`إِعْرَابُ` des noms et des verbes, l'agent, les noms invariables, le cas prononcé, sous-entendu ou local, `الْمَقْصُورُ`, `الْمَنْقُوصُ`, le nom annexé à « mon », les rôles du nom, `التَّوَابِعُ`, sept verbes, les exercices du livre, `docs/sources-t3-lecon-1.md`) est publié, ainsi que les cours 2 à 17 (`l02` l'état, `l03` le passif, `l04` les participes actif et passif, `l05` le verbe creux : son passif et ses participes, `l06` le nom de lieu et le nom de temps, `l07` le nom d'outil, `l08` le défini et l'indéfini, `l09` l'annexion, `l10` les verbes de commencement, `l11` le sujet et le prédicat, `l12` l'adverbe de temps et de lieu et la particule `لَوْ`, `l13` le lām de l'ordre, `l14` le nom de relation et `إِذَا`, `l15` les outils de la condition, `l16` la balance morphologique, `l17` `كَانَ` et ses sœurs ; détail dans `docs/tome3-vue-densemble.md`). Les quatre chapitres de révision de fin de tome (`r01` à `r04`, libellés « Révision 1 » à « Révision 4 », `docs/sources-t4-revision-1.md` à `-4.md`) sont écrits : tous les cours du livre sont publiés ; restent à faire, si le professeur les fournit, les quiz du tome 4 (défis `qNN` et grand défi `exam`).
- **Tome de Médine 4 :** le niveau `medine-t4` existe (dans le menu des tomes) ; le cours 1 (`medine-t4.l01`, chapitre 1 : un rappel de l'analyse des mots, les cinq noms et leurs conditions, `الْفِعْلُ اللَّازِمُ وَالْمُتَعَدِّي`, la préposition, la hamza `أَفْعَلَ` et le doublement `فَعَّلَ`, la mise en garde `إِيَّاكَ وَالظَّنَّ`, le verbe `أَمْسَى`, le texte du livre « Après la prière de l'après-midi », les exercices du livre, `docs/sources-t4-lecon-1.md`) est publié ; le cours 2 (`medine-t4.l02`, chapitre 2 : un rappel du verbe de trois lettres augmenté d'une lettre, `قَدْ`, `ذَوُو` et `أُولُو`, `لَكِنْ` allégé, le `ك` de `ذٰلِكَ`, `فِعَالَةٌ`, trois textes et les huit exercices du livre, `docs/sources-t4-lecon-2.md`) est publié ; le cours 17 (`medine-t4.l17`, chapitre 17 : le diptote `الْمَمْنُوعُ مِنَ الصَّرْفِ`, les deux raisons de sens et les six raisons de forme, les deux cas où une seule raison suffit, la fatha, la kasra qui revient, le pluriel à yā' défectueux, le détail des noms propres et des adjectifs, deux textes et les exercices du livre, `docs/sources-t4-lecon-17.md`, palier 7 d'immersion) est écrit ; le cours 16 (`medine-t4.l16`, chapitre 16 : le nūn d'insistance `نُونُ التَّوْكِيدِ`, ce qu'il fait à la fin du verbe, où le mettre (l'impératif, le présent de demande, après `إِمَّا`, la réponse d'un serment), `أُفٍّ` et `بَلْ`, deux textes et les exercices du livre, `docs/sources-t4-lecon-16.md`, palier 7 d'immersion) est écrit ; le cours 15 (`medine-t4.l15`, chapitre 15 : l'exception `الِاسْتِثْنَاءُ`, ses trois éléments, ses outils, ses trois classements et les trois situations du cas du mot exclu, trois textes et les exercices du livre, `docs/sources-t4-lecon-15.md`, palier 7 d'immersion) est écrit ; le cours 14 (`medine-t4.l14`, chapitre 14 : l'état en détail `الْحَالُ`, les cinq sortes de nom décrit, les quatre justifications d'un nom décrit indéfini, l'état qui est une phrase et son lien avec le nom décrit, deux textes et les exercices du livre, `docs/sources-t4-lecon-14.md`, palier 7 d'immersion) est écrit ; le cours 11 (`medine-t4.l11`, chapitre 11 : le complément absolu `الْمَفْعُولُ الْمُطْلَقُ`, les mots qui prennent sa place, le verbe qui disparaît, le nom d'unité, le nom de manière, le nom d'action à mīm, trois textes et les exercices du livre, `docs/sources-t4-lecon-11.md`, palier 7 d'immersion) est écrit ; le cours 9 (`medine-t4.l09`, chapitre 9 : le verbe de quatre lettres `فَعْلَلَ` et ses trois mesures augmentées, le pronom de séparation, `مِنْ` « parmi », la hamza de question devant « et », le pluriel `فَعْلَى`, le cri `رَبِّ`, trois textes et les exercices du livre, `docs/sources-t4-lecon-9.md`, palier 7 d'immersion) est écrit ; le cours 8 (`medine-t4.l08`, chapitre 8 : la mesure `اِسْتَفْعَلَ`, `كَيْ`, `إِذَنْ`, `جَعَلَ`, le `و` de l'état avec `قَدْ`, trois textes et les exercices du livre, `docs/sources-t4-lecon-8.md`, palier 7 d'immersion) est écrit ; le cours 5 (`medine-t4.l05`, chapitre 5 : la mesure `اِنْفَعَلَ` et la docilité, `لَوْلَا` et `لَوْمَا`, `يَوْمَ` + une phrase, le démonstratif après un nom propre, le hā de pause, deux textes du livre et les exercices 1 à 8, `docs/sources-t4-lecon-5.md`, palier 6 d'immersion) est écrit ; le cours 3 (`medine-t4.l03`, chapitre 3 : les cinq mesures du verbe augmenté de deux lettres, `تَفَعَّلَ` en détail avec ses verbes en `ى`, un `تَ` supprimé au présent, le nom de lieu des verbes augmentés, `لَمَّا` de temps, `الِاخْتِصَاصُ`, le texte du livre « Celui des deux lumières » et les exercices 1 à 9, `docs/sources-t4-lecon-3.md`) est écrit ; vue d'ensemble : `docs/tome4-vue-densemble.md`. Le chapitre 1 est au palier 4 d'immersion, les chapitres 2 et 3 au palier 5 ; le **plan d'immersion du tome 4** (paliers 5 à 7, bascule au chapitre 5) est dans `docs/plan-immersion-arabe-t4.md`, validé par l'utilisateur (7 novembre) ; **étape A du code livrée** avec le chapitre 2 (bloc d'astuce `rappel`) ; étape B (cartes avec synonymes, contraires, pluriel, avec le chapitre 4) livrée ; étape C (palier 7 : l'explication d'une correction s'ouvre sur un bouton « Pourquoi ? ») livrée, minimale, avec le chapitre 8 ; reste à faire : Réviser par chapitre d'origine, contrôle du lexique des consignes. Les cours suivants arrivent avec les prochains PDF.
- **« الصَّرْفُ • Morphologie 1 » (cours bonus) : terminé.** Le niveau `sarf-1` (après le tome 4 dans le menu ; plan et état : `docs/sarf1-vue-densemble.md`) a ses 9 chapitres (`l01` à `l09`, `docs/sources-sarf1-lecon-1.md` à `-9.md`, palier 7 d'immersion) et son **examen final maison** (`exam`, « Le grand défi », 81 questions sur 100 points, 12/20 pour valider le cours ; `docs/sources-quiz-sarf1.md`). Le niveau porte `"bonus": true` : badge « Cours validé » et message de fin adaptés.
- **Parcours :** le Tome de Médine 1 est complet : chapitres 1 à 23 et deux chapitres de révision (`r01`, libellé « Révision 1 », placé après le chapitre 9 ; `r02`, libellé « Révision 2 », placé à la fin, après le chapitre 23). Les chapitres s'affichent en accordéon et rien n'est verrouillé.
- **Défis (quiz du professeur) :** neuf défis (après les leçons 4, 5, 8, 9, 10, 13, 17, 18, 21) et le grand défi final, notés sur 20 (réussi à 12/20) ; la réussite de l'examen valide le tome. Voir `docs/sources-quiz.md`. **Tome 2 :** onze défis (`q01` à `q11`, dont l'examen de la première partie `q06`, placé après la Révision 1) et le grand défi final `exam` (après `r04`), notés de la même façon ; voir `docs/sources-quiz-t2.md`. **Tome 3 :** onze défis (`q01` à `q11`, après les chapitres 1 à 7, 9, 11, 13 et 15) et le grand défi final `exam` (après le chapitre 17), `docs/sources-quiz-t3.md`. **Tome 4 :** huit défis (`q01` à `q08`, après les chapitres 2, 4, 6, 8, 10, 12, 14 et 16 ; énoncés arabes du professeur) et le grand défi final `exam` (après `r04`), `docs/sources-quiz-t4.md`.
- **Réviser :** répétition espacée FSRS-5, deux onglets (Vocabulaire / Grammaire), niveaux de maîtrise, favoris, recherche.
- **Paramètres :**
  - harakat, translittération, taille de l'arabe ;
  - lecture automatique ;
  - effets sonores et vibrations ;
  - exercices d'écriture ;
  - thème ;
  - exporter, importer ou réinitialiser la progression.
- **Motivation :** sons, vibrations, série 🔥, confettis, écran de fin (précision, enchaînement).
- **Durées estimées :** chaque leçon affiche une durée à la minute près (`TimeEstimate`, calculée d'après le contenu : temps moyen par type d'écran, plus le nombre d'éléments) ; un chapitre affiche la somme de ses leçons. Les temps par écran sont des estimations pour un débutant, à ajuster d'après l'usage réel.
- **Mots :** genre (masculin / féminin) affiché sous chaque nom.
- **Signature :** clé définitive, APK publié automatiquement à chaque push.

## Relecture générale de novembre (bilan)

Demandée par l'utilisateur : passer en revue toute l'app (contenu des quatre tomes, code).

- **Contrôles automatiques sur tout l'arabe** (19 497 écrans, 2 399 éléments), scripts gardés dans `tools/` :
  - `python3 tools/controle_arabe.py app/src/main/assets/content/ar` : orthographe mot par mot (deux voyelles sur une lettre, tanwin mal placé, tāʾ marbūṭa, hamza, alif, lettres sans voyelle, deux sukūn qui se rencontrent entre deux mots…). Beaucoup de fausses alertes (formes montrées exprès, morceaux de mots) : à lire à la main.
  - `python3 tools/controle_verbes.py tools/controle_arabe.py app/src/main/assets/content/ar` : pour chaque racine, la voyelle du passé, du présent et de l'impératif doit être la même partout (c'est ainsi qu'a été trouvé `كَنَسَ`).
  - `tools/controle_translit.py` : compare la translittération de chaque élément à son arabe, mot par mot, liaisons comprises (convention en tête du fichier) ; 0 écart depuis le 22 décembre, vérifié par la CI (`--strict`).
- **Corrigé** : impératifs `اِجْلِسْ`, `اُحْصُلْ`, `اُنْعُسْ` ; `كَنَسَ` → `يَكْنُسُ` / `اُكْنُسْ` (tome 2, chapitres 14 et 15 : le tableau du professeur portait une kasra, sa propre phrase et les dictionnaires une damma) ; nom d'action `نَسَبًا` ; `سُوقٌ` féminin (le plus souvent) ; pluriel `بَوَالِيعُ` ; voyelles de liaison ; 17 translittérations ; une consigne arabe ; le terme « annexion ».
- **Tome 4, chapitres 1 à 4** : relus par un relecteur indépendant, chaque remarque vérifiée puis corrigée (explications fausses, traductions, distracteurs qui pouvaient être justes, réponses justes refusées). Chapitre 1, texte du livre : `وَدَرَّسْتُ فِي بِلَادٍ كَثِيرَةٍ` (« j'ai enseigné ») **confirmé sur le PDF en décembre** (le livre porte la shadda à cet endroit).
- **Code** : navigation (double appui sur « Continuer »), panneau de correction défilant, lecture automatique du jeu « ranger », champ `tts` lu par la voix du téléphone, tome choisi retenu d'un lancement à l'autre.
- **Tome 4, chapitres 5 à 8 et fin des chapitres 1 et 4** : relus eux aussi par un relecteur indépendant et corrigés. Faute certaine au chapitre 7 : `كَأَنَّكَ غَضْبَانُ` (le prédicat de `كَأَنَّ` est au nominatif ; l'app écrivait `غَضْبَانَ` contre le livre) ; `اِسْتَاكَ` est de la mesure `اِفْتَعَلَ` (racine `س و ك`). **Fait en décembre** (vérifié sur les PDF) : la fin du chapitre 8 (`practice-4` à `practice-8`, `quiz`, notes de `items.json`) a eu ses deux relecteurs indépendants et ses corrections ; le verset `وَعَسَى أَنْ تَكْرَهُوا…` glosé `يُخْشَى` est la note du livre elle-même (page 24), gardée ; `اسْتَأْذَنْتَ الْمُدِيرَ؟` est écrit sans hamza de question dans le livre (page 11), gardé. Voir `docs/sources-t4-lecon-7.md` et `docs/sources-t4-lecon-8.md`.
- **Fait depuis** : relecture indépendante des tomes 1 à 3 (fin novembre, voir plus bas) et de la fin du chapitre 8 du tome 4 (décembre). Au vu du tome 4 (cinq à huit corrections par chapitre, surtout des explications et des réponses justes refusées, très peu de fautes d'arabe), cette relecture vaut la peine : un relecteur `relecteur-arabe` par chapitre, en lui demandant aussi les « réponses justes à ajouter ».
- **Faiblesse générale repérée** : beaucoup d'écrans `typing` et `order` n'acceptent que l'ordre verbe-sujet (ou qu'un seul synonyme) ; à compléter chapitre par chapitre lors des relectures.
- **Pistes pour le code** (non faites, à tester sur un téléphone) : le cours entier (11 Mo de JSON, près de 2 000 fichiers) est relu à chaque démarrage de l'app ; un chargement par tome ou un cache accélérerait l'ouverture.

## Seconde revue générale (fin novembre, tome 4 terminé)

- **Contenu du tome 4, chapitres 9 à 17, révisions, défis et grand défi** : un relecteur indépendant par chapitre, chaque remarque vérifiée. Aucune réponse désignée fausse ; corrigé : `خِطْئًا` (hamza sur une dent, ch. 12), une quinzaine d'explications trop générales ou fausses (collage de deux pronoms, nom d'action à mīm, lien de l'état, `وَ` du serment, « état invariable » → « non dérivé » pour `جَامِدٌ`…), des traductions (46:35, « une taverne » pour `حَانٌ`), le genre de deux termes, une quarantaine de réponses justes qui étaient refusées.
- **Limite connue** : deux réponses qui ne diffèrent que par les voyelles (nominatif ou accusatif après `إِلَّا`) ne peuvent pas être listées toutes les deux ; l'app accepte déjà la seconde, avec une remarque « voyelles ». Améliorer `AnswerMatcher` pour ne pas afficher cette remarque quand une autre réponse listée correspond serait possible, mais demande de permettre les doublons de lettres dans `answers`.
- **Pédagogie, mesures sur tout le parcours** : leçons courtes partout (10 à 12 écrans) ; le vocabulaire est bien repris (au tome 4, 20 mots sur 678 n'apparaissent dans aucun exercice, surtout des termes de grammaire, tous dans Réviser). **Point faible** : la part d'exercices de production (écrire, remettre en ordre) baisse à la fin du tome 4 (22 à 27 % contre environ 40 % au tome 2) ; les prochains chapitres et une future passe pourraient remplacer des QCM par des saisies. Le grand défi du tome 4 compte 96 questions (deux fois plus que les autres) en une seule fois, sans sauvegarde en cours de route.
- **App** : l'onglet Grammaire de Réviser n'affiche que les points de grammaire déjà faits dans Apprendre (leçon par leçon, plus de bouton « Afficher tous les chapitres »), rangés en un accordéon par cours ; une révision de grammaire suit le palier d'immersion de son chapitre (fait l'étape « Réviser selon le palier du chapitre d'origine » du plan du tome 4, pour la grammaire ; le vocabulaire mélange les chapitres et reste au réglage).
- **App** : deux rappels quotidiens réglables à la minute près (leçons, révisions), chacun pour garder sa série (`reminder/DailyReminder.kt`, `ReminderKind`).
- **App** : interrupteurs éteints plus lisibles (`appSwitchColors`) ; « À propos » des Paramètres repliée par défaut et réduite (version, hors ligne, gratuité, crédits : supports de cours, traductions du Coran, OpenMoji, développeur) ; écran d'ouverture vert (logo en haut, nom en bas) pendant le chargement des cours (`ui/LoadingScreen.kt`).
- **Relecture de fond des tomes 1 à 3 (fin novembre)** : un relecteur indépendant par lot de chapitres (tome 1 : 11 lots, tome 2 : 30, tome 3 : 13), chaque remarque vérifiée avant correction. Corrigé : des cas et voyelles (`أَخِيكَ` au génitif, `مُصْطَفًى` avec tanwin, `شَدِيدٌ` prédicat, `كَمِ الْخَبَرِيَّةُ`, `إِلٰهَ` du verset 2:133, `إِلَّا` = `إِنْ` + `لَا` écrits attachés), environ 330 kasras de trop sur l'alif de liaison en milieu de phrase (tous les tomes), une cinquantaine d'explications trop générales ou fausses (`فُعَلَاءُ` sans tanwin, alif maqṣūra, pluriel `أَفْنِيَةٌ`, hā de pause qui se prononce, verbe figé…), des traductions et le subjonctif français, de nombreuses réponses justes qui étaient refusées (ordre sujet-verbe, complément de temps en tête).
- **Signalé, non changé (choix du professeur ou doute)** : le défi 11 du tome 3 (`q11`, questions 15 à 17) demande le sens de `اِسْتَوَى`, `عَصَمَ` et `نَبَعَ`, jamais enseignés avant ; **réglés en décembre sur les PDF** : `مُقْصِفٌ` (tome 3, ch. 2) devient `مَقْصِفٌ` (le livre écrit `الْمِقْصِف` avec une kasra, les dictionnaires une fatha ; la damma n'avait aucun appui) ; `كَمَا هُوَ` (t3 l05) et le hadith `فَلَنْ يَلْبَسَهُ` (t3 l15) sont recopiés exactement comme dans le livre.

## Écrire au clavier (fin novembre)

- **Clavier arabe intégré** à tous les exercices d'écriture (`typing`) : lettres, ligne des 6 hamza, ligne des 9 signes (cercle en pointillés, images `kb_*.png` générées par `tools/render_keyboard_signs.js`), ponctuation quand la réponse est une phrase ; plus besoin du clavier du téléphone. Logique de frappe testée dans `core` (`KeyboardEditing`).
- **Phrases à trou à écrire** (`typing`, `ask: "gap"`) : un mot, une fin de mot ou un verbe à écrire dans une phrase ; **voyelles obligatoires** au besoin (`harakat: true`, bandeau au-dessus du clavier) ; format dans `docs/content-format.md` §9.7.
- **Questions** : 602 écrans (`…#ecrire-N`, à la fin d'activités d'exercices), dans tous les chapitres des 4 tomes, de plus en plus nombreux au fil du parcours — tome 1 : fins de mot (cas, article, féminin, pronoms, pluriel, duel, nombres, diptotes) ; tome 2 : conjugaison, modes du verbe, verbes faibles ; tome 3 : formes dérivées et cas ; tome 4 : mesures, constructions du tome et phrases entières. Phrases reprises d'exercices déjà relus ; un relecteur indépendant par lot, chaque remarque vérifiée.
- **À poursuivre** : en ajouter dans les autres chapitres, de plus en plus de phrases entières en avançant (surtout au tome 4) ; outils : `typ_gap` dans `tools/generateur_contenu.py`.

## À faire, par ordre de priorité

0. **Immersion en arabe du tome 3 (en cours)** : plan et paliers dans `docs/plan-immersion-arabe-t3.md`. **Fait (étape 2)** : consignes par défaut en arabe (`consigne_ar_*`), palier 1 sur les chapitres 1 à 3 et les défis 1 à 3, réglage « Consignes des exercices » (Auto / Français / Arabe), bouton « FR », activités « Les mots de la classe » (`medine-t3/l01`, `classe-1` et `classe-2`). **Palier 2 (chapitres 4 à 7 et défis 4 à 7)** : `immersion: 2` ; 165 consignes écrites à la main sur 274 ont leur version arabe (`instructionAr`, outil `tools/consignes_arabes.py` et sa table `CONSIGNES` ; le reste est resté en français : classements « fatha ou kasra ? », consignes qui portent un sens ou « réponds comme dans le texte »). **Palier 2, suite** : 16 questions sur les textes et 9 questions du livre avec aide « FR » (`hint`), 17 énoncés de défis (« Quel est le sens de … ? »), 18 titres de parties bilingues (`titleAr`) ; historique dans `docs/sources-immersion-t3.md`. **Palier 3 (chapitres 8 à 12)** et **palier 4 (chapitres 13 à 17, défis 10 et 11, grand défi)** : faits, voir `docs/sources-immersion-t3.md` (bloc `resume`, `titleAr`, consignes et questions en arabe, vrai/faux arabes, mots d'encouragement rares). La procédure `nouvelle-lecon` décrit l'immersion pour les futurs chapitres. **Reste éventuel** : étendre les consignes arabes à d'autres formules quand leurs termes seront enseignés, les chapitres 1 à 3 (palier 1) n'ont que les consignes par défaut en arabe. **Détail connu** : avec le réglage « Toujours en arabe » sur les tomes 1 et 2, les écrans « image → mot » (`icon-ar`) dont la cible est une personne (`w:bint`, `w:walad`, `w:shaykh`…) afficheraient `مَا هٰذَا؟` alors que le cours enseigne `مَنْ` pour les personnes : leur donner une consigne explicite « Qui est-ce ? » si l'immersion s'étend à ces tomes (aucun écran de ce type dans le tome 3). **Réglé (11 décembre)** : `medine-t3/l05/dialogue-1#6` faisait toucher `مُحَاضِرٌ` (participe de la forme `فَاعَلَ`, enseignée au chapitre 16) ; il fait désormais toucher `حَاجًّا` dans `جِئْتُ حَاجًّا، فَاغْتَنَمْتُ…` (participe du verbe doublé, enseigné dans `grammar-5` du même chapitre, avant le texte).
1. **Tome de Médine 3 : continuer** dès que l'utilisateur fournit les PDF du cours suivant (procédure `nouvelle-lecon`, niveau `medine-t3`, `LURATA_NIVEAU=medine-t3`).
   - À prévoir quand le tome sera plus avancé : défis (`q01`…) et grand défi final du tome 3, si l'utilisateur donne les quiz du professeur.
1b. **Tome de Médine 4 : continuer** dès que l'utilisateur fournit les PDF du cours suivant (procédure `nouvelle-lecon`, niveau `medine-t4`, `LURATA_NIVEAU=medine-t4`) ; défis et grand défi du tome 4 si le professeur donne ses quiz.
1c. **Morphologie 1 (sarf) : terminé** (9 chapitres et l'examen final maison `exam`, `docs/sources-quiz-sarf1.md`). Suite : « الصَّرْفُ • Morphologie 2 » (`sarf-2`) a commencé : les « Révisions » 1 à 3 (`r01` à `r03`) puis les chapitres 1 à 8 (`r04` à `r11`, supports 4 à 11 du cours « SARF niveau avancé ») sont écrits (`docs/sources-sarf2-revision-1.md` à `docs/sources-sarf2-revision-11.md`) ; chaque nouveau support PDF donne un chapitre (`docs/sarf2-vue-densemble.md`). **Le cours `sarf-2` est terminé** (11 chapitres `r01` à `r11` et l'examen final maison `exam`, `docs/sources-quiz-sarf2.md`).
2. **Tome de Médine 2 : terminé.** Tout ce que contiennent les PDF du professeur est publié : les 31 cours, la « Révision 1 », les deux semaines de révision, les onze défis et le grand défi final. L'utilisateur a indiqué que ce qui ne figure pas dans les PDF déjà fournis n'existe pas dans ses supports (il n'a pas pu les redonner en entier) : le texte « ٦ » de la semaine de révision 2 et la suite de l'histoire d'Ibrāhīm ne seront donc pas ajoutés. Si de nouveaux PDF arrivent un jour, suivre `.claude/skills/nouvelle-lecon/SKILL.md` (niveau `medine-t2`, `LURATA_NIVEAU=medine-t2`) ; **découpage décidé par l'utilisateur** (plan dans `docs/tome2-vue-densemble.md`, tome 1 dans `docs/sources.md`).
   - Exercices absents de certains PDF (notamment les cours 6 à 11 : voir `docs/sources-t2-lecon-6.md` à `docs/sources-t2-lecon-11.md`) : non repris, les pages manquent. À ajouter seulement si l'utilisateur fournit les pages.
   - **Points de langue tranchés.** L'utilisateur a laissé la décision à l'assistant : plus rien n'est « à confirmer avec le professeur ». Sources : dictionnaires et ouvrages de grammaire consultés (Lisān al-ʿArab, al-Qāmūs al-Muḥīṭ, al-Wasīṭ, ar-Rāʾid, Mughnī d'Ibn Hishām), et l'émission « قل ولا تقل » d'Al-ʿArabiyya pour `قَطُّ` / `أَبَدًا`. Le détail est dans les `docs/sources…` cités.
     - Titre `قَصَصُ النَّبِيِّينَ` (livre d'an-Nadwī) : fatha, comme sur la diapositive du professeur ; `r02` est aligné (il écrivait `قِصَصُ`). Voir `docs/sources-t2-revision-3.md`.
     - `اِلْتَقَى` (leçon 31) : note exacte, inchangée (le Qāmūs donne `لَقِيَهُ … كَتَلَقَّاهُ وَالْتَقَاهُ` ; `اِلْتَقَى بِ` est l'usage courant). Voir `docs/sources-t2-lecon-31.md`.
     - Leçon 29 (voir `docs/sources-t2-lecon-29.md`) : la fatha du professeur est gardée devant `الْ` (`صُبَّ الْقَهْوَةَ`), la kasra est signalée (Coran 59 : 4) et acceptée avec remarque ; le partage `قَطُّ` (passé) / `أَبَدًا` (futur) est confirmé, et la note de `قَطُّ` dit « d'ordinaire dans une phrase négative », les consignes disent « selon la règle du professeur », et les saisies acceptent aussi `ذٰلِكَ` et `قَطُّ` après le verbe ; les deux présents de `شَمَّ` (`يَشَمُّ`, `يَشُمُّ`) sont attestés (Lisān al-ʿArab).
     - `إِنْكِلْتِرَا` (tome 1, leçon 21) : graphie du livre gardée ; `إِنْجِلْتِرَا`, aussi courante, est signalée dans la note du mot et acceptée dans les saisies (de même `الْإِنْجِلِيزِيَّةَ`, « l'anglais », au tome 2, leçon 17). `الْمَدِينَةُ` reste traduit « Médine » (avec l'article, le mot est devenu le nom de la ville du Prophète d'après le Lisān, ce que dit la note). Voir `docs/sources.md`.
     - `أُرُوبَّا` (carte du PDF, leçon 20) : non reprise ; l'app garde `أُورُبَّا` (graphie du livre, exercice 3 de la leçon 21), avec `أُورُوبَّا` acceptée. Voir `docs/sources.md`.
     - `قُدَامَى` (leçon 19) : attesté comme pluriel de `قَدِيمٌ` (Qāmūs : `قُدَمَاءُ وَقُدَامَى وَقَدَائِمُ`) ; la note du mot cite déjà `قُدَمَاءُ`. Voir `docs/sources.md`.
     - `مَوْعِدٌ` (leçon 17) : pluriel **`مَوَاعِدُ`** (PDF ; pluriel régulier, donné aussi par le Wasīṭ et le Rāʾid d'après Almaany), désormais celui de l'app ; `مَوَاعِيدُ`, pluriel de `مِيعَادٌ` très employé aussi pour `مَوْعِدٌ`, est signalé dans la note. `الْحَمْزَاتُ` / `الطَّلْحَاتُ` : exemples non repris, rien à faire. Voir `docs/sources-lecon-17.md`.
     - Leçon 6 (voir `docs/sources.md`) : `قَهْوَةٌ` n'a pas de pluriel dans l'app (le PDF donne `قَهْوَاتٌ`, omis) ; `قِدْرٌ` reste féminin (genre usuel des dictionnaires, comme le livre).
3. **Audio de qualité : fait (11 décembre, option A, Azure Speech gratuit).** 3 948 MP3 dans `app/src/main/assets/audio/` (mots des éléments, lignes et mots nouveaux des écoutes, phrases des dictées), contrôlés par reconnaissance vocale ; outil et procédure : `tools/generate_audio.py`, `docs/comprehension-orale.md` § 5. Historique :
   - Lire le manifeste produit par `./gradlew -p core audioManifest` (`core/build/audio-manifest.json` : texte, voix, nom de fichier = empreinte).
   - Générer les MP3 avec edge-tts (voix de `course.json`) dans `app/src/main/assets/audio/ar/`.
   - Produire une page d'écoute HTML pour que l'utilisateur valide chaque audio.
   - Contrainte : `speech.platform.bing.com` est bloqué dans l'environnement cloud. Générer l'audio dans un workflow GitHub Actions, ou demander à l'utilisateur d'autoriser ce domaine.
   - **Décision de l'utilisateur (11 décembre) : option A**, l'audio des seuls mots présentés (3 230 textes
     distincts, environ 30 Mo) ; le reste garde la voix du téléphone. Reste à choisir l'outil : edge-tts (gratuit,
     non officiel) ou Azure Speech (officiel, compte à créer par l'utilisateur). Les 657 exercices d'écoute
     (dictées `typing` `ask: audio`, `mcq`/`match` `audio-ar`) dépendent entièrement de la voix : les ajouter
     coûterait environ 10 Mo de plus. **Fait le 11 décembre** : les 617 dictées sans élément (`typing`, `ask: audio`)
     ont leur voix (598 audios de plus ; les `mcq`/`match` `audio-ar` lisent déjà le mot enregistré de l'élément).
4. **Sécurité de la progression : fait (décembre).** Les schémas Room sont versionnés dans `app/schemas/` ; l'étape
   « Schémas des bases de données » de la CI bloque la publication si un schéma change sans migration ; procédure
   dans `docs/migrations.md`. Les tests de migration s'écriront avec la première migration (aucune pour l'instant).
5. **Statistiques et séries de jours : fait (décembre), refait en bêta 1.** `engine/ActivityStats.kt` (série jusqu'à
   aujourd'hui ou hier, meilleure série, jours d'étude). Les XP et l'objectif du jour sont retirés (ils ne servaient
   à rien) ; à la place, **deux séries** : celle des leçons (`activity_result` hors `revision:`) et celle des
   révisions (`revision:`). Pastille 🔥 🔁 dans l'en-tête de « Apprendre », fenêtre « Ma régularité » (une carte par
   série, avec son calendrier des 12 dernières semaines). La colonne `xp` reste dans la base et les sauvegardes
   (compatibilité), mais n'est plus affichée.
6. **Rappel quotidien local : fait (décembre).** Paramètres, « Rappel et temps d'étude » : notification à l'heure choisie
   (8 h à 21 h), seulement si rien n'a été fait dans la journée, sans Internet (`reminder/DailyReminder.kt`).
7. **Captures d'écran automatiques : fait (décembre).** `app/src/test/.../CapturesTest.kt` (Robolectric et
   Roborazzi) lance l'app entière avec un historique fictif ; la CI recopie les images dans son journal (étape
   « Captures d'écran », sans jamais bloquer la publication).
8. **Immersion du tome 4 : fait (décembre).** Réviser (vocabulaire) suit le palier du chapitre où chaque mot est
   présenté (`Immersion.levelOfItem`) ; `tools/controle_lexique_consignes.py` vérifie qu'une consigne arabe
   n'emploie que des mots déjà vus (lancé par la CI).
9. **Vitesse de démarrage : fait (12 décembre).** Le cours entier (26 Mo de JSON, 3 060 fichiers) est relu à chaque
   lancement ; le décodage du JSON en est l'essentiel. `ContentLoader.loadConcurrently` décode désormais les fichiers
   des chapitres en parallèle sur tous les cœurs (même résultat et mêmes erreurs que `load`, vérifié par
   `ConcurrentLoadTest`) : sur 4 cœurs, 3,7 fois plus rapide en code interprété (le cas d'un téléphone au premier
   lancement). Un profil de démarrage (`app/src/main/baseline-prof.txt`, installé par `profileinstaller`) laisse
   Android précompiler le chargement. La durée mesurée s'affiche dans Paramètres, « À propos ». Depuis le 24 décembre, les
   textes sont dans un seul fichier (`docs/poids.md` § 2 ; un quart à un tiers de temps en moins) ; si elle dépasse encore 2 s,
   piste suivante : un chargement par tome.
9 bis. **Accueil, sauvegarde automatique, signalement : fait (12 décembre).** Message d'accueil au premier lancement
   (savoir lire l'arabe, le cœur de l'app, l'app hors ligne) ; Paramètres, « À propos » : « Pour qui ? » et « Supports
   de cours » (dourous-abuimran.com). La sauvegarde automatique dans un dossier et son rappel ont été retirés en bêta 1 (il reste « Exporter ma progression » et « Importer une progression »). « Signaler un
   problème » : drapeau dans l'en-tête des chapitres et dans chaque exercice, carte en haut des Paramètres ; e-mail
   prérempli à l'adresse `report_email`, avec l'identifiant de l'écran depuis un exercice.
10. **Version iPhone (envisagée, pas commencée)** : Kotlin Multiplatform + Compose Multiplatform ; voir CLAUDE.md,
    « Portage iOS envisagé ». Contraintes : compte développeur Apple (99 $ par an) pour installer l'app sur un
    iPhone via TestFlight, compilation sur les machines Mac de GitHub Actions, essais sur un vrai iPhone par
    l'utilisateur.
11. **Compréhension orale : fait (décembre, branche `claude/comprehension-orale`).** Dix écoutes écrites par nous
    aux tomes 3 et 4 (une par chapitre au plus, seulement là où le thème sert à converser) : un document entendu
    sans le texte (message vocal, appel, conversation, podcast, radio, annonce, visite guidée ; 60 à 120 s), 7
    questions avec un petit lecteur pour réécouter, puis la transcription. Nouveau type d'activité `listening`,
    écrans `listening` et `transcript`, outil `tools/controle_lexique_ecoutes.py` (lancé par la CI). Voir
    `docs/comprehension-orale.md`. Voix enregistrées avec Azure (11 décembre).
