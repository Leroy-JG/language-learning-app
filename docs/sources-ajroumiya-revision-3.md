# « النَّحْوُ • Al-Ajroumiya », Révision 3 : revoir l'accusatif (`ajroumiya/r03`)

Cours bonus `ajroumiya` (plan, décisions de l'utilisateur et état : `docs/ajroumiya-vue-densemble.md`). **Aucune leçon du professeur** : comme `r01`, le chapitre est un rappel de bloc placé après le chapitre 24
(champ `lecons` vide dans `tools/ajroumiya_plan.json`). Il est écrit **à partir des chapitres 20 à 24 déjà publiés**, sans PDF.

## Numéro et place dans le parcours

- Dossier et id `r03`, `label` « Révision 3 », `number` 24 (celui du chapitre qui précède), palier d'immersion 7.
- Titre arabe `الْمُرَاجَعَةُ الثَّالِثَةُ` (convention de `r01` et des révisions du tome 4) ; titre français « Revoir l'accusatif » ; `ar_a_confirmer` retiré du plan.

## Principe : aucune carte, aucun point de grammaire nouveau

Un chapitre « Révision » ne contient que des activités `review` : **aucun `present`, aucune carte, aucun `grammar`** (`items.json` est vide).
- **Les exercices sont recopiés d'écrans déjà publiés et relus** des chapitres 20 à 24 (mêmes énoncés, mêmes réponses, mêmes explications, mêmes analyses), puis réorganisés par thème. Chaque recopie passe par un script (hors dépôt) qui refuse tout écran faisant référence à un élément d'un chapitre précédent.
- **Les rappels d'ouverture** sont des blocs `rappel` (arabe d'abord, français derrière « FR », palier 7) recopiés des cartes `p:` et des astuces des chapitres d'origine.

## Plan du chapitre (11 activités `review`, un bilan de 16 ; 133 écrans)

| Partie | Activité | Contenu |
|---|---|---|
| Le complément d'objet | `revue-1` (9), `revue-2` (9) | le complément d'objet, les pronoms collés et isolés |
| Le complément absolu | `revue-3` (11) | le nom d'action qui renforce le verbe |
| L'adverbe et l'état | `revue-4` (11), `revue-5` (11) | l'adverbe de temps et de lieu, l'état |
| La précision et l'exception | `revue-6` (12), `revue-7` (11) | la précision, l'exception |
| « Pas de… » et l'appel | `revue-8` (11), `revue-9` (11) | `لَا` de négation du genre, le nom interpellé |
| Cause et accompagnement | `revue-10` (10), `revue-11` (11) | le complément de cause, le complément d'accompagnement |
| Bilan | `quiz` (16) | 18 écrans « analyse » au total dans le chapitre (133 écrans) |

## Relectures

Trois relecteurs indépendants (arabe ; exercices et ordre du parcours ; français et pédagogie). Chaque remarque a été vérifiée avant d'être appliquée.
- **Aucune erreur d'arabe** n'a été trouvée par les relecteurs arabes dans les écrans recopiés.
- **Explications qui dépendaient de l'ordre des choix** (« la deuxième réponse… », « la dernière phrase… », « la troisième phrase… ») : réécrites pour nommer le contenu, car les choix sont mélangés.
- **Explication fausse corrigée** : `l24/quiz` écran 1 (et sa recopie ici) citait `غَدًا` dans l'explication alors que ce mot n'est pas dans les choix : réécrite (`أَمْسِ` est un adverbe de temps), dans `l24` **et** dans la révision.
- `l23/quiz` : un mauvais choix `لَا طَالِبٍ` ne différait de la bonne réponse que par la voyelle : remplacé par le duel `لَا طَالِبَانِ فِي الْفَصْلِ`.

## Choix faits

- **Pas de PDF, pas de matn nouveau** : aucun passage du matn n'est recréé en carte (règle des cartes `p:` : « jamais deux cartes qui disent la même chose »).
- **Nouveau dans l'application** : rien (aucun code).
- Les notions qui n'ont pas d'activité de rappel propre sont revues par les questions des chapitres d'origine et à l'examen final (`docs/sources-quiz-ajroumiya.md`).
