# Charge de révision : calculs et bloc de révision du jour (codé le 15 décembre)

Demande de l'utilisateur : quand il y a beaucoup de mots à revoir, l'élève ne doit jamais passer plus d'un
certain temps par jour en révision (fatigue). Calculs : `tools/simulation_revisions.py` (FSRS-5 de l'app).

## Ce que fait l'app aujourd'hui

- Chaque mot présenté dans une leçon devient une carte, sans limite par jour (environ 15,7 mots par heure de
  leçon). Chaque leçon de grammaire devient un point de grammaire.
- Une séance de vocabulaire prend 8, 12 ou 20 cartes (réglage), les dues d'abord ; on peut en enchaîner autant
  qu'on veut. Rien ne limite le temps de révision du jour ; l'onglet Réviser affiche tout ce qui est dû.

## Résultats (vocabulaire seul, toutes les cartes dues revues chaque jour)

| Leçons par jour | Mots nouveaux par jour | Révision, 1er mois | 3e mois | 6e mois | Pic |
|---|---|---|---|---|---|
| 10 min | 2,6 | 1 min | 2,5 min | 3,5 min | 7 min |
| 25 min | 6,5 | 2 min | 6 min | 9 min | 17 min |
| 45 min | 11,8 | 4 min | 11 min | 16 min | 23 min |
| 60 min | 15,7 | 5,5 min | 15 min | 21 min | 28 min |
| 90 min | 23,6 | 8 min | 22 min | 21 min | 33 min |

La charge monte pendant les premiers mois puis se stabilise ; elle redescend quand il n'y a plus de mots
nouveaux (fin des cours). À peu près : **minutes de révision ≈ un tiers des minutes de leçon** au bout de
quelques mois. Plus la grammaire, choisie par l'élève (une séance ≈ 2 à 3 min).

**Après une pause de deux semaines** (25 min de leçons par jour) : 263 cartes dues le jour du retour, soit
environ 73 minutes pour tout rattraper. C'est le vrai risque de fatigue (et de découragement devant le compteur).

## Effet d'un plafond (les cartes les plus menacées d'abord, le reste attend)

| Leçons | Plafond | Retard au pire | Mémoire moyenne au 6e mois |
|---|---|---|---|
| 25 min | aucun | 0 | — |
| 25 min | 10 min | 52 cartes (fin d'année) | quasi inchangée |
| 60 min | aucun | 0 | 96 % |
| 60 min | 15 min | 554 cartes | 94 % |
| 60 min | 10 min | 1 476 cartes | 89 % |

Après la pause de deux semaines, avec 10 min par jour : le retard de 263 cartes se résorbe en deux à trois
semaines, sans jamais dépasser 10 minutes.

Limiter aussi les mots nouveaux qui entrent en révision (8 par jour, par exemple) réduit le retard mais laisse
des centaines de mots « en attente » pour les gros apprenants : plus compliqué à comprendre, non retenu.

## Décision de l'utilisateur (14 décembre) : un bloc du jour, sans réglage

- **Vocabulaire : 12 minutes au plus par jour.** L'app prépare chaque jour le bloc, sans aucun réglage : les mots
  à revoir aujourd'hui, **les plus menacés d'oubli d'abord**, jusqu'à environ 12 minutes estimées (temps de chaque
  exercice selon `TimeEstimate` et la solidité du mot : reconnaître 10 s, écrire 25 s, plus 8 s par erreur
  prévue). Cela fait **environ 50 mots** (de 36, si tout s'écrit, à 72, si tout se reconnaît). Le bloc se fait en
  séances de 8, 12 ou 20 mots, comme aujourd'hui ; on peut quitter à tout moment.
- **Grammaire : 8 minutes au plus par jour**, séparée du vocabulaire, en **révisions courtes** : 2 exercices
  par point (environ 30 secondes), soit **environ 16 points par jour**. Un point fragile (« à travailler ») a
  droit à la révision complète (rappel de la règle et 8 exercices, environ 2 minutes), dans le même bloc.
- **Le reste passe au lendemain**, de nouveau trié du plus menacé au moins menacé.
- **Pour continuer** : quand le bloc est fini **et** qu'il reste des mots (ou des points) à revoir aujourd'hui,
  un **simple lien vert** apparaît sous la carte « Révisions du jour terminées » : « Réviser les 23 autres mots du
  jour › ». Pas un gros bouton, pas gris, sans le mot « facultatif » : on comprend qu'on peut, sans y être poussé.
  Il permet de revoir tout ce qui est prévu ce jour-là.
- **Lien vers la leçon quand un point de grammaire résiste** : un point raté en révision courte (aucune bonne
  réponse sur 2) devient fragile et revient vite en révision complète, avec le rappel de la règle. Si cette
  révision complète est elle aussi ratée (moins de la moitié de bonnes réponses), le résumé de fin propose
  « Revoir la leçon › », qui ouvre la leçon du point. Pas avant : une seule erreur ne vaut pas un retour à la
  leçon.

## Les calculs avec ces deux blocs

**Vocabulaire, 12 minutes au plus :**

| Leçons par jour | Révision au 6e mois | Jours où le lien apparaît (sur 365) | Retard au pire | Mots solides au bout d'un an (sans bloc) |
|---|---|---|---|---|
| 10 min | 3,5 min | 0 | 0 | 893 (893) |
| 25 min | 9 min | 21 | 15 mots | 2 219 (2 222) |
| 45 min | 12 min | 279 | 1 256 mots | 3 111 (3 196) |
| 60 min | 12 min | 315 | 1 723 mots | 3 138 (3 196) |

Pour une personne régulière, le bloc ne change presque rien ; pour celles qui font beaucoup de leçons, la
mémoire baisse à peine (environ 3 % de mots solides en moins au bout d'un an). Après une pause de deux semaines
(25 min de leçons par jour) : 263 mots à revoir au retour ; le bloc en prend 57 par jour et tout est rattrapé en
12 jours, sans jamais dépasser 12 minutes.

**Grammaire, 8 minutes au plus :**

| Révision courte | Leçons par jour | Retard au pire | Points solides à 6 mois / 1 an (sans bloc) |
|---|---|---|---|
| 3 exercices (45 s) | 25 min | 599 | 412 / 656 (460 / 998) |
| **2 exercices (30 s)** | 25 min | 162 | 455 / 953 (460 / 998) |
| 2 exercices (30 s) | 45 min | 911 | 530 / 1 078 (829 / 1 420) |

Avec 8 minutes, 3 exercices par point ne suffisent plus (environ 10 points par jour : le retard grossit et un
tiers des points solides est perdu) ; **2 exercices par point** gardent presque toute la grammaire d'une
personne régulière. Deux exercices notent un point plus grossièrement (2 sur 2 : bien ; 1 sur 2 : difficile ;
0 sur 2 : oublié), mais un point raté revient vite, en révision complète.

**Badges** : avec ces blocs, les seuils de maîtrise et de « Cartes révisées » restent bons (simulation à 25 min
de leçons par jour : environ 100 mots solides au bout d'un mois, 470 à 3 mois, 1 000 à 6 mois, 2 200 à un an ;
environ 50 points de grammaire solides à un mois, 200 à 3 mois, 450 à 6 mois, 950 à un an ; environ 12 000
cartes révisées en un an).

## Encore à valider

- **Enregistrer chaque réponse tout de suite** : aujourd'hui, les notes d'une séance de révision ne sont
  enregistrées qu'à la fin ; si on quitte en cours de route, la séance ne compte pas. Pour quitter « comme
  Anki », chaque mot doit compter dès qu'il est répondu.

## Ancienne proposition (refusée)

Un réglage « Temps de révision par jour » (5 à 30 minutes) : refusé, trop de réglages pour l'utilisateur.
Un premier bloc de 15 minutes de vocabulaire et 10 de grammaire : ramené à 12 et 8 minutes.

## Décisions prises par Claude (l'utilisateur lui a laissé le choix, 14 décembre)

- **2 exercices par point** de grammaire dans le bloc du jour (révision complète pour un point fragile).
- **Chaque réponse est enregistrée tout de suite** : quitter une révision ne perd rien (« Les mots déjà révisés
  sont enregistrés. »).
- Une séance de grammaire du jour enchaîne plusieurs points ; son résumé liste chaque point (✓ / ✗) et propose
  « Revoir la leçon › » pour un point raté deux fois de suite.
- Maquettes en captures d'écran : `docs/maquettes/revisions/revision-1.png` à `-7.png`
  (source `docs/maquettes/revisions-bloc-du-jour.html`).

## Ce qui est codé (15 décembre)

- `core` : `ReviewPlanner.vocabularyBlock` / `grammarBlock` (le bloc du jour, `dailyBlock`), `vocabularyCost` /
  `grammarCost` (durées estimées), `grammarDailySession` (plusieurs points, révision courte de
  `SHORT_GRAMMAR_EXERCISES` exercices ou complète pour un point fragile), `ReviewRules.gradeForShort` ; tests dans
  `ReviewTest.kt`.
- `app` : `DailyReviewStore` (fichier « revision_du_jour » : le bloc choisi la première fois dans la journée, gardé
  jusqu'au lendemain, effacé par un import ou une remise à zéro) et `ui/review/DailyReview.kt` ; l'onglet Réviser
  affiche le bloc (« Révisions du jour : N mots », « Environ M minutes. », puis « Révisions du jour terminées ») et,
  quand il est fini et qu'il reste des mots dus, le lien discret « Réviser les N autres mots du jour › »
  (`ReviewKind.EXTRA`) ; même chose pour la grammaire (« Grammaire du jour : N points ») ; un point choisi dans la
  liste garde sa révision complète.
- Chaque réponse est enregistrée tout de suite (`PlayerViewModel.onAnswered`) : quitter une révision ne perd rien
  (« Ce que tu as déjà révisé est enregistré. ») ; un point de grammaire est noté dès que ses exercices sont faits.
- Fin d'une révision de grammaire : la liste des points (✓ / ✗) et « Revoir la leçon › » sous un point raté deux
  fois de suite.

## « Tout réviser » : une seule séance pour les trois modules (demande de l'utilisateur, 23 décembre)

Sa crainte : on arrive dans Réviser sur Vocabulaire, on appuie sur le gros bouton, on finit… et l'on croit avoir tout révisé, alors
qu'il reste la grammaire et la conjugaison.

- **Le grand bouton « Tout réviser »** (il s'appelait « Réviser maintenant ») est le même sur les trois onglets et révise **tout ce qui
  reste des trois blocs du jour** (12 + 8 + 5 minutes au plus), questions mélangées. Il disparaît quand il ne reste rien.
- **Avant la séance, une fiche monte du bas** : « Révisions du jour », « Questions mélangées, environ N minutes. », une ligne par module
  qui a encore quelque chose (46 mots, 11 points, 5 formes), « Commencer ». Rien de plus : on la comprend vite avec l'habitude.
- **Chaque onglet garde sa révision à lui**, dans son bandeau vert (« Réviser les mots », « Réviser la grammaire », « Réviser la
  conjugaison ») ; les listes choisies (« À travailler », favoris…) aussi. Un module fini rappelle ce qui reste ailleurs : « Il reste la
  grammaire et la conjugaison. »
- **Le mélange** (`ReviewMix`, `core/review`) : chaque suite garde son ordre et s'étale du début à la fin, avec une part de hasard. Le
  rappel d'une règle fragile reste collé à sa première question. Les mots passent par vagues de 12, les plus menacés d'oubli d'abord. Les
  deux jeux de conjugaison (trier, Mémory), qui ne notent rien, n'y sont pas.
- **Comme dans Anki** : chaque réponse est notée tout de suite dans la répétition espacée de son module (mot, point de grammaire, forme),
  exactement comme dans les séances séparées ; une question ratée revient environ 15 questions plus loin, sans attendre la fin.
- **On peut quitter à tout moment** : ce qui est répondu est fait, le bouton reprend le reste. À partir de 10 réponses, la séance quittée
  compte dans la régularité.
- **Enregistrement** : la séance s'écrit comme trois révisions (`revision:vocabulaire`, `revision:grammaire`, `revision:conjugaison`) ;
  badges, régularité et temps d'étude comptent donc comme d'habitude, sans double compte.
- **La fin** ne montre que ce qui a été raté (« À retenir ») : mots, points de grammaire, formes.
- **Plus de réglage « Mots par séance » (25 décembre, demande de l'utilisateur : c'est l'app qui décide)** : « Réviser les mots » enchaîne
  tout ce qui reste du bloc du jour ; les autres mots du jour et les listes choisies (« À travailler », favoris…) prennent les plus
  menacés d'oubli, 12 minutes au plus (`ReviewPlanner.vocabularySession`). Comme dans « Tout réviser », une question ratée revient
  15 questions plus loin et une séance quittée compte à partir de 10 réponses.
- Mesuré ce jour-là : un point fragile prend environ 4 minutes (rappel d'une minute et 8 exercices), et non 2 ; un point en révision
  courte, 40 secondes. Le bloc de 8 minutes contient donc un ou deux points fragiles, ou une douzaine de points sûrs.
- Code : `ui/review/FullReview.kt` (fiche, composition, séance), `SessionKind.FullReview`. Contrôle : `tools/apercu-ecrans/run.sh
  tout-controle` joue des séances entières et vérifie chaque note, ce qui reste et l'historique.

## La journée va de 3 h à 3 h, et la fenêtre du jour (demandes de l'utilisateur, 31 décembre)

- **Le jour suivant commence à 3 h du matin**, dans les deux mondes : qui étudie à minuit et demi finit sa journée. Une seule règle pour tout,
  sinon l'app se contredirait : les cartes à revoir, le bloc du jour, les séries, « Ma régularité », le temps d'étude, les badges et les rappels.
  Code : `LearnerDay` (`core/.../engine/Calendar.kt`) et `learnerToday()` (`data/Today.kt`) ; ne jamais écrire `LocalDate.now()` pour le jour de l'élève.
  Les jours déjà enregistrés ne changent pas. Le badge « Oiseau de nuit » (minuit à 4 h) regarde toujours l'heure réelle.
- **La fenêtre du jour, aussi dans les cours** (`ui/review/DayReview.kt`) : à la première ouverture de la journée, quelques mots du jour écrits sur la ligne,
  ce qu'il y a à revoir et la durée (les mêmes nombres que la fiche de « Tout réviser ») ; « Réviser » lance « Tout réviser ».
- **Une seule fois par journée**, les deux mondes confondus (`Settings.greetedDay`, `rememberDayWindow`) ; jamais si rien n'est à revoir, ni si l'élève a déjà appris ou
  révisé quelque chose aujourd'hui, ni sur l'écran d'accueil de la toute première fois. Elle regarde ce que serait le bloc du jour sans le choisir : il l'est au moment de réviser.
- Contrôles : `tools/apercu-ecrans/run.sh jour jour-fait` (jamais avec les scènes `lire…`, qui gardent leurs cartes), `tools/essai-telephone/essai.py jour`.
