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
- **Voix** : enregistrées avec Azure (11 décembre, offre gratuite F0) ; un audio manquant est lu par la voix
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

## 5. Les voix (Azure)

Depuis le 15 décembre, les répliques des dialogues sont aussi enregistrées, avec 13 voix d'hommes et 8 de femmes, en
Opus (WebM), avec une intonation montante sur les questions : voir `docs/dialogues.md`, qui complète ce paragraphe.

Les lignes des écoutes entrent dans `Audio.needs` (comme celles des dialogues) : elles seront enregistrées avec
le reste. Voix prévues : `m1`, `m2`, `m3`, `f1`, `f2` (`course.json`). Les deux voix `m3` et `f2` ont été
ajoutées pour les écoutes à plusieurs personnes (`ar-QA-MoazNeural` et `ar-AE-FatimaNeural`, gardées après
écoute d'essais). Dans une écoute, chaque personnage a sa propre voix.

Outil : `tools/generate_audio.py` (Azure Speech, voix de `course.json`, fournisseur `azure`). Il génère la liste
`Audio.recorded` (option A : le mot de chaque élément, plus les lignes et les mots nouveaux des écoutes, 3 350
audios, environ 63 000 caractères ; puis, le 11 décembre aussi, la phrase des 617 dictées sans élément, 598 audios
de plus, environ 19 000 caractères ; 3 948 audios en tout, dans l'offre gratuite d'Azure) d'après `./gradlew -p core audioManifest`,
puis `--verifier` contrôle chaque MP3 (lisible, durée plausible) et `--nettoyer` retire ceux qui ne servent plus.
Un audio manquant n'est qu'un avertissement de la validation : la voix du téléphone le remplace.

Fabrication : Azure rend un son brut (WAV 24 kHz), `ffmpeg` coupe le silence du début et de la fin (Azure allonge
les mots courts à près de 2 s) puis le compresse une seule fois en MP3 (48 kbit/s, mono) ; les 3 948 audios
pèsent environ 48 Mo. Contrôle par reconnaissance vocale (`--reconnaitre rapport.tsv`, puis `--seulement
rapport.tsv` pour réécouter les écarts avec plus de silence autour) : le texte reconnu est comparé lettre par
lettre au texte attendu. Résultat du 11 décembre : les 118 lignes des écoutes reconnues à 92 % au moins, les
phrases de trois mots et plus toutes justes ; les écarts restants sont des mots isolés d'une ou deux syllabes,
que la reconnaissance confond (`لَحْمٌ` entendu `لحن`) ou écrit avec le tanwin (`حَيٌّ` entendu `حيون`), et
qui sont bien prononcés. Coût : 0 € (offre gratuite F0 : 500 000 caractères et 5 h de reconnaissance par mois ;
la génération en prend environ 63 000). **Ne jamais passer la ressource en paiement à l'utilisation.**

Procédure après un ajout de contenu : la session doit être sur l'environnement « language-learning-app » (la
clé d'Azure y est enregistrée comme secret réseau, jamais dans le dépôt), puis
`./gradlew -p core audioManifest`, `AZURE_SPEECH_KEY=proxy-injected python3 tools/generate_audio.py --region
francecentral` (ne génère que les audios manquants), `--verifier`, `--nettoyer`, et committer les MP3.

## 6. État (décembre)

Les dix écoutes sont écrites (103 à 125 mots, 7 questions chacune, 0 ou 1 mot nouveau, quelques formes admises),
relues par des relecteurs indépendants, et passent `validateContent` et `controle_lexique_ecoutes.py --strict`.
Les captures d'écran de la CI (`CapturesTest`) montrent le lecteur, une question et la transcription. Les voix
sont enregistrées (Azure, § 5). Reste : l'essai sur téléphone par l'utilisateur.
