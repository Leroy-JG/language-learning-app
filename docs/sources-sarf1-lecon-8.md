# « الصَّرْفُ • Morphologie 1 », chapitre 8 : le sarf des noms (`sarf-1/l08`)

Cours bonus `sarf-1` (plan, décisions de l'utilisateur et état : `docs/sarf1-vue-densemble.md`), partie 8 du cours
« Introduction au sarf » du professeur. Support : un PDF de 22 pages de diapositives (`INTRODUCTION_SARF_8.pdf`),
non versionné (droits d'auteur). Tout le contenu des tomes 1 à 4 et des chapitres 1 à 7 de `sarf-1` est considéré comme enseigné.

## Numéro et place dans le parcours

- Dossier et id `l08` = numéro de la partie du professeur (`Introduction 8`), placé après `l07` dans `sarf-1/level.json` ;
  `number` 7 (le chapitre « Révision » `l07` garde le numéro 6). Palier d'immersion 7, comme tout le cours.
- Titre arabe `الصَّرْفُ فِي الْأَسْمَاءِ` : c'est le titre de la diapositive 4 du PDF (le titre provisoire du plan est confirmé ;
  `ar_a_confirmer` retiré de `tools/sarf-1_plan.json`). Titre français : « Le sarf des noms : dépouillé ou augmenté, jāmid ou mushtaq ».

## Ce que dit le PDF

1. Page 4 : `الصَّرْفُ لَا يَتَعَلَّقُ إِلَّا بِالْأَسْمَاءِ الْمُتَمَكِّنَةِ ، وَأَقَلُّ مَا تُبْنَى عَلَيْهِ الْأَسْمَاءُ الْمُتَمَكِّنَةُ ثَلَاثَةُ أَحْرُفٍ`
   (« le sarf ne concerne que les noms variables ; la plus petite construction possible de ces noms est de trois lettres »).
2. Pages 5 à 8 : `الْمُجَرَّدُ وَالْمَزِيدُ` : l'arbre `الِاسْمُ` → `مُجَرَّدٌ عَنْ زِيَادَةٍ` (`دَرْسٌ`) / `مَزِيدٌ فِيهِ` (`مَدْرَسَةٌ`) ;
   les deux définitions (déjà données pour les verbes).
3. Page 9 : `الِاسْمُ الْمُجَرَّدُ` : `ثُلَاثِيٌّ` (`دَرْسٌ`), `رُبَاعِيٌّ` (`جَعْفَرٌ`), `خُمَاسِيٌّ` (`سَفَرْجَلٌ`).
4. Pages 10 et 11 : `الِاسْمُ الْمَزِيدُ فِيهِ` : `لِلِاسْمِ الْمَزِيدِ فِيهِ أَوْزَانٌ كَثِيرَةٌ لَا تَزِيدُ عَلَى سَبْعَةِ أَحْرُفٍ` ; deux exemples
   (graphie douteuse, voir plus bas).
5. Pages 12 à 16 : `الْجَامِدُ وَالْمُشْتَقُّ` : `الِاسْمُ بِاعْتِبَارِ أَصْلِهِ يَنْقَسِمُ إِلَى قِسْمَيْنِ` ; définition du `جَامِدٌ`
   (`هُوَ الَّذِي لَمْ يُؤْخَذْ مِنْ كَلِمَةٍ أُخْرَى`, `يَدُلُّ عَلَى شَيْءٍ وَاحِدٍ وَهُوَ الذَّاتُ أَوِ الْحَدَثُ` ; `رَجُل` ، `شَجَر` ، `بَقَر`) ;
   définition du `مُشْتَقٌّ` (`هُوَ الَّذِي أُخِذَ مِنْ كَلِمَةٍ أُخْرَى لِمُنَاسَبَةٍ بَيْنَ الْكَلِمَتَيْنِ فِي الْمَعْنَى`,
   `يَدُلُّ عَلَى الذَّاتِ وَالصِّفَةِ` ; `كَاتِب` ، `مَكْتَب` ، `مَكْتُوب`) ; l'analyse de `زَيْدٌ كَاتِبٌ` (`كَاتِبٌ = زَيْدٌ + مَنْ وَقَعَ مِنْهُ الْكِتَابَةُ`)
   et de `زَيْدٌ رَجُلٌ` (`رَجُلٌ = رَجُلٌ`) ; page 17 : l'arbre `جَامِدٌ` (`دَرْسٌ`) / `مُشْتَقٌّ` (`مَدْرَسَةٌ`).
6. Pages 18 à 20 : `الْمُشْتَقَّاتُ مِنَ الْأَسْمَاءِ` : définition (`أَسْمَاءٌ أُخِذَتْ مِنْ كَلِمَةٍ أُخْرَى (الْمَصْدَرُ) لِمُنَاسَبَةٍ بَيْنَهُمَا فِي الْمَعْنَى`),
   les sept sortes avec un exemple chacun (`كَاتِبٌ`, `مَكْتُوبٌ`, `مَكْتَبٌ`, `مِكْنَسَةٌ`, `جَمِيلٌ`, `جَبَّارٌ`, `أَجْمَلُ`),
   `لِكُلِّ نَوْعٍ مِنْ هٰذِهِ الْأَسْمَاءِ أَوْزَانٌ مُعَيَّنَةٌ`, et un schéma : le nom d'action au centre, les sept dérivés autour.
   Pages 1, 2, 21 et 22 : logo, titre, licence. **Aucun exercice.**

## Ce qui est nouveau, ce qui est une reprise

- **Reprise** : les définitions de `مُجَرَّدٌ` / `مَزِيدٌ`, la phrase sur les noms variables (chapitre 1), `جَامِدٌ` / `مُشْتَقٌّ`
  (tome 3, chapitre 4 ; tome 4, chapitre 14), quatre des sept dérivés (tome 3, chapitres 4, 6 et 7), le comparatif (tome 2, chapitre 3),
  la forme d'intensité `فَعَّالٌ` (tome 4, chapitre 6).
- **Nouveau** : `الْمُتَمَكِّنُ` comme terme, `خُمَاسِيٌّ`, la limite de sept lettres, les définitions arabes complètes du `جَامِدٌ` et du `مُشْتَقٌّ`
  (`الذَّاتُ`, `الصِّفَةُ`, `الْمُنَاسَبَةُ`), l'analyse de `زَيْدٌ كَاتِبٌ`, la liste des sept dérivés avec les termes `الصِّفَةُ الْمُشَبَّهَةُ`,
  `صِيغَةُ الْمُبَالَغَةِ`, `اِسْمُ التَّفْضِيلِ`.

## Plan du chapitre (écrit avant le JSON)

| Section | Activités | Outils |
|---|---|---|
| Les noms que le sarf étudie (`الْأَسْمَاءُ الْمُتَمَكِّنَةُ`) | `vocab-1` (6 cartes), `revue-1` (rappel du chapitre 1) | cartes, blocs `rappel`, `sort` oui / non, `order` |
| Le nom dépouillé et le nom augmenté | `revue-2` (rappel, compter les lettres), `grammar-1` (3, 4, 5 lettres), `grammar-2` (jusqu'à 7 lettres) | tableaux, `sort`, `spot`, `typing` |
| Le nom jāmid et le nom mushtaq | `grammar-3` (`جَامِدٌ`), `grammar-4` (`مُشْتَقٌّ`, `زَيْدٌ كَاتِبٌ`), `practice-1` (les deux classements) | `sort`, `spot`, `memory` |
| Les sept noms dérivés | `vocab-2` (3 cartes), `grammar-5` (la liste, les mesures), `practice-2` (peser les sept exemples) | `fill_table`, `sort`, `match`, `typing` |
| Bilan | `quiz` (16 écrans) | |

## Choix faits

- **Cartes nouvelles (9)** : `w:mutamakkin` (`مُتَمَكِّنٌ`), `w:khumasi` (`خُمَاسِيٌّ`), `w:jamid` (`جَامِدٌ`, « non dérivé » ; `w:fil-jamid` est `الْفِعْلُ الْجَامِدُ`),
  `w:dhat` (`ذَاتٌ`, f), `w:sifa` (`صِفَةٌ`, f), `w:munasaba` (`مُنَاسَبَةٌ`, f), `w:sifa-mushabbaha`, `w:sighat-mubalagha`, `w:ism-tafdil-2`
  (`اِسْمُ التَّفْضِيلِ` ; `w:ism-tafdil` est `أَفْعَلُ التَّفْضِيلِ` du tome 2, deux traductions différentes). Les autres termes existaient
  (`w:ism-fail`, `w:ism-mafuul`, `w:ism-makan`, `w:ism-ala`, `w:mushtaqq`, `w:mujarrad`, `w:mazid-fih`, `w:thulathi`, `w:ruba-i`, `w:masdar`).
- **Pas de carte** pour `سَفَرْجَلٌ` (« un coing », nom collectif dont le genre n'est pas tranché), `جَعْفَرٌ` (un prénom), `شَجَرٌ`, `بَقَرٌ`
  (noms collectifs, genre variable), `اِسْتِخْرَاجٌ` : ils sont glosés dans l'astuce qui les introduit, avant tout exercice.
- **Exemple de sept lettres** : les deux exemples de la page 11 s'écrivent (sur la diapositive) `اِشْتِيبَاب` et `غَضْرَفُوط` ; la graphie est
  douteuse (le premier ressemble à une faute pour `اِسْتِيعَاب` ou à `اِشْهِيبَابٌ`, le second compte six lettres) : **non repris**.
  Le chapitre prend `اِسْتِخْرَاجٌ` (nom d'action de `اِسْتَخْرَجَ`, exactement sept lettres : `ا` `س` `ت` `خ` `ر` `ا` `ج`, mesure `اِسْتِفْعَالٌ`
  du tome 4, chapitre 8) et le dit dans la fiche (pas dans l'app).
- **Faute du PDF corrigée** : `صِفَةُ الْمُشَبَّهَةِ` (pages 19 et 20) devient `الصِّفَةُ الْمُشَبَّهَةُ` (adjectif qualificatif, pas une annexion
  avec article) ; `هَذِهِ` s'écrit `هٰذِهِ` (typographie du projet).
- **Ponctuation** : les phrases arabes du professeur sont reprises telles quelles, avec les deux-points sans espace avant (`التَّعْرِيفُ: …`) ;
  la parenthèse de `(الْمَصْدَرُ)` devient `، وَهِيَ الْمَصْدَرُ ،` (les parenthèses sont refusées dans un texte arabe balisé).
- **Le signe `+` et `=`** de la diapositive 16 (`كَاتِبٌ = زَيْدٌ + مَنْ وَقَعَ مِنْهُ الْكِتَابَةُ`) est refusé dans un texte arabe : l'astuce
  « Un mot, deux sens » le dit en français et ne cite que `مَنْ وَقَعَ مِنْهُ الْكِتَابَةُ` (le verbe `وَقَعَ` reste au masculin parce que son sujet
  `الْكِتَابَةُ`, féminin non réel, vient après `مِنْهُ`).
- **Le tāʾ marbūṭa final compte comme une lettre ajoutée** (`مَدْرَسَةٌ` = `مَفْعَلَةٌ`, cinq lettres, deux ajoutées) ; le tanwin et l'article
  ne comptent pas. C'est la convention classique du sarf, déjà posée au chapitre 1 pour le tanwin.
- **`دَرْسٌ` est jāmid** : c'est le professeur qui le range ainsi (page 17, face à `مَدْرَسَةٌ` mushtaq). Il n'est demandé en exercice que
  pour dire « dépouillé de trois lettres » ; aucun exercice ne demande si le nom d'action en général est jāmid.
- **Exercices écrits par nous** : le professeur n'en donne pas ; ils reprennent ses six exemples de jāmid / mushtaq et ses sept dérivés, et
  ajoutent `أَسَدٌ`, `كَلْبٌ` (tome 3, défi 8), `عَقْرَبٌ`, `دِرْهَمٌ`, `قَلَمٌ`, `رَجُلٌ`, `جَالِسٌ`, `مَفْتُوحٌ`, `مَدْرَسَةٌ`, `كِتَابٌ`.

## Explications d'oral ajoutées (règles classiques certaines)

- Le tanwin et l'article ne sont pas des lettres du mot ; le tāʾ marbūṭa final en est une (ajoutée).
- Un nom dépouillé a de trois à cinq lettres : c'est ce que montre l'arbre du professeur (trois sortes seulement).
- **L'origine des dérivés** : le professeur donne le nom d'action (`الْمَصْدَرُ`) ; les grammairiens de Basra suivent cet avis, ceux de Kūfa
  tiennent le verbe pour l'origine. L'astuce le dit (au tome 3, on avait écrit « tiré du verbe »).
- `الصِّفَةُ الْمُشَبَّهَةُ` : elle est dite « assimilée » parce qu'elle ressemble au participe actif (duel, pluriel, féminin) ; en général elle
  vient d'un verbe intransitif et dit une qualité qui dure (`جَمِيلٌ` de `جَمُلَ`, `كَرِيمٌ` de `كَرُمَ`).
- Les mesures des sept exemples (`فَاعِلٌ`, `مَفْعُولٌ`, `مَفْعَلٌ`, `مِفْعَلَةٌ`, `فَعِيلٌ`, `فَعَّالٌ`, `أَفْعَلُ`) : le professeur dit seulement que chaque
  sorte a ses mesures ; celles de ses exemples sont déjà connues. **`فَعِيلٌ` sert à deux sortes de noms** (adjectif assimilé `جَمِيلٌ`,
  forme d'intensité `سَمِيعٌ`, tome 4, chapitre 6) : seul le sens les sépare.

## Consignes arabes (palier 7)

Trois formules ajoutées à `tools/consignes_arabes.py` : `أَجَامِدٌ أَمْ مُشْتَقٌّ؟`, `عَيِّنِ الِاسْمَ الْجَامِدَ.` (deux consignes françaises
l'appellent) ; huit consignes sont en arabe, quatre restent en français (information portée par la consigne :
« Quelle sorte de nom dépouillé ? », « Quelle sorte de nom ? », « Le sarf les étudie-t-il ? », « Touche le nom qui a sept lettres. »).
Les termes `جَامِدٌ` et `الِاسْمُ` sont enseignés avant leur première consigne (`vocab-1`).

## Relecture (trois relecteurs indépendants : arabe, exercices, français / pédagogie)

Aucune erreur d'arabe trouvée. Remarques vérifiées une à une, **retenues et corrigées** :
- « un nom invariable ne change jamais de forme » était faux (le duel `هٰذَانِ`, `اللَّذَانِ` est variable) : la formule dit maintenant « une fin qui ne
  change pas selon sa fonction », avec la mention du duel ; la phrase du professeur sur les noms variables est cadrée (« elle parle des noms : le sarf étudie aussi les verbes »).
- « Quelles étiquettes convient-il à… » → « conviennent ».
- `order` : l'ordre verbe d'abord (`يَدُلُّ الْجَامِدُ عَلَى…`, `لَا يَتَعَلَّقُ الصَّرْفُ إِلَّا…`) est accepté ; `typing` : réponses naturelles ajoutées
  (`وَزْنُ جَمِيلٍ فَعِيلٌ.`, `اسْمُ فَاعِلٍ`, `هُوَ جَامِدٌ.`…).
- `grammar-3` #7 : le distracteur « un lieu ou un outil » était défendable (`بَيْتٌ`, `سَيْفٌ` sont jāmid) : remplacé par « une qualité seulement » ;
  le distracteur `يَأْخُذْ` (phrase arabe grammaticale) remplacé par `يَدْرُسْ`.
- `practice-1` : `جَمِيلٌ` rangé parmi les dérivés avant que le chapitre le dise : remplacé par `مَكْتُوبٌ`.
- `دَرْسٌ` jāmid et dérivés « pris du nom d'action » : la note ajoute que, pour l'école de Basra, le nom d'action est l'origine des dérivés.
- `كَاتِبٌ` : « la qualité est celui qui écrit » désorientait ; reformulé (l'être = la personne, la qualité = avoir fait l'action d'écrire).
- `practice-2` : rappel de la shadda (`جَبَّارٌ`), et la note qui donnait les mesures de `مَدْرَسَةٌ` / `مِكْنَسَةٌ` (réponses du tableau) est supprimée.
- Trois phrases à trous qui répétaient l'exemple de la carte précédente (`vocab-1`, `vocab-2`) sont variées.
- La citation du professeur garde sa parenthèse `(الْمَصْدَرُ)` (acceptée par le validateur) ; la carte de `صِيغَةُ الْمُبَالَغَةِ` dit que sa liste est au pluriel.

Seconde relecture (diff des corrections, un relecteur) : un point, corrigé : `هُوَ عَلَى وَزْنِ مَفْعَلَةٍ.` pour `مَدْرَسَةٌ` (féminin) : `هِيَ` est aussi accepté ; la note sur la shadda est une phrase complète.

Non retenu : l'ordre sujet / complément inversé de `لِلِاسْمِ الْمَزِيدِ فِيهِ أَوْزَانٌ كَثِيرَةٌ` (grammatical, mais les relecteurs ne le demandent pas).

## Points à confirmer avec l'utilisateur

- Les deux exemples de la page 11 (graphie).
- `دَرْسٌ` rangé du côté des jāmid : repris du professeur.
