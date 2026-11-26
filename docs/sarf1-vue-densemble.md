# « الصَّرْفُ • Morphologie 1 » : vue d'ensemble

Cours **bonus** (hors des Tomes de Médine), placé **après le tome 4** : l'élève a donc déjà vu tout ce que contiennent les quatre tomes. Support : le cours du professeur « Introduction au sarf » (en 9 parties, `Introduction 1` à `Introduction 9`, texte brut transmis par l'utilisateur au début de la conversation de cadrage ; **les PDF eux-mêmes ne sont pas dans le dépôt** : voir « Ce qui manque pour écrire »). Le cours suivant, plus avancé, s'appellera « الصَّرْفُ • Morphologie 2 » (l'utilisateur a écrit « Morphologie 1 » deux fois : je suis parti sur « 2 » ; à confirmer).

## 1. Nom, niveau, structure

- Titre affiché : `{ar|الصَّرْفُ} • Morphologie 1` (le titre d'un niveau est affiché par `RichText` : le balisage `{ar|…}` y fonctionne ; le titre sera vérifié dans `HomeScreen.kt` l. 202 et 216 au moment de la création).
- Niveau `sarf-1` (dossier `app/src/main/assets/content/ar/sarf-1/`), ajouté à la fin de `levels` dans `course.json` ; `level.json` : `id` `sarf-1`, `chapters` listés dans l'ordre. Aucun code n'est nécessaire : le menu des tomes lit la liste des niveaux (comme pour le tome 4) ; l'id respecte le motif `[a-z0-9-]+` du validateur. Le futur niveau avancé sera `sarf-2`.
- Dossiers et ids `lNN` = numéro de la partie du professeur (`Introduction N` → `l0N`), `number` = ordre d'affichage, comme aux tomes 2 à 4. Les ids ne sont jamais renommés.
- Outils à adapter **avant** le premier chapitre (petits correctifs, sans effet sur les tomes) : `tools/nouveau_chapitre.py` écrit `"source": "Tome de Médine {niveau_nom[-1]}, leçon N"` (donnerait « Tome de Médine 1 » pour `sarf-1`), et `tools/consignes_arabes.py` a `medine-t3` / `medine-t4` par défaut ; `LURATA_NIVEAU=sarf-1` fonctionne pour `generateur_contenu.py`, `lire_chapitre.py`, `controle_qualite.py` et `deja_enseigne.py` (le préfixe d'id affiché sera `sarf-1/`).
- **Immersion** : palier **7** proposé (suite du tome 4 : tout le cadre en arabe, règle nouvelle en français la première fois, explication française sur « Pourquoi ? »). Vocabulaire des consignes : seulement ce que le tome 3 (« Les mots de la classe ») et les tomes suivants ont enseigné ; les termes de sarf des consignes (`مُجَرَّدٌ`, `مَزِيدٌ فِيهِ`, `وَزْنٌ`, `الْمِيزَانُ الصَّرْفِيُّ`, `ثُلَاثِيٌّ`, `رُبَاعِيٌّ`, `اسْمُ الْفَاعِلِ`…) sont déjà enseignés (tome 3, chapitres 4 et 16 ; tome 4, chapitres 2 à 9).

## 2. Ce que dit le texte brut, partie par partie (lecture à confirmer sur les PDF)

Le texte collé est une extraction de PDF : les harakat et l'ordre des lettres sont mélangés, les en-têtes portent à tort « LIVRE DE MEDINE TOME 3 » (modèle de page réutilisé : sans importance). Les contenus ci-dessous sont **ma lecture**, jamais une source pour écrire.

| Partie | Contenu | Déjà enseigné (tomes 1 à 4) | Vraiment nouveau |
|---|---|---|---|
| 1 | Définitions de `النَّحْوُ` (la terminaison des mots) et de `الصَّرْفُ` (la construction des mots) ; **les cinq différences** (le sarf ne regarde ni la terminaison, ni les noms invariables et les particules, ni les mots de moins de trois lettres, ni la place du mot dans la phrase ; il regarde la construction) ; l'exemple `زَيْدٌ` analysé des deux façons (sujet au nominatif / nom de trois lettres sur la mesure `فَعْلٌ`) ; la famille de `كَتَبَ` (racine et lettres ajoutées) ; la balance `فَعَلَ` (`فَاءٌ`, `عَيْنٌ`, `لَامٌ`), les harakat recopiées (`كَرُمَ` = `فَعُلَ`, `كَاتَبَ` = `فَاعَلَ`, `تَكَاتَبَ` = `تَفَاعَلَ`, `مَكْتَبٌ` = `مَفْعَلٌ`, `كِتَابٌ` = `فِعَالٌ`) ; dépouillé / augmenté ; vocabulaire (`الْمِيزَانُ`, `وَزْنٌ`, `مُجَرَّدٌ`, `مَزِيدٌ`, `حَالٌ`, `بِنَاءٌ`…) | La balance et tout ce qui suit : **tome 3, cours 16** (`medine-t3/l16`, grammar-1 et grammar-2) | Les deux définitions, les cinq différences, l'analyse de `زَيْدٌ`, `أَبْنِيَةٌ` / `أَحْوَالٌ` |
| 2 | Le verbe dépouillé : trois ou quatre lettres (`فَعَلَ`, `فَعْلَلَ`), toutes les lettres sont la racine ; **les six portes** du verbe de trois lettres au passé, au présent et à l'impératif (trois diapositives) ; les dictionnaires classés par la racine (`كَاتَبَ` se cherche à `كَتَبَ`) ; exercice 1 : donner les mesures de sept verbes (`أَكَلَ`, `عَلِمَ`, `نَعِمَ`, `سَعَى`, `فَقِهَ`, `جَلَسَ`, `قَرَأَ`) | Les six portes : tome 3, cours 16 (grammar-3) ; impératif : tome 2 | Les dictionnaires classés par la racine ; l'exercice (production) |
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
| 7 | `l07` | Tous les verbes ensemble | Introduction 7 | **synthèse** : probablement un chapitre `label` « Révision » (que des rappels et l'exercice mélangé) |
| 8 | `l08` | Le nom : variable, dépouillé, augmenté, jāmid, mushtaq | Introduction 8 | `grammar` (nouveau) |
| 9 | `l09` | Les participes actif et passif | Introduction 9 | `grammar` + production |

Défis notés (`q01`…) et grand défi (`exam`) : **seulement si le professeur fournit ses quiz** (c'est la règle des tomes). Sinon, chaque chapitre garde son bilan (`quiz`) et on peut proposer un dernier bilan du cours, clairement non issu du professeur.

## 4. Cohérence avec le reste de l'app

- **Même vocabulaire français que les tomes 3 et 4** : « mesure » (`وَزْنٌ`, pas « modèle » ni « forme » pour désigner `فَاعَلَ`), « balance morphologique », « dépouillé / augmenté », « lettre ajoutée », « nom d'action » (`الْمَصْدَرُ`), « participe actif / passif », « nom de lieu et de temps », « nom d'outil », « forme d'intensité » (`صِيغَةُ الْمُبَالَغَةِ`). Les quatre sens de mesures déjà donnés au tome 4 sont repris tels quels (même traduction), pas reformulés.
- **Homonymie à expliquer** : `الصَّرْفُ` est déjà apparu au tome 4, cours 17, dans `الْمَمْنُوعُ مِنَ الصَّرْفِ`, avec le sens « tanwin » (`الصَّرْفُ هُوَ التَّنْوِينُ`). Au chapitre 1, dire que le mot a ici le sens de la science de la construction des mots (même famille de mots que `تَصْرِيفٌ`, la conjugaison) ; **ne rien affirmer d'autre sur leur lien sans source** (point de langue à vérifier avant de l'écrire).
- **Ordre d'enseignement** : un exercice ne peut exiger que ce qui est enseigné avant lui. Les tableaux à quatre colonnes demandent le nom d'action de chaque mesure : le chapitre doit donc le présenter (ou le rappeler) avant l'exercice.
- **Ids d'éléments uniques dans tout le cours** : lancer `LURATA_NIVEAU=sarf-1 python3 tools/deja_enseigne.py` et chercher chaque id avant d'écrire `items.json` (de nombreux verbes sont déjà des cartes : `w:…` existants, à ne pas redoubler).
- **Réviser** : les cartes de grammaire des chapitres `review` sans `present` n'ajoutent rien ; vérifier que le planificateur ne propose pas deux fois la même notion (tome 3 cours 16 et sarf-1 chapitre 1).
- **Exercices de production** : le professeur demande surtout d'**écrire** (la mesure, les quatre formes, les participes). L'app sait déjà faire des `typing` avec le clavier arabe (une réponse par écran, voyelles obligatoires au besoin : `docs/content-format.md` § 9.7). Un tableau à remplir en quatre cases serait plus fidèle : à décider au chapitre 3 (voir `docs/pedagogie.md` § 4 avant d'inventer un type d'écran ; sinon, découper chaque verbe en quatre écrans).

## 5. Mots nouveaux probables (à confirmer sur les PDF)

Absents des 4 tomes (contrôle sur les consonnes, lecture du texte brut donc incertaine) : `بِنَاءٌ`, `أَحْوَالٌ` (pluriel de `حَالٌ`), `زِيَادَةٌ`, `جَامِدٌ`, `خُمَاسِيٌّ`, `كَرُمَ`, `كَثُرَ`, `عَظُمَ`, `سَبَّحَ`, `بَدَّعَ`, `أَبْحَرَ`, `تَطَبَّبَ`, `تَكَرَّمَ`, `تَصَبَّرَ`, `تَوَسَّدَ`, `تَعَطَّرَ`, `اِسْتَخْرَجَ`, `اِقْعَنْسَسَ`, `حَاسَبَ`, `أَنْعَمَ`, `تَكَاتَبَ`, `اِسْتَكْتَبَ`, `بَايَعَ`, `لَاوَمَ`, `تَبَايَعَ`, `تَلَاوَمَ`, `تَمَعَّنَ`, `تَغَرْبَلَ`, `تَهَجَّدَ`, `الصِّفَةُ الْمُشَبَّهَةُ`, `صِيغَةُ الْمُبَالَغَةِ`, `اسْمُ التَّفْضِيلِ`. Beaucoup ne sont que des **exemples de mesure** : une carte seulement s'ils sont utiles ailleurs (sinon présentés dans l'astuce, sans carte).

## 6. Points de langue à trancher AVANT d'écrire (règle n° 1)

1. **Définitions du professeur** (partie 1) : le français dit « la terminaison des mots » / « la construction des mots » ; l'arabe exact (`أَحْوَالُ أَوَاخِرِ الْكَلِمَاتِ إِعْرَابًا وَبِنَاءً` ?) doit être lu sur le PDF, pas reconstitué.
2. **Exercice de la partie 2** : `أَكَلَ` (impératif `كُلْ`, la hamza tombe : la mesure `اُفْعُلْ` ne s'applique pas telle quelle), `نَعِمَ` (les dictionnaires donnent plus d'une voyelle au présent : `يَنْعَمُ`, `يَنْعِمُ`, aussi `نَعُمَ` ; accepter toutes les réponses attestées), `سَعَى` (finale défectueuse, impératif `اِسْعَ`), `قَرَأَ` : demander la clé du professeur.
3. **Exercice de la partie 9** : le participe **passif d'un verbe intransitif** (`قَامَ`, `جَلَسَ`, `اِخْضَرَّ`) n'est pas employé seul (il demande une préposition : `مَجْلُوسٌ فِيهِ` / `عَلَيْهِ`) ; ne jamais écrire sans source ce que le professeur attend, et accepter les deux formes si elles sont attestées.
4. **Maximum de sept lettres** pour un nom augmenté et **minimum de trois** pour un nom variable : à relire sur le PDF avec les exemples exacts.
5. **`أَشْأَمَ` « entrer en Syrie »** (partie 3) : vérifier la graphie et le sens avant de le citer (je ne l'ai lu qu'en texte brut).
6. Toute forme dérivée de mesure rare (`اِقْعَنْسَسَ`, `تَغَرْبَلَ`, `تَمَعَّنَ`) : voyelles à lire sur le PDF.

## 7. Ce qui manque pour écrire

- **Les PDF du professeur** (9 parties, ou au moins ceux du chapitre à écrire) : la procédure interdit de rédiger de mémoire ou depuis un texte brut mélangé. À joindre à la conversation du chapitre concerné (un chapitre par conversation, comme aux tomes).
- Les **quiz** du professeur pour ce cours, s'il y en a.
- Les décisions du § 8.

## 8. Décisions à confirmer avec l'utilisateur

1. Nom du cours avancé : « Morphologie 2 » (l'utilisateur a écrit deux fois « 1 ») ?
2. Palier d'immersion : 7 (recommandé, comme la fin du tome 4) ou plus doux ?
3. La partie 7 (synthèse) : un chapitre « Révision » (recommandé) ou fondue dans les autres ?
4. Les tableaux à quatre formes : un écran par forme (rapide, aucun code) ou un nouveau type d'écran « tableau à remplir » (meilleur, du code à écrire et à tester sur le téléphone) ?
5. Défis du professeur : existent-ils ? Sinon, un bilan final maison est-il souhaité ?
