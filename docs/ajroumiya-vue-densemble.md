# « الْآجُرُّومِيَّةُ » (Al-Ajroumiya) : vue d'ensemble

Cours **bonus** (hors des Tomes de Médine), placé **après `sarf-1`** : l'élève a donc déjà vu tout ce que contiennent les quatre tomes et le cours de morphologie. Support : le cours vidéo du professeur « مبادئ اللغة » (*Cours d'arabe en vidéo*), qui commente **pas à pas le texte de « الْمُقَدِّمَةُ الْآجُرُّومِيَّةُ »** d'Ibn Ājurrūm (mort en 723 H) : chaque passage du texte (`قَالَ الْمُصَنِّفُ رَحِمَهُ اللَّهُ تَعَالَى : …`) est suivi du commentaire du professeur, de ses exemples et de leur analyse (`إِعْرَابٌ`). Texte brut transmis par l'utilisateur au début de la conversation de cadrage (28 novembre) ; **les PDF eux-mêmes ne sont pas dans le dépôt** : voir § 7.

**Décisions prises le 28 novembre** (§ 8) ; **la structure est en place** (§ 1 et § 9 : niveau vide `ajroumiya`, plan `tools/ajroumiya_plan.json`, outils adaptés) ; **à venir** : le nouvel écran « analyse » (§ 8, décision 3, dans son propre commit), puis **un chapitre par conversation, avec son PDF**.

## 0. Ce qu'il faut retenir

1. **Le texte couvre tout le matn**, de l'introduction (`النَّحْوُ`, `الْبَسْمَلَةُ`) jusqu'aux mots au génitif (`الْمَخْفُوضَاتُ`), dans l'ordre d'Ibn Ājurrūm : le discours, l'`إِعْرَابٌ`, les marques, les verbes, les nominatifs, les accusatifs, les génitifs. Le cours compte en réalité **46 leçons** (PDF numérotés, sur Google Drive : § 3).
2. **Le cours est, pour la plus grande part (de l'ordre de 80 %), une reprise** de ce que les tomes 1 à 4 ont enseigné (les tomes de Médine suivent la même grammaire : `الْمُبْتَدَأُ وَالْخَبَرُ`, `كَانَ`, `إِنَّ`, `ظَنَّ`, les compléments, l'état, la précision, l'exception, `الْمَمْنُوعُ مِنَ الصَّرْفِ`, les outils de la condition…). Les quatre chapitres de révision du tome 4 (`r01` à `r04`) reprennent déjà **le même plan par cas** (invariable, nominatif, accusatif, génitif et jussif).
3. **Ce que le cours apporte vraiment** : (a) **le texte d'Ibn Ājurrūm lui-même**, en formules arabes courtes et classiques (définitions à connaître par cœur) ; (b) **l'ordre du matn** (tout est rangé par cas : `الْمَرْفُوعَاتُ` sept, `الْمَنْصُوبَاتُ` quinze, `الْمَخْفُوضَاتُ` trois) ; (c) **quelques notions absentes des tomes** (§ 2 et § 5) ; (d) **l'analyse grammaticale systématique** : le professeur analyse *chaque* exemple selon une formule fixe (`زَيْدٌ : مُبْتَدَأٌ مَرْفُوعٌ وَعَلَامَةُ رَفْعِهِ الضَّمَّةُ الظَّاهِرَةُ`), ce que les tomes 3 et 4 ont introduit mais pas pratiqué à ce rythme.
4. **Conséquence pour l'app** : surtout des `review` sans carte pour les reprises, des `grammar` pour le nouveau, et des exercices d'**analyse** (§ 4 et § 8, décision 3). Les cartes ne concernent que les rares mots nouveaux (§ 6).

## 1. Nom, niveau, structure (proposé)

- Titre affiché : `{ar|النَّحْوُ} • Al-Ajroumiya` (même schéma que `{ar|الصَّرْفُ} • Morphologie 1`). Le niveau porte `"bonus": true` (badge « Cours validé », message « Tu as validé ce cours ! »).
- Niveau **`ajroumiya`** (dossier `app/src/main/assets/content/ar/ajroumiya/`, motif `[a-z0-9-]+` du validateur respecté), ajouté **après `sarf-1`** dans `course.json` (`levels`) ; `level.json` : `id`, `title`, `description`, `source` (« Al-Ajroumiya, cours du professeur »), `bonus`, `chapters` dans l'ordre. Aucun code nécessaire : le menu des tomes lit la liste des niveaux (comme pour `sarf-1`).
- Dossiers et ids `lNN` = **numéro du chapitre de l'app** (et non de la leçon du professeur : un chapitre couvre une à trois leçons) ; `rNN` pour les trois chapitres de révision ; `number` = ordre d'affichage ; ids jamais renommés.
- **Immersion : palier 7** (suite de `sarf-1` : tout le cadre en arabe, règle nouvelle en français la première fois, explication française sur « Pourquoi ? »). Hypothèse de départ : on continue là où on s'était arrêté. Les consignes arabes n'emploient que des termes déjà enseignés ; tout ce que le matn appelle (`فَاعِلٌ`, `مُبْتَدَأٌ`, `مَنْصُوبٌ`, `الْجَرُّ`, `الْجَزْمُ`…) l'est déjà.
- **Outils adaptés (fait)** : `tools/nouveau_chapitre.py` lit le plan `tools/ajroumiya_plan.json` (`LURATA_NIVEAU=ajroumiya python3 tools/nouveau_chapitre.py 3` ou `… r01` crée le chapitre avec ses titres, son `number`, son `label` et le palier 7, **et l'insère à sa place dans l'ordre du plan**, `exam` restant dernier ; le champ `source` vient du plan, `sarf-1` garde le sien) ; `tools/consignes_arabes.py` marche déjà pour tout niveau qui n'est pas un tome ; `tools/controle_translit.py` lit aussi `ajroumiya/` ; `tools/generateur_contenu.py` met `keepHarakat` à vrai pour `ajroumiya` (§ 8, décision 5) ; `deja_enseigne.py`, `lire_chapitre.py`, `controle_qualite.py` et `preview_content.py` fonctionnent avec `LURATA_NIVEAU=ajroumiya`. Le niveau est **vide** dans l'app (menu des tomes : « Bientôt ») : chaque chapitre n'apparaît qu'une fois créé.

## 2. Ce que dit le texte brut, bloc par bloc (lecture à confirmer sur les PDF)

Le texte collé est une extraction de PDF **bien plus mélangée que celle du sarf** (les voyelles, l'ordre des lettres et même l'ordre des mots sont brouillés ; certaines lignes sont illisibles). Ce qui suit est **ma lecture**, jamais une source pour écrire : chaque chapitre se refera sur son PDF, lu visuellement.

| Bloc du matn | Contenu (résumé) | Déjà enseigné (tomes, sarf) | Vraiment nouveau |
|---|---|---|---|
| **A. Introduction** | `النَّحْوُ` : la science des règles qui font connaître la fin des mots ; « la plus importante des sciences de l'arabe » ; exemple coranique de `الْمَسِيحَ` (accusatif : la fin du mot change le sens) ; son statut (`فَرْضُ كِفَايَةٍ`, obligatoire pour qui en a besoin pour comprendre le Coran) ; l'auteur ; la basmala (`اسْمٌ`, `اللَّهُ`, `الرَّحْمٰنُ`, `الرَّحِيمُ`, le `بِ` d'aide) | la définition du naḥw : `medine-t3/q01`, `sarf-1/l01` | l'auteur et le livre ; la basmala analysée ; le statut du naḥw |
| **B. `الْكَلَامُ`** | `هُوَ اللَّفْظُ الْمُرَكَّبُ الْمُفِيدُ بِالْوَضْعِ` : les **quatre conditions** (`لَفْظٌ`, `مُرَكَّبٌ`, `مُفِيدٌ`, `بِالْوَضْعِ`), `الْكَلِمَةُ` / `الْكَلَامُ` ; **les trois parties** : `اسْمٌ`, `فِعْلٌ`, `حَرْفٌ جَاءَ لِمَعْنًى` et leurs définitions (`دَلَّ عَلَى مَعْنًى فِي نَفْسِهِ` avec ou sans temps ; `فِي غَيْرِهِ`) ; les trois temps du verbe ; ce qui est propre au nom, au verbe, ou commun | les trois parties et les trois temps : `medine-t1`, `medine-t2` (usage) ; jamais comme **définition** classique | **Les quatre conditions du `كَلَامٌ`** et les trois définitions arabes |
| **C. Les signes** | Le **nom** se reconnaît à : `الْخَفْضُ`, `التَّنْوِينُ`, `دُخُولُ الْ`, les prépositions (`مِنْ` `إِلَى` `عَنْ` `عَلَى` `فِي` `رُبَّ` `بِ` `كَ` `لِ`) et les lettres du serment (`وَ` `بِ` `تَ`, avec la différence d'emploi des trois) ; le **verbe** à : `قَدْ`, `السِّينُ`, `سَوْفَ`, `تَاءُ التَّأْنِيثِ السَّاكِنَةُ` ; la **particule** : rien de tout cela | `قَدْ` (4 sens) : `medine-t4/l02` ; prépositions et sens : `medine-t4/r04` ; le tanwin : `medine-t1`, `medine-t4/l17` ; futur `سَ` / `سَوْفَ` : `medine-t2/l11` | **Les signes du nom** (`عَلَامَاتُ الِاسْمِ`) comme liste ; `السِّينُ وَسَوْفَ` appelés `التَّنْفِيسُ` ; `تَاءُ التَّأْنِيثِ السَّاكِنَةُ` ; **les lettres du serment** comme famille |
| **D. `الْإِعْرَابُ`** | `تَغْيِيرُ أَوَاخِرِ الْكَلِمِ لِاخْتِلَافِ الْعَوَامِلِ الدَّاخِلَةِ عَلَيْهَا لَفْظًا أَوْ تَقْدِيرًا` ; les **facteurs** (`الْعَوَامِلُ` : le verbe, le sujet, les outils de l'accusatif, du jussif, les prépositions) ; **prononcé / sous-entendu** ; **les trois causes du sous-entendu** (`التَّعَذُّرُ` : `مُوسَى`, `يَسْعَى` ; `الثِّقَلُ` : `الْقَاضِي`, `يَدْعُو` ; `الْمُنَاسَبَةُ` : `كِتَابِي`) ; `الْبِنَاءُ` (déf., quatre voyelles, familles de mots invariables) ; **les quatre iʿrāb** (`الرَّفْعُ` `النَّصْبُ` `الْخَفْضُ` `الْجَزْمُ`) avec leur sens littéral (`الْعُلُوُّ`, `الْقَطْعُ`, `التَّسَفُّلُ`…) et leur définition | tout l'essentiel : `medine-t3/l01` (analyse des mots, variable / invariable, prononcé, sous-entendu), `medine-t4/l01`, `medine-t4/r01` ; les sept noms invariables : `r01` | **Les trois causes du sous-entendu** (`تَعَذُّرٌ`, `ثِقَلٌ`, `مُنَاسَبَةٌ`) ; la définition arabe d'`إِعْرَابٌ` ; **le sens littéral des quatre iʿrāb** ; la règle « le rafʿ et le naṣb se partagent nom et verbe, le khafḍ est au nom, le jazm au verbe » |
| **E. Les marques de l'iʿrāb** | Chaque cas a des **marques de base** (`أَصْلِيَّةٌ`) et des **marques de remplacement** (`فَرْعِيَّةٌ`). **Rafʿ : quatre** : la damma (nom singulier, pluriel brisé, pluriel féminin sain, présent sans rien collé), le `و` (pluriel masculin sain, cinq noms), l'alif (duel), le `ن` (cinq verbes). **Naṣb : cinq** : la fatha, l'alif (cinq noms), la kasra (pluriel féminin sain), le `ي` (duel, pluriel masculin sain), la chute du `ن`. **Khafḍ : trois** : la kasra, le `ي`, la fatha (diptote). **Jazm : deux** : le sukūn, la chute (de la lettre faible ou du `ن`). Définitions : `الْمُفْرَدُ`, `جَمْعُ التَّكْسِيرِ`, `جَمْعُ الْمُؤَنَّثِ السَّالِمِ` (ses conditions), `جَمْعُ الْمُذَكَّرِ السَّالِمِ` (**ses conditions** : un nom propre ou un adjectif, masculin, doué de raison, sans `ة`, sans composé ; ses annexés `أُولُو`, `عَالَمُونَ`, `عِشْرُونَ`…), `الْأَسْمَاءُ الْخَمْسَةُ` (ses conditions), `الْمُثَنَّى`, `الْأَفْعَالُ الْخَمْسَةُ`, `الْمُنْصَرِفُ` / `الْمَمْنُوعُ مِنَ الصَّرْفِ` ; **les quatre sortes de tanwin** (`التَّمْكِينِ`, `التَّنْكِيرِ`, `الْمُقَابَلَةِ`, `الْعِوَضِ`) ; **les trois exceptions** (ce qui ne suit pas la règle : pluriel féminin sain au naṣb, diptote au khafḍ, verbe à finale faible au jazm) ; **résumé : ce qui prend les voyelles / ce qui prend les lettres** | **Presque tout** : `medine-t2/l20`, `l13`, `medine-t4/l01` (cinq noms), `l02` (annexé du pluriel masculin sain), `l16`, `l17` (diptote en entier, mêmes exemples), `r02` à `r04` (les marques de chaque cas) ; les sept catégories de noms et leurs marques : `medine-t3/l01` | **Les quatre sortes de tanwin** ; les définitions arabes précises ; les conditions détaillées du pluriel féminin sain ; **le vocabulaire** `أَصْلِيَّةٌ` / `فَرْعِيَّةٌ`, `النِّيَابَةُ` ; le résumé « voyelles / lettres » |
| **F. `الْأَفْعَالُ`** | `مَاضٍ وَمُضَارِعٌ وَأَمْرٌ` : le passé est toujours sur la fatha (apparente ou sous-entendue ; sukūn avec un pronom mobile, damma avec le `و` de pluriel), l'impératif toujours au jussif (`مَجْزُومٌ` ; le professeur donne **les deux voies**, celle du matn et celle des Basriens) ; le présent (`أَنَيْتُ` ; `نَأْتِي`) toujours au nominatif tant qu'aucun outil ne le fait changer ; **les deux nūn** (insistance et féminin pluriel) | `medine-t4/r01` (passé, impératif, présent invariables), `medine-t4/l16`, `medine-t2/l11` à `l14`, `medine-t3/l13` | **Le `مَاضٍ مَبْنِيٌّ` / `أَمْرٌ مَجْزُومٌ` selon le matn** ; la formule `الزَّوَائِدُ الْأَرْبَعُ` (`أ ن ي ت`) comme moyen de mémoire |
| **G. Les outils du présent** | **`النَّوَاصِبُ` (dix)** : `أَنْ`, `لَنْ`, `إِذَنْ`, `كَيْ` (qui l'accusativent d'eux-mêmes) et `لَامُ كَيْ`, **`لَامُ الْجُحُودِ`**, `حَتَّى`, **`فَاءُ السَّبَبِيَّةِ`**, **`وَاوُ الْمَعِيَّةِ`**, `أَوْ` (par un `أَنْ` sous-entendu, obligatoire ou facultatif) ; **`الْجَوَازِمُ` (dix-huit)** : un seul verbe (`لَمْ`, `لَمَّا`, `أَلَمْ`, `أَلَمَّا`, `لَامُ الْأَمْرِ` et la prière, `لَا` de l'interdiction et de la prière) et **deux verbes** (la condition : `إِنْ`, `إِذْ مَا`, `مَنْ`, `مَا`, `مَهْمَا`, `مَتَى`, `أَيَّانَ`, `أَيْنَ`, `أَنَّى`, `حَيْثُمَا`, `كَيْفَمَا`, `أَيُّ`, et `إِذَا` **en poésie seulement**) ; les **quatre cas** des deux verbes (présent/présent, passé/passé, passé/présent, présent/passé) ; **la réponse liée par `فَ`** (six cas) | `lan`, `lam`, `lammā` : `medine-t2/l17`, `l19`, `l21` ; `kay`, `idhan` : `medine-t4/l08` ; `lām` de l'ordre : `medine-t3/l13` ; la condition : `medine-t3/l14`, `l15`, `medine-t4/r04` (outils, réponse, `فَ`) | **`لَامُ الْجُحُودِ`, `فَاءُ السَّبَبِيَّةِ`, `وَاوُ الْمَعِيَّةِ`, `أَوْ`** et le `أَنْ` sous-entendu (obligatoire ou possible) ; `حَتَّى` en détail ; `أَلَمْ`, `أَلَمَّا` ; `لَا` et `لَامُ` de la prière ; **`إِذَا` jussif en poésie** ; la **classification** des outils (nom / particule, sens : qui, quoi, quand, où, comment) |
| **H. `الْمَرْفُوعَاتُ`** (sept) | `الْفَاعِلُ` (définition, ses règles : `تَاءُ التَّأْنِيثِ`, le verbe reste au singulier, ordre, **`ظَاهِرٌ` / `مُضْمَرٌ`**, les **douze pronoms** sujets) ; `نَائِبُ الْفَاعِلِ` (**trois changements**, voyelles du passif de chaque mesure) ; `الْمُبْتَدَأُ وَالْخَبَرُ` (définitions, **deux sortes de sujet** : nom apparent ou pronom ; **trois sortes de prédicat** : mot seul, phrase, groupe de mots ; le lien, le sujet indéfini) ; **`كَانَ` et ses sœurs (treize)** avec leurs sens et leur conjugaison complète ; **`إِنَّ` et ses sœurs (six)** et leurs sens ; **`ظَنَّ` et ses sœurs (dix)** et leur classement (certitude, probabilité, transformation) ; `التَّوَابِعُ` : ce qui suit le nominatif | `medine-t3/l03` à `l05`, `l10`, `l11`, `l17` ; `medine-t2/l01`, `l02`, `l07`, `l25` ; `medine-t4/l04`, `l06`, `l10`, `r02`, `r03` | **`ظَنَّ` et ses dix sœurs** (`زَعَمَ`, `خَالَ`, `حَسِبَ`, `وَجَدَ`, `اِتَّخَذَ`, `سَمِعَ`…) comme **famille** ; **les treize sœurs de `كَانَ`** réunies (les tomes 2 et 3 n'en ont enseigné que quelques-unes : à vérifier avec `deja_enseigne.py`) ; **les conditions** (`مَا زَالَ`… avec négation, `مَا دَامَ` temporel) ; les sens de chaque sœur de `إِنَّ` |
| **I. `التَّوَابِعُ`** (quatre) | `النَّعْتُ` (déf., **vrai / causal**, les quatre accords sur dix), `الْعَطْفُ` (**dix lettres** et leur sens), `التَّوْكِيدُ` (verbal / de sens ; `النَّفْسُ`, `الْعَيْنُ`, `كُلٌّ`, `جَمِيعٌ`, `عَامَّةٌ`, `أَجْمَعُ`, `أَكْتَعُ`…), `الْبَدَلُ` (**quatre sortes**) | `medine-t1/l08` (substitutif), `l09` (adjectif), `medine-t3/l02` (coordination), `medine-t4/l16` (confirmer par le nūn) | **Presque tout est nouveau en détail** : le nom `النَّعْتُ` et ses deux sortes ; **dix lettres de coordination** et leurs sens ; **le renfort de sens** (`النَّفْسُ` `الْعَيْنُ` `كُلٌّ`…) ; **quatre sortes de `بَدَلٌ`** (`بَدَلُ الْكُلِّ`, `الْبَعْضِ`, `الِاشْتِمَالِ`, `الْغَلَطِ`) |
| **J. `الْمَنْصُوبَاتُ`** (quinze) | `الْمَفْعُولُ بِهِ`, `الْمَصْدَرُ` (= `الْمَفْعُولُ الْمُطْلَقُ`), `ظَرْفُ الزَّمَانِ وَالْمَكَانِ` (listes de noms), `الْحَالُ`, `التَّمْيِيزُ`, `الِاسْتِثْنَاءُ`, `لَا` (`اسْمُ لَا`), `الْمُنَادَى` (cinq sortes), `الْمَفْعُولُ لِأَجْلِهِ`, **`الْمَفْعُولُ مَعَهُ`**, `خَبَرُ كَانَ`, `اسْمُ إِنَّ`, `التَّابِعُ لِلْمَنْصُوبِ` | `medine-t2/l05`, `l08` ; `medine-t3/l02`, `l12` ; `medine-t4/l04`, `l11` à `l15`, `r03` ; `medine-t1/l05` (appel) | **`الْمَفْعُولُ مَعَهُ`** (cité seulement dans les listes des tomes 3 et 4, jamais enseigné) ; **les cinq sortes de `الْمُنَادَى`** et leur cas ; les listes d'adverbes de temps et de lieu du matn ; le **détail des conditions** de chaque complément |
| **K. `الْمَخْفُوضَاتُ`** (trois) | ce qui est au génitif **par la préposition**, **par l'annexion**, **par suite** (`التَّبَعِيَّةُ`) ; **l'annexion se sous-entend de deux façons** : avec `لِ` ou avec `مِنْ` (le matn n'en donne que deux ; un troisième sens, `فِي`, existe chez d'autres grammairiens : à lire sur le PDF avant de le citer) ; le tableau des prépositions et de leurs sens | `medine-t3/l09`, `medine-t4/r04` (prépositions et sens) | **Les deux sens de l'annexion du matn** (`غُلَامُ زَيْدٍ` : `لِ` ; `ثَوْبُ خَزٍّ` : `مِنْ`) ; les lettres du serment comme prépositions ; `مُذْ`, `مُنْذُ` |

**Conclusion de cadrage** : comme pour `sarf-1`, le cours est « une systématisation ». Sa valeur est de **ranger** : tout ce que l'élève sait déjà (tomes 2 à 4) se retrouve dans **le plan du matn** et dans ses **formules arabes**. Les nouveautés de contenu sont moins nombreuses que les titres ne le laissent croire (liste complète au § 5).

## 3. Plan de chapitres (**décidé : 25 chapitres regroupés, plus trois révisions de bloc ; rapprochement avec les 46 leçons du dossier Drive fait**)

Le dossier Drive « Al Ajroumiya » contient **46 leçons** (« Al Ajroumiya - Leçon N.pdf », N de 1 à 46, **aucune ne manque**, vérifié) et un fichier « Al Ajroumiya - Complet.pdf » (51 Mo, la compilation : à ignorer). Chaque leçon est un PDF de diapositives de 14 à 37 pages ; **la page 2 donne le numéro** (« الدرس الأول »…) et chaque PDF **reprend la fin du précédent en rappel** (d'où des diapositives en double d'une leçon à l'autre). Le plan machine est `tools/ajroumiya_plan.json` : le champ `lecons` donne, pour chaque chapitre, les leçons à lire. Le texte collé ne contenait que ~40 coupures ; le vrai découpage est plus fin (voir « Ce que contient chaque leçon » plus bas) : **le plan d'origine à 37 thèmes (§ 3 bis) a été regroupé selon ces 46 leçons.**

Les chapitres de révision de bloc (`label` « Révision N », sans carte, `number` du chapitre qui précède, comme `medine-t4/r01` à `r04`) : `r01` après le chapitre 9, `r02` après le 19, `r03` après le 24. **Tous les titres arabes sont provisoires** (`ar_a_confirmer`) : à lire sur chaque PDF, puis à corriger dans `chapter.json` **et** dans le plan. `Nature` : N = notions nouvelles (`grammar`), R = reprise (`review` sans carte), A = exercices d'analyse. Un chapitre couvre une à trois leçons (jamais plus : un chapitre de ce cours fait environ 20 diapositives par leçon).

| Ch. | Dossier | Titre | Leçons du professeur | Nature |
|---|---|---|---|---|
| 1 | `l01` | Le nahw, l'énoncé et ses trois parties (`الْكَلَامُ وَأَقْسَامُهُ`) | leçon 1 | **N** (quatre conditions, trois définitions) |
| 2 | `l02` | Reconnaître le nom, le verbe et la particule (`عَلَامَاتُ الِاسْمِ وَالْفِعْلِ وَالْحَرْفِ`) | leçon 2 | **N** + R |
| 3 | `l03` | L'iʿrāb et le bināʾ : la fin du mot (`الْإِعْرَابُ وَالْبِنَاءُ`) | leçons 3 et 4 | R + **N** (trois causes, sens littéral) |
| 4 | `l04` | Les marques de l'iʿrāb et la damma (`عَلَامَاتُ الْإِعْرَابِ وَالضَّمَّةُ`) | leçon 5 | R + **N** (sens littéral des quatre) + vocabulaire |
| 5 | `l05` | Les marques du nominatif : le wāw, l'alif et le nūn (`عَلَامَاتُ الرَّفْعِ الْفَرْعِيَّةُ`) | leçons 6 et 7 | R + **N** (conditions du pluriel sain, des cinq noms) |
| 6 | `l06` | Les marques de l'accusatif (`عَلَامَاتُ النَّصْبِ`) | leçons 8 et 9 | R |
| 7 | `l07` | Les marques du génitif (`عَلَامَاتُ الْجَرِّ`) | leçons 10 et 11 | R |
| 8 | `l08` | Le tanwin et le diptote (`الْمَمْنُوعُ مِنَ الصَّرْفِ`) | leçons 12 à 14 | **N** (quatre sortes de tanwin) + R |
| 9 | `l09` | Les marques du jussif et le résumé des marques (`عَلَامَةُ الْجَزْمِ`) | leçon 15 | R + **N** (résumé) |
| — | `r01` | **Révision 1** : Revoir les marques de l'iʿrāb | — | R |
| 10 | `l10` | Les verbes et les outils de l'accusatif du présent (`بَابُ الْأَفْعَالِ وَالنَّوَاصِبُ`) | leçons 16 à 18 | R + **N** (selon le matn ; `لَامُ الْجُحُودِ`, `حَتَّى`, `الْفَاءُ`, `الْوَاوُ`, `أَوْ`) |
| 11 | `l11` | Les outils du jussif : un verbe, deux verbes (`بَابُ الْجَوَازِمِ`) | leçons 19 et 20 | R + **N** (`أَلَمْ`, `أَلَمَّا`, `إِذَا` en poésie) |
| 12 | `l12` | Le nominatif : les sept sortes et le sujet du verbe (`الْمَرْفُوعَاتُ وَالْفَاعِلُ`) | leçons 21 et 22 | R + A |
| 13 | `l13` | Le substitut du sujet (`نَائِبُ الْفَاعِلِ`) | leçons 23 et 24 | R + A |
| 14 | `l14` | Le sujet et le prédicat (`الْمُبْتَدَأُ وَالْخَبَرُ`) | leçons 25 à 27 | R + A |
| 15 | `l15` | Kāna et ses sœurs (`كَانَ وَأَخَوَاتُهَا`) | leçon 28 | R + **N** (les treize) |
| 16 | `l16` | Inna et ses sœurs (`إِنَّ وَأَخَوَاتُهَا`) | leçon 29 | R + A |
| 17 | `l17` | Ẓanna et ses sœurs (`ظَنَّ وَأَخَوَاتُهَا`) | leçon 30 | **N** |
| 18 | `l18` | Les suiveurs : l'adjectif et la coordination (`التَّوَابِعُ : النَّعْتُ وَالْعَطْفُ`) | leçons 31 à 33 | **N** (le plus gros bloc nouveau) |
| 19 | `l19` | Le renfort et le substitut (`التَّوْكِيدُ وَالْبَدَلُ`) | leçons 34 et 35 | **N** |
| — | `r02` | **Révision 2** : Revoir le nominatif et ce qui le suit | — | R |
| 20 | `l20` | Les mots à l'accusatif, le complément d'objet et le complément absolu (`الْمَنْصُوبَاتُ : الْمَفْعُولُ بِهِ وَالْمَصْدَرُ`) | leçons 36 et 37 | R + A |
| 21 | `l21` | L'adverbe de temps et de lieu, et l'état (`ظَرْفُ الزَّمَانِ وَالْمَكَانِ وَالْحَالُ`) | leçons 38 et 39 | R + **N** (listes) |
| 22 | `l22` | La précision et l'exception (`التَّمْيِيزُ وَالِاسْتِثْنَاءُ`) | leçons 40 et 41 | R |
| 23 | `l23` | « Pas de… » (lā) et l'appel (`لَا النَّافِيَةُ لِلْجِنْسِ وَالْمُنَادَى`) | leçons 42 et 43 | R + **N** (cinq sortes d'appel) |
| 24 | `l24` | Le complément de cause et le complément d'accompagnement (`الْمَفْعُولُ لِأَجْلِهِ وَالْمَفْعُولُ مَعَهُ`) | leçons 44 et 45 | R + **N** (`مَعَهُ` entier) |
| — | `r03` | **Révision 3** : Revoir l'accusatif | — | R |
| 25 | `l25` | Les mots au génitif (`الْمَخْفُوضَاتُ`) | leçon 46 | R + **N** (sens de l'annexion) |
| — | `exam` | Le grand défi | examen final maison | voir § 10 |

Défis notés intermédiaires (`qNN`) : **aucun**. Chaque chapitre garde son bilan (`quiz`).

### Ce que contient chaque leçon (lu visuellement sur les couvertures et les premières pages ; à confirmer en lisant la leçon avant d'écrire le chapitre)

| Leçon | Contenu |
|---|---|
| 1 | `النَّحْوُ` (définition, utilité), exemple coranique de `الْمَسِيحَ`, son statut (`فَرْضُ كِفَايَةٍ`), l'auteur et le livre, la basmala (`اسْمٌ`, `اللَّهُ`, `الرَّحْمٰنُ`, `الرَّحِيمُ`, le `بِ`), `الْكَلَامُ` (les quatre conditions), les trois parties (`اسْمٌ` `فِعْلٌ` `حَرْفٌ`) et leurs trois définitions |
| 2 | `الْكَلِمَةُ` (trois parties), les signes du nom (`الْخَفْضُ`, `التَّنْوِينُ`, `الْ`, les prépositions et les lettres du serment, avec leurs sens), ceux du verbe (`قَدْ`, `السِّينُ`, `سَوْفَ`, `تَاءُ التَّأْنِيثِ السَّاكِنَةُ`) et de la particule |
| 3 | rappel ; `بَابُ الْإِعْرَابِ` : définition (`لُغَةً` / `اصْطِلَاحًا`), les facteurs |
| 4 | `الْإِعْرَابُ` : `لَفْظِيٌّ` / `تَقْدِيرِيٌّ` / `مَحَلِّيٌّ`, **les trois causes** du sous-entendu, `الْكَلِمَاتُ الْمَبْنِيَّةُ` |
| 5 | `مَبْنِيٌّ` / `مُعْرَبٌ`, `أَقْسَامُ الْإِعْرَابِ` (les quatre et leurs sens littéral et technique), `بَابُ مَعْرِفَةِ عَلَامَاتِ الْإِعْرَابِ` (marques de base / de remplacement), `الضَّمَّةُ` et ses quatre places, premières listes de vocabulaire |
| 6 | `عَلَامَاتُ الرَّفْعِ الْفَرْعِيَّةُ` : **le `و`** (`جَمْعُ الْمُذَكَّرِ السَّالِمِ` et ses conditions, `الْأَسْمَاءُ الْخَمْسَةُ` et ses conditions), liste de vocabulaire |
| 7 | **l'alif** (le duel, `الْمُثَنَّى`) et **le `ن`** (`الْأَفْعَالُ الْخَمْسَةُ`), résumé |
| 8 | `عَلَامَاتُ النَّصْبِ` : la fatha (trois places), l'alif (cinq noms) |
| 9 | la suite du naṣb : la kasra, le `ي`, la chute du `ن` |
| 10 | rappel du naṣb ; `عَلَامَاتُ الْجَرِّ` : la kasra (trois places), le `ي` (cinq noms, duel, pluriel masculin sain) |
| 11 | le khafḍ : la fatha (diptote) et la vue d'ensemble des marques ; début de `الْمَمْنُوعُ مِنَ الصَّرْفِ` |
| 12 | `الْمَمْنُوعُ مِنَ الصَّرْفِ` : `الْمُنْصَرِفُ`, **les quatre sortes de tanwin** (`التَّمْكِينِ`, `التَّنْكِيرِ`, `الْمُقَابَلَةِ`, `الْعِوَضِ`), définition, pourquoi il ressemble au verbe (la fausse numérotation « 11 » sur la couverture est une faute de copie : c'est la leçon 12) |
| 13 | le diptote : définition et règles (génitif à la fatha, la kasra qui revient avec `الْ` ou l'annexion), les raisons |
| 14 | le diptote : `الْعِلَلُ الْمَعْنَوِيَّةُ` (`الْوَصْفِيَّةُ`, `الْعَلَمِيَّةُ`) et `الْعِلَلُ اللَّفْظِيَّةُ` (six), la règle « une raison de sens + une de forme » |
| 15 | le diptote (schéma de synthèse) ; `عَلَامَةُ الْجَزْمِ` : le sukūn, la chute (lettre faible, `ن`) ; **le résumé** (ce qui prend les voyelles, ce qui prend les lettres) |
| 16 | `بَابُ الْأَفْعَالِ` : `مَاضٍ` `مُضَارِعٌ` `أَمْرٌ`, le passé sur la fatha (les deux voies), l'impératif, les deux nūn, le présent (`الزَّوَائِدُ الْأَرْبَعُ`), `النَّوَاصِبُ` / `الْجَوَازِمُ` en bref |
| 17 | rappel des verbes ; `بَابُ النَّوَاصِبِ` : les dix et leur classement, **les quatre qui accusativent d'eux-mêmes** : `أَنْ` `لَنْ` `إِذَنْ` `كَيْ` |
| 18 | `النَّوَاصِبُ` (2) : `لَامُ كَيْ`, `لَامُ الْجُحُودِ`, `حَتَّى`, `فَاءُ السَّبَبِيَّةِ`, `وَاوُ الْمَعِيَّةِ`, `أَوْ`, le `أَنْ` sous-entendu (facultatif ou obligatoire) |
| 19 | rappel des verbes ; `بَابُ الْجَوَازِمِ` : les dix-huit, **un seul verbe** (`لَمْ`, `لَمَّا`, `أَلَمْ`, `أَلَمَّا`, `لَامُ الْأَمْرِ` et la prière, `لَا` de l'interdiction) |
| 20 | `الْجَوَازِمُ` : **deux verbes** (la condition), `أَرْكَانُ الشَّرْطِ`, les outils, la réponse et `فَ` |
| 21 | `بَابُ الْمَرْفُوعَاتِ مِنَ الْأَسْمَاءِ` : les sept, début de `بَابُ الْفَاعِلِ` (définition, ses cinq règles) |
| 22 | `الْفَاعِلُ` : apparent ou pronom (les douze), règles (le verbe reste au singulier, `تَاءُ التَّأْنِيثِ`) |
| 23 | `الْمَرْفُوعَاتُ` (2) ; `النَّائِبُ عَنِ الْفَاعِلِ` : définition, les trois changements |
| 24 | `النَّائِبُ عَنِ الْفَاعِلِ` (2) : le tableau des formes du verbe au passif (mesures, passé, présent), les pronoms |
| 25 | `الْجُمْلَةُ` (nominale / verbale), `الْمُبْتَدَأُ` et `الْخَبَرُ` (définitions) |
| 26 | `الْمُبْتَدَأُ وَالْخَبَرُ` (2) : sortes de sujet (apparent, pronom), sortes de prédicat, analyse |
| 27 | `الْمُبْتَدَأُ وَالْخَبَرُ` (3), **début de `النَّوَاسِخُ`** et de `كَانَ` (ce début est **repris** en leçon 28 : écrire `كَانَ` à partir de la leçon 28) |
| 28 | `بَابُ كَانَ وَأَخَوَاتِهَا` : les treize, leur travail, leurs sens, leur conjugaison |
| 29 | `النَّوَاسِخُ` (2) : `بَابُ إِنَّ وَأَخَوَاتِهَا` : les six, leur travail, leurs sens, `إِنَّ` / `أَنَّ`, les pronoms collés (tableau) |
| 30 | `النَّوَاسِخُ` (3) : `بَابُ ظَنَّ وَأَخَوَاتِهَا` |
| 31 | `التَّوَابِعُ` : définition, les quatre accords ; `النَّعْتُ` |
| 32 | `النَّعْتُ` : `حَقِيقِيٌّ` / `سَبَبِيٌّ` |
| 33 | `الْعَطْفُ` : les dix lettres |
| 34 | `التَّوْكِيدُ` : `لَفْظِيٌّ` / `مَعْنَوِيٌّ` |
| 35 | `الْبَدَلُ` : les quatre sortes |
| 36 | `بَابُ الْمَنْصُوبَاتِ مِنَ الْأَسْمَاءِ` (les quinze), `الْمَفْعُولُ بِهِ` (verbe transitif / intransitif) |
| 37 | `الْمَفْعُولُ الْمُطْلَقُ` (`الْمَصْدَرُ`) |
| 38 | `الْمَفْعُولُ فِيهِ` / `ظَرْفُ الزَّمَانِ وَظَرْفُ الْمَكَانِ` |
| 39 | `الْحَالُ` |
| 40 | `التَّمْيِيزُ` |
| 41 | `الِاسْتِثْنَاءُ` |
| 42 | `لَا النَّافِيَةُ لِلْجِنْسِ` (début : `النَّوَاسِخُ`) |
| 43 | `النِّدَاءُ` (`الْمُنَادَى`) |
| 44 | `الْمَفْعُولُ لَهُ` / `لِأَجْلِهِ` |
| 45 | `الْمَفْعُولُ مَعَهُ` |
| 46 | `الْمَجْرُورَاتُ مِنَ الْأَسْمَاءِ` (par la préposition, l'annexion, la suite) |

### 3 bis. Les 37 thèmes d'origine (lecture du texte collé, remplacée par le tableau ci-dessus)

Le texte collé donnait 37 thèmes (introduction, signes, `إِعْرَابٌ`, `بِنَاءٌ`, damma, wāw, alif et nūn, naṣb, khafḍ, diptote, jazm, verbes, outils du présent, `فَاعِلٌ`, `نَائِبُ فَاعِلٍ`, `مُبْتَدَأٌ`, `كَانَ`, `إِنَّ`, `ظَنَّ`, `نَعْتٌ`, `عَطْفٌ`, `تَوْكِيدٌ`, `بَدَلٌ`, `مَفْعُولٌ بِهِ`, `مَصْدَرٌ`, `ظَرْفٌ`, `حَالٌ`, `تَمْيِيزٌ`, `اسْتِثْنَاءٌ`, `لَا`, `مُنَادَى`, `لِأَجْلِهِ`, `مَعَهُ`, `مَخْفُوضَاتٌ`) : ils tiennent tous dans les 46 leçons ; la numérotation de la section 5 ci-dessous (« ch. N ») suit le **tableau ci-dessus**.

## 4. Cohérence avec le reste de l'app

- **Même vocabulaire français que les tomes 3 et 4** : « sujet / prédicat » (`الْمُبْتَدَأُ` / `الْخَبَرُ`), « sujet du verbe » (`الْفَاعِلُ`), « substitut du sujet » (`نَائِبُ الْفَاعِلِ`), « complément d'objet » (`الْمَفْعُولُ بِهِ`), « complément absolu » (`الْمَفْعُولُ الْمُطْلَقُ`), « complément de cause », « état », « précision », « exception », « nominatif / accusatif / génitif / jussif », « variable / invariable », « prononcé / sous-entendu », « marque de base / de remplacement ». Les termes nouveaux reçoivent **un seul nom français**, le même dans tout le cours (liste des choix dans la fiche de chaque chapitre).
- **`مُفْرَدٌ` a plusieurs sens** dans ce matn (le professeur le sait et le dit) : « singulier » (le nom qui n'est ni duel ni pluriel), « simple » (un prédicat qui n'est **ni une phrase ni un groupe de mots**, donc un duel ou un pluriel peut être « `مُفْرَدٌ` »), « non annexé » (le nom appelé). **Ne jamais écrire « mufrad = singulier » sans préciser le sens du chapitre**, et ne jamais mélanger les trois dans le même exercice.
- **Deux voies sur l'impératif** : le matn dit « l'impératif est au jussif » (`الْأَمْرُ مَجْزُومٌ`), le tome 4 (`r01`) dit « invariable » (la voie des Basriens, celle des grammairiens plus tardifs). Le professeur donne **les deux** ; le chapitre 10 les présente comme **deux manières de décrire le même fait** (même forme finale), sans trancher qui a raison.
- **L'ordre d'enseignement** : un exercice ne peut exiger que ce qui est enseigné avant lui. Le matn est un plan par cas ; le tome 4 a déjà tout dit, donc les chapitres de reprise peuvent employer librement les notions des tomes, mais **jamais une notion nouvelle du cours avant le chapitre qui la donne** (`لَامُ الْجُحُودِ`, `بَدَلٌ`, `الْمَفْعُولُ مَعَهُ`…).
- **Ids d'éléments uniques dans tout le cours** : `LURATA_NIVEAU=ajroumiya python3 tools/deja_enseigne.py`, puis chercher chaque id (`w:`) dans tout le contenu avant d'écrire `items.json` (comme `w:sarf-2` / `w:sarf` au chapitre 1 de `sarf-1`).
- **Réviser** : les cartes de grammaire des chapitres `review` sans `present` n'ajoutent rien ; vérifier que le planificateur ne propose pas deux fois la même notion (tome 4 et ce cours). Les **cartes du matn** (§ 8, décision 2) sont des phrases (`p:`), pas des mots.

## 5. Ce qui est vraiment nouveau (à enseigner par un `grammar`, jamais en simple `review`)

1. L'auteur, le livre, le statut du naḥw ; la basmala analysée (ch. 1).
2. **Les quatre conditions du `كَلَامٌ`** et les trois définitions arabes (ch. 1).
3. `عَلَامَاتُ الِاسْمِ` : liste et lettres du serment ; `التَّنْفِيسُ` ; `تَاءُ التَّأْنِيثِ السَّاكِنَةُ` (ch. 2).
4. **Les trois causes** du sous-entendu : `التَّعَذُّرُ`, `الثِّقَلُ`, `الْمُنَاسَبَةُ` (ch. 3). **Le sens littéral** des quatre iʿrāb (ch. 3).
5. **Les conditions précises** du pluriel masculin sain, des cinq noms, du pluriel féminin sain (ch. 4 et 5). Les cinq noms et l'annexé du pluriel masculin sain sont déjà au tome 4 (`l01`, `l02`).
6. **Les quatre sortes de tanwin** (ch. 8).
7. **Le passé et l'impératif selon le matn** (ch. 10).
8. **Les outils dont le tome 2 n'a pas parlé** : `لَامُ الْجُحُودِ`, `فَاءُ السَّبَبِيَّةِ`, `وَاوُ الْمَعِيَّةِ`, `أَوْ`, `حَتَّى` (but / cause), `أَلَمْ`, `أَلَمَّا`, `إِذَا` poétique (ch. 10 et 11).
9. **Les treize sœurs de `كَانَ`** réunies, les conditions de `مَا زَالَ` et de `مَا دَامَ` (ch. 15) ; **les dix sœurs de `ظَنَّ`** réunies (ch. 17).
10. **Les quatre `التَّوَابِعُ`** dans leur détail (ch. 18 et 19) : le plus gros bloc nouveau.
11. **`الْمَفْعُولُ مَعَهُ`** (ch. 24) ; **les cinq sortes de `الْمُنَادَى`** (ch. 23).
12. **Les deux sens de l'annexion** (`لِ`, `مِنْ`) (ch. 25).
13. **L'analyse systématique** (`إِعْرَابٌ`, § 4 et § 8 décision 3) sur tous les exemples du professeur.

## 6. Mots nouveaux probables (à confirmer sur les PDF)

Les tableaux « الْكَلِمَاتُ الْجَدِيدَةُ » que le professeur place en fin de PDF (cinq au début du cours, aucun dans la suite d'après le texte) donnent des mots **de grammaire, non des mots de la langue** : `مُخْتَصٌّ`, `مُشْتَرَكٌ`, `قَسَمٌ`, `عَلَامَةٌ`, `تَنْفِيسٌ`, `تَقْلِيلٌ`, `تَقْرِيبٌ`, `عَوَامِلُ`, `تَقْدِيرِيٌّ`, `لَفْظِيٌّ`, `مُنَاسَبَةٌ`, `ثِقَلٌ`, `أَيِّمٌ`, `مَوْضِعٌ`, `أَبَانَ`, `أَعْرَبَ`, `سَبَّبَ`, `أَثَّرَ`, `لَفَظَ`, `نَطَقَ`, `اِسْتَحَالَ`, `قَدَّرَ`, `أَصْلِيٌّ`, `قَطْعٌ`, `نَابَ عَنْ`, `اِشْتَرَكَ`, `تَسَفَّلَ`, `فَرْعِيٌّ`, `مَوَاضِعُ`, `عَاقِلٌ`, `صِفَةٌ`, `سَالِمٌ`, `مُتَّصِلٌ`, `حَمٌ`, `ذُو`, `مَقَامٌ`, `اِشْتَرَطَ`, `تَوَفَّرَ`. Beaucoup sont déjà des cartes (tomes 3 et 4, `sarf-1`) : `deja_enseigne.py` tranche. Ce sont des **termes de grammaire** : pour chacun une carte seulement s'il sert ailleurs (comme `sarf-1/l08`), sinon il est présenté dans l'astuce. Les homographes d'un autre sens reçoivent une nouvelle carte (`w:…-2`), jamais dans le même exercice que leur jumeau.

## 7. Ce qui manque pour écrire, et points à confirmer **maintenant**

- **Les PDF** du chapitre à écrire (sur Drive, téléchargés et lus en image) : la procédure interdit de rédiger depuis un texte brut mélangé, et ce texte-ci l'est **beaucoup**. Chaque chapitre = sa conversation = ses PDF (de un à trois).
- **Les PDF sont sur Google Drive** (dossier « Al Ajroumiya », connecteur Drive branché le 28 novembre) : 46 leçons, toutes présentes. Je télécharge celles du chapitre (`download_file_content`, fichier PDF brut, **lu en image** avec Read et `pages`) ; la lecture de texte du connecteur (`read_file_content`) renvoie du texte extrait mélangé et **n'est pas** une source.
- **Les quiz** du professeur : le texte collé n'en contient aucun (confirmer).
- **Un avis sur l'usage** : chaque PDF porte « L'utilisation de mes vidéos reste libre (…) Par contre j'interdis formellement toute modification (…) et leur utilisation à but lucratif et/ou commercial ». Même cadre que pour les tomes (usage personnel, sans but lucratif, PDF **jamais** dans le dépôt public). Le texte du matn, lui, est dans le domaine public (14ᵉ siècle) ; le commentaire et l'ordre pédagogique sont ceux du professeur : **on reste fidèle** et on dit « selon le professeur » dès que l'avis est le sien.

### Points de langue à trancher AVANT d'écrire (règle n° 1)

1. **L'auteur** : le texte brut donne « أَبُو عَبْدِ اللَّهِ مُحَمَّدُ بْنُ مُحَمَّدِ بْنِ دَاوُدَ الصِّنْهَاجِيُّ » (lecture incertaine : un « محمد » est parfois répété), mort en **723 H**, appelé « ابْنُ آجُرُّومَ » (`آجُرُّومُ` voudrait dire « le pauvre » en amazigh selon le professeur). À lire sur le PDF ; ne rien ajouter de la biographie.
2. **Le verset et son commentaire** (introduction) : `وَالْمَسِيحَ ابْنَ مَرْيَمَ` : le professeur dit que `الْمَسِيحَ` est à l'accusatif (coordonné à ce qui précède) et que la lire au génitif changerait le sens en un **grand associationnisme** (`شِرْكٌ أَكْبَرُ`). Phrase religieuse : la reproduire **fidèlement, attribuée au professeur**, sans l'étendre. Sur quoi `الْمَسِيحَ` est coordonné (`أَحْبَارَهُمْ`, `رُهْبَانَهُمْ`) : lire le PDF, ne pas deviner.
3. **La basmala** : `اِسْمٌ` « de `السُّمُوُّ` » (l'élévation), `اللَّهُ` « de `الْإِلٰهُ` », `الْإِلٰهُ` comme `مَأْلُوهٌ` : ce sont **des avis** (d'autres grammairiens divergent) : écrire « selon le professeur ».
4. **`قَدْ`** : le professeur donne ses sens (certitude, rapprochement du passé, diminution, augmentation, attente ?) ; le tome 4 (`l02`) en a **quatre** : **les aligner mot pour mot** (mêmes termes, mêmes exemples), ne pas en ajouter un cinquième sans source.
5. **`الْأَمْرُ`** : « jussif » (matn) ou « invariable » (tome 4) : § 4. La règle du matn « le passé est toujours sur la fatha » **a des cas** (sukūn, damma) que le professeur donne : ne jamais écrire « toujours » sans eux.
6. **Pluriel masculin sain et son annexé** : la liste des annexés (`أُولُو`, `عَالَمُونَ`, `عِشْرُونَ` à `تِسْعُونَ`, `أَهْلُونَ`, `أَرَضُونَ`, `سِنُونَ`…) est **lue en texte brut** et contient au moins un mot que je ne reconnais pas (`وَابِلُونَ`) : tout vérifier sur le PDF et contre le tome 4 (`l02`).
7. **`حَمٌ`** : le tableau de vocabulaire traduit « beau-frère » ; le sens exact (parent proche du conjoint, selon le dictionnaire) est à vérifier avant d'écrire une carte. Ne pas laisser « beau-frère » seul s'il est trop étroit.
8. **`النَّعْتُ` : « quatre accords sur dix »** (déf. du professeur) : bien lire lesquels et en quoi la règle diffère pour le vrai nom et le causal.
9. **Lettres de coordination** : la liste du matn (dix : `و ف ثُمَّ أَوْ أَمْ إِمَّا بَلْ لَا لٰكِنْ حَتَّى`) ; **`إِمَّا` n'est pas admise comme coordination par tous** : écrire « selon le matn ».
10. **`الْمَفْعُولُ مَعَهُ`** : le texte brut est illisible sur ses conditions (quand le `و` est « avec », quand il est « et », quand l'accusatif est obligatoire / permis) : **le règlement exact est à lire sur le PDF** ; ne rien écrire de mémoire.
11. **`لَا` de négation du genre** et **`الْمُنَادَى`** : reprise du tome 4 (`l04`) et du tome 1 (`l05`) ; les termes du matn (`اسْمُ لَا`, `الْمُنَادَى الْمُفْرَدُ الْعَلَمُ`…) sont à rapprocher des termes déjà enseignés.
12. **Poésie** : l'exemple de `إِذَا` jussif (`وَإِذَا تُصِبْكَ خَصَاصَةٌ فَتَجَمَّلِ`) et tout autre vers du cours : voyelles à lire sur le PDF, source du vers non citée sans le dire.
13. **Fautes de copie du professeur** : fréquentes dans ses diapositives (voir `docs/sources-t4-revision-3.md` et `-4.md`) : noter chaque écart dans la fiche du chapitre et corriger discrètement quand la règle est certaine.

## 8. Décisions prises (réponses de l'utilisateur, 28 novembre)

1. **Découpage : environ 25 chapitres regroupés** (§ 3), plus trois révisions de bloc. Les ids `l01` à `l25`, `r01` à `r03` sont fixés par `tools/ajroumiya_plan.json`.
2. **Le texte du matn en cartes** : **oui**, 20 à 40 phrases courtes **(plafond levé le 29 novembre, après le chapitre 6 : 39 cartes de phrases à ce jour ; voir la règle ci-dessous)** (les définitions : `الْكَلَامُ هُوَ…`, `الْإِعْرَابُ هُوَ…`, `الْفَاعِلُ هُوَ…`), de type `p:` (phrases), lues par la voix, reprises dans **Réviser**. À écrire **exactement comme sur le PDF**, voyelles comprises, jamais de mémoire. Les phrases du matn et les phrases du professeur sont distinguées dans la fiche de chaque chapitre.
3. **L'analyse (`إِعْرَابٌ`) : un nouveau type d'écran « analyse »**, livré dans un **commit séparé avant le premier chapitre qui s'en sert** (le chapitre 3 ou le chapitre 4, selon ce que la leçon demande), avec un APK à essayer sur téléphone. Idée de départ : une phrase du professeur s'affiche mot par mot ; on touche un mot, puis on choisit **sa fonction**, **son cas**, **sa marque** (et « apparente » / « sous-entendue », avec la cause), et la correction recompose l'analyse **dans la formule du professeur** (lue par la voix). **Cahier des charges à écrire avec toi dans la conversation qui construit l'écran** (limites à fixer : 1 phrase, 1 à 4 mots analysés, choix guidés, jamais de saisie de la formule entière ; refusé dans un défi noté, comme `fill_table`). Liste de contrôle : `docs/pedagogie.md` § 4, comme pour `fill_table` (§ 9 de `docs/sarf1-vue-densemble.md`).
4. **Bilans : trois révisions de bloc et l'examen final maison** : `r01` après le chapitre 9 (les marques de l'iʿrāb), `r02` après le chapitre 19 (le nominatif et les suivants), `r03` après le chapitre 24 (l'accusatif) ; `exam` à la fin (§ 10). Pas de défis intermédiaires.
5. **Voyelles** (point que j'ai posé sans question : **hypothèse retenue, dis-moi si elle est fausse**) : `keepHarakat` activé pour tout le niveau, car les marques de l'iʿrāb sont des voyelles et aucune question ne doit dépendre d'une voyelle masquée (`tools/generateur_contenu.py` le fait déjà pour `ajroumiya`).

**Règle des cartes de phrases `p:` (décidée le 29 novembre, l'utilisateur ayant laissé le choix « le plus optimal, sans amoindrir le cours »)** : le plafond de 40 est **levé**. Raison : les cartes du matn sont l'apport propre de ce cours (les formules d'Ibn Ājurrūm à connaître par cœur), elles ne coûtent rien à l'élève (la répétition espacée n'en propose que quelques-unes par séance) et en retirer appauvrirait le cours. Mais on garde le cours **net** : **chaque passage du matn (`قَالَ الْمُصَنِّفُ…`) est une carte**, écrit exactement comme sur le PDF ; **une définition ou une règle du professeur** n'est une carte que si c'est une formule courte à retenir mot pour mot (`جَمْعُ الْمُذَكَّرِ السَّالِمُ مَا دَلَّ عَلَى…`), **jamais** une paraphrase, un exemple ou une explication d'oral (ceux-ci restent dans les astuces) ; jamais deux cartes qui disent la même chose.

Hypothèses retenues sans les redemander : palier d'immersion 7 ; niveau `ajroumiya` ; titre `{ar|النَّحْوُ} • Al-Ajroumiya` ; cours bonus (`bonus: true`), placé après `sarf-1` ; un chapitre par conversation avec son PDF ; examen maison à la fin.

## 9. Étapes suivantes

1. **Fait** : la structure (niveau vide `ajroumiya`, `tools/ajroumiya_plan.json`, outils adaptés, procédure dans `.claude/skills/nouvelle-lecon/SKILL.md` § 2 duotricies), dans un commit séparé du cadrage.
2. **Fait** : l'écran « analyse » (décision 3, § 13), dans un commit séparé, avant le chapitre 3.
3. **Chapitre par chapitre** : le PDF du chapitre joint à la conversation (lu **visuellement**), `LURATA_NIVEAU=ajroumiya python3 tools/nouveau_chapitre.py N` (ou `r01`), puis la procédure de la compétence `nouvelle-lecon`.
4. **À la fin** : l'examen maison (`exam`, § 10).

## 10. L'examen final maison (`exam`, dernier chapitre de `ajroumiya`)

Même cadre que `sarf-1` (`docs/sarf1-vue-densemble.md` § 10) : après **tous** les chapitres, dans une conversation à part ; dossier `exam` à une partie, activité `exam`, `label` « Le grand défi », `immersion` 7, que des écrans `question` et `multi`, une seule tentative par question, voyelles toujours affichées (`keepHarakat`), **note sur 20, réussi à 12/20**, énoncés **en arabe** avec traduction dans `hint`. Questions écrites par nous (le professeur n'en donne pas) : **le dire dans la fiche** `docs/sources-quiz-ajroumiya.md`, chaque réponse établie par la grammaire, vérifiée contre ce que le cours enseigne, relue par trois relecteurs indépendants. **Contenu visé** (cent questions environ, 100 points) : les quatre conditions du `كَلَامٌ`, les signes du nom et du verbe, la cause du sous-entendu, la marque d'un cas pour un mot donné (les quatre cas, les cinq noms, le duel…), le tanwin, le passé / présent / impératif selon le matn, l'outil qui accusative ou jussive, la réponse liée par `فَ`, le type de `بَدَلٌ` / de `تَوْكِيدٌ` / de coordination, la sœur de `كَانَ`, `إِنَّ` ou `ظَنَّ`, la sorte de `الْمُنَادَى`, le sens de l'annexion. **Piège** : pas de `fill_table` dans un défi noté ; les questions d'analyse deviennent des QCM dont les choix ne diffèrent que par la fonction, le cas **ou** la marque (jamais deux à la fois).

## 11. Comment le professeur construit ses cours (à suivre dans chaque chapitre)

Observé dans les PDF (même moule que « Introduction au sarf » : `docs/sarf1-vue-densemble.md` § 11, avec en plus le matn) :
1. **Le passage du matn** (`قَالَ الْمُصَنِّفُ رَحِمَهُ اللَّهُ تَعَالَى : …`) **d'abord**, dans un encadré, puis son commentaire.
2. **Le mot clé défini** (`لُغَةً`, `اِصْطِلَاحًا` : sens littéral, puis sens technique), un schéma (arbre), les **exemples**, puis **leur analyse** (`إِعْرَابٌ`) dans la formule fixe : `X : fonction مَرْفُوعٌ / مَنْصُوبٌ / مَجْرُورٌ / مَجْزُومٌ وَعَلَامَةُ … كَذَا`.
3. **Des tableaux** d'exemples qui montrent *chaque cas* et *chaque marque* côte à côte (ce que l'app reprend par `compare`, `table`, `gallery`).
4. **Des versets et des hadiths** comme exemples (voyelles : lire le PDF ; ne jamais citer un verset de mémoire).
5. **La répétition** : chaque PDF commence par un rappel du précédent (une barre de menu récapitulative en bas de page : `الِاسْمُ` → `مُعْرَبٌ` / `مَبْنِيٌّ` → `الرَّفْعُ` `النَّصْبُ` `الْجَرُّ` `الْجَزْمُ`). Dans l'app : un `review` d'ouverture sans carte, la nouveauté, puis la production.
6. **Aucune règle sans exemple analysé**, aucun exemple sans sa cause.

## 12. État

| Chapitre | Dossier | État | Fiche |
|---|---|---|---|
| Structure (niveau, plan, outils) | | **en place** (niveau vide) ; **rapprochement avec les 46 leçons Drive fait** (champ `lecons` du plan) | |
| Écran « analyse » | | **livré** (type `analysis`, 29 novembre ; format `docs/content-format.md` § 9.17, cahier des charges § 13) | |
| 1 | `l01` | **écrit** (13 activités, 133 écrans ; 7 mots et 6 phrases de matn en cartes ; aucun code nouveau ; 8 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-1.md` |
| 2 | `l02` | **écrit** (14 activités, 123 écrans ; 10 mots et 6 phrases de matn en cartes ; aucun code nouveau ; 6 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-2.md` |
| 3 | `l03` | **écrit** (15 activités, 133 écrans ; 10 mots et 9 phrases en cartes ; premier chapitre à utiliser l'écran « analyse », 15 écrans ; 5 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-3.md` |
| 4 | `l04` | **écrit** (11 activités, 91 écrans plus un bilan de 15 ; 3 mots et 5 phrases en cartes ; 15 écrans « analyse » ; aucun code nouveau ; 4 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-4.md` |
| 5 | `l05` | **écrit** (15 activités, 147 écrans plus un bilan de 16 ; 7 mots et 7 phrases en cartes ; 21 écrans « analyse » ; aucun code nouveau ; 9 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-5.md` |
| 6 | `l06` | **écrit** (17 activités, 146 écrans plus un bilan de 16 ; 3 mots et 6 phrases de matn en cartes ; 35 écrans « analyse » ; aucun code nouveau ; 14 formules arabes ajoutées) | `docs/sources-ajroumiya-lecon-6.md` |
| 7 | `l07` | **écrit** (14 activités, 132 écrans plus un bilan de 16 ; 1 mot et 4 phrases de matn en cartes ; 20 écrans « analyse » ; aucun code nouveau ; 8 formules arabes ajoutées ; la leçon 11, p. 11 à 17 — états du nom, quatre sortes de tanwin, définition du diptote — est laissée au chapitre 8) | `docs/sources-ajroumiya-lecon-7.md` |
| 8 | `l08` | **écrit** (17 activités, 147 écrans plus un bilan de 16 ; 10 mots et 3 formules du professeur en cartes ; 8 écrans « analyse » ; aucun code nouveau ; 10 formules arabes ajoutées ; les leçons 11 (p. 10 à 17) à 14 : les trois états du nom, les quatre sortes de tanwin, puis le diptote repris du tome 4) | `docs/sources-ajroumiya-lecon-8.md` |
| 9 | `l09` | **écrit** (12 activités, 127 écrans plus un bilan de 15 ; 2 mots et 12 phrases de matn en cartes ; 23 écrans « analyse » ; aucun code nouveau ; 13 formules arabes ajoutées ; le jussif (sukūn, suppression de la lettre défectueuse, suppression du nūn) et le bilan du livre : les quatre sortes qui varient par les voyelles, les trois exceptions, les quatre sortes qui varient par les lettres) | `docs/sources-ajroumiya-lecon-9.md` |
| Révision 1 | `r01` | **écrit** (11 activités `review` sans carte ni `grammar`, 142 écrans plus un bilan de 16 ; recopies d'écrans déjà relus des chapitres 3 à 9 et rappels recopiés des cartes du matn ; 6 exercices nouveaux ; 23 écrans « analyse » ; aucun code nouveau ; 1 formule arabe ajoutée ; aucun PDF) | `docs/sources-ajroumiya-revision-1.md` |
| 10 | `l10` | **écrit** (22 activités, 209 écrans plus un bilan de 16 ; 12 phrases `p:` et 9 mots en cartes ; 28 écrans « analyse » ; aucun code nouveau ; 6 formules arabes ajoutées ; les trois verbes, le passé selon l'auteur et selon les Basriens, l'impératif, le présent (les quatre lettres, le nūn d'insistance, le nūn des femmes), puis les dix outils de l'accusatif en trois groupes ; le lām du but, le lām du déni, `حَتَّى`, le fā', le wāw et `أَوْ` n'ont pas d'écran « analyse » quand la particule est collée au verbe) | `docs/sources-ajroumiya-lecon-10.md` |
| 11 | `l11` | **écrit** (16 activités, 162 écrans dont un bilan de 15 ; 5 phrases `p:` et 6 mots en cartes ; 20 écrans « analyse » ; aucun code nouveau ; 7 formules arabes ajoutées ; les dix-huit outils du jussif (matn), ceux d'un seul verbe (`لَمْ`, `لَمَّا`, `أَلَمْ` et `أَلَمَّا`, le lām de l'ordre et de la prière, le `لَا` de l'interdiction) puis la condition (douze outils et leurs sens, versets analysés, quatre états passé / présent, réponse liée par `فَ`, `إِذَا` en poésie) ; beaucoup de reprises du tome 3 `l15`) | `docs/sources-ajroumiya-lecon-11.md` |
| 12 | `l12` | **écrit** (19 activités, 182 écrans dont un bilan de 15 ; 5 phrases `p:` et 8 mots en cartes ; 10 écrans « analyse » (sujets apparents seulement : un pronom collé n'est pas un mot de la phrase) ; aucun code nouveau ; 26 formules arabes ajoutées ; les sept mots au nominatif, le sujet du verbe (définition du livre et du professeur morceau par morceau, nom apparent / pronom, ses cinq règles, le sujet apparent sous dix formes), les douze pronoms du livre, les quatre points de vue, les six pronoms visibles et les trois tableaux de `ضَرَبَ`) | `docs/sources-ajroumiya-lecon-12.md` |
| 13 | `l13` | **écrit** (17 activités, 157 écrans dont un bilan de 15 ; 4 phrases `p:` et 8 mots en cartes ; 9 écrans « analyse » (verbes au passif et substituts apparents : un pronom collé n'est pas un mot de la phrase) ; aucun code nouveau ; 4 formules arabes ajoutées ; les raisons de supprimer le sujet, la définition du livre et du professeur, les trois changements, le passif du verbe sain, creux, doublé et des mesures augmentées, les règles du substitut (six), ses deux sortes avec le schéma en quatre cases, les douze pronoms et les tableaux du passé et du présent de `ضُرِبَ`) | `docs/sources-ajroumiya-lecon-13.md` |
| 14 à 19 | `l14` à `l19` | à faire | |
| Révision 2 | `r02` | à faire | |
| 20 à 24 | `l20` à `l24` | à faire | |
| Révision 3 | `r03` | à faire | |
| 25 | `l25` | à faire | |
| Examen final maison | `exam` | à faire | `docs/sources-quiz-ajroumiya.md` |

## 13. L'écran « analyse » (`analysis`) : cahier des charges et choix

**Besoin** : le professeur analyse chaque exemple dans une formule fixe (`X : fonction مَرْفُوعٌ / مَنْصُوبٌ / مَجْرُورٌ / مَجْزُومٌ وَعَلَامَةُ … كَذَا`, avec `الظَّاهِرَةُ` ou `الْمُقَدَّرَةُ مَنَعَ مِنْ ظُهُورِهَا` + la cause). Cela revient dans **presque tous** les chapitres du cours (une vingtaine) ; aucun type existant ne le couvre (`typing` : une réponse libre ; `sort` : une carte, une catégorie). Les exemples du chapitre 3 (leçon 3 du professeur) donnent la forme : `مُوسَى` (`فَاعِلٌ`, `مَفْعُولٌ بِهِ`, `اِسْمٌ مَجْرُورٌ`, marque sous-entendue par `التَّعَذُّرُ`), `الْقَاضِي` (`الثِّقَلُ`, et la fatha apparente à l'accusatif), `كِتَابِي` (`الْمُنَاسَبَةُ`).

**Choix de l'utilisateur** (29 novembre) :
1. **Correction étape par étape** : chaque étape se corrige aussitôt (une seule tentative) et la formule du professeur se construit sous la phrase, morceau par morceau. Pas de « Vérifier » : l'écran se corrige au fil des gestes, comme `sort`.
2. **Pastilles en arabe avec le français en petit** dessous (`fr` facultatif, donné à toutes les pastilles de l'étape ou à aucune ; le chapitre choisit selon la nouveauté du terme).
3. **Traduction française sur un bouton « Traduire »** : la formule arabe est affichée et lue ; le bouton ouvre sa traduction (`fr` de chaque mot analysé).

**Choix par défaut** (non demandés, à contester) : 1 à 8 mots dans la phrase, **1 à 4 mots analysés** (dans l'ordre de la phrase, le mot en cours est mis en valeur), 2 à 5 étapes par mot et 12 en tout, 2 à 5 pastilles par étape (une seule juste) ; jamais de saisie de la formule entière ; le mot à analyser est imposé (choisir lequel analyser est un autre exercice : `spot`) ; la phrase est lue à l'ouverture et la formule de chaque mot dès qu'il est fini (réglage « lecture automatique ») ; le français de la phrase n'apparaît qu'à la fin ; un écran sans faute est juste, sinon « juste avec remarque » (comme `sort`) ; **refusé dans un défi noté** (`test`, `exam`) comme `fill_table` : les questions d'analyse de l'examen sont des QCM (`question`) dont les choix ne diffèrent que par la fonction, le cas **ou** la marque.

**Forme des étapes** (formule du professeur, dans cet ordre) : la fonction (`فَاعِلٌ`, `مَفْعُولٌ بِهِ`, `خَبَرٌ`, `اِسْمٌ`…), le cas (`مَرْفُوعٌ`…), la marque (`وَعَلَامَةُ رَفْعِهِ` + `الضَّمَّةُ`…), apparente ou sous-entendue (`الظَّاهِرَةُ` / `الْمُقَدَّرَةُ`), et, si elle est sous-entendue, la cause (`مَنَعَ مِنْ ظُهُورِهَا` + `التَّعَذُّرُ` / `الثِّقَلُ` / `الْمُنَاسَبَةُ`). La formule est calculée par le code (`AnalysisScreen.formula`) à partir des pastilles justes et des `lead` : **le contenu écrit chaque étape**, il n'y a pas d'étapes conditionnelles (un mot dont la marque est sous-entendue a une étape de plus).

**Liste de contrôle** (`docs/pedagogie.md` § 4) : modèle (`Model.kt`, `AnalysisScreen`), validateur (`checkAnalysis`, bornes, pastilles uniques, `answer`, français tout ou rien), audio (`Audio.needs` : phrase + formules), moteur (`PreparedAnalysis`), tests (`AnalysisTest`, `AnalysisValidatorTest`, « tout le cours se joue »), app (`PlayerViewModel`, `AnalysisViews.kt`, aiguillage et barre du bas de `ActivityScreen`, `strings.xml`), aperçu (`tools/preview_content.py`), docs (`content-format.md` § 9.17, `pedagogie.md`), durée (`TimeEstimate`), générateur (`analyse`, `ana_word`, `ana_step`).

**Reste** : essayer l'écran sur téléphone (APK d'essai), puis l'utiliser dès le chapitre 3 ; si le chapitre 3 montre un besoin non couvert (par exemple une étape à réponses multiples, ou toucher soi-même le mot à analyser), l'ajouter dans un commit séparé.
