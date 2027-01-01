# Compréhension orale (tomes 3 et 4)

Décision de l'utilisateur (11 décembre) : ajouter de vraies écoutes, **sans le texte**, aux tomes 3 et 4,
écrites par nous (elles ne viennent pas des PDF du professeur), à la façon des extraits des CD de manuels.
Ce document fixe le cahier des charges, la liste des écoutes et la façon de les écrire.

## 1. Cahier des charges (demandé par l'utilisateur)

- **Où** : une écoute par chapitre **au maximum**, et pas dans tous les chapitres : seulement là où le thème du
  chapitre sert vraiment à converser (se présenter, voyager, acheter, se soigner, louer, s'informer…). Pas
  d'écoute « pour en faire ».
- **Durée** : 60 à 120 secondes (environ 90), pour pouvoir écouter trois fois.
- **Arabe** : arabe littéraire, entièrement vocalisé, avec les mots et les formes **déjà enseignés à ce point du
  parcours** ; au plus **5 à 6 mots nouveaux**, enseignés plus tard dans les tomes 1 à 4 (aucun mot que les
  quatre tomes n'enseignent pas), qui ne gênent pas la compréhension d'ensemble.
- **Présentation** : un court texte qui dit où l'on est (chapitre, point de grammaire, situation : « un
  message vocal », « un appel », « une émission de radio ») et **ne donne aucun indice sur le contenu**.
- **Questions** : 4 à 7 par écoute : choix unique (`question`), choix multiples (`multi`) ou réponse libre
  écrite en arabe (`typing` avec `ask: question`, corrigée avec la tolérance habituelle de l'app).
- **Formats variés et actuels** : message vocal, appel, conversation, podcast, radio, annonce, visite guidée.
- **Zéro erreur** : arabe, traduction, questions, code et intégration ; relecture indépendante comme pour une
  leçon (règle n° 1 de `CLAUDE.md`).
- **Voix** : enregistrées avec Google Chirp 3 HD (16 décembre ; Azure du 11 au 16 décembre) ; un audio manquant est lu par la voix
  du téléphone, comme pour les dialogues.

## 2. Les dix écoutes

Toutes dans une partie « Compréhension orale » placée juste avant le bilan du chapitre (le quiz), quand tout le
vocabulaire du chapitre est vu. Fichier d'activité `ecoute.json` (id `<niveau>.<chapitre>.ecoute`).

| Tome · chapitre | Point du chapitre | Format | Titre et situation | Voix | Questions |
|---|---|---|---|---|---|
| T3 · 3 (`l03`) | le passif, la date de naissance | appel | « Un appel au bureau de la faculté » : un étudiant dont le sac a été volé demande une nouvelle carte | m1, m2 | français |
| T3 · 6 (`l06`) | noms de lieu et de temps | message vocal | « Un message vocal du responsable » : le responsable d'une sortie au salon du livre | m2 | français |
| T3 · 8 (`l08`) | défini et indéfini | conversation | « Une cliente à la librairie » : une mère achète des fournitures pour ses enfants | m1, f1 | français |
| T3 · 12 (`l12`) | adverbes de temps et de lieu, `لَوْ` | visite guidée | « La visite de l'université » : un ancien étudiant guide un nouveau | m1, m2 | arabe + aide FR |
| T3 · 14 (`l14`) | le nom de relation, `إِذَا` | reportage radio | « Un reportage à la radio de l'université » : trois étudiants étrangers à une exposition | f1, m2, m1, m3 | arabe + aide FR |
| T4 · 1 (`l01`) | verbe et complément, `يَجِبُ`, `إِيَّاكَ وَ…` | conversation | « Chez le médecin » : un étudiant malade chez le médecin de l'université | m1, m2 | arabe + aide FR |
| T4 · 6 (`l06`) | la mesure `اِفْتَعَلَ` | radio en direct | « L'émission du matin » : circulation, chaleur, une auditrice appelle | m1, f2 | arabe + aide FR |
| T4 · 8 (`l08`) | `اِسْتَفْعَلَ`, `كَيْ`, `إِذَنْ` | appel | « Un appartement à louer » : un étudiant appelle le propriétaire | m2, m1 | arabe + aide FR |
| T4 · 12 (`l12`) | le complément de cause, `هَلَّا` | podcast | « Pourquoi apprendre l'arabe ? » : trois étudiants invités | f1, m2, f2, m3 | arabe + aide FR |
| T4 · 15 (`l15`) | l'exception | annonce | « Une annonce à l'institut » : le secrétaire annonce la cérémonie des lauréats | m3 | arabe + aide FR |

Pas d'écoute ailleurs : les autres chapitres portent sur des points de grammaire ou de morphologie dont le
thème ne donne pas de situation de conversation naturelle (les mesures `اِفْعَلَّ`, les pronoms `إِيَّا`, le
complément absolu, le nūn d'insistance…), ou sont trop proches d'une écoute voisine. Les quatre révisions et les
défis n'en ont pas.

Questions : en français au début du tome 3 (paliers d'immersion 1 à 3), puis en arabe avec la traduction
française sur un appui (`prompt.ar` + `hint`), comme les questions des textes de ces chapitres.

## 3. Forme d'une écoute (contenu)

Une activité de type **`listening`** (« Compréhension orale ») contient, dans cet ordre :

1. un écran **`listening`** : le document sonore, sans le texte ;
2. **4 à 7 questions** (`question`, `multi`, `typing` avec `ask: question`), chacune avec
   `"context": {"listening": "<id de l'écran listening>"}` : un petit lecteur permet de réécouter, sans le texte ;
3. un écran **`transcript`** : le texte, sa traduction, la lecture ligne à ligne, et la liste des mots
   nouveaux (`glossary`).

```json
{"id": "medine-t3.l06.ecoute#1", "type": "listening", "format": "voice_message",
 "title": "Un message vocal", "intro": "…",
 "speakers": {"a": {"name": "Le responsable", "voice": "m1"}},
 "lines": [{"speaker": "a", "ar": "…", "fr": "…"}]}
{"id": "medine-t3.l06.ecoute#9", "type": "transcript", "listening": "medine-t3.l06.ecoute#1",
 "glossary": [{"ar": "…", "fr": "…"}]}
```

`format` : `voice_message` (message vocal), `phone_call` (appel), `conversation`, `podcast`, `radio`,
`announcement` (annonce), `guided_tour` (visite guidée). Il donne l'emoji et le libellé de l'écran.

Le validateur (`Validator.kt`) refuse : une écoute hors d'une activité `listening` ; une activité `listening`
qui n'a pas exactement cette forme ; moins de 4 ou plus de 7 questions ; une durée estimée hors de 60 à 120 s
(`Listening.estimatedSeconds` : environ 1,8 mot par seconde, plus une courte pause entre les lignes) ; deux
activités `listening` dans un chapitre ; un `transcript` ou un `context.listening` qui ne renvoie pas à
l'écoute de la même activité, placée avant. Les questions ratées reviennent **avant** la transcription.

## 4. Écrire une écoute

1. Lire le texte et le vocabulaire du chapitre (`tools/lire_chapitre.py`) et ce qui est déjà enseigné
   (`tools/deja_enseigne.py`).
2. Écrire un document naturel (100 à 130 mots : 60 à 85 s selon l'estimation du validateur, environ 90 s avec
   la voix ralentie) : une situation réelle, des informations précises à retenir (lieux, heures, nombres,
   raisons), quelques formes du point de grammaire du chapitre, sans les forcer. Les écoutes sont écrites en
   Python (`tools/generateur_contenu.py` : `ecoute`, `ecoute_ctx`, `transcription`, `qst`, `mult`, `typ_q`) ; la
   partie « Compréhension orale » s'insère juste avant « Bilan du chapitre ».
3. Contrôle du lexique : `python3 tools/controle_lexique_ecoutes.py` (en CI avec `--strict`) liste, pour chaque
   écoute, les mots qui n'apparaissent pas avant elle dans le parcours ; il en faut **6 au plus**, chacun vu plus
   tard dans les tomes 1 à 4 (sinon il est refusé). Les formes conjuguées d'un verbe connu, ou déclinées d'un
   nom connu, que l'outil ne reconnaît pas sont admises une à une dans `ADMIS` avec leur justification. Les
   mots nouveaux vont dans le `glossary` de la transcription. `--mots <id>` classe chaque mot : `connu` (vu tel
   quel, ou avec un préfixe en moins), `proche` (reconnu seulement en retirant une terminaison : **à vérifier à la
   main**, c'est souvent un faux ami, comme « شَعَرْتُ » pris pour « شَعْرٌ »), `admis` ou `NOUVEAU`. Un mot
   `connu` suspect (un préfixe retiré à tort : « أَلَمٌ » pris pour « لَمْ ») se vérifie aussi par une recherche
   dans le contenu. Côté mots déjà vus, l'outil ne retire jamais une lettre seule du début (seulement l'article,
   avec la lettre collée devant) : sinon « بَارِزٌ » (vu) ferait passer « أَرُزٌّ » (jamais enseigné) pour connu.
4. Questions : une seule réponse juste (ou exactement les bonnes dans `multi`), sans piège de forme ; les
   distracteurs sont plausibles et faux d'après l'écoute ; chaque question porte un `explain` qui cite la
   phrase entendue et sa traduction. Une réponse libre accepte toutes les formes justes (avec ou sans article,
   avec la préposition, etc.).
5. Relecture indépendante (agents `relecteur-arabe`), puis `./gradlew -p core test validateContent`.

## 5. Les voix (Google Chirp 3 HD)

Depuis le 16 décembre, tous les audios (mots des éléments, lignes et mots nouveaux des écoutes, phrases des dictées
sans élément, répliques des dialogues) sont enregistrés avec les 30 voix arabes « Chirp 3 HD » de Google Cloud
Text-to-Speech (`ar-XA`, « arabe générique » : pas l'accent d'un pays), validées une à une à l'écoute par
l'utilisateur : 16 voix d'hommes `m1` à `m16` et 14 voix de femmes `f1` à `f14` (`course.json`, fournisseur
`google`). Elles prononcent la voyelle finale même en fin de phrase et la liaison (« raḥmatu llāhi »). Les voix
d'Azure (11 au 16 décembre) sont abandonnées : plusieurs avaient l'accent de leur pays (un « g » pour ج), et
presque toutes lisaient `هٰذَا` « hidha ». Dans une écoute ou un dialogue, chaque personnage a sa propre voix
(`docs/dialogues.md`).

Outil : `tools/generate_audio.py`. Il génère la liste `Audio.recorded` d'après `./gradlew -p core audioManifest`
(10 846 audios, environ 244 000 caractères au 16 décembre), puis `--verifier` contrôle chaque fichier (lisible,
durée plausible) et `--nettoyer` retire ceux qui ne servent plus. Un audio manquant n'est qu'un avertissement de la
validation : la voix du téléphone le remplace. Fabrication : Google rend un son brut (WAV 24 kHz, vitesse 0,9),
`ffmpeg` coupe le silence du début et de la fin et le compresse une seule fois en Opus (WebM, 24 kbit/s, mono).

Coût : le million de caractères gratuit par mois des voix Chirp 3 HD (puis 30 $ le million). L'outil compte chaque
caractère envoyé, par mois, dans `tools/google-caracteres.json` (versionné) et **refuse de dépasser 900 000
caractères par mois**. Le compte Google Cloud de l'utilisateur (projet `loura-voix`) a une alerte de budget à 1 €.

Procédure après un ajout de contenu : la session doit être sur l'environnement « language-learning-app » (la clé
Google y est enregistrée comme secret réseau pour `texttospeech.googleapis.com`, en-tête `X-Goog-Api-Key`, jamais
dans le dépôt ; sur un autre environnement, Google répond « 403 PERMISSION_DENIED »), puis `./gradlew -p core audioManifest`, `python3 tools/generate_audio.py` (ne génère que les audios
manquants), `--verifier`, `--voyelles` (refait les mots dont la première voyelle est mal dite, voir `tools/voyelles_audio.py`), `--suspects --refaire` (mots seuls mal dits : beaucoup trop longs ou courts, ou blanc au milieu
du mot ; d'autres prises sont demandées et la meilleure est gardée), `--nettoyer`, et committer les audios et `tools/google-caracteres.json`.

### Écouter et refaire (24 décembre, `tools/ecoute/`)

La voix de Google lit parfois une forme rare comme un mot courant (`وُلِدْتَ` dit « walidta », `بَلِعْتُنَّ` dit « balaʿtunna », `فَهِّمِي` sans son
doublement) : environ un son sur vingt, presque toujours un mot seul ; les phrases sont lues fidèlement. Un modèle d'écoute, appris sur
les enregistrements de l'app, découpe chaque son et devine chaque voyelle et chaque consonne sans connaître le texte ; ce qui le contredit
est refait. Justesse mesurée sur des sons jamais entendus : voyelle 99 %, doublement 99 %, consonne 96 %, longueur 94 %.

Après un ajout d'audios, sur l'environnement « language-learning-app » :

1. `python3 tools/ecoute/apprendre.py --sortie /tmp/ecoute` (10 minutes) : note tous les sons, écrit `/tmp/ecoute/a-refaire.json` et remet
   à jour les deux modèles (`modele-Charon.npz`, la voix des mots ; `modele-tous.npz`, les autres).
2. `python3 tools/ecoute/refaire.py /tmp/ecoute/a-refaire.json --prises 8` : plusieurs prises par son, la mieux dite est gardée ; si la voix
   s'obstine, le mot est envoyé sous une autre écriture (`مِيلْتُنَّ` pour `مِلْتُنَّ`). Rien n'est remplacé par une prise moins bonne.
3. `python3 tools/ecoute/couper.py --ecrire` : coupe le blanc du début sur d'anciens sons, sans recompresser (les nouveaux le sont dès
   l'enregistrement).

**Le `ج` dit « g »** (30 décembre) : l'utilisateur a entendu « ga » pour `جَ` dans « L'alphabet arabe ». La voix de Google le fait parfois, à l'égyptienne, et le modèle, qui ne connaît que les sons de l'arabe
littéraire, prenait ce « g » pour un `ج`. `juge.py` mesure depuis combien de temps l'air frotte (`frottement` : l'aigu domine les formants) : 60 ms en moyenne pour un « dj », presque rien pour un « g ». Sur les
3 643 `ج` de l'app, une trentaine étaient des « g », presque tous des formes de conjugaison dites seules (`اِجْلِسْ`, `نَجْرِي`, `هَاجَرْتَ`) ; ils sont signalés sous le nom `djim`, et `refaire.py` les fait redire.
Soixante enregistrements ont été refaits ce jour-là ; il ne reste aucun « g ». Un mot qui s'obstine se demande en compagnie, entre deux silences (« نَعَمْ، اِجْلِسْ. ») : il est alors dit comme dans une phrase.
Les 4 859 `ق` ont été contrôlés aussi (la voix se tait-elle pendant la consonne ?) : aucun n'est dit « g ».

Un second avis vient de `python3 tools/second_lecteur.py sons` : un modèle Gemini gratuit écrit ce qu'il entend sans connaître le texte. Il
est bon pour les phrases et les consonnes, mais il « corrige » de lui-même vers le mot du dictionnaire (il écrit `خِرِّيجٌ` quand la voix dit
« kharrīj ») : pour une voyelle, croire le modèle d'écoute. Le `و` muet de `عَمْرٌو` n'est pas envoyé à la voix (`a_dire`).

## 6. État (décembre)

Les dix écoutes sont écrites (103 à 125 mots, 7 questions chacune, 0 ou 1 mot nouveau, quelques formes admises),
relues par des relecteurs indépendants, et passent `validateContent` et `controle_lexique_ecoutes.py --strict`.
Les captures d'écran de la CI (`CapturesTest`) montrent le lecteur, une question et la transcription. Les voix
sont enregistrées (Google, § 5). Reste : l'essai sur téléphone par l'utilisateur.
