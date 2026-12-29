# Guide de conception des leçons

Ce guide donne **un cadre fixe** (ce qui ne change jamais, pour que toute l'app reste cohérente)
et **une palette d'outils** dans laquelle on choisit librement, leçon par leçon, la meilleure façon
de présenter chaque notion. Si aucun outil ne convient, la partie 4 explique comment en créer un
nouveau sans casser la cohérence.

Le format technique de chaque outil est dans `docs/content-format.md` ; la procédure complète
d'ajout d'une leçon dans `.claude/skills/nouvelle-lecon/SKILL.md`. La règle n° 1 (`CLAUDE.md`)
prime sur tout : un bel exercice faux est pire que pas d'exercice.

---

## 1. Le cadre fixe

**Structure** : niveau → chapitre (une leçon du livre) → parties → activités → écrans. Le dernier
élément d'un chapitre est toujours le **Bilan du chapitre** (`quiz`).

**Rythme d'une activité** (8 à 16 écrans) :
1. On **présente** avant d'exercer : un mot apparaît dans un `present` avant tout exercice qui
   l'utilise ; une règle apparaît dans un `tip` avant d'être exigée.
2. On **alterne** : jamais plus de 3 écrans de présentation d'affilée, jamais 3 fois de suite le
   même type d'exercice.
3. La difficulté **monte** : reconnaître (`mcq`, `match`, `memory`, `sort`) → comprendre
   (`question`, `true_false`, `spot`) → produire (`fill_gap`, `order`, `build`, `typing`).
4. On **termine** sur un exercice de production ou un jeu (pas sur une astuce).

**Textes** :
- français : tutoiement, phrases courtes, typographie française ;
- arabe : entièrement vocalisé ;
- titres d'activité : courts et concrets (« Le corps », « Lune ou soleil ? ») ;
- consignes : la consigne par défaut du type suffit en général ; une consigne propre seulement si elle aide vraiment.

**Interface (pour tout nouvel écran)** :
- **Composants communs :**
  - `ChoiceCard`, `TokenChip` et `MatchTile`, avec les états `ChoiceState` ;
  - `ArabicText` (police Naskh, interligne large) et `RichText` (français balisé) ;
  - `ListenButtons`, `ContentIcon`.
- **Couleurs du thème uniquement :**
  - vert = juste ;
  - rouge = faux ;
  - ambre = remarque ;
  - couleur principale = sélection et accents.
- **Pas de couleur sur une partie d'un mot arabe** : cela casse la liaison des lettres. Pour montrer les morceaux d'un mot, on les sépare (bloc `breakdown`).
- **Retour à chaque geste :**
  - son et vibration (`SoundEffects`, `rememberHaptics`) ;
  - rebond quand c'est juste, tremblement quand c'est faux (`answerAnimation`) ;
  - le panneau de correction en bas.
- **Arabe de droite à gauche** dans les rangées d'étiquettes (`RtlFlow`).
- **Accessibilité :**
  - zones à toucher d'au moins 48 dp ;
  - lisible en thème sombre et sur un petit téléphone.

**Encadrés** :
- `note` neutre pour un complément ;
- `warning` pour un piège ou une exception ;
- `memo` pour un moyen de retenir ;
- `culture` pour le sens d'un mot, l'histoire ou la culture (toujours vérifié, jamais anecdotique au point d'être douteux).

---

## 2. La palette

### Présenter

| Outil | Idéal pour | À éviter |
|---|---|---|
| `present` | chaque nouveau mot ou phrase (genre, pluriel, note, exemple) | une règle de grammaire |
| `tip` + `paragraph` | expliquer une règle en 2 ou 3 phrases | les longs pavés (découper en plusieurs `tip`) |
| `example` | une phrase modèle à écouter | une liste de mots isolés (→ `gallery`, `table`) |
| `table` | un système (lettres lunaires, pronoms, terminaisons) | deux colonnes « avant / après » (→ `compare`) |
| `compare` | une **transformation** : indéfini → défini, singulier → pluriel, masculin → féminin, nominatif → génitif… | des formes sans lien de transformation |
| `breakdown` | un mot ou un groupe **composé** : article + nom, particule collée (وَ, بِ, لِ), nom + pronom suffixe, annexion | un mot simple |
| `gallery` | un **rappel visuel** de mots déjà vus (début de rappel, fin de thème) | des mots nouveaux (ils doivent passer par `present`) |
| `illustration` | **présenter** quelque chose qui se voit (les quatre Tomes de Médine ; Pétra ou une carte, en premier bloc : « Une page d'histoire ») | décorer une règle de grammaire |
| `note` + `tone` | exception, piège, moyen de retenir, culture | le cœur de la règle (→ `paragraph`) |
| `dialogue` | la langue en situation, avec les mots du chapitre | du vocabulaire jamais présenté |

### Exercer

| Outil | Ce qu'il entraîne | Idéal pour |
|---|---|---|
| `mcq` (`ar-fr`, `fr-ar`, `audio-ar`, `icon-ar`) | reconnaître un mot | juste après la présentation |
| `match` (`ar-fr`, `audio-ar`, `sing-plur`) | relier des formes | 3 à 5 mots d'un même thème, les pluriels |
| `memory` | consolider en jouant | fin d'un thème de vocabulaire illustré |
| `sort` | **classer** selon une règle | lunaire / solaire, masculin / féminin, chose / personne (مَا / مَنْ), proche / loin, nom / verbe / particule |
| `question` | comprendre une règle ou un dialogue | une question de grammaire, la compréhension d'un dialogue |
| `true_false` | vérifier une affirmation | un piège fréquent, la compréhension |
| `spot` | **repérer** une notion dans une phrase | « touche le mot défini », « touche la particule », « touche la préposition » |
| `fill_gap` | choisir la bonne forme en contexte | accords, terminaisons, choix du mot outil |
| `order` | construire une phrase | ordre des mots, phrase nominale |
| `build` | **orthographe** d'un mot nouveau | mots dont l'écriture surprend (alif long, ة, lettres proches) |
| `typing` | produire de mémoire | fin d'activité, réponse à une question |
| `fill_table` | **conjuguer, dériver** : écrire plusieurs formes d'un mot dans un tableau | cours de sarf : passé / présent / impératif / nom d'action, participes, mesure ; deux à quatre colonnes (voir `docs/content-format.md` § 9.16) |
| `analysis` | **analyser une phrase** (`إِعْرَابٌ`) : fonction, cas, marque, apparente ou sous-entendue, cause, étape par étape | cours Al-Ajroumiya ; la formule du professeur se construit sous la phrase (voir `docs/content-format.md` § 9.17) |
| activité `listening` | **comprendre à l'oral**, sans le texte : un document (message vocal, appel, radio, annonce…) puis 4 à 7 questions, puis la transcription | tomes 3 et 4 : une par chapitre **au plus**, seulement quand le thème du chapitre sert à converser, avec les mots déjà enseignés (voir `docs/comprehension-orale.md`) |

---

## 3. La liberté : choisir pour chaque leçon

Pour chaque leçon, partir des notions du PDF et se demander pour chacune : **quelle est la façon
la plus claire de la montrer, puis la plus efficace de l'entraîner ?**

1. Lister les notions (mots, règle, exception, prononciation, explication d'oral à ajouter).
2. Pour chaque notion, choisir dans la palette :
   - une transformation se montre avec `compare` ;
   - une composition se montre avec `breakdown` ;
   - une classification s'entraîne avec `sort` ;
   - une notion à reconnaître en contexte s'entraîne avec `spot` ;
   - une orthographe s'entraîne avec `build`.
3. Varier d'une leçon à l'autre : un chapitre doit contenir au moins un jeu (`memory`, `sort`, `build` ou `spot`) en plus des exercices classiques.
4. Écrire le plan du chapitre (parties, activités, outils choisis) avant le JSON.

Exemples tirés des leçons 1 à 6 :
- `sort` مَا / مَنْ dans `l01/grammar-3` ;
- `memory` des animaux dans `l01/vocab-5` ;
- `build` de مِفْتَاحٌ dans `l01/vocab-2` ;
- `gallery` dans `l02/recap` ;
- `compare` et `breakdown` de l'article dans `l03/grammar-2` ;
- `spot` de l'article dans `l03/grammar-3` ;
- `sort` lunaire / solaire dans `l03/practice-1` ;
- `compare` de la kasra après une préposition dans `l04/grammar-1` ;
- `sort` à trois catégories (nom propre / démonstratif / article) dans `l04/grammar-3` ;
- `breakdown` de مِنْ أَيْنَ dans `l04/grammar-6` ;
- `memory` des pays, avec les drapeaux, dans `l04/vocab-3` ;
- `build` de إِلَى (le ى, pas le ي) dans `l04/vocab-1` et de مَكَّةُ (le ة, pas le ه) dans `l04/grammar-5` ;
- `breakdown` de كِتَابُ زَيْدٍ (annexion) dans `l05/grammar-2`, et d'une annexion à trois noms (اِبْنُ عَمِّ زَيْدٍ) dans `l05/grammar-4` ;
- `sort` « annexion / préposition + nom » (deux raisons d'avoir la kasra) dans `l05/practice-1`, et « on appelle / on parle de quelqu'un » dans `l05/practice-5` ;
- `memory` d'images (voiture, sac, cahier, rue, clé) dans `l05/vocab-3` ;
- `compare` de l'interpellation (le tanwin disparaît) dans `l05/grammar-5`.
- `sort` « il l'a fait / il ne l'a pas fait » (réponses en `نَعَمْ` / `بَلَى` / `لَا`) dans `l06/grammar-1`, et « un homme / une femme / plusieurs personnes » (`جَوْعَانُ` / `جَوْعَى` / `جِيَاعٌ`) dans `l06/grammar-3` ;
- `compare` de « tu » au masculin puis au féminin (le `ت` et le pronom collé changent) dans `l06/practice-3` ;
- `build` de `كَوَى` (le `ى`, pas le `ي`) dans `l06/vocab-1` et de `نَبَأٌ` (le siège de la hamza) dans `l06/vocab-3` ;
- `fill_gap` à deux trous (nombres de 11 à 19 selon le genre du dénombré) dans `l06/practice-6`.
- `sort` « féminin avec signe / féminin sans signe » dans `l06/grammar-5`, et `sort` à trois catégories (les trois signes du féminin, avec le ة, le ى et le alif-hamza comme étiquettes) dans `l06/grammar-3` ;
- `compare` du masculin au féminin (طَالِبٌ → طَالِبَةٌ) dans `l06/grammar-4`, et de la forme avec l'article après لِ (الْمُدِيرُ → لِلْمُدِيرِ) dans `l06/grammar-7` ;
- `breakdown` de لِلْمُدِيرِ et de الْحَمْدُ لِلَّهِ (l'alif de l'article qui disparaît) dans `l06/grammar-7` et `l06/vocab-5` ;
- `spot` du ة contre le ه (هٰذِهِ / سَيَّارَةُ) dans `l06/grammar-3` ;
- `memory` d'images (cuillère, marmite, thé ; oreille, jambe, nez, œil, main) dans `l06/vocab-2` et `l06/vocab-4` ;
- `build` de نَافِذَةٌ (le ة, pas le ه) dans `l06/vocab-3`.
- (Tome 2, leçon 10) `compare` de la dizaine (`ثَلَاثٌ` → `ثَلَاثُونَ`) et `breakdown` de `ثَلَاثَةٌ وَعِشْرُونَ` (unité + `وَ` + dizaine) dans `medine-t2/l10/grammar-1` et `grammar-3` ;
  `sort` « avec un nom masculin / féminin » et `sort` à trois catégories (nominatif / accusatif / génitif, la catégorie se déduit du verbe ou de la préposition) dans `l10/grammar-3` et `grammar-4` ;
  `build` de `ثَمَانُونَ` (pas de `ي`) et de `سَادِسٌ` (le `د`, pas le `ت`) dans `l10/grammar-2` et `grammar-7` ;
  `question` à phrase arabe et heures en chiffres (`السَّاعَةُ الْآنَ التَّاسِعَةُ إِلَّا رُبْعًا` → « 8 h 45 ») dans `l10/grammar-8`.
- (Tome 2, leçon 11) `compare` du passé au présent (`أَنَا كَتَبْتُ` → `أَنَا أَكْتُبُ` : où est passé le pronom ?) dans `medine-t2/l11/grammar-3`, et de `سَ` + présent dans `grammar-6` ;
  `sort` à trois catégories (la lettre `أَ`/`نَ`, `تَ` ou `يَ` d'un pronom) dans `l11/grammar-3` et `sort` « pronom apparent / caché » dans `grammar-5` (cartes dont la catégorie reste claire même voyelles masquées : on évite `كَتَبْتُ` / `كَتَبْتَ` / `كَتَبَتْ`, identiques sans harakat) ;
  `sort` « passé / présent » avec `نَزَلَ` / `يَنْزِلُ` pour montrer qu'une lettre du présent ne fait pas tout (`l11/grammar-2`) ;
  `fill_gap` à deux trous (le sujet pluriel et son verbe) dans `l11/practice-5` ; `typing` « question » qui demande de transformer une phrase (au présent, à la forme négative) dans `l11/practice-6` et `grammar-7`, en listant les deux ordres des mots.

- (Tome 2, leçon 12) `sort` « variable / invariable » (`يَكْتُبْنَ` / `يَكْتُبُونَ`, cartes dont la catégorie se déduit du temps) dans `medine-t2/l12/grammar-1`, `sort` à trois catégories (nominatif / accusatif / jussif, la particule `لَنْ` / `لَمْ` livre la réponse même voyelles masquées) dans `l12/grammar-2` ;
  `compare` de « un même verbe, trois états » (`يَدْرُسُ` → `لَنْ يَدْرُسَ` / `لَمْ يَدْرُسْ`) dans `l12/grammar-2` ; `breakdown` de `تَكْتُبُونَ` / `تَكْتُبِينَ` / `تَكْتُبَانِ` (lettre du présent, racine, pronom, `ن` final) dans `l12/grammar-4` ;
  `question` à choix arabes pour faire lire l'analyse du professeur (`فِعْلٌ مُضَارِعٌ مَجْزُومٌ`) dans `l12/grammar-3` ; `fill_gap` du verbe avec le mot d'appel féminin / masculin comme seul indice (`l12/practice-2`, `practice-3`, `practice-5`).

- (Tome 2, leçon 13) `sort` « un des cinq verbes / pas un des cinq » (les cartes se reconnaissent à leur fin, même voyelles masquées) dans `medine-t2/l13/grammar-1`, `sort` « le `ن` reste / le `ن` tombe » et `compare` du nominatif à `لَنْ` / `لَمْ` dans `l13/grammar-2` ;
  `spot` de la chute du `ن` ou de la lettre défectueuse (`l13/grammar-2`, `grammar-5`) ; `question` à choix arabes pour faire lire l'analyse du professeur (`وَعَلَامَةُ رَفْعِهِ ثُبُوتُ النُّونِ`) dans `l13/grammar-3` ;
  `breakdown` du sujet visible ou caché (`يَذْهَبُونَ`, `يَذْهَبْنَ`) et `sort` « le `ن` : marque du nominatif ou pronom » dans `l13/practice-4` ; `sort` « sujet avant / après le verbe » (accord du verbe) dans `l13/practice-3` ;
  `fill_gap` dont les trois options sont le même verbe à trois personnes (le sujet ou le mot d'appel est le seul indice) dans `l13/practice-1` et `practice-2`, et pour les verbes défectueux au jussif (`يَمْشِ` / `يَمْشِي` / `يَمْشُونَ`, options qui diffèrent par une lettre et non par les harakat seuls) dans `l13/grammar-5`.

- (Tome 2, révision 1) `sort` « variable / invariable » appliqué d'abord aux noms puis aux verbes (`دَخَلْتُ`, `تَشْرَبْنَ`, `أَفْتَحُ`…), « marque de base / secondaire » et « le `ن` reste / tombe / est un pronom » (`medine-t2/r01/revue-2`, `revue-5`) ;
  `sort` à trois catégories « raison de l'accusatif » en deux découpages qui couvrent les cinq raisons (`r01/grammar-1`), et « sujet de `إِنَّ` / prédicat de `كَانَ` / complément d'objet » dans le bilan ;
  `question` à choix arabes pour faire lire l'analyse du professeur (`اِسْمُ إِنَّ مَنْصُوبٌ`, `خَبَرُ لَيْسَ مَنْصُوبٌ`, `مَفْعُولٌ بِهِ مَنْصُوبٌ`) ;
  `fill_gap` à réponses multiples (`لَيْسَ زَيْدٌ طَالِبًا` ou `بِطَالِبٍ`) ; `memory` des trois noms de familles de nombres (`r01/grammar-2`) ; tableaux de référence repris du professeur (douze pronoms collés avec `ضَرَبَ`, `يُحِبُّ`, `يُسَاعِدُ`, `إِنَّ`, `لَعَلَّ`).

- (Tome 2, leçon 15) `sort` « à qui parle-t-on ? » (homme / femme / plusieurs personnes : `لَا تَدْخُلْ` / `لَا تَدْخُلِي` / `لَا تَدْخُلُوا`, cartes dont la catégorie se déduit de la fin du verbe) dans `medine-t2/l15/grammar-3` ;
  `sort` « `لَا النَّافِيَةُ` / `لَا النَّاهِيَةُ` » où la voyelle finale est la seule vraie différence : les cartes sont choisies pour que la catégorie se déduise du reste de la phrase (`لِمَ` + `؟`, `أَلَا` + `؟`, pronom sujet `هُوَ`, ponctuation `!`, mot d'appel `يَا أَحْمَدُ`) et non de la voyelle, qui peut être masquée (`l15/grammar-4`, quiz) ;
  `compare` « négation → interdiction » (`لَا تَأْكُلُ` → `لَا تَأْكُلِ`) dans une astuce, où les harakat ne sont jamais masqués ; `spot` du nom et du prédicat de `كَادَ` (`l15/grammar-6`) ; `build` de `لِحْيَةٌ` (le `ة`, pas le `ه`) dans `l15/vocab-1`.

- (Tome 2, leçon 16) `sort` « nom masculin / féminin » où la forme de la couleur (`أَفْعَلُ` / `فَعْلَاءُ`) suffit à répondre (`medine-t2/l16/grammar-1`, `grammar-4` pour `آخَرُ` / `أُخْرَى`) ; `sort` « à qui parle-t-on ? » avec le mot d'appel comme seul indice (`يَا فَاطِمَةُ، مَاذَا تُرِيدِينَ؟`, `l16/grammar-3`) ;
  `sort` à trois catégories des trois `مَا` (négatif, interrogatif, relatif : la catégorie se déduit de la question, de « ce que » ou de la négation, `l16/grammar-5`, `practice-6`) ; `sort` « `عَمْرٌو` / `عُمَرُ` » (cartes qui diffèrent par leurs lettres, jamais deux cartes identiques sans harakat, `l16/grammar-8`) ;
  `compare` « masculin → féminin » des six couleurs (`l16/grammar-1`) et « un même verbe, deux personnes » (`تُرِيدُونَ` → `تُرِدْنَ`, `grammar-3`) ; `memory` des couleurs au féminin sans image (une même pastille ne peut pas désigner à la fois le masculin et le féminin, `l16/vocab-1`) ;
  `fill_gap` à deux trous (le genre de deux noms qui se suivent : `هٰذَا الْقَلَمُ أَخْضَرُ وَهٰذِهِ الْحَقِيبَةُ خَضْرَاءُ`) et question « qu'est-ce qui est jaune ? » (`ذُو الْغِلَافِ الْأَصْفَرِ` : la kasra montre que la couleur décrit la couverture, `l16/practice-3`).

- (Tome 2, leçon 17) `sort` « quelle particule met le verbe à l'accusatif ? » (`أَنْ` / `لِ` / `لَنْ`, les cartes se reconnaissent à la particule, même voyelles masquées) et « la marque du verbe après `أَنْ` » (fatha / chute du `ن` / le verbe ne change pas : cartes `أَنْ يَجْلِسَ`, `أَنْ يَكْتُبُوا`, `أَنْ يَكْتُبْنَ`, `medine-t2/l17/grammar-3`) ;
  `sort` « `أَنْ` + verbe / `أَنَّ` + nom » (catégories en français, cartes où la suite du mot dit la réponse) et « trois emplois de `لِ` » (devant un nom / de but / dans `لِأَنَّ`) ; `sort` « qui peut ? » (le pronom collé de `يُمْكِنُنِي` / `يُمْكِنُكَ` / `يُمْكِنُهُ`, `vocab-1`) ;
  `compare` « `أَنْ` + verbe → nom d'action » (`أُرِيدُ أَنْ أَذْهَبَ` → `أُرِيدُ الذَّهَابَ`, `grammar-2`) et « du nom à `مُنْذُ` + nom » (`أُسْبُوعٌ` → `مُنْذُ أُسْبُوعٍ`, `grammar-7`) ; `breakdown` de `لِآكُلَ` (`لِ` + `آكُلَ`) ;
  `question` à choix arabes pour faire lire l'analyse du professeur (`فِعْلٌ مُضَارِعٌ مَنْصُوبٌ وَعَلَامَةُ نَصْبِهِ حَذْفُ النُّونِ`) ; `typing` « question » avec la réponse donnée en français dans la consigne (`لِمَ…؟` → `لِأَفْهَمَ الْقُرْآنَ`) ; `build` de `عُطْلَةٌ` (le `ة`, pas le `ه`), `ظَرْفٌ` (le `ظ`, pas le `ط`) et `بَصَقَ` (le `ص`, pas le `س`) ; `memory` des saisons et des vacances (sans image).

- (Tome 2, leçon 19) `sort` « quelle particule irait avec cette phrase française ? » (cartes en français, catégories `لَنْ` / `أَنْ` / `لِ`), « que devient la fin du verbe après `لَنْ` ? » (fatha / le `ن` tombe / rien ne change : cartes dont la catégorie se déduit de la lettre du pronom, même voyelles masquées), « futur affirmatif / négatif » (`سَ` ou `لَنْ` livre la réponse), « passé / présent / futur » (les trois négations `مَا`, `لَا`, `لَنْ`), « je / nous / il » et « passé / présent / impératif » ;
  `compare` « du futur au futur négatif » (`سَأَذْهَبُ` → `لَنْ أَذْهَبَ`, où le `سَ` disparaît) dans `medine-t2/l19/grammar-2` ; `question` à choix arabes pour faire lire l'analyse du professeur (`يَكْتُبَ فِعْلٌ مُضَارِعٌ مَنْصُوبٌ وَعَلَامَةُ نَصْبِهِ الْفَتْحَةُ`) dans `l19/grammar-1` ;
  `typing` « question » dont l'énoncé est un simple verbe (`يَشْرَبُونَ` → `لَنْ يَشْرَبُوا`, `l19/practice-6`) et réponse « non » à une question (`l19/practice-2`, en listant la réponse courte et celle qui commence par `لَا،`) ; `build` de `سِفَارَةٌ` (le `ة`, pas le `ه`), de `مُتْعَبٌ` et de `اِعْتَمَرَ` ; `memory` de quatre noms propres (`رَمَضَانُ`, `الْيَهُودُ`, `مُوسَى`, `الْبُخَارِيُّ`, sans image, `l19/vocab-5`) ;
  un tableau de verbes à quatre formes qui réutilise un verbe déjà enseigné (`لَبِسَ`, `l19/vocab-4`) sans le redéfinir, suivi d'un `sort` « passé / présent / impératif ».

- (Tome 2, leçon 20) `fill_gap` dont les trois options sont le même nom à trois cas du duel (`الْمُدَرِّسَانِ` / `الْمُدَرِّسَيْنِ` / `الْمُدَرِّسُونَ`, `بِرِيَالَيْنِ` / `بِرِيَالَانِ` / `بِرِيَالٍ` : elles diffèrent par une lettre, jamais par les seuls harakat) ; `sort` « nominatif / accusatif ou génitif » (la lettre avant le `ن` suffit : `طَالِبَانِ` / `قَلَمَيْنِ`) et à trois catégories (`الْمَرْفُوعُ` / `الْمَنْصُوبُ` / `الْمَجْرُورُ`, phrases dont un seul nom varie et dont la fonction se lit sur le verbe ou la préposition) ;
  `sort` « de base / secondaire » appliqué aux phrases du professeur ; `sort` « `أَحَدُهُمَا` ou `إِحْدَاهُمَا` ? » (le genre du duel se lit au `ة` → `ت`) et « `ذُو` ou `ذَاتُ` ? » ; `breakdown` de `أَحَدُهُمَا` (`أَحَدُ` + `هُمَا`) ; `typing` « question » dont le yā ou l'alif du duel est le seul enjeu (l'instruction nomme le mot à mettre au duel) ; `memory` de quatre objets sans image (`مُشْطٌ`, `مِخَدَّةٌ`, `زِرٌّ`, `مِرْآةٌ`) ; `build` de `مِخَدَّةٌ`, `مَنَارَةٌ` (le `ة`, pas le `ه`) et de `حَادِثٌ` (qu'on ne confond pas avec `حَدِيثٌ`).

- (Tome 2, leçon 21) `sort` « que devient la fin du verbe après `لَمْ` ? » (la damma devient un sukūn / le nūn tombe / rien ne change : cartes reconnaissables à leur fin, même voyelles masquées), « `لَمْ` ou `لَمَّا` ? » (cartes en français : « hier » donne `لَمْ`, « pas encore » donne `لَمَّا`) et « le verbe seul ou avec un pronom » (`قَالَ` / `قُلْتُ`) ; `compare` « un verbe, puis le même verbe nié » (`تَشْرَبُ` → `لَمْ تَشْرَبِ`, `يَرْجِعُ` → `لَمَّا يَرْجِعْ`) et « l'alif qui tombe » (`أَرَادَ` → `أَرَدْتُ`) ; `breakdown` de `أَرَدْتُ` (`أَرَدْ` + `تُ`) ;
- (Tome 2, leçon 24) `sort` « centaines ou milliers ? » (`خَمْسُمِائَةِ كِتَابٍ` / `خَمْسَةُ آلَافِ كِتَابٍ`, cartes reconnaissables au mot `مِائَةِ` ou `آلَافِ`, même voyelles masquées) et « du plus grand au plus petit ou l'inverse » (`l24/grammar-5`), `sort` à trois catégories selon le dernier nombre cité (pluriel génitif / singulier accusatif / singulier génitif, `l24/grammar-6`) ; `compare` du même nombre lu dans les deux sens (3 345) ; `breakdown` de `عِشْرُونَ أَلْفَ طَالِبٍ` ; `spot` « touche le nom compté » (plutôt que « le dénombré », ambigu quand un nombre est lui-même annexé) ; `order` avec le nombre en tête de phrase accepté.
  `spot` du verbe qui a perdu son nūn, du `فَاعِلٌ` et des particules d'une phrase ; `typing` « question » dont la consigne donne la réponse en français (la négation avec `لَمْ`, « pas encore » avec `لَمَّا`, le changement de pronom entre la question et la réponse) ; `build` de `رَئِيسٌ` avec le `ؤ` en lettre en trop (le pluriel `رُؤَسَاءُ` l'écrit) ; `memory` de quatre petits mots (`اللَّائِي`, `كَمَا`, `مَهْلًا`, `لَمَّا`, sans image). Quand `order` ne peut pas séparer deux étiquettes qui ne diffèrent que par leurs harakat (`لِمَ` / `لَمْ`), la phrase se pose en `typing` (dictée).

- (Tome 2, révision 2) `sort` « nominatif / accusatif / jussif » appliqué à un seul verbe (`ذَهَبَ`) à toutes les personnes (les cartes se reconnaissent à la particule `لَنْ` ou `لَمْ`) et à trois catégories écrites en arabe (`ثُبُوتُ النُّونِ` / `حَذْفُ النُّونِ` / `حَذْفُ حَرْفِ الْعِلَّةِ`, `medine-t2/r02/revue-2`) ; `sort` « pluriel régulier / pluriel brisé » (`طُلَّابٌ` / `مُدَرِّسُونَ`) et « annexion / préposition + nom » (les deux mettent le nom au génitif) ;
  `compare` « nier le passé avec `مَا` → avec `لَا … وَلَا` » (`r02/grammar-1`) ; `fill_gap` à deux trous dont les options sont le même nombre au masculin et au féminin (`أَرْبَعٌ وَعِشْرُونَ` / `أَرْبَعَةٌ وَعِشْرُونَ`) ; `typing` « question » pour les six questions du livre avec la réponse en français dans la consigne ;
  `match` `sing-plur` sur les huit pluriels réguliers de l'exercice 3 ; `build` de `جَائِزَةٌ` (le `ئ`, pas le `ي`) et de `بُرْتُقَالَةٌ` (le `ت`, pas le `ط`).

- (Tome 2, leçon 25) `sort` « quel verbe faut-il ? » (`كَانَ` / `لَيْسَ` / `مَا زَالَ`, cartes en français : « était », « n'est pas », « est encore ») et « il est encore… / il n'est pas… » (cartes arabes qu'on range à la première particule : `مَا زَالَ` et `لَا يَزَالُ` disent « encore » malgré leur négation, `لَيْسَ` nie vraiment) dans `medine-t2/l25/grammar-2` et `grammar-3` ; `sort` « `لَا يَزَالُ` ou `لَا تَزَالُ` ? » (le genre du sujet se lit au `ة`, même voyelles masquées) dans `l25/practice-3` ;
  `compare` « de “est” à “est encore” » (`زَيْدٌ طَالِبٌ` → `مَا زَالَ زَيْدٌ طَالِبًا`) dans `grammar-1`, et les deux modèles du livre (`إِبْرَاهِيمُ نَائِمٌ` → `لَا يَزَالُ إِبْرَاهِيمُ نَائِمًا`) ; `breakdown` de `أَبَاكَ` (`أَبَا` + `كَ`) dans `practice-5` ; `spot` du nom et du prédicat de `مَا زَالَ`, et des deux mots d'un prédicat « nom + adjectif » (`رَجُلًا غَنِيًّا`) ;
  `question` à choix français pour poser le piège de la négation (`مَا زَالَ` ≠ « n'est pas ») ; `typing` « question » dont l'énoncé est la phrase à transformer (`هِشَامٌ عَزَبٌ.` → `لَا يَزَالُ هِشَامٌ عَزَبًا.`), en acceptant `مَا زَالَ` ; `order` à une seule suite quand les deux réponses justes n'emploient pas les mêmes étiquettes (le validateur l'exige) ; `memory` de quatre métiers (`شُرْطِيٌّ`, `سَفِيرٌ`, `عَمِيدٌ`, `مُتَقَاعِدٌ`, sans image) ; `build` de `مُتَقَاعِدٌ` (le `ق`, pas le `ف`), `ثَانَوِيٌّ` (le `ث`, pas le `ت`), `لِسَانٌ` (le `س`, pas le `ص`) et `سَفِيرٌ`. Dans un `sort` de formes d'un même verbe, on évite de mettre côte à côte `أَلَّفَ` et `أَلِّفْ` (identiques sans harakat).

- (Tome 2, leçon 26) `sort` « où est la lettre défectueuse ? » (au début / au milieu / à la fin, avec les noms des familles `الْمِثَالُ` / `الْأَجْوَفُ` / `النَّاقِصُ` en étiquettes : les cartes sont des verbes au passé, qu'on range à la place de la lettre, même voyelles masquées), « passé / présent / impératif » avec un même verbe (`وَقَفَ` / `يَقِفُ` / `قِفْ`) et « à qui parle-t-on ? » (`ضَعْ` / `ضَعِي` / `ضَعُوا`) dans `medine-t2/l26/grammar-1`, `grammar-2`, `grammar-3` ; `spot` « touche le verbe dont la racine commence par `و` » dans une phrase où un `وَ` veut dire « et » (`وَصَلَ زَيْدٌ وَجَلَسَ` : le piège est le but de l'écran) ;
  `compare` « le `و` tombe » (`وَجَدَ` → `يَجِدُ`) et « du jussif à l'impératif » (`لَمْ تَجِدْ` → `جِدْ`, sans hamza de liaison) ; `breakdown` de `يَجِدُ` (`يَ` + `جِدُ`) et de `كُلَيْبٌ` (damma, fatha + `ي`, terminaison) ; tableaux de référence (les huit personnes de `وَجَدَ`, quatre formes des verbes en `و`, `يَجِبُ عَلَيْ…` à cinq personnes, `هَا` + pronom + `ذَا` à cinq personnes) ;
  `sort` « mot de base / comparatif » (`شَدِيدٌ` / `أَشَدُّ`) et « plus… que / le plus… de » (la présence de `مِنْ` ou d'un nom pluriel défini livre la réponse) ; `fill_gap` dont les options sont trois pronoms (`هُوَ` / `هِيَ` / `أَنَا` dans `هَا … ذَا`) et `fill_gap` à deux trous (`يَجِبُ {0} أَنْ {1}` : le pronom après `عَلَى` et le verbe doivent s'accorder) ; `sort` à cartes `item` (une chose masculine ou féminine : `هَا هُوَ ذَا` / `هَا هِيَ ذِي`) ;
  `typing` « question » dont l'énoncé est le verbe ou la forme de départ (`وَقَفَ` → `يَقِفُ`, `تَزِنُ` → `زِنْ`, `رَجُلٌ` → `رُجَيْلٌ`) avec la consigne en français ; `typing` « question » dont l'énoncé est la phrase à refaire (`تَكْتُبُ الْوَاجِبَاتِ…` → `يَجِبُ عَلَيْكَ أَنْ…`, en précisant « tu » homme / femme quand le verbe seul est ambigu) ; `build` de `مَحْفَظَةٌ` (le `ظ`, pas le `ط`) et de `وَلَجَ` (le `ج`, pas le `ح`) ; `memory` des six verbes en `و`. Un impératif qui précède `الْ` change sa voyelle finale (`ضَعِ الْكِتَابَ`) : on évite ce cas dans les exercices.

- (Tome 2, leçon 27) `sort` « dans quel groupe est ce verbe ? » (le groupe du verbe creux se lit sur son présent : `◌ُو` / `◌ِي` / `◌َا`, cartes reconnaissables même voyelles masquées), « l'alif reste ou tombe ? » (`قَالَتْ` / `قُلْتُ`), « la voyelle longue reste ou tombe ? » (`يَقُولُونَ` / `يَقُلْنَ`, `لَمْ يَقُلْ` / `لَمْ يَقُولُوا`), « à qui parle-t-on ? » (`قُلْ` / `قُولِي` / `قُولُوا`), « quelle voyelle sur la 1ʳᵉ lettre ? » (cartes : le *présent* du verbe, dont la lettre livre la réponse, pas la forme dont on cherche la voyelle) et « de quel verbe s'agit-il ? » (`كُنْتُ` / `قُمْتُمْ` / `زُرْنَا`, reconnaissables à leurs lettres) ;
  `compare` « le même verbe, avec la voyelle longue qui tombe » (`يَقُولُ` → `لَمْ يَقُلْ`, `يَقُلْنَ`) et « qui reste » (`يَقُولُ` → `لَنْ يَقُولَ`) ; `breakdown` de `قُلْتُمْ` (`قُلْ` + `تُمْ`) ; tableaux de conjugaison à trois verbes en colonnes (douze personnes) ;
  `fill_gap` dont les options sont trois personnes du même verbe (`قُلْتُمْ` / `قَالُوا` / `قُلْنَ`) ou une négation et une interdiction (`لَا تَقُلْ` / `لَا تَقُولُ` / `لَا تَقُولِي`) : elles diffèrent toujours par une lettre ; `typing` « question » dont l'énoncé est le présent (`يَخَافُ`) et la forme demandée (« je » au passé, l'ordre à un homme) donnée en français dans la consigne ; voyelle de la 1ʳᵉ lettre (damma / kasra / fatha) posée en `question` **en français**, car des choix arabes qui ne diffèrent que par la voyelle sont interdits.

- (Tome 2, leçon 29) `sort` « la shadda reste ou se défait ? » (cartes dont la catégorie se lit à la fin du verbe : `حَجَّتْ` / `حَجَجْتُ`, `تَعُدُّونَ` / `يَعْدُدْنَ`, même voyelles masquées), « verbe doublé ou non ? » (le piège est `صَلَّى` / `سَلَّمَ`, dont la shadda marque la forme du verbe), « `لَمْ` ou `لَنْ` ? » (cartes en français), « `قَطُّ` ou `أَبَدًا` ? » (cartes en français), « constat ou ordre ? » et « à qui parle-t-on ? » (`عُدَّ` / `عُدِّي` / `عُدُّوا` / `اُعْدُدْنَ`) ;
  `compare` « forme d'origine → forme réelle » (`حَجَجَ` → `حَجَّ`), « il → elles » (`يَعُدُّ` → `يَعْدُدْنَ`) et « les deux façons après `لَمْ` » (`يَحُجُّ` → `لَمْ يَحُجَّ` / `لَمْ يَحْجُجْ`) ; `breakdown` de `حَجَجْتُ` (`حَجَجْ` + `تُ`) et de `يَعْدُدْنَ` ; `spot` avec des pièges à shadda (`أَنَّ`, `كُلَّ`, `كُلُّهُمْ` ne sont pas des verbes) ;
  `fill_gap` à **deux réponses justes** (`يَحُجَّ` et `يَحْجُجْ`, `عُدَّ` et `اُعْدُدْ`) dont la troisième option diffère par les lettres ; `typing` « question » qui accepte les deux formes (fatha ou shadda défaite, avec ou sans `لَا،`) ; `build` de `حَجَّ` avec la lettre en trop `ج` (une seule lettre s'écrit) et de `بَالُوعَةٌ` (le `ة`, pas le `ه`). Des options comme `يَحُجُّ` / `يَحُجَّ` ne diffèrent que par les harakat : on les évite en `fill_gap` et on pose la voyelle en `compare` ou en dictée.

- (Tome 2, leçon 31) `sort` « où est la hamza dans la racine ? » (début / milieu / fin : les cartes se reconnaissent à la place du `أ`, même voyelles masquées), « à l'impératif, la hamza disparaît ou reste ? » (`كُلْ` / `اِقْرَأْ`), « je / nous / il » (`آكُلُ` / `نَأْكُلُ` / `يَأْكُلُ`) et « que devient le verbe après `لَمْ` ? » (seul un sukūn s'ajoute / une lettre tombe : cartes `لَمْ يَكْتُبْ` / `لَمْ يَقُلْ`) ;
  `compare` « forme de départ → forme réelle » (`أَأْكُلُ` → `آكُلُ`) et « nom de pays → adjectif » (`الْيَابَانُ` → `يَابَانِيٌّ`) ; `spot` « touche le verbe à hamza » et « touche l'adjectif / le nom qualifié » ; les trois tableaux du grand tableau du professeur (cinq colonnes : passé, présent, après `لَنْ`, après `لَمْ`, impératif) ;
  `fill_gap` à deux trous dont les options ne diffèrent que par l'accord (`طَعَامًا جَيِّدًا` / `قَهْوَةً جَيِّدَةً`, `أَخَوَانِ كَبِيرَانِ` / `أُخْتَانِ صَغِيرَتَانِ`) ; `build` de `سَأَلَ` avec `ئ` en trop (le siège de la hamza) et de `وَقَى` (le `ى`, pas le `ي`). Quand une phrase reprise plus loin révélerait la réponse (`تِلْكَ السَّيَّارَةُ الْجَدِيدَةُ`), on pose l'exercice **avant** l'écran de vrai / faux qui la cite.

- (Tome 3, leçon 1) `compare` du même nom aux trois cas (`الْمُدَرِّسُ` → `الْمُدَرِّسَ` → `الْمُدَرِّسِ` : « qui fait changer la fin ? ») et du nom manqūṣ défini → indéfini (`جَاءَ الْقَاضِي` → `جَاءَ قَاضٍ`) ; tableaux de référence (les sept catégories de noms invariables, les marques de chaque sorte de nom aux trois cas, les analyses du professeur) ;
  `sort` « variable / invariable » (exceptions comprises : `هٰذَانِ`, `اللَّذَانِ`), « marque de base / secondaire », « nominatif / accusatif / génitif » appliqué à des phrases ou à des rôles décrits en français (`le prédicat de {ar|كَانَ}`), « maqṣūr / manqūṣ / annexé à « mon » » et « prononcé / sous-entendu / local » (les cartes sont des phrases dont le cas se lit sur le verbe ou la préposition, même voyelles masquées) ;
  `question` à choix **arabes** (`مَفْعُولٌ بِهِ مَنْصُوبٌ وَعَلَامَةُ نَصْبِهِ الْيَاءُ`) pour faire lire une analyse, `fill_gap` dont les options sont des morceaux d'analyse (`فَتْحَةٌ مُقَدَّرَةٌ` / `فَتْحَةٌ ظَاهِرَةٌ`) ; `order` d'une analyse (`نَحْنُ ضَمِيرٌ مُنْفَصِلٌ مَبْنِيٌّ عَلَى الضَّمِّ`) ; `build` de `ظَاهِرٌ` (le `ظ`, pas le `ط`) et de `فِئَةٌ` (le `ئ`).

- (Tome 3, leçon 3) `sort` « actif / passif » en **cartes françaises** (le passif ne se lit que sur les harakat : des cartes arabes deviendraient ambiguës voyelles masquées), « pronom caché / pronom écrit » (cartes `سُئِلَ` / `سُئِلُوا`, dont la catégorie se lit à la fin du verbe) et « verbe masculin / féminin » (`فُتِحَ الْبَابُ` / `فُتِحَتِ الْمَكْتَبَةُ`) ; `compare` « actif → passif » (`كَتَبَ زَيْدٌ الدَّرْسَ` → `كُتِبَ الدَّرْسُ`) et « le pronom de l'objet devient pronom du sujet » (`ضَرَبَكَ` → `ضُرِبْتَ`) ; `spot` « touche le substitut du sujet » avec la traduction française affichée (elle lève l'ambiguïté du verbe sans voyelles) ;
  `question` à choix arabes pour lire l'analyse (`نَائِبُ فَاعِلٍ مَرْفُوعٌ`) ; les voyelles du passif (damma / kasra / fatha) se posent en `question` **française**, jamais en choix arabes qui ne diffèrent que par les harakat, et se font écrire en `typing` (« avec les voyelles » : une voyelle fausse est signalée, une saisie sans voyelles passe) ; `fill_gap` dont les options diffèrent par une lettre (`سُئِلُوا` / `سُئِلَ` / `سُئِلْنَ`, `فُتِحَتِ` / `فُتِحَ` / `فُتِحُوا`) ; `typing` « question » dont l'énoncé est la phrase active à mettre au passif ; `memory` de six mois ; un `order` ne peut pas avoir d'étiquette à espace (`رَبِيعٌ الْأَوَّلُ`).

- (Tome 3, leçon 6) `sort` « nom de lieu / participe passif » (`مَكْتَبٌ` / `مَكْتُوبٌ` : les deux commencent par `مَ`, le `و` long les sépare, même voyelles masquées), « une fatha / une kasra » appliqué à des cartes **verbe + présent** (`وَضَعَ يَضَعُ`, `رَمَى يَرْمِي` : les pièges sont le verbe `مِثَالٌ` et le verbe incomplet, dont le présent ne donne pas la voyelle du nom ; la catégorie se joue sur la connaissance du verbe, jamais sur une voyelle visible seule), « verbe creux / verbe doublé » (cartes : les noms `مَقَامٌ` / `مَمَرٌّ`, reconnaissables à l'alif ou à la shadda) et « un moment / un endroit » (cartes `مَوْعِدُنَا السَّاعَةُ الثَّالِثَةُ` / `مَوْعِدُنَا فِي الْمَطْعَمِ`, où le reste de la phrase tranche) ;
  `compare` « du verbe au nom de lieu » (`كَتَبَ` → `مَكْتَبٌ`, avec en étiquette la voyelle du présent) et « le `و` tombe au présent mais revient » (`وَقَفَ` → `مَوْقِفٌ`) ; `gallery` de six noms de lieu déjà connus pour **ouvrir** la leçon (`w:maktab`, `w:matbakh`…) ;
  `question` à choix arabes « quel mot est le nom de lieu du verbe ? » avec le participe actif et le participe passif en distracteurs (`مَوْضِعٌ` / `مَوْضُوعٌ` / `وَاضِعٌ`) ; `typing` « question » dont l'énoncé est le **verbe et son présent** (`جَلَسَ يَجْلِسُ`), consigne « Écris le nom de lieu de ce verbe » ; `spot` « touche les noms de lieu » dans les phrases du texte, des versets et du hadith ; `build` de `مَسْعًى` (le `ى`, pas le `ي`) ; `memory` de cinq lieux du pèlerinage (sans image).

- (Tome 3, leçon 8) `sort` « indéfini / défini » avec des cartes arabes dont la catégorie ne se lit pas sur le tanwin (`مُحَمَّدٌ` porte un tanwin et est défini ; `كِتَابُ طَالِبٍ` n'a pas de tanwin sur le premier mot et reste indéfini), `sort` « annexion indéfinie / définie » (le second terme décide), « annexion / nom + adjectif » (`قَلَمُ حِبْرٍ` / `قَلَمٌ جَافٌّ`, la catégorie se joue sur le sens du second mot) et à trois catégories « que devient le nom appelé ? » (`يَا وَلَدُ` devient défini / `يَا رَجُلًا` reste indéfini / `يَا خَالِدُ` l'était déjà : la damma ou le tanwin à la fatha livre la réponse) ; `sort` des sept sortes de noms définis découpées en deux séries de trois (les sept dépassent le maximum de trois catégories) ;
  `compare` « un indéfini → annexé à un défini » (`كِتَابٌ` → `كِتَابُ زَيْدٍ` / `قَلَمُهُ`) et « un indéfini → appelé » (`وَلَدٌ` → `يَا وَلَدُ`) ; `breakdown` de `كِتَابُ طَالِبٍ` ; `spot` « touche les noms définis » dans une phrase qui mêle un annexé à un indéfini et un annexé à un défini ; `question` à choix **arabes** pour répondre aux questions du livre sur le texte (la réponse est une phrase complète), puis `order` / `typing` « question » pour les produire ; `typing` « question » dont l'énoncé est le nom de départ (`رَسُولٌ` → `الرَّسُولُ`, `سَيَّارَةٌ` → `سَيَّارَةُ زَيْدٍ`) ; deux verbes presque identiques sans harakat (`سَلِمَ` / `سَلَّمَ`) ne sont jamais deux choix ni deux catégories d'un même exercice ; le hadith est repris en blocs `example` d'une astuce, et seuls des mots sans ambiguïté de classement sont demandés.

- (Tome 3, leçon 10) `sort` « l'action a commencé / a failli avoir lieu » (`شَرَعَ` / `طَفِقَ` / `جَعَلَ` / `أَخَذَ` contre `كَادَ` : les cartes se reconnaissent au verbe, même voyelles masquées), « phrase nominale / phrase verbale » où une particule devant ne change rien (`هَلْ زَيْدٌ…` / `لَمْ يَحْضُرِ…` / `وَكَانَ…`), « verbe complet / incomplet » et à trois catégories (« nominale / verbe complet / verbe incomplet », « nom explicite / `أَنْ` + verbe / `إِنَّ` ou `كَأَنَّ` ») ;
  `compare` « du présent au commencement » (`زَيْدٌ يَكْتُبُ` → `شَرَعَ زَيْدٌ يَكْتُبُ`, `هُمْ يَتَحَرَّكُونَ` → `طَفِقُوا يَتَحَرَّكُونَ` : le pronom devient la fin du verbe) et « `أَنْ` + verbe → nom d'action » (`أَنْ تَصُومُوا` → `صِيَامُكُمْ`) ; `spot` « touche le mot qui décide si la phrase est nominale ou verbale » (une particule `هَلْ` avant le nom ou le verbe) ;
  `question` à choix **arabes** pour faire lire l'analyse du professeur (`اِسْمُ شَرَعَ مَرْفُوعٌ`, `جُمْلَةٌ فِعْلِيَّةٌ فِي مَحَلِّ نَصْبٍ خَبَرُ شَرَعَ`) ; `fill_gap` dont les options sont le prédicat au présent, au passé et un nom (`يَكْتُبُ` / `كَتَبَ` / `كَاتِبٌ` : seul le présent convient après un verbe de commencement) ; `order` qui accepte les deux ordres standards (verbe d'abord ou nom d'abord) avec les mêmes étiquettes ; `typing` « question » dont la consigne donne le français et le verbe imposé (`Écris la phrase avec {ar|طَفِقَ}`) ; `build` de `عَبِثَ` (le `ث`, pas le `ت`), de `فَوْضَى` (le `ى`, pas le `ي`) et de `سَئِمَ` (le `ئ`, pas le `أ`).

### Entraîner une voyelle finale (kasra, fatha…)

Le validateur refuse deux choix qui ne diffèrent que par les harakat (`الْبَيْتِ` / `الْبَيْتُ`), et le
réglage « masquer les harakat » les rendrait identiques. Pour faire travailler une terminaison :
- montrer la transformation avec `compare` (dans une astuce, où les harakat ne sont jamais masqués) ;
- poser la question en français avec `question` (« une kasra / une damma / une fatha ») ;
- faire repérer avec `spot` (« touche le nom qui suit la préposition ») ;
- ranger avec `sort` en choisissant des cartes dont la catégorie se déduit du reste du texte (la
  présence d'une préposition) : l'exercice reste juste même avec les harakat masquées ;
- faire écrire en dictée avec `typing` (la correction tolère les harakat absentes, et signale celles
  qui sont fausses).

---

## 3 bis. Immersion progressive en arabe (tome 3 et suivants)

Le tome 3 est le niveau « B1 » du parcours : la classe commence à se faire **en arabe**. Plan complet, volumes et paliers :
`docs/plan-immersion-arabe-t3.md`. Principes à respecter pour tout contenu écrit à partir de maintenant :

- **Arabe pour ce qui est connu, français pour ce qui est nouveau** : une règle nouvelle s'explique en français la première fois ;
  les consignes et les questions passent en arabe quand leurs mots sont connus.
- **Lexique fermé** : une consigne arabe n'emploie que les verbes d'ordre de « Les mots de la classe » (`medine-t3/l01`, activités
  `classe-1` et `classe-2`), les termes de grammaire déjà enseignés et le vocabulaire déjà vu. Jamais de phrase arabe libre dans une consigne.
- **Toujours un chemin de retour** : bouton « FR » sur chaque consigne arabe, et réglage « Toujours en français ». Une consigne qui porte
  une information (un sens entre « », un indice, la réponse à traduire) garde son français : l'exercice repose dessus.
- **Palier du chapitre** : champ `immersion` de `chapter.json` (0 à 4). Palier 1 : consigne arabe puis français. Paliers 2 à 4 :
  arabe + bouton « FR », et le contenu met peu à peu en arabe les consignes écrites à la main, les questions sur les textes, les résumés
  de fin d'astuce et les titres de sections. Les paliers se règlent chapitre par chapitre, sans toucher au code.
- **Arabe de la classe** : impératif au masculin singulier, comme dans les livres du professeur ; harakat complètes ; vérifié comme
  tout le reste (règle n° 1).

## 3 ter. L'ordre des leçons dans un chapitre : alterner (16 décembre)

Règle de l'utilisateur : dans un chapitre, **jamais trois leçons de la même sorte à la suite** (Vocabulaire, Grammaire,
Exercices, Dialogue ; les révisions ne comptent pas) et **jamais deux dialogues à la suite**, comme dans Busuu ; si
c'est vraiment impossible sans placer une leçon avant ce dont elle a besoin, on le garde, mais on l'évite au mieux, avec
logique. Règle absolue : **aucune leçon n'exige une règle ou un mot enseigné plus loin dans le chapitre**.

- Sortes : `grammar` enseigne une règle ; `practice` (« Exercices ») fait pratiquer sans règle nouvelle (les exercices
  du livre) ; chaque exercice vient de préférence juste après sa règle.
- Outil : `python3 tools/ordre_lecons.py` (bilan), `… medine-t2 l27` (détail et leçons placées devant une règle,
  à faire relire), `--ecrire` (écrit l'ordre dans `chapter.json`). Ses garanties sont décrites en tête du fichier ;
  les cas relevés en relecture sont dans `tools/ordre_contraintes.json` (« A reste avant B »). Cours bonus : une leçon
  d'exercices ne passe jamais devant une règle (elle en fait la synthèse).
- Bilan au 16 décembre (Tomes de Médine) : 827 suites fautives → 206, chaque déplacement devant une règle relu par
  des relecteurs indépendants (trois tours) ; ce qui reste vient de chapitres où les exercices du livre sont bien plus
  nombreux que le reste (tome 2, chapitre 27 : 17 leçons d'exercices) ou de dialogues qui se suivent dans le livre.
- Pour un nouveau chapitre : écrire les leçons, puis lancer l'outil et faire relire ses déplacements.

## 4. Étendre la palette (quand rien ne convient)

On crée un nouveau type **seulement** si un vrai besoin pédagogique revient (au moins deux leçons) et
qu'aucun outil existant, même combiné, ne le couvre. Sinon, on utilise la palette.

Liste de contrôle, dans l'ordre :
1. **Modèle** : `core/.../content/Model.kt`. Pour un nouvel écran, une `data class` `@SerialName` qui implémente `Exercise` ou `Screen` ; pour une nouvelle façon de présenter, un nouveau `Block`.
2. **Validateur** : `Validator.kt`, avec des règles strictes (bornes, éléments déjà présentés, réponses uniques). Ajouter le nom dans `typeName`.
3. **Audio** : ajouter chaque texte arabe qui se lit dans `Audio.needs`.
4. **Moteur** : `engine/Exercises.kt` (`PreparedX` et sa correction, préparation dans `ExerciseFactory`).
5. **Tests** :
   - un test dans `EngineTest` ;
   - le type dans « tout le cours se joue » ;
   - des mutations dans `ValidatorTest`.
6. **App** :
   - `PlayerViewModel` : état remis à zéro dans `showCurrent`, `prepare`, `canCheck`, `check` ou un geste `tapX` ;
   - un composable qui respecte le cadre de la partie 1 (fichier `ui/activity/Games.kt` pour un jeu) ;
   - l'aiguillage dans `ActivityScreen.ScreenBody` ;
   - le bouton « Vérifier » dans `BottomArea` ;
   - les chaînes dans `strings.xml`.
7. **Aperçu** : `tools/preview_content.py`.
8. **Docs** :
   - `docs/content-format.md` : le format, et ce que vérifie le validateur ;
   - ce guide : la palette.
9. Utiliser le nouveau type dans une leçon. Faire relire le contenu, vérifier que la CI passe, puis publier.

L'app ne se compile pas localement (voir `CLAUDE.md`) : relire le code Compose avec soin et
vérifier la CI après le push.
