# Charge de révision : calculs et bloc de révision du jour (14 décembre, rien n'est codé)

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

- **Vocabulaire** : chaque jour, un **bloc de 15 minutes au plus**, calculé par l'app (aucun réglage) : les mots
  à revoir aujourd'hui, **les plus menacés d'oubli d'abord**, jusqu'à environ 15 minutes estimées (temps de chaque
  exercice selon `TimeEstimate`, selon la solidité du mot : reconnaître, retrouver ou écrire ; plus une marge pour
  les erreurs). Cela fait environ 60 mots (de 45 à 90 selon les exercices). Le bloc se fait en séances de 8, 12
  ou 20 mots, comme aujourd'hui.
- **Le reste passe au lendemain**, où il est de nouveau trié : les plus menacés d'abord.
- **Bouton « Réviser les autres mots du jour »** : il n'apparaît que lorsque le bloc est fini **et** qu'il reste
  des mots à revoir aujourd'hui ; il permet de continuer autant qu'on veut. On peut quitter à tout moment.
- **Grammaire** : même principe, bloc de **10 minutes au plus**, séparé du vocabulaire.
- Simulation (25 min de leçons par jour) : la personne régulière ne dépasse presque jamais 15 minutes de
  vocabulaire, le bloc ne la gêne pas ; il protège surtout après une pause et ceux qui étudient beaucoup.

## Décision de l'utilisateur (14 décembre) : un bloc du jour, sans réglage

- **Vocabulaire** : chaque jour, un **bloc de 15 minutes au plus**, calculé par l'app (aucun réglage) : les mots
  à revoir aujourd'hui, **les plus menacés d'oubli d'abord**, jusqu'à environ 15 minutes estimées (temps de chaque
  exercice selon `TimeEstimate` et la solidité du mot : reconnaître, retrouver ou écrire ; plus une marge pour
  les erreurs). Cela fait environ 60 mots (de 45 à 90 selon les exercices). Le bloc se fait en séances de 8, 12
  ou 20 mots, comme aujourd'hui.
- **Le reste passe au lendemain**, où il est de nouveau trié : les plus menacés d'abord.
- **Bouton « Réviser les autres mots du jour »** : il n'apparaît que lorsque le bloc est fini **et** qu'il reste
  des mots à revoir aujourd'hui ; il permet de continuer autant qu'on veut. On peut quitter à tout moment.
- **Grammaire** : même principe, bloc de **10 minutes au plus**, séparé du vocabulaire.
- Simulation (25 min de leçons par jour) : la personne régulière ne dépasse presque jamais 15 minutes de
  vocabulaire, le bloc ne la gêne pas ; il protège surtout après une pause et ceux qui étudient beaucoup.

## Proposition de détail (à valider)

1. **Enregistrer chaque réponse tout de suite** : aujourd'hui, les notes d'une séance de révision ne sont
   enregistrées qu'à la fin ; si on quitte en cours de route, la séance ne compte pas. Pour quitter « comme
   Anki », chaque mot doit compter dès qu'il est répondu.
2. **Grammaire du jour en révisions courtes** : aujourd'hui, une révision de grammaire porte sur un point, avec
   jusqu'à 8 exercices (environ 2 minutes). Avec 1 456 points, revoir tous les points dus prendrait 20 à 30
   minutes par jour dès le 6e mois (25 min de leçons) ; avec un bloc de 10 minutes, il n'en passerait que 5, le
   retard grossirait sans fin et les points « solides » retomberaient (environ 125 au bout d'un an au lieu de
   1 000). Avec **3 exercices par point (environ 45 secondes)**, le bloc de 10 minutes couvre environ 13 points :
   presque aucun retard pour une personne régulière, et presque autant de points solides que sans limite (918 au
   bout d'un an au lieu de 998). La révision complète d'un point (8 exercices et le rappel de la règle) reste
   possible en le choisissant dans la liste, et pour un point fragile.

## Ancienne proposition (refusée)

Un réglage « Temps de révision par jour » (5 à 30 minutes) : refusé, trop de réglages pour l'utilisateur.
