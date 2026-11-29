# « النَّحْوُ • Al-Ajroumiya », Révision 1 : revoir les marques de l'iʿrāb (`ajroumiya/r01`)

Cours bonus `ajroumiya` (plan, décisions de l'utilisateur et état : `docs/ajroumiya-vue-densemble.md`). **Aucune leçon du professeur** : le plan (`tools/ajroumiya_plan.json`, champ `lecons` vide) fait de
`r01` un chapitre de rappel, placé après le chapitre 9, comme les quatre révisions du tome 4. Le dossier Drive « Al Ajroumiya » a été interrogé (recherche de « révision », « مراجعة » et « Complet ») :
il ne contient que les 46 leçons et la compilation « Complet » (à ignorer). Le chapitre est donc écrit **à partir des chapitres 3 à 9 déjà publiés**, sans PDF.

## Numéro et place dans le parcours

- Dossier et id `r01`, `label` « Révision 1 », `number` 9 (celui du chapitre qui précède, comme les révisions des tomes), palier d'immersion 7.
- Titre arabe `الْمُرَاجَعَةُ الْأُولَى` : repris de la convention du tome 4 (`medine-t4/r01` « Révision 1 », même titre) ; `ar_a_confirmer` retiré du plan (il n'y a pas de PDF où le lire).
- Le chapitre suivant du plan est le chapitre 10 (leçons 16 à 18).

## Principe : aucune carte, aucun point de grammaire nouveau

Un chapitre « Révision » ne contient que des activités `review` : **aucun `present`, aucune carte, aucun `grammar`** (`items.json` est vide). Il n'enseigne rien de nouveau.

- **Les exercices sont recopiés d'écrans déjà publiés et relus** (quiz et practice des chapitres 3 à 9 : mêmes énoncés, mêmes réponses, mêmes explications, mêmes analyses), puis réorganisés par thème. C'est le moyen le plus sûr de ne rien introduire de faux : chaque recopie a un
  appel `B(chapitre, fichier, numéro)` dans le script de génération (hors dépôt), qui refuse tout écran faisant référence à un élément (`item`, `items`) d'un chapitre précédent.
- **Les rappels d'ouverture** sont des blocs `rappel` (arabe d'abord, français derrière « FR », palier 7) dont l'arabe et le français sont **recopiés des cartes `p:` des `items.json`** des chapitres 3 à 9 (jamais retapés), et des tableaux recopiés des astuces de ces chapitres.
- **Écrans nouveaux** (6 exercices, tous sur des notions des chapitres 3 à 9, plus les 14 astuces d'ouverture) : dans `revue-1`, un vrai/faux (« le bināʾ est le changement de la fin du mot » : faux), un trou sur la définition du bināʾ, un tri variable / invariable (`زَيْدٌ` `كِتَابٌ` `مُدَرِّسٌ` / `هٰذَا` `أَنَا` `نَحْنُ`), un vrai/faux sur les cas des noms et un ordre du début de la définition de l'iʿrāb ;
  dans `revue-2`, un vrai/faux (« une voyelle sous-entendue n'existe pas dans l'analyse » : faux, le chapitre 3 le dit) ; et les astuces d'ouverture, dont le tableau des cinq verbes de `revue-5` (`يَكْتُبَانِ` `تَكْتُبَانِ` `يَكْتُبُونَ` `تَكْتُبُونَ` `تَكْتُبِينَ`, le même tableau de formes que celui du chapitre 9).

## Plan du chapitre (11 activités `review`, 142 écrans, plus un bilan de 16 ; 23 écrans « analyse » dont un dans le bilan)

| Partie | Activité | Chapitre revu | Contenu |
|---|---|---|---|
| L'iʿrāb et le bināʾ | `revue-1` | 3 | les définitions, l'agent, variable ou invariable, sur quelle voyelle un mot est invariable, les cas du nom et du verbe |
| Prononcé ou sous-entendu | `revue-2` | 3 | prononcé / sous-entendu, les trois causes (tableau), le nom manqūṣ, 4 analyses, un tri des causes |
| La damma | `revue-3` | 4 | marque de base / de remplacement, les quatre endroits de la damma (tableau), un tri, une analyse |
| Le nominatif | `revue-4`, `revue-5` | 5 | le wāw et l'alif (pluriel masculin sain, cinq noms et leurs conditions, duel), le nūn et les cinq verbes, 4 analyses |
| L'accusatif | `revue-6`, `revue-7` | 6 | les cinq marques (rappels du matn), la fatha, l'alif, la kasra, le yā', la suppression du nūn, 5 analyses |
| Le génitif | `revue-8` | 7 | la kasra, le yā', la fatha (le diptote), 2 analyses |
| Le tanwin et le diptote | `revue-9` | 8 | les trois états du nom et les quatre tanwins (tableaux), le diptote et ses raisons, 2 analyses |
| Le jussif | `revue-10` | 9 | le sukūn, la suppression de la lettre défectueuse, la suppression du nūn, 3 analyses |
| Toutes les marques | `revue-11` | 9 | le bilan du livre : les deux tableaux des huit sortes de mots, les trois tableaux à remplir `fill_table` du chapitre 9, les trois exceptions |
| Bilan | `quiz` | 3 à 9 | 16 questions, une à trois par chapitre, **non reprises** dans les activités de révision quand c'était possible |

Chaque activité finit sur une production ou un jeu (tri, ordre, saisie). Le rythme (jamais trois exercices du même type d'affilée, jamais quatre présentations d'affilée, 8 à 16 écrans par activité) est contrôlé par un petit script hors dépôt.

## Corrections après les trois relectures (arabe, exercices, français et pédagogie)

Chaque remarque a été vérifiée avant d'être appliquée. **Corrigé** :
- l'astuce des cinq noms disait « quand une condition manque, ils prennent la damma » : faux pour le duel (l'alif) ; elle annonce aussi les **quatre conditions générales** (les deux conditions particulières sont au chapitre 5) ;
- `l04/quiz` #13 (« Les étudiantes sont à l'école. », trou `{0} فِي الْمَدْرَسَةِ`) acceptait `طَالِبَاتٌ` (indéfini) pour un français défini : seule `الطَّالِبَاتُ` est acceptée, l'indice dit « avec l'article » (corrigé dans `l04` **et** dans la révision) ;
- `l09/quiz` #3 : l'exemple de l'accusatif était `لَمْ يَكْتُبُوا` (jussif) : `لَنْ يَكْتُبُوا` ;
- l'ordre `وَخَرَجَ ثَلَاثَةُ أَشْيَاءَ عَنْ ذٰلِكَ` et l'inversion `تَغْيِيرُ أَوَاخِرِ الْكَلِمِ هُوَ الْإِعْرَابُ` sont acceptés ;
- « ils deux écrivent » : « eux deux écrivent » ; `تَكْتُبَانِ` : « vous deux écrivez ; elles deux écrivent » (comme au chapitre 5) ;
- « les trois cas du jussif » : « les trois façons de marquer le jussif » ; la phrase « et tous prennent la damma » est précédée de « pour les quatre sortes de mots qui varient par les voyelles » (l'astuce de bilan est coupée en deux écrans) ;
- « le pluriel » du yā' du génitif : une note précise « le pluriel masculin sain » ; la question « combien de marques sont des lettres » dit « écrites à la fin du mot » ;
- deux traductions libres (`Ils n'iront pas.`, `Certes, ton père est dans la mosquée.`, `Zayd a salué ʿUthmān.`) ont un indice (le verbe ou les mots à employer) ;
- le bilan ne reprend plus aucun écran des activités ; l'écran `أَرْمَلٌ` (dont le tanwin donnait la réponse) en est retiré ; chaque activité finit sur une production ou un jeu ;
- ajouts avant exercice : les définitions du nom maqṣūr et manqūṣ (`revue-2`), les raisons du diptote (`revue-9`), `لَمَّا` (`revue-10`) ; titre de la partie « Le tanwin et le diptote » : `التَّنْوِينُ وَالْمَمْنُوعُ مِنَ الصَّرْفِ`.

**Gardé tel quel** (remarque examinée et écartée) :
- `الْكَسْرَةُ، الْيَاءُ، وَالْفَتْحَةُ` sans `وَ` avant le yā' : graphie de la diapositive, déjà tranchée dans `docs/sources-ajroumiya-lecon-7.md` ;
- « les élèves appliqués » pour `الْمُجْتَهِدِينَ` : traduction des chapitres 6 à 9, inchangée ici ;
- les redondances voulues d'une révision (deux analyses de la même cause, trois exercices sur le duel) ;
- le sens littéral des quatre iʿrāb, l'iʿrāb de la place et les quatre sortes de bināʾ ne sont pas exercés ici (ils le seront à l'examen final).

## Choix faits

- **Pas de PDF, pas de matn nouveau** : tout passage du matn cité dans un rappel a déjà une carte dans le chapitre qui l'a enseigné ; la Révision 1 ne crée donc aucune carte (règle des cartes `p:` : « jamais deux cartes qui disent la même chose », `docs/ajroumiya-vue-densemble.md` § 8).
- **Ce que le chapitre ne revoit pas** : le sens littéral des quatre iʿrāb, l'iʿrāb de la place, les quatre sortes de bināʾ en détail et le détail des raisons du diptote sont revus par les questions des chapitres 3 et 8 mais n'ont pas d'activité propre ; ils reviendront à l'examen final.
- **Nouveau dans l'application** : rien (aucun code).
- **Consignes arabes** : une formule ajoutée par `tools/consignes_arabes.py r01 --ecrire --remplacer` (le tri variable / invariable) ; les deux consignes recopiées « Dans quel endroit de la damma se trouve ce nom ? » et « Le wāw ou l'alif ? » restent en français, comme dans leurs chapitres d'origine.
