# « الصَّرْفُ • Morphologie 1 » : vue d'ensemble

Cours **bonus** (hors des Tomes de Médine), placé **après le tome 4** : l'élève a donc déjà vu tout ce que contiennent les quatre tomes. Support : le cours du professeur « Introduction au sarf » (en 9 parties, `Introduction 1` à `Introduction 9`, texte brut transmis par l'utilisateur au début de la conversation de cadrage ; **les PDF eux-mêmes ne sont pas dans le dépôt** : voir « Ce qui manque pour écrire »). Le cours suivant, plus avancé, s'appellera « الصَّرْفُ • Morphologie 2 » (**confirmé** par l'utilisateur ; niveau `sarf-2`). **Toutes les décisions sont prises** : voir § 8 ; **la structure est en place** (§ 1 et § 12) : à chaque conversation, un chapitre, avec son PDF.

## 1. Nom, niveau, structure

- Titre affiché : `{ar|الصَّرْفُ} • Morphologie 1` (le titre d'un niveau est affiché par `RichText` : le balisage `{ar|…}` y fonctionne ; le titre sera vérifié dans `HomeScreen.kt` l. 202 et 216 au moment de la création).
- Niveau `sarf-1` (dossier `app/src/main/assets/content/ar/sarf-1/`), ajouté à la fin de `levels` dans `course.json` ; `level.json` : `id` `sarf-1`, `chapters` listés dans l'ordre. Aucun code n'est nécessaire : le menu des tomes lit la liste des niveaux (comme pour le tome 4) ; l'id respecte le motif `[a-z0-9-]+` du validateur. Le futur niveau avancé sera `sarf-2`.
- Dossiers et ids `lNN` = numéro de la partie du professeur (`Introduction N` → `l0N`), `number` = ordre d'affichage, comme aux tomes 2 à 4. Les ids ne sont jamais renommés.
- **Outils adaptés (fait)** : `tools/nouveau_chapitre.py` lit le plan `tools/sarf-1_plan.json` (`LURATA_NIVEAU=sarf-1 python3 tools/nouveau_chapitre.py N` crée le chapitre N avec ses titres, son `number`, son `label` et le palier 7, et l'insère dans `level.json` avant `exam`) ; `tools/consignes_arabes.py` accepte `LURATA_NIVEAU=sarf-1` (aucune consigne n'y est bloquée par un « à partir de ») ; `tools/controle_translit.py` lit aussi `sarf-*` ; `generateur_contenu.py`, `lire_chapitre.py`, `controle_qualite.py`, `deja_enseigne.py` et `preview_content.py` fonctionnent avec `LURATA_NIVEAU=sarf-1` (le préfixe d'id affiché sera `sarf-1/`). Le niveau est **vide** dans l'app (menu des tomes : « Bientôt ») : chaque chapitre n'apparaît qu'une fois créé.
- **Immersion** : palier **7, décidé** (« on continue l'immersion là où on s'était arrêté » : suite du tome 4 : tout le cadre en arabe, règle nouvelle en français la première fois, explication française sur « Pourquoi ? »). Vocabulaire des consignes : seulement ce que le tome 3 (« Les mots de la classe ») et les tomes suivants ont enseigné ; les termes de sarf des consignes (`مُجَرَّدٌ`, `مَزِيدٌ فِيهِ`, `وَزْنٌ`, `الْمِيزَانُ الصَّرْفِيُّ`, `ثُلَاثِيٌّ`, `رُبَاعِيٌّ`, `اسْمُ الْفَاعِلِ`…) sont déjà enseignés (tome 3, chapitres 4 et 16 ; tome 4, chapitres 2 à 9).

## 2. Ce que dit le texte brut, partie par partie (lecture à confirmer sur les PDF)

Le texte collé est une extraction de PDF : les harakat et l'ordre des lettres sont mélangés, les en-têtes portent à tort « LIVRE DE MEDINE TOME 3 » (modèle de page réutilisé : sans importance). Les contenus ci-dessous sont **ma lecture**, jamais une source pour écrire.

| Partie | Contenu | Déjà enseigné (tomes 1 à 4) | Vraiment nouveau |
|---|---|---|---|
| 1 | Définitions de `النَّحْوُ` (la terminaison des mots) et de `الصَّرْفُ` (la construction des mots) ; **les cinq différences** (le sarf ne regarde ni la terminaison, ni les noms invariables et les particules, ni les mots de moins de trois lettres, ni la place du mot dans la phrase ; il regarde la construction) ; l'exemple `زَيْدٌ` analysé des deux façons (sujet au nominatif / nom de trois lettres sur la mesure `فَعْلٌ`) ; la famille de `كَتَبَ` (racine et lettres ajoutées) ; la balance `فَعَلَ` (`فَاءٌ`, `عَيْنٌ`, `لَامٌ`), les harakat recopiées (`كَرُمَ` = `فَعُلَ`, `كَاتَبَ` = `فَاعَلَ`, `تَكَاتَبَ` = `تَفَاعَلَ`, `مَكْتَبٌ` = `مَفْعَلٌ`, `كِتَابٌ` = `فِعَالٌ`) ; dépouillé / augmenté ; vocabulaire (`الْمِيزَانُ`, `وَزْنٌ`, `مُجَرَّدٌ`, `مَزِيدٌ`, `حَالٌ`, `بِنَاءٌ`…) | La balance et tout ce qui suit : **tome 3, cours 16** (`medine-t3/l16`, grammar-1 et grammar-2) | Les deux définitions, les cinq différences, l'analyse de `زَيْدٌ`, `أَبْنِيَةٌ` / `أَحْوَالٌ` |
| 2 | (le PDF commence par un rappel de la partie 1, diapositives 5 à 9) Le verbe dépouillé : trois ou quatre lettres (`فَعَلَ`, `فَعْلَلَ`), toutes les lettres sont la racine ; **les six portes** du verbe de trois lettres au passé, au présent et à l'impératif (trois diapositives) ; les dictionnaires classés par la racine (`كَاتَبَ` se cherche à `كَتَبَ`) ; exercice 1 : donner les mesures de sept verbes (`أَكَلَ`, `عَلِمَ`, `نَعُمَ`, `سَعَى`, `فَقُهَ`, `جَلَسَ`, `قَرَأَ`) | Les six portes : tome 3, cours 16 (grammar-3) ; impératif : tome 2 | Les dictionnaires classés par la racine ; l'exercice (production) |
| 3 | Le verbe augmenté d'une lettre : `فَاعَلَ`, `فَعَّلَ`, `أَفْعَلَ` avec passé, présent, impératif **et nom d'action** (`مُفَاعَلَةٌ` et `فِعَالٌ`, `تَفْعِيلٌ`, `إِفْعَالٌ`) ; la règle de la damma (verbes de quatre lettres) ; les sens (`أَفْعَلَ` : rendre transitif, entrer dans un lieu ou un temps ; `فَاعَلَ` : participation ; `فَعَّلَ` : rendre transitif, répétition, attribuer) ; exercice : sept verbes à conjuguer en quatre formes | Tome 3 cours 16, tome 4 cours 1 et 2, cours 4 (damma) | Le tableau complet à quatre colonnes ; l'exercice |
| 4 | Le verbe augmenté de deux lettres, première moitié : `اِنْفَعَلَ`, `اِفْتَعَلَ`, `تَفَعَّلَ` (passé, présent, impératif, nom d'action `اِنْفِعَالٌ`, `اِفْتِعَالٌ`, `تَفَعُّلٌ`) ; « cinq lettres : pas de damma » ; sens (docilité, effort, prendre pour soi, se forcer) ; exercice | Tome 4, cours 3, 5, 6 | Le tableau à quatre colonnes ; l'exercice |
| 5 | Deuxième moitié : `تَفَاعَلَ`, `اِفْعَلَّ` ; puis **trois lettres** : `اِسْتَفْعَلَ` (`اِسْتِفْعَالٌ`, la demande, la découverte) ; exercice (neuf verbes) | Tome 4, cours 4, 7, 8 | idem |
| 6 | Le verbe de **quatre** lettres : `فَعْلَلَ` (`فَعْلَلَةٌ` et `فِعْلَالٌ`) et ses trois augmentés `تَفَعْلَلَ`, `اِفْعَلَلَّ`, `اِفْعَنْلَلَ` ; sens ; exercice | Tome 4, cours 9 | idem |
| 7 | **Synthèse** : l'arbre complet (dépouillé 3/4 lettres, augmenté 1/2/3 lettres) et le tableau de toutes les mesures ; le même exercice mélangé (une vingtaine de verbes) | Tout | Rien de nouveau (tableaux et exercice) |
| 8 | Les **noms** : le sarf ne regarde que les noms variables ; au moins trois lettres, jusqu'à sept ; nom dépouillé (`دَرْسٌ`, `جَعْفَرٌ`, `سَفَرْجَلٌ`) ou augmenté (`مَدْرَسَةٌ`) ; **`جَامِدٌ` / `مُشْتَقٌّ`** (définitions) ; **les sept dérivés** : participe actif, participe passif, nom de lieu et de temps, nom d'outil, adjectif assimilé (`صِفَةٌ مُشَبَّهَةٌ`), forme d'intensité (`صِيغَةُ الْمُبَالَغَةِ`), `اسْمُ التَّفْضِيلِ` | Participes : tome 3 c. 4 et 5 ; lieu / temps : c. 6 ; outil : c. 7 ; intensité `فَعَّالٌ` : tome 4 c. 6 ; comparatif `أَفْعَلُ` : tome 2 c. 3 | **`جَامِدٌ` / `مُشْتَقٌّ` comme classement du nom, la `صِفَةٌ مُشَبَّهَةٌ`, la vue d'ensemble des sept dérivés**, le nombre de lettres d'un nom |
| 9 | Le participe actif et le participe passif : définitions, mesure du verbe de trois lettres (`فَاعِلٌ`, `مَفْعُولٌ`) et des autres (le présent dont la lettre initiale devient un `مُ`, kasra avant la dernière lettre pour l'actif, fatha pour le passif) ; exercice : huit verbes (`قَامَ`, `جَلَسَ`, `أَكْرَمَ`, `قَاتَلَ`, `تَكَاتَبَ`, `زَلْزَلَ`, `اِخْضَرَّ`, `اِسْتَكْتَبَ`) | Tome 3 c. 4, 5, 16 ; tome 4 c. 2 à 9 | Les définitions arabes complètes ; l'exercice |

**Conclusion de cadrage : le cours est en grande partie une reprise.** Presque tous les verbes d'exemple sont déjà des cartes (contrôle fait sur les consonnes : seuls une trentaine de mots sont absents, voir § 5). L'intérêt du cours est donc **de systématiser et de faire produire** : conjuguer en quatre formes, donner la mesure, dériver les noms. Les nouveautés de contenu sont peu nombreuses (parties 1, 8 et le détail de la partie 9) : il faut les mettre en avant, et traiter les reprises en `review` sans carte (comme au tome 4, cours 1 et 2), sans refaire un cours de plus.

## 3. Plan de chapitres proposé (à valider avec l'utilisateur)

| Chapitre | Dossier | Titre proposé | Partie du professeur | Nature |
|---|---|---|---|---|
| 1 | `l01` | Le sarf et la balance | Introduction 1 | `grammar` (les définitions et les cinq différences sont nouvelles) + `review` (la balance) |
| 2 | `l02` | Le verbe dépouillé et ses six portes | Introduction 2 | `review` + `grammar` (dictionnaires) + production (exercice 1) |
| 3 | `l03` | Une lettre ajoutée | Introduction 3 | tableaux à quatre colonnes, production |
| 4 | `l04` | Deux lettres ajoutées (1) | Introduction 4 | idem |
| 5 | `l05` | Deux lettres ajoutées (2) et trois lettres | Introduction 5 | idem |
| 6 | `l06` | Le verbe de quatre lettres | Introduction 6 | idem |
| 7 | `l07` | Tous les verbes ensemble | Introduction 7 | **synthèse, décidé** : chapitre `label` « Révision » (que des rappels et l'exercice mélangé), `number` ordre d'affichage non contrôlé |
| 8 | `l08` | Le nom : variable, dépouillé, augmenté, jāmid, mushtaq | Introduction 8 | `grammar` (nouveau) |
| 9 | `l09` | Les participes actif et passif | Introduction 9 | `grammar` + production |

Défis notés (`q01`…) : **aucun**, le professeur n'a fourni aucun quiz pour ce cours (confirmé). Chaque chapitre garde son bilan (`quiz`). À la fin : un **examen final maison** (`exam`, dernier chapitre) : voir § 10.

## 4. Cohérence avec le reste de l'app

- **Même vocabulaire français que les tomes 3 et 4** : « mesure » (`وَزْنٌ`, pas « modèle » ni « forme » pour désigner `فَاعَلَ`), « balance morphologique », « dépouillé / augmenté », « lettre ajoutée », « nom d'action » (`الْمَصْدَرُ`), « participe actif / passif », « nom de lieu et de temps », « nom d'outil », « forme d'intensité » (`صِيغَةُ الْمُبَالَغَةِ`). Les quatre sens de mesures déjà donnés au tome 4 sont repris tels quels (même traduction), pas reformulés.
- **Homonymie à expliquer** : `الصَّرْفُ` est déjà apparu au tome 4, cours 17, dans `الْمَمْنُوعُ مِنَ الصَّرْفِ`, avec le sens « tanwin » (`الصَّرْفُ هُوَ التَّنْوِينُ`). Au chapitre 1, dire que le mot a ici le sens de la science de la construction des mots (même famille de mots que `تَصْرِيفٌ`, la conjugaison) ; **ne rien affirmer d'autre sur leur lien sans source** (point de langue à vérifier avant de l'écrire).
- **Ordre d'enseignement** : un exercice ne peut exiger que ce qui est enseigné avant lui. Les tableaux à quatre colonnes demandent le nom d'action de chaque mesure : le chapitre doit donc le présenter (ou le rappeler) avant l'exercice.
- **Ids d'éléments uniques dans tout le cours** : lancer `LURATA_NIVEAU=sarf-1 python3 tools/deja_enseigne.py` et chercher chaque id avant d'écrire `items.json` (de nombreux verbes sont déjà des cartes : `w:…` existants, à ne pas redoubler).
- **Réviser** : les cartes de grammaire des chapitres `review` sans `present` n'ajoutent rien ; vérifier que le planificateur ne propose pas deux fois la même notion (tome 3 cours 16 et sarf-1 chapitre 1).
- **Exercices de production** : le professeur demande surtout d'**écrire** (la mesure, les quatre formes, les participes). L'app sait déjà faire des `typing` avec le clavier arabe (une réponse par écran, voyelles obligatoires au besoin : `docs/content-format.md` § 9.7). **Décidé : un nouveau type d'écran « tableau à remplir »** (cahier des charges au § 9).

## 5. Mots nouveaux probables (à confirmer sur les PDF)

Absents des 4 tomes (contrôle sur les consonnes, lecture du texte brut donc incertaine) : `بِنَاءٌ`, `أَحْوَالٌ` (pluriel de `حَالٌ`), `زِيَادَةٌ`, `جَامِدٌ`, `خُمَاسِيٌّ`, `كَرُمَ`, `كَثُرَ`, `عَظُمَ`, `سَبَّحَ`, `بَدَّعَ`, `أَبْحَرَ`, `تَطَبَّبَ`, `تَكَرَّمَ`, `تَصَبَّرَ`, `تَوَسَّدَ`, `تَعَطَّرَ`, `اِسْتَخْرَجَ`, `اِقْعَنْسَسَ`, `حَاسَبَ`, `أَنْعَمَ`, `تَكَاتَبَ`, `اِسْتَكْتَبَ`, `بَايَعَ`, `لَاوَمَ`, `تَبَايَعَ`, `تَلَاوَمَ`, `تَمَعَّنَ`, `تَغَرْبَلَ`, `تَهَجَّدَ`, `الصِّفَةُ الْمُشَبَّهَةُ`, `صِيغَةُ الْمُبَالَغَةِ`, `اسْمُ التَّفْضِيلِ`. Beaucoup ne sont que des **exemples de mesure** : une carte seulement s'ils sont utiles ailleurs (sinon présentés dans l'astuce, sans carte).

## 6. Points de langue à trancher AVANT d'écrire (règle n° 1)

1. **Définitions du professeur** (partie 1) : le français dit « la terminaison des mots » / « la construction des mots » ; l'arabe exact (`أَحْوَالُ أَوَاخِرِ الْكَلِمَاتِ إِعْرَابًا وَبِنَاءً` ?) doit être lu sur le PDF, pas reconstitué.
2. **Exercice de la partie 2** (**tranché au chapitre 2**, voir `docs/sources-sarf1-lecon-2.md` ; corrigé du professeur inconnu : la convention classique du sarf est retenue, `كُلْ` = `عُلْ`, `اِسْعَ` = `اِفْعَ`) : `أَكَلَ` (impératif `كُلْ`, la hamza tombe : la mesure `اُفْعُلْ` ne s'applique pas telle quelle), `نَعِمَ` (lu en texte brut ; le PDF écrit en fait `نَعُمَ`, verbe de la mesure `فَعُلَ`) (les dictionnaires donnent plus d'une voyelle au présent : `يَنْعَمُ`, `يَنْعِمُ`, aussi `نَعُمَ` ; accepter toutes les réponses attestées), `سَعَى` (finale défectueuse, impératif `اِسْعَ`), `قَرَأَ` : demander la clé du professeur.
3. **Exercice de la partie 9** : le participe **passif d'un verbe intransitif** (`قَامَ`, `جَلَسَ`, `اِخْضَرَّ`) n'est pas employé seul (il demande une préposition : `مَجْلُوسٌ فِيهِ` / `عَلَيْهِ`) ; ne jamais écrire sans source ce que le professeur attend, et accepter les deux formes si elles sont attestées.
4. **Maximum de sept lettres** pour un nom augmenté et **minimum de trois** pour un nom variable : à relire sur le PDF avec les exemples exacts.
5. **`أَشْأَمَ` « entrer en Syrie »** (partie 3) : vérifier la graphie et le sens avant de le citer (je ne l'ai lu qu'en texte brut).
6. Toute forme dérivée de mesure rare (`اِقْعَنْسَسَ`, `تَغَرْبَلَ`, `تَمَعَّنَ`) : voyelles à lire sur le PDF.

## 7. Ce qui manque pour écrire

- **Les PDF du professeur** (9 parties, ou au moins ceux du chapitre à écrire) : la procédure interdit de rédiger de mémoire ou depuis un texte brut mélangé. À joindre à la conversation du chapitre concerné (un chapitre par conversation, comme aux tomes).
- Les **quiz** du professeur pour ce cours, s'il y en a.
- Les décisions du § 8.

## 8. Décisions prises (réponses de l'utilisateur)

1. **Nom du cours avancé : « الصَّرْفُ • Morphologie 2 »** (niveau `sarf-2`). Oui.
2. **Immersion : palier 7**, « on continue l'immersion là où on s'était arrêté » (suite du tome 4 : `"immersion": 7`, `tools/consignes_arabes.py` avec `LURATA_NIVEAU=sarf-1`, formules arabes ajoutées seulement si elles sont certaines et que leurs termes sont enseignés avant) ; **et on suit la façon dont le professeur construit ses cours** (§ 11).
3. **Partie 7 (synthèse) : un chapitre « Révision »** (`l07`, `label` « Révision »). Ok.
4. **Un nouveau type d'écran** pour les tableaux à remplir (§ 9). L'utilisateur le veut explicitement, pas le découpage en écrans `typing`.
5. **Pas de quiz du professeur** pour ce cours. **Examen final maison** à la fin, quand tous les chapitres existent, **dans le style des examens des tomes de Médine** (§ 10).

L'utilisateur démarrera chaque chapitre dans une nouvelle conversation en donnant le PDF du support.

## 9. Le type d'écran « tableau à remplir » (`fill_table`) : **livré**, format dans `docs/content-format.md` § 9.16

**Besoin** : le professeur fait **conjuguer et analyser** : l'exercice 1 de la partie 2 (la mesure de sept verbes au passé, au présent et à l'impératif), l'exercice de la partie 3 (sept verbes : passé, présent, impératif, nom d'action), puis les mêmes dans les parties 4 à 7 (trois séries), l'exercice de la partie 8 (mesures de noms) et celui de la partie 9 (participe actif et participe passif de huit verbes). C'est le besoin récurrent exigé par `docs/pedagogie.md` § 4 (au moins deux leçons) : **plus de six chapitres** en dépendent. Aucun type existant ne le couvre (`typing` : une réponse par écran ; `fill_gap` : un mot dans une phrase ; `sort`, `match` : pas d'écriture).

**Nom** : `fill_table` (libre : les types existants sont `present`, `tip`, `mcq`, `match`, `fill_gap`, `order`, `typing`, `true_false`, `question`, `dialogue`, `sort`, `spot`, `build`, `memory`, `multi`). Ce qui suit est le cahier des charges d'origine ; le code (`Model.kt`, `Validator.kt`, `Audio.kt`, `TimeEstimate.kt`, `Exercises.kt` : `PreparedTable`, `PlayerViewModel`, `ui/activity/TableViews.kt`) le suit, avec ces choix : colonnes de droite à gauche, **au plus 4 colonnes, 4 lignes et 12 cases à écrire**, écran juste seulement si toutes les cases le sont, correction case par case, bouton « Case suivante », refusé dans un défi noté.

**Forme** : un tableau de 1 à 3 lignes (un verbe ou un nom par ligne) et de 2 à 5 colonnes (`الْمَاضِي`, `الْمُضَارِعُ`, `الْأَمْرُ`, `الْمَصْدَرُ`, `اسْمُ الْفَاعِلِ`, `اسْمُ الْمَفْعُولِ`, `الْوَزْنُ`…) ; certaines cellules sont **données** (le verbe de départ, parfois une cellule en exemple, comme sur la première ligne des feuilles du professeur), les autres sont **à écrire** avec le clavier arabe intégré de `typing` (voyelles obligatoires au besoin : `harakat: true`). Une cellule peut accepter **plusieurs réponses justes** (`answers`, comme `typing` : `نَعِمَ` a deux présents, deux noms d'action `مُفَاعَلَةٌ` / `فِعَالٌ`, etc.). Comparaison par `AnswerMatcher` (déjà tolérante et sensible aux voyelles quand elles sont demandées).

**Questions de conception à trancher au moment de la construction** (avec l'utilisateur, ou par défaut recommandé) :
- *Sens des colonnes* : le professeur écrit de droite à gauche (le passé à droite) : **recommandé** : même sens que la feuille (la colonne `الْمَاضِي` à droite), l'écran étant en arabe ; à tester sur téléphone (largeur de 360 dp pour 4 colonnes d'arabe vocalisé : rester à 4 colonnes au plus, ou défiler horizontalement sans jamais couper une cellule).
- *Notation* : une cellule fausse ne fait pas rater tout l'écran dans un exercice ordinaire ; **recommandé** : l'écran est « réussi » seulement si toutes les cellules sont justes, mais la correction montre **cellule par cellule** (vert / rouge, réponse juste) ; l'XP et le suivi se font à l'écran, comme `typing`. Dans un défi noté, un écran de ce type compte pour `points` (tout ou rien) ou n'y est pas permis (**recommandé : non permis** dans l'examen, qui ne contient que `question` et `multi` ; voir § 10).
- *Navigation* : un champ actif à la fois, le bouton « Suivant » du clavier passe à la cellule suivante, « Vérifier » devient actif quand tout est rempli.

**Liste de contrôle de `docs/pedagogie.md` § 4** (à suivre dans l'ordre, dans **un commit séparé** du contenu, comme l'étape C de l'immersion au tome 4, avec un APK à essayer sur téléphone avant d'écrire les chapitres qui s'en servent) :
1. modèle (`Model.kt`, `@SerialName("fill_table")`, implémente `Exercise`) ; 2. validateur (bornes, éléments déjà présentés, `answers` non vides, harakat cohérents ; `typeName`) ; 3. `Audio.needs` (les mots de la ligne donnée et de la correction se lisent) ; 4. moteur (`engine/Exercises.kt` : `PreparedTable`, correction cellule par cellule ; `ExerciseFactory`) ; 5. tests (`EngineTest`, « tout le cours se joue », mutations de `ValidatorTest`) ; 6. app (`PlayerViewModel`, composable dans `ui/activity/Games.kt`, aiguillage de `ActivityScreen.ScreenBody`, bouton « Vérifier » de `BottomArea`, `strings.xml`) ; 7. `tools/preview_content.py` ; 8. `docs/content-format.md` (nouveau § 9.16) et `docs/pedagogie.md` ; 9. les estimations de durée (`TimeEstimate`) ; `tools/generateur_contenu.py` (une fonction `tbl_fill`) et `docs/carte-du-code.md` (`python3 tools/carte_du_code.py`).

**À essayer sur le téléphone avant le chapitre 3** (le premier qui s'en sert de façon appuyée ; le chapitre 2 aussi pour l'exercice 1) : largeur de 4 colonnes d'arabe vocalisé (police 16 sp quand il y a 4 colonnes, 20 sp sinon), cases actives, correction. Le code `app/` n'a pu être compilé qu'en CI : en cas d'écart (mise en page, défilement), le corriger dans `TableViews.kt` sans toucher au format.

## 10. L'examen final maison (`exam`, dernier chapitre de `sarf-1`)

- **Quand** : **après tous les chapitres** `l01` à `l09`, dans une conversation à part (**fait** : `sarf-1/exam`, fiche `docs/sources-quiz-sarf1.md`). **Pas** de défis `qNN` intermédiaires.
- **Style** : celui des examens des tomes de Médine (`docs/sources-quiz-t4.md`, `docs/content-format.md` § 9.15) : un dossier `exam` à une partie et une activité `exam`, `label` « Le grand défi », `immersion` 7, que des écrans `question` et `multi` (2 à 12 choix, `points` de 1 à 20), **une seule tentative** par question, **voyelles toujours affichées**, note sur 20, **réussi à 12/20**. Énoncés **en arabe** (`prompt.ar`) avec la traduction française dans `hint` (comme les examens des tomes 3 et 4 : « les énoncés sont ceux du professeur en arabe »). Les questions sont écrites par nous (le professeur n'en donne pas) : **le document doit le dire** (fiche `docs/sources-quiz-sarf1.md`, à créer avec l'examen), et chaque réponse est établie par la grammaire, vérifiée contre ce que le cours de l'app enseigne, puis relue par trois relecteurs indépendants.
- **Contenu visé** (une vingtaine à une centaine de questions, comme les examens des tomes) : la mesure d'un verbe ou d'un nom, dépouillé ou augmenté, nombre de lettres, le sens d'une mesure (quatre formes, sens), le nom d'action d'un verbe, participe actif ou passif d'un verbe, jāmid ou mushtaq, lequel des sept dérivés, le nombre de lettres d'un nom, la règle de la damma du présent.
- **Piège** : l'examen n'a pas d'écran `fill_table` (réponse tout ou rien dans un défi noté : voir § 9). Les questions de production se transforment en QCM (la bonne mesure, la bonne forme parmi des formes qui ne diffèrent que par les voyelles).
- **Interface (fait)** : champ `bonus` de `level.json` (`LevelFile.bonus`) ; ci-dessous le besoin d'origine. Le badge et le message de fin étaient « Tome validé » (`level_validated`) et « Tu as validé ce tome ! Mabrouk ! » (espaces insécables) (`end_exam_done`). Pour un cours qui n'est pas un tome, adapter ces deux textes (par exemple : « Cours validé »), **avec un champ du niveau** et non en dur, sans toucher aux tomes. À faire dans la conversation de l'examen.

## 11. Comment le professeur construit ses cours (à suivre dans chaque chapitre)

Observé dans le support « Introduction au sarf » (les 9 parties sont bâties de la même façon) :
1. **Ordre** : définition arabe courte avec sa traduction ; vocabulaire de la leçon (tableau `الْكَلِمَاتُ الْجَدِيدَةُ` : singulier, pluriel, traduction, phrase) ; schéma (arbre dépouillé / augmenté) ; **tableau-modèle** de la mesure (passé, présent, impératif, nom d'action, avec trois ou quatre exemples sous la mesure) ; **les sens** de la mesure (une ligne arabe, le sens en français, des exemples avec leur sens) ; **règle des harakat** quand elle sert (la damma du présent des verbes de quatre lettres) ; **exercice de production** en fin de partie.
2. **L'arbre** (mesure → exemples) revient de partie en partie : même schéma, ce qui change est mis en évidence. L'app le reprend (`compare`, `breakdown`, `gallery`) plutôt que de redessiner.
3. **Des exemples et des formules arabes courtes**, la traduction française **en dessous**. Les définitions sont en arabe avec leur sens exact en français : on garde la **formule arabe du professeur** pour chaque définition (résumé `الْخُلَاصَةُ`).
4. **La répétition** : chaque partie rappelle la précédente (partie 3 : rappel des parties 1 et 2). Dans l'app : un `review` d'ouverture sans carte, puis la nouveauté, puis la production.
5. **Aucune règle sans exemple, aucun exemple sans mesure** : chaque verbe est donné avec sa mesure et chaque mesure avec ses verbes.

## 12. Procédure d'un chapitre (une conversation par chapitre)

Elle est dans `.claude/skills/nouvelle-lecon/SKILL.md`, § 2 untricies. En bref : le PDF du chapitre joint à la conversation (lu visuellement) → `LURATA_NIVEAU=sarf-1 python3 tools/nouveau_chapitre.py N` → écrire avec le générateur (`tbl_fill` pour les tableaux) → consignes arabes → contrôles et validateur → trois relecteurs indépendants → vérifier chaque remarque → fiche `docs/sources-sarf1-lecon-N.md` → push, CI, lien de l'APK.

## 13. État

| Chapitre | Dossier | État | Fiche |
|---|---|---|---|
| 1 | `l01` | **écrit** | `docs/sources-sarf1-lecon-1.md` |
| 2 | `l02` | **écrit** | `docs/sources-sarf1-lecon-2.md` |
| 3 | `l03` | **écrit** | `docs/sources-sarf1-lecon-3.md` |
| 4 | `l04` | **écrit** | `docs/sources-sarf1-lecon-4.md` |
| 5 | `l05` | **écrit** | `docs/sources-sarf1-lecon-5.md` |
| 6 | `l06` | **écrit** | `docs/sources-sarf1-lecon-6.md` |
| 7 (Révision) | `l07` | **écrit** | `docs/sources-sarf1-lecon-7.md` |
| 8 | `l08` | **écrit** | `docs/sources-sarf1-lecon-8.md` |
| 9 | `l09` | **écrit** | `docs/sources-sarf1-lecon-9.md` |
| Examen final maison | `exam` | **écrit** (81 questions, 100 points, 12/20 pour réussir) | `docs/sources-quiz-sarf1.md` |

**Partie 6 (chapitre 6) : ce que contient vraiment le PDF.** Il ne détaille que `فَعْلَلَ` (verbe de quatre lettres dépouillé) et `تَفَعْلَلَ` (augmenté d'une lettre) ; pour deux lettres ajoutées, son schéma (page 15) ne montre que `اِفْعَلَلَّ`, sans formes ni exemples. Les deux mesures `اِفْعَلَلَّ` et `اِفْعَنْلَلَ` (tome 4, cours 9) sont donc seulement **rappelées** au chapitre 6 (`revue-5`, `revue-3`). Il y apporte aussi deux notions que le tableau du § 2 ne mentionnait pas : `الْمَزِيدُ نَوْعَانِ` (une lettre répétée, ou l'une des dix lettres d'ajout, `سَأَلْتُمُونِيهَا`) et la définition du verbe de quatre lettres augmenté. **À vérifier avec le PDF de la partie 7** : si la synthèse y détaille `اِفْعَلَلَّ` et `اِفْعَنْلَلَ`, le chapitre 7 les enseignera avec leurs quatre formes.

**Partie 7 (chapitre 7) : ce que contient vraiment le PDF.** C'est bien une synthèse (36 pages) : l'arbre de tous les verbes, les quatre formes des neuf mesures du verbe de trois lettres augmenté, puis celles de `تَفَعْلَلَ`, `اِفْعَلَلَّ` et `اِفْعَنْلَلَ` avec leurs sens (`الْمُبَالَغَةُ`, `الْمُطَاوَعَةُ`), et un exercice de **dix-huit verbes** (neuf par page, sans corrigé) : `اِحْرَنْجَمَ … اِنْفَتَلَ`. Tout était déjà enseigné (le tome 4, cours 9, donnait déjà `اِفْعَلَلَّ` et `اِفْعَنْلَلَ`) : le chapitre est un « Révision » **sans carte** (les onze verbes nouveaux de l'exercice ne sont pas traduits par le professeur et n'ont donc pas de carte). Titre arabe retenu : `أَوْزَانُ الْفِعْلِ`. Deux fautes du professeur sont notées dans la fiche (titre de la page 25, `اِقْسَعَرَّ` page 31).

**Partie 8 (chapitre 8) : ce que contient vraiment le PDF.** 22 pages, **aucun exercice**. Le chapitre reprend le nom variable et ses trois lettres (chapitre 1), l'arbre dépouillé / augmenté appliqué aux noms (`ثُلَاثِيٌّ`, `رُبَاعِيٌّ`, `خُمَاسِيٌّ` ; jusqu'à sept lettres pour l'augmenté), les définitions arabes du `جَامِدٌ` et du `مُشْتَقٌّ`, puis la liste des sept dérivés avec un exemple chacun et « chaque sorte a ses mesures » (sans les donner). Les exercices sont de nous : `fill_table` pour peser les sept exemples (`practice-2`), `sort` jāmid / mushtaq, `spot`. Deux exemples de la diapositive 11 ont une graphie douteuse et ne sont pas repris. **La partie 9** (participes actif et passif) donnera les mesures de deux des sept dérivés : le chapitre 8 ne l'anticipe qu'avec les mesures des exemples déjà connues des tomes 2 à 4.

**Partie 9 (chapitre 9) : ce que contient vraiment le PDF.** 21 pages. Il ne s'ouvre pas sur les participes : les pages 3 à 8 **reprennent la partie 8** (`جَامِدٌ` / `مُشْتَقٌّ`, les sept dérivés), puis les pages 9 à 18 donnent les deux participes (définition, deux mesures, règle des « autres verbes », différence d'une voyelle) et la page 19 l'exercice 6 (huit verbes, sans corrigé). Presque tout était déjà enseigné (`medine-t3/l16`, `medine-t4/l02` et `l03`) : le chapitre est surtout des `review` sans carte (`revue-1` à `revue-7`), plus une activité `grammar` sur trois cas à part que l'exercice rencontre (verbe sans complément direct, verbe creux, `اِفْعَلَّ`) et deux activités pour l'exercice 6. Trois cases de l'exercice sont tranchées par la grammaire et à confirmer : `مَقُومٌ`, `مَجْلُوسٌ`, `مُخْضَرٌّ` (actif = passif).
