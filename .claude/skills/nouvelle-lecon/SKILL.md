---
name: nouvelle-lecon
description: Procédure complète pour ajouter (ou corriger) une leçon du cours d'arabe Loura à partir des PDF du professeur (Tomes de Médine) — rédaction du contenu JSON, vérifications, relecture indépendante, publication de l'APK. À utiliser dès que l'utilisateur demande une nouvelle leçon, un nouveau chapitre ou une modification du contenu des cours.
---

# Ajouter une leçon à Loura

Règle n° 1 (voir `CLAUDE.md`) : **tout doit être juste à 100 %**. Prendre le temps qu'il faut.
Mieux vaut une leçon de moins qu'une seule erreur.

## 0. Avant de commencer

0. **Économie de ressources** (limite d'usage de l'utilisateur) : ne pas tout relire. Lire
   `CLAUDE.md` (déjà chargé), `docs/pedagogie.md`, et dans `docs/content-format.md` seulement §2, §3,
   §7, §8 et les types d'écrans (§9) réellement utilisés. De `docs/sources.md`, lire seulement
   « Choix faits face aux supports » (dernière leçon). Le reste (mots déjà enseignés) :
   `python3 tools/deja_enseigne.py` (1 ligne par mot, remplace tous les `items.json`).
   Copier comme modèle **un** fichier d'activité du chapitre précédent plutôt que relire le format.
   Squelette du chapitre : `python3 tools/nouveau_chapitre.py <n> "<titre fr>" "<titre ar>"`.
2. Il faut **les PDF du professeur** pour la leçon. Ils ne sont pas dans le dépôt (dépôt public) :
   si l'utilisateur ne les a pas joints à la conversation, les lui demander. Ne jamais rédiger une
   leçon de mémoire sans ses supports.
3. Lire chaque page des PDF **visuellement** (outil Read avec `pages`), pas avec `pdftotext`, qui
   mélange les harakat. Noter : le vocabulaire (avec harakat exactes), les règles, les exemples, les
   exercices, les pluriels donnés.
4. Inventaire de ce qui est **déjà enseigné** : `python3 tools/deja_enseigne.py` (+ astuces des
   leçons précédentes seulement si nécessaire). Une nouvelle leçon ne peut
   s'appuyer que là-dessus et sur ce qu'elle enseigne elle-même, **avant** l'exercice concerné.

## 1. Plan du chapitre

Copier la structure des leçons existantes (`l01` à `l03`), qui marche bien :
- Dossier `medine-t1/lNN/`, chapitre ajouté à la fin de `chapters` dans `medine-t1/level.json`.
- `chapter.json` : 3 à 5 parties (`sections`). Schéma habituel : éventuel rappel (`recap`) →
  notion de grammaire (`grammar-N`, astuces + exercices) → vocabulaire (`vocab-N`, 4 à 6 mots par
  activité) → pratique (`practice-N`) → pluriels (`plurals-N`) → dialogue (`dialogue-N`) →
  **Bilan du chapitre** (`quiz`, toujours en dernier).
- Chaque activité : 8 à 16 écrans, selon le **cadre fixe** de `docs/pedagogie.md` (présenter avant
  d'exercer, alterner, difficulté qui monte, finir sur une production ou un jeu).
- **Choisir pour chaque notion l'outil le plus adapté** dans la palette de `docs/pedagogie.md` :
  transformation → `compare`, mot composé → `breakdown`, classement → `sort`, repérage → `spot`,
  orthographe → `build`, thème illustré → `memory`, rappel → `gallery`, piège → `note` `warning`…
  Au moins un jeu par chapitre. Si rien ne convient, suivre la partie 4 du guide (nouveau type).
- Écrire ce plan (parties, activités, outils choisis et pourquoi) avant le JSON.
- Le titre d'activité est court et parlant (« Le corps », « À la mosquée et à table »).

## 2. Rédaction

`items.json` (§7 du format) — pour chaque mot ou phrase :
- `id` stable `w:<translit>` / `p:<…>` (jamais réutiliser un id existant, même supprimé).
- `ar` entièrement vocalisé (y compris tanwin, shadda, sukun, hamza de liaison écrite comme dans les
  leçons existantes : `اِسْمٌ`, `الْكِتَابُ` ; `هٰذَا` avec alif suscrit). `fr` exact (« un/une » pour le tanwin, « du/de la » pour
  une matière). `translit` saisie à la main, cohérente avec les leçons précédentes.
- `gender` (`m`/`f`) pour **chaque nom** ; jamais pour adjectifs, particules, phrases.
- `plural` si le PDF le donne (vérifié dans un dictionnaire de référence), `icon` si une icône
  existe (`core/.../content/Icons.kt`), `note` pour ce qu'il faut savoir, `example` court.

Activités : respecter exactement le §9 du format. Points d'attention :
- QCM : les distracteurs doivent être **faux sans ambiguïté**. Ne pas laisser un distracteur ne
  différer que par هٰذَا/ذٰلِكَ (le validateur le refuse) ni par un détail que l'élève ne peut pas
  trancher. En cas de doute, écrire des `distractors` explicites.
- `typing` / `order` / `fill_gap` : lister **toutes** les réponses justes (`answers`), y compris
  l'ordre des mots alternatif et les réponses courtes acceptables.
- Audio : une question ne doit pas être trahie par son audio (ex. demander l'arabe d'un mot en le
  faisant entendre). Utiliser alors une consigne en français.
- Astuces (`tip`) : texte français balisé `{ar|…}`, `**gras**`, tableaux, exemples écoutables,
  encadrés `note`. Typographie française, phrases courtes.
- **Explications d'oral** : chercher ce qu'un bon professeur ajouterait (règle générale derrière
  une exception, prononciation, famille de mots, faux amis avec le français…). Ne l'ajouter que si
  c'est certain et pertinent à ce point du cours. Sources acceptables : règles classiques
  (Ibn ʿAqīl, Ibn Hishām…), dictionnaires (Lisān al-ʿArab, al-Muʿjam al-Wasīṭ).
- Insérer un écran entre deux autres : id avec suffixe (`…#7b`), jamais renuméroter.

## 2 bis. Pièges rencontrés au chapitre 4 (à relire avant de rédiger)

Les relecteurs les ont tous trouvés ; autant les éviter dès l'écriture.
- **Voyelles masquées** : l'option « masquer les harakat » rend ambigus مِنْ / مَنْ, فِي / فَيْ…
  dans les cartes `sort` (arabe seul) et les consignes. Reformuler ou changer de mot.
- **Ordre des notions** : ne citer aucun mot (même dans un exemple ou une dictée) avant sa
  présentation dans l'ordre des sections. Un exercice du livre qui utilise des mots d'une partie
  ultérieure se place après cette partie (documenter dans `docs/sources.md`).
- **Règles sans condition** : toujours « en général », « la plupart », « sans article ni annexion »
  quand il existe des exceptions (fatha des noms sans tanwin, kasra après préposition, tanwin,
  noms propres féminins, pluriel en -ūna = personnes de sexe masculin).
- **Défini / indéfini** : le français et l'arabe doivent concorder (شَمْسٌ ≠ « le soleil »).
- **Traductions** : « salle de bains », « salle de classe », « d'Inde », « de la part de » ; une
  phrase française ambiguë (« à La Mecque ») doit être reformulée ; les pays n'ont pas de `gender`
  (point à trancher avec l'utilisateur, voir `docs/sources.md`).
- **Réponses acceptées** : ajouter à `answers` toute autre réponse juste (dialogues) ; ne pas
  accepter un ordre des mots non standard.
- **Fautes du PDF** : les corriger dans l'app et le noter dans `docs/sources.md`.
- **Longueur** : un bilan de 16 écrans suffit ; ne pas répéter les mêmes mots entre deux écrans du
  bilan. Ids de bilan non contigus : normal, ne pas renuméroter.
- **Nouvelle icône** : PNG OpenMoji (`tools/render_icons.js`) + `Icons.kt` + `IconImages.kt` +
  `docs/licenses/OpenMoji.txt` ; la CI compile l'app, elle seule vérifie les imports Compose.
- **Environnement** : Maven Central répond parfois 429 → relancer Gradle en boucle (`-q`). Une limite
  d'usage peut interrompre les relecteurs : les reprendre avec SendMessage. Chaque push crée une
  release : ne donner à l'utilisateur que le lien du **dernier** run réussi (les précédents sont
  annulés ou non relus).
- **Méthode qui a marché** : plan écrit d'abord → rédaction → validateur → 4 relecteurs (arabe,
  exercices, français/pédagogie, fidélité au PDF) → vérification personnelle de chaque remarque →
  corrections → 2e relecture ciblée sur le diff → docs → push → CI.

## 2 ter. Pièges rencontrés au chapitre 6 (genre et appartenance)

- **Générer le JSON par script** : `tools/generateur_contenu.py` (builders `tip`, `fill`, `sort`, `activity`, `item`… ; ids d'écran numérotés automatiquement ; mise en forme compacte comme les fichiers existants ; espaces insécables avant ? ! : ; ») évite les fautes d'id et de syntaxe. Écrire son script de chapitre hors du dépôt (dossier temporaire), avec `LURATA_CHAPITRE=07` ; l'en-tête du fichier explique l'usage. Pour relire sans ouvrir les JSON : `python3 tools/lire_chapitre.py 07 grammar-1.json …` (à donner aussi aux relecteurs).
- **Vrai/faux** : l'arabe affiché et sa traduction `fr` doivent dire la même chose ; la valeur de vérité doit venir d'une image (`context.icon`) ou d'une règle enseignée, jamais du « bon sens ».
- **Phrase fausse à corriger** : le validateur refuse un démonstratif de mauvais genre devant un nom (هٰذَا سَيَّارَةٌ). Poser la correction en `fill_gap` (le trou est le démonstratif) ou en `question` en français, jamais en choix d'une phrase fausse.
- **Règles absolues** : « tout nom en ة est féminin », « ce qui ne va pas par paire est masculin », « le pluriel en -ūna = hommes », « l'adjectif prend ة » ont toutes des exceptions (حَمْزَةُ, سِنٌّ, groupes mixtes, أَحْمَرُ). Écrire « en général » et nommer l'exception quand elle est enseignée.
- **Compter ce qu'on a vu** : « trois sortes de particules » est faux si le cours en a déjà montré d'autres (وَ, نَعَمْ, لَا) : écrire « parmi… ».
- **Mots écrits pareil sans harakat** (رَجُلٌ / رِجْلٌ) : le contrôle هٰذِهِ / هٰذَا ignore les formes dont les genres diffèrent.
- **Icônes** : éviter deux icônes qu'on peut prendre l'une pour l'autre (tasse de café et théière) ; vérifier chaque image rendue avant de l'ajouter.
- **Locuteurs de dialogue** : un personnage ne parle pas de lui à la 3ᵉ personne (« la montre de ʿAlī » dite par ʿAlī) ; une voix féminine (`f1`) existe.
- **Contenu du PDF douteux** : سَمَاءٌ (hamza issue d'un wāw) n'est pas un exemple d'alif du féminin ; مُوسَى est un nom étranger ; قَهْوَةٌ → قَهَوَاتٌ (la forme du PDF قَهْوَاتٌ n'est qu'une variante) ; سِكِّينٌ est masculin ou féminin. Ne pas les reprendre sans certitude.
- **Environnement** : `./gradlew -p core …` renvoie souvent 429 (Maven Central) : le relancer en boucle ; une fois les dépendances en cache, il est très rapide.

## 2 quater. Chapitre de révision (modèles : `r01`, « Révision 1 », et `r02`, « Révision 2 », placé après la leçon 23)

Quand les PDF sont surtout des **rappels** avec quelques éléments nouveaux :
- dossier `rNN`, `chapter.json` avec `"label": "Révision N"` (le numéro n'est pas contrôlé ; `number` = celui de la dernière leçon) ; l'ajouter à `level.json` à la place voulue ;
- **aucun doublon de cartes** : les rappels sont des activités de type `review`, **sans écran `present`** (donc aucune carte de vocabulaire, aucun point de grammaire) et n'emploient que des éléments déjà enseignés ; ne jamais redéfinir un mot déjà présent (`python3 tools/deja_enseigne.py`) — un mot du PDF déjà enseigné est simplement réutilisé ;
- seuls les éléments **nouveaux** passent par `present` (un nouvel id, jamais un id existant : `w:rajaa-2` pour `رَاجَعَ` car `w:rajaa` est `رَجَعَ`) ; une notion de grammaire nouvelle = une activité `grammar` ;
- script du chapitre : définir `g.CH = "medine-t1.rNN"` et `g.OUT` après `import generateur_contenu as g` (le générateur suppose `lNN` par défaut) ; lire avec `python3 tools/lire_chapitre.py r01 …` ;
- le chapitre `r02` ajoute un point de grammaire (`grammar-1`, avec deux nouveaux termes), six rappels `review` (`revue-1` à `revue-6`), onze activités de vocabulaire (mots du PDF, avec tableaux des quatre formes des verbes en aperçu) et cinq textes en `dialogue` ; avant d'ajouter un mot, vérifier qu'aucun élément existant n'a les mêmes lettres (le validateur ne voit que les ids : `w:imam` existait déjà au chapitre 2) ;
- les textes du professeur qui contiennent des formes pas encore enseignées (suffixes, conjugaisons, complément d'objet, adjectif épithète) se reprennent en **dialogue** avec une astuce « Des petites formes à repérer » (aperçu, rien n'est exigé en exercice) ; ne créer ni `grammar` ni exercice sur ces formes avant la leçon qui les enseigne.

## 2 quinquies. Tome 2 (niveau `medine-t2`, leçon 1 écrite en premier)

- Chapitre `medine-t2.lNN` (dossier `medine-t2/lNN/`, `number` repart de 1 : la numérotation est contrôlée par niveau), ajouté à la fin de `chapters` de `medine-t2/level.json`. Les ids d'éléments `w:` / `p:` restent uniques dans **tout le cours** (tomes 1 et 2) : vérifier avec `python3 tools/deja_enseigne.py` (les éléments du tome 2 sont préfixés `t2/lNN`).
- Outils : `LURATA_NIVEAU=medine-t2 LURATA_CHAPITRE=02 python3 mon_script.py` (générateur), `LURATA_NIVEAU=medine-t2 python3 tools/lire_chapitre.py 02 grammar-1.json`, `LURATA_NIVEAU=medine-t2 python3 tools/controle_qualite.py l02`. Mettre `PYTHONDONTWRITEBYTECODE=1` : `tools/__pycache__` est suivi par git, ne pas le salir.
- Les PDF du tome 2 sont des **diapositives** (parfois deux PDF qui se recoupent : fusionner). Les exercices du livre sont des images de pages : les zoomer (`pdftoppm -r 220 -f N -l N -png`, puis Read de l'image) avant de transcrire, surtout les harakat et les chiffres (le PDF de la leçon 1 contient des chiffres faux à l'exercice 12).
- Pièges de la leçon 1 : pas de tatweel `ـ` dans un `{ar|…}` (écrire `{ar|كَ}`, `{ar|نِي}`, `{ar|◌ِي}`) ; pas de « … » dans un texte arabe ; `fill_gap` et `question` sans deux options qui ne diffèrent que par les harakat (`إِنَّكَ` / `إِنَّكِ`) ; les tests de `core` qui supposaient un seul niveau (`CourseProgressTest`) ont été corrigés : ne pas en réintroduire.
- Un point de grammaire annoncé dans une diapositive (`كَانَ`, `لَيْسَ`, `أَظُنُّ`, nombres 11-99…) mais pas encore enseigné se cite en **aperçu** (tableau, note), sans carte ni exercice.

## 2 sexies bis. Numérotation affichée du tome 2

Le `number` d'un chapitre est l'ordre des chapitres (affiché « Chapitre N »), pas le numéro du cours. État actuel : `l21` = 21, `r02` (cours 22 et 23, ex-« Révision 2 », sans `label`) = **22**, `l24` (cours 24) = **23**, `l25` (cours 25) = **24**, `l26` (cours 26) = **25**, `l27` (cours 27) = **26**, `l28` (cours 28) = **27**, `l29` (cours 29) = **28**, `l30` (cours 30) = **29**, `l31` (cours 31, dernier cours du tome) = **30**, `r03` (semaine de révision 2 du professeur, avec un texte et du vocabulaire, donc sans `label`) = **31**, `r04` (suite de la semaine de révision 2 : textes 4, 5 et 7 du livre, sans `label` non plus) = **32**. Un chapitre garde un `label` « Révision N » seulement s'il ne contient que des rappels (`review`, aucun `present`, aucun `grammar`) ; sinon il est numéroté. Ne jamais renommer un dossier ni un id (la progression est enregistrée par id). Le validateur exige des `number` strictement croissants parmi les chapitres sans `label`.

## 2 sexies. Révision du tome 2 (`medine-t2/r01`, « Révision 1 », placée après la leçon 13 ; `r02`, « Révision 2 », placée après la leçon 21 et couvrant les cours 22 et 23)

- Dossier `rNN` de `medine-t2`, `"label": "Révision N"`, `number` = celui de la dernière leçon ; ajouter `"rNN"` à `medine-t2/level.json`. Script : `import generateur_contenu as g`, puis `g.CH = "medine-t2.r01"` et `g.OUT = …` (régler le **module** : les fonctions importées avec `from … import …` lisent ces variables dans le module) ; lecture : `LURATA_NIVEAU=medine-t2 python3 tools/lire_chapitre.py r01 …`.
- Les PDF d'une semaine de révision **reprennent les diapositives des leçons** (et les exercices du livre déjà donnés aux chapitres 1 et 3 : vérifier avec `grep` et `deja_enseigne.py`). Avant d'écrire, chercher dans le contenu chaque terme du PDF : ne créer un `present` ou un `grammar` que pour ce qui est vraiment nouveau (pour `r01` : trois noms de familles de nombres, un verbe, une synthèse de l'accusatif). Le reste est en `review`.
- Pièges du validateur rencontrés : arabe hors `{ar|…}` refusé même dans un titre, une consigne, un libellé de `compare` ; mot non vocalisé refusé dans une explication (`{ar|وا}` → `{ar|◌ُوا}`) ; deux réponses de `typing` qui ne diffèrent que par les harakat (`ثَلَاثَةً` / `ثَلَاثَةٍ`) comptent comme doublon.
- Règle de rythme à contrôler à la main (le validateur ne la vérifie pas) : jamais trois écrans du même type d'exercice d'affilée ; finir sur une production ou un jeu.
- **Gradle dans un conteneur neuf** : `--offline` échoue (pas de cache). Mettre dans `miroir.init.gradle` (hors du dépôt), en plus de la ligne de `CLAUDE.md`, `settingsEvaluated { settings -> settings.pluginManagement { repositories { maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }; gradlePluginPortal() } } }`, puis `./gradlew -p core test validateContent -q -I miroir.init.gradle`.

## 2 septies. Tome 3 (niveau `medine-t3`, cours 1 écrit en premier)

- Chapitre `medine-t3.lNN` (dossier `medine-t3/lNN/`, `number` = ordre d'affichage), ajouté à la fin de `chapters` de `medine-t3/level.json`. Outils : `LURATA_NIVEAU=medine-t3 LURATA_CHAPITRE=02 python3 mon_script.py`, `LURATA_NIVEAU=medine-t3 python3 tools/lire_chapitre.py 02 grammar-1.json`, `LURATA_NIVEAU=medine-t3 python3 tools/controle_qualite.py l02`, `LURATA_NIVEAU=medine-t3 python3 tools/nouveau_chapitre.py …`. Vue d'ensemble : `docs/tome3-vue-densemble.md` ; modèle : `docs/sources-t3-lecon-1.md`.
- Les PDF du tome 3 sont des diapositives **et des pages du livre** (texte peu vocalisé) : les zoomer (`pdftoppm -r 220`) ; le professeur écrit beaucoup d'analyses (`فَاعِلٌ مَرْفُوعٌ وَعَلَامَةُ رَفْعِهِ …`) : les faire lire en `question` à choix arabes et jamais en production libre.
- Une leçon de grammaire du tome 3 reprend beaucoup de points déjà enseignés (tomes 1 et 2) : chercher chaque terme **dans le contenu** (pas seulement dans `deja_enseigne.py`), mettre les rappels en `review` ou en astuce, et réserver les `grammar` aux notions nouvelles. Un terme du PDF déjà enseigné (même avec un article de plus ou de moins) est réutilisé sans carte ; un mot de même écriture mais d'un autre sens reçoit un id `-2` (`w:amil-2`, `w:naba-2`).
- Pièges rencontrés : pas de tatweel `ـ` dans un `{ar|…}` ; le générateur remplace l'espace avant `:` par une espace insécable **même dans `{ar|…}`** (écrire `{ar|الْعَامِلُ: كَلِمَةٌ…}` sans espace avant les deux-points) ; un `label` de `compare` est du français : l'arabe doit y être balisé ; un exercice sur une voyelle finale se pose en `question` française, jamais en choix arabes qui ne diffèrent que par les harakat.

## 2 octies. Tome 3, cours 2 (`medine-t3/l02`, l'état) : pièges rencontrés

- **Ids déjà pris par un autre mot** : le validateur refuse un id en double, mais seulement après coup. Avant d'écrire `items.json`, chercher chaque id (`grep -rn '"id": "w:xxx"' app/src/main/assets/content/ar --include=items.json`) : `w:wadaa` (`وَضَعَ`), `w:matar` (`مَطَارٌ`) et `w:hajja` (`حَجَّ`) existaient ; les mots de même écriture mais d'un autre sens reçoivent `-2` ou un nom qui dit la différence (`w:matar-rain`, `w:hajjat`).
- **Savoir ce qui est déjà enseigné** : `deja_enseigne.py` ne voit que les éléments `present`. Pour une leçon qui reprend beaucoup de mots (textes, exercices), comparer **les squelettes sans harakat** de chaque mot du PDF à tout le contenu (items, astuces, dialogues) : on évite de redéfinir un mot (`w:sira`, `w:fiqh`, `w:mahja`… existaient).
- **Arabe balisé partout** : même un **titre** (de chapitre, de partie, d'activité, d'astuce) ou une consigne qui contient une lettre arabe seule doit utiliser `{ar|و}` ; la lettre seule `{ar|و}` est acceptée.
- **Rythme** : le validateur ne le contrôle pas. Jamais plus de 3 écrans de présentation d'affilée (un `tip` compte comme une présentation : `tip, tip, present, present` = 4) ni 3 exercices du même type ; vérifier avec un petit script avant la relecture.
- **Une consigne du livre qui demande une production libre** (« complète comme tu veux », « donne un exemple ») : choisir la bonne fin parmi des options (`fill_gap`), remettre une phrase modèle dans l'ordre (`order`) ou écrire une phrase imposée par le français (`typing`) ; les distracteurs doivent être faux **par rapport au français donné**.
- **Un « toujours » ou un exemple douteux du professeur** : ne pas le recopier tel quel (par exemple `وَ` + présent seul comme état, noté dans `docs/sources-t3-lecon-2.md`) ; écrire « le professeur dit… » et préciser, avec une règle classique certaine.
- **Fautes de copie du PDF** : une ligne de tableau recopiée à la mauvaise rangée (`الطَّيِّبَةُ` pour « Cantine »), un `ز` sans point (`وَيدٍ`), `لعلى` pour `لَعَلَّ`, un impératif en `أُ` pour `اُ` : les corriger dans l'app et les noter dans `docs/sources-t3-lecon-N.md`.
- **Versets et hadiths** : les citer entre « » avec la référence (`Coran 2:161`) ; les ornements ﴿ ﴾ sont interdits (formes de présentation arabes). Convention de traduction : « (que la prière et la paix d'Allah soient sur lui) », « (qu'Allah l'agrée) ».

## 2 nonies. Tome 3, cours 3 (`medine-t3/l03`, le passif) : pièges rencontrés

- **Caractères interdits dans un texte arabe** (même dans un `{ar|…}` de note ou d'explication) : `+`, `=`, `…`, le tatweel (donc l'abréviation `هـ` : écrire `ه`), `?` et `,` latins. Les chiffres `٥٧٠` passent mais ne sont pas lus : écrire les dates en lettres. Un `order` n'accepte pas d'étiquette à espace (`رَبِيعٌ الْأَوَّلُ`) ; une cellule de tableau ne peut pas être vide.
- **Ordre des sections** : avec `grammar` avant `vocab`, un exemple de grammaire ne peut employer que des mots déjà enseignés (tomes précédents) ; les verbes nouveaux (`سَرَقَ`, `وَلَدَ`) n'apparaissent qu'après leur `present`. Contrôle automatique utile : comparer chaque mot arabe de chaque écran (squelette sans harakat, avec ou sans préfixes) au reste du contenu et aux `present` précédents, activité par activité.
- **Ids déjà pris** : `w:saqa` (`سَقَى`) existait ; `سَاقَ` est `w:saqa-drive`. Toujours chercher chaque id avec `grep` avant d'écrire `items.json`.
- **Un passif ne se lit que sur les harakat** : voyelles masquées, `فَتَحَ الْبَابَ` et `فُتِحَ الْبَابُ` sont identiques. Poser le passif en cartes françaises (`sort`), avec la traduction affichée (`spot`, `fill_gap`), ou avec des options qui diffèrent par une lettre ; les voyelles elles-mêmes, en `question` française et en `typing`.
- **Rythme** : le validateur ne contrôle ni les trois exercices du même type d'affilée ni les trois présentations d'affilée ; un petit script le fait (`tip` compte comme une présentation).
- **PDF fautif** : la diapositive qui analyse `ضُرِبْتَ` écrit `فَاعِلٌ` au lieu de `نَائِبُ فَاعِلٍ` ; le texte du livre n'est pas vocalisé (`فتح` du premier dialogue) : déduire la lecture de la grammaire et le noter dans `docs/sources-t3-lecon-N.md`.
- **Gradle** : `./gradlew -p core … -I miroir.init.gradle` (voir `CLAUDE.md`) ; le premier lancement télécharge Gradle et peut recevoir un 429 : relancer.

## 2 decies. Tome 3, cours 4 (`medine-t3/l04`, les participes actif et passif) : pièges rencontrés

- **Ids déjà pris par le même mot ou un homographe** : `w:khuruj` (`خُرُوجٌ`) et `w:aqil` (`الْعَاقِلُ`) existaient déjà (réutilisés) ; `w:nasikh` est `النَّاسِخُ` du tome 2 (le copiste est `w:nasikh-2`), `w:kariha` est `كَرِيهَةٌ` (le verbe est `w:kariha-2`). Chercher avec un outil qui compare les **squelettes sans harakat** à tous les `items.json` (y compris les formes à article) avant d'écrire `items.json`.
- **Une expression régulière d'arabe qui avale `؟` `،` `؛`** (`[\u0600-\u06FF]+`) fait croire qu'un mot est inconnu : borner la classe à `[\u0620-\u065F\u0670-\u06D3]`.
- **Mots qui sont eux-mêmes des participes** : `طَالِبٌ`, `الْمُدِيرُ`, `الْمُدَرِّسُ`, `مُسْتَشْفًى`, les prénoms `طَارِقٌ`, `مَنْصُورٌ`… Dans un `spot` « touche le participe », préciser **le verbe** ou le sens (`celui qui frappe`) pour que la réponse soit unique, ou écrire « qui n'est pas un prénom ».
- **`ReviewTest` (core)** : une activité `grammar` dont tous les exercices ont un `context.dialogue` n'a aucun exercice de révision (« aucun exercice pour… ») : y mettre au moins un exercice sans contexte de dialogue.
- **Deux réponses de `typing` qui ne diffèrent que par la ponctuation finale** comptent comme doublon (`["X.", "X"]` est refusé).
- **Rythme** : `tip, present, present, tip` = 4 présentations d'affilée ; plus de 3 `spot` ou `question` d'affilée est aussi à éviter (script de contrôle écrit hors du dépôt).

## 2 undecies. Tome 3, cours 6 (`medine-t3/l06`, le nom de lieu et le nom de temps) : pièges rencontrés

- **Un nom dérivé dont la voyelle dépend du verbe** : ne jamais poser la voyelle du nom (`مَفْعَلٌ` / `مَفْعِلٌ`) en choix arabes (ils ne diffèrent que par les harakat) ; poser **« une fatha / une kasra »** en français, et faire ranger des cartes **verbe + présent** (`وَضَعَ يَضَعُ`). Écrire `typing` « question » avec le verbe et son présent comme énoncé.
- **Des mots en `مَ` qui ne sont pas des noms de lieu** : participes passifs (`مَكْتُوبٌ`), `مَسْرُورٌ`… ; le piège est le but d'un `sort`. Éviter aussi les noms de lieu douteux (`مَطَارٌ` n'est pas régulier : il vient d'un verbe creux à présent en kasra).
- **Les exceptions classiques** (`مَسْجِدٌ`, `مَشْرِقٌ`, `مَغْرِبٌ`) : ne pas écrire « toujours » ; les nommer.
- **Le texte du livre est partiellement vocalisé** : lire les images zoomées (`pdftoppm -r 500`, puis recadrer avec Pillow) ; une marque sous le mim peut être la kasra du génitif en fin de mot.
- **Versets du livre** : comparer au texte du Coran (lecture de Ḥafṣ) ; le livre fait des fautes de copie (`أَلَا` ajouté en 11:81, `لِسَبَأٍ` en 34:15). Le site de la Tanzil n'est pas accessible depuis le conteneur (proxy) : en cas de doute, citer le fragment sûr ou le signaler.
- **Une question du livre à réponse ambiguë** (« combien sont-ils ? » alors que deux groupes arrivent) : la poser en français avec une consigne précise.
- **Gradle dans un conteneur neuf** : le premier lancement télécharge tout ; `miroir.init.gradle` avec les deux blocs (dépôts et plugins) suffit.
- **Typographie du générateur** : un `{ar|…}` dans un **titre** (activité, astuce) est refusé s'il n'est pas balisé, et un titre d'activité avec du texte arabe balisé est risqué à l'affichage : écrire « alif maqṣūra » en français plutôt que `ى` dans un titre d'activité. `…` (U+2026) est interdit même dans un `{ar|…}`.

## 2 duodecies. Tome 3, cours 8 (`medine-t3/l08`, le défini et l'indéfini) : pièges rencontrés

- **Une leçon surtout de rappel** : cinq des sept sortes de noms définis étaient déjà enseignées. Chercher dans `deja_enseigne.py` **et** dans le contenu (`w:ism-ishara`, `w:ism-mawsul`, `w:alam`, `w:damir`, `w:nida`, `w:munada`, `w:mudaf` existaient) avant de créer un terme ; ne créer de carte que pour les noms arabes vraiment nouveaux (`الْمُحَلَّى بِأَلْ`…).
- **Deux mots identiques sans harakat dans un même exercice** : le validateur refuse `سَلِمَ` / `سَلَّمَ` (et `w:sallama` / `w:sallama-2`) dans un `match`, un `fill_gap` ou un `sort`, comme `بَابُ` / `بَابٌ` dans les options d'un `fill_gap`. Écrire un petit script de contrôle ou lancer le validateur après chaque activité.
- **Plus de trois catégories** : les sept sortes de noms définis ne tiennent pas dans un `sort` (maximum 3) ; les couper en deux séries.
- **Un hadith ou un verset dans une activité de pratique** : l'insérer en blocs `example` d'une astuce (le `dialogue` ne sert que pour les vrais échanges) ; ne demander en exercice que des mots dont le classement ne prête pas à discussion (les noms d'interrogation `مَتَى`, `مَا` : classement débattu, à ne pas demander).
- **Un exemple de nom propre du PDF** (`والهِنْد`) peut se lire de deux façons ; trancher avec l'élément connu (`الْهِنْدُ`, l'Inde) et le noter dans `docs/sources-t3-lecon-N.md`.
- **Une imprécision du PDF** : la diapositive écrit `النَّكِرَةُ هُوَ الْأَصْلُ…` ; ne citer que le fragment sûr.
- **Pluriel absent du PDF** (`يَدٌ`) : accepter tous les pluriels des dictionnaires (`أَيْدٍ`, `أَيَادِي`) et le dire dans l'explication.

## 2 terdecies. Tome 3, cours 16 (`medine-t3/l16`, la balance morphologique) : pièges rencontrés

- **Des choix qui ne diffèrent que par les harakat** sont partout dans une leçon de morphologie (`يَجْلِسُ` / `يَجْلَسُ`, `مُسَجِّلٌ` / `مُسَجَّلٌ`, `يَرْحَمْ` / `يُرْحَمْ`) : le validateur refuse deux choix, deux étiquettes d'`order` ou un distracteur de `mcq` de même squelette. Poser la voyelle en `question` française (« une kasra ? »), la forme en `typing` (`typ_q`), et choisir des distracteurs de squelette différent (nom d'action, autre racine).
- **Un mot de mesure après `عَلَى وَزْنِ`** est au génitif (`مَفْعَلٍ`, `مَفْعُولٍ`) ; les formes de verbe (`فَاعَلَ`, `أَفْعَلَ`) sont diptotes et ne changent pas.
- **L'impératif devant un mot à hamza de liaison** prend une kasra (`سَجِّلِ اسْمَكَ`) : vérifier chaque `fill_gap` d'impératif et ce qui suit.
- **Les règles de morphologie sont presque toutes « pour le verbe sain »** : shadda = lettre ajoutée (pas pour `مَدَّ`, `اِشْتَدَّ`), participes actif et passif (finale défectueuse : `مُصَلٍّ` / `مُصَلًّى`), impératif (`كُلْ`, `خُذْ`, `قُلْ`), présent d'un verbe (`فَعُلَ` seul est sûr). Écrire « pour un verbe sain », « en général », « souvent ».
- **« La 2ᵉ lettre du présent »** est ambigu (dans `يَكْتُبُ`, la 2ᵉ lettre écrite est le `ك`) : dire « la `عَيْنُ` (la 2ᵉ lettre de la racine) ».
- **Un verbe augmenté est un participe** : `مُكَيِّفٌ`, `مُلَوَّنٌ`, `مُؤَلِّفٌ`, `مُخَيَّمٌ`… ; le vocabulaire du livre se prête à des exercices de forme (participe actif / passif / lieu).
- **Hamza** : `هَنَّأَ` → `يُهَنِّئُ`, `تَهْنِئَةٌ` (hamza sur yāʾ après une kasra), `يُؤَرْسِلُ` (hamza à fatha après damma, sur wāw) ; ne jamais écrire `يُأَرْسِلُ`.
- **Le livre écrit `لِنَسْمَعَ`** (fatha) pour un lām de l'ordre : lire le jussif et le noter dans `docs/sources-t3-lecon-N.md`.

## 2 quaterdecies. Tome 4 (niveau `medine-t4`, cours 1 écrit en premier)

- Chapitre `medine-t4.lNN` (dossier `medine-t4/lNN/`, `number` = ordre d'affichage), ajouté à la fin de `chapters` de `medine-t4/level.json`. Outils : `LURATA_NIVEAU=medine-t4 LURATA_CHAPITRE=02 python3 mon_script.py`, `LURATA_NIVEAU=medine-t4 python3 tools/lire_chapitre.py 02 grammar-1.json`, `LURATA_NIVEAU=medine-t4 python3 tools/controle_qualite.py l02`. Vue d'ensemble : `docs/tome4-vue-densemble.md` ; modèle : `docs/sources-t4-lecon-1.md`. Créer un niveau ne demande aucun code : `course.json` (liste `levels`) et `level.json` suffisent, le menu des tomes lit la liste.
- Deux PDF par cours (`1a`, `1b`) : le premier reprend souvent un cours du tome précédent. Reprendre ces rappels en `review` (aucun `present`), et ne créer de `grammar` que pour ce qui est vraiment nouveau (ici : les conditions des cinq noms).
- Les pages du livre sont des images de 1500 à 2000 px : `pdfimages -png -f N -l M <pdf> préfixe`, puis Read sur chaque PNG (la page de diapositive se lit mieux avec `pdftoppm -r 260` et un recadrage Pillow en deux moitiés).
- **Pièges du validateur rencontrés** : un id déjà pris (`w:suaal` = « une question » ; le mot « toux » est `w:sual-toux`) casse aussi les activités des autres tomes (`sing-plur` sans pluriel) ; le signe `٪` (U+066A) est interdit (écrire le pourcentage en lettres : `سَبْعَةً وَتِسْعِينَ بِالْمِائَةِ`) ; un tatweel dans un `fill_gap` (`فَـ{0}`) est refusé (poser la phrase sans le préfixe collé) ; une cellule d'en-tête de tableau vide est refusée ; deux cartes de `sort` de même squelette (`تَكْتُبْنَ` / `تَكْتُبَنَّ`) sont refusées ; un `qst` dont l'énoncé est de l'arabe se pose avec `{"ar": …}` comme `prompt` ; un `order` n'accepte que des réponses qui emploient les mêmes étiquettes.
- **Piège du générateur** : l'espace avant `:` devient une espace insécable **même dans `{ar|…}`** : écrire `{ar|التَّحْذِيرُ: …}` sans espace avant les deux-points. Pas de « » dans un `{ar|…}` (le contrôle qualité signale « espace manquante »).
- **Voyelles masquées** : le doublement `فَعَّلَ` ne se voit qu'avec la shadda (`نَزَّلْتُ` / `نَزَلْتُ`) : dans un exercice sur la hamza ou le doublement, mettre toujours le sens français dans l'énoncé ; ne jamais poser un `sort` de formes arabes seules.
- **Rythme** : le validateur ne le contrôle pas ; un petit script hors du dépôt (jamais trois exercices du même type d'affilée, jamais plus de trois `tip` / `present` d'affilée, jamais d'activité de moins de 8 écrans sauf un dialogue) a trouvé une dizaine de corrections.

## 2 quaterdecies. Immersion en arabe (tome 3 et suivants)

Les chapitres du tome 3 (et, sauf avis contraire de l'utilisateur, ceux des tomes suivants) sont écrits **en immersion progressive** : plan `docs/plan-immersion-arabe-t3.md`, choix `docs/sources-immersion-t3.md`, principes `docs/pedagogie.md` §3 bis. Pour un nouveau chapitre :
1. **Palier** : `"immersion": N` dans `chapter.json` (palier 4 pour la suite du tome 3 ; le défi placé après lui reçoit le même palier). **Tome 4** : paliers 4 (chapitre 1), 5 (chapitres 2 et 3), 6 (chapitre 4), 7 (chapitre 5 et suivants) selon `docs/plan-immersion-arabe-t4.md` ; le code du **palier 5** est livré (blocs `rappel`, voir § 2 quindecies) ; les codes des paliers 5, 6 et 7 sont livrés (blocs `rappel`, cartes « arabe d'abord », explication de correction sur « Pourquoi ? ») : les nouveaux chapitres du tome 4 sont au palier 7 (le plan dit ce que chaque palier ajoute). `LURATA_NIVEAU=medine-t4 python3 tools/consignes_arabes.py lNN --ecrire` s'exécute **après** le script de génération du chapitre (qui réécrit les fichiers).
2. **Consignes** : après avoir écrit le chapitre, `python3 tools/consignes_arabes.py lNN --ecrire` ajoute `instructionAr` aux consignes de la table `CONSIGNES` (correspondance exacte). Une formule nouvelle n'est ajoutée à la table que si l'arabe est **certain** et si ses termes sont enseignés avant (`A_PARTIR_DE` règle le chapitre minimum) ; sinon la consigne reste en français.
3. **Questions sur les textes** : énoncé arabe (`prompt.ar`) avec `hint` = traduction française exacte ; choix arabes seulement s'ils sont repris du texte, dans le même ordre ; vrai/faux : `statement.ar` + `statement.fr`. Toute question du livre déjà en arabe reçoit aussi son `hint` (le test `ImmersionTest` le contrôle).
4. **Titres de parties** : `titleAr` pour les titres récurrents (`الْمُفْرَدَاتُ الْجَدِيدَةُ`, `النَّصُّ`, `التَّدْرِيبَاتُ`) et ceux qui sont un terme de grammaire enseigné.
5. **Résumés `resume`** : un résumé n'est écrit que s'il est **certain à 100 %** : règle sans exception (reprendre les mots du professeur), termes enseignés avant, `fr` exact. En cas de doute : pas de résumé.
6. **Relecture** : les relecteurs vérifient aussi l'ordre d'enseignement des termes arabes des consignes, l'unicité de la réponse après passage à l'arabe et l'équivalence arabe/français (cas déjà trouvés : `أَمْ` sans hamza d'interrogation, un énoncé devenu plus large que l'ancien, un résumé faux parce qu'une particule peut précéder la phrase nominale).

## 2 quindecies. Tome 4, cours 2 (`medine-t4/l02`, palier 5) : pièges rencontrés

- **Palier 5 (« les règles en arabe »)** : `"immersion": 5` ; les activités de **rappel** (`review`) s'ouvrent par une astuce dont les premiers blocs sont des **`RAPPEL(ar, fr)`** (générateur : `from generateur_contenu import *`) : l'arabe est de préférence la phrase du professeur (définition, règle), entièrement vocalisée, sans balise, avec des termes **déjà enseignés** ; le `fr` la traduit exactement (balises `{ar|…}` permises). Une règle **nouvelle** reste un paragraphe français, avec un `RES(ar, fr)` (résumé) quand l'arabe est sûr. Le validateur refuse un `rappel` dans un chapitre de palier inférieur à 5. Les phrases arabes qu'on écrit soi-même (paraphrases) doivent être très courtes, sans mot rare (`يَخْتَصُّ`, `شَدَّةٌ`, `الْحَقِيقَةُ` ne sont pas enseignés) : vérifier chaque mot avec `grep` dans les chapitres précédents.
- **Un cours qui commence par un rappel du tome précédent** (ici les pages 3 à 23, qui redonnent le cours 16 du tome 3) : trois activités `review` sans aucune carte ; ne jamais copier une ligne d'exemple dont le verbe n'est pas enseigné (`كَفَّرَ`).
- **Type d'activité** : les activités de vocabulaire sont de type `vocabulary` (pas `vocab`) ; les exercices du livre de type `grammar`. Une activité `grammar` dont **tous** les exercices ont un `context.dialogue` n'a aucun exercice pour `ReviewPlannerTest` : mettre au moins un exercice sans contexte dans chaque `practice`.
- **Questions du livre déjà posées dans un texte** : ne pas poser deux fois la même question (texte, puis exercice 1) ; les questions du texte (`dialogue-N`) portent sur d'autres détails, celles du livre vont dans `practice-1`.
- **Caractères interdits, même dans une explication** : le tatweel (`{ar|ـكُمْ}`, `{ar|اِلْتَحَقَ بِـ}` : écrire `{ar|كُمْ}`, `{ar|بِ}` ou `{ar|◌ُونَ}`), `…`, la virgule latine, une lettre d'arabe hors `{ar|…}` (même dans le champ `fr` d'une carte : `(même sens que {ar|ذَوُو})`). Un `sort` refuse deux cartes de même squelette (`مُرَاسِلٌ` / `مُرَاسَلٌ`). Un en-tête de tableau vide est refusé.
- **Questions de vocabulaire « B2 »** : énoncé arabe (`prompt.ar`) **et** `hint` français (le test `ImmersionTest` le contrôle, y compris dans le bilan) ; un seul mot de la liste du professeur parmi les choix, distracteurs d'une autre famille ; ne demander un synonyme que s'il est dans une note de carte.
- **Mots d'un exemple de grammaire** : le vocabulaire passe **avant** les notes de grammaire quand leurs exemples emploient des mots nouveaux (`قُرْبَى`, `أَحَقُّ`, `مُسَاعَدَةٌ`, `عَائِلَةٌ` pour `ذَوُو`) ; sinon remplacer l'exemple du livre par un exemple de même fonction avec des mots enseignés (`أَكْرِمْ ذَوِي الْعِلْمِ` au lieu de `جَالِسْ ذَوِي الْعِلْمِ`) et le noter dans `docs/sources-t4-lecon-N.md`.
- **Voyelles masquées** : `فَاعَلَ` / `فَعَّلَ` ne se distinguent des verbes dépouillés que par l'alif ou la shadda ; dans un `sort` ou un `fill_gap` sur les mesures, poser des cartes où l'alif ou la hamza se voient, ou des options qui diffèrent par leurs lettres (`فَاعَلَ` / `فَعَّلَ` / `أَفْعَلَ` : `فاعل` / `فعل` / `افعل`).
- **Faute de copie du PDF** : le nom d'action de `آخَذَ` est écrit `مُآخَذَةً` ; la forme correcte est `مُؤَاخَذَةٌ`. Le texte du livre est peu vocalisé : le vocaliser et noter ce qui est à confirmer (`لِنُرَاجِعِ`).
- **Gradle** : `build.sh` hors dépôt qui enchaîne les scripts du chapitre, puis `tools/consignes_arabes.py lNN --ecrire`, puis `validateContent` ; relancer **tout** après chaque correction (le générateur réécrit les fichiers, donc les `instructionAr`).

## 2 sexdecies. Tome 4, cours 3 (`medine-t4/l03`, palier 5) : pièges rencontrés

- **Ids déjà pris par un autre mot** : `w:malak` (`مَلَكٌ`) et `w:taala` (`تَعَالَ`) existaient déjà (le validateur ne le dit qu'après coup). Comparer les **squelettes sans harakat** de chaque nouvelle fiche à tous les `items.json` avant d'écrire (script hors dépôt) ; les homographes reçoivent un id qui dit la différence (`w:marrada` / `w:marida`, `w:ballagha` / `w:balagha`, `w:ajala-2`).
- **Une leçon de morphologie fabrique des options qui ne diffèrent que par les harakat** (`تَعَلَّمِ` / `تَعَلُّمٌ`, `تَذَكَّرَ` / `تَذَكُّرٌ`, `تَغَدَّ` / `تَغَدٍّ`) : le validateur les refuse ; prendre un distracteur de squelette différent (présent à préfixe `يَ` / `أَ`, participe en `مُ`, autre verbe de la même famille). Deux réponses de `typing` qui ne diffèrent que par le tanwin (`تَلَقُّيٌ` / `تَلَقُّي`) comptent comme doublon.
- **Caractères interdits** : le tatweel dans `{ar|ـِينَ}` (écrire `{ar|◌ِينَ}`), `←` dans la phrase d'un `fill_gap` (mettre la phrase de départ dans la `instruction`, avec `{ar|…}`).
- **Contrôle de l'ordre d'enseignement par script** : pour chaque écran, comparer les mots arabes (squelette, avec ou sans préfixes et suffixes) à tout le contenu des autres chapitres et aux écrans précédents du chapitre ; il a trouvé un tableau de `grammar-2` qui citait `تَطَهَّرَ` et `تَطَيَّبَ` avant leur carte (les deux `present` passent en tête de l'activité). Un verbe d'exemple du professeur peut se présenter dans l'activité de grammar elle-même.
- **Les diapositives du professeur ont des fautes** : la légende française de la définition du nom de lieu décrit le participe actif ; une diapositive liste les modèles du nom d'outil sous « nom de lieu ». Les noter dans `docs/sources-t4-lecon-N.md` et suivre la diapositive qui donne la bonne règle.
- **`fill_gap` d'un nom spécifié (`الِاخْتِصَاصُ`)** : le nominatif serait grammatical dans une autre phrase (« nous sommes les musulmans ») ; la `instruction` dit « il est à l'accusatif ». Pour un nom annexé (`طُلَّابَ الْمَعْهَدِ`), les distracteurs sont des mots avec l'article : ils ne peuvent pas être annexés.
- **`spot` à réponse unique** : préciser le verbe ou la mesure (« Touche le nom d'action de `تَسَلَّقَ` ») quand plusieurs mots de la phrase sont des noms d'action (`السَّلَامَةُ`, `النَّدَامَةُ`).
- **Hadith et versets** : ne citer que le fragment que donne le professeur ; ne pas préciser la source d'un hadith qu'il ne donne pas.

## 2 septdecies. Tome 4, cours 4 (`medine-t4/l04`, palier 6, étape B du code) : pièges rencontrés

- **Palier 6 (« les mots en arabe »)** : `"immersion": 6` ; les cartes (`items.json`) portent `synonyms` / `antonyms` (listes arabes vocalisées, du tableau du professeur : colonnes `مُرَادِف` et `ضِدّ`) et `plural`, que le générateur accepte (`item(..., synonyms=[…], antonyms=[…])`). N'écrire un synonyme ou un contraire que s'il est dans le tableau du professeur (ou symétrique et certain : le contraire de `تَشَاءَمَ` est `تَفَاءَلَ`). Un mot sans synonyme ni contraire n'a que l'arabe, le pluriel et l'exemple. Ne pas mettre dans une carte une forme que le livre demande en exercice (le nom d'action d'un verbe du tableau à remplir, le participe actif) : la note donnerait la réponse. Les questions de vocabulaire « B2 » ont `common.syn / ant / plur` dans le script (énoncé arabe, `hint`, un seul mot de la liste du professeur parmi les choix, les autres de familles sans rapport).
- **Ids et cartes déjà pris** : chercher chaque nouveau mot avec le squelette sans harakat **et sans l'article** (`الصَّيْفُ` existait comme `w:sayf-summer`, `شَفَاكَ اللَّهُ` comme `p:shafaka-allah`) ; le validateur ne le dit qu'après coup (« identifiant en double »). Un homographe garde un id qui dit la différence (`w:qada-spend` / `w:qada-judge`).
- **Un bloc `example` est de l'arabe pur** : pas de balise `{ar|…}` dedans (le validateur refuse `{`, `|`) ; pas de « » ni de guillemets dans un texte arabe de dialogue (écrire `يَقُولُ لِي: يَا أَعْوَرُ.`). Le tatweel est interdit **aussi dans un titre d'activité** (`ـَات` : écrire « -āt » en français, `{ar|◌َاتٌ}` dans un paragraphe).
- **Un dialogue est suivi d'exercices** (6 à 16 écrans pour le contrôle qualité) : l'écran `dialogue`, une astuce « Des formes à remarquer », puis des questions sur **d'autres** détails que ceux du livre (qui vont dans `practice-1`), un vrai/faux, un trou, un `spot`, un `order`, une saisie. Le générateur accepte `context=` dans `spot`, `order`, `typ_fr` en plus de `qst`, `fill`, `tf`, `typ_q`.
- **Saisies** : deux réponses ne diffèrent pas que par la marque de cas quand le nom finit par `ة` (`عِدَةٌ` / `عِدَةً` : doublon refusé) ; avec un alif (`وَسْمٌ` / `وَسْمًا`) c'est accepté. Une consigne « demande-moi ce que dit le livre » sans réponse unique (le pluriel de `أَعْمَى` : `عُمْيٌ` ou `عُمْيَانٌ`) se règle en acceptant les deux et en le disant dans l'explication.
- **Exercices du livre à plusieurs cases** (un tableau de six verbes × trois formes) : ne pas aligner trois saisies d'affilée ; répartir sur deux activités (verbes sains, verbes à finale défectueuse), intercaler un vrai/faux, un rangement ou une question (« pourquoi la hamza est-elle sur un `و` ? ») et noter dans `docs/sources-t4-lecon-N.md` les cases non reprises (le présent des verbes sains, un mot ambigu comme `وَصَلَ` : `وَصْلٌ` ou `وُصُولٌ`).
- **Mots du livre douteux** : écarter un exercice dont la vocalisation n'est pas certaine (le pluriel de `كُرْسِيٌّ` avec l'article) et le noter ; une note du livre coupée (`وَفِي التَّنْزِيلِ :` sans la suite) ne se reprend pas ; une diapositive qui annonce trois cas mais n'en détaille que deux : ne donner que les deux.
- **Scripts de contrôle hors dépôt** (à refaire à chaque chapitre) : rythme (jamais 3 exercices du même type d'affilée, jamais plus de 3 `tip` / `present` d'affilée, 8 à 16 écrans), ordre d'enseignement (pour chaque écran, les mots arabes comparés à tout le contenu des autres chapitres et aux cartes déjà présentées de ce chapitre : un tableau qui cite des verbes avant leurs cartes doit passer après elles ; `tip, present, tip, present, present` fait cinq présentations d'affilée). Le contrôle de l'ordre signale aussi les formes fléchies (suffixes, duel) : les trier à la main.
- **Gradle** : `build.sh` hors dépôt = script du chapitre, puis `tools/consignes_arabes.py l04 --ecrire`, puis `validateContent`, puis `controle_qualite.py l04` ; tout relancer après chaque correction (le générateur réécrit les fichiers).

## 2 octodecies. Tome 4, cours 5 (`medine-t4/l05`, palier 6, la mesure `اِنْفَعَلَ` et `لَوْلَا`) : pièges rencontrés

- **Une leçon à une seule mesure** : le PDF ne détaille que `اِنْفَعَلَ` (les quatre autres mesures à deux lettres restent à venir) ; les diapositives 4 à 6 redonnent l'arbre et les cinq mesures : `revue-1` (un bloc `rappel`, un tableau, aucune carte). Les exercices du livre sont nombreux (huit, dont un tableau de sept verbes) : le tableau est réparti sur deux activités (verbes sains ; verbes doublé et à finale défectueuse), jamais plus de deux saisies d'affilée.
- **Racine écrite sans harakat dans `{ar|…}` : refusé** (`{ar|صرف}`, `{ar|قلب}`) : écrire les lettres isolées (`{ar|ص}`, `{ar|ر}`, `{ar|ف}`) ou le verbe vocalisé (`{ar|صَرَفَ}`). Le français « ?! » est signalé par le contrôle qualité (écrire « ? »).
- **Deux réponses de `typing` qui ne diffèrent que par le point final** sont refusées (`["X.", "X"]`) ; une activité `grammar` dont **tous** les exercices ont un `context.dialogue` (comme `practice-1`) échoue au test `ReviewPlannerTest` : retirer le contexte d'au moins un exercice.
- **La correction des saisies ignore les harakat** : `اِنْفَتَحَ` (passé) et `اِنْفَتِحْ` (impératif) sont identiques ; ne jamais demander l'impératif en saisie d'un verbe à hamza de liaison ; poser l'impératif en choix de squelettes différents (`اِنْفَتِحْ` / `يَنْفَتِحُ` / `اِنْفِتَاحٌ`).
- **`لَوْلَا`** : la réponse **négative** (`مَا حَضَرْتُ`, `مَا نَجَحَ`) n'a pas de `لَ` (`لَمَا` serait faux : ne jamais l'écrire) ; le prédicat est supprimé « en général » ; `لَوْلَا أَنَّنِي…` (avec `أَنَّ` + pronom). Les distracteurs d'un `fill_gap` sur la réponse sont écrits **de sens contraire** à la traduction française, pas seulement sans `لَ`.
- **Ids déjà pris** : `w:dawa` existait (`دَعْوَةٌ` « invocation ») : l'invitation est `w:dawa-2` ; un homographe ne sert pas de distracteur à son jumeau en `mcq` (l'arabe est identique).
- **Mot du livre à ne pas donner dans une carte** : le nom d'action et le participe des verbes du tableau 3 (le livre les demande) ; les synonymes du professeur (`اِنْفَكَّ`, `اِنْكَشَفَ`, `اِنْخَسَفَ`) ne sont que dans le champ `synonyms` des cartes.
- **Hadith et versets** : le livre cite `لَعَلِّي لَا أَحُجُّ بَعْدَ عَامِي هَذَا` et le verset 27:28 sans source ou sans la fin : ne garder que le fragment donné ; le hadith de l'éclipse (« رَوَاهُ الْبُخَارِيُّ ») est celui du professeur. La formule `صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ` est écrite en toutes lettres dans un texte arabe.
- **Pas de palier 7 sans l'étape C du code** : voir `docs/plan-immersion-arabe-t4.md` ; ne pas mettre `"immersion": 7` tant que le code n'est pas livré (le validateur l'accepte, mais l'affichage reste celui du palier 6).
- **Outils** : `build.sh` hors dépôt = `items.py`, scripts de parties (`s1.py` à `s7.py`), puis `tools/consignes_arabes.py l05 --ecrire`, `validateContent`, `controle_qualite.py l05` ; un petit script de rythme et d'ordre d'enseignement (hors dépôt) a trouvé tous les écrans à signaler : relancer tout après chaque correction.

## 2 novemdecies. Tome 4, cours 6 (`medine-t4/l06`, palier 6, la mesure `اِفْتَعَلَ`, `إِذَا` de surprise, `ظَنَّ`) : pièges rencontrés

- **Un script de chapitre hors dépôt** (`base.py`, `items.py`, `s1.py`… `s9.py`, `chapter.py`, `build.sh`) : écrire l'arabe entre « » dans les textes français (le script de base les convertit en `{ar|…}` quand ils ne contiennent que de l'arabe) ; le **validateur refuse** tout arabe hors `{ar|…}`, y compris dans le champ `fr` d'un `BRK` (`le {ar|ت} ajouté`), un titre, un en-tête de tableau, une phrase qui contient `« إِذَا »` avec des espaces. `build.sh` supprime les JSON du chapitre, relance tous les scripts, puis `tools/consignes_arabes.py l06 --ecrire`, `validateContent`, `controle_qualite.py l06`. Prévoir un petit contrôle de rythme et d'ordre d'enseignement (hors dépôt, à refaire à chaque chapitre).
- **Ids et cartes déjà pris** : `w:adda` (`عِدَّةٌ`, donc `w:adda-bite` pour `عَضَّ`), `p:la-budda` (chapitre 4 : réutilisé, pas de nouvelle carte). Chercher chaque mot avec les squelettes sans harakat (script `chk.py` : items, champs `synonyms` / `plural`, nombre de fichiers qui le contiennent) **avant** d'écrire.
- **Un tableau du professeur recopie ses fautes** : `اِطْضَرَّ` pour `اِضْطَرَّ` (lettres inversées), `مَفْعُولٌ لَهُ` pour `مَفْعُولٌ بِهِ`, `أَرَأَيْتُ` pour `أَرَيْتُ`, un `إنكسر` égaré dans la ligne modèle de l'exercice 7, `وَفِقَ` (verbe de base douteux). Les corriger, ne pas reprendre ce dont on n'est pas sûr (`ظَلَمَ` → `اِطَّلَمَ`, `وَحَدَ`, `عَبَسَ` → `عَبَّاسٌ`) et le noter dans `docs/sources-t4-lecon-N.md` ; demander la forme par sa **racine** (« quel verbe de la mesure `اِفْتَعَلَ` vient de `و` `ح` `د` ? »).
- **Choix qui ne diffèrent que par les harakat** (`رَاسِبِينَ` / `رَاسِبَيْنِ` ont le même squelette) ou qui deviennent identiques sans les espaces (`نَظُنُّ هُمْ` / `نَظُنُّهُمْ`) sont refusés ; les formes sans fusion et avec fusion (`اِذْدَكَرَ`, `اِدَّكَرَ`, `اِذَّكَرَ`) se mettent toutes dans `answers`.
- **Les règles de morphologie**, comme pour le chapitre 3 : une règle dont on cite un exemple du professeur est reprise en phrase arabe `RES` (c'est elle, le résumé) ; la raison phonétique n'est donnée que si elle est certaine.
- **Un verset cité en exercice** : tous ses mots sont présentés avant (carte ou astuce traduite). Pour le chapitre 6 : `vocab-7` (le bâton de Mūsā), `vocab-9` à `vocab-11` (les mots des onze exemples de l'exercice 9). Un verset coupé par le livre (25:27 s'arrête à `الرَّسُولِ`) est cité tel quel.
- **Une consigne du professeur en arabe qui emploie un verbe non enseigné** (`أَدْخِلْ ظَنَّ…`) reste en français (la table de `consignes_arabes.py` ne reçoit que les formules sûres : ici quatre, sur le modèle des chapitres 2 et 5).
- **Gradle dans un conteneur neuf** : le premier lancement télécharge Gradle (quelques minutes) ; `miroir.init.gradle` hors du dépôt (voir § 2 sexies et `CLAUDE.md`).

## 2 vicies. Tome 4, cours 7 (`medine-t4/l07`, palier 6, `اِفْعَلَّ`, `اِفْعَالَّ`, `عَسَى`, `رَأَى`) : pièges rencontrés

- **Une grande part du vocabulaire du tableau est déjà enseignée** : `حَاوَلَ`, `سَخِرَ`, `بَدَا` (`w:bada-2`), `رَأَى` (« voir », `w:raa`), `لَعَلَّ`, `قَلَى`, `مِقْلَاةٌ`, `مِزْلَاجٌ`, `تَقْوِيمٌ` (« un calendrier »), les adjectifs de couleur. Un mot de même écriture mais d'un **autre sens** reçoit un id qui le dit (`w:taqwim-2`, `w:raa-think`, `w:asa-hope` car `w:asa` était déjà pris) ; une carte du tome précédent n'est pas modifiée : le synonyme ou le contraire se met sur la **nouvelle** carte (`اِسْتَهْزَأَ` a pour synonyme `سَخِرَ`, `خَفِيَ` a pour contraires `بَدَا` et `ظَهَرَ`). Comparer les squelettes **sans harakat et sans l'article** avant d'écrire `items.json` (script `chk.py` hors dépôt : il signale aussi un verbe qui s'écrit comme un adjectif, `اِحْمَرَّ` / `أَحْمَرُ`, qui ne doivent jamais être dans le même exercice).
- **Un script de chapitre hors dépôt** (`base.py`, `items.py`, `s1.py`… `s6.py`, `chapter.py`, `build.sh`) : `from generateur_contenu import *` copie `write` au moment de l'import ; pour convertir l'arabe écrit entre « » en `{ar|…}`, remplacer `g.write` **dans le module** (`g.write = …`) et appeler `g.write(...)` pour `items.json` (sinon les notes des cartes restent sans balise et le validateur refuse tout). Lancer Python **sans** `-I` pour ses propres scripts (le mode `-I` ne voit pas le dossier du script).
- **Caractères refusés rencontrés** : `←` dans la phrase d'un `fill_gap` (mettre la phrase de départ dans la consigne), `…` dans un exemple ou une explication (même entre `{ar|…}`), `ـِ` (tatweel) dans une explication (écrire `◌ِ`), deux options sans harakat identiques (`الطُّلَّابَ` / `الطُّلَّابُ` : changer le distracteur).
- **`ReviewPlannerTest`** : une activité `grammar` dont tous les exercices ont un `context.dialogue` (comme `practice-1`) échoue : retirer le contexte d'au moins un exercice.
- **Rythme** : le script de contrôle hors dépôt a trouvé quatre présentations d'affilée (`tip, tip, present, present`) et un participe cité comme distracteur avant son astuce ; relancer `build.sh` après chaque correction (le générateur réécrit tous les fichiers, donc aussi les `instructionAr`).
- **Mesures de verbes de couleur** : ne jamais demander en choix deux formes de même squelette (`اِبْيِضَاضٌ` de `اِبْيَضَّ` et `اِبْيِيضَاضٌ` de `اِبْيَاضَّ` ont des squelettes différents : c'est un bon distracteur) ; un `mcq` « arabe → français » entre `اِبْيَضَّ` et `اِبْيَاضَّ` serait ambigu (les deux traductions françaises sont proches) : prendre une autre couleur comme distracteur.
- **`عَسَى`** : les deux versets (9:102 : espoir `يُرْجَى` ; 2:216 : crainte `يُخْشَى`) sont dans un tableau ; la distinction incomplète / complète se pose en **français** (« qu'est-ce que `اللَّهُ` dans… ? ») et en rangement de phrases ; accepter les **deux ordres** dans un `order` (`عَسَى اللَّهُ أَنْ يَهْدِيَهُ`, `عَسَى أَنْ يَهْدِيَهُ اللَّهُ`).
- **`رَأَى`** : `أَرَى زَيْدًا مَرِيضًا` peut se lire « je vois Zayd malade » (état) : toujours donner le sens français dans l'énoncé d'une question sur le nombre de compléments (« au sens “je trouve que…” »). La diapositive écrit `مَفْعُولٌ لَهُ` (faute) pour `مَفْعُولٌ بِهِ` et `أَرَأَيْتُ` pour `أَرَيْتُ` : comme au chapitre 6.

## 2 unvicies. Tome 4, cours 8 (`medine-t4/l08`, palier 7, `اِسْتَفْعَلَ`, `كَيْ`, `إِذَنْ`, `جَعَلَ`) : pièges rencontrés

- **Palier 7** : `"immersion": 7` (le générateur de chapitre prend `IMMERSION=7`). Le code de l'étape C est livré (voir `docs/sources-t4-lecon-8.md`, § Immersion) : au palier 7, la correction d'un exercice montre la réponse arabe, l'explication française s'ouvre sur « Pourquoi ? ». Les chapitres suivants s'écrivent au palier 7 ; le contenu ne change pas par rapport au palier 6. **Livrer le code dans un commit séparé du contenu** et attendre la CI avant de passer un chapitre au palier 7.
- **Chapitre dense** (33 activités, 330 écrans, 64 cartes) : script hors dépôt en pièces (`base.py`, `items.py`, `s1.py` à `s9.py`, `chapter.py`, `build.sh`, `patch*.py` pour les corrections), plus trois contrôles hors dépôt à refaire à chaque chapitre : `chk.py` (squelettes sans harakat et sans article de chaque mot du PDF contre tous les `items.json`, les ids et le texte de tout le contenu), `rythme.py` (8 à 16 écrans, jamais plus de 3 présentations ni 3 exercices du même type d'affilée) et `ordre.py` (chaque mot arabe de chaque écran comparé au reste du contenu et aux cartes déjà présentées : les formes fléchies sont à trier à la main ; un `present` d'un élément cité avant sa carte, par exemple en distracteur de `mcq`, est signalé).
- **Ids pris** : `w:shaqqa` (`شَقَّ`), `w:zahir` (`ظَاهِرٌ`) : les nouveaux mots reçoivent `w:shaqqa-flat`, `w:zahir-2` ; `إِذَنْ` et `نَوَّمَ` ont le même squelette que `إِذْنٌ`, `نَوْمٌ` (autres mots, jamais dans le même exercice).
- **Un tableau de vocabulaire du professeur contient des cases douteuses** : `لَبِسَ` pour `كَسَا` (n'habille pas quelqu'un), `اِسْتَضَلَّ` pour contraire de `اِسْتَهْدَى`, `حَظَّرَ` avec shadda. Ne reprendre que ce qui est sûr, et le noter dans `docs/sources-t4-lecon-N.md`.
- **Chiffres arabes-indiens dans un texte du livre** : les chiffres `٥` et `١` apparaissent dans une image de page comme les lettres « هـ » et « ا » séparées (`بـ هـ ا أَلْفَ رِيَالٍ` = `بـ ١٥ أَلْفَ`) : agrandir (`PIL` : recadrer et ×3) avant de déclarer une phrase illisible. Ne jamais écrire de `+`, `=`, `…`, tiret `–` ni tatweel dans un texte arabe (même dans l'exemple d'une carte).
- **`fill_gap` à deux trous** (la particule, puis le verbe) : les options sont partagées entre les deux trous ; mettre des distracteurs de squelette différent (`يَسْتَفْسِرُوا` / `يَسْتَفْسِرُونَ` : différents ; `يَظُنَّ` / `ظَنَّ`). Le validateur refuse un `order` qui accepte deux jeux d'étiquettes différents (`وَقَدِ` / `وَقَدْ`) et deux `answers` qui ne diffèrent que par les harakat.
- **Un énoncé « faux » doit être faux en arabe**, pas seulement dans le cours : `قَدْ` peut précéder un présent (Coran 61:5) ; un vrai/faux « après قَدْ on ne met pas de présent » est faux ; poser « le verbe est au passé » (vrai). Idem pour « toujours » avec `ة` ou `جَعَلَ` (autres emplois : « mettre »).
- **Un exemple classique ajouté (`إِذَنْ أَظُنُّكَ صَادِقًا`)** : le dire (« n'est pas dans les diapositives »), le citer entièrement et ne le demander qu'en `question` française.
- **Les explications de `sort` se relisent** : « le passé n'a ni préfixe ni `وا` » était faux (le passé pluriel finit par `وا`) ; « le verbe commence par `يُ` » était faux (seul le passif).
- **Typographie arabe du projet** : `ذٰلِكَ`, `هٰذَا`, `هٰذِهِ`, `الرَّحْمٰنِ`, `لٰكِنَّ` avec l'alif suscrit ; la hamza de liaison après une voyelle ou un mot qui se termine par une voyelle sans signe (`وَقَدِ انْتَهَى`, `وَمَا اسْتَيْقَظْتُ`), mais avec la kasra en début de phrase (`اِسْتَيْقَظْتُ`).
- **Gradle** : `val.sh` hors dépôt = `./gradlew -p core validateContent -q -I miroir.init.gradle` ; le premier lancement télécharge Gradle (~ 1 min) ; `./gradlew -p core test validateContent` complet : quelques minutes.

## 2 duovicies. Tome 4, cours 9 (`medine-t4/l09`, palier 7, le verbe de quatre lettres) : pièges rencontrés

- **Chercher d'abord ce que les défis des tomes précédents interrogent déjà** : les mesures `فَعْلَلَ`, `تَفَعْلَلَ`, `اِفْعَلَلَّ`, `اِفْعَنْلَلَ` étaient posées en questions dans les défis 6 et 7 du tome 3 (reprises des quiz du professeur) sans avoir été enseignées. Avant d'écrire, `grep` les formes dans tout le contenu (items, astuces, défis) et reprendre **exactement** les mêmes formes (`يُفَعْلِلُ`, `فَعْلَلَةٌ`, `تَفَعْلُلٌ`, `اِفْعِلَّالٌ`, `اِفْعِنْلَالٌ`) ; chercher aussi les phrases `p:` (`p:hadith-ahd` existait) et les mots déjà enseignés sous un autre emploi (`w:basmala`, `w:itmaanna`). Une règle déjà enseignée (la damma du présent, chapitre 4) se reprend en `RAPPEL` arabe avec la phrase d'origine (`grep` de `يُضَمُّ أَوَّلُ`).
- **Un cours très chargé en notes** (ici seize notes de grammaire, dont la plupart sans exercice dans le livre) : une note du livre = une activité `grammar` courte (8 à 11 écrans) avec son astuce (règle du professeur en `RES`, exemples du livre), puis les exercices de la note ; les exercices du livre qui existent vraiment (ici 1 à 5, 7, 9, 13 à 16) vont dans `practice-N`. Placer le vocabulaire des exercices **avant** une note qui cite un de ses mots (ici `غَرْغَرَ` avant `مَا` de durée).
- **Une carte ne donne jamais la réponse d'un exercice du livre** (le présent et le nom d'action des verbes de l'exercice 3 ne sont pas dans les notes des cartes) ; les formes que les diapositives donnent déjà sont dans les astuces, pas dans les cartes.
- **Pièges du validateur rencontrés** : `هٰذَا` suivi d'un nom féminin même éloigné par une préposition (`قَبْلَ هٰذَا عِدَّةَ كُتُبٍ`) : réordonner la phrase et le noter ; `…` (U+2026) interdit même dans un `{ar|…}` ou une explication ; la lettre `هـ` (tatweel) dans `ق هـ ق هـ` : écrire `ق ه ق ه` ; une cellule vide dans un tableau (une colonne « fréquence » sans valeur) : écrire « une autre façon possible » ; du gras `**…**` à l'intérieur d'un `«…»` arabe converti en `{ar|…}` ; un `sort` dont deux cartes ont le même squelette (`زَلْزَلَ` passé et `زَلْزِلْ` impératif) ; `typing` : deux réponses de squelettes différents sont acceptées (`زَلْزَلَةٌ` et `زِلْزَالٌ`), pas deux qui ne diffèrent que par les harakat ; l'impératif d'un verbe doublé séparé du PDF (`اشْدُدْ`) est écrit `اُشْدُدْ` (hamza de liaison à damma).
- **Fautes du PDF** : le verset 2:260 est cité « البقرة 265 » ; l'hadith qudsī écrit `قُمْ إِلَى` pour `قُمْ إِلَيَّ` ; le texte du livre est presque sans voyelles (vocaliser et noter les choix : `أَفَيُسَجِّلُ`, `إِذَنْ أُتَرْجِمَهُ`, `خَمْسَ عَشْرَةَ سَنَةً`) ; le tableau de l'exercice 15 contient `لَانَ` (bāb discuté) et `تَقَعَّرَ` (sens non donné) : ne pas les reprendre.
- **Outils hors dépôt qui ont servi** : `chk.py` (squelettes sans harakat et sans article de chaque mot comparés à tous les `items.json` et aux ids : les mots de trois lettres donnent beaucoup de faux positifs, vérifier à la main), `rythme.py` (8 à 16 écrans, jamais plus de 3 présentations ni 3 exercices du même type d'affilée, finir sur une production), `ordre.py` (chaque mot arabe de chaque écran comparé au reste du contenu et aux cartes déjà présentées : il a trouvé un verbe du tableau récapitulatif cité avant sa carte, et des distracteurs de mots non enseignés). `build.sh` hors dépôt : supprime les JSON du chapitre, relance les scripts, puis `tools/consignes_arabes.py l09 --ecrire --remplacer`, `validateContent`, `controle_qualite.py l09`, `controle_arabe.py`.
- **Consignes arabes** : six formules ajoutées à la table (`عَيِّنِ الْفِعْلَ الرُّبَاعِيَّ.`, `عَيِّنْ ضَمِيرَ الْفَصْلِ.`, `عَيِّنِ الْمُنَادَى.`, `اُكْتُبْ وَزْنَ هٰذَا الْفِعْلِ.`, `أَثُلَاثِيٌّ أَمْ رُبَاعِيٌّ؟`, `أَمُضَارِعٌ أَمْ مَصْدَرٌ؟`…), puis `--remplacer` à chaque reconstruction (le générateur réécrit tous les fichiers). `tools/__pycache__` est suivi par git : ne pas committer sa modification (`git checkout tools/__pycache__`).

## 2 tervicies. Tome 4, cours 10 (`medine-t4/l10`, palier 7, les pronoms) : pièges rencontrés

- **Une leçon de morphologie de pronoms** : options qui ne diffèrent que par les harakat (`إِيَّاكَ` / `إِيَّاكِ`, `أَنْتَ` / `أَنْتِ`) : ne jamais les mettre dans le même `mcq` / `match` / `sort` ; le français de l'énoncé précise « (à un homme) », le nombre et le genre. Les `fill_gap` prennent des options de squelettes différents (`إِيَّاهُ` / `إِيَّاهَا` / `إِيَّاهُمْ`) ; un « toi » seul donne deux réponses justes.
- **Le français s'accorde avec le nom français, pas avec le genre arabe** (« les cahiers : je les leur ai donnés », « la bague (`خَاتَمٌ`, masculin en arabe) : me l'a donnée ») : le dire dans l'explication.
- **Un exercice du livre dont la réponse est dans le tableau du professeur** (le pluriel de `دُرْجٌ`) : mettre le pluriel sur la carte plutôt que d'exiger un mot jamais présenté ; ajouter le pluriel que le livre ne donne pas (`خَوَاتِمُ`) sur la carte aussi.
- **Une règle du professeur trop générale** (« rangs différents : on peut coller ou séparer ») : ajouter la précision classique certaine (1ʳᵉ ou 2ᵉ personne avant la 3ᵉ) ; ne jamais écrire « toujours » pour « même rang : séparer » (Ibn Mālik admet des exceptions) : « selon le professeur ».
- **Le pronom de « moi »** est le `ي` seul ; le `ن` de `نِي` est la nūn de protection. **`ى` → `ي` au présent est faux en général** (`دَعَا` → `يَدْعُو`).
- **Un verbe de réponse du livre à relire sur l'image** : le livre écrit `لَنْ نَنْسَى` (« nous »), pas `أَنْسَى` ; zoomer et comparer chaque réplique au PDF.
- **Outils hors dépôt** : `base.py` (convertit « arabe seul » en `{ar|…}`, `Q` pour une question arabe avec `hint`), `items.py`, `s1.py` à `s8.py`, `chapter.py`, `build.sh` (supprime les JSON, régénère, `consignes_arabes.py l10 --ecrire --remplacer`), `val.sh` (validateur), `rythme.py`, `ordre.py`, `chk.py`.

## 2 quatervicies. Tome 4, cours 11 (`medine-t4/l11`, palier 7, le complément absolu) : pièges rencontrés

- **Un exercice du livre qui n'est qu'une note** (l'exercice 2 donne seulement la définition et les huit sortes de substituts) : le répartir en activités `grammar` courtes (ici dix), une notion par activité, chacune avec son astuce (règle du professeur en `RES`, exemples du livre), sa carte du terme nouveau et ses exercices. Les exercices 3 à 9 vont dans `practice-N`.
- **Les exemples d'une note sont parfois la réponse d'un exercice** (le nom d'unité et le nom de manière de l'exercice 8 et 9 sont dans la note qui les précède) : dans l'astuce, prendre d'**autres verbes** (`ضَرَبَ`, `نَظَرَ`, `مَشَى`, `قَعَدَ`) ; ne montrer le verset et le hadith de la note qu'**après** les saisies. Une carte ne donne jamais la réponse d'un exercice du livre.
- **Une différence qui ne tient qu'à une voyelle** (`فَعْلَةٌ` nom d'unité / `فِعْلَةٌ` nom de manière, `قُبْلَةٌ` / `قِبْلَةٌ`) : jamais de `sort` de formes arabes seules (voyelles masquées : la même écriture), ni deux choix de même squelette. Ranger des **phrases françaises** (« une seule fois » / « comme un lion »), poser la voyelle en question française, et savoir que la saisie ignore les harakat (elle ne contrôle donc pas la voyelle).
- **Plusieurs analyses possibles** : écarter l'exemple (`أَحْسَنَ الْقَصَصِ`, `نَبَاتًا`), ou ne poser que ce qui est sûr (`إِخْرَاجًا`). Un mot que la phrase rend ambigu (`دَرْسٌ` est aussi un nom d'action, `سُبْحَانَ` en est un) ne doit pas être touché dans un `spot` « nom d'action » : choisir une phrase sans autre nom d'action.
- **Les synonymes d'un tableau du professeur** ne sont pas tous de vrais synonymes (`طَفَّفَ` pour `خَفَّفَ`, `اِسْتَكْتَبَ` pour `أَمْلَى`, `سَفَرَ` pour `تَبَرَّجَ`) : ne reprendre que ceux qui sont sûrs, et le dire dans l'astuce du tableau. Un synonyme d'un mot **déjà appris** (`عَلَى رِسْلِكَ` pour `مَهْلًا`) reçoit sa propre carte (avec le synonyme dans `synonyms`) pour qu'une question de synonyme reste possible.
- **Un vers ou un verset dans un exercice** : tous ses mots sont traduits dans l'écran (astuce, traduction de l'exemple, `fr` du `spot`) ; une réplique de dialogue avec plusieurs versets se coupe en un verset par ligne ; les références se mettent dans la traduction (« Coran 4:164 »).
- **Pièges du validateur rencontrés** : `،` arabe entre deux `{ar|…}` dans une cellule de tableau (écrire `ou` ou `,`) ; cellule vide (écrire `—`) ; `…` dans un `explain` (même dans `{ar|…}`) ; étiquette d'`order` avec espace (`يَا أَيُّهَا` : deux étiquettes) ; deux réponses de `typing` qui ne diffèrent que par le tanwin d'un mot en `ة` (`ضَحْكَةٌ` / `ضَحْكَةً`) ; distracteur de `mcq` de même squelette que la réponse (`جِلْدٌ` pour `جَلَدَ`) ; espace avant `:` dans un arabe entre « » (`أَيْ: قَدِمْتَ`, sans espace) ; `كُلّ` (shadda sans voyelle) signalé par `tools/controle_arabe.py` : écrire `كُلٌّ`, `بَعْضٌ`, `أَيٌّ`.
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (convertit « arabe seul » en `{ar|…}`, raccourcis `qa` / `qaf` / `qfa` / `qf`), `items.py`, `s1.py` à `s8.py`, `chapter.py`, `build.sh` (supprime les JSON du chapitre, relance les scripts, puis `consignes_arabes.py l11 --ecrire --remplacer`, le validateur et `controle_qualite.py l11`), `chk.py` (squelettes sans harakat des mots du PDF contre tous les `items.json`), `rythme.py` et `ordre.py`. Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier (il le vide et le réécrit).

## 2 quinvicies. Tome 4, cours 12 (`medine-t4/l12`, palier 7, le complément de cause) : pièges rencontrés

- **Une carte peut faire échouer le validateur sur un autre tome** : une carte de nom masculin dont l'écriture sans voyelles est celle d'une particule (`مَنٌّ` comme `مِنَ`, `مَنْ`) fait croire que `مِنَ` est un nom masculin : le validateur refuse alors `هٰذِهِ مِنَ الْهِنْدِ` (tome 1, chapitre 7). Ne pas créer la carte ; gloser le mot dans l'astuce. Chercher aussi le squelette de chaque nouvelle carte parmi les **particules** (`مِنْ`, `عَنْ`, `فِي`, `إِنَّ`…) et pas seulement parmi les noms.
- **Ids déjà pris** : `w:halla` (`حَلَّ`) et `w:adha` (`عَاذَ`) existaient ; `w:qaraa` est `قَرَأَ` (l'id de `قَرَعَ` serait `w:qaraa-knock`). Comparer les ids avant d'écrire `items.json` (la commande de contrôle `grep -rn '"id": "w:xxx"'` suffit).
- **Une note du livre qui explique un mot du texte** : ici le texte contient `هَلَّا` et `لَا` coordonnant, que le livre n'explique que dans les exercices 5 et 9. Les deux notes passent **avant les dialogues** (`grammar-5`, `grammar-6`), avec les exemples du professeur ; le texte les reprend ensuite en « formes à remarquer ». Le même principe vaut pour les mots d'exemples : les sentiments (`رَغْبَةٌ`, `رَهْبَةٌ`, `مَحَبَّةٌ`…) sont présentés avant la grammaire.
- **Ce qu'on met en carte** : les tableaux du professeur, les termes de grammaire et les mots qui servent d'exemple à la leçon ; **pas** de carte pour les mots qui n'apparaissent que dans une phrase d'un exercice du livre (ils sont glosés dans l'astuce d'ouverture de l'activité, avec la traduction française de chaque phrase). Un mot absent des cartes mais cité dans un exercice se contrôle par script (`ordre.py` : chaque mot arabe d'un exercice, comparé au reste du contenu et aux écrans précédents).
- **La correction des saisies ignore les harakat** : le cas et le tanwin d'un complément (`خَوْفًا` / `خَوْفٌ`) ne se contrôlent donc pas en saisie ; poser le cas en `question` française (« que devient `خَوْفٌ` ? ») et choisir le mot en `fill_gap` avec des options de squelettes différents. Deux réponses d'un `typing` qui ne diffèrent que par une voyelle (`كَتَبْتَ` / `كَتَبْتِ`) comptent comme doublon : n'en garder qu'une.
- **Un complément qui peut s'écrire de deux façons** : quand les trois conditions sont réunies, le complément de cause est à l'accusatif **ou** au génitif avec `لِ` (Ibn Mālik : `وَلَيْسَ يَمْتَنِعْ مَعَ الشُّرُوطِ`). Accepter les deux dans les `answers` d'un `typing`, ne jamais poser « il faut l'accusatif » quand tout est réuni, et ne pas demander « quelle condition manque » pour `لِمَرَضِكَ` ou `لِإِكْرَامِكَ غَدًا` (plusieurs conditions manquent) : demander la raison **donnée par le professeur**, avec des distracteurs faux pour la phrase.
- **Une condition du professeur plus large que son exemple** : `قَلْبِيٌّ` (« œuvre du cœur ») couvre les sentiments **et** les buts (`تَأْدِيبًا`, `قَصْدَ الْإِصْلَاحِ`) ; ne jamais le réduire à « un sentiment », sous peine de rendre les exercices du livre incohérents avec le cours. Les fautes de ce genre se trouvent en relisant la règle contre **tous** les exemples des exercices.
- **Une analyse discutée** (`خَوْفًا وَطَمَعًا`, `رِئَاءَ النَّاسِ` : complément de cause ou état) n'est jamais demandée en repérage ; l'astuce dit « on peut les analyser comme… ».
- **Un complément annexé** (`خَشْيَةَ إِمْلَاقٍ`, `قَصْدَ الْإِصْلَاحِ`) : le `spot` fait toucher le premier terme, avec la consigne française « Touche le premier mot du complément de cause. » (jamais « le mot à l'accusatif » : le complément d'objet et les verbes après `أَنْ` le sont aussi ; l'arabe `عَيِّنِ الْمَفْعُولَ لِأَجْلِهِ` ne porte pas la précision) ; pour un complément seul, la formule arabe de la table suffit.
- **Pièges du validateur rencontrés** : un `spot` accepte 2 à 12 mots, sans espace dans un mot (la formule `صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ` ne peut pas être une seule étiquette : couper la phrase) ; un titre d'activité arabe doit être balisé (écrire un titre français) ; `…` interdit même dans une explication (`{ar|مَخَافَةَ أَنْ…}`) ; un `order` n'accepte que des réponses qui emploient les **mêmes** étiquettes (pas `خَشْيَةَ` / `مَخَافَةَ` dans deux réponses) ; une lettre isolée ou `ات` dans une réponse : écrire `◌َاتٌ` ; `sort` : les catégories arabes se passent en tuple `("ar", …)`.
- **Hamza** : `خِطْءٌ` / `خِطْءًا` (hamza sur la ligne après le sukun, comme `جُزْءًا`) ; le PDF et certains textes écrivent `خِطْأً`. Versets : `مَرْضَاتِ` (le PDF écrit `مَرْضَاةِ`).
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (convertit « arabe seul » en `{ar|…}` avec `.strip()` des espaces intérieurs, règle `g.write`, raccourcis `Q` / `QF`), `items.py`, `s1.py` à `s7.py` (une partie chacune), `chapter.py` (n'écrit que les activités qui existent : pratique pour valider en cours de route), `build.sh` (supprime les JSON du chapitre, relance tout, puis `consignes_arabes.py l12 --ecrire --remplacer`), `val.sh`, `chk.py` (squelettes des mots du PDF), `rythme.py` (8 à 16 écrans, jamais 4 présentations ni 3 exercices du même type d'affilée), `ordre.py` (mots non enseignés avant un exercice). **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 sexvicies. Tome 4, cours 13 (`medine-t4/l13`, palier 7, la précision `التَّمْيِيزُ`) : pièges rencontrés

- **Un terme déjà enseigné ailleurs** : `التَّمْيِيزُ` (`w:tamyiz`) a une carte au tome 2 (chapitre 3) et est cité aux tomes 2 et 3 (nombres, `كَمْ`, comparatif). Ne pas le redéfinir : le rappel `revue-1` redit où on l'a vu, sans carte ; seuls les deux termes nouveaux (`تَمْيِيزُ الذَّاتِ`, `تَمْيِيزُ النِّسْبَةِ`) ont une carte. Les quatre mots du tableau déjà enseignés (`خَطٌّ`, `لَوْحَةٌ`, `ذَرَّةٌ`, `مِتْرٌ`) vont dans un tableau d'astuce, pas en cartes ; chercher avec les **squelettes sans harakat** (script `chk.py`) avant d'écrire `items.json` (`w:saa` existait : `w:saa-mesure`).
- **Une leçon courte, un vocabulaire d'exemples** : les exemples du professeur emploient des mots nouveaux (`خُلُقٌ`, `سِعْرٌ`, `غَرَسَ`, les unités). Les mettre en cartes **avant** la grammaire (`vocab-1` à `vocab-3`), et les mots du texte (`بَهْجَةٌ`, `حَجْمٌ`, `صُنْعٌ`) avant le texte (`vocab-4`). Les mots qui ne sont que dans un exemple (`مَنًا`, `ذِرَاعٌ`, `عَسَلٌ`, `سَمْنٌ`, `رَاحَةٌ`, `سَحَابٌ`, `مِلْءٌ`) sont glosés dans l'astuce, sans carte ; un nom qui est masculin ou féminin n'a pas de `gender` (et la note le dit : `صَاعٌ`).
- **Règles « sauf… » du professeur** : la diapositive dit qu'on peut mettre la précision au génitif « sauf la précision du rapport et celle du nombre ». Ne pas écrire « jamais » : le nombre suit ses propres règles (tome 2), et pour le rapport le professeur annonce un détail plus tard ; reprendre sa phrase (« d'après le professeur ») et la lui attribuer.
- **La saisie ignore les harakat mais pas l'alif du tanwin** : `سُكَّرًا` (accusatif) et `سُكَّرٍ` (annexion) n'ont pas le même squelette ; lister **chaque** forme dans `answers` (`رِطْلٌ سُكَّرًا`, `رِطْلٌ مِنْ سُكَّرٍ`, `رِطْلُ سُكَّرٍ`). En revanche `رِطْلٌ` / `رِطْلُ` ont le même : une seule réponse suffit. Une voyelle (`فُعْلٌ`) se pose en `question` française.
- **Pièges du validateur rencontrés** : `…` dans une note de carte (`مَيَّزَ بَيْنَ… وَ…`) ; `ات` seul (écrire la règle en français ou `◌َاتٌ`) ; un « « … » » français qui entoure un arabe entre « » (reformuler sans imbriquer les guillemets) ; un titre d'activité qui contient de l'arabe (« sur la mesure فُعْلٌ ») ; un arabe non vocalisé dans une note (`كيلو غراما` : écrire `كِيلُو غِرَامًا`) ; `ReviewPlannerTest` : une activité `grammar` dont **tous** les exercices ont un `context.dialogue` (`practice-1`) échoue, retirer le contexte d'un exercice.
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (convertit « arabe seul » en `{ar|…}`, `Q` / `QF`), `items.py`, `s1.py` à `s7.py`, `chapter.py`, `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l13 --ecrire --remplacer`), `val.sh`, `chk.py`, `rythme.py`, `ordre.py` ; Gradle dans un conteneur neuf : `miroir.init.gradle` avec les deux blocs de `CLAUDE.md` et de ce document, le premier lancement dure une minute. **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 septvicies. Tome 4, cours 14 (`medine-t4/l14`, palier 7, l'état en détail) : pièges rencontrés

- **Un cours qui reprend une notion du tome précédent** (l'état, tome 3, chapitre 2) : `revue-1` (aucune carte, bloc `RAPPEL` de la définition du tome 3) puis des `grammar` pour ce qui est nouveau (les cinq propriétaires, les justifications, le lien). Pas de tableau de vocabulaire dans ce cours : les cartes sont les termes du professeur (`صَاحِبُ الْحَالِ`, `مُسَوِّغٌ`…), les participes des exemples et les mots du texte ; les mots d'une seule phrase d'exercice sont glosés dans l'astuce d'ouverture.
- **Validateur** : l'espace avant `:` devient une espace insécable **même dans `{ar|…}`** (écrire `«مُسْرِعًا: حَالٌ …»`) ; une lettre isolée `وا` est « non vocalisée » (écrire `«◌ُوا»`) ; `«ـهُ»` (tatweel) est refusé (écrire `«هُ»`) ; `/` et `…` sont interdits dans un texte arabe, même d'explication. **`chapter.json` écrit par le script** doit passer par `conv(conv_t(…))` (sinon les espaces insécables manquent dans le titre et la description).
- **Ids pris** : `w:rahim` (miséricordieux) existait : `رَحِمٌ` (la parenté) est `w:rahm-kin`.
- **Terme d'une consigne arabe** : `الْحَالِيَّةَ` (de `عَيِّنِ الْجُمْلَةَ الْحَالِيَّةَ`) doit être enseigné **avant** la première consigne qui l'emploie (une note de l'astuce de `grammar-8`). Un comparatif (`أَقْوَى`) ou une forme fléchie utilisés dans un `spot` sont glosés dans l'astuce d'ouverture.
- **Voyelles masquées** : `لَا يَدْخُلْ` (interdiction) et `مَا يَدْخُلُ` (négation) deviennent identiques sans harakat : le trou porte la consigne « pour exprimer une interdiction » ; ranger des phrases en « négation » / « question » avec `مَا`, `لَمْ`, `هَلْ`, `أَ` (jamais `لَا` seul) ; pour distinguer l'interdiction de la négation, prendre le pluriel (`لَا تَدْخُلُوا` / `لَا تَدْخُلُونَ`).
- **Un énoncé français sans genre** (« Pourquoi as-tu prié assis ? ») accepte `صَلَّيْتِ` : écrire « (à un homme) » ou accepter les deux formes.
- **Un `spot` sur une analyse discutée** (`هٰذَا الْهِلَالُ طَالِعًا` : le démonstratif ou le prédicat ; `مَيْتًا` dans 49:12) : poser la question avec la réponse du professeur en `question` française, ou ne pas la poser ; ne jamais `spot` le propriétaire.
- **Un « il faut » du professeur** (« le propriétaire indéfini a besoin d'une justification », « l'état est facultatif ») : écrire « en principe », « en général » (un hadith de l'exercice montre un état sans justification ; retirer un état peut changer le sens).
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (conversion « arabe seul » → `{ar|…}`, raccourcis `QA` / `QFA` / `QF`), `items.py`, `s1.py` à `s8.py` (`s8.py` écrit aussi `chapter.json` et ajoute `l14` à `level.json`), `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l14 --ecrire --remplacer`), `val.sh`, `chk.py` (squelettes sans harakat des mots du PDF contre tous les `items.json`), `rythme.py`, `ordre.py` (mots non enseignés avant un exercice ; ses faux positifs : hamza de question collée, préfixe `ن`, pluriel brisé). **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 octovicies. Tome 4, cours 15 (`medine-t4/l15`, palier 7, l'exception `الِاسْتِثْنَاءُ`) : pièges rencontrés

- **Le cas d'un nom ne se pose pas en choix arabes** : `الشِّرْكَ` / `الشِّرْكُ`, `اللَّهُ` / `اللَّهَ`, `الْمُدِيرَ` / `الْمُدِيرِ` ont le même squelette (le validateur refuse deux options de `fill_gap`, deux choix de `question`). Poser le cas en `question` française avec des choix français (« l'accusatif : «الشِّرْكَ» » / « le nominatif : «الشِّرْكُ» »), ou choisir des options de squelettes différents (`حَامِدًا` / `حَامِدٌ` / `حَامِدَانِ` ; un duel, un pluriel). Une saisie (`typing`) ne contrôle pas le cas non plus (sauf l'alif du tanwin).
- **Une leçon de grammaire où une règle a deux réponses justes** (après une négation : l'accusatif ou le cas du mot précédent) : le trou accepte les deux (`gaps.answers`), la saisie liste les deux, et l'astuce le dit. Penser aussi aux autres phrases justes pour une saisie : `مَا` / `لَا` / `لَمْ`, la préposition répétée après `إِلَّا` (`إِلَّا بِحَامِدٍ`), le pronom collé ou isolé.
- **Un énoncé français qui oriente vers une autre phrase juste** : « Personne n'a compris la leçon, sauf… » appelle `مَا فَهِمَ أَحَدٌ الدَّرْسَ…` (exception complète) alors que l'exercice est vidé : écrire « Seul … a compris la leçon ». « Quelqu'un est-il absent, sauf Ḥāmid ? » se lit « Ḥāmid est présent » : « Quelqu'un d'autre que Ḥāmid est-il absent ? ».
- **Une note qui contredit le classement du chapitre** : le relecteur a trouvé deux fois une étiquette fausse (« complète et affirmative » pour une exception coupée) : relire chaque exemple contre les classifications du chapitre (liée / coupée, complète / vidée, affirmative / non affirmative) ; `لَا` + passé existe (souhait) : ne jamais écrire « `لَا` ne peut pas précéder un passé », choisir un distracteur qui n'est pas un mot de négation (`فِي`).
- **Générateur** : les catégories d'un `sort` en français sont des **chaînes** (`"liée"`) ; un tuple est lu comme de l'arabe (`("ar", …)`) ; `…` (U+2026) et `/` sont interdits **dans un arabe balisé** : écrire `«مَا جَاءَ إِلَّا» …` (le point de suspension en dehors) et `«A» ou «B»` ; un titre de chapitre ne peut pas contenir de lettre arabe hors `{ar|…}`.
- **Deux cartes de même traduction** (`خَلَا` et `عَدَا`, tous deux « sauf ») : le validateur refuse ; différencier la traduction (« souvent en `مَا خَلَا` ») et ne jamais les poser en `match` / `mcq`.
- **Versets du livre** : comparer à Ḥafṣ ; le livre écrit `قَلِيلًا` en 4:66 (lecture d'Ibn ʿĀmir) : donner `قَلِيلٌ` et le dire. Une analyse discutée (le type d'exception du verset 26:77) n'est jamais posée en exercice ; poser seulement ce qui est certain (le cas).
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (conversion « arabe seul » → `{ar|…}`, raccourcis `QA` / `QAF` / `QFA` / `QF`), `items.py`, `s1.py` à `s6.py` (`s6.py` écrit aussi `chapter.json` et ajoute `l15` à `level.json`), `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l15 --ecrire --remplacer`), `chk.py` / `tokens.py` (squelettes des mots du PDF contre tous les `items.json` et le contenu), `rythme.py`, `ordre.py` (ses faux positifs : pluriel ou duel dont le singulier est glosé). **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 novemvicies. Tome 4, cours 16 (`medine-t4/l16`, palier 7, le nūn d'insistance) : pièges rencontrés

- **La correction des saisies ignore les harakat, la shadda et le sukūn** (`AnswerMatcher`) : `تَذْهَبَانِّ` (duel appuyé) et `تَذْهَبَانِ` (duel simple), ou `تَكْتُبِنَّ` et `تَكْتُبْنَ`, ont les mêmes lettres : une saisie ne peut pas les départager. Pour ces formes, poser un choix de squelettes différents (`تُسَافِرَانِّ` / `تُسَافِرْنَانِّ` / `تُسَافِرُنَّ`) ou une question française ; réserver la saisie aux formes dont les lettres changent (`تَكْتُبُنَّ`, `تَضْرِبْنَانِّ`, `اِمْشِيَنَّ`). Le validateur refuse deux options de même squelette dans un `fill_gap` ou un `question` (`حَارِبْ` / `حَارَبَ`) : prendre un distracteur d'une autre forme (`مُحَارِبٌ`).
- **Un cours de morphologie fait fabriquer des tableaux d'étapes** (`تَكْتُبُونَ` + `نَّ` → `تَكْتُبُونَنَّ` → `تَكْتُبُوْنَّ` → `تَكْتُبُنَّ`) : les montrer en tableau `Étape | Forme | Ce qui se passe`, jamais en `sort` de formes arabes seules (voyelles masquées : `تَذْهَبَنَّ`, `تَذْهَبُنَّ`, `تَذْهَبِنَّ` sont identiques). Pour ranger par voyelle, ranger des **cartes françaises** (« toi, un homme », « vous, des hommes », « toi, une femme »).
- **Les réponses d'un exercice du livre ne sont pas toujours données** (l'exercice 3 : « mets le verbe en réponse d'un serment »). Les déduire de la règle **et** du texte du livre (`لَسَوْفَ أُؤَلِّفُ` applique le séparateur `سَوْفَ`), poser chaque phrase en deux écrans (« le nūn est-il obligatoire ? », puis saisie) et noter la lecture choisie dans `docs/sources-t4-lecon-N.md`.
- **Fautes de copie du livre** : une hamza avec damma à la place de la hamza de liaison (`أُخْرُجْ` pour `اُخْرُجْ`), `أَحْفَظْ` pour `اِحْفَظْ` dans une liste d'impératifs, une shadda sur `لا أدخّن` qui change le verbe (`دَخَّنَ`). Zoomer (`pdfimages -png -f N -l M`, puis recadrer avec Pillow) avant de conclure.
- **Un « toujours » ou « jamais » du professeur** : la règle « pas de nūn après une négation » est la sienne ; l'écrire « le professeur n'admet pas… » (`revue-2`) et ne jamais présenter comme absolu ce qui admet des exceptions de poésie. Une règle classique ajoutée (`سَوْفَ` séparateur) est signalée « n'est pas dans les diapositives ».
- **Ids** : `w:bidaa` existait (`بِضْعَةٌ`) : `w:bidaa-innovation`. Un mot du tableau déjà enseigné (`بَارِزٌ`) dont le tableau donne synonymes et contraires reçoit une **nouvelle** carte (`w:bariz-2`) : on ne modifie pas l'ancienne.
- **Icônes d'activité** : seulement les noms existants (`star`, `book`…) ; `pencil` et `trophy` sont refusés ; le bilan n'a pas d'icône.
- **Générateur** : `tf` prend `(arabe, français)` pour un énoncé arabe (une chaîne seule est lue comme du français) ; un titre d'activité ne contient pas d'arabe ; `order(..., punct="؟")` accepte la ponctuation arabe.
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (arabe entre « » converti en `{ar|…}`, raccourcis `Q` / `QF` / `QFA`), `items.py`, `s1.py` à `s7.py`, `chapter.py` (n'écrit que les activités qui existent), `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l16 --ecrire --remplacer`), `val.sh`, `chk.py` / `known.py` (squelettes des mots contre tout le contenu), `rythme.py`, `ordre.py`. **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.** Gradle dans un conteneur neuf : `miroir.init.gradle` avec les deux blocs ; premier lancement ~1 min, puis ~5 s ; `./gradlew -p core test validateContent` complet ~1 min 15.

## 2 tricies. Tome 4, cours 17 (`medine-t4/l17`, palier 7, le diptote) : pièges rencontrés

- **Une leçon de théorie sur des noms déjà vus** (le diptote est enseigné depuis le tome 1) : chercher d'abord ce qui existe (`grep` des termes dans tout le contenu : `الْمَمْنُوعُ مِنَ الصَّرْفِ`, `غَيْرُ مُنْصَرِفٍ`, `عِلَّةٌ`, `أَلِفُ التَّأْنِيثِ` en astuce seulement) ; `revue-1` reprend ce qu'on sait en blocs `rappel` (arabe d'abord), et seuls les termes nouveaux (les raisons, `الصَّرْفُ`) ont une carte.
- **Les raisons du diptote** : le professeur range les raisons en sens (nom propre, adjectif) et forme (six) ; ne jamais classer deux fois un même nom (`حَمْرَاءُ` = adjectif **et** alif du féminin ; `أَحْمَدُ` = nom propre **ou** adjectif) dans un `sort` « deux raisons / une seule » ; préférer des noms communs (`صَحْرَاءُ`, `مَسَاجِدُ`, `دُنْيَا`) pour « une seule raison ». Les mots discutés (`أَشْيَاءُ`, `قُزَحُ`, `أَفْغَانِسْتَانُ`) servent d'exemples mais jamais de question sur leur raison.
- **Un « ى » ou un « اء » final n'est pas toujours le signe du féminin** (`مَعْنًى`, `مَاءٌ`, `سَمَاءٌ`) ; `حُمَّى` : ne pas écrire « tout nom en ى n'a pas de tanwin ». Un adjectif ne devient pas diptote par le `ة` du féminin (`عَائِشَةٌ` adjectif garde son tanwin, `عَائِشَةُ` prénom non).
- **Caractères et validateur** : pas de tatweel même pour une terminaison (`«ـانُ»` : écrire `«◌َانُ»`) ; pas de `…` dans un `{ar|…}` ; `«اء»` seul est refusé (écrire `{ar|◌َاءُ}`). Un `fill_gap` à deux trous dont les options sont les deux raisons (`الْعَلَمِيَّةُ` / `الْوَصْفِيَّةُ`) interdit de permuter.
- **Les traductions de versets et de formules** : `الْحَمْدُ لِلَّهِ` = « louange à Allah » (formule du dépôt) ; `أَحْكَمُ الْحَاكِمِينَ` = « le plus sage des juges » ; `أُولَاءِ` est le démonstratif de **proximité** (« ceux-ci »).
- **Outils hors dépôt** (scratchpad, `ch/`) : `base.py` (arabe entre « » converti en `{ar|…}`, raccourcis `Q` / `QF` / `QFA`), `items.py`, `s1.py` à `s8.py`, `chapter.py`, `build.sh`, `val.sh`, `known.py` (squelettes des mots contre tout le contenu), `rythme.py`, `ordre.py`. **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 untricies. Cours bonus de sarf (niveau `sarf-1`, « الصَّرْفُ • Morphologie 1 ») : un chapitre par conversation

Tout est déjà en place (niveau, plan, outils, écran `fill_table`) : voir `docs/sarf1-vue-densemble.md` (à lire en entier : § 2 le contenu de chaque partie, § 6 les points de langue à trancher, § 11 la façon de faire du professeur, § 12 la procédure). Pour le chapitre N (partie `Introduction N` du professeur) :
1. **Le PDF** du chapitre doit être joint à la conversation : le lire **visuellement** (Read avec `pages`), jamais le texte brut. Sans PDF, le demander.
2. **Squelette** : `LURATA_NIVEAU=sarf-1 python3 tools/nouveau_chapitre.py N` (titres, `number`, `label`, palier 7 viennent de `tools/sarf-1_plan.json` ; il avertit si le titre arabe est provisoire : le vérifier sur le PDF et le corriger dans `chapter.json` **et** dans le plan).
3. **Déjà enseigné** : `LURATA_NIVEAU=sarf-1 python3 tools/deja_enseigne.py` (presque tous les verbes d'exemple sont déjà des cartes : ne pas redoubler les ids `w:`). Le chapitre est surtout des `review` sans carte, des `grammar` pour le nouveau et des `fill_table` pour produire.
4. **Écrire** avec le générateur : `LURATA_NIVEAU=sarf-1 LURATA_CHAPITRE=0N python3 mon_script.py` (script hors du dépôt), `tbl_fill(...)` pour les tableaux. Ordre et rythme comme le professeur (vue d'ensemble § 11) ; un exercice ne demande que ce qui est enseigné avant lui.
5. **Consignes arabes** (palier 7) : `LURATA_NIVEAU=sarf-1 python3 tools/consignes_arabes.py lNN --ecrire` **après** le script de génération ; les termes de sarf des tomes 3 et 4 sont tous disponibles (le garde-fou « à partir de » ne joue pas pour ce niveau).
6. **Contrôles** : `LURATA_NIVEAU=sarf-1 python3 tools/controle_qualite.py lNN`, `./gradlew -p core test validateContent`, aperçu `tools/preview_content.py`, puis la **relecture indépendante** (§ 4, trois relecteurs). Attention particulière aux points du § 6 de la vue d'ensemble.
7. **Publier** (§ 5) et mettre à jour `docs/sarf1-vue-densemble.md` (tableau d'état) et `docs/sources-sarf1-lecon-N.md` (fiche du chapitre, sur le modèle de `docs/sources-t4-lecon-9.md`).

**Pièges rencontrés au chapitre 1** (`l01`, introduction) :

- **Presque tout est déjà enseigné** (balance `فَعَلَ`, `مُجَرَّدٌ`, `مَزِيدٌ فِيهِ`, `وَزْنٌ`, `مِيزَانٌ`, `حَالٌ`, `أَصْلٌ`) : `deja_enseigne.py` + `grep` des termes du PDF dans tout le contenu (les définitions du naḥw et du ṣarf étaient déjà posées dans `medine-t3/q01`). Les homographes d'un autre sens reçoivent une nouvelle carte : `w:sarf-2` (la morphologie ; `w:sarf` = le tanwin), `w:bina-2` (une construction ; `w:bina` = l'invariabilité) ; jamais dans le même exercice que leur jumeau, distracteurs explicites.
- **`order`** : `answers` est une liste de listes d'étiquettes (`[["مَا", "حَالُ", …]]`), pas une liste de phrases (le validateur refuse alors tout le fichier, et signale ensuite à tort « la dernière activité n'est pas un quiz »).

**Pièges rencontrés au chapitre 2** (`l02`, le verbe dépouillé et les six portes) :

- **Le PDF d'une partie commence par un rappel de la précédente** (diapositives 5 à 9 : balance, dépouillé / augmenté) : un `review` court et différent de celui du chapitre précédent (questions nouvelles), sans carte ; le contenu vraiment nouveau est petit (ici : deux types de verbe dépouillé, les dictionnaires).
- **Le professeur n'en montre que cinq des six portes** (il omet `فَعِلَ يَفْعِلُ`) : redonner les six du tome 3 et le dire. Chercher dans le PDF le verbe exact de chaque exemple de l'exercice (`نَعُمَ`, pas `نَعِمَ`).
- **Un exercice sans corrigé dans le PDF** (la mesure de sept verbes) : les verbes qui perdent une lettre à l'impératif (`كُلْ` = `عُلْ`, `اِسْعَ` = `اِفْعَ`) ne se pèsent pas comme un verbe sain ; enseigner la convention classique **avant** l'exercice (activité `grammar-2`), n'accepter que la pesée du mot tel qu'il est et signaler le doute à l'utilisateur dans la fiche. Le présent d'un verbe à finale défectueuse accepte les deux écritures (`يَفْعَلُ`, `يَفْعَى`).
- **`tbl_fill`** : au plus 4 lignes et 12 cases à écrire ; la première colonne est donnée ; `instruction=` reçoit la question du professeur (arabe) via `consignes_arabes.py` ; garder `hint` pour l'aide française. Un `order` sert de dernier écran (trois mesures dans l'ordre passé, présent, impératif : étiquettes de squelettes différents).
- **Rythme** : le script de contrôle hors dépôt (8 à 16 écrans, jamais 4 présentations ni 3 exercices du même type d'affilée, mots arabes absents du reste du contenu) n'a rien trouvé à corriger ; l'ordre d'enseignement n'a signalé que les cartes du chapitre et les formes de réponses.

**Pièges rencontrés au chapitre 5** (`l05`, deux lettres (2) et trois lettres) :

- **Un chapitre de reprise dont l'exercice est déjà résolu dans les diapositives** : quatre des sept verbes de l'exercice (`تَعَالَمَ`, `اِسْوَدَّ`, `اِخْضَرَّ`, `اِسْتَفْهَمَ`) ont leurs formes sur les diapositives du professeur. Montrer dans les astuces ses **autres** exemples, garder ceux-là pour l'exercice et le dire dans une note ; les tableaux à remplir des `revue-*` prennent d'autres verbes déjà enseignés.
- **Le `tbl_fill` d'une ligne sans traduction** se passe en **liste** de cases (un couple `(cases, None)` est lu comme des cases) ; une case de nom d'action en `ة` accepte `ٌ` et `ً` en `fill_table` (`harakat: true`) mais pas en `typing` (« réponses en double ») ; un `BRK` dont le `fr` contient une lettre arabe doit la baliser (`«ح»`).
- **Deux mesures de même squelette** (`أَفْعَلَ` et `اِفْعَلَّ` donnent `افعل`) : jamais dans le même `sort`, `mcq` ou `question`.
- **Le professeur simplifie** : « `لَهُ وَزْنٌ وَاحِدٌ` » pour les verbes à trois lettres ajoutées (il en existe d'autres, `اِفْعَالَّ` vu au tome 4) : ne pas écrire « une seule mesure » ni « neuf mesures » ; dire « le professeur ne donne ici que… ».
- **Une saisie « français → arabe » sur un verbe de pluriel de sens** (« ils ont étudié ensemble ») accepte un pluriel arabe juste (`تَدَارَسُوا`) : poser la forme avec la racine et la mesure (« écris `دَرَسَ` à la mesure `تَفَاعَلَ` ») ou ajouter la consigne « un verbe de la mesure… » ; accepter les synonymes des cartes (`تَسَاعَدَ`) et l'ordre verbe, objet, sujet.
- **Explications** : « la 2ᵉ lettre du passé » est ambigu (la 1ʳᵉ est l'alif de liaison) : dire « la 2ᵉ lettre de la racine » ; ne pas appeler « verbe simple » le passé d'un verbe augmenté ; « devenir très rouge » contredit les cartes du tome 4 (« il est devenu rouge ») : attribuer l'intensité au professeur.
- **Outils hors dépôt** (scratchpad, `ch5/`) : `base.py` (arabe entre « » converti en `{ar|…}` par un remplacement de `g.write` dans le module), `items.py`, `s1.py` à `s5.py` (une partie chacune, `s5.py` écrit aussi `chapter.json`), `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l05 --ecrire --remplacer`, le validateur et `controle_qualite.py l05`), `rythme.py` et `ordre.py`. **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

**Pièges rencontrés au chapitre 6** (`l06`, le verbe de quatre lettres) :

- **Le PDF d'une partie ne contient pas tout ce que le plan lui prête** : le plan (`docs/sarf1-vue-densemble.md` § 2) annonçait aussi `اِفْعَلَلَّ` et `اِفْعَنْلَلَ` ; le PDF 6 ne détaille que `فَعْلَلَ` et `تَفَعْلَلَ` (l'arbre ne cite que `اِفْعَلَلَّ`, sans formes). Lire le PDF **en entier** avant de planifier, rappeler le reste en note (jamais en exercice) et le signaler dans la fiche et à l'utilisateur.
- **Le nom d'action de `تَفَعْلَلَ` a le même squelette que son passé** (`تَرَعْرَعَ` / `تَرَعْرُعٌ`, `تَمَضْمَضَ` / `تَمَضْمُضٌ`) : jamais dans le même `sort`, `question` ou `fill_gap`. Même piège pour l'impératif de `فَعْلَلَ` et son passé (`فَلْفِلْ` / `فَلْفَلَ`) et pour l'impératif de `تَفَعْلَلَ` (`تَزَحْزَحْ`). Distracteurs de squelette différent : le présent (`يَتَ…`), l'impératif du verbe d'action, le nom d'action d'un autre verbe de la mesure `فَعْلَلَ` (déjà enseigné ; jamais un mot nouveau comme distracteur).
- **Une classification par nature, pas par lettre** : dans `قَتَّلَ` le `ت` répété est aussi l'une des dix lettres d'ajout, dans `تَعَلَّمَ` le `ل` répété aussi. Un `sort` « répétition / lettres d'ajout / les deux » classe par nature ; l'explication dit que la répétition est une copie de la racine, et aucun exercice ne demande « quelle lettre » est répétée.
- **Un verbe de l'exercice sans sens donné** (`عَقْرَبَ`) : pas de carte ; une note dit que le professeur ne le traduit pas et que ses quatre lettres de racine sont celles de `عَقْرَبٌ` (« un scorpion », `w:aqrab`) ; ne jamais inventer un sens.
- **Un mot du professeur cité sans traduction** (`عَرَّجَ`) : le citer dans un tableau sans l'employer dans une phrase française, et le dire.
- **Validateur** : `sort` à cartes de même squelette, `fill_gap` à options de même squelette, `question` à choix de même squelette ; un arabe suivi de `:` (`«لَهُ وَزْنٌ وَاحِدٌ : فَعْلَلَ»`) n'est pas balisé par le script de base (écrire deux `«…»` et la ponctuation française entre eux) ; un `spot` accepte des lettres seules comme mots.
- **Outils hors dépôt** (scratchpad, `ch6/`) : `base.py` (arabe entre « » converti en `{ar|…}` par un remplacement de `g.write` dans le module, raccourcis `QA` / `QF` / `QFA`), `items.py`, `s1.py` à `s3.py` (`s3.py` écrit aussi `chapter.json`), `build.sh` (efface les JSON avec `"${D:?}"/*.json` : l'outil refuse `rm -f $D/*.json`, puis relance tout et `consignes_arabes.py l06 --ecrire --remplacer`), `rythme.py` (8 à 16 écrans, jamais 4 présentations ni 3 exercices du même type d'affilée) et `ordre.py` (mots arabes absents du reste du contenu : il ne signale que des formes fléchies ou des réponses de tableaux). **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

**Pièges rencontrés au chapitre 8** (`l08`, le sarf des noms) :

- **Un PDF de diapositives sans exercice** (22 pages) : tous les exercices sont de nous. Les écrire sur les exemples du professeur et sur des mots déjà enseignés, jamais sur un exemple dont la graphie est douteuse (deux exemples de sept lettres de la page 11 : `اِشْتِيبَاب`, `غَضْرَفُوط` ; on prend `اِسْتِخْرَاجٌ`, sept lettres comptées une à une) ; le dire dans la fiche.
- **`spot`** : `answers` est une liste d'**indices** de mots (`[2]`), pas de mots ; **`match`** : 3 à 5 éléments ; un `mcq` ne prend comme distracteurs que des éléments déjà présentés (ou connus des tomes précédents).
- **Les règles du sarf ont des exceptions cachées** : « un nom invariable ne change jamais de forme » est faux (le duel `هٰذَانِ`, `اللَّذَانِ` est variable) ; « un lieu ou un outil » n'est pas faux pour un nom jāmid (`بَيْتٌ`, `سَيْفٌ`) ; un distracteur de `fill_gap` comme `لَمْ يَأْخُذْ` est grammatical. Se demander à chaque distracteur : « existe-t-il une phrase arabe juste avec lui ? ».
- **Un mot classé avant sa leçon** : ne ranger comme dérivé (`جَمِيلٌ`) qu'un mot dont le chapitre a déjà dit qu'il l'est.
- **Un `order` verbe-sujet** : accepter l'ordre verbe d'abord quand la phrase le permet (`يَدُلُّ الْجَامِدُ عَلَى…`) ; une saisie « quelle est la mesure de… » accepte aussi `وَزْنُ X Y.` et `هُوَ عَلَى وَزْنِ Y.`.
- **La parenthèse `(الْمَصْدَرُ)`** est acceptée par le validateur dans un `RES` / un `explain` ; `+` et `=` ne le sont pas (la diapositive `كَاتِبٌ = زَيْدٌ + مَنْ…` se dit en français).
- **Consignes arabes** : trois formules ajoutées à `tools/consignes_arabes.py` (`أَجَامِدٌ أَمْ مُشْتَقٌّ؟`, `عَيِّنِ الِاسْمَ الْجَامِدَ.`) ; relancer `--ecrire --remplacer` après chaque régénération.
- **Outils hors dépôt** (scratchpad, `ch8/`) : `base.py` (arabe entre « » converti en `{ar|…}` en remplaçant `g.write` dans le module), `items.py`, `s1.py` à `s6.py` (`s6.py` écrit `chapter.json`), `build.sh` (supprime les JSON, relance tout, puis `consignes_arabes.py l08 --ecrire --remplacer`, le validateur et `controle_qualite.py`), `rythme.py`, `ordre.py`. **Ne pas lancer `build.sh` pendant qu'un relecteur lit le dossier.**

## 2 duotricies. Cours bonus de grammaire (niveau `ajroumiya`, « النَّحْوُ • Al-Ajroumiya ») : un chapitre par conversation

Niveau, plan et outils sont en place (niveau **vide** tant qu'aucun chapitre n'est écrit) ; **lire en entier `docs/ajroumiya-vue-densemble.md`** : § 2 le contenu bloc par bloc, § 3 le plan des 25 chapitres et des 3 révisions, § 5 ce qui est vraiment nouveau, § 7 les points de langue à trancher, § 8 les décisions, § 11 la façon de faire du professeur. Même procédure que le cours de sarf (§ 2 untricies), avec ces différences :
1. **Les PDF** du chapitre : les leçons listées dans `lecons` de `tools/ajroumiya_plan.json` (une à trois), sur **Google Drive, dossier « Al Ajroumiya »** (`Al Ajroumiya - Leçon N.pdf`, N de 1 à 46 ; ignorer `Al Ajroumiya - Complet.pdf`). Les trouver avec `search_files` (`'1g6oqodF286mwjmVhhfET_fEaSOtBVw4M' in ancestors`), les télécharger avec `download_file_content` (le fichier PDF est enregistré sur disque), puis les lire **en image** : `Read` avec `pages` (jamais `read_file_content` ni le texte brut collé au cadrage : voyelles et ordre des mots mélangés). Chaque PDF reprend la fin du précédent en rappel ; la page 2 donne le numéro de la leçon. Si le connecteur Drive n'est pas branché, demander les PDF à l'utilisateur.
2. **Squelette** : `LURATA_NIVEAU=ajroumiya python3 tools/nouveau_chapitre.py N` (ou `r01`, `r02`, `r03` pour une révision de bloc) ; titres arabes provisoires à vérifier sur le PDF et à corriger dans `chapter.json` **et** dans `tools/ajroumiya_plan.json`.
3. **Le texte du matn** : chaque passage `قَالَ الْمُصَنِّفُ…` est écrit **exactement comme sur le PDF** ; ses phrases courtes (les définitions) deviennent des **cartes `p:`** (décision 2 : 20 à 40 dans tout le cours) ; le commentaire du professeur est distingué du matn (« selon le professeur » dès que l'avis est le sien).
4. **Déjà enseigné** : `LURATA_NIVEAU=ajroumiya python3 tools/deja_enseigne.py` puis `grep` des termes dans tout le contenu ; presque tout est déjà connu (tomes 1 à 4) : `review` sans carte pour les reprises (blocs `rappel` bilingues du palier 5 et plus), `grammar` pour le nouveau (§ 5 de la vue d'ensemble), exercices d'**analyse** pour pratiquer (écran **`analysis`**, livré : `docs/content-format.md` § 9.17, générateur `analyse` / `ana_word` / `ana_step` ; chaque mot analysé est écrit étape par étape dans l'ordre de la formule du professeur, une étape de plus (la cause) quand la marque est sous-entendue ; interdit dans un défi noté ; `question` à choix arabes / `fill_gap` / `order` restent possibles comme aux tomes 3 et 4). Un exercice ne demande que ce qui est enseigné avant lui.
5. **Voyelles** : `keepHarakat` est posé par le générateur pour ce niveau (les marques de l'iʿrāb sont des voyelles).
6. **Consignes arabes** (palier 7), contrôles, relecture indépendante (trois relecteurs, chaque remarque vérifiée), publication et fiche `docs/sources-ajroumiya-lecon-N.md` (modèle : `docs/sources-sarf1-lecon-9.md`) : comme pour le sarf. Mettre à jour le tableau d'état (§ 12) de la vue d'ensemble.

## 3. Vérifications automatiques

```
./gradlew -p core test validateContent
python3 tools/preview_content.py app/src/main/assets/content/ar <scratchpad>/apercu.html
```
Le validateur doit dire `OK`. Lire l'aperçu HTML en entier, écran par écran, comme un élève.

Ajouter : `python3 tools/controle_qualite.py` (typographie française, nombre d'écrans, bilan en
dernier, voyelles, translit) : doit afficher « Aucun avertissement ».

## Socle de qualité (non négociable, même si l'usage est limité)

Économiser sur la lecture, **jamais** sur ceci : (1) lire les PDF visuellement, page par page ;
(2) validateur + `controle_qualite.py` verts ; (3) relecture indépendante par 3 relecteurs
(arabe / exercices / français-pédagogie) avant tout push ; (4) vérifier soi-même chaque remarque ;
(5) relire l'aperçu HTML ; (6) chercher les explications d'oral ; (7) mettre à jour `docs/sources.md`.
Si la limite d'usage menace : s'arrêter proprement (leçon partielle non publiée) plutôt que de
sauter une de ces étapes, et prévenir l'utilisateur.

## 4. Relecture indépendante (obligatoire)

Lancer **en parallèle** trois sous-agents (pas plus : chacun coûte cher ; les 4 du chapitre 4 n'ont pas apporté plus que 3) `relecteur-arabe` (voir `.claude/agents/` ; si ce
type d'agent n'est pas proposé, lancer un agent général en lui demandant de lire et d'appliquer
`.claude/agents/relecteur-arabe.md`), avec des angles différents :
1. **Arabe** : chaque mot lettre par lettre, cas, accords, pluriels, genres, fidélité aux PDF
   (donner le chemin des PDF).
2. **Exercices** : chaque bonne réponse est juste, aucun distracteur n'est aussi juste, toutes les
   réponses justes sont acceptées, rien n'exige une notion pas encore vue (ordre des sections).
3. **Français et pédagogie** : traductions exactes, explications vraies, explications d'oral
   manquantes et certaines.

Leur demander un rapport **court** (erreurs certaines seulement, pas de recopie du contenu). La 2e relecture se limite au `git diff` des corrections (un seul agent).

Puis **vérifier soi-même chaque remarque** (les relecteurs se trompent aussi) et ne corriger que
ce qui est confirmé. Relancer une relecture sur le diff des corrections.

## 5. Publication

1. Mettre à jour `docs/sources.md` (notions enseignées, choix faits face au PDF, points reportés).
2. Commit en français, clair. Push sur la branche de la conversation.
3. Suivre la CI GitHub jusqu'au bout ; corriger si elle échoue.
4. Donner à l'utilisateur, en français : ce qui a été ajouté, les choix faits (et pourquoi), ce
   qui reste incertain, et le lien direct
   `https://github.com/Leroy-JG/language-learning-app/releases/download/v0.1.<n>/loura.apk`.
5. Proposer de fusionner la branche dans `main` (pull request) pour que la prochaine conversation
   parte de ce travail.
