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
| 3 | Enregistrer les 1 963 répliques avec Azure, en Opus (WebM) ; puis, si l'essai sur téléphone est bon, convertir les anciens MP3 (`--remplacer-mp3`) | en cours |
| 4 | Mots cliquables (code, format, outil qui propose les mots, contenu tome par tome, audio des mots seuls) ; retirer la traduction entière d'un chapitre du tome 2 et plus **seulement quand ses mots cliquables sont prêts** | à faire |

## 3. Les voix (étape 2, 15 décembre)

**Essais écoutés par l'utilisateur** : les 32 voix arabes d'Azure (16 hommes, 16 femmes), une phrase test des fins de
mots, trois réglages d'intonation.

- **Écartées** : les voix syriennes (`ar-SY-LaithNeural`, `ar-SY-AmanyNeural`, lisent mal l'arabe vocalisé :
  `فُتِحَ` reconnu « سته »), et, sur l'avis de l'utilisateur après écoute des fins de mots, `ar-OM-AbdullahNeural`,
  `ar-TN-HediNeural` et `ar-TN-ReemNeural`.
- **Gardées** (`course.json`) : 13 voix d'hommes `m1` à `m13`, 8 voix de femmes `f1` à `f8` (une par « famille »).
- **Familles** : plusieurs voix d'Azure ont exactement le même rythme et la même mélodie (mesurés : même durée au
  centième, mélodie corrélée à 0,95 et plus) et ne diffèrent que par le timbre. Hommes : A {Hamed}, B {Hamdan,
  Rami, Ismael}, C {Moaz, Bassel, Saleh, Taim}, D {Fahed, Jamal}, E {Ali}, F {Shakir}, G {Omar}. Femmes : Z
  {Zariyah}, Fa {Fatima, Amina, Layla}, L {Laila, Iman, Maryam}, R {Rana, Sana}, N {Noura, Mouna}, S {Salma}, Ay
  {Aysha}, Am {Amal} ; une seule voix par famille est gardée chez les femmes.
- **Pause en fin de phrase** (`الْوَقْفُ`) : les voix ne prononcent pas la voyelle finale du dernier mot d'une phrase
  (« mina l-bayt »). C'est la prononciation de l'arabe littéraire ; l'utilisateur a choisi de la garder (option 1)
  et de l'expliquer une fois : astuce `medine-t1.l01.dialogue-1#pause`, avant le premier dialogue.
- **Intonation des questions** : version « B » des essais, choisie par l'utilisateur pour toutes les questions
  (`CONTOUR_QUESTION` dans `tools/generate_audio.py` : la hauteur monte d'environ 20 % sur les derniers 40 % de
  chaque phrase terminée par « ؟ » ; une réplique de plusieurs phrases est découpée, seules les questions montent).
- **Distribution** : `tools/distribution_voix.py --ecrire` (relançable). Le genre d'un personnage est celui de sa voix.
  Les personnages fréquents ont une voix fixe (le professeur : `m1`, la voix principale de l'app ; Ḥāmid `m2`,
  ʿAlī `m3`, Aḥmad `m4`, Ibrāhīm `m5`, Muḥammad `m6`, le narrateur `m7`…), les autres une voix tirée de leur nom ;
  dans chaque dialogue, une voix déjà prise ou d'une famille déjà présente est remplacée par la suivante.
  Résultat : 0 dialogue avec deux personnages sur la même voix ; 5 dialogues (8 à 10 hommes) avec deux voix d'une
  même famille, faute de familles. Les écoutes (`listening`) gardent leurs voix (déjà distinctes et enregistrées).
- **Validation** : deux personnages d'un même dialogue ou d'une même écoute sur la même voix = erreur
  (`distinctVoices` dans `Validator.kt`).

## 4. L'enregistrement (étape 3)

- `Audio.recorded` inclut maintenant les répliques des dialogues (1 963 audios, 118 257 caractères, offre gratuite
  d'Azure).
- **Format** : les nouveaux fichiers sont en Opus dans un conteneur WebM (24 kbit/s, mono ; environ 3,2 Ko par
  seconde de voix contre 6 Ko en MP3), écrits dans un vrai fichier (pas un flux) pour que le WebM ait sa durée et son
  index. Le nom du fichier (empreinte) ne change pas : seule l'extension. L'app essaie `.webm` puis `.mp3`
  (`Audio.variants`) ; la validation accepte l'un ou l'autre ; `--nettoyer` supprime un MP3 remplacé par un WebM.
  Le WebM n'est pas compressé dans l'APK (`androidResources.noCompress`).
- **À faire après l'essai sur téléphone** : `generate_audio.py --remplacer-mp3` régénère les 3 948 anciens audios en
  Opus (avec la nouvelle intonation des questions), puis `--nettoyer`.

## 5. Les mots cliquables (étape 4, à concevoir)

Décisions déjà prises : abréviations validées par l'utilisateur, par exemple
« `كِتَابَ` « livre » · n. m. · acc. », « `ذَهَبْتُ` « je suis allé » · v. passé · 1ʳᵉ p. sing. »,
« `يَذْهَبَ` « (qu'il) aille » · v. présent · 3ᵉ m. sing. · subj. », avec une légende des abréviations ; le mot
touché est prononcé seul, dans la voix du personnage (audio enregistré : petits fichiers). Chaque mot annoté est
écrit et relu à la main (règle n° 1) ; un outil proposera les mots candidats (pas encore enseignés à ce point du
parcours, d'après `tools/deja_enseigne.py`) et reprendra traduction et genre des cartes déjà relues. Ordre : tome 2
d'abord, par lots de quelques chapitres.

Question ouverte : un mot dit seul est en position de pause, donc sans sa voyelle finale (`كِتَابَ` → « kitāb ») ;
faut-il forcer la voyelle finale pour qu'on entende le cas que la bulle annonce ? À trancher avec l'utilisateur.
