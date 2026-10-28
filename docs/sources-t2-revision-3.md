# Tome de Médine 2, semaine de révision 2 (`medine-t2.r03`)

**Chapitre 31** du Tome 2 (niveau `medine-t2`), placé à la fin du niveau, après le chapitre 30 (cours 31, `l31`). C'est la « Révision 2 » de l'utilisateur (la semaine de révision 2 du professeur) : le dossier s'appelle `r03` parce que `r02` existe déjà (c'est le chapitre 22, issu des cours 22 et 23, qui portaient aussi le mot « révision »). Le chapitre n'a **pas** de `label` « Révision N » : il contient du vocabulaire nouveau (quatorze éléments) et un texte du livre, donc il est numéroté (règle de `CLAUDE.md` : « Révision » seulement pour un chapitre de purs rappels). Aucune modification de `core/` ni de l'app : seulement du contenu (`app/src/main/assets/content/ar/medine-t2/r03/`) et la ligne `"r03"` à la fin de `medine-t2/level.json`. Aucune nouvelle icône. Chapitre généré avec `tools/generateur_contenu.py` (script hors du dépôt : `g.CH = "medine-t2.r03"` et `g.OUT` réglés après l'import).

## Support

Deux PDF de diapositives, « Livre de Médine, Tome 2 », « مُرَاجَعَةٌ ٢ » :

- **Première semaine** (« الْأُسْبُوعُ الْأَوَّلُ », 38 pages dont une page blanche, deux logos et une page de droits) : `إِعْرَابُ الْفِعْلِ` : `الْكَلِمَةُ` (`مُعْرَبٌ` / `مَبْنِيٌّ`), `الْإِعْرَابُ` et `الْبِنَاءُ` (exemples `زَيْدٌ طَالِبٌ`, `هٰذَا طَالِبٌ`…), le plan du verbe (passé, impératif invariables ; présent variable sauf avec `نُونُ النِّسْوَةِ` et `نُونُ التَّوْكِيدِ`),
  les trois marques de base, `الْإِعْرَابُ الْفَرْعِيُّ` (les trois pronoms `ي`, `ا`, `و` ; les trois lettres finales `و`, `ي`, `ى`), `الْأَفْعَالُ الْخَمْسَةُ`, `الْفِعْلُ الْمُعْتَلُّ الْآخِرِ`, le grand schéma et le tableau du présent aux trois états, puis **deux exercices** : conjuguer `كَتَبَ`, `دَرَسَ`, `ذَهَبَ` à tous les pronoms aux trois états (page 24, avec le modèle de `كَتَبَ`),
  et conjuguer `يَدْعُو`, `يَقْضِي`, `يَنْهَى`, `يَمْشِي`, `يَتْلُو` aux trois états (page 34, avec le modèle `زَيْدٌ يَسْعَى`). **Tout cela, sauf les deux exercices, a déjà été enseigné** (chapitres 11 à 13 du tome 2, `r01.revue-1` à `revue-5`, `r02.revue-1` et `revue-2`).
- **Deuxième semaine** (« الْأُسْبُوعُ الثَّانِي », 31 pages) : `إِعْرَابُ الْفِعْلِ الْمُضَارِعِ` (base `مَرْفُوعٌ`, changement par `النَّاصِبُ` ou `الْجَازِمُ`), `النَّوَاصِبُ` (`أَنْ`, `لَامُ التَّعْلِيلِ`, `لَنْ`, avec une page d'analyse pour chacune), `الْجَوَازِمُ` (un seul verbe : `لَا النَّاهِيَةُ`, `لَمْ`, `لَمَّا` ; deux verbes : non détaillé),
  puis **le texte du livre** « مَنْ كَسَرَ الْأَصْنَامَ؟ » (trois parties : `بَائِعُ الْأَصْنَامِ`, `وَلَدُ آزَرَ`, `نَصِيحَةُ إِبْرَاهِيمَ`, extrait de `قَصَصُ النَّبِيِّينَ`, pages de livre en images : lues au zoom, 200 dpi). **Les particules ont déjà été enseignées** (`l15`, `l17`, `l19`, `l21`) ; seul le texte est nouveau, avec son vocabulaire. Pas d'exercice du livre dans cette semaine.

## Plan du chapitre

| Partie | Activités |
|---|---|
| Le présent : variable ou invariable | `revue-1` (`مُعْرَبٌ` / `مَبْنِيٌّ`, passé, impératif, présent, `نُونُ النِّسْوَةِ`), `revue-2` (les trois états et le grand schéma de la marque) |
| Les cinq verbes et les verbes à finale défectueuse | `revue-3` (où est le pronom sujet ; `ثُبُوتُ النُّونِ` / `حَذْفُ النُّونِ`), `revue-4` (`و` / `ي` / `ى`, ce qu'on voit et ce qu'on ne voit pas) |
| Conjuguer aux trois états | `practice-1` (exercice 1 : `كَتَبَ`, `دَرَسَ`, `ذَهَبَ`), `practice-2` (exercice 2 : cinq verbes à finale défectueuse) |
| Les particules qui agissent sur le présent | `revue-5` (`أَنْ`, `لِ` du but, `لَنْ`), `revue-6` (`لَا` de l'interdiction, `لَمْ`, `لَمَّا`) |
| Des mots nouveaux | `vocab-1` (`بَائِعٌ`, `آزَرُ`, `مَشْهُورٌ`, `رَشِيدٌ`), `vocab-2` (`فَأْرٌ`, `شَرَابٌ`, `نَصِيحَةٌ`, `نَفْسٌ`, `لِأَيِّ شَيْءٍ`), `vocab-3` (`غَضِبَ`, `ضَرَّ`, `نَفَعَ`, `تَكَلَّمَ`, `نَصَحَ`) |
| Le texte du livre | `dialogue-1`, `dialogue-2`, `dialogue-3` (les trois parties de « Qui a brisé les idoles ? »), chacune avec une astuce « Des petites formes à repérer » et ses exercices |
| Les petits mots du texte | `revue-7` (`لِ` devant un nom ou un verbe, `أَنَّ` / `أَنْ`, `لَا` qui nie ou qui interdit) |
| Bilan | `quiz` (19 écrans) |

Les activités de rappel (`revue-*`, `practice-*`) sont de type `review` : **aucune carte de vocabulaire, aucun point de grammaire** ne s'ajoute (aucun `present`, aucun `grammar`) et elles n'emploient que des mots déjà enseignés. Seules les trois activités `vocab-*` présentent des éléments nouveaux.

Outils de la palette : `sort` dans presque chaque activité (variable ou invariable, état du verbe, marque, lettre finale, particule, `لِ` + nom ou verbe, `أَنَّ` + nom ou `أَنْ` + verbe, négation ou interdiction), `spot` (le verbe invariable, la chute du `ن`, le jussif, le `لِ` du but, la particule de l'interdiction),
`fill_gap` (dont deux trous ; jamais deux options qui ne diffèrent que par les harakat), `order`, `typing` (traduction et dictée), `question` à choix arabes (analyses du professeur : `فِعْلٌ مُضَارِعٌ مَنْصُوبٌ وَعَلَامَةُ نَصْبِهِ الْفَتْحَةُ`…), `compare` (`أَكْتُبُ` → `أَنْ أَكْتُبَ` / `لَمْ أَكْتُبْ` ; `تَشْرَبُ` → `لَا تَشْرَبْ` / `لَمْ تَشْرَبْ`), `breakdown` (`لِأَيِّ شَيْءٍ`), `build` (`بَائِعٌ`, avec `أ` en leurre ; `نَصِيحَةٌ`, avec `ه`), `match`, `table` (le tableau complet des 13 formes de `كَتَبَ` et de `دَرَسَ`).

## Éléments nouveaux (14 éléments, aucun point de grammaire nouveau)

- **Noms** (7) : `بَائِعٌ` (`بَاعَةٌ`), `آزَرُ` (nom propre sans tanwin), `فَأْرٌ` (nom collectif, comme `ذُبَابٌ` ; `فَأْرَةٌ` pour une seule, `فِئْرَانٌ`), `شَرَابٌ` (`أَشْرِبَةٌ`), `نَفْسٌ` (`أَنْفُسٌ`, `نُفُوسٌ` en note), `نَصِيحَةٌ` (`نَصَائِحُ`). Adjectifs (2) : `مَشْهُورٌ`, `رَشِيدٌ`.
- **Verbes** (5) : `غَضِبَ` (`يَغْضَبُ`), `ضَرَّ` (`يَضُرُّ`, verbe doublé), `نَفَعَ` (`يَنْفَعُ`), `تَكَلَّمَ` (`يَتَكَلَّمُ`), `نَصَحَ` (`يَنْصَحُ`). Les quatre formes du PDF n'étant pas données (le texte n'est pas un tableau de vocabulaire), seuls le passé et le présent sont présentés (tableau dans `vocab-3`) ; pas d'impératif ni de nom d'action, qu'aucun support ne donne.
- **Phrase** (1) : `لِأَيِّ شَيْءٍ` (« pour quelle chose ? », dans quel but), de `وَلِأَيِّ شَيْءٍ تَضَعُ لَهَا الطَّعَامَ وَالشَّرَابَ؟` ; `أَيّ` n'est pas présenté comme un mot à part (aperçu dans un `breakdown`).
- **Déjà enseignés et réemployés** (non redéfinis) : `صَنَمٌ`, `قَرْيَةٌ`, `إِبْرَاهِيمُ`, `وَلَدٌ`, `حَجَرٌ` (pluriel `حِجَارَةٌ`), `ذُبَابٌ`, `طَعَامٌ`, `قَوْمٌ`, `شَيْءٌ`, `عَبَدَ`, `سَجَدَ`, `رَأَى`, `عَرَفَ`, `فَهِمَ`, `سَمِعَ`, `سَأَلَ`, `جَلَسَ`, `دَفَعَ`, `مَنَعَ`, `وَضَعَ`, `بَاعَ`, `كَسَرَ`, `لِمَاذَا`…
- **Pas d'élément pour `وَالِدٌ`** : c'est un mot de plus pour « père » (déjà `أَبٌ`) ; une carte « un père » en plus aurait deux bonnes réponses dans un QCM. Il est expliqué dans l'astuce de `dialogue-3` (avec son duel `الْوَالِدَانِ`).

## Écarts avec le PDF et choix faits

- **Numérotation** : chapitre 31, dossier `r03`, sans `label` (voir plus haut). Une demande de « Révision 2 » comme libellé reste possible, mais la règle du projet est de ne garder ce libellé que pour une pure révision.
- **`آزَرَ` et `إِبْرَاهِيمَ` après `وَكَانَ اسْمُ هٰذَا …`** : le livre écrit la fatha, et il a raison : `اسْمُ` est le nom de `كَانَ` (nominatif), le nom propre est son **prédicat**, donc à l'accusatif, et sans tanwin on ne voit que la fatha. L'app reprend le livre (une première rédaction avait mis la damma par erreur ; corrigé après la relecture). Quand `آزَرُ` ou `إِبْرَاهِيمُ` est lui-même le nom de `كَانَ`, c'est la damma.
- **Titre du livre** : la diapositive écrit `قَصَصُ النَّبِيِّينَ` (fatha sur le `ق`) ; `r03` la suit. Le chapitre 22 (`r02`) écrivait `قِصَصُ` (pluriel de `قِصَّةٌ`) ; il a été aligné ensuite : c'est le livre d'an-Nadwī, dont la diapositive écrit la fatha ; `قَصَصٌ` (« récits ») et `قِصَصٌ` (pluriel de `قِصَّةٌ`) sont deux mots de la même famille, et la note de `w:qissa` (`r02`) le dit.
- **Texte du livre** : le PDF n'est vocalisé que partiellement ; revocalisé entièrement et coupé en trois dialogues (un par partie). `وَكَانَ آزَرُ لَهُ وَلَدٌ رَشِيدٌ` est repris tel quel du livre (`كَانَ` + nom + phrase nominale `لَهُ وَلَدٌ`, où `آزَرُ` est bien le nom de `كَانَ`). Le titre `مَنْ كَسَرَ الْأَصْنَامَ؟` n'est pas une ligne de dialogue : il est cité dans l'introduction de `dialogue-1`.
- **`كَانَ` + présent** (imparfait : « vendait », « se prosternait ») n'est pas enseigné dans le tome 2 comme construction ; il est cité en aperçu dans l'astuce de `dialogue-1`, avec la traduction à l'imparfait, et **aucun exercice ne l'exige** : les exercices de construction se font au présent (`آزَرُ يَبِيعُ الْأَصْنَامَ`) ; le reste est de la compréhension et des dictées (qui reprennent `كَانَ` : on recopie ce qu'on entend).
- **Pluriel de choses** (`الْأَصْنَامُ لَا تَتَكَلَّمُ`, `أَصْنَامٌ كَثِيرَةٌ`, `هٰذِهِ الْأَصْنَامُ`, `لَهَا`) : expliqué en astuce, « en général » au féminin singulier (le féminin pluriel est possible aussi) (déjà vu pour le pronom `هَا`, `l10` et suivants).
- **`مَشْهُورٌ`, `رَشِيدٌ`** : exemples écrits avec des mots déjà enseignés ; `رَشِيدٌ` est traduit « sensé, avisé » (« a du discernement »).
- **Écarts d'orthographe** : `لَا تَشْرَبْ الْقَهْوَةَ` (PDF, sukūn devant l'article) est écrit `لَا تَشْرَبِ الْقَهْوَةَ` (kasra de liaison, comme au chapitre 21) ; `لَمَّا يَرْجِعْ زَيْدٌ مِنَ الْمَدْرِسَةِ` (PDF, `مَدْرِسَةِ`) est écrit `الْمَدْرَسَةِ` ; `يَقْضِيْ` et `يَتْلُوْ` (sukūn sur la lettre finale dans l'exercice 2) sont écrits `يَقْضِي` et `يَتْلُو`.
- **Exercice 1** : le PDF demande de conjuguer à « tous les pronoms » ; le chapitre donne le tableau complet de `كَتَبَ` (modèle du professeur) et celui de `دَرَسَ` (13 formes, avec les deux `هُمَا`), puis exerce `دَرَسَ` et `ذَهَبَ` (le tableau de `ذَهَبَ` à dix personnes est dans `r02.revue-1`). Le PDF ne donne pas de corrigé : tous les tableaux sont les nôtres, avec `لَنْ` et `لَمْ` devant le verbe pour que les trois états se voient.
- **Exercice 2** : le tableau des cinq verbes à trois états est donné après la consigne et le modèle `زَيْدٌ يَسْعَى`. `قَضَى` n'est pas un élément du cours (il n'a que sa forme dans `l13`) : il n'est employé qu'en `sort` et dans le tableau, jamais dans une phrase à traduire.
- **`لَمْ` : « négation totale »** et **`لَمَّا`** : le PDF les répète (`l21`) ; l'aperçu de la négation totale (« passé, présent et futur ») n'est pas repris ici, faute d'exemple dans ce support.
- **`أَنْ` implicite** : cité en une phrase (« peut, dans certains cas, ne pas être écrite ») comme à `l17` ; rien n'est demandé là-dessus.
- **Jawāzim à deux verbes** : le PDF les évoque sans les nommer ; l'astuce de `revue-6` dit seulement qu'il en existe.

## Explications ajoutées (données à l'oral, absentes du PDF)

- **`لِ` devant un nom ou un verbe** et **`أَنَّ` / `أَنْ`** (`revue-7`) : les deux sens du `لِ` du texte (préposition devant `الْأَصْنَامِ`, `قَوْمِهِ` ; but devant un présent) ; `أَنَّ` devant un nom (accusatif), `أَنْ` devant un verbe. Règle de base des deux particules (voir `l17`).
- **`لَا` qui nie ou qui interdit** : avec la damma, `لَا` ne change pas l'état du verbe (négation d'un fait) ; avec le jussif, elle interdit (déjà vu à `l15`) ; dans tout le texte, tous les `لَا` nient (`لَا تَتَكَلَّمُ وَلَا تَسْمَعُ`).
- **Nom collectif** `فَأْرٌ` : `فَأْرَةٌ` (une seule), `فِئْرَانٌ` (pluriel brisé) ; `بَائِعٌ` : nom d'agent de `بَاعَ`, pluriel `بَاعَةٌ`.
- **`الْوَالِدَانِ`** : le père et la mère, « les parents » (duel de `وَالِدٌ`).
- **`أَيّ`** : « quel ? », suivi d'un nom au génitif ; avec `لِ`, `لِأَيِّ`.
- **`ضَرَّ`** : verbe doublé (la shadda remplace les deux lettres identiques).

## Décisions prises (anciennement « à confirmer avec le professeur »)

- Le titre `قَصَصُ النَّبِيِّينَ` : fatha (diapositive), `r02` aligné.
- Le sens visé de `رَشِيدٌ` (« sensé ») dans `وَلَدٌ رَشِيدٌ` : « sensé, avisé, bien guidé » convient ; rien à changer.
- Le pluriel `بَاعَةٌ` de `بَائِعٌ` et l'emploi de `نَصَحَ` sans `لِ` (`نَصَحَهُ`) : formes correctes des dictionnaires ; rien à changer.

## Corrections faites après la relecture

Trois relecteurs indépendants (arabe, exercices, français et pédagogie). Aucune faute de forme arabe ; remarques vérifiées et prises en compte : `آزَرَ` / `إِبْرَاهِيمَ` (le prédicat de `كَانَ` est à l'accusatif : le livre avait raison, un relecteur se trompait en proposant la damma) ; « les trois particules » → « vues dans ce cours » ; « la fatha (visible sur `و` et `ي`, cachée sur `ى`) » ; l'interdiction vient du jussif, pas du vocatif (cartes de `dialogue-2` remplacées par des cinq verbes lisibles même sans voyelles) ; `لَا تَدْرُسِي` à la place de `لَا تَدْرُسْ` (carte ambiguë sans voyelles) ; `فَأْرٌ` au pluriel partout ; concordance des temps du français ; « à un homme » devant « Ne bois pas de café ! » ; ordre sujet-verbe accepté dans trois `order` ; exercices sur le texte passés au présent (sans `كَانَ`) ; deux écrans en double remplacés ; `نَ` de `تَكْتُبْنَ` = « vous » (femmes).
