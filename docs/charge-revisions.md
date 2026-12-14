# Charge de révision : calculs et proposition de plafond (14 décembre, rien n'est codé)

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

## Proposition

1. **Réglage « Temps de révision par jour »** : 5, 10, 15, 20 ou 30 minutes (défaut proposé : 10 ou 15).
2. Compté avec le **temps réellement passé** en révision (vocabulaire et grammaire), déjà mesuré par
   `StudyTimeStore` ; une séance commencée se termine normalement (dépassement d'au plus une séance).
3. Les cartes les plus menacées passent d'abord (c'est déjà l'ordre de l'app) ; le surplus attend sans être
   affiché : l'onglet Réviser montre « Révisions du jour : N mots », puis « Révisions du jour terminées ».
4. Une fois le temps atteint : à décider (strict, ou lien discret « continuer quand même »).
5. Si le retard dure (gros apprenant), un conseil doux : « Tu apprends beaucoup en ce moment : 15 minutes de
   révision t'aideraient à tout retenir. »

Conséquences sur les badges : « Grande révision » (100 cartes en une séance, plus de 20 minutes) contredit le
plafond ; « Plus rien à réviser » deviendrait « Révisions du jour terminées ». Les mots deviennent « solides »
plus vite que prévu (environ 2 200 au bout d'un an à 25 min de leçons par jour) : seuils de maîtrise à relever.
