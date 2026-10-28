# Tome de Médine 2, semaine de révision 2, suite (`medine-t2.r04`)

**Chapitre 32** du Tome 2 (niveau `medine-t2`), placé à la fin du niveau, après le chapitre 31 (`r03`, première moitié de la semaine de révision 2). C'est la « Révision 3 » de l'utilisateur (les deux PDF suivants de la même série) ; le dossier s'appelle `r04` parce que `r03` existe déjà. Le chapitre n'a **pas** de `label` « Révision N » : il contient vingt-sept éléments nouveaux et trois textes du livre, donc il est numéroté (règle de `CLAUDE.md` : « Révision » seulement pour un chapitre de purs rappels). Aucune modification de `core/` ni de l'app : seulement du contenu (`app/src/main/assets/content/ar/medine-t2/r04/`) et la ligne `"r04"` à la fin de `medine-t2/level.json`. Aucune nouvelle icône. Chapitre généré avec `tools/generateur_contenu.py` (script hors du dépôt : `g.CH = "medine-t2.r04"` et `g.OUT` réglés après l'import ; une petite surcharge de `g.fr` transforme les `«…»` contenant de l'arabe en `{ar|…}`).

## Support

Deux PDF de diapositives (« Livre de Médine, Tome 2 », `مُرَاجَعَةٌ ٣` et `مُرَاجَعَةٌ ٤`, « الْأُسْبُوعُ الثَّانِي », 37 et 46 pages dont une page blanche, deux logos et une page de droits) :

- **PDF `مُرَاجَعَةٌ ٣`** : `إِعْرَابُ الْأَسْمَاءِ` (le plan : rafʿ, naṣb, jarr ; cinq emplois de l'accusatif), `النَّوَاسِخُ` (`أَفْعَالٌ` et `حُرُوفٌ`), `إِنَّ وَأَخَوَاتُهَا` (`إِنَّ` / `أَنَّ`, `لَعَلَّ`, `لَكِنَّ`, `كَأَنَّ`), `كَانَ وَأَخَوَاتُهَا` (`كَانَ`, `لَيْسَ`, `مَا زَالَ`), `الْمَفْعُولُ بِهِ` (nom apparent ou pronom), `الظُّرُوفُ` (`فَوْقَ`, `تَحْتَ`, `قَبْلَ`, `بَعْدَ`, `عِنْدَ`), `التَّمْيِيزُ` (après 11 à 99 et après `كَمْ`), puis **deux textes du livre** (pages de livre en images, lues au zoom, 260 dpi) : « ٤ – إبراهيم يكسر الأصنام » et « ٥ – من فعل هذا ؟ » (extraits de `قَصَصُ النَّبِيِّينَ`). **Tout le début a déjà été enseigné** (chapitres 1 à 25 et « Révision 1 » : `r01.grammar-1`, `r01.revue-6` à `revue-9`, `l25`).
- **PDF `مُرَاجَعَةٌ ٤`** : `الْعَدَدُ` en quatre familles (`الْمُضَافُ`, `الْمُرَكَّبُ`, `الْمَعْطُوفُ`, cent et mille), deux exercices du livre (n° 12 et n° 9, déjà dans `r01` et `l03`), les règles de 11 à 99, 100 à 999 et 1 000 à 9 999, « En résumé » et « Attention » (le dernier nombre cité), **le texte « ٧ – من ربي »** (pages de livre en images) et **deux tableaux de vocabulaire** (noms et expressions ; verbes à quatre formes). **Tous les nombres ont déjà été enseignés** (`l24` et `r01`).
- Le texte « ٦ » du livre n'est dans aucun des deux PDF. Les textes « ١ » à « ٣ » sont ceux de `r03` ; la suite de l'histoire (après « ٧ ») n'est pas fournie. L'utilisateur a indiqué que ce qui ne figure pas dans les PDF fournis n'existe pas dans ses supports (il n'a pas pu les redonner en entier) : ni le texte « ٦ » ni la suite ne seront ajoutés.

## Plan du chapitre

| Partie | Activités |
|---|---|
| Les noms et leurs cas | `revue-1` (les cinq accusatifs), `revue-2` (`إِنَّ` et ses sœurs : un sens chacune), `revue-3` (`كَانَ`, `لَيْسَ`, `مَا زَالَ`), `revue-4` (complément d'objet, adverbe, précision) |
| Texte 4 : Ibrāhīm brise les idoles | `vocab-1` (`سَقِيمٌ`, `حِينَئِذٍ`, `فَأْسٌ`, `عُنُقٌ`, `نَطَقَ`, `عَلَّقَ`), `dialogue-1` |
| Texte 5 : Qui a fait cela ? | `vocab-2` (`تَعَجَّبَ`, `دَهِشَ`, `تَأَسَّفَ`, `خَجِلَ`), `vocab-3` (`إِلَهٌ`, `بَلْ`, `قَدَرَ`, `تَحَرَّكَ`, `عَقَلَ`), `dialogue-2` |
| Compter | `revue-5` (un, deux, 3 à 10, cent, mille), `revue-6` (11 à 99), `revue-7` (100 à 9 999, le dernier nombre cité) |
| Texte 7 : Qui est mon Seigneur ? | `vocab-4` (`ذَاتَ لَيْلَةٍ`, `اللَّيْلُ`, `الصُّبْحُ`, `غَيْمٌ`), `dialogue-3` (première moitié), `vocab-5` (`حَيٌّ`, `بَاقٍ`, `خَلِيلٌ`, `عِبَادَةٌ`, `رَبُّ الْعَالَمِينَ`), `vocab-6` (`أَمَرَ`, `جَعَلَ`, `نَصَرَ` et le tableau des cinq verbes du professeur), `dialogue-4` (seconde moitié) |
| Bilan | `quiz` (19 écrans) |

Les rappels (`revue-*`) sont de type `review` : **aucune carte de vocabulaire, aucun point de grammaire** ne s'ajoute (aucun `present`, aucun `grammar`) et ils n'emploient que des mots déjà enseignés. Seules les six activités `vocab-*` présentent des éléments nouveaux. Les quatre dialogues ont chacun une astuce « Des petites formes à repérer » (aperçu, rien n'est exigé en exercice pour `كَانَ` + présent, `لَمَّا` + passé, `يُقَالُ`, la condition `إِنْ`).

Outils de la palette : `sort` dans presque chaque activité (le cas, le sens de la particule, passé / présent / impératif, qui parle, masculin / féminin du nom compté), `spot` (l'adverbe, le sujet de `كَأَنَّ`, les verbes à l'accusatif après `أَنْ`, le dernier nombre cité), `fill_gap` (jamais deux options qui ne diffèrent que par les harakat), `order`, `typing` (traduction et dictée), `question` à choix arabes (analyse du professeur), `compare` (`بَاقٍ` → `بَاقِيًا`), `breakdown` (`رَبُّ الْعَالَمِينَ`), `build` (`فَأْسٌ`, `غَيْمٌ`, `عُنُقٌ`), `match`.

## Éléments nouveaux (27 éléments, aucun point de grammaire nouveau)

- **Noms** (8) : `فَأْسٌ` (f, `فُؤُوسٌ`), `عُنُقٌ` (m, `أَعْنَاقٌ` ; les deux genres sont admis), `إِلَهٌ` (m, `آلِهَةٌ`), `اللَّيْلُ` (m), `الصُّبْحُ` (m), `غَيْمٌ` (m, `غُيُومٌ`, nom collectif), `خَلِيلٌ` (m, `أَخِلَّاءُ`), `عِبَادَةٌ` (f). **Adjectifs** (3) : `سَقِيمٌ`, `حَيٌّ` (« vivant », id `w:hayy-2` : même écriture que `حَيٌّ`, « un quartier », du chapitre 18 de `medine-t1`), `بَاقٍ` (`بَاقُونَ`).
- **Verbes** (12) : `نَطَقَ`, `عَلَّقَ`, `تَعَجَّبَ`, `دَهِشَ`, `تَأَسَّفَ`, `خَجِلَ`, `قَدَرَ`, `تَحَرَّكَ`, `عَقَلَ`, `أَمَرَ`, `جَعَلَ`, `نَصَرَ`. Passé et présent donnés pour tous ; impératif et nom d'action seulement pour `جَعَلَ` et `نَصَرَ` (et pour `طَلَعَ`, `غَلَبَ`, `مَنَعَ`, déjà enseignés), dans le tableau du professeur.
- **Particules et expressions** (4) : `حِينَئِذٍ`, `بَلْ` (≠ `بَلَى`), `ذَاتَ لَيْلَةٍ` (`ذَاتَ` est un adverbe de temps à l'accusatif), `رَبُّ الْعَالَمِينَ`.
- **Déjà enseignés et réemployés** (non redéfinis) : `طَلَعَ` (`w:tala-2`), `غَلَبَ`, `مَنَعَ`, `كَوْكَبٌ`, `قَمَرٌ`, `شَمْسٌ`, `صَنَمٌ`, `حِجَارَةٌ`, `وَالِدٌ` (expliqué dans `r03`), `فَتًى`, `عِيدٌ`, `طِفْلٌ`, `النَّاسُ`, `ذَكَرَ`, `بَقِيَ`, `سَكَتَ`, `أَخَذَ`, `ضَرَبَ`, `تَرَكَ`, `رَجَعَ`, `دَخَلَ`, `أَرَادَ`, `فَهِمَ`, `عَرَفَ`, `عَلِمَ`, `رَأَى`, `مَاتَ`, `غَابَ`, `هَدَى`, `دَعَا`, `نَبِيٌّ`, `رَبٌّ`, `قَوْمٌ`, `ضَعِيفٌ`, `قَوِيٌّ`, `أَكْبَرُ`…

## Écarts avec le PDF et choix faits

- **Numérotation** : chapitre 32, dossier `r04`, sans `label` (voir plus haut). Une demande de « Révision 3 » comme libellé reste possible, mais la règle du projet est de ne garder ce libellé que pour une pure révision.
- **`غَيْمٌ`** : le tableau du professeur le traduit « brume, brouillard » ; `لِسَانُ الْعَرَبِ` donne d'abord `السَّحَابُ` (les nuages) et `الْغَيْمُ` désigne le ciel couvert. L'app écrit « des nuages (le ciel couvert) » et dit en note qu'on le rapproche parfois de la brume. À confirmer avec le professeur.
- **Impératifs `اُطْلُعْ` et `اُنْصُرْ`** : le PDF écrit `اِطْلُعْ` (kasra) et `أُنْصُرْ` (hamza de coupure). La règle (la hamza de liaison prend la damma quand la lettre du milieu du présent a la damma : `يَطْلُعُ`, `يَنْصُرُ`) donne `اُطْلُعْ` et `اُنْصُرْ` ; l'app les écrit ainsi et énonce la règle. **`غَلْبًا`** (PDF) et `غَلَبًا` (chapitre 27) sont deux noms d'action admis ; la note les cite tous deux.
- **`حَيٌّ`** : le tableau du professeur donne `حَيٌّ` / `أَحْيَاءٌ` ; le mot s'écrit comme `حَيٌّ` (« un quartier », chapitre 18 du tome 1, même pluriel). Nouvel élément `w:hayy-2` ; l'élément existant n'est pas modifié ; aucun exercice ne demande l'une ou l'autre signification sans contexte (une note le dit).
- **Textes du livre** : le PDF n'est vocalisé que partiellement ; revocalisé entièrement. Écarts de forme : `يَمْشِي` → `يَمْشِيَ` (après `أَنْ`), `يَدْعُو` → `يَدْعُوَ`, `وَلٰكِنْ` (graphie du chapitre 21 pour `لٰكِنْ`), `اللَّهُ` (graphie de l'app, sans alif suscrit) ; `مَعَنَا` est tel que dans le livre.
- **Dialogue 4 (texte 7, seconde moitié)** : le livre dit deux fois la même chose sous deux formes (`لِأَنَّ اللَّهَ حَيٌّ لَا يَمُوتُ. وَبَاقٍ لَا يَغِيبُ. وَقَوِيٌّ لَا يَغْلِبُهُ شَيْءٌ.` puis `وَأَنَّ اللَّهَ بَاقٍ لَا يَغِيبُ. وَأَنَّ اللَّهَ قَوِيٌّ لَا يَغْلِبُهُ شَيْءٌ.`). L'app garde les deux séries, comme dans le livre, avec une astuce qui les explique.
- **Texte 7, répartition des voix** : le texte est découpé en deux activités (`dialogue-3` : l'astre, la lune, le soleil ; `dialogue-4` : pourquoi Allah, et la fin), car il est long (35 lignes). Le texte 7 est intitulé sans point d'interrogation dans le livre ; la traduction « Qui est mon Seigneur ? » est celle du sens.
- **`كَانَ` + présent**, **`لَمَّا` + passé** (« quand »), **`يُقَالُ`** (passif), **`إِنْ` + `كَانَ`** (condition), **`وَ` de circonstance** (`وَإِنَّهَا لَا تَضُرُّ`) : cités en aperçu dans les astuces des textes, avec leur traduction, **aucun exercice ne les exige**. Les exercices de construction se font au présent ou au passé simple.
- **Pluriel de choses** : expliqué comme dans `r03` (féminin singulier pour les idoles, `لِأَنَّهَا`, `لَا تَنْطِقُ`), avec la remarque que dans « Ne parlez-vous pas ? » Ibrāhīm s'adresse aux idoles comme à des personnes (pluriel masculin).
- **Nombres** : seuls des exemples du professeur (`ثَلَاثَةُ أَقْلَامٍ`, `ثَلَاثُ سَيَّارَاتٍ`, `مِائَةُ كِتَابٍ`, `أَلْفُ قَلَمٍ`, `ثَلَاثَةَ عَشَرَ كِتَابًا`, `ثَلَاثَ عَشْرَةَ أُخْتًا`, `ثَلَاثُمِائَةِ أَلْفٍ وَثَلَاثَةُ طُلَّابٍ`…) et des variantes bâties sur ses règles.

## Explications ajoutées (données à l'oral, absentes du PDF)

- **`بَلْ` ≠ `بَلَى`** (`vocab-3`) : rectification contre réponse à une phrase négative.
- **`لَيْلٌ` / `لَيْلَةٌ`** (`vocab-4`) : la nuit en général contre une nuit précise, qu'on peut compter.
- **`ذَاتَ لَيْلَةٍ`** : `ذَاتَ` est un adverbe de temps à l'accusatif, comme `ذَاتَ يَوْمٍ`.
- **`رَبُّ الْعَالَمِينَ`** : le pluriel `الْعَالَمِينَ` se forme comme celui des hommes, bien qu'un monde ne soit pas une personne.
- **`بَاقٍ`** : le `ي` final ne s'écrit pas au nominatif et au génitif indéfinis ; il revient à l'accusatif (`بَاقِيًا`).
- **`إِلَهٌ` ≠ `اللَّهُ`** : nom commun contre nom du Dieu unique.
- **La hamza de liaison de l'impératif** (`vocab-6`) : damma si la lettre du milieu du présent a la damma, sinon kasra.
- **`خَلِيلُ اللَّهِ`** et **la sourate al-Anʿām (versets 76 à 79)** pour l'épisode de l'astre, de la lune et du soleil.
- **`عُنُقٌ`**, **`فَأْسٌ`** : genres selon les dictionnaires.
- **`أَمَرَ`** et `الْأَمْرُ` (l'impératif) de la même racine ; **`عَقَلَ`** et `الْعَاقِلُ` (l'être doué de raison) de la même racine.

## À confirmer avec le professeur

- `غَيْمٌ` : « nuages » (l'app) ou « brume » (le PDF).
- Les impératifs `اِطْلُعْ` / `أُنْصُرْ` du PDF face à `اُطْلُعْ` / `اُنْصُرْ`.
- Le texte « ٦ » du livre (entre « ٥ » et « ٧ ») : non fourni.

## Corrections faites après la relecture

Trois relecteurs indépendants (arabe et fidélité aux PDF ; exercices ; français et pédagogie). Aucune faute d'arabe ; les six choix délibérés ci-dessus sont confirmés. Remarques vérifiées et prises en compte : « la seconde partie de onze à dix-neuf ne change jamais » (fausse : `عَشَرَ` / `عَشْرَةَ` s'accorde avec le nom, seule la fatha est invariable ; ligne « 12 » ajoutée au tableau) ; « le nom précisé » (terme inversé) et « toujours au singulier » (limité aux deux emplois vus) ; « tout pluriel de choses » → « en général » ; le `بِ` après `لَيْسَ` est facultatif ; le `ن` tombe au pluriel masculin (« ils »), pas pour tous les « personnes » ; l'ordre de lecture de 100 à 999 (l'unité vient avant la dizaine de 21 à 99) ; la note de `مَا زَالَ` (« cesser » + négation) ; cartes ambiguës (`عَقَلَ` sans « il a compris », `سَقِيمٌ` sans « malade », `جَعَلَ` sans « il a mis », `الصُّبْحُ` = « le petit matin, le point du jour ») ; féminin non réel (`الْمَكْتَبَةُ`, `الشَّمْسُ`) : l'accord masculin est toléré, donc la phrase de `لَيْسَتِ` porte sur un féminin réel (`الْمُدِيرَةُ`) et le distracteur de `وَطَلَعَتِ` est remplacé par deux verbes de sens différent ; réponses valides ajoutées (`عِنْدِي` pour `لِي`, ordres sujet-verbe, `ذٰلِكَ`, `وَلَكِنَّ`, `مَسْرُورٌ`) ; carte `عِنْدِي عِشْرُونَ كِتَابًا` (contenait un adverbe) remplacée par `لِي عِشْرُونَ كِتَابًا` ; trois `fill_gap` d'affilée dans `dialogue-4` coupés par un `spot` ; deux notes d'oral ajoutées (`رَبِّ` au génitif car il précise `اللَّهِ` ; la hamza de liaison ne se prononce pas après `وَ` / `فَ`).

Remarques non retenues : une note sur le sens de `هٰذَا رَبِّي` (argumentation d'Ibrāhīm), certitude seulement de 75 % selon le relecteur ; `نِ` de `يَنْصُرُنِي` (nūn de protection) laissé dans l'explication simplifiée du chapitre 8.
