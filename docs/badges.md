# Badges — plan (bêta 1, rien n'est codé)

> En cours de planification avec l'utilisateur (14 décembre). Décisions prises : § 1. Catalogue proposé : § 4.
> Questions encore ouvertes : § 9. Maquette des styles : `docs/maquettes/badges-styles.html`.

## 1. Décisions de l'utilisateur (14 décembre)

- **De vrais badges, un par palier** : pas une médaille qui change de couleur. Chaque famille a **7 badges**
  distincts (chacun son nom), un par niveau de rareté.
- **7 niveaux de rareté** : niveau 1 « moins bien » que le bronze (à choisir), 2 bronze, 3 argent, 4 or,
  5 à choisir (le platine ou autre chose), 6 diamant, 7 émeraude : § 3.
- **Style (décidé)** : la **pièce en métal gravée** (style A de la maquette), **la même pour les 7 niveaux** :
  pas de bord taillé ni d'éclats pour les pierres, seule la couleur change.
- **Familles retenues** : la régularité, le parcours (surtout l'examen final), la maîtrise, le nombre de
  chapitres et de leçons terminés (tous cours confondus). **Pas de badge de temps d'étude** : on ne récompense
  pas le temps pour le temps.
- **Badges secrets** : la plupart des émeraudes sont secrètes, et il y a aussi des secrets plus bas. Idée de
  l'utilisateur : valider les 7 cours de l'app.
- **Noms en français seulement.**
- **Un badge « de départ »** pour commencer l'aventure (première leçon).
- **Écran « Mes badges »** : chaque badge montre seulement son dessin et son titre. Les badges gagnés sont en
  haut, du plus rare au moins rare, puis par ordre alphabétique dans un même niveau. Les badges à gagner sont
  en bas, en gris, **du moins rare au plus rare** (puis par ordre alphabétique).
- **Fenêtre au toucher d'un badge** : ce qu'est le badge, comment on le gagne et la date d'obtention.
- **Date d'obtention** enregistrée pour chaque badge.
- **Rattrapage sans message** : les élèves qui ont déjà du parcours reçoivent en silence les badges que leurs
  données méritent.
- **Accès** : un bouton dans la barre du haut de l'écran Apprendre, **à la place du drapeau « Signaler un
  problème »**, qui est retiré de cet écran (il reste dans chaque séance et dans Paramètres).
- **Dessin** : des badges simples avec une icône simple ; idée de l'utilisateur : le badge a un reflet, l'icône
  est gravée, plus sombre et mate. Propositions de style à choisir : maquette.

## 2. Principes (inchangés)

- **Un badge gagné n'est jamais retiré** (même si la série retombe ou si un mot est oublié).
- **Pas de culpabilité** : aucun badge ne punit, aucun message « tu as perdu… ».
- **Rien qui pousse à bâcler** : rien pour la vitesse ; on récompense la régularité, la maîtrise, l'avancement
  et le soin (les badges « sans faute »).
- **Hors ligne**, sans partage, sans classement entre élèves.
- **Ton de l'app** : tu, français simple, rien de religieux ni de compétitif.

## 3. Les 7 niveaux (en discussion)

| N° | Niveau | Couleur |
|---|---|---|
| 1 | **à choisir** : fer (recommandé), bois, cuivre, étain, pierre | fer : gris foncé |
| 2 | Bronze | brun cuivré |
| 3 | Argent | gris clair |
| 4 | Or | jaune doré |
| 5 | **à choisir** : platine (idée de l'utilisateur), saphir (recommandé), améthyste, or rose, obsidienne | saphir : bleu |
| 6 | Diamant | blanc bleuté |
| 7 | Émeraude | vert (le vert de Loura) |

Toutes les pièces ont la même forme (style A) ; seule la couleur change. Le platine est presque blanc, comme
l'argent et le diamant : trois pièces difficiles à distinguer, d'où la recommandation du saphir. Pas de rubis :
dans l'app, le rouge veut dire « mauvaise réponse ». Comparaison : maquette, § 1 à 3.

## 4. Le catalogue (proposition : 88 badges, dont 18 secrets)

Ordres de grandeur du contenu : 7 cours, 144 chapitres (plus 39 défis et 7 examens finaux), 2 672 activités,
environ 3 250 mots et 1 450 points de grammaire, 10 compréhensions orales.

### 4.1 Dix familles de 7 badges (70 badges)

Le 7e badge (émeraude) de chaque famille est **secret**.

| Famille | Icône | Seuils (niveaux 1 → 7) | Noms (niveaux 1 → 7) |
|---|---|---|---|
| **Série de leçons** (jours d'affilée avec au moins une leçon) | flamme | 3 · 7 · 15 · 30 · 90 · 180 · 365 jours | Étincelle · Braise · Feu de camp · Flambeau · Brasier · Grand feu · Flamme éternelle |
| **Série de révisions** (jours d'affilée avec une révision) | goutte | 3 · 7 · 15 · 30 · 90 · 180 · 365 jours | Goutte d'eau · Source · Ruisseau · Rivière · Fleuve · Mer · Océan |
| **Les deux ailes** (jours d'affilée avec une leçon **et** une révision) | oiseau | 3 · 7 · 15 · 30 · 90 · 180 · 365 jours | Oisillon · Moineau · Hirondelle · Colombe · Faucon · Aigle · Phénix |
| **Jours d'étude** (au total, même pas d'affilée) | palmier | 10 · 25 · 50 · 100 · 200 · 365 · 500 jours | Graine · Pousse · Jeune palmier · Palmier · Palmier chargé de dattes · Palmeraie · Oasis |
| **Chapitres terminés** (tous cours confondus) | livre | 1 · 5 · 15 · 30 · 60 · 100 · tous | Feuillet · Cahier · Livre · Rayonnage · Bibliothèque · Grande bibliothèque · Maison de la sagesse |
| **Leçons terminées** (activités différentes) | plume | 10 · 50 · 150 · 400 · 800 · 1 500 · 2 500 | Crayon · Plume · Calame · Encrier · Manuscrit · Copiste · Maître calligraphe |
| **Défis réussis** (quiz notés des tomes) | bouclier | 1 · 3 · 6 · 12 · 20 · 30 · tous (39) | Premier défi · Courageux · Audacieux · Intrépide · Vaillant · Champion · Invaincu |
| **Mots solides** (révision espacée) | bulle | 25 · 100 · 250 · 500 · 1 000 · 2 000 · 3 000 | Premiers mots · Petit lexique · Carnet bien rempli · Dictionnaire de poche · Mille mots · Grand dictionnaire · Trésor des mots |
| **Grammaire solide** (points au niveau « solide ») | colonne | 10 · 50 · 150 · 300 · 600 · 1 000 · 1 400 | Première pierre · Fondations · Murs · Toit · Maison · Palais · Citadelle |
| **Sans faute** (leçons finies avec 100 % du premier coup) | cible | 1 · 5 · 15 · 30 · 60 · 100 · 200 | Dans le mille · Main sûre · Œil vif · Tireur d'élite · Archer · Maître archer · Sans faille |

« Tous » (chapitres, défis) : tous ceux de l'app au moment du calcul ; si des chapitres sont ajoutés plus tard,
celui qui a déjà le badge le garde.

### 4.2 Badges uniques (18 badges)

| Badge | Niveau | Condition | Secret |
|---|---|---|---|
| **Le début de l'aventure** | Bronze | première leçon terminée | |
| **Tome 1 validé** | Or | examen final du tome 1 réussi | |
| **Tome 2 validé** | Saphir | examen final du tome 2 réussi | |
| **Tome 3 validé** | Améthyste | examen final du tome 3 réussi | |
| **Tome 4 validé** | Diamant | examen final du tome 4 réussi | |
| **Morphologie 1 validée** | Saphir | examen final de `sarf-1` réussi | |
| **Al-Ajroumiya validée** | Améthyste | examen final d'`ajroumiya` réussi | |
| **Morphologie 2 validée** | Améthyste | examen final de `sarf-2` réussi | |
| **Médine jusqu'au bout** | Émeraude | les quatre tomes validés | |
| **Tout Loura** | Émeraude | les sept cours validés (idée de l'utilisateur) | oui |
| **Belle note** | Saphir | un examen final réussi avec au moins 16/20 | |
| **Examen parfait** | Diamant | 20/20 à un examen final | oui |
| **Lève-tôt** | Bronze | une séance terminée entre 4 h et 7 h | oui |
| **Oiseau de nuit** | Bronze | une séance terminée entre 23 h et 4 h | oui |
| **Bonne année** | Argent | une séance le 1er janvier | oui |
| **Content de te revoir** | Argent | reprendre après au moins 30 jours sans séance | oui |
| **Oreille attentive** | Saphir | les 10 compréhensions orales terminées | oui |
| **Un an avec Loura** | Diamant | une séance au moins 365 jours après la toute première | oui |

Les badges « validé » reprennent l'icône du cours (`CourseBadge`, déjà dessinée).

## 5. Ce que l'app sait déjà mesurer

| Donnée | Où | Sert à |
|---|---|---|
| Séances terminées, avec date et heure, score, réussite, bonnes réponses du premier coup | table `activity_result` | séries, jours, chapitres, leçons, défis, examens, sans faute, secrets d'heure et de date |
| Séances de révision (identifiant `revision:…`) | même table | séries de révisions |
| Solidité de chaque mot et de chaque point de grammaire | cartes FSRS (`Mastery`), journal `review_log` | maîtrise |
| Cours validé (examen final réussi) | `CourseProgress` | parcours |

Rien à ajouter à la base Room.

## 6. Technique (esquisse)

- **`core/`** (Kotlin pur, testé, portable iOS) : `BadgeCatalog` (identifiant stable, famille, niveau, seuil,
  nom, description, secret) et `BadgeEvaluator` : il reçoit l'historique déjà lu (jours, séances, scores) et
  rend, pour chaque badge mérité, **la date où il a été mérité**. Aucun accès à la base : facile à tester.
- **`app/`** : mémorise les badges obtenus (identifiant → date) dans un petit fichier de réglages « badges »,
  jamais renommés ni retirés ; évalue après chaque séance et au lancement.
- **Rattrapage silencieux** : au premier lancement, on évalue tout l'historique. La date est **retrouvée dans
  l'historique** quand c'est possible (le jour où la série a atteint 15 jours, le jour du 30e chapitre…). Pour les
  badges de maîtrise, la solidité passée d'une carte n'est pas fiable à reconstituer : date du rattrapage.
- **Sauvegarde** : les badges entrent dans l'export / l'import (champ facultatif) et sont effacés par « tout
  remettre à zéro ».
- **Identifiants stables** : `serie-lecons-7`, `tome-1-valide`… (jamais réutilisés).

## 7. À l'écran

1. **Barre du haut d'Apprendre** : bouton « Mes badges » à la place du drapeau.
2. **« Mes badges »** : grille (dessin + titre), gagnés puis à gagner (ordre : § 1), compteur « 9 / 88 ».
3. **Fenêtre d'un badge** : grand dessin, titre, niveau (« Or · niveau 3 sur 7 »), explication, date
   d'obtention. Badge à gagner : la condition et ce qu'il reste (« encore 4 jours »). Badge secret pas encore
   gagné : « Badge secret : continue, tu le découvriras en chemin. »
4. **Fin de séance** : carte « Nouveau badge ! » (confettis, son) quand un badge vient d'être gagné (pas lors du
   rattrapage).

## 8. Dessin

Badges dessinés dans le code (pas d'image à fournir ni de licence). **Style choisi : la pièce en métal gravée**
(reflet en diagonale sur le métal, icône creusée, plus sombre et mate), identique pour les 7 niveaux. États
« pas encore gagné » (gris, sans reflet) et « secret » (point d'interrogation). Thème clair et sombre.

## 9. Questions ouvertes

1. ~~Le style~~ : décidé, la pièce gravée pour tous.
2. Les **niveaux 1 et 5** (§ 3) ?
3. Dans une famille, **la même icône pour les 7 badges** (seule la matière change) ou **une icône qui évolue**
   avec le nom (étincelle → braise → feu de camp…) ? La seconde est plus belle mais demande 70 dessins.
4. Le **catalogue** (§ 4) : familles, seuils, noms, badges secrets à garder, enlever ou changer ?
5. Garder la carte **« Nouveau badge ! »** en fin de séance ?
