# « الصَّرْفُ • Morphologie 1 », chapitre 9 : le participe actif et le participe passif (`sarf-1/l09`)

Cours bonus `sarf-1` (plan, décisions de l'utilisateur et état : `docs/sarf1-vue-densemble.md`), partie 9 (la dernière) du cours
« Introduction au sarf » du professeur. Support : un PDF de 21 pages de diapositives (`INTRODUCTION_SARF_9.pdf`), non versionné
(droits d'auteur). Tout le contenu des tomes 1 à 4 et des chapitres 1 à 8 de `sarf-1` est considéré comme enseigné.

## Numéro et place dans le parcours

- Dossier et id `l09` = numéro de la partie du professeur (`Introduction 9`), placé après `l08` dans `sarf-1/level.json` ; `number` 8
  (le chapitre « Révision » `l07` garde le numéro 6). Palier d'immersion 7, comme tout le cours.
- Titre arabe `اسْمُ الْفَاعِلِ وَاسْمُ الْمَفْعُولِ` : c'est le titre de la diapositive 9 du PDF (le titre du plan est confirmé).
  Titre français : « Le participe actif et le participe passif ».

## Ce que dit le PDF

1. Pages 3 à 8 : **un rappel de la partie 8** (le professeur reprend ses diapositives) : `الْجَامِدُ وَالْمُشْتَقُّ` (les deux définitions, l'arbre
   `دَرْسٌ` / `مَدْرَسَةٌ`), puis `الْمُشْتَقَّاتُ مِنَ الْأَسْمَاءِ` et le schéma des sept dérivés autour du nom d'action.
2. Pages 9 à 13 : `اِسْمُ الْفَاعِلِ` : la définition (`هُوَ الِاسْمُ الْمُشْتَقُّ الَّذِي يَدُلُّ عَلَى الْحَدَثِ وَفَاعِلِهِ`), `لِاسْمِ الْفَاعِلِ وَزْنَانِ اثْنَانِ`
   (un pour le verbe de trois lettres, un pour les autres), l'arbre (`فَاعِلٌ` ; `مُكْرِمٌ`, `مُكَاتِبٌ`), la règle du verbe de trois lettres
   (`كَتَبَ ← كَاتِبٌ`, `ضَرَبَ ← ضَارِبٌ`, `قَتَلَ ← قَاتِلٌ`) et celle des autres verbes (« sur la forme du présent, avec une kasra avant la dernière
   lettre et la lettre du présent remplacée par un mīm à damma » ; `كَاتَبَ`, `أَكْرَمَ`, `اِسْتَغْفَرَ`).
3. Pages 14 à 17 : `اِسْمُ الْمَفْعُولِ` : même plan (`وَمَنْ وَقَعَ عَلَيْهِ`, `مَفْعُولٌ` ; `كُتِبَ ← مَكْتُوبٌ`…, `فَتْحِ مَا قَبْلَ آخِرِهِ`).
   Pour les autres verbes, le professeur part du **présent actif** (`يُكَاتِبُ`) et met une fatha avant la dernière lettre (`مُكَاتَبٌ`).
4. Page 18 : `الْفَرْقُ بَيْنَ وَزْنِ اسْمِ الْفَاعِلِ وَاسْمِ الْمَفْعُولِ مِنْ غَيْرِ الْفِعْلِ الثُّلَاثِيِّ فِي الْحَرَكَةِ قَبْلَ الْآخِرِ`
   (`مُكْرِمٌ` / `مُكْرَمٌ`).
5. Page 19 : **l'exercice 6** (`تَمَارِين`) : « écris le participe actif et le participe passif des verbes suivants » : `قَامَ`, `جَلَسَ`, `أَكْرَمَ`,
   `قَاتَلَ`, `تَكَاتَبَ`, `زَلْزَلَ`, `اِخْضَرَّ`, `اِسْتَكْتَبَ`. **Pas de corrigé.** Pages 1, 2, 20 et 21 : logo, titre, licence.

## Ce qui est nouveau, ce qui est une reprise

- **Reprise** : presque tout. Les définitions arabes des deux participes, les deux règles et la phrase sur la différence étaient déjà dans
  `medine-t3/l16` (diapositives 32 à 38) et `medine-t4/l02`, `l03` ; les participes des verbes creux dans `medine-t3/l05` ; `جَامِدٌ` / `مُشْتَقٌّ` et
  les sept dérivés au chapitre 8. Aucune carte nouvelle (pas d'`items.json` : le fichier est une liste vide). Tous les verbes de l'exercice 6 étaient
  déjà des cartes ou cités avec leur sens (`تَكَاتَبَ` : « s'écrire mutuellement », `medine-t3/l16`).
- **Nouveau** : la **mise en tableau** des deux mesures (verbe de trois lettres / autres verbes), l'**exercice 6** (production), et trois cas à part
  que le PDF ne traite pas mais que l'exercice rencontre : un verbe sans complément direct (`جَلَسَ`, `قَامَ`), un verbe creux (`قَامَ`) et un verbe de
  la mesure `اِفْعَلَّ` (`اِخْضَرَّ`).

## Plan du chapitre (écrit avant le JSON)

| Section | Activités | Outils |
|---|---|---|
| Les noms dérivés : un rappel (`الْجَامِدُ وَالْمُشْتَقُّ`) | `revue-1` (jāmid / mushtaq), `revue-2` (les sept noms dérivés) | blocs `rappel`, `sort`, `spot`, saisie des termes |
| Le participe actif (`اِسْمُ الْفَاعِلِ`) | `revue-3` (trois lettres : `فَاعِلٌ`), `revue-4` (les autres verbes : le présent avec `مُ`) | `rappel`, `compare`, `sort`, `order`, saisie |
| Le participe passif (`اِسْمُ الْمَفْعُولِ`) | `revue-5` (trois lettres : `مَفْعُولٌ`), `revue-6` (les autres verbes : la fatha), `revue-7` (la différence : une voyelle) | idem |
| Trois cas à part | `grammar-1` (verbe sans complément direct, verbe creux, verbe `اِفْعَلَّ`) | tableaux, `question`, `true_false`, saisie |
| L'exercice du professeur (`التَّدْرِيبَاتُ`) | `practice-1` (`قَامَ`, `جَلَسَ`, `أَكْرَمَ`, `قَاتَلَ`), `practice-2` (`تَكَاتَبَ`, `زَلْزَلَ`, `اِخْضَرَّ`, `اِسْتَكْتَبَ`) | `fill_table` (deux tableaux par activité), `sort`, `order`, saisie |
| Bilan | `quiz` (16 écrans) | |

Les sept activités `revue-*` sont de type `review` **sans carte** (comme les chapitres 1 et 2 du tome 4) : le professeur reprend ses diapositives, l'app
les redonne en blocs `rappel` (arabe d'abord, français derrière) puis fait produire. Les formes demandées dans les tableaux de l'exercice 6 ne sont
jamais données d'avance : les questions de contrôle qui précèdent portent sur **d'autres verbes** (`نَامَ`, `دَحْرَجَ`, `اِحْمَرَّ`, `بَاعَ`, `قَالَ`).

## Choix faits

- **« Verbe de trois lettres » / « autres verbes »** : le professeur dit `ثُلَاثِيٌّ` / `غَيْرُ ثُلَاثِيٍّ`. Ses exemples (`أَكْرَمَ`, `كَاتَبَ`, `اِسْتَغْفَرَ`) montrent
  que `ثُلَاثِيٌّ` désigne ici le verbe dépouillé de trois lettres, et `غَيْرُ ثُلَاثِيٍّ` tous les autres (augmentés, quatre lettres : `زَلْزَلَ` est dans son
  exercice). Une note de `revue-3` le dit.
- **Phrases arabes du professeur** : reprises telles quelles (avec leurs harakat vérifiés). Les deux-points sans espace avant, `وَبَدَلِ` avec kasra (comme
  `medine-t4/l03`). `وَزْنَانِ اثْنَانِ` et `الْفَرْقُ … فِي الْحَرَكَةِ قَبْلَ الْآخِرِ` sont les formules de la diapositive.
- **Cases des tableaux** : le participe est accepté avec son tanwin (`مُكْرِمٌ`), sans signe final (`مُكْرِم`, comme l'écrit le professeur) ou avec une damma ;
  les voyelles internes sont obligatoires (`harakat: true`), ce qui distingue l'actif (kasra) du passif (fatha).
- **Exercice 6 : points tranchés par la grammaire (pas de corrigé du professeur)**.
  - `قَامَ` : actif `قَائِمٌ` (hamza, tome 3 ch. 5) ; passif `مَقُومٌ`, par la règle déjà enseignée (la lettre du présent `يَقُومُ` revient, comme `مَقُولٌ`
    pour `قَالَ`). C'est un verbe intransitif : ce participe passif ne s'emploie qu'avec une préposition. **À confirmer** par l'utilisateur / le professeur.
  - `جَلَسَ` : actif `جَالِسٌ` ; passif `مَجْلُوسٌ`, qui s'emploie avec une préposition (`مَجْلُوسٌ فِيهِ`, « un lieu où l'on s'est assis »). Le participe passif d'un
    verbe intransitif avec sa préposition est une règle classique (`مَغْضُوبٌ عَلَيْهِ`, Coran 1:7, `غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ`, cité dans `grammar-1`).
  - `اِخْضَرَّ` : le présent est `يَخْضَرُّ` (de `يَخْضَرِرُ`). Les formes de départ `مُخْضَرِرٌ` (actif, kasra) et `مُخْضَرَرٌ` (passif, fatha) se fondent toutes les deux
    en `مُخْضَرٌّ` : la voyelle qui les distinguait disparaît. Les deux cases acceptent donc `مُخْضَرٌّ`. **À confirmer.** (`grammar-1` explique le cas avec `اِحْمَرَّ`.)
  - `تَكَاتَبَ` : `مُتَكَاتِبٌ` / `مُتَكَاتَبٌ` ; `زَلْزَلَ` : `مُزَلْزِلٌ` / `مُزَلْزَلٌ` ; `اِسْتَكْتَبَ` : `مُسْتَكْتِبٌ` / `مُسْتَكْتَبٌ` ; `أَكْرَمَ` : `مُكْرِمٌ` / `مُكْرَمٌ` ;
    `قَاتَلَ` : `مُقَاتِلٌ` / `مُقَاتَلٌ` (formés par la règle du professeur).
- **Exercice 6 réparti** sur deux activités de quatre verbes (deux tableaux de deux lignes chacune), entrecoupés de questions, d'un rangement et d'un ordre.
- **Pas de carte** pour les participes formés par la règle du chapitre ; les mots qui ne sont que dans un exemple (`غَاضِبٌ`, `مَغْضُوبٌ عَلَيْهِ`) sont glosés dans l'astuce.

## Explications d'oral ajoutées (règles classiques certaines)

- Le participe passif d'un verbe qui n'a pas de complément direct s'emploie en général avec une préposition (`مَغْضُوبٌ عَلَيْهِ`).
- La règle des « autres verbes » vaut pour un verbe sain ; un verbe à lettre faible a des formes particulières (`صَلَّى` : `مُصَلٍّ`, tome 3 ch. 16).
- Les deux participes de `اِفْعَلَّ` (`مُحْمَرٌّ`, `مُسْوَدٌّ`, `مُبْيَضٌّ`) s'écrivent pareil à cause de la fusion des deux lettres identiques ; l'actif est le plus employé (verbes sans complément direct).

## Consignes arabes (palier 7)

Deux formules ajoutées à `tools/consignes_arabes.py` : `Écris les deux participes de ces verbes.` → `اُكْتُبِ اسْمَيِ الْفَاعِلِ وَالْمَفْعُولِ مِنْ هٰذِهِ الْأَفْعَالِ.` (la consigne du professeur
elle-même, avec `مِنْ هٰذِهِ الْأَفْعَالِ` à la place de `مِنَ الْأَفْعَالِ التَّالِيَةِ`) et `Touche le nom mushtaq.` → `عَيِّنِ الِاسْمَ الْمُشْتَقَّ.`. Les consignes qui contiennent un verbe
(« Complète avec le participe actif du verbe… ») restent en français. Relancer `LURATA_NIVEAU=sarf-1 python3 tools/consignes_arabes.py l09 --ecrire --remplacer` après chaque régénération.

## Relecture (trois relecteurs indépendants : arabe, exercices, français / pédagogie)

Fidélité au PDF et arabe : **aucune erreur** (les définitions, les deux règles, la phrase sur la différence et les huit verbes de l'exercice 6 sont conformes aux diapositives ; les trois cases sans corrigé `مَقُومٌ`, `مَجْلُوسٌ`, `مُخْضَرٌّ` sont jugées justes). Remarques vérifiées une à une, **retenues et corrigées** :
- `revue-1` : `هَلْ … أَمْ` n'est pas la tournure classique du choix : la question devient `أَكَاتِبٌ اسْمٌ جَامِدٌ أَمْ مُشْتَقٌّ؟` ; l'ordre verbe-sujet (`يَدُلُّ الِاسْمُ الْمُشْتَقُّ…`) est accepté dans l'`order` ; « un homme écrivain » reformulé.
- `مُحْمَرٌّ` n'est pas « rouge » (c'est `أَحْمَرُ`) mais « devenu rouge », comme au tome 4 (`grammar-1`, `practice`) ; `مُسْتَغْفَرٌ` : « celui à qui l'on demande pardon » ; `مَقْتُولٌ` : « celui qui est tué » ; « un aide » devient « un assistant ».
- `revue-3` : « un verbe de trois lettres donne `فَاعِلٌ` » était trop absolu : une note dit que c'est la mesure des verbes **d'action** (un verbe d'état comme `كَرُمَ` donne un adjectif, `كَرِيمٌ`), et l'explication est attribuée au professeur.
- Une note de `revue-4` donnait d'avance la réponse d'une saisie (`يَتَعَلَّمُ` → `مُتَعَلِّمٌ`) : l'exemple devient `يَتَكَلَّمُ` → `مُتَكَلِّمٌ`.
- `practice-1` et `practice-2` : les explications disent que `قَامَ` et `تَكَاتَبَ` n'ont pas de complément direct (leur participe passif s'emploie avec une préposition ; l'exercice ne demande que la forme).
- Redites réduites : `revue-7` varie ses questions (un participe passif à reconnaître au lieu d'une seconde question sur la fatha) et ses verbes (`أَدْخَلَ`), `grammar-1` ne pose plus deux fois la question de la préposition (8 écrans), le `quiz` change de verbes (`أَسْلَمَ` : `مُسْلِمٌ`, le participe actif, « musulman »).
- `revue-2` : une note rappelle que le nom d'action au centre du schéma est l'avis de Basra (au tome 3 : « tiré du verbe »), comme au chapitre 8.

Non retenu : la variante de `order` qui commence par un sujet indéfini (`كَاتِبٌ هُوَ اسْمُ الْفَاعِلِ…`) est grammaticale et suit l'ordre du français ; le féminin des participes (`كَاتِبَةٌ`, `مَكْتُوبَةٌ`) n'est pas ajouté (hors sujet pour ce chapitre).

## Points à confirmer avec l'utilisateur

- Les trois cases de l'exercice 6 sans corrigé : `مَقُومٌ` (passif de `قَامَ`), `مَجْلُوسٌ` (passif de `جَلَسَ`) et `مُخْضَرٌّ` pour l'actif **et** le passif de `اِخْضَرَّ`.
- Le PDF ne contient aucun exercice sur le jāmid / mushtaq (rappel des pages 3 à 8) : les exercices de `revue-1` et `revue-2` sont de nous.
