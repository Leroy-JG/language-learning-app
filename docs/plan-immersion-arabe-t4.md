# Plan : l'immersion en arabe du tome 4 (niveau « B2 »)

> **Statut : plan proposé, à valider par l'utilisateur** (les décisions de Claude sont au § 8). Il prolonge `docs/plan-immersion-arabe-t3.md`
> (paliers 1 à 4, faits et publiés) et les choix de `docs/sources-immersion-t3.md`. Les phrases arabes de ce document sont des **propositions** :
> elles passent par la règle n° 1 (relecteurs indépendants) avant d'entrer dans l'app.

## 1. Où en est-on (fin du tome 3)

Le tome 3 a installé quatre paliers, réglés **chapitre par chapitre** (`"immersion"` dans `chapter.json`, 0 à 4) :

| Palier | Chapitres du tome 3 | Ce qui est en arabe |
|---|---|---|
| 1 | 1 à 3 | la consigne **par défaut** de chaque type d'exercice (arabe puis français dessous) |
| 2 | 4 à 7 | consigne arabe + bouton « FR » ; consignes écrites à la main (`instructionAr`) ; titres de parties (`titleAr`) ; énoncés des questions sur les textes (`prompt.ar` + `hint`) ; défis « Quel est le sens de X ? » |
| 3 | 8 à 12 | idem + choix arabes repris du texte ; **résumé arabe** `الْخُلَاصَةُ` en fin d'astuce (bloc `resume`) pour les règles sûres |
| 4 | 13 à 17 | idem + vrai/faux arabes (`statement.ar` + `fr` derrière « FR »), mot d'encouragement arabe rare, grand défi |

Ce qui est **resté en français** à la fin du tome 3, par principe : les **astuces** (règles nouvelles, 500 environ), les **cartes de vocabulaire**
(traduction, notes, exemples), les **corrections** (`explain`), les consignes qui portent une information (un sens entre « », un indice), les
questions de grammaire sur les textes, les titres de parties qui ne sont pas un terme de grammaire.

Le chapitre 1 du tome 4 (déjà publié) a été écrit **avant** de lire ce plan : il est tout en français. Il est remis au palier 4 dans la même livraison
que ce document (§ 7).

## 2. L'objectif du tome 4

Comme un cursus **B2** d'une langue européenne (Busuu, par exemple) : l'élève lit, comprend et répond **en arabe** ; le français n'est là que
là où il est **nécessaire pour comprendre**. Le tome 4 doit s'y rendre **vite** : quatre chapitres de montée, puis l'immersion complète jusqu'à la fin du tome.

Le bon point d'appui : le **livre du professeur est lui-même entièrement en arabe**. Ses tableaux de vocabulaire donnent déjà, pour chaque mot, le
singulier, le pluriel, le **synonyme** (`مُرَادِف`) et le **contraire** (`ضِدّ`) ; ses exercices sont des consignes arabes (`أَدْخِلْ…`, `مَيِّزِ…`,
`كَيْفَ عُدِّيَتِ…`). L'app peut donc faire ce que fait un manuel B2 : définir un mot **par un autre mot arabe** plutôt que par sa traduction.

## 3. L'échelle : trois nouveaux paliers (5 à 7)

| Palier | Chapitres du tome 4 | L'élève voit |
|---|---|---|
| **4** | **1** (déjà au palier 4 du tome 3) | comme à la fin du tome 3, **plus** des questions de vocabulaire « B2 » (synonyme, contraire, pluriel) |
| **5 · Je lis les règles en arabe** | **2 et 3** | les **astuces de rappel** et les résumés en arabe d'abord, le français derrière « FR » ; une règle **nouvelle** reste en français la première fois, puis son résumé arabe ; les corrections (`explain`) commencent par une ligne arabe |
| **6 · Je comprends les mots en arabe** | **4** | les **cartes de vocabulaire** commencent par la **définition arabe** (synonyme, contraire, pluriel) ; les exercices de vocabulaire sont arabe → arabe ; la traduction française reste sur la carte (nécessaire) ; les textes sont lus avant leur traduction |
| **7 · Immersion totale** | **5 → fin du tome 4** (+ ses défis et son grand défi) | **tout est en arabe** ; le français n'apparaît d'office que dans les cas de la règle du § 4, sinon derrière « FR » |

**Chapitre de bascule : le chapitre 5.** C'est le chapitre à partir duquel l'élève n'a, d'office à l'écran, du français que lorsque c'est nécessaire.
Pourquoi 5 : un chapitre par marche (2–3 pour la lecture des règles, 4 pour les mots) laisse assez de temps pour que chaque nouveauté soit
vue, testée sur le téléphone puis relue, sans qu'on ne traîne : le tome 3 a mis 17 chapitres pour monter de 0 à 4, le tome 4 en met 4 pour monter de 4 à 7.
Si les cours de la leçon 2 ou 3 sont très denses en notions nouvelles, on peut décaler la bascule d'**un chapitre** : le plan ne change pas, seul
le champ `immersion` des chapitres se règle (aucun code).

## 4. La règle du « français nécessaire » (palier 7)

Le français **reste affiché d'office** seulement dans ces quatre cas :

1. **La traduction d'un mot nouveau** : la carte de vocabulaire montre l'arabe, la définition arabe, puis la traduction française (c'est le seul
   endroit où le français est toujours là).
2. **Une notion de grammaire vraiment nouvelle, la première fois**, quand ses termes arabes ne sont pas encore enseignés : l'explication est en
   français, suivie du **résumé arabe** ; elle ne passe à l'arabe que dans les révisions et les chapitres suivants.
3. **Un exercice dont le but est la traduction** (écrire en arabe une phrase donnée en français, comprendre le sens d'un mot que la définition arabe
   n'éclaire pas). On les limite : au palier 7, on préfère « donne le contraire », « complète avec le synonyme », « réponds en arabe ».
4. **Une consigne dont l'arabe n'est pas sûr** ou dont le sens est une information à garder (cas déjà rencontré au tome 3).

Tout le reste est en **arabe seul**, avec le français derrière « FR » : consignes, titres de parties, astuces de rappel, questions et choix sur les
textes, vrai/faux, corrections, bilans, défis. **Le bouton « FR » reste partout**, et le réglage de Paramètres permet toujours de tout remettre en
français (même principe que pour le palier 1 à 4).

## 5. Ce que l'exercice B2 ajoute (contenu)

- **Questions de vocabulaire en arabe** : `مَا مُرَادِفُ بَاهِرٍ؟`, `مَا ضِدُّ أَكْذَبَ؟`, `مَا جَمْعُ إِثْمٍ؟` (réponses prises dans le tableau du professeur ; une seule
  réponse juste dans les choix). Elles démarrent **dès le chapitre 1**, avec le mot `مُرَادِفٌ` enseigné (`ضِدٌّ`, `جَمْعٌ`, `مُفْرَدٌ` le sont déjà).
- **Réponses courtes en arabe** : `typing` en mode question (`أَجِبْ بِالْعَرَبِيَّةِ`), phrases à compléter avec un mot du texte, rangement de phrases du texte.
- **Compréhension des textes** : énoncés **et** choix en arabe (palier 5 et plus), avec une réponse unique.
- **L'analyse (`الْإِعْرَابُ`)** : consignes `أَعْرِبْ…` et réponses à choisir parmi des analyses arabes du professeur (déjà fait pour le tome 3, avec des choix arabes).
- **Les verbes d'ordre de la classe 2** (introduits en `present`, peu à peu, avec `match`, avant leur emploi) : `اِسْتَخْرِجْ` (relève), `صَحِّحْ` (corrige),
  `حَوِّلْ` (transforme), `عَلِّلْ` (justifie), `اِشْرَحْ` (explique), `قَارِنْ` (compare), `لَخِّصْ` (résume), `أَعْرِبْ` (analyse). Chaque verbe est présenté **le chapitre où
  il sert pour la première fois** ; aucune consigne n'emploie un verbe pas encore enseigné.

## 6. Ce que le code doit apprendre (à compiler sur GitHub Actions)

Chaque étape est **une livraison séparée** (un push, un APK, un essai sur le téléphone), et le contenu qui en dépend n'est écrit qu'**après** elle.
Aucune ne touche à la progression (champs facultatifs, pas de migration de base).

| Étape | Pour quel palier | Ce qu'il faut |
|---|---|---|
| **A** | 5 | `immersion` jusqu'à 7 (`Immersion.MAX`) et leurs tests ; blocs d'astuce bilingues (un paragraphe a un `ar`, son `fr` s'affiche derrière « FR ») ; `explainAr` (ligne arabe en tête de la correction) |
| **B** | 6 | une ligne arabe sur la carte de vocabulaire (`defAr` d'un élément : synonyme, contraire, pluriel) ; un mode d'exercice « de la définition au mot » (`mcq`) ; le texte lu avant sa traduction |
| **C** | 7 | le français **derrière « FR » par défaut** pour tout bloc ayant un équivalent arabe ; réglage « Français : seulement si nécessaire / toujours / jamais » ; ajustement des défis |

Le contenu des chapitres 2 et 3 peut être écrit **avant** l'étape A au palier 4 (ce qui marche déjà), puis être « monté » au palier 5 quand l'étape A est livrée
(les champs `ar` sont facultatifs). On ne sacrifie pas la cadence du contenu aux étapes du code.

## 7. Le chapitre 1 déjà fait : remise à niveau (cette livraison)

Le chapitre 1 passe au **palier 4**, avec les seuls outils existants (aucun code) :

- `"immersion": 4` ; titres de parties arabes (`titleAr`) ;
- consignes écrites à la main : **14 nouvelles formules** dans la table de `tools/consignes_arabes.py` (relues), le reste garde son français ;
- les questions sur le texte du livre en arabe, avec leur aide française (`hint`), choix arabes repris du texte ;
- des **résumés arabes** `الْخُلَاصَةُ` pour les règles sûres (celles que dit le professeur mot pour mot) ;
- des **questions de vocabulaire B2** (synonyme, contraire, pluriel) et le mot `مُرَادِفٌ`.

Ce qui reste en français, comme au tome 3 : les règles nouvelles, les cartes de vocabulaire, les corrections, les questions de grammaire.
Détail : `docs/sources-t4-lecon-1.md`.

## 8. Décisions de Claude (à valider)

1. **Chapitre de bascule : le 5** ; paliers : 4 (ch. 1), 5 (ch. 2–3), 6 (ch. 4), 7 (ch. 5 et suivants).
2. **La traduction d'un mot nouveau reste d'office sur la carte** même au palier 7 (c'est le seul français permanent) ; tout le reste passe derrière « FR ».
3. **Les règles nouvelles restent expliquées en français la première fois**, puis résumées en arabe (principe 1 du tome 3 conservé).
4. **Les défis et le grand défi suivent le palier du chapitre qui les précède** (comme au tome 3).
5. **L'interface de l'app** (menus, boutons, messages) **reste en français**, comme décidé pour le tome 3.
6. **Ordre de travail** : le contenu des chapitres 2 et suivants s'écrit déjà avec leur palier cible ; le code des étapes A, B, C est livré avant le chapitre qui en a besoin.

## 9. Risques et parades

| Risque | Parade |
|---|---|
| Une faute d'arabe dans une consigne ou un résumé (règle n° 1) | lexique fermé, table de consignes relue par modèle, résumés limités aux phrases **du professeur** ou certaines à 100 %, relecteurs indépendants |
| L'élève décroche en arrivant au palier 7 | trois marches progressives, « FR » partout, réglage « Toujours en français », bascule décalable d'un chapitre sans code |
| Une définition arabe qui rend une réponse fausse juste (deux synonymes dans les choix) | un seul synonyme ou contraire par QCM, relecture « exercices » ; les listes du professeur donnent souvent deux mots : un seul est proposé dans les choix |
| Trop de code d'un coup, non compilable ici | étapes A, B, C séparées, relecture des imports et des logs de la CI à chaque push |
| Le tome 4 du professeur n'est pas encore connu en entier | le plan ne dépend d'aucun chapitre précis : seule la bascule est fixée (chapitre 5) |
