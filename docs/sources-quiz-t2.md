# Défis du tome 2 (quiz du professeur et examen final), repris des formulaires collés par l'utilisateur

Même principe que `docs/sources-quiz.md` (tome 1) : les QCM viennent des formulaires du professeur, collés par
l'utilisateur dans la conversation (pas de PDF). Aucune clé de réponse n'a été fournie : chaque réponse a été établie par
la grammaire, vérifiée contre ce que **le cours de l'app enseigne à cet endroit du parcours**, puis relue par trois
relecteurs indépendants. Règles des défis : `docs/content-format.md` §9.15 (une seule tentative, voyelles toujours
affichées, note sur 20, réussi à 12/20).

## Place dans le parcours

| Dossier | Libellé | Placé après | Points (professeur) |
|---|---|---|---|
| `q01` | Défi 1 | chapitre 2 | 95 |
| `q02` | Défi 2 | chapitre 5 | 95 |
| `q03` | Défi 3 | chapitre 8 | 89 |
| `q04` | Défi 4 | chapitre 10 | 95 |
| `q05` | Défi 5 | chapitre 12 | 100 |
| `q06` | Examen de la première partie | Révision 1 | 100 |
| `q07` | Défi 6 | chapitre 14 | 100 |
| `q08` | Défi 7 | chapitre 15 | 100 |
| `q09` | Défi 8 | chapitre 17 | 85 |
| `q10` | Défi 9 | chapitre 21 | 110 |
| `q11` | Défi 10 | chapitre 24 (cours 25, `l25`) | 100 |
| `exam` | Le grand défi (valide le tome 2) | après `r04`, fin du tome | 99 |

- Le dossier `q06` est l'examen de la première partie, un `test` ordinaire (seul `exam` valide le tome) : il n'a pas de numéro de défi,
  les défis suivants sont donc numérotés 6 à 10 (dossiers `q07` à `q11`, dont les numéros ne changent jamais).
- **Défi 10 (dossier `q11`) : placé après le cours 25 et non après le 24.** Le quiz demandé « après la 24 » interroge `مَا زَالَ` et les
  mots `شُرْطِيٌّ` et `أَلَّفَ`, enseignés au cours 25 (`l25`, chapitre 24). Le poser après le cours 24 aurait exigé des
  notions pas encore vues. Les questions sur les nombres (cours 24) et sur le présent y restent.

## Questions écartées (notion ou mot enseigné après l'endroit demandé)

- Défi 1 : `اِسْتَيْقَظَ` (enseigné en Révision 1) ; il est interrogé dans l'examen de la première partie.
- Défi 2 : `جَيِّدٌ` (Révision 1) ; interrogé dans l'examen de la première partie.
- Défi 3 : `حَفِظَ` et `اِسْتَيْقَظَ` (Révision 1).
- Défi 4 : `رَفَعَ` (Révision 1).
- Défi 8 : `عِيَادَةٌ` (chapitre 18). La question sur `كَافُ التَّشْبِيهِ` (chapitre 18) est déplacée dans le Défi 9.
- Défi 5 : le cas « quand la fin du verbe est une lettre défectueuse » est écrit « quand sa fin est `و`, `ي` ou `ى` » (le terme
  « lettre défectueuse » n'est enseigné qu'au chapitre 13) ; il est présent aussi dans les défis 6 et 10 et à l'examen final.
- Grand défi : `عَكْسٌ` n'est enseigné nulle part dans l'app : question écartée (99 points au lieu de 100, la note reste
  calculée sur 20).

## Réécritures pour que la réponse soit unique et vraie

- **Formulations du professeur reprises en français précis** : « le `خبر` devient `مَنصوب` » est écrit avec « prédicat
  à l'accusatif » ; « `لَعَلَّ` exprime le souhait » devient « l'espoir » (comme au chapitre 1 : le souhait d'une chose
  impossible est `لَيْتَ`).
- **Fautes de frappe ou harakat manquants corrigés** : `إِنَّ` avec shadda dans tous les choix (le formulaire écrit `إن`),
  `ثَلَاثُ` pour `ثَلَثُ`, `يَكْتُبَانِ` pour `يُكتبَانِ`, `الْمُبْتَدَأ` pour `المبتدئ`, `لَكِنَّ` avec shadda.
- **`لَيْسَ` est une particule ?** : Faux (c'est un verbe, comme enseigné au chapitre 2).
- **« Sœurs de `كَانَ` » (Défi 3 et grand défi)** : le formulaire propose `كَانَ` lui-même parmi « les sœurs de `كَانَ` ».
  La question est posée sur « la famille de `كَانَ` » (`كَانَ` et ses sœurs), ce qui rend la bonne réponse sans ambiguïté
  (`كَانَ`, `لَيْسَ`, et `مَا زَالَ` à l'examen final).
- **Pronoms collés (défis 1, 2, 3, 5, 6, 7, examens)** : les affixes à voyelle seule sont écrits `◌ِي`, `◌َا`, `◌ُوا`
  (le validateur refuse un mot non vocalisé). `هُمْ` est coché comme pronom isolé et non coché comme pronom collé du
  nominatif ; l'explication le dit (comme au tome 1).
  - Défi 2 : le formulaire a deux fois `أَنتَ` dans la liste des pronoms isolés ; le second est devenu `أَنْتِ`
    (les deux sont des pronoms isolés du nominatif).
  - Défi 3 et examen de la première partie : le « `ي` » est coché dans les pronoms collés de l'accusatif **et** du
    génitif (« me » après `إِنَّ` / `لَعَلَّ`, « mon » après un nom), comme enseigné au chapitre 8 ; l'examen final, dont les
    listes n'ont pas ce `ي`, ne l'a pas non plus.
  - Au présent (défis 5, 6, examen de la première partie), la liste du formulaire contient à la fois `وا` et `و` (`وَاوُ
    الْجَمَاعَةِ`) : seul le second est gardé (c'est le même pronom, la lettre `ا` n'est qu'un signe d'écriture). Le
    `ي` de « mon » est précisé (« mon, me ») pour ne pas le confondre avec la `يَاءُ الْمُخَاطَبَةِ`.
  - « Les sujets collés sont réservés aux verbes, toujours sujets, variables, toujours apparents » : reformulé avec les cinq
    caractéristiques du chapitre 2 (réservé au verbe, toujours sujet, forme qui dépend du temps, parfois caché).
- **« Les pronoms du génitif sont les mêmes que ceux de l'accusatif »** : écrit « à une exception près (« me ») » (le
  chapitre 8 dit exactement cela : `ضَرَبَنِي` contre `كِتَابِي`).
- **Nombres (défis 2, 4, examens)** : « le nombre est `مَبْنِيٌّ` » devient « invariable, terminé par la fatha, sauf la
  première partie de douze » (chapitre 3) ; « le nombre et le dénombré sont `مَبْنِيٌّ` » (formulaire du défi 4) est remplacé
  par la version de l'examen final (« le nombre est invariable »), car le dénombré est à l'accusatif donc variable.
  « Lesquels sont `مُعْرَبٌ` » devient « variables, au moins en partie » (douze a une première partie variable).
  Les exemples de comptage sont donnés avec le dénombré en français (« 14 étudiantes ») et sans phrase autour.
- **Verbe au présent** : « le présent est `مَبْنِيٌّ` et `مُعْرَبٌ` » (vrai/faux) et « le présent est `مُعْرَبٌ` /
  `مَبْنِيٌّ` / `مُعْرَبٌ وَمَبْنِيٌّ` » ont été réécrits en « variable en général, invariable dans deux cas » (chapitre 12).
  « Les lettres du présent » ne donne plus le mot `أَنَيْتُ` dans la question.
- **Marques secondaires** : la liste « quand le présent a-t-il une marque secondaire ? » contient `مَعَ نَا (نَحْنُ)` du
  formulaire ; elle est fausse (la lettre du présent est `نَ`) et reste donc un mauvais choix. Les verbes à finale
  défectueuse sont donnés avec les marques du chapitre 13 (damma et fatha sous-entendues, lettre qui tombe au jussif).
- **`أَنْ` et `لَامُ التَّعْلِيلِ`** : suivent le cours (chapitre 17) : `أَنْ` = accusatif + sens du nom d'action ;
  `لَامُ التَّعْلِيلِ` = accusatif + cause / but. Le formulaire écrit « `لَام النَّاهِيَة` » et « `لَام النَّافِيَة` » : ce sont
  `لَا النَّاهِيَةُ` et `لَا النَّافِيَةُ`.
- **`لَنْ`, `لَمْ`, `لَمَّا`** : le formulaire propose cinq choix, dont « négation du passé » et « négation du passé jusqu'au
  moment présent » ; pour `لَمَّا` les deux sont vrais (le cours dit que `لَمَّا` nie le passé, jusqu'à maintenant), pour `لَمْ`
  le second n'est pas obligatoire. Chaque question n'a donc que quatre choix, sans le choix ambigu. La question « différence
  entre `لَمْ` et `لَمَّا` » est écrite avec les deux phrases du cours.
- **`مَا زَالَ`** : le formulaire pose « `مَا زَالَ زَيْدٌ قَائِمًا` » ; `قَائِمٌ` n'est enseigné nulle part dans l'app, la
  phrase est faite avec `طَالِبٌ` (l'exemple du cours).
- **`أَبَدًا`** : le choix « Toujours » est retiré (le mot s'emploie pour « jamais » après une négation, mais il sert aussi
  pour « toujours » dans une phrase positive) ; il reste « Jamais » / « Parfois ».
- **Vocabulaire** : `صَاحِبٌ` (« Patron » est un sens possible : « le propriétaire, le maître de ») ; le mauvais choix est
  « Un voisin ». `مُفِيدٌ` : « Utile » (le cours) au lieu de « Profitable » ; `أَلَّفَ` : « Composer, rédiger (un livre) » au
  lieu de « Écrire » (qui est `كَتَبَ`) ; `مَسَافَةٌ` : « Touché » est devenu « Un contact ».
- **3763 et 4598** : les trois choix du formulaire sont repris avec leurs harakat (depuis le 23 décembre avec `ثَلَاثَةٌ وَسِتُّونَ` et `ثَمَانِيَةٌ وَتِسْعُونَ` : un nombre dit seul, sans dénombré, prend le `ة`) ; 4598 est précisé « du plus petit au plus
  grand » (le cours enseigne les deux sens de lecture ; l'un des choix n'est dans aucun des deux ordres).

## Décisions prises avec l'utilisateur, et points restant à confirmer avec le professeur

1. Le placement du Défi 10 (cours 25 plutôt que 24, voir plus haut).
2. **Décidé** : `لَعَلَّ` = « espoir » (`التَّرَجِّي`). Le « souhait » (`التَّمَنِّي`) est le rôle de `لَيْتَ` ; dire « souhait » pour `لَعَلَّ` confond les deux.
3. **Décidé** : `أَنْ` / `لَامُ التَّعْلِيلِ`. Après `لِ`, un `أَنْ` sous-entendu met le verbe à l'accusatif et l'ensemble se lit comme un nom d'action (`لِيَكْتُبَ` = `لِلْكِتَابَةِ`) : le choix « sens du maṣdar » serait donc vrai aussi pour `لَامُ التَّعْلِيلِ`. Pour qu'aucun bon élève ne soit pénalisé, ce choix est remplacé, dans la question sur `لَامُ التَّعْلِيلِ` (Défi 8 et grand défi), par « mettre le verbe au jussif » (faux). Les bonnes réponses sont « accusatif » et « cause, but ». Pour `أَنْ`, « sens du maṣdar » reste une bonne réponse (c'est le cours).
4. **Décidé** : `الْمُعْتَلُّ الْآخِرِ` n'est « secondaire » qu'au jussif (la lettre défectueuse tombe, `حَذْفُ حَرْفِ الْعِلَّةِ`) ; au nominatif et à l'accusatif, les marques sont celles de base (damma sous-entendue, fatha visible sur `و` et `ي`, sous-entendue sur `ى`). Le classement du professeur (« marque secondaire ») est donc vrai pour le jussif ; le cours (chapitre 13) le dit déjà.
