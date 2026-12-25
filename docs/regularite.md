# « Ma régularité » : la petite fenêtre et l'écran « Voir plus »

**État (25 décembre) : fait.** L'utilisateur a choisi la page d'écriture (les traits) plutôt qu'un calendrier de cases vertes. La maquette qui a servi à
choisir, avec les deux dessins : `docs/maquettes/regularite/index.html` (chiffres d'exemple).

## Ce que l'utilisateur a demandé

- Dans la petite fenêtre : un compte « Ce mois » sous « Cette semaine » ; un petit bouton « Voir plus » à la place de « Fermer » ; une croix en
  haut à droite pour fermer.
- « Voir plus » ouvre un écran à part (pas un onglet du menu), consacré à la régularité.
- Y penser aussi au temps passé dans la révision.

## Ce que l'app sait déjà

Rien de nouveau à enregistrer : pas de migration, pas de changement dans la sauvegarde.

| Donnée | Où | Depuis |
|---|---|---|
| Temps par jour, séparé en leçons, vocabulaire, grammaire et conjugaison | `StudyTimeStore` | 12 décembre (conjugaison : 22 décembre) |
| Leçons, défis et révisions terminés, avec leur date | table `activity_result` | le début |
| Mots et règles révisés, jour par jour | table `review_log` | le début des révisions |

Jusqu'à la fin de décembre, « Ce mois » sera donc égal au temps total. Le 12 décembre, l'utilisateur avait préféré ne pas voir le détail par sorte dans la
petite fenêtre : il n'apparaît que dans l'écran « Voir plus ».

## La petite fenêtre (`StatsDialog`, `ui/home/StatsViews.kt`)

- Croix en haut à droite, comme la fenêtre d'un badge (`BadgeDialog`) ; « Voir plus » (`QuietButton`) en bas à droite.
- « Temps d'étude » : aujourd'hui, cette semaine, ce mois (depuis le 1er), et le total.
- Depuis Réviser, la même partie, « Temps de révision » : vocabulaire, grammaire et conjugaison réunis.
- « Jours d'étude » devient « Jours de leçons » ou « Jours de révision » : c'est ce que la fenêtre compte, et l'écran compte les deux ensemble.

## L'écran « Voir plus »

1. **Jours d'affilée** : la série des leçons et celle des révisions côte à côte, chacune avec son record.
2. **Le mois** (flèches pour changer de mois) : temps total, « 22 jours sur 25 », puis **la page d'écriture** : une ligne par semaine, un trait de calame par
   jour, vert pour les leçons, la pointe dorée pour la révision (le bec du logo), d'autant plus haut que l'on a étudié longtemps. Les jours qui se suivent
   sont liés sur la ligne, comme les lettres d'un mot arabe ; un jour manqué coupe la ligne. Au bout, le temps de la semaine. Dessous, le temps des leçons
   et celui de la révision, avec son détail.
3. **Depuis le début** : temps d'étude, jours d'étude, plus longue journée.
4. **Toucher un jour** : sa fiche monte du bas (date, temps, leçons terminées, révision par module).

## Règles

- Un jour compte dès qu'une leçon, un défi ou une révision est terminé : la règle des séries (`ActivityStats`). Du temps passé sans rien terminer se voit
  (le trait), mais ne lie pas la ligne et ne compte pas dans « 22 jours sur 25 ».
- Un jour d'avant le compteur de temps garde un petit trait, sans durée ; jamais « 0 min ».
- Les semaines sont entières (les jours du mois voisin en pâle) : le temps d'une ligne est celui de « Cette semaine ».
- La plus longue journée du mois donne la hauteur d'un trait plein (30 minutes au moins) ; un trait a toujours une hauteur minimale.
- Le premier mois compte à partir du premier jour d'utilisation. Aujourd'hui n'entre dans les jours passés qu'une fois étudié : le matin,
  « 21 jours sur 24 », et non « sur 25 » (comme la série, qui attend la fin de la journée).
- Les minutes affichées s'additionnent toujours juste, et la petite fenêtre dit la même chose que l'écran : le total et la révision sont arrondis
  au-dessous, les leçons prennent le reste (`StudyMinutes`) ; le détail de la révision se partage ses minutes (`splitMinutes`).
- Quelques secondes dans une leçon (moins d'une minute, sans la finir) ne laissent pas de trace.
- Mêmes couleurs de jour et de nuit ; chaque jour se lit aussi au lecteur d'écran (« mardi 22 décembre : leçons 27 min, révision 19 min »).
- Sans aucune leçon, la page est vide : « Ta première leçon s'écrira ici. »
- La page s'écrit à l'ouverture et à chaque changement de mois : le calame suit la ligne en moins d'une seconde, les traits montent derrière lui.

## Le code

- `core/…/engine/Regularity.kt` (testé, sans `java.time`) : `Regularity` (tous les jours), `RegularityMonth` (semaines entières, jours comptés, temps),
  `RegularityDay` ; `StudyTime.kt` : `StudyTotals` (aujourd'hui, cette semaine, ce mois ; tout ou seulement la révision) ; `Calendar.kt` : les mois.
- `ui/regularity/RegularityScreen.kt` : l'écran et la fiche d'un jour ; `WritingPage.kt` : la page d'écriture et ses traits.
- La petite fenêtre : `StatsDialog` (`ui/home/StatsViews.kt`), ouverte depuis les leçons ou les révisions (`StatsKind`).
- `ProgressDao.activitiesOn` : ce qui a été terminé un jour donné. Une révision d'un seul point de grammaire y porte l'id de ce point.
- Contrôle : `tools/apercu-ecrans/run.sh stats regularite regularite:nuit regularite:w360:h740:f1.3`, et `regularite-vide` lancé seul.

## Laissé de côté

Comparer au mois d'avant (un mois commencé paraît toujours en retard), un objectif à régler (l'app décide, pas l'élève), les heures de la journée. Quand il y aura
plusieurs mois à montrer : une ligne de l'année, un trait par mois.
