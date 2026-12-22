# Les dialogues : voix, intonation, traductions et mots cliquables

Chantier demandé par l'utilisateur le 15 décembre (phase bêta), après essai du module des dialogues. Ce document
fixe les décisions et l'état ; il est à lire avant de toucher aux dialogues (écran `dialogue`,
`docs/content-format.md` § 9.10).

## 1. Ce que l'utilisateur a demandé

1. « Écouter le dialogue » doit enchaîner toutes les répliques (seule la première était lue).
2. Chaque personnage a sa voix, du bon genre ; **dans un même dialogue, deux personnages n'ont jamais la même voix**
   (« capital »). Qu'un même personnage change de voix d'un chapitre à l'autre est un moindre mal, à éviter si
   possible.
3. Les questions se disent avec une intonation de question (la voix monte à la fin).
4. La case « Traduction » est **décochée en arrivant sur chaque dialogue** (l'app ne retient pas qu'on l'a cochée).
5. **À partir du tome 2 : plus aucune traduction entière des répliques** (pas même une roue de secours), mais des
   **mots cliquables** : soulignés en pointillé, ils sont prononcés seuls quand on les touche, et une bulle donne la
   traduction et des informations courtes en abrégé (nom / verbe, genre, cas, temps, personne, mode). Mots
   cliquables : ceux qui n'ont pas encore été enseignés à ce point du parcours, plus ceux qui restent difficiles
   (au jugement de l'auteur). Tome 2 : généreux ; tomes 3 et 4 : surtout les mots nouveaux. (Les cours bonus n'ont
   pas de dialogue.)
6. Garder l'app légère : audios en Opus plutôt qu'en MP3 (accord de l'utilisateur, après un essai sur son téléphone).

## 2. Le plan (une version de l'APK par étape)

| Étape | Contenu | État |
|---|---|---|
| 1 | Enchaînement des répliques (`AudioPlayer.playSequence` : pause de 0,45 s, minuterie de secours pour la voix du téléphone), case « Traduction » décochée | **fait** (v0.1.869) |
| 2 | Choix des voix, intonation, distribution des voix entre les personnages, règle de validation | **fait** (voir § 3) |
| 3 | Enregistrer les 1 963 répliques avec Azure, en Opus (WebM) ; puis, si l’essai sur téléphone est bon, convertir les anciens MP3 (`--remplacer-mp3`) | répliques enregistrées (v0.1.875) ; conversion des MP3 à faire après l’essai |
| 4 | Mots cliquables (code, format, outil qui propose les mots, contenu tome par tome, audio des mots seuls) ; retirer la traduction entière d’un chapitre du tome 2 et plus **seulement quand ses mots cliquables sont prêts** | code fait ; contenu en cours (§ 5) |

## 3. Les voix (étape 2, 15 et 16 décembre)

**Depuis le 16 décembre : les 30 voix arabes « Chirp 3 HD » de Google** (`ar-XA`, « arabe générique »), toutes
écoutées et validées par l'utilisateur : arabe littéraire sans accent de pays, liaisons prononcées. 16 voix d'hommes
`m1` à `m16` (`m1` = Charon, la voix principale de l'app : mots, professeur ; puis Achird, Algenib, Algieba, Alnilam,
Enceladus, Fenrir, Iapetus, Orus, Puck, Rasalgethi, Sadachbia, Sadaltager, Schedar, Umbriel, Zubenelgenubi) et
14 voix de femmes `f1` à `f14` (Achernar, Aoede, Autonoe, Callirrhoe, Despina, Erinome, Gacrux, Kore, Laomedeia, Leda,
Pulcherrima, Sulafat, Vindemiatrix, Zephyr). Outil, budget et clé : `docs/comprehension-orale.md` § 5.

- **Voyelle finale** : les voix la prononcent même en fin de phrase (« mina l-bayti »). Choix de l'utilisateur :
  en apprentissage, on prononce toutes les voyelles ; l'astuce sur la pause (`الْوَقْفُ`) du premier dialogue est
  retirée (16 décembre).
- **Questions** : texte tel quel, avec le simple « ؟ » (essai « A », choix de l'utilisateur) ; plus de contour
  d'intonation ajouté.
- **Voix d'Azure (15 et 16 décembre, abandonnées)** : 32 voix écoutées, 13 + 8 gardées puis presque toutes retirées
  par l'utilisateur (accents de pays : un « g » pour ج ; `هٰذَا` lu « hidha » ; pas de voyelle en fin de phrase) ;
  Google les remplace toutes, mots compris.
- **Distribution** : `tools/distribution_voix.py --ecrire` (relançable). Le genre d'un personnage est celui de sa voix.
  Les personnages fréquents ont une voix fixe (le professeur : `m1`, la voix principale de l'app ; Ḥāmid `m2`,
  ʿAlī `m3`, Aḥmad `m4`, Ibrāhīm `m5`, Muḥammad `m6`, le narrateur `m7`…), les autres une voix tirée de leur nom ;
  dans chaque dialogue, une voix déjà prise est remplacée par la suivante. Résultat : 0 dialogue avec deux
  personnages sur la même voix (au plus 10 hommes dans un dialogue, pour 16 voix). Les écoutes (`listening`) gardent leurs voix (déjà distinctes et enregistrées).
- **Validation** : deux personnages d'un même dialogue ou d'une même écoute sur la même voix = erreur
  (`distinctVoices` dans `Validator.kt`).

## 4. L'enregistrement (étape 3)

- `Audio.recorded` inclut les répliques des dialogues (environ 2 000 audios, 119 000 caractères). Le 16 décembre,
  tous les audios de l'app (10 846, environ 244 000 caractères) sont réenregistrés avec les voix Google.
- **Format** : les nouveaux fichiers sont en Opus dans un conteneur WebM (24 kbit/s, mono ; environ 3,2 Ko par
  seconde de voix contre 6 Ko en MP3), écrits dans un vrai fichier (pas un flux) pour que le WebM ait sa durée et son
  index. Le nom du fichier (empreinte) ne change pas : seule l'extension. L'app essaie `.webm` puis `.mp3`
  (`Audio.variants`) ; la validation accepte l'un ou l'autre ; `--nettoyer` supprime un MP3 remplacé par un WebM.
  Le WebM n'est pas compressé dans l'APK (`androidResources.noCompress`).
- **Contrôle par reconnaissance vocale** : l'outil d'Azure (`--reconnaitre`) est retiré avec Azure. À refaire, si
  l'utilisateur le souhaite, avec la reconnaissance vocale de Google (Speech-to-Text ; la clé actuelle est restreinte
  à Text-to-Speech). Écouter aussi le prénom `عَمْرُو` (le `و` final ne doit pas se prononcer).
- Plus d'anciens MP3 : tout est réenregistré en Opus le 16 décembre (`--nettoyer` retire les fichiers Azure).

## 5. Les mots cliquables (étape 4)

**Code (livré)** : champ `glosses` de chaque réplique (`DialogueLine`, `docs/content-format.md` § 9.10) :
`{ "w": 2, "fr": "le sens dans la phrase", "tags": "n f pl nom", "note": "précision facultative" }`, `w` = numéro du
mot (réplique coupée aux espaces, ponctuation collée comprise, à partir de 0). `tags` = codes de `GlossTag`
(`core/.../content/GlossTags.kt`, vérifiés par la validation) : nature (`n`, `npr`, `adj`, `nact`, `pa`, `pp`, `v`,
`pron`, `dem`, `rel`, `interr`, `adv`, `prep`, `part`, `expr`), puis pour un verbe temps (`passe`, `present`, `imp`)
[`passif`] personne (`1`, `2`, `3`) genre nombre et, pour le présent seulement, son cas (`nom`, `acc`, `jus`, comme
dans les leçons : jamais « indicatif » ni « subjonctif ») ; pour les autres mots genre, nombre (`sg`, `du`, `pl`) et
cas (`nom`, `acc`, `gen`, `inv`). L'app (`ui/activity/DialogueWords.kt`) souligne le mot en pointillé ; le toucher le
prononce seul (voix du personnage, audio enregistré : un mot seul garde sa fin, « kitābun ») et ouvre une bulle :
sens, analyse abrégée (« v. passé · 3ᵉ p. m. sing. », « n. f. plur. · nom. »), note, légende des abréviations sur un
bouton. **Code couleur** (demande de l'utilisateur, 16 décembre) : nom (`اِسْمٌ`) bleu, verbe (`فِعْلٌ`) orange,
particule (`حَرْفٌ`) violet, sur le mot touché, le mot de la bulle et la mention « Nom · اسم » (le pointillé reste toujours gris, 16 décembre : sa couleur trahissait la nature du mot) ; la partie du discours
vient de la nature en tête de l'analyse (`GlossTag.wordClass`) : pronom, démonstratif, relatif, adverbe et interrogatif
(sauf `هَلْ`) sont des noms ; `expr` n'a pas de couleur (vert de l'app). `"translation": false` sur l'écran retire la case « Traduction » (mis par l'outil quand on écrit les mots).

**Outils** : `python3 tools/mots_dialogues.py medine-t2 lNN --compact` (chaque réplique, ses mots numérotés et la carte
qui leur ressemble : ✓ enseigné avant, `=` dans ce chapitre, `après` plus tard, `?` rien trouvé ; ressemblance
grossière, à juger) ; on écrit un fichier JSON `{ "<id écran>": { "<n° réplique>": [[w, sens, codes, note?], …] } }`
puis `python3 tools/ecrire_gloses.py fichier.json --voir` (affiche chaque mot désigné, pour contrôle, et réécrit
toutes les gloses des répliques citées) ; ensuite `validateContent`, `audioManifest`, `generate_audio.py`, relecture.

**Quels mots** (décision de l'utilisateur) : tous les mots pas encore enseignés à ce point du parcours, plus ceux
qui restent difficiles (au jugement de l'auteur). Tome 2 : généreux (formes conjuguées, pronoms collés, pluriels
brisés, mots du chapitre, particules du point de grammaire) ; mots très connus du tome 1 laissés sans glose
(`يَا`, `مِنْ`, `هُوَ`, `نَعَمْ`…), prénoms sans glose sauf s'il y a quelque chose à dire (pas de tanwin…). Tomes 3
et 4 : surtout les mots nouveaux. Vérifier la **fin** de chaque dialogue (un oubli de répliques s'est produit).

**Conventions de rédaction (tirées des relectures)**
- « X annexé à Y » désigne toujours le **premier** nom (comme dans le cours : `بَابَ` annexé à `الْفَصْلِ`) ; pour le
  nom au génitif : « au génitif : {ar|Y} lui est annexé ».
- Pas de règle trop générale : « la plupart », « le plus souvent », « ici ». Exemples corrigés : les cinq noms
  (`أَبُوكَ`, mais `أَبِي` avec « mon ») ; diptotes (« ne prend pas de kasra », pas « jamais ») ; nom propre féminin
  sans tanwin = terminé par `ة` ou de plus de trois lettres (`هِنْدٌ` peut prendre le tanwin) ; prénoms en `◌َانُ` :
  « la plupart » ; `لَيْسَ` nie « d'ordinaire » le présent ; pluriel d'objets repris « le plus souvent » au féminin
  singulier ; le comparatif reste au masculin singulier quand il est suivi (même implicitement) de `مِنْ` ;
  `أَمْسِ` garde sa kasra sans article ; `بْنُ` sans alif entre un prénom et celui du père ; après `يَا`, un prénom
  seul prend la damma, un nom annexé est à l'accusatif (« ici la fatha », mais `أَبَا`) ; après `كَمْ`, le nom est
  « d'ordinaire » à l'accusatif (génitif après une préposition) ; seul le pluriel féminin régulier en `◌َاتٌ` prend
  la kasra à l'accusatif (`أَوْقَاتًا`) ; `فَعْلَانُ` sans tanwin seulement si son féminin est `فَعْلَى` ; nom propre
  étranger sans tanwin s'il a plus de trois lettres (`نُوحٌ`) ; l'alif du `مَا` « qui interroge » tombe après une
  préposition (`بِمَ`, mais `بِمَا` relatif).
- `بَلَى` : « réponse à une question négative ; elle affirme ce que la négation nie » (pas « contredit »).
- Nombres : « de onze à dix-neuf » tant que les dizaines ne sont pas vues ; 11-19 invariables (`inv`).
- Arabe cité dans une note : jamais de tatweel `ـ` ni de `…` ; une terminaison s'écrit avec `◌` (`{ar|◌ُونَ}`).
- `sg` seulement quand le singulier est le point (après `كَمْ`, un nombre, un comparatif) ; un cas invisible peut être
  omis (`أَخِي`) ; genre indiqué sur les adjectifs et les pluriels.
- Les notes n'emploient pas une notion pas encore enseignée sans l'expliquer simplement. Le cas du présent (`nom`,
  `acc`, `jus`) ne s'écrit qu'à partir du chapitre qui l'enseigne (tome 2, `l12`) ; pas de « participe » (`pa`,
  `pp`) avant le cours 27 du tome 2 (`adj` à la place) ; « ici » pour une marque qui sert à plusieurs personnes
  (`تَ` « tu » ou « elle », `يَ` « il », « ils », « elles ») ; « Tu » avec majuscule quand on s'adresse à Allah.

**Tome 1 (16 et 17 décembre, demande de l'utilisateur)** : mots cliquables pour les 66 dialogues ; **le 17 décembre,
la case « Traduction » est retirée aussi au tome 1** (l'élève doit comprendre par l'arabe) et **tous les mots sont
cliquables** (2 166 mots), les mots très courants compris (« dans », « ô », « où », « ceci », « oui »), les prénoms
(« Zayd (un prénom) ») et les pays. Pas de cas avant le chapitre 5 (les trois cas) ; pas de cas pour le présent ; un
nom appelé après `يَا` : `inv` à partir du chapitre 11 (invariable), sans cas avant, sans cas s'il est annexé
(`يَا أَخِي`) ; « nom propre féminin de plus de trois lettres : pas de tanwin » (`هِنْدٌ` le prend). Relu par des
relecteurs indépendants. **Audio des mots seuls à générer** dans une session ouverte sur l'environnement
« language-learning-app » (clé Google) : `./gradlew -p core audioManifest` puis `python3 tools/generate_audio.py` ;
d'ici là, la voix du téléphone les lit.

**État** : tomes 2, 3 et 4 entièrement écrits (pas de dialogue au chapitre 13 du tome 2 ni au chapitre 1 du tome 3) ; tout est relu et corrigé. Les cours bonus n'ont pas de dialogue. Au tome 3, on glose les mots nouveaux (cartes du chapitre ou d'un chapitre plus loin, mots absents des cartes ; `tools/mots_dialogues.py` marque parfois ✓ un mot proche, comme `أَيْ` pris pour `أَيُّ`) et les formes difficiles, avec moins de notes. Validation stricte avant chaque envoi : vérifier le code de sortie de Gradle, et, si la commande de validation passe par un tube (`| tail`), mettre `set -o pipefail` (sans lui, un échec est parti sur GitHub trois fois).

## 6. Les illustrations des scènes (16 décembre)

Demande de l'utilisateur : une bannière large et basse en haut de chaque dialogue des tomes 1 et 2, qui montre la
scène (classe, rue, marché, maison…) en dessin simple et arrondi, **sans aucun visage** ; les formes sont celles de Loura, mais les couleurs sont celles d'une vraie scène (thobes blancs, abayas sombres, tapis, fruits, bus…), pas la palette de l'app (demande du 17 décembre) (têtes
pleines, sans traits). Les textes d'introduction des dialogues (`intro`) sont retirés des tomes 2 à 4 ; le tome 1 les
garde.

- Dessin : `tools/scenes_dialogues.js` (décors, personnages, objets) ; une scène par écran `dialogue` dans
  `tools/scenes_dialogues.json` (décor, personnages, objets). Rendu : `node tools/scenes_dialogues.js <dossier_png>`,
  puis conversion en WebP (qualité 76, 1200 × 460) dans `app/src/main/assets/scenes/<id de l'écran, « . » et « # »
  remplacés par « _ »>.webp` (121 images, 2,5 Mo).
- Demandes du 17 décembre (deuxième version du dessin) : **de la profondeur** (une caméra à un point de fuite :
  pièces avec mur du fond, murs latéraux, plafond et carrelage ou parquet qui fuient ; meubles en boîtes 3D ;
  dehors, une ville lointaine pâlie par l'air, des maisons au milieu, un trottoir en perspective et un élément au
  premier plan ; la taille des personnes suit leur place au sol) ; **des personnages de dos** (en classe avec le
  professeur, les étudiants sont assis de dos au premier plan, d'autres étudiants aux tables du milieu, le
  professeur au fond près du tableau ; champ `dos` pour les autres scènes) ; **des tenues variées** (hommes :
  thobe, chemise, pull ou veste avec pantalon, ceinture et chaussures ; femmes : abaya, ou tunique et jupe longue,
  voile de couleur sobre : les couleurs des femmes, jugées bonnes par l'utilisateur, sont gardées) ; **des
  palmiers dattiers dessinés comme de vrais** (tronc à écailles, palmes pennées qui retombent, dattes) et des
  arbres feuillus ; **pas seulement des pays arabes** (champ `style: "tempere"` : rue ou école aux toits de
  tuiles et aux arbres ; dix scènes, choisies parmi celles dont le dialogue ne nomme ni mosquée ni ville arabe ;
  la rue du dialogue sur William « d'Angleterre » en fait partie).
- Lieux variés (22 décembre) : 81 scènes sur 121 se passaient dans quatre décors identiques. Cinq salles de classe, quatre
  salons, trois rues et trois écoles de Médine (dont une au soleil couchant), une rue et une école en automne, et un chapitre
  sur deux en miroir : `VARIANTES` et `choisirLieux` dans le script. Les scènes d'un même chapitre gardent leur lieu ;
  `"variante"` et `"miroir"` dans le JSON imposent un choix (à faire si le dialogue parle de l'heure ou de la saison).
- App : `SceneBanner` (`ui/activity/ScreenContents.kt`) affiche l'image si elle existe pour l'écran (rien sinon).
- Histoire d'Ibrāhīm (`medine-t2/r03`, `r04`) : aucun prophète ni idole dessiné, seulement des paysages (une cité
  ancienne, le ciel de nuit avec l'astre et la lune, le soleil).
- Un nouveau dialogue des tomes 1 et 2 : lui ajouter sa scène dans le JSON et régénérer.
