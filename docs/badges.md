# Badges — plan (bêta 1, rien n'est codé)

> **À rappeler à l'utilisateur** : il aime l'idée, mais veut la reprendre plus tard. Ce document est la base de la
> discussion ; les décisions attendues sont en § 9. Rien ne sera construit avant son feu vert.

## 1. Pourquoi des badges

Les XP ont été retirés parce qu'ils ne menaient à rien. Les badges répondent à ce manque sans refaire le même
piège : chacun **dit quelque chose de vrai sur le parcours** (« 30 jours de suite », « le tome 1 est validé »,
« 500 mots solides ») et reste pour toujours. Ils donnent un but à court terme (le prochain palier d'une série) et à
long terme (valider les quatre tomes), sans rien verrouiller ni classer les élèves entre eux (l'app est hors ligne).

Principes à respecter :
- **Un badge gagné n'est jamais retiré** (même si la série retombe à zéro ou si un mot est oublié).
- **Pas de culpabilité** : aucun badge ne punit, aucun message du genre « tu as perdu… ».
- **Pas de badge qui pousse à bâcler** : rien pour la vitesse ou le nombre de séances faites à la va-vite ; on
  récompense la régularité, la maîtrise (mots et points « solides » selon la révision espacée) et l'avancement.
- **Rien d'invasif** : aucune donnée envoyée nulle part, pas de partage en ligne (pas d'Internet).
- **Humble** : le ton reste celui de l'app (tu, français simple), sans rien de religieux ni de compétitif.

## 2. Ce que l'app sait déjà mesurer (sans rien ajouter)

| Donnée | Où | Sert à |
|---|---|---|
| Séances terminées, avec date, score, réussite, bonnes réponses du premier coup | table `activity_result` | séries, volume, perfection |
| Séances de révision (identifiant `revision:…`) | même table | série des révisions |
| Séries de jours (en cours, meilleure) | `ActivityStats` (leçons, révisions) | badges de régularité |
| Solidité de chaque mot et de chaque point de grammaire | cartes FSRS (`Mastery`) | badges de maîtrise |
| Avancement par cours, examen final réussi (« cours validé ») | `CourseProgress` | badges de parcours |
| Temps d'étude par jour et par sorte | `StudyTimeStore` | badges de temps |
| Heure de fin d'une séance | `finished_at` | badges d'habitude (facultatifs) |

**Pas encore enregistré** (à ajouter seulement si on veut le badge correspondant) : le meilleur enchaînement de
bonnes réponses d'une séance (`bestCombo`, calculé mais pas stocké), la note des défis chiffrée au-delà de `score`.

## 3. Les familles de badges

Un badge de famille a **plusieurs paliers** (bronze, argent, or, puis éventuellement platine) : on garde une seule
médaille par famille qui « monte », comme chez Duolingo, plutôt que des dizaines de médailles séparées.

Ordres de grandeur du contenu (pour caler les seuils) : environ 3 250 mots, 1 450 points de grammaire,
7 cours (4 tomes de Médine, 3 cours bonus), 139 chapitres dans les tomes, plus de 200 heures de leçons.

### A. Régularité (la plus importante : c'est elle qu'on veut encourager)
| Famille | Paliers (jours d'affilée) | Source |
|---|---|---|
| 🔥 **Série de leçons** | 3 · 7 · 14 · 30 · 60 · 100 · 200 · 365 | meilleure série des leçons |
| 🔁 **Série de révisions** | 3 · 7 · 14 · 30 · 60 · 100 · 200 · 365 | meilleure série des révisions |
| **Les deux à la fois** (unique) | une leçon **et** une révision chaque jour pendant 7 jours (puis 30) | jours communs aux deux séries |
| **Bon retour** (unique, sans culpabilité) | reprendre après une pause d'au moins 7 jours | écart entre deux séances |
| **Jours d'étude** | 10 · 30 · 100 · 200 · 365 jours au total (même non consécutifs) | nombre de jours actifs |

Les jours non consécutifs comptent dans « Jours d'étude » : une façon de valoriser quelqu'un dont la série a été
rompue, sans le décourager.

### B. Parcours (l'avancement dans les cours)
| Badge | Condition |
|---|---|
| **Premier pas** (unique) | première leçon terminée |
| **Chapitres** | 1 · 10 · 25 · 50 · 100 chapitres terminés (tous cours confondus) |
| **Moitié du tome N** (4 badges) | 50 % des activités du tome N terminées |
| **Tome N terminé** (4 badges) | toutes les activités du tome N faites |
| **Tome N validé** (4 badges) | examen final du tome N réussi (le « cours validé » existant) |
| **Cours bonus validé** (3 badges) | `sarf-1`, `ajroumiya`, `sarf-2` : examen final réussi |
| **Médine, jusqu'au bout** (unique, grand badge) | les quatre tomes validés |
| **Au-delà des tomes** (unique) | les trois cours bonus validés |

Chaque badge « tome » réutilise l'icône du cours (`CourseBadge`) : pas de dessin nouveau à faire pour eux.

### C. Maîtrise (ce que la mémoire retient vraiment)
| Famille | Paliers | Source |
|---|---|---|
| **Mots solides** | 25 · 100 · 250 · 500 · 1 000 · 2 000 | mots au niveau « solide » en révision |
| **Points de grammaire solides** | 10 · 50 · 150 · 400 · 800 | points de grammaire au niveau « solide » |
| **Premier mot revu** (unique) | première carte révisée | cartes de révision |

Les cartes peuvent redescendre quand on oublie : le badge, lui, reste acquis dès que le seuil a été atteint
une fois (on garde le plus haut nombre jamais atteint).

### D. Pratique (le volume, sans pousser à la course)
| Famille | Paliers | Source |
|---|---|---|
| **Temps d'étude** | 1 h · 5 h · 10 h · 25 h · 50 h · 100 h · 200 h | `StudyTimeStore` |
| **Séances de révision** | 5 · 25 · 100 · 300 | séances `revision:` terminées |
| **Leçons terminées** | 10 · 50 · 150 · 400 · 1 000 | activités distinctes réussies |

### E. Excellence (peu nombreux, pour le plaisir)
| Badge | Condition |
|---|---|
| **Sans faute** (3 paliers) | 1 · 10 · 50 leçons finies avec 100 % de bonnes réponses du premier coup |
| **Examen brillant** | un examen final réussi avec au moins 16/20 ; puis 20/20 |
| **Enchaînement** (3 paliers) | 10 · 25 · 50 bonnes réponses d'affilée dans une séance — **demande d'enregistrer `bestCombo`** |

### F. Découverte (petits plaisirs, un seul palier chacun)
| Badge | Condition |
|---|---|
| **Première écoute** | première compréhension orale terminée ; **Oreille attentive** : les 10 écoutes |
| **Premier dialogue** | premier dialogue terminé |
| **Premier défi** | premier défi noté réussi (quiz / test) |
| **Lève-tôt** · **Oiseau de nuit** | une séance terminée avant 7 h / après 22 h (facultatifs) |

### G. Secrets (facultatifs, révélés quand on les gagne)
Deux ou trois, juste pour la surprise (par exemple « Le jour de l'an » : une séance le 1er janvier). À décider à la fin.

**Total** : une quinzaine de familles à paliers (≈ 70 paliers) et une trentaine de badges uniques.
C'est volontairement beaucoup à regarder mais peu à gérer : tout est un seuil sur un nombre déjà connu.

## 4. Comment ça marche techniquement (esquisse)

- **`core/`** (Kotlin pur, testé, portable iOS) : `BadgeCatalog` (la liste : identifiant stable, famille, palier,
  seuil, nom, description) et `BadgeEvaluator` (reçoit un `BadgeStats` — nombres déjà calculés — et rend les
  badges mérités). Aucun accès à la base : facile à tester.
- **`app/`** : calcule `BadgeStats` à partir de la base de progression, des cartes de révision et du temps
  d'étude ; **mémorise les badges obtenus** (identifiant → jour) dans un petit fichier de réglages « badges » (comme
  `StudyTimeStore`), jamais renommés ni retirés ; évalue après chaque séance et au lancement.
- **Sauvegarde** : les badges obtenus entrent dans l'export / l'import de la progression (champ facultatif, comme
  `studyTime`) et sont effacés par « tout remettre à zéro ». Aucun changement de la base Room.
- **Rattrapage** : au premier lancement avec les badges, on évalue tout l'historique d'un coup : les élèves qui ont
  déjà du parcours reçoivent leurs badges d'un seul message (« Tu as déjà gagné N badges »).
- **Identifiants stables** : `serie-lecons-30`, `tome-1-valide`… (comme les ids des leçons : jamais réutilisés).

## 5. Ce qu'on voit à l'écran

1. **Fin de séance** : si un badge vient d'être gagné, une carte « Nouveau badge ! » avec une petite animation
   (confettis déjà existants, son de réussite) et le nom du badge.
2. **« Mes badges »** : une grille (médaille, nom, palier), les non gagnés en gris avec la condition (« 30 jours de
   suite »), les secrets en « ? ». **Accès (décidé le 14 décembre)** : un bouton « Mes badges » dans la barre du
   haut de l'écran Apprendre, **à la place du drapeau « Signaler un problème »**, qui est retiré de cet écran (il
   reste dans chaque séance, barre du haut du lecteur, et dans Paramètres). Aussi depuis la carte « Nouveau badge ! »
   de fin de séance.
3. **Prochain palier** : sous chaque série, une petite barre « encore 4 jours pour le badge 14 jours » : l'objectif
   à court terme que les XP ne donnaient pas.
4. **Notification facultative** (plus tard) : « Plus qu'un jour pour ton badge de 14 jours » — avec les rappels déjà
   réglables.

## 6. Dessin

Médailles dessinées dans le code (cercle, anneau bronze / argent / or, symbole au centre : 🔥 🔁 📖 🧠 ⏳ 🏆, ou le
lām de Loura pour les grands badges), dans la palette verte et dorée de l'app : pas de nouvelle image à fournir ni
de licence à citer. Un badge gagné brille ; un badge verrouillé est gris. Thème clair et sombre.

## 7. Nom des badges

En français simple (« Série de 7 jours », « 100 mots solides », « Tome 1 validé »). Une **touche d'arabe** par
famille est possible (un mot vocalisé, comme `{ar|مُثَابِرٌ}`), mais **chaque mot serait à vérifier lettre par
lettre** (règle n° 1 du projet) : à décider, et à faire relire avant publication.

## 8. Phases proposées

1. **Catalogue et évaluateur** dans `core/` + tests (aucun changement visible).
2. **Mémoire des badges** + rattrapage + export / import.
3. **Écran « Mes badges »** + carte de fin de séance (régularité, parcours, maîtrise, pratique).
4. **Le reste** (excellence, découverte, secrets), selon les retours des testeurs.

## 9. Décisions attendues de l'utilisateur

1. Famille à **paliers** (une médaille qui monte) ou **badges séparés** ? (recommandé : paliers)
2. Quelles familles garder au départ ? (recommandé : A, B, C, D ; E, F, G plus tard)
3. **Noms en arabe** : oui (avec relecture) ou français seulement ?
4. **Badges secrets** : oui ou non ?
5. Le **rattrapage** pour les élèves qui ont déjà du parcours : oui (recommandé).
6. ~~**Où les voir**~~ : **décidé le 14 décembre** : bouton dans la barre du haut d'Apprendre, à la place du drapeau
   « Signaler un problème » (voir § 5).
7. Ajouter l'enregistrement du **meilleur enchaînement** (nécessaire pour les badges « Enchaînement ») ?
