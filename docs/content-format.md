# Format du contenu des cours — version 1

Ce document définit comment les cours sont décrits. L'application ne contient **aucune leçon dans son
code** : tout ce qui est enseigné vient des fichiers JSON décrits ici. Ajouter un tome ou une autre
source revient à ajouter des fichiers.

Tous les fichiers sont en UTF-8, dans `app/src/main/assets/content/`.

---

## 1. Organisation des fichiers

```
content/
  ar/                               ← un cours (langue cible)
    course.json                     ← description du cours, voix, liste des niveaux
    medine-t1/                      ← un niveau
      level.json                    ← description du niveau, liste des chapitres
      l01/                          ← un chapitre (= une leçon du tome)
        chapter.json                ← description du chapitre, parties et activités
        items.json                  ← mots et phrases introduits dans ce chapitre
        vocab-1.json                ← une activité
        grammar-1.json
        …
```

Le nom des dossiers n'a pas d'importance pour l'app : seuls les **identifiants** et les **listes
ordonnées** (`levels`, `chapters`, `sections`) comptent. Le fichier d'une activité est
`<dossier du chapitre>/<code de l'activité>.json` (voir §2).

---

## 2. Identifiants (règle absolue)

La progression est enregistrée par identifiant. Un identifiant ne doit donc **jamais être renommé
ni réutilisé** pour autre chose, même après suppression. Corriger un texte, une traduction ou un
exercice est toujours possible : seul l'id reste figé.

| Élément | Forme | Exemple |
|---|---|---|
| Cours | `<langue>` | `ar` |
| Niveau | `<code>` | `medine-t1` |
| Chapitre | `<niveau>.<code>` | `medine-t1.l01` |
| Activité | `<chapitre>.<code>` | `medine-t1.l01.vocab-1` (fichier `l01/vocab-1.json`) |
| Écran | `<activité>#<code>` | `medine-t1.l01.vocab-1#3` |
| Élément (mot) | `w:<code>` | `w:kitab` |
| Élément (phrase) | `p:<code>` | `p:ma-hadha` |

- Caractères autorisés dans un code : `a-z`, `0-9`, `-`.
- Les ids d'éléments (`w:` / `p:`) sont **uniques dans tout le cours** : un mot vu au Tome 1 et
  réutilisé au Tome 3 garde le même id et n'est défini qu'une fois, dans le chapitre qui l'introduit.
- Le code d'un mot est sa translittération simplifiée (`kitab`, `miftah`). En cas d'homographes, on
  suffixe : `w:kalb`, `w:kalb-2`.
- Les codes d'écrans d'une activité sont libres mais uniques ; en pratique on les numérote.
  Insérer un écran au milieu d'une activité existante : lui donner un nouveau code (ex. `#3b`),
  sans renuméroter les autres.

---

## 3. Règles sur le texte arabe

**Règles de rédaction**
- Tout texte arabe destiné à être lu ou écouté est **entièrement vocalisé** (harakat, shadda,
  tanwin, sukun, alif suscrit ٰ). Masquer les harakat est un réglage d'affichage : on n'écrit jamais
  deux versions d'un texte. Seule exception : une astuce de grammaire peut montrer un mot non vocalisé
  quand c'est le sujet de l'explication (ex. « {ar|هذا} s'écrit sans alif »).
- Ponctuation arabe : `؟` `،` `؛` et le point `.`. Pas de `?` ni de `,` latins dans un texte arabe.
- Pour montrer un signe seul (tanwin, shadda…), on le pose sur le cercle pointillé `◌` (U+25CC) :
  `{ar|◌ٌ}`. C'est le seul support admis pour un signe isolé.
- Article : devant une lettre lunaire, le lām porte un sukūn (`الْكِتَابُ`) ; devant une lettre
  solaire, le lām reste nu et la lettre solaire porte la shadda (`الشَّمْسُ`). L'alif de l'article
  reste nu, sauf dans une astuce qui montre sa prononciation en début de phrase (`اَلْكِتَابُ`).

**Masquer les harakat (réglage d'affichage)**
- S'applique aux mots, aux phrases, aux exercices et aux dialogues.
- Ne s'applique **jamais** aux astuces (`tip`), qui expliquent justement ces signes, ni à un
  passage contenant `◌`.
- Conséquence pour la rédaction : dans un même exercice, deux choix, deux options ou deux étiquettes
  ne doivent jamais différer **seulement** par les harakat (`الْبَيْتُ` / `الْبَيْتٌ`) : une fois
  les harakat masquées, ils seraient identiques.

**Ce que les outils font automatiquement**
- Normalisation Unicode (NFC) au chargement : l'ordre de saisie des signes (shadda puis tanwin, ou
  l'inverse) est sans importance.

**Interdits (le build échoue)**
- formes de présentation arabes (U+FB50–U+FDFF, U+FE70–U+FEFF) ;
- lettres persanes ou ourdoues ressemblantes (`ی` `ک` `ە` `ہ` `ۀ`…) ;
- tatweel `ـ` ;
- caractères invisibles (U+200B–U+200F, U+202A–U+202E, U+2066–U+2069, U+FEFF) ;
- `?` ou `,` latins dans un texte arabe ;
- signe de vocalisation sans lettre (ou sans `◌`) avant lui.

**Texte français contenant de l'arabe**
- Dans tout texte français (traductions, consignes, astuces, titres), un passage arabe est balisé :
  `{ar|كِتَابٌ}`. Il s'affiche alors dans la police arabe et dans le bon sens, sans désordonner
  la phrase française. Deux passages que seule une espace sépare n'en font qu'un : `{ar|ك} {ar|ت} {ar|ب}` s'affiche comme
  `{ar|ك ت ب}`, de droite à gauche (`Markup.parse`). Séparés par une virgule, un « + » ou une flèche, ils suivent la phrase française :
  mettre toujours un mot ou un signe entre deux éléments distincts (« ce {ar|ن} s'appelle {ar|نُونُ الرَّفْعِ} », contrôlé par
  `tools/controle_textes.py`). Les lettres d'une racine restent ensemble en fin de ligne.
- Seule autre mise en forme autorisée : `**gras**`. Pas de HTML.

---

## 3 bis. Un mot arabe en lettres latines : écrit pour un Français

Règle de l'utilisateur (31 décembre) : « se prononce « -un » » se lit comme le chiffre 1. Partout où un texte montré à l'élève écrit un son, un mot, un
terme ou un nom arabe en lettres latines, un Français doit le lire juste, avec les mêmes signes que « L'alphabet arabe » (`docs/alphabet.md` § 2) :

- la ḍamma est « ou » ; une voyelle longue porte une barre, « ā », « ī », et « oū », sur le « u » seul (« kāna », « noūn », « soukoūn »), jamais un accent circonflexe ; `ش` est « ch », `ج` est « dj » ;
- un « n » qui ferme une syllabe s'entend : « kitāboune », « -oune », « -ine », « -ane », « bine-toune », « lane » ; un « t » au bout d'un mot aussi : « -āte » ;
- « ay » et « aw » devant une consonne ou à la fin : « baïtoune », « saïyāratoune », « laïssa », « aou ». Le « ou » d'une ḍamma n'est pas un `و` : quand un texte
  parle d'un `و` muet, dire que ce « ou », bref, est celui de la ḍamma (`عَمْرٌو`, `أُولَئِكَ`) ;
- un « s » seul entre deux voyelles se lirait « z » (règle de l'utilisateur, 1er janvier) : il s'écrit « ss », comme ṣ « ṣṣ » : « madrassatoune », « moudarrissoune »,
  « qamīṣṣoune » ; au bout d'un mot aussi, où il serait muet : « Idrīss », « tanfīss ». Un « s » doublé en arabe s'entend des deux côtés : « kas-sara » (`كَسَّرَ`), à côté de
  « kassara » (`كَسَرَ`). En morphologie, un verbe seul dont le « s » se double (« naṣṣara » pour `نَصَرَ`) ressemblerait au verbe à chadda : l'écrire en arabe, ou donner son
  sens (« il a secouru ») ;
- **les quatre lettres lourdes portent un point dessous** : « ṣ », « ḍ », « ṭ », et « ḍḥ » pour `ظ`, un point sous chacune des deux lettres (« ḍḥouhr »), jamais « ẓ » ; `ق خ غ` n'en ont pas (« q »,
  « kh », « gh ») ; `ح` est « ḥ ». Quand `ض` et `ح` se suivent, un point médian les sépare : « yaḍ·ḥakou » ;
- ʿ et ʾ restent.

Décisions de l'utilisateur (2 janvier) : la barre et les points, **partout dans l'app**, prénoms compris, et **dans les noms des signes eux-mêmes** : « ḍamma », « fatḥa », « fatḥatayn », « ḍammatayn », « tanwīn »,
comme « ṣarf », « naḥw », « ḥarakāt ». Le titre « Al-Ajroumiya » et les mots français (sourate, imam, hadith, Coran, Ramadan) ne changent pas.

Un terme de grammaire ou le nom d'une lettre s'écrit comme on le dit seul : « noūn », « soukoūn », « wāw », « yāʾ », « lām », « chadda », « iʿrāb », « djāmid »,
« manqoūṣ », « sākine ». « kasra », « hamza » et « alif » n'ont ni barre ni point.

**Les prénoms et les noms propres** suivent les mêmes règles (décision de l'utilisateur, 1er janvier), sans trait d'union au milieu : « Yoūssouf », « Khālid », « Zaïd », « ʿOumar »,
« ʿOuthmāne », « Khadīdja », « Āmina », « al-Boukhārī », « al-Andalouss » ; « Hind » et « Manṣoūr » gardent leur « n ». Ne changent pas : les noms français établis (Médine, Moïse,
Kuala Lumpur), et ceux d'une traduction de verset recopiée (« Musa », « Yusuf », « Iblis »).

Le champ `translit` garde l'écriture savante (`kitābun`), que la CI compare à l'arabe : l'app la récrit elle-même (`FrenchReading`, dans `core`). Les textes, eux, s'écrivent
directement à la française ; contrôlé en CI par `tools/controle_textes.py` (point 12). Plus de 5 400 textes récrits le 31 décembre, puis 7 033 le 1er janvier (les noms), et 15 500 le 2 janvier (la barre et les points).

## 4. `course.json`

```json
{
  "formatVersion": 1,
  "id": "ar",
  "title": "Arabe",
  "voices": {
    "m1": { "provider": "google", "name": "ar-XA-Chirp3-HD-Charon", "rate": "-10%" },
    "f1": { "provider": "google", "name": "ar-XA-Chirp3-HD-Achernar", "rate": "-10%" }
  },
  "defaultVoice": "m1",
  "levels": ["medine-t1"]
}
```

- `formatVersion` : version de ce format. L'app refuse un contenu d'une version qu'elle ne connaît pas.
- `voices` : les voix utilisables, désignées partout ailleurs par leur clé (`m1`, `f1`…).
  `rate` est la vitesse de génération (dans l'app, la tortue répète un mot au ralenti).
- `levels` : ordre des niveaux ; chaque entrée est le nom d'un dossier contenant `level.json`.

## 5. `level.json`

```json
{
  "id": "medine-t1",
  "title": "Tome de Médine 1",
  "description": "Les bases : démonstratifs, questions, article, prépositions…",
  "source": "Durūs al-lugha al-ʿarabiyya li-ghayr al-nāṭiqīna bihā, tome 1",
  "chapters": ["l01", "l02", "l03"]
}
```

`chapters` : ordre des chapitres ; chaque entrée est un sous-dossier contenant `chapter.json`.
`bonus` (facultatif, `false` par défaut) : `true` pour un cours bonus, hors des tomes de Médine (`sarf-1`). Seul effet :
l'examen final de ce niveau « valide le cours » et non « le tome » (badge « Cours validé » sur l'accueil, message de fin
« Tu as validé ce cours ! »). Les textes sont dans `strings.xml` (`level_validated_bonus`, `end_exam_done_bonus`).

## 6. `chapter.json`

```json
{
  "id": "medine-t1.l01",
  "number": 1,
  "title": { "ar": "الدَّرْسُ الْأَوَّلُ", "fr": "Ceci est… : le démonstratif et les questions" },
  "summary": "Apprendre à montrer ce qui est proche et à poser des questions simples.",
  "description": "Montrer un objet proche, demander ce que c'est ou qui c'est, répondre par oui ou non.",
  "source": "Tome de Médine 1, leçon 1",
  "sections": [
    { "title": "Le démonstratif {ar|هٰذَا}", "activities": ["intro", "vocab-1", "grammar-1"] },
    { "title": "Bilan", "activities": ["quiz"] }
  ]
}
```

`summary` (obligatoire) : **une seule phrase** (120 signes au plus, français seul, sans balise `{ar|…}`) qui dit à quoi
sert le chapitre, sur le thème et non point par point (« Apprendre à montrer ce qui est proche et à poser des
questions simples. »). Elle s'affiche dans la fenêtre de présentation d'une leçon (touche une leçon d'Apprendre).
Pour un défi : « Vérifier ce que tu as retenu des chapitres 1 à 4, avec une seule chance par question. » ; pour un
examen : « Valider le tome N avec un grand défi noté : 12/20 pour le réussir. » ; pour une révision : « Revoir… ».

- `label` (facultatif) : libellé affiché à la place de « Chapitre N » dans le parcours et dans Réviser
  (ex. `"label": "Révision 1"` pour un chapitre de révision, dossier `r01`). Un chapitre avec `label` n'entre
  pas dans le contrôle des numéros (`number` strictement croissant) : les leçons gardent ainsi leur numéro du livre.
- **Palier 6 (« les mots en arabe »)** : sur la carte d'un mot (`present`), l'arabe vient d'abord (le mot, puis son **pluriel**, ses **synonymes** et ses **contraires** en arabe, chacun avec son bouton d'écoute, les libellés `جَمْعٌ`, `مُرَادِفٌ`, `ضِدٌّ` accompagnés du français), puis la traduction française et le genre ; avant le palier 6 (ou avec le réglage « Français »), l'ordre est l'ancien (traduction, pluriel, puis synonymes et contraires s'il y en a). Le réglage « Consignes des exercices » de Paramètres l'emporte (`Immersion.wordsInArabic`).
- `immersion` (facultatif, 0 à 7, défaut 0) : palier d'**immersion en arabe** des consignes (tome 3 ; plan et paliers :
  `docs/plan-immersion-arabe-t3.md` et, pour les paliers 5 à 7 du tome 4, `docs/plan-immersion-arabe-t4.md`). 0 = consignes en français comme avant ; 1 = la consigne par défaut du type d'exercice
  s'affiche en arabe puis en français juste dessous ; 2 à 7 = en arabe, le français derrière un bouton « FR » ; **à partir du palier 7**, l'explication d'une correction s'ouvre aussi sur un bouton « Pourquoi ? » (la réponse juste reste affichée en arabe) ; **à partir du palier 5**, les blocs `rappel` des astuces s'ouvrent aussi en arabe. Seules les
  **consignes par défaut** (celles de l'app, `strings.xml`) changent : une consigne écrite à la main (`instruction`) reste telle
  quelle. Le palier décide seul : le réglage « Consignes des exercices » a été retiré (demande de l'utilisateur, 25 décembre). Le validateur refuse
  une valeur hors de 0 à 7. Les chapitres 1 à 3 et les défis 1 à 3 du tome 3 sont au palier 1.
- Une partie (`sections[]`) peut avoir un `titleAr` : son titre **en arabe**, entièrement vocalisé, sans balise (immersion, palier 2 et plus). Il s'affiche au-dessus du titre français dans le parcours quand le style des consignes n'est pas « Français ». Seuls les titres sûrs en reçoivent un (les titres récurrents « Des mots nouveaux », « Le texte du livre », « Les exercices du livre » et les titres qui sont un terme de grammaire).
- Un chapitre de révision utilise des activités de type `review` pour revoir sans créer de cartes (aucun
  `present`) et ne présente que ses éléments nouveaux.
- Un chapitre est découpé en **parties** (`sections`), chacune contenant des activités.
- Rien n'est verrouillé : chaque activité s'ouvre quand on veut. L'ordre (parties puis activités)
  est celui du parcours conseillé ; l'accueil propose la première activité non terminée.

---

## 7. `items.json` : mots et phrases

```json
[
  {
    "id": "w:kitab",
    "kind": "word",
    "ar": "كِتَابٌ",
    "fr": "un livre",
    "translit": "kitābun",
    "plural": "كُتُبٌ",
    "icon": "book",
    "gender": "m",
    "note": "La double damma finale ({ar|◌ٌ}, le tanwin) correspond à « un ».",
    "example": { "ar": "هٰذَا كِتَابٌ.", "fr": "Ceci est un livre." }
  }
]
```

| Champ | Obligatoire | Rôle |
|---|---|---|
| `id` | oui | `w:` pour un mot, `p:` pour une phrase |
| `kind` | oui | `word` ou `phrase` |
| `ar` | oui | texte arabe vocalisé |
| `fr` | oui | traduction affichée ; unique parmi les éléments d'un même chapitre (sinon un QCM pourrait avoir deux bonnes réponses) |
| `translit` | non | translittération **savante**, écrite à la main (jamais générée) ; convention et contrôle : `tools/controle_translit.py`. L'app l'affiche à la française (« kitāboune ») : § 3 bis |
| `plural` | non | pluriel (texte arabe vocalisé, avec son audio) |
| `synonyms` | non | liste de **synonymes arabes** (`مُرَادِف` du professeur), vocalisés, avec leur audio ; sur la carte du mot aux paliers 6 et 7 d'immersion, avant la traduction. Un mot n'est pas son propre synonyme et ne peut être à la fois synonyme et contraire |
| `antonyms` | non | liste de **contraires arabes** (`ضِدّ` du professeur), mêmes règles que `synonyms` |
| `near` | non | liste d'**ids** de mots voisins (`["w:tabib"]` pour `دُكْتُورٌ`) : jamais proposés ensemble dans les choix d'une question, mais ni affichés comme synonymes, ni acceptés l'un pour l'autre. À mettre d'un seul côté. Un vrai synonyme (interchangeable dans le sens de la carte) va dans `synonyms` : lui est affiché, et accepté quand on demande **ce** mot-là par sa traduction |
| `icon` | non | nom d'une icône de l'app (permet les exercices « image → mot ») |
| `iconExact` | non | `false` quand l'image **évoque** seulement le mot (un cheval pour « il a henni », le drapeau de l'Inde pour « indien ») : elle illustre sa carte, mais Réviser ne demande jamais « Qu'est-ce que c'est ? » avec elle. Une image n'est exacte que pour un seul mot (le validateur l'exige, sauf `Icons.SHARED` : la maison et la demeure, la rue et la route) |
| `gender` | non | `m` ou `f`, affiché sous la traduction (« masculin · مُذَكَّرٌ »). Obligatoire pour les noms ; absent pour les particules, adjectifs et phrases |
| `note` | non | remarque en français affichée sous le mot |
| `example` | non | phrase d'exemple `{ ar, fr }`, avec son audio |
| `voice` | non | clé de voix, sinon `defaultVoice` |
| `tts` | non | texte envoyé à la synthèse vocale à la place de `ar`, pour corriger une mauvaise prononciation |
| `audioFile` | non | enregistrement manuel (`audio/manual/<nom>.mp3`) qui remplace la synthèse de `ar` |
| `review` | non | `false` pour exclure l'élément de la révision (défaut `true`) |

Un élément entre dans **ta mémoire de révision** (onglet Réviser) quand tu termines une activité
dont un écran `present` te l'a montré (voir §12).

---

## 8. Fichier d'activité

```json
{
  "id": "medine-t1.l01.vocab-1",
  "type": "vocabulary",
  "title": "À la maison et à la mosquée",
  "icon": "mosque",
  "screens": [ … ]
}
```

- `type` : `vocabulary`, `grammar`, `practice`, `dialogue`, `review`, `quiz`, `test`, `exam` ou `listening`.
  `practice` (« Exercices », 16 décembre) : une leçon qui fait pratiquer sans règle nouvelle (les exercices du livre,
  l'entraînement d'une règle déjà vue) ; pour Réviser et les badges, elle compte comme `grammar` (point de grammaire). Il détermine la
  couleur de l'activité ; le contenu est libre (une activité de vocabulaire peut contenir une astuce), sauf pour
  `listening` (compréhension orale, forme imposée : voir §9.18).
  `test` et `exam` sont les **défis notés** (repris des quiz du professeur, voir §9.15).
- `icon` (facultatif) : image de l'activité dans le parcours de l'accueil ; sinon le symbole de
  son type. Une activité `quiz` s'affiche toujours comme la carte « Bilan du chapitre ».
  Une image passe-partout (`book`, `star`, `puzzle`, `pen`…) ne s'affiche que si la leçon présente ce mot-là : l'app met
  à sa place un mot arabe de la leçon, celui de son titre, sinon son premier mot (`content/LessonArt.kt`), pour que deux
  leçons d'un chapitre ne se ressemblent pas.
- `word` (facultatif) : ce mot, quand celui que l'app choisit seule ne convient pas (une leçon sur l'accusatif illustrée par
  `الرَّفْعُ`). Un seul mot vocalisé de la leçon, de sept lettres au plus.
- `keepHarakat` (facultatif, `false` par défaut) : `true` quand la leçon porte sur les voyelles (morphologie :
  `فَعِلَ` / `فَعُلَ`) ; l'app n'y masque jamais les voyelles, même si l'élève a choisi de les masquer dans les
  réglages (comme dans un défi noté). Le générateur le met sur toutes les activités du cours de sarf (`sarf-*`).
  Indépendamment de ce champ, **chaque écran** qui parle d'une voyelle garde ses voyelles : consigne, énoncé,
  aide ou choix français qui contiennent « voyelle », « kasra », « fatha », « damma », « sukūn », « shadda »,
  « harakat » ou « tanwin », saisie ou tableau avec `harakat: true` (`needsHarakat`, `content/HarakatNeed.kt`).
- Dans l'app, un chapitre s'appelle « Chapitre N » et chacune de ses activités est une « leçon »
  du parcours. Toutes les leçons sont ouvertes ; la leçon proposée est la première non terminée.
- Une activité `grammar` est un **point de grammaire** dans l'onglet Réviser : ses exercices
  servent aux révisions de grammaire, et ses astuces (`tip`) de rappel de la règle.
- `screens` : la suite d'écrans. Chaque écran a un `id` (`<activité>#<code>`) et un `type`.

**Déroulé** : un exercice raté revient en fin d'activité jusqu'à ce qu'il soit réussi. Le score
compte les réussites du premier coup. Un `quiz` est réussi à partir de **70 %** ; sinon on le recommence.

**Défi (`test`) et grand défi (`exam`)** : voir §9.15. Pas de reprise des erreurs,
voyelles toujours affichées, note sur 20, réussi à 12/20.

**Champs communs à tous les exercices** (tous les types sauf `present`, `tip` et `dialogue`)

| Champ | Rôle |
|---|---|
| `instruction` | consigne en français ; sinon une consigne par défaut selon le type (en arabe selon le palier `immersion` du chapitre, voir §6) |
| `instructionAr` | la même consigne **en arabe**, entièrement vocalisée, sans balise (palier d'immersion 2 et plus, tome 3). Refusée sans `instruction` : le français sert d'aide (bouton « FR ») ; elle n'est affichée que si le style des consignes n'est pas « Français » (palier du chapitre). On ne l'écrit pas à la main : `python3 tools/consignes_arabes.py lNN --ecrire` la déduit de la table `CONSIGNES` (correspondance exacte, relue par des relecteurs) ; une consigne absente de la table reste en français |
| `hint` | (`question` et `multi` seulement) la **traduction française d'un énoncé arabe** (`prompt.ar`) : refusée si l'énoncé est en français ; affichée sous l'énoncé, tout de suite en style « Français » ou « arabe puis français », sinon derrière le bouton « FR » |
| `context` | support affiché au-dessus de la question : `{ "icon": … }`, `{ "item": … }`, `{ "dialogue": "<id d'écran>" }` (bouton « réécouter ») ou `{ "listening": "<id d'écran>" }` (petit lecteur de l'écoute, sans le texte, §9.18) |
| `explain` | explication en français affichée dans le panneau de correction |

---

## 9. Types d'écrans

### 9.1 `present` : présentation d'un mot ou d'une phrase
```json
{ "id": "…#1", "type": "present", "item": "w:kitab" }
```
Affiche l'arabe, l'audio (lu automatiquement selon le réglage), la traduction, l'icône, la
translittération (selon le réglage), le pluriel, la note et l'exemple. Ajoute l'élément à la banque de mots.

### 9.2 `tip` : astuce de grammaire
```json
{
  "id": "…#1", "type": "tip",
  "title": "Ceci est…",
  "blocks": [
    { "type": "paragraph", "text": "{ar|هٰذَا} veut dire « ceci »." },
    { "type": "example", "ar": "هٰذَا بَيْتٌ.", "fr": "Ceci est une maison." },
    { "type": "table", "header": ["Arabe", "Français"], "rows": [["{ar|هٰذَا}", "ceci"]] },
    { "type": "note", "text": "En arabe, il n'y a pas de verbe « être » au présent." }
  ]
}
```
Blocs (à combiner librement, dans l'ordre voulu ; voir `docs/pedagogie.md` pour choisir) :

| Bloc | Rôle | Champs |
|---|---|---|
| `paragraph` | texte explicatif | `text` |
| `example` | phrase arabe écoutable et sa traduction | `ar`, `fr` |
| `table` | tableau ; cellules au format « texte français » ; chaque ligne a autant de cellules que l'en-tête | `header`, `rows` |
| `note` | encadré ; `tone` (facultatif) : `info` (par défaut), `warning` (« Attention » : piège, exception), `memo` (« Pour retenir » : moyen mnémotechnique), `culture` (« Le savais-tu ? ») | `text`, `tone` |
| `compare` | 1 à 6 lignes « avant → après », chaque forme écoutable (indéfini → défini, singulier → pluriel…) ; `label` facultatif sous la ligne | `rows: [{ from: {ar, fr}, to: {ar, fr}, label? }]`, `title?` |
| `breakdown` | un mot ou une phrase décomposé en 2 à 6 morceaux, chacun avec son sens ; les morceaux mis bout à bout doivent redonner exactement les lettres du tout | `ar`, `fr`, `parts: [{ ar, fr }]` |
| `resume` | résumé arabe de fin d'astuce (immersion, palier 3 et plus) : la règle en **une phrase simple**, entièrement vocalisée, sans balise, avec sa traduction `fr` sur un appui (bouton « FR ») ; elle n'emploie que des termes déjà enseignés et ne dit rien qui ait des exceptions non signalées | `ar`, `fr` |
| `rappel` | rappel de règle bilingue (immersion, **palier 5 et plus**, tome 4) : un paragraphe d'astuce de **rappel** (activité `review`) écrit en arabe — de préférence les mots du professeur —, entièrement vocalisé, sans balise, avec sa traduction `fr` (balisée comme un paragraphe) sur un appui (bouton « FR »). Quand les rappels ne s'ouvrent pas en arabe (palier inférieur à 5, ou réglage « Consignes des exercices » sur « Français »), seul le `fr` s'affiche, comme un paragraphe. Il n'emploie que des termes déjà enseignés ; le français traduit exactement l'arabe. Refusé dans un chapitre de palier inférieur à 5 | `ar`, `fr` |
| `gallery` | 2 à 9 éléments **déjà présentés** (image, arabe, traduction), à toucher pour les écouter | `items`, `title?` |
| `illustration` | un dessin fait pour l'astuce, centré sous le texte (`tools/illustrations/`, noms dans `Icons.ILLUSTRATIONS`) ; il ne dit rien de plus que le texte. **En premier bloc**, l'astuce devient une carte : l'image d'un bord à l'autre (400 de large), puis le titre et le texte (« Une page d'histoire ») | `image` |

```json
{ "type": "compare", "rows": [ { "from": { "ar": "كِتَابٌ", "fr": "un livre" }, "to": { "ar": "الْكِتَابُ", "fr": "le livre" } } ] }
{ "type": "breakdown", "ar": "الْكِتَابُ", "fr": "le livre", "parts": [ { "ar": "الْ", "fr": "l'article" }, { "ar": "كِتَابُ", "fr": "livre" } ] }
{ "type": "note", "tone": "warning", "text": "Jamais l'article et le tanwin ensemble." }
{ "type": "illustration", "image": "tomes" }
```

`"review": false` sur une astuce : c'est une présentation, pas une règle. Elle s'affiche dans sa leçon, mais jamais comme rappel dans
Réviser (exemples : `medine-t1.l01.intro#0`, « Les Tomes de Médine, c'est quoi ? », et les trois « Une page d'histoire »).

### 9.3 `mcq` : QCM sur un élément
```json
{ "id": "…#2", "type": "mcq", "mode": "ar-fr", "item": "w:kitab", "distractors": ["w:bab", "w:bayt"] }
```
| `mode` | La question montre | Les choix sont |
|---|---|---|
| `ar-fr` | l'arabe (+ audio) | des traductions françaises |
| `fr-ar` | le français | des textes arabes |
| `audio-ar` | uniquement l'audio | des textes arabes |
| `icon-ar` | l'icône | des textes arabes (l'élément doit avoir une `icon`) |

`distractors` (2 ou 3 éléments déjà présentés) est facultatif. Sinon l'app en choisit 2 parmi les
éléments déjà présentés **du même type** (`word` / `phrase`), en priorité dans la même activité, puis
le même chapitre, puis le même niveau, sans doublon de traduction ni de texte arabe. Les choix sont
mélangés à chaque fois.

### 9.4 `match` : associer les paires
```json
{ "id": "…#3", "type": "match", "mode": "ar-fr", "items": ["w:bayt", "w:bab", "w:kitab", "w:masjid"] }
```
3 à 5 éléments déjà présentés. `mode` :
- `ar-fr` : arabe ↔ français ;
- `audio-ar` : audio ↔ arabe ;
- `sing-plur` : singulier ↔ pluriel (chaque élément doit avoir un `plural`).

### 9.5 `fill_gap` : texte à trous
```json
{
  "id": "…#4", "type": "fill_gap",
  "sentence": "هٰذَا {0}.",
  "fr": "Ceci est une porte.",
  "gaps": [ { "answers": ["بَابٌ"] } ],
  "options": ["بَابٌ", "بَيْتٌ", "كِتَابٌ"]
}
```
- `{0}`, `{1}`… marquent les trous, dans l'ordre de `gaps`, chacun une seule fois.
- Chaque trou a une ou plusieurs `answers` acceptées, qui doivent toutes figurer dans `options`.
- La phrase complète (premier choix de chaque trou) s'écoute dans la correction, en touchant le haut-parleur (jamais lue toute seule).

### 9.6 `order` : remettre les mots dans l'ordre
```json
{
  "id": "…#5", "type": "order",
  "fr": "Est-ce une maison ?",
  "answers": [ ["أَهٰذَا", "بَيْتٌ"] ],
  "punctuation": "؟",
  "distractors": ["مَا"]
}
```
- Les étiquettes sont **découpées à la main** : une particule collée reste collée (`أَهٰذَا`), une
  ponctuation intérieure reste sur son mot (`لَا،`).
- `answers` : une ou plusieurs suites valides, faites des étiquettes de la première. La première est l'ordre habituel (montré
  dans la correction et lu à voix haute). Une suite peut laisser une étiquette de côté quand la phrase reste juste et de même
  sens sans elle, surtout le pronom sujet devant un verbe : « Elles sont sorties », `هُنَّ خَرَجْنَ` ou `خَرَجْنَ` (pas « Moi, je… »).
- **Ordres à accepter** (règle du 23 décembre, la même partout) : toute suite juste et de même sens. Le verbe avant ou après
  un sujet au singulier (`ذَهَبَ زَيْدٌ`, `زَيْدٌ ذَهَبَ`) ; le complément, le lieu ou l'état avant le sujet
  (`كَتَبَ الدَّرْسَ زَيْدٌ`) ; le complément de temps déplacé ou en tête ; l'appel au début, au milieu ou à la fin ; le lieu
  prédicat avant ou après son sujet (`عَلَى الْجَبَلِ زَيْدٌ`), aussi après `إِنَّ`.
- **Ordres à refuser** : le complément avant le verbe (`زَيْدًا ضَرَبْتُ` : il insiste) ; un sujet au duel ou au pluriel devant un
  verbe au singulier ; le complément de temps avant `مَا` de négation ; ce que l'explication ou la consigne écarte ; un autre
  ordre que celui du texte pour un verset, un ḥadīth, une définition ou une phrase du livre ; un ordre qui rend fausse une
  voyelle de liaison écrite sur l'étiquette (`ذَهَبَتِ` doit rester devant un mot en `ال`).
- `punctuation` (facultatif) est ajoutée automatiquement à la fin, ce n'est pas une étiquette.
- Les étiquettes s'affichent et se placent de droite à gauche.

### 9.7 `typing` : écrire en arabe
```json
{ "id": "…#6", "type": "typing", "ask": "fr", "item": "w:bayt" }
{ "id": "…#7", "type": "typing", "ask": "audio", "fr": "Ceci est une maison.", "answers": ["هٰذَا بَيْتٌ."] }
{ "id": "…#8", "type": "typing", "ask": "question", "question": "مَا هٰذَا؟", "context": { "icon": "key" }, "answers": ["هٰذَا مِفْتَاحٌ."] }
```
- La réponse attendue est soit le texte arabe de `item`, soit la liste `answers` (avec `fr`, la
  traduction montrée après la correction).
- **`fr` d'une question traduit la réponse, pas la question** (règle du 25 décembre) : l'app l'affiche sous la bonne réponse. Pour
  « Écris le présent de {ar|اِنْكَسَرَ} », `fr` est « il se casse », jamais « il s'est cassé » ni « le présent de… ».
  `tools/controle_textes.py` signale les cas visibles : une question sous une réponse, un passé (« il s'est cassé ») quand la consigne
  demande le présent, l'impératif, le nom d'action, un participe ou un pluriel.
- Une phrase à écrire accepte les mêmes ordres de mots qu'un `order` (§ 9.6) : les lister dans `answers`, chacun avec ses
  voyelles exactes (`ذَهَبَتِ الْبِنْتُ` mais `الْبِنْتُ ذَهَبَتْ`), car la correction montre la réponse reconnue. Pas pour une dictée.
- **Autres façons justes d'écrire la phrase** (règle du 24 décembre) : la question en `أَ` ou en `هَلْ`, le futur en `سَ` ou en
  `سَوْفَ`, le passé nié par `لَمْ` ou par `مَا`, « j'ai » une chose avec `عِنْدِي` ou `لِي`. Les lister dans `answers` ; ou, quand
  l'exercice porte justement sur l'un de ces mots, dire dans `fr` ce qui est attendu : « Il n'a pas marché. (avec {ar|لَمْ}) ». De même,
  un « tu » dont la forme féminine s'écrirait avec d'autres lettres se précise : « Regarde ici ! (à un homme) ».
- **Synonymes et tournures** (règle du 24 décembre) : un élève qui écrit un autre mot juste ne doit pas lire « Ce n'est pas ça ».
  `python3 tools/variantes_saisie.py --cours medine-t4/l15` propose les réponses qui changent un mot pour un autre de même sens
  (`خَلْفَ` et `وَرَاءَ`, `مُدَرِّسٌ` et `مُعَلِّمٌ`, `جَاءَ` et `أَتَى`) ; les relire, puis `--ecrire`. À la main ensuite, se demander « comment
  l'aurais-je dit sans connaître la réponse ? » et ajouter les autres tournures (`يَخَافُنِي` et `يَخَافُ مِنِّي`, « Si » avec `إِنْ` ou
  `إِذَا`, « pour » avec `لِ` et un verbe ou un nom d'action). Si l'exercice porte sur un mot précis, le dire dans `fr` :
  « Ceci est un petit chien. (avec le diminutif) ». Une tournure moderne correcte est acceptée (`هُنَاكَ طَالِبٌ فِي الْفَصْلِ`,
  `أَثْنَاءَ الدَّرْسِ`), jamais une faute répandue. Versets, ḥadīths et définitions : seulement leur texte.
- **« Ce livre » : `هٰذَا الْكِتَابُ` ou `ذٰلِكَ الْكِتَابُ`** (règle du 25 décembre) : quand le français dit seulement « ce, cette, ces, c'est »,
  accepter aussi le démonstratif éloigné. « Ceci, voici, …-ci » n'acceptent que le proche, « cela est, …-là, là-bas » que l'éloigné.
- **Le pronom sujet, écrit ou non** (règle du 24 décembre) : « J'ai salué Aḥmad », `سَلَّمْتُ عَلَى أَحْمَدَ` ou `أَنَا سَلَّمْتُ عَلَى أَحْمَدَ`. Le même
  outil le propose. À une question, la réponse sans « non, » ou « oui, », et la réponse courte (`لِأَنَّهَا لُغَةُ الْقُرْآنِ`), sont justes aussi.
- `ask` : ce qu'on te montre pour te faire écrire :
  - `fr` : la traduction française ;
  - `audio` : une dictée (on entend la première réponse) ;
  - `question` : une question en arabe (`question`, avec son audio), à laquelle il faut répondre.
- Correction tolérante :
  - **correct** si identique en ignorant les harakat, l'alif suscrit, la ponctuation et les espaces
    en trop ;
  - **correct avec remarque** si la seule différence porte sur la hamza ou l'alif (أ إ آ ا),
    ة/ه, ى/ي, ou si des harakat ont été saisies et sont fausses ;
  - **juste aussi** (avec remarque), avec `ask: "fr"` et un `item` : un autre mot du cours qui a exactement la même
    traduction, ou un synonyme déclaré (`un jardin` : `حَدِيقَةٌ` et `جَنَّةٌ`), et l'article quand la traduction l'a (`le jeûne` : `صَوْمٌ`
    et `الصَّوْمُ`). La correction montre le mot demandé. Rien à écrire dans le contenu : l'app s'en charge (`content/Meanings.kt`) ;
  - **faux** sinon.
- `ask: "gap"` : **phrase à trou à écrire**. `sentence` est la phrase arabe avec un seul `{0}` ;
  `answers` liste ce qui remplit le trou (au moins une lettre : jamais un signe seul) ; `fr` est la
  traduction de la phrase entière. Le trou peut être un mot entier (`"… {0} …"`), une fin de mot
  (`"ذَهَبْ{0} إِلَى الْمَسْجِدِ."`, réponse `"تُمْ"` : l'app ajoute le trait de liaison) ou un verbe
  entier à conjuguer. La correction montre et lit la phrase complète.
  ```json
  { "id": "…#9", "type": "typing", "ask": "gap", "sentence": "ذَهَبْ{0} إِلَى الْمَسْجِدِ.",
    "fr": "Vous êtes allés à la mosquée.", "answers": ["تُمْ"], "harakat": true,
    "instruction": "Écris la terminaison du verbe.", "hint": "Verbe : {ar|ذَهَبَ} « il est allé »." }
  ```
- `harakat: true` (tout `typing`) : **voyelles obligatoires**. La réponse n'est juste que si toutes
  ses harakat sont là et justes (seul écart toléré : un sukūn sur une lettre de prolongation
  ا ى و ي) ; un bandeau l'annonce au-dessus du clavier. Deux réponses peuvent alors ne différer que
  par leurs harakat. À réserver à ce que la question veut vérifier : terminaisons de cas et de
  conjugaison, premières fois qu'on écrit un mot, voyelle au cœur de la leçon. Sans ce champ, les
  voyelles sont facultatives (remarque si elles sont fausses). **Obligatoire quand la réponse a les mêmes lettres que la question**
  (« Mets {ar|فَتَحَ} au passif » : `فُتِحَ`) : sinon, recopier la question serait compté juste (règle du 25 décembre).
- `hint` (tout `typing`, facultatif) : une aide en français sous la question (`{ar|…}` permis).
- L'élève écrit avec le **clavier arabe intégré** de l'app (lettres, hamza, ligne de signes ;
  ponctuation quand une réponse contient un espace ou un signe de ponctuation).

### 9.8 `true_false` : vrai ou faux
```json
{
  "id": "…#9", "type": "true_false",
  "context": { "icon": "book" },
  "statement": { "ar": "هٰذَا بَيْتٌ.", "fr": "Ceci est une maison." },
  "answer": false
}
```
- `statement` est soit `{ ar, fr }` (l'arabe est affiché et lu ; la traduction n'apparaît
  qu'après la réponse), soit `{ fr }` seul (affirmation en français, ex. sur la grammaire).
  Dans un chapitre en immersion (palier 1 et plus, ou réglage « Arabe »), le `fr` d'un énoncé `{ ar, fr }`
  sert aussi d'aide : il s'affiche **toujours derrière le bouton « FR »** (jamais d'office, pour ne pas supprimer l'exercice de lecture). Hors immersion
  rien ne change, l'exercice reste une lecture de l'arabe seul. Le `ar` et le `fr` doivent avoir la même valeur de vérité.

### 9.9 `question` : question à choix (compréhension, grammaire)
```json
{
  "id": "…#10", "type": "question",
  "context": { "dialogue": "medine-t1.l01.dialogue-1#1" },
  "prompt": { "fr": "Qu'est-ce que Ḥāmid montre en premier ?" },
  "choices": [ { "fr": "Une maison" }, { "fr": "Une mosquée" }, { "fr": "Une porte" } ],
  "answer": 0
}
```
- `prompt` et chaque choix sont `{ "fr": … }` ou `{ "ar": … }`. 2 à 4 choix, tous différents.
- `answer` est l'index du bon choix **dans le fichier** ; l'app mélange les choix à l'affichage
  (sauf `"shuffle": false`, par exemple pour garder « oui » avant « non »).
- Les options d'un `fill_gap` et les cartes d'un `sort` sont mélangées aussi. `explain` cite donc les mots eux-mêmes, jamais leur place : pas
  de « la deuxième phrase est fausse » ni de « les trois premiers ont le tanwin » (contrôlé par `tools/controle_textes.py`).
- **La bonne réponse ne se devine pas à sa longueur** : des longueurs à peu près égales, et pas toujours la bonne en tête. Le contrôle refuse une
  bonne réponse une fois et demie plus longue que toutes les autres, et mesure l'astuce « cliquer sur la plus longue » (44 % des questions le
  26 décembre, pour 35 % au hasard). Le détail va dans `explain` (« la fatha », pas « la fatha, car le nom est au singulier »), ou une mauvaise
  réponse est étoffée, en restant clairement fausse. Les choix commencent de la même façon (tous par « Parce que », ou aucun).

### 9.10 `dialogue` : conversation audio
```json
{
  "id": "…#1", "type": "dialogue",
  "title": "Qu'est-ce que c'est ?",
  "intro": "Yāsir découvre le quartier de Ḥāmid.",
  "speakers": {
    "A": { "name": "Yāsir", "voice": "m2" },
    "B": { "name": "Ḥāmid", "voice": "m1" }
  },
  "lines": [
    { "speaker": "A", "ar": "مَا هٰذَا؟", "fr": "Qu'est-ce que c'est ?" }
  ]
}
```
Une ligne = un audio. « Écouter le dialogue » enchaîne toutes les lignes (pause de 0,45 s entre deux ;
une minuterie de secours passe à la ligne suivante si la voix du téléphone ne signale pas la fin) ; la ligne en
cours est surlignée ; on peut rejouer une ligne en la touchant et afficher ou masquer les traductions (case
« Traduction », **décochée en arrivant sur chaque dialogue**, décision de l'utilisateur du 15 décembre).

Voix : chaque personnage a une voix de `course.json` du bon genre (`m1` à `m13`, `f1` à `f8`) ; **deux personnages
d'un même dialogue n'ont jamais la même voix** (la validation le refuse). `python3 tools/distribution_voix.py
--ecrire` distribue les voix (voix fixe pour les personnages fréquents, familles de voix évitées) ; à relancer
après l'écriture d'un dialogue. Les répliques sont enregistrées (Google Chirp 3 HD, Opus) : voir `docs/dialogues.md`.

### 9.11 `sort` : ranger des cartes
```json
{
  "id": "…#11", "type": "sort",
  "instruction": "Range chaque mot selon la lettre qui suit l'article.",
  "categories": [ { "fr": "lettre lunaire" }, { "fr": "lettre solaire" } ],
  "cards": [ { "ar": "الْقَمَرُ", "category": 0 }, { "item": "w:shams", "category": 1 }, { "fr": "un chien", "category": 0 } ]
}
```
- 2 ou 3 catégories (`{fr}` ou `{ar}`), 3 à 8 cartes ; chaque carte a **exactement un** champ
  `item` (élément déjà présenté), `ar` ou `fr`, et l'indice de sa catégorie. Chaque catégorie reçoit
  au moins une carte. Une carte ne doit pouvoir aller que dans **une** catégorie.
- Les cartes arrivent une par une (mélangées) ; on touche la catégorie. Une erreur secoue la
  catégorie et la carte reste ; l'exercice se termine quand tout est rangé (comme `match` :
  avec des erreurs, il compte comme raté sans revenir).

### 9.12 `spot` : repérer des mots dans une phrase
```json
{
  "id": "…#12", "type": "spot",
  "instruction": "Touche les mots qui portent l'article {ar|الْ}.",
  "words": ["الْبَابُ", "مَفْتُوحٌ،", "وَالْقَلَمُ", "مَكْسُورٌ."],
  "answers": [0, 2],
  "fr": "La porte est ouverte, et le stylo est cassé."
}
```
- `instruction` **obligatoire** : c'est la question. `words` : 2 à 12 mots découpés à la main (la
  ponctuation reste sur son mot) ; `answers` : indices (à partir de 0) de **tous** les bons mots,
  pas tous les mots. `fr` (facultatif) : traduction affichée sous la phrase.
- On sélectionne un ou plusieurs mots puis « Vérifier » : juste seulement si la sélection est
  exactement `answers`.
- L'app ne dit pas combien de mots toucher. Quand la consigne est au singulier (« Touche le prédicat ») et que la réponse a plusieurs mots,
  la consigne le précise : « Touche le prédicat (deux mots). », `… (كَلِمَتَانِ).`

### 9.13 `build` : écrire un mot lettre par lettre
```json
{ "id": "…#13", "type": "build", "item": "w:miftah", "extra": ["ب"] }
```
- `item` : un **mot** déjà présenté (pas d'espace), de 2 à 9 lettres. Les étiquettes sont ses
  lettres sans harakat (l'alif suscrit n'en est pas une : `هٰذَا` → ه ذ ا), plus 0 à 3 lettres
  `extra` (une lettre chacune), mélangées. Le mot s'écrit (lettres liées) au fil des touches ;
  « Vérifier » compare les lettres. La correction montre le mot vocalisé et le lit.

### 9.14 `memory` : jeu de mémoire
```json
{ "id": "…#14", "type": "memory", "mode": "icon-ar", "items": ["w:kalb", "w:qitt", "w:dik"] }
```
- 3 à 6 éléments déjà présentés, soit 6 à 12 cartes retournées. `mode` : `ar-fr` (arabe ↔
  français) ou `icon-ar` (image ↔ arabe ; chaque élément a une icône différente).
- On retourne deux cartes ; une paire reste visible, sinon elles se referment. Une carte arabe se
  fait entendre. Le jeu compte toujours comme réussi (chercher fait partie du jeu) : c'est un
  moment ludique de consolidation, pas une évaluation.

### 9.15 `multi` et les défis notés (`test`, `exam`)

Les quiz que le professeur propose après certains chapitres sont, dans l'app, des « défis » (tome 1 : `docs/sources-quiz.md` ; tome 2 : `docs/sources-quiz-t2.md`, avec un `test` supplémentaire pour l'examen de la première partie, qui ne valide pas le tome) ; tome 3 : `docs/sources-quiz-t3.md` ; tome 4 : `docs/sources-quiz-t4.md` (énoncés `prompt.ar` du professeur avec leur traduction `hint`) : des chapitres à part (dossier `qNN`,
`label` « Défi N » ; le grand défi final : dossier `exam`, `label` « Le grand défi »), placés dans `level.json`
après le chapitre indiqué. Chacun a une seule partie et une seule activité (`test`, ou `exam` pour l'examen
final, dont la réussite **valide le tome**). Une telle activité ne contient que des écrans `question` et `multi` ; un `test` peut
s'ouvrir sur une fiche (`tip`) qui explique ce qu'est un défi : seulement le premier, `medine-t1.q01`.

Règles propres à ces activités :
- **Ordre des questions** : dans un `exam`, l'app mélange les questions à chaque démarrage (`sessionOrder`, 22 décembre) :
  chaque question doit se comprendre seule, sans renvoi à une autre (« seconde partie », « même phrase »… ; vérifié par
  `ExamTest`). Un `test` garde l'ordre du fichier. Quitter un défi ou un examen fait tout recommencer (choix de
  l'utilisateur : pas de reprise).
- **Une seule tentative** par question : une question ratée ne revient pas.
- **Les voyelles sont toujours affichées**, quel que soit le réglage (beaucoup de questions portent sur elles) ;
  deux choix peuvent donc ne différer que par les harakat.
- **Points** : chaque `question` / `multi` a `points` (1 par défaut, 1 à 20), ceux du professeur. La note est
  `20 × points gagnés / points possibles` ; le quiz est **réussi à 12/20** (60 % des points, calcul entier).
  `points` est refusé en dehors d'un `test` / `exam`.
- Un `question` y accepte 2 à 12 choix (au lieu de 4).
- Les phrases fautives en choix sont permises (le contrôle « démonstratif / genre » ne s'y applique pas).

```json
{
  "id": "…#3", "type": "multi",
  "prompt": { "fr": "Parmi ces lettres, lesquelles sont des signes du féminin ?" },
  "choices": [ { "ar": "ي" }, { "ar": "ى" }, { "ar": "ن" }, { "ar": "ة" } ],
  "answers": [1, 3], "points": 5, "explain": "…"
}
```
- `multi` : 2 à 12 choix (`fr` ou `ar`), `answers` non vide, sans doublon, dans les bornes. Il est juste
  **seulement si la sélection est exactement `answers`** (tout ou rien). `shuffle` comme pour `question`.
- Le résultat est enregistré comme une activité ordinaire : `score` = points gagnés / points possibles, `passed`
  = note ≥ 12/20 ; la meilleure note reste donc `score × 20`.

---

### 9.16 `fill_table` : tableau à remplir

Créé pour le cours de sarf (`sarf-1`, `docs/sarf1-vue-densemble.md` § 9) : le professeur y fait conjuguer un verbe
(passé, présent, impératif, nom d'action), donner la mesure ou les participes d'un mot. Des lignes (un verbe ou un nom
par ligne), des colonnes (au plus 4), des cases **données** et des cases **à écrire** avec le clavier arabe intégré.

```json
{
  "id": "…#5", "type": "fill_table",
  "columns": ["الْمَاضِي", "الْمُضَارِعُ", "الْأَمْرُ"],
  "rows": [
    { "cells": [ { "given": "كَتَبَ" }, { "answers": ["يَكْتُبُ"] }, { "answers": ["اُكْتُبْ"] } ], "fr": "écrire" },
    { "cells": [ { "given": "نَعِمَ" }, { "answers": ["يَنْعَمُ", "يَنْعِمُ"] }, { "given": "اِنْعَمْ" } ] }
  ],
  "harakat": true, "hint": "Écris le présent et l'impératif."
}
```
- `columns` : 2 à 4 en-têtes arabes vocalisés ; la **première colonne s'affiche à droite**, comme sur la feuille du professeur.
- `rows` : 1 à 4 lignes, une case par colonne ; au plus **12 cases à écrire** en tout. Chaque ligne a au moins une case
  donnée **et** au moins une case à écrire. `fr` (facultatif) : le sens de la ligne, montré à la correction.
- Une case est `{ "given": "…" }` (mot affiché) **ou** `{ "answers": ["…", …] }` (réponses justes ; **les lister toutes** :
  `نَعِمَ` a deux présents, un nom d'action peut avoir deux formes ; la première est montrée si la case est fausse).
- `harakat: true` : voyelles obligatoires dans chaque case à écrire (comme `typing`) ; deux réponses d'une même case
  ne peuvent alors différer que par leurs harakat. Sans `harakat`, les réponses doublons sans voyelles sont refusées.
- `hint` (facultatif) : aide française sous le tableau. `instruction` / `instructionAr` / `context` / `explain` comme les autres exercices.
- **Correction** : l'écran est juste seulement si **toutes** les cases à écrire le sont ; la correction colore chaque case
  (vert, couleur de remarque pour « juste avec remarque », rouge) et montre la réponse attendue sous une case fausse. « Vérifier » s'active
  quand toutes les cases sont remplies ; toucher une case l'active, « Case suivante » passe à la suivante.
- **Pas dans un défi noté** (`test` / `exam`) : il ne contient que des `question` et des `multi`.
- Audio : le mot de chaque case donnée et la première réponse de chaque case à écrire se lisent (`Audio.needs`).
- Générateur : `tbl_fill(columns, rows, harakat=True, hint=None, …)` dans `tools/generateur_contenu.py`.

### 9.17 `analysis` : analyse d'une phrase (`إِعْرَابٌ`)

Créé pour le cours Al-Ajroumiya (`docs/ajroumiya-vue-densemble.md` § 13) : le professeur analyse chaque exemple dans une
formule fixe (`مُوسَى : فَاعِلٌ مَرْفُوعٌ وَعَلَامَةُ رَفْعِهِ الضَّمَّةُ الْمُقَدَّرَةُ مَنَعَ مِنْ ظُهُورِهَا التَّعَذُّرُ`). L'écran
affiche la phrase mot par mot ; l'élève analyse 1 à 4 de ses mots, **étape par étape**, en touchant des pastilles ; chaque
étape se corrige aussitôt (**une seule tentative**) et la formule se construit sous la phrase, puis se lit et se traduit.

```json
{
  "id": "…#5", "type": "analysis",
  "words": ["جَاءَ", "مُوسَى"], "fr": "Moïse est venu.",
  "targets": [ {
    "word": 1, "fr": "Moïse est le sujet du verbe, au nominatif ; …",
    "steps": [
      { "ask": { "ar": "الْوَظِيفَةُ", "fr": "la fonction" },
        "choices": [ { "ar": "فَاعِلٌ", "fr": "sujet du verbe" }, { "ar": "مَفْعُولٌ بِهِ", "fr": "complément d'objet" } ], "answer": 0 },
      { "ask": { "ar": "الْعَلَامَةُ", "fr": "la marque" }, "lead": "وَعَلَامَةُ رَفْعِهِ",
        "choices": [ { "ar": "الضَّمَّةُ", "fr": "la damma" }, { "ar": "الْفَتْحَةُ", "fr": "la fatha" } ], "answer": 0 }
    ] } ]
}
```
- `words` : 1 à 8 mots arabes vocalisés (sans espace), dans l'ordre de lecture ; `fr` : la traduction de la phrase (montrée à la fin).
- `targets` : 1 à 4 mots à analyser, dans l'ordre de la phrase, chacun une fois ; au plus **12 étapes** en tout. `word` est l'indice
  dans `words` ; `fr` est la traduction de la **formule complète** (bouton « Traduire »).
- `steps` : 2 à 5 par mot, dans l'ordre de la formule. Une étape a une question `ask` (arabe vocalisé, `fr` facultatif), 2 à 5
  pastilles `choices` (arabe vocalisé ; `fr` en petit dessous, **donné à toutes les pastilles de l'étape ou à aucune**) et l'indice
  `answer` de la seule bonne. `lead` (facultatif) : le bout de formule qui précède la réponse (`وَعَلَامَةُ رَفْعِهِ`).
- **La formule est calculée** (`AnalysisScreen.formula`) : `mot :` puis, pour chaque étape, `lead` et la pastille juste. Elle est lue
  par la voix, ainsi que la phrase. Pour qu'elle soit fidèle au professeur, les étapes se suivent dans l'ordre de sa formule et les
  `lead` portent les mots de liaison. Un mot dont la marque est sous-entendue a une étape de plus (la cause) : le contenu
  l'écrit explicitement, il n'y a pas d'étapes conditionnelles.
- Une seule bonne pastille par étape : si deux réponses sont justes, n'en mettre qu'une parmi les choix.
- `shuffle` (vrai par défaut) : pastilles mélangées à chaque passage ; `false` pour garder l'ordre écrit (les quatre cas).
- **Correction** : la pastille touchée passe au vert ou au rouge (et la bonne se montre après une erreur), puis l'étape suivante
  apparaît d'elle-même (0,75 s après une réponse juste, 1,7 s après une erreur). L'écran se termine comme `sort` : juste sans faute,
  « juste avec remarque » (nombre d'erreurs) sinon. Dans la formule, une réponse montrée à l'élève est en couleur de remarque.
- **Pas dans un défi noté** (`test` / `exam`) : seuls `question` et `multi` y sont permis ; les questions d'analyse d'un examen deviennent
  des QCM dont les choix ne diffèrent que par la fonction, le cas **ou** la marque.
- Voyelles toujours affichées (`needsHarakat`) ; audio : la phrase et la formule de chaque mot (`Audio.needs`).
- **Consigne par défaut** : `أَعْرِبِ الْجُمْلَةَ.` (`consigne_ar_analysis`) ; `أَعْرِبْ` est déjà dans le contenu du tome 3 (`medine-t3/l01`), `جُمْلَةٌ` au tome 2. Le chapitre qui s'en sert peut écrire `instruction` / `instructionAr` à la main.
- Générateur : `analyse(words, fr_, targets, …)`, `ana_word(word, steps, fr_)` et `ana_step(ask, choices, answer, lead=None)` dans
  `tools/generateur_contenu.py`.

### 9.18 `listening` et `transcript` : la compréhension orale

Une activité `listening` (« Compréhension orale », tomes 3 et 4 seulement, une par chapitre au plus) contient, dans
cet ordre : un écran `listening` (le document sonore, entendu **sans le texte**), 4 à 7 questions (`question`,
`multi`, `typing` avec `ask: question`) qui portent `"context": {"listening": "<id de l'écran listening>"}`, puis un
écran `transcript` (le texte, sa traduction et les mots nouveaux). Cahier des charges, liste des écoutes et
méthode : `docs/comprehension-orale.md`.

```json
{"id": "medine-t3.l06.ecoute#1", "type": "listening", "format": "voice_message",
 "title": "Un message vocal du responsable", "intro": "…",
 "speakers": {"R": {"name": "Le responsable", "voice": "m2"}},
 "lines": [{"speaker": "R", "ar": "…", "fr": "…"}]}
{"id": "medine-t3.l06.ecoute#9", "type": "transcript", "listening": "medine-t3.l06.ecoute#1",
 "glossary": [{"ar": "…", "fr": "…"}]}
```

| Champ | Rôle |
|---|---|
| `format` | `voice_message`, `phone_call`, `conversation`, `podcast`, `radio`, `announcement` ou `guided_tour` : l'emoji et le libellé de l'écran |
| `title`, `intro` | le titre et la courte présentation (point de grammaire, situation), sans indice sur le contenu |
| `speakers`, `lines` | comme un `dialogue` : chaque personnage a sa voix ; chaque ligne a son arabe et sa traduction |
| `listening` (transcript) | l'id de l'écran `listening` de la même activité |
| `glossary` (transcript) | les mots pas encore enseignés (6 au plus), avec leur traduction (`{ar|…}` pour l'arabe cité) |

- Les questions ratées reviennent **avant** la transcription.
- Générateur : `ecoute(format_, title, intro, speakers, lines)`, `ecoute_ctx(name)`, `transcription(name, glossary)`.
- Contrôle du lexique : `python3 tools/controle_lexique_ecoutes.py` (lancé par la CI avec `--strict`).

## 10. Audio

Aucun nom de fichier audio n'est écrit dans le contenu. Chaque texte arabe qui se lit a un audio :
élément (`ar`), pluriel, exemple, bloc `example`, formes d'un bloc `compare`, tout d'un bloc
`breakdown`, phrase complète d'un `fill_gap`, d'un `order` ou d'un `spot`, carte `ar` d'un `sort`,
réponse dictée et question d'un `typing`, énoncé arabe d'un `true_false`, question et choix arabes
d'un `question`, ligne de dialogue ou d'écoute (`listening`). Pour chacun, l'app et le script calculent :

```
empreinte = sha256( "<provider>|<name>|<rate>|<texte NFC envoyé à la synthèse>" ) → 20 premiers caractères hexadécimaux
fichier   = assets/audio/<empreinte>.mp3
```

Le texte envoyé est `tts` s'il est défini (uniquement pour le `ar` d'un élément), sinon le texte arabe.
La voix est celle du locuteur (dialogue, écoute), de l'élément (`voice`), sinon `defaultVoice`.
Conséquences :
- modifier un texte ou une voix change l'empreinte : le script génère le nouveau fichier et signale
  l'ancien comme inutilisé ;
- un même texte avec la même voix n'est généré qu'une fois, même s'il apparaît dans dix exercices ;
- `audioFile` (enregistrement manuel) court-circuite tout ce mécanisme pour l'élément concerné ;
- dans l'APK, tous ces fichiers sont rangés dans un seul (`docs/poids.md`) : cela ne change rien au dépôt.

---

## 11. Ce que le validateur vérifie (le build échoue sinon)

- `formatVersion` connu ; JSON conforme à ce document (champs obligatoires, types, valeurs permises,
  aucun champ inconnu — une faute de frappe dans un nom de champ est une erreur, pas un oubli silencieux).
- Identifiants bien formés, uniques, et cohérents avec leur parent et leur fichier.
- Toutes les références existent (éléments, voix, icônes, écrans de dialogue).
- Un exercice n'utilise que des éléments **déjà présentés** (dans la même activité avant lui, ou dans
  une activité ou un chapitre précédent) ; il en va de même pour les distracteurs.
- Traductions `fr` uniques dans un chapitre ; distracteurs différents de la bonne réponse.
- `mcq` : 2 ou 3 distracteurs ; en mode `icon-ar`, l'élément a une icône ; sans distracteurs
  explicites, au moins 2 candidats disponibles.
- `match` : 3 à 5 éléments ; en mode `sing-plur`, tous ont un pluriel, sans doublon. Jamais deux synonymes déclarés dans la même
  association (ni dans un jeu de mémoire) : l'élève qui les échange n'aurait pas tort.
- `fill_gap` : chaque `{n}` présent une fois et correspondant à `gaps` ; chaque réponse dans `options` ;
  options différentes même sans harakat.
- `order` : les `answers` n'emploient que les étiquettes de la première ; étiquettes et
  distracteurs différents même sans harakat (ou strictement identiques, donc interchangeables).
- `typing` : `item` ou `answers` (pas les deux) ; `question` présent si et seulement si `ask` vaut `question` ; `sentence` (un seul `{0}`) présent si et seulement si `ask` vaut `gap` ; avec `harakat`, chaque réponse porte des harakat.
- `question` : 2 à 4 choix différents même sans harakat, `answer` dans les bornes (dans un quiz noté : 2 à 12
  choix différents, harakat comprises).
- `multi` : 2 à 12 choix différents, `answers` non vide, sans doublon, dans les bornes ; `points` seulement dans un
  quiz noté (`test`, `exam`), qui ne contient que des `question` et des `multi`.
- `sort` : 2 ou 3 catégories et 3 à 8 cartes, toutes différentes ; chaque carte a un seul champ et
  une catégorie existante ; chaque catégorie a au moins une carte.
- `spot` : 2 à 12 mots sans espace ; `answers` non vide, sans doublon, dans les bornes, et pas tous les mots.
- `build` : un seul mot de 2 à 9 lettres ; au plus 3 `extra`, chacune une seule lettre.
- `memory` : 3 à 6 éléments, textes et traductions différents ; en `icon-ar`, icônes présentes et différentes.
- Blocs : `compare` 1 à 6 lignes ; `breakdown` 2 à 6 morceaux qui redonnent exactement le tout ;
  `gallery` 2 à 9 éléments déjà présentés ; `illustration` : un dessin connu (`Icons.ILLUSTRATIONS`).
- Article vocalisé selon la règle lunaire / solaire (§3).
- `synonyms` / `antonyms` d'un élément : textes arabes vocalisés, sans doublon (même sans harakat) ni synonyme à la fois contraire, et jamais le mot lui-même.
- Pas de démonstratif masculin (`هٰذَا`, `ذٰلِكَ`) directement suivi d'un nom marqué féminin
  (`gender: "f"`), ni de `هٰذِهِ` directement suivi d'un nom marqué masculin (`gender: "m"`). Si deux
  éléments de genres différents s'écrivent pareil sans harakat (`رَجُلٌ` « un homme », `رِجْلٌ` « une
  jambe »), la forme n'est pas contrôlée. Le féminin de `ذٰلِكَ` (`تِلْكَ`) n'est pas encore enseigné.
- Deux textes qui ne diffèrent que par `هٰذَا` / `ذٰلِكَ` / `هٰذِهِ` ne peuvent pas être deux choix d'un QCM.
- `context.dialogue` désigne un écran `dialogue` déjà vu.
- Règles du texte arabe (§3) et balises `{ar|…}` bien formées.
- Chaque audio attendu existe dans `assets/audio/`.
- Compréhension orale (§9.18) : un écran `listening` seulement dans une activité `listening`, qui a exactement la
  forme écoute, 4 à 7 questions, transcription ; durée estimée de 60 à 120 s (`Listening.estimatedSeconds`) ;
  une seule activité `listening` par chapitre ; `transcript` et `context.listening` renvoient à l'écoute de la
  même activité, placée avant ; 6 mots au plus dans `glossary`.

---

## 12. Révisions (onglet Réviser)

Les révisions utilisent la répétition espacée **FSRS** (l'algorithme d'Anki) : chaque mot et chaque
point de grammaire a une stabilité (en jours) et une difficulté ; la prochaine révision tombe quand
la probabilité de s'en souvenir descend à 90 %.

- **Entrée en mémoire** : à la fin d'une activité, chaque élément présenté (`present`, avec
  `review` ≠ `false`) devient une carte ; une activité `grammar` devient un point de grammaire.
- **Notes** (jamais demandées à l'utilisateur) : réponse fausse au premier essai → « oublié » ;
  juste avec une remarque → « difficile » ; juste → « bien ». Un point de grammaire est noté selon la
  part de réponses justes du premier coup (≥ 85 % bien, ≥ 60 % difficile, sinon oublié).
- **Séance de vocabulaire** : les cartes dues d'abord (les plus effacées en premier), puis les plus
  fragiles. Exercice selon la solidité du souvenir : reconnaître (arabe → français) quand il est
  fragile, retrouver l'arabe (français → arabe, écoute, image) ensuite, l'écrire quand il est solide.
  Les distracteurs viennent du même chapitre puis du même niveau, sans doublon de traduction ni de
  texte arabe (même sans harakat), ni de mot qui serait juste aussi : même sens (`Meanings.close` : « en face de, vis-à-vis
  de » et « en face de, en direction de ») ou image qu'on peut confondre (`Icons.alike`).
- **Séance de grammaire** : exercices de la leçon du point, mélangés, précédés du rappel de la règle
  (ses astuces) quand le point est fragile ou jamais révisé.
- **Maîtrise affichée** : à travailler (oubli récent, souvenir très fragile ou déjà effacé), à revoir,
  acquis (souvenir solide au moins trois semaines et encore frais).

### Champs réservés à l'entraînement de conjugaison

`listen` (`question`), `labels` (`spot`) et `parts` (`build`) n'existent que pour les exercices composés par l'app
(`core/.../conjugation/ConjugationExercises.kt`, `docs/conjugaison.md` § 9). La validation les refuse dans un cours.

---

## 13. Le cours « L'alphabet arabe »

Un cours à part, dans `content/lire/`, avec son propre format (`core/.../reading/ReadingModel.kt`) : il ne suit pas les règles des § 4 à 12. **Il est écrit
par `tools/lire/cours.py` : ne jamais modifier ces fichiers à la main.** Pédagogie, choix et outils : `docs/alphabet.md`.

- `lettres.json` : les 32 lettres (nom, son, geste, formes, syllabes, voisines) et les 20 signes ; `c01.json` à `c10.json` : les chapitres.
- Écrans qui montrent : `note`, `letter`, `mouth`, `forms`, `trace`, `read` ; écrans où l'on répond : `find`, `listen`, `see`, `same`, `build`, `match`, `ask`,
  `order`. La bonne réponse est toujours la première : l'app mélange.
- Clés des cartes : `lire:voir:ba.debut` (voir une forme et la dire), `lire:ouir:ba` (entendre et retrouver), `lire:voir:fatha`, `lire:ouir:fatha`.
- `traces.json`, `mots.json`, `bouche.json` : des dessins calculés ; `sons.json` : quel fichier de `audio/lire/` dit quelle syllabe.
- `validateContent` refuse : une lettre ou un signe demandé avant d'avoir été montré, un son, un tracé ou un dessin absent, une carte qu'aucune leçon n'ouvre, deux
  choix identiques, un mot assemblé qui n'est pas le bon.
