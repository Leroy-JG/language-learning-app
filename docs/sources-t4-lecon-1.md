# Tome de Médine 4, leçon 1 (`medine-t4.l01`)

**Chapitre 1** du **Tome 4** (niveau `medine-t4`, nouveau) : **`الْفِعْلُ اللَّازِمُ وَالْمُتَعَدِّي`**, « le verbe intransitif et transitif », précédé d'un rappel de l'analyse des mots (`الْإِعْرَابُ وَالْبِنَاءُ`).

Le niveau `medine-t4` est créé ici : `app/src/main/assets/content/ar/medine-t4/level.json` (titre « Tome de Médine 4 », un seul chapitre `l01`), ajouté à `levels` dans `course.json`. Aucune modification de `core/` ni de l'app : le menu des tomes de l'écran d'accueil lit la liste des niveaux (son design est repris à part par l'utilisateur). Chapitre généré avec `tools/generateur_contenu.py` (scripts hors du dépôt : `LURATA_NIVEAU=medine-t4 LURATA_CHAPITRE=01`). Icônes déjà dans l'app (`puzzle`, `pointing`, `question`, `star`, `books`, `school`, `doctor`).

## Support

Deux PDF de diapositives (« Livre de Médine, Tome 4 », leçon 1) :

- **1a** (36 pages) : un rappel de l'analyse des mots : les trois sortes de mots (nom, verbe, particule), variable et invariable (`الْمُعْرَبُ` / `الْمَبْنِيُّ`) et les quatre fins de l'invariable, les sept catégories de noms invariables, les verbes et particules invariables, les quatre cas (`الرَّفْعُ`, `النَّصْبُ`, `الْجَرُّ`, `الْجَزْمُ`) et à qui ils s'appliquent, les marques de base et les marques secondaires de chaque cas avec leurs exemples, les cinq noms (`الْأَسْمَاءُ الْخَمْسَةُ`) avec leurs conditions, leur tableau et ce qui arrive quand les conditions manquent, les trois sortes d'`إِعْرَابٌ` (apparent, sous-entendu, local) ;
- **1b** (30 pages) : `الْفِعْلُ اللَّازِمُ` (définition, trois sortes), `تَعْدِيَةُ الْفِعْلِ اللَّازِمِ` (par une préposition, par la hamza `أَفْعَلَ` et le doublement `فَعَّلَ`), `الْفِعْلُ الْمُتَعَدِّي` (un, deux ou trois compléments), le texte du livre « Après la prière de l'après-midi » (pages 13 et 14), les exercices du livre (pages 15 à 21), `أُسْلُوبُ التَّحْذِيرِ وَالْإِغْرَاءِ` (avec dix exemples), `أَمْسَى` (diapositive et exercice) et le vocabulaire (deux tableaux).

## Plan du chapitre

| Partie | Activités |
|---|---|
| Un rappel : variable ou invariable | `revue-1` (variable ou invariable, les quatre fins), `revue-2` (les quatre cas, marques de base et secondaires), `revue-3` (apparent, sous-entendu, local) |
| Les cinq noms | `grammar-1` (les trois conditions, quand elles manquent, `ذُو` relatif) |
| Le verbe et son complément | `grammar-2` (un, deux ou trois compléments, le test du pronom `ه`), `grammar-3` (trois sortes d'intransitifs, `الْمُطَاوَعَةُ`), `grammar-4` (la préposition, `مَفْعُولٌ بِهِ غَيْرُ صَرِيحٍ`), `grammar-5` (la hamza et le doublement), `grammar-6` (`فَعَّلَ` pour « beaucoup », six versets) |
| Mettre en garde | `grammar-7` (`التَّحْذِيرُ`, `إِيَّاكَ` et ses quatre formes) |
| Le verbe `أَمْسَى` | `grammar-8` |
| Des mots nouveaux | `vocab-1` à `vocab-7` |
| Le texte du livre | `dialogue-1` |
| Les exercices du livre | `practice-1` (les quatre questions), `practice-2` (intransitif ou transitif ?), `practice-3` (le verbe et sa préposition), `practice-4` (la hamza, ex. 1), `practice-5` (le doublement, ex. 2), `practice-6` (comment le verbe est-il devenu transitif ?, ex. 3), `practice-7` (les mises en garde), `practice-8` (`أَمْسَى`) |
| Bilan | `quiz` (16 écrans) |

Outils de la palette : `sort` (variable / invariable, de base / secondaire, une lettre / une marque de base, qualité / résultat d'une action, une préposition par verbe), `spot` (le verbe qui a reçu la hamza, le nom dont on se garde, le prédicat de `أَمْسَى`), `compare` (la transformation intransitif → transitif, l'ancien sujet devenu complément), `fill_gap` (la préposition, `إِيَّاكِ` / `إِيَّاكُمْ` / `إِيَّاكُنَّ`), `order` (la phrase avec hamza), `build` (`بَاهِرٌ`, `دُوَارٌ`, `طَرَفٌ`), `typing`, `question` à choix arabes pour comprendre le texte, `gallery` (rappel des verbes et des maux).

## Éléments nouveaux (43)

- **Termes de grammaire** (8) : `التَّعْدِيَةُ`, `مَفْعُولٌ بِهِ غَيْرُ صَرِيحٍ`, `هَمْزَةُ التَّعْدِيَةِ`, `الْمُطَاوَعَةُ`, `التَّكْثِيرُ`, `الْمُبَالَغَةُ`, `التَّحْذِيرُ`, `إِيَّاكَ` (et la phrase `إِيَّاكَ وَالظَّنَّ !`).
- **Verbes** (12) : `أَمْسَى`, `أَحْضَرَ`, `أَدْخَلَ`, `أَخْرَجَ`, `أَدْرَى`, `أَرَى` (« montrer », id `w:ara-show`), `فَرَّحَ`, `فَهَّمَ`, `جَوَّلَ`, `اِتَّصَفَ`, `بَلَغَ`, `يَجِبُ`.
- **Noms et adjectifs** (23) : `نَجَاحٌ`, `الِامْتِحَانُ النِّصْفِيُّ`, `بَاهِرٌ`, `رَائِعٌ`, `قَبِيحٌ`, `سُعَالٌ` (id `w:sual-toux`, car `w:suaal` est `سُؤَالٌ`, « une question »), `دُوَارٌ`, `دَوْخَةٌ`, `إِثْمٌ`, `سَيِّئَةٌ`, `حَسَنَةٌ`, `أَكْذَبُ`, `أَصْدَقُ`, `مَذَاقٌ`, `حُلْوٌ`, `طَرَفٌ`, `شِعْرٌ`, `الْمَعْرُوفُ`, `نُطْقٌ`, `حَشَرَةٌ`, `سَامٌّ`, `مُعْتَدِلٌ`.
- Déjà enseignés et réutilisés sans nouvelle carte : tout le vocabulaire de `1a`, `الْفِعْلُ اللَّازِمُ` / `الْفِعْلُ الْمُتَعَدِّي` / `الْمَفْعُولُ بِهِ` (tome 2, chapitre 5), `صُدَاعٌ` (`w:suda`), `هَنَّأَ`, `ظَنَّ`, `صَارَ`, `أَصْبَحَ`, `بَلَدٌ` (pluriel `بِلَادٌ`), `الْمَشْرِقُ` / `الْمَغْرِبُ` (pluriels `مَشَارِقُ` / `مَغَارِبُ`), `سَبُّورَةٌ`, `ذَنْبٌ`, `مَعْصِيَةٌ`, `طَاعَةٌ`, `مُظْلِمٌ`.

## Écarts avec le PDF et choix faits

- **`1a` est un rappel.** Presque tout y a été enseigné au tome 3 (cours 1) : il est repris en trois activités `review` sans carte (`revue-1` à `revue-3`). Les exemples du professeur sont gardés ; quelques phrases sont de notre choix (`الْمُسْلِمُونَ لَمْ يَكْتُبُوا` au lieu de `لَمْ يُشْرِكُوا`, pour ne pas ajouter un mot ; `جَاءَ هٰذَا إِلَى الْمَدِينَةِ`).
- **Les cinq noms.** Le tome 3 n'avait donné que la condition de l'annexion. Le tome 4 donne les trois conditions générales (singulier, annexé à autre chose que le `ي` de « mon », ni diminutif) et deux conditions propres à un nom (`ذُو` « possesseur de », `فُو` sans `م`), puis les cas où elles manquent : `آبَاؤُكَ`, `إِخْوَتُكَ`, `أَخِي`, `أَبِي`, `أُخَيُّ زَيْدٍ`, `فَمُ زَيْدٍ`. `أُبَيُّ زَيْدٍ` est omis (aussi un prénom). Le dernier exemple (`زَيْدٌ ذُو يَكْتُبُ`) est le `ذُو` relatif du parler de Ṭayyiʾ, qui « ne change en général pas » : le professeur écrit « sauf `ذُو` ».
- **Les trois sortes d'intransitifs.** Reprises telles quelles (modèle `فَعُلَ`, modèle `فَعِلَ` pour une qualité, un état ou une nature, verbes de résultat). `نَهِمَ` est cité dans un tableau (jamais en exercice). Le français donne « Zayd est glouton ».
- **Les exemples en deux phrases** (livre, pages 17 et 18) : repris avec leur traduction. `الْمُمَرِّضُونَ`, `سَيَّارَةُ الْإِسْعَافِ`, `رُكَّابٌ` ne sont que dans un tableau, jamais en exercice. Le livre (b) 2 : `نَوَّمَ الدَّوَاءُ الْمَرِيضَ`.
- **`أَذْهَبَ`, `رَحَّلَ`** (diapositive de `1b`, page 9) : repris dans le tableau avec leur sens.
- **Le texte du livre** (pages 13 et 14) est peu vocalisé : c'est nous qui l'avons vocalisé. Points tranchés : `كَيْفَ أَمْسَيْتُمْ` traduit « comment allez-vous en cette fin de journée » ; `٩٧٪` écrit en lettres (`سَبْعَةً وَتِسْعِينَ بِالْمِائَةِ`, le signe `٪` est interdit par le validateur) ; les guillemets `«…»` du livre autour de `مذاقه` sont retirés (interdits dans le texte arabe) ; les parenthèses autour des lettres `ث`, `ذ`, `ظ` sont retirées (les noms des lettres sont écrits en toutes lettres : `الثَّاءُ وَالذَّالُ وَالظَّاءُ`) ; `يُرِيَ` (`أَنْ يُرِيَ الْمُدِيرَ`) : la question 4 du livre. Le vers de ʿAmr se termine par `فَجَمِيلُ`, avec une damma sans tanwin : licence de la poésie (rime), dite dans une note.
- **`إِيَّاكِ`** : le livre écrit `إِيَّاكَ وَالْكَسَلَ يَا زَيْنَبُ` ; Zaynab est une femme, l'app écrit `إِيَّاكِ` et le dit dans `practice-7`. Le livre écrit aussi `يَا عَلِيّ` : l'app lit `يَا عَلِيُّ`.
- **Les hadiths** (`إِيَّاكُمْ وَالْحَسَدَ…`, `إِيَّاكُمْ وَالْجُلُوسَ بِالطُّرُقَاتِ`) sont repris comme dans le livre. Le livre cite aussi, dans le texte, le hadith et le verset sur la conjecture (Coran 49:12).
- **Le vocabulaire.** `فَرَّحَ` (le tableau écrit `فَرِحَ`, mais le nom d'action `تَفْرِيحٌ` et le sens « réjouir » montrent `فَرَّحَ`) ; pour les contraires de `فَرَّحَ`, le professeur donne `حَزَنَ` et `حَزَّنَ` : seul `حَزَّنَ` est écrit (`حَزَنَ` se confond avec `حَزِنَ`, « être triste »). Les noms d'action de `أَرَى` et `أَدْرَى` (`إِرَاءً`, `إِدْرَاءً`) sont omis (pas assez sûrs). `غَيَّبَ`, `وَبَّخَ`, `حَسِبَ`, `أَسْعَدَ`, `جَالَ` ne sont que dans des notes (synonymes et contraires du professeur). `صُدَاعٌ` est traduit « un mal de tête » (mot déjà enseigné) ; le professeur écrit « migraine ». `دُوَارٌ` : « un vertige », `دَوْخَةٌ` : « un étourdissement ».
- **Exercices du livre.** Exercice 1 (questions) : en `question` à choix arabes ; exercice « intransitif ou transitif ? » : un `sort` de huit phrases (les numéros 7 et 10, avec `بِ`, sont écartés : classement discutable pour un débutant) ; exercice 1 (hamza) et 2 (doublement) : en phrases à compléter, à ordonner et à écrire ; exercice 3 : une question par verbe souligné, avec le sens français dans l'énoncé (voyelles masquées) ; l'exercice sur `أَمْسَى` : les trois phrases du livre, en production. Les phrases sur `فَعَّلَ` « pour beaucoup » et les six versets sont repris dans un tableau (pas d'exercice sur les versets). La diapositive de `أَمْسَى` s'arrête à trois phrases : le bas de la page est coupé.
- **Pas d'audio** : comme pour les autres chapitres, les fichiers sont générés plus tard (voir `docs/roadmap.md`).
