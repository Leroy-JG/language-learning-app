# Voir les vrais écrans de l'app sans téléphone

Même quand le SDK Android n'est pas accessible dans l'environnement du cloud, **tout le code de l'interface** (`app/src/main/java`, sauf
`MainActivity`, les rappels et le son) se compile et s'affiche ici avec Compose pour ordinateur : les classes d'Android dont il a
besoin sont remplacées par celles de `remplacants/`. Ce dossier ne fait pas partie de l'app.

```bash
tools/apercu-ecrans/run.sh accueil feuille reviser:nuit
```

Les images arrivent dans `tools/apercu-ecrans/out/` (non versionné). Une scène est un nom, suivi d'options séparées par « : » :

- `accueil`, `accueil-plein`, `termine` (premier chapitre terminé, cartes fermées), `chemin` (trois leçons faites), `accordeon`, `changer`, `feuille` (une leçon), `suivante` (le bouton « Leçon suivante »), `liste:medine-t4.l17` (les leçons d'un chapitre),
  `jour` (la fenêtre du jour ; `jour:n2`, `jour:lancer`), `jour-fait` (rien, la journée a déjà commencé), `stats` (la petite fenêtre « Ma régularité »), `regularite` (son écran « Voir plus », la fiche d'un jour, les mois d'avant), `regularite-vide` (à lancer seul), `vide`, `reviser`, `mots`, `verbe` (un tableau de conjugaison), `tout` (« Tout réviser », de la fiche à la fin), `reste-1` et `reste-2` (une partie du jour déjà faite), `tout-controle` (des séances entières jouées et vérifiées, sans image), `mots-controle` (« Réviser les mots » : 12 minutes au plus), `sons` (ce que l'app demande au lecteur pendant une leçon), `loupe`, `reglages`, `reglages-bas`, `badges`, `badge`, `bienvenue`, `signaler`, `bulle`,
  `fin-lecon`, `fin-quiz`, `fin-quiz-0` (bilan raté), `tout-juste` (chaque exercice répondu juste) ;
- ou l'identifiant d'un écran de leçon : `'medine-t1.l04.grammar-3#10'`, avec `:faux` ou `:juste` pour voir sa correction ;
- « L'alphabet arabe » : `lire-choix` (la question du départ), `lire:n3` (l'accueil après trois leçons ; `:loin` : et une autre faite bien plus loin), `lire-reviser:n12`, `lire-fiche:ayn` (la fiche d'une lettre), `lire-reglages`,
  `lire-cartes:n30` (une séance ; `:cours` ou `:bien` pour des cartes mieux connues, `:ecrit` pour voir la correction des tracés), `lire:n0:bulle` (Réviser encore fermé), `lire:n1:jour` (la fenêtre du jour), `lire:n16:feuille` (la fiche d'une manche ; `:premiere`, avec un grand écran : la première, déjà jouée),
  `lire-reviser:n1:intro` (la première visite de Réviser), `'lire.c01.l01#12:intro'` (la fenêtre « J'avais bon », au premier tracé de mémoire du cursus, et là seulement ; `:rouvert` : on quitte sans la fermer, puis on revient, elle n'est plus là ; `:film` : douze images, une toutes les 400 ms), `'lire.c08.l02#02'` (un écran, avec `:faux`, `:juste`, `:demo`, `:ecrit` : une main l'écrit de mémoire puis vérifie, `:ecrit-sans-point`, `:ecrit-ن` : une autre lettre, `:ecrit3` : trois fois de suite, `:encore` : jusqu'au retour de la question à la fin, `:page` : un mot écrit, avant « Comparer », `:erreurs1` : un exercice fini avec une erreur en route, ou `:doigt0.6` : un doigt
  qui trace 60 % de la lettre), `'lire.c01.l07#fin'` (la fin d'une leçon), `lire-planche:lire.c01.l01` (toute une leçon), `lire-manche:lire.c04.m01:jeu` (une manche de 60 secondes ; `:intro`, `:juste`, `:faux`, `:presse`, `:temps`, `:fin`, `:parfait`, avec `:record`, ou `:serie`, une image toutes les 80 ms),
  `lire-badges:n40` (« Mes badges » ; `:cours`, ouvert depuis les cours, `:bas`, `:fin`, `:id=lire-manches-1`, la fenêtre d'un badge, `:neuf`, « Nouveau badge ! » à la fin de la première leçon), `lire-regularite:n6` ;
- options : `w360`, `h740` (taille de l'écran), `f1.3` (texte agrandi), `a1.3` (arabe agrandi), `nuit` (thème sombre), `sv` (voyelles masquées), `d1` (image
  deux fois plus petite).

`python3 planche.py planche.png 1800 out/a.png out/b.png` met des images côte à côte.

Pour essayer un autre texte sans toucher à `strings.xml` : `LAB_TEXTES="reading_title=De l'alif au yâ" tools/apercu-ecrans/run.sh lire:n12` (plusieurs textes séparés par « | »).

```bash
tools/apercu-ecrans/controle.sh 360 740 1 1 1 0
```

affiche les 29 784 écrans des cours un à un (quatre à cinq minutes ; `1` avant le dernier `0` = tous, `10` = un sur dix) et note dans
`out/controle-*.tsv` ce qui ne va pas : `mot-coupe`, `coupe-en-bas`, `abrege`, `hors-ecran`, `tableau-defile` (un tableau trop
large), `continuer-dehors`, `PLANTAGE`. `deborde-cote` sur le jeu de mémoire est une fausse alerte (cartes qui se retournent).

`tools/apercu-ecrans/controle-lire.sh 360 640 1 1 0` fait de même pour les 1 367 écrans et les 179 cartes de « L'alphabet arabe » (une demi-minute).

**Le texte arabe n'est pas tout à fait à la même hauteur que sur un téléphone** (les marges de la police y comptent autrement) : ne jamais l'enfermer dans une case de
hauteur fixe. Le 30 décembre, une kasra affichée ici était coupée sur Android 8. Un écran nouveau se photographie sur le téléphone virtuel :
`tools/essai-telephone/essai.py ecran loura.apk 'lire.c02.l04#10b'`.

**Une taille en « em » au milieu d'un texte est appliquée deux fois ici** (pas sur un téléphone) si le même `SpanStyle` donne aussi la police : poser la police, puis la
taille dans un second `withStyle`, comme `richText`. Jusqu'au 31 décembre, les aperçus montraient ainsi l'arabe des phrases un cinquième trop grand.

Pièges : ne jamais laisser l'horloge d'un test avancer seule (`mainClock.autoAdvance = false`, certaines animations ne finissent
pas) ; une classe d'Android nouvelle dans l'interface se déclare dans `remplacants/`. Ce que cet outil ne montre pas : un vrai
téléphone, le son, les notifications, et la compilation d'Android elle-même (la CI).
