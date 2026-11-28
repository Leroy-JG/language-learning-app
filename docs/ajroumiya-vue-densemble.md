# « الْآجُرُّومِيَّةُ » (Al-Ajroumiya) : vue d'ensemble

Cours **bonus** (hors des Tomes de Médine), placé **après `sarf-1`** : l'élève a donc déjà vu tout ce que contiennent les quatre tomes et le cours de morphologie. Support : le cours vidéo du professeur « مبادئ اللغة » (*Cours d'arabe en vidéo*), qui commente **pas à pas le texte de « الْمُقَدِّمَةُ الْآجُرُّومِيَّةُ »** d'Ibn Ājurrūm (mort en 723 H) : chaque passage du texte (`قَالَ الْمُصَنِّفُ رَحِمَهُ اللَّهُ تَعَالَى : …`) est suivi du commentaire du professeur, de ses exemples et de leur analyse (`إِعْرَابٌ`). Texte brut transmis par l'utilisateur au début de la conversation de cadrage (28 novembre) ; **les PDF eux-mêmes ne sont pas dans le dépôt** : voir § 7.

**Rien n'est encore créé** (ni niveau, ni plan, ni code) : ce document est le cadrage. Les décisions à prendre sont au § 8 ; la structure sera posée juste après (§ 9), puis **un chapitre par conversation, avec son PDF**.

## 0. Ce qu'il faut retenir

1. **Le texte couvre tout le matn**, de l'introduction (`النَّحْوُ`, `الْبَسْمَلَةُ`) jusqu'aux mots au génitif (`الْمَخْفُوضَاتُ`), dans l'ordre d'Ibn Ājurrūm : le discours, l'`إِعْرَابٌ`, les marques, les verbes, les nominatifs, les accusatifs, les génitifs. Je compte **environ 40 PDF** (chaque PDF se termine par l'avis « L'utilisation de mes vidéos reste libre… » ; ils ne sont pas numérotés : voir § 7).
2. **Le cours est, pour la plus grande part (de l'ordre de 80 %), une reprise** de ce que les tomes 1 à 4 ont enseigné (les tomes de Médine suivent la même grammaire : `الْمُبْتَدَأُ وَالْخَبَرُ`, `كَانَ`, `إِنَّ`, `ظَنَّ`, les compléments, l'état, la précision, l'exception, `الْمَمْنُوعُ مِنَ الصَّرْفِ`, les outils de la condition…). Les quatre chapitres de révision du tome 4 (`r01` à `r04`) reprennent déjà **le même plan par cas** (invariable, nominatif, accusatif, génitif et jussif).
3. **Ce que le cours apporte vraiment** : (a) **le texte d'Ibn Ājurrūm lui-même**, en formules arabes courtes et classiques (définitions à connaître par cœur) ; (b) **l'ordre du matn** (tout est rangé par cas : `الْمَرْفُوعَاتُ` sept, `الْمَنْصُوبَاتُ` quinze, `الْمَخْفُوضَاتُ` trois) ; (c) **quelques notions absentes des tomes** (§ 2 et § 5) ; (d) **l'analyse grammaticale systématique** : le professeur analyse *chaque* exemple selon une formule fixe (`زَيْدٌ : مُبْتَدَأٌ مَرْفُوعٌ وَعَلَامَةُ رَفْعِهِ الضَّمَّةُ الظَّاهِرَةُ`), ce que les tomes 3 et 4 ont introduit mais pas pratiqué à ce rythme.
4. **Conséquence pour l'app** : surtout des `review` sans carte pour les reprises, des `grammar` pour le nouveau, et des exercices d'**analyse** (§ 4 et § 8, décision 3). Les cartes ne concernent que les rares mots nouveaux (§ 6).

## 1. Nom, niveau, structure (proposé)

- Titre affiché : `{ar|النَّحْوُ} • Al-Ajroumiya` (même schéma que `{ar|الصَّرْفُ} • Morphologie 1`). Le niveau porte `"bonus": true` (badge « Cours validé », message « Tu as validé ce cours ! »).
- Niveau **`ajroumiya`** (dossier `app/src/main/assets/content/ar/ajroumiya/`, motif `[a-z0-9-]+` du validateur respecté), ajouté **après `sarf-1`** dans `course.json` (`levels`) ; `level.json` : `id`, `title`, `description`, `source` (« Al-Ajroumiya, cours du professeur »), `bonus`, `chapters` dans l'ordre. Aucun code nécessaire : le menu des tomes lit la liste des niveaux (comme pour `sarf-1`).
- Dossiers et ids `lNN` = **numéro du chapitre de l'app** (et non du PDF, qui n'est pas numéroté) ; `number` = ordre d'affichage ; ids jamais renommés (d'où l'importance de décider le découpage **avant** de créer quoi que ce soit : § 8, décision 1).
- **Immersion : palier 7** (suite de `sarf-1` : tout le cadre en arabe, règle nouvelle en français la première fois, explication française sur « Pourquoi ? »). Hypothèse de départ : on continue là où on s'était arrêté. Les consignes arabes n'emploient que des termes déjà enseignés ; tout ce que le matn appelle (`فَاعِلٌ`, `مُبْتَدَأٌ`, `مَنْصُوبٌ`, `الْجَرُّ`, `الْجَزْمُ`…) l'est déjà.
- **Outils à adapter** (petit travail, sans toucher au cœur) : `tools/nouveau_chapitre.py` (le champ `source` écrit en dur « Introduction au sarf, partie n » doit venir du plan) ; `tools/consignes_arabes.py` (`NIVEAU.startswith("medine")` : étendre aux cours bonus) ; `tools/deja_enseigne.py` (préfixe d'id) ; `tools/controle_translit.py` (`glob('sarf-*/…')` → ajouter `ajroumiya`) ; `tools/generateur_contenu.py` (`keepHarakat` : voir § 8, décision 5) ; un `tools/ajroumiya_plan.json` sur le modèle de `tools/sarf-1_plan.json`.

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

## 3. Plan de chapitres proposé

**Hypothèse de base : un chapitre par thème du matn** (trente-sept chapitres), puis un examen final. Le regroupement en environ vingt-cinq chapitres (§ 8, décision 1) est possible ; les ids ne pouvant pas être renommés, **il faut choisir avant de créer le premier chapitre**. Les titres arabes sont **provisoires** (`ar_a_confirmer`) : à lire sur chaque PDF. `Nature` : N = notions nouvelles (`grammar`), R = reprise (`review` sans carte), A = exercices d'analyse.

| Ch. | Dossier | Titre proposé | Thème du matn | Nature |
|---|---|---|---|---|
| 1 | `l01` | Le naḥw, la phrase et ses trois parties | introduction, basmala, `الْكَلَامُ`, `الِاسْمُ وَالْفِعْلُ وَالْحَرْفُ` | **N** (quatre conditions, trois définitions) |
| 2 | `l02` | Reconnaître le nom, le verbe et la particule | les signes (nom, verbe) | **N** + R |
| 3 | `l03` | L'iʿrāb : la fin du mot qui change | définition, facteurs, prononcé / sous-entendu, trois causes | R + **N** (les trois causes) |
| 4 | `l04` | Le bināʾ et les quatre iʿrāb | invariable, quatre voyelles, `رَفْعٌ نَصْبٌ خَفْضٌ جَزْمٌ` | R + **N** (sens littéral) |
| 5 | `l05` | Les marques du nominatif (1) : la damma | marques de base / de remplacement, les quatre places de la damma | R (+ vocabulaire) |
| 6 | `l06` | Les marques du nominatif (2) : le `و` | pluriel masculin sain, cinq noms | R + **N** (conditions du pluriel sain) |
| 7 | `l07` | Les marques du nominatif (3) : l'alif et le `ن` | duel, cinq verbes, résumé | R |
| 8 | `l08` | Les marques de l'accusatif | fatha, alif, kasra, `ي`, chute du `ن` | R |
| 9 | `l09` | Les marques du génitif | kasra, `ي`, fatha | R |
| 10 | `l10` | Le tanwin et le diptote | quatre sortes de tanwin, `الْمُنْصَرِفُ`, `الْمَمْنُوعُ مِنَ الصَّرْفِ` | **N** (tanwin) + R |
| 11 | `l11` | Les marques du jussif et le résumé | sukūn, chute, trois exceptions, voyelles / lettres | R + **N** (résumé) |
| 12 | `l12` | Les verbes : passé, présent, impératif | `الْأَفْعَالُ`, `أَنَيْتُ`, les deux nūn | R + **N** (selon le matn) |
| 13 | `l13` | Les outils de l'accusatif du présent (1) | `أَنْ` `لَنْ` `إِذَنْ` `كَيْ` | R |
| 14 | `l14` | Les outils de l'accusatif du présent (2) | `لَامُ كَيْ`, `لَامُ الْجُحُودِ`, `حَتَّى`, `الْفَاءُ`, `الْوَاوُ`, `أَوْ` | **N** |
| 15 | `l15` | Les outils du jussif (1) : un seul verbe | `لَمْ` `لَمَّا` `أَلَمْ` `أَلَمَّا` `لَامُ الْأَمْرِ` `لَا` | R + **N** |
| 16 | `l16` | Les outils du jussif (2) : la condition | dix-huit outils, quatre cas, la réponse et `فَ` | R + **N** (`إِذَا` en poésie) |
| 17 | `l17` | Le nominatif : les sept sortes | `الْمَرْفُوعَاتُ`, `الْفَاعِلُ` | R + A |
| 18 | `l18` | Le sujet sous-entendu : `نَائِبُ الْفَاعِلِ` | trois changements, voyelles | R + A |
| 19 | `l19` | Le sujet et le prédicat | `الْمُبْتَدَأُ وَالْخَبَرُ` | R + A |
| 20 | `l20` | `كَانَ` et ses sœurs | les treize | R + **N** |
| 21 | `l21` | `إِنَّ` et ses sœurs | les six | R + A |
| 22 | `l22` | `ظَنَّ` et ses sœurs | les dix | **N** |
| 23 | `l23` | L'adjectif qualificatif : `النَّعْتُ` | vrai / causal | **N** |
| 24 | `l24` | La coordination : `الْعَطْفُ` | dix lettres | **N** |
| 25 | `l25` | Le renfort : `التَّوْكِيدُ` | verbal, de sens | **N** |
| 26 | `l26` | Le substitut : `الْبَدَلُ` | quatre sortes | **N** |
| 27 | `l27` | L'accusatif : les quinze, le complément d'objet | `الْمَنْصُوبَاتُ`, `الْمَفْعُولُ بِهِ` | R + A |
| 28 | `l28` | Le complément absolu : `الْمَصْدَرُ` | | R |
| 29 | `l29` | L'adverbe de temps et de lieu | listes du matn | R + **N** (listes) |
| 30 | `l30` | L'état : `الْحَالُ` | | R |
| 31 | `l31` | La précision : `التَّمْيِيزُ` | | R |
| 32 | `l32` | L'exception : `الِاسْتِثْنَاءُ` | | R |
| 33 | `l33` | `لَا` de négation du genre | | R |
| 34 | `l34` | L'appel : `الْمُنَادَى` | cinq sortes | R + **N** |
| 35 | `l35` | Le complément de cause : `الْمَفْعُولُ لِأَجْلِهِ` | | R |
| 36 | `l36` | Le complément d'accompagnement : `الْمَفْعُولُ مَعَهُ` | | **N** (nouveau en entier) |
| 37 | `l37` | Le génitif : `الْمَخْفُوضَاتُ` | préposition, annexion (`لِ` ou `مِنْ`), suite | R + **N** (sens de l'annexion) |
| — | `exam` | Le grand défi | examen final maison | voir § 10 |

Chapitres de **révision de bloc** (`label` « Révision », `number` du chapitre qui précède, sans carte, comme `sarf-1/l07` et `medine-t4/r01` à `r04`) : à décider (§ 8, décision 4). Défis notés intermédiaires (`qNN`) : **aucun** (le professeur n'a donné aucun quiz ; à confirmer).

## 4. Cohérence avec le reste de l'app

- **Même vocabulaire français que les tomes 3 et 4** : « sujet / prédicat » (`الْمُبْتَدَأُ` / `الْخَبَرُ`), « sujet du verbe » (`الْفَاعِلُ`), « substitut du sujet » (`نَائِبُ الْفَاعِلِ`), « complément d'objet » (`الْمَفْعُولُ بِهِ`), « complément absolu » (`الْمَفْعُولُ الْمُطْلَقُ`), « complément de cause », « état », « précision », « exception », « nominatif / accusatif / génitif / jussif », « variable / invariable », « prononcé / sous-entendu », « marque de base / de remplacement ». Les termes nouveaux reçoivent **un seul nom français**, le même dans tout le cours (liste des choix dans la fiche de chaque chapitre).
- **`مُفْرَدٌ` a plusieurs sens** dans ce matn (le professeur le sait et le dit) : « singulier » (le nom qui n'est ni duel ni pluriel), « simple » (un prédicat qui n'est **ni une phrase ni un groupe de mots**, donc un duel ou un pluriel peut être « `مُفْرَدٌ` »), « non annexé » (le nom appelé). **Ne jamais écrire « mufrad = singulier » sans préciser le sens du chapitre**, et ne jamais mélanger les trois dans le même exercice.
- **Deux voies sur l'impératif** : le matn dit « l'impératif est au jussif » (`الْأَمْرُ مَجْزُومٌ`), le tome 4 (`r01`) dit « invariable » (la voie des Basriens, celle des grammairiens plus tardifs). Le professeur donne **les deux** ; le chapitre 12 les présente comme **deux manières de décrire le même fait** (même forme finale), sans trancher qui a raison.
- **L'ordre d'enseignement** : un exercice ne peut exiger que ce qui est enseigné avant lui. Le matn est un plan par cas ; le tome 4 a déjà tout dit, donc les chapitres de reprise peuvent employer librement les notions des tomes, mais **jamais une notion nouvelle du cours avant le chapitre qui la donne** (`لَامُ الْجُحُودِ`, `بَدَلٌ`, `الْمَفْعُولُ مَعَهُ`…).
- **Ids d'éléments uniques dans tout le cours** : `LURATA_NIVEAU=ajroumiya python3 tools/deja_enseigne.py`, puis chercher chaque id (`w:`) dans tout le contenu avant d'écrire `items.json` (comme `w:sarf-2` / `w:sarf` au chapitre 1 de `sarf-1`).
- **Réviser** : les cartes de grammaire des chapitres `review` sans `present` n'ajoutent rien ; vérifier que le planificateur ne propose pas deux fois la même notion (tome 4 et ce cours). Les **cartes du matn** (§ 8, décision 2) sont des phrases (`p:`), pas des mots.

## 5. Ce qui est vraiment nouveau (à enseigner par un `grammar`, jamais en simple `review`)

1. L'auteur, le livre, le statut du naḥw ; la basmala analysée (ch. 1).
2. **Les quatre conditions du `كَلَامٌ`** et les trois définitions arabes (ch. 1).
3. `عَلَامَاتُ الِاسْمِ` : liste et lettres du serment ; `التَّنْفِيسُ` ; `تَاءُ التَّأْنِيثِ السَّاكِنَةُ` (ch. 2).
4. **Les trois causes** du sous-entendu : `التَّعَذُّرُ`, `الثِّقَلُ`, `الْمُنَاسَبَةُ` (ch. 3). **Le sens littéral** des quatre iʿrāb (ch. 4).
5. **Les conditions précises** du pluriel masculin sain, des cinq noms, du pluriel féminin sain (ch. 5 à 7). Les cinq noms et l'annexé du pluriel masculin sain sont déjà au tome 4 (`l01`, `l02`).
6. **Les quatre sortes de tanwin** (ch. 10).
7. **Le passé et l'impératif selon le matn** (ch. 12).
8. **Les outils dont le tome 2 n'a pas parlé** : `لَامُ الْجُحُودِ`, `فَاءُ السَّبَبِيَّةِ`, `وَاوُ الْمَعِيَّةِ`, `أَوْ`, `حَتَّى` (but / cause), `أَلَمْ`, `أَلَمَّا`, `إِذَا` poétique (ch. 14 à 16).
9. **Les treize sœurs de `كَانَ`** réunies, les conditions de `مَا زَالَ` et de `مَا دَامَ` (ch. 20) ; **les dix sœurs de `ظَنَّ`** réunies (ch. 22).
10. **Les quatre `التَّوَابِعُ`** dans leur détail (ch. 23 à 26) : le plus gros bloc nouveau.
11. **`الْمَفْعُولُ مَعَهُ`** (ch. 36) ; **les cinq sortes de `الْمُنَادَى`** (ch. 34).
12. **Les deux sens de l'annexion** (`لِ`, `مِنْ`) (ch. 37).
13. **L'analyse systématique** (`إِعْرَابٌ`, § 4 et § 8 décision 3) sur tous les exemples du professeur.

## 6. Mots nouveaux probables (à confirmer sur les PDF)

Les tableaux « الْكَلِمَاتُ الْجَدِيدَةُ » que le professeur place en fin de PDF (cinq au début du cours, aucun dans la suite d'après le texte) donnent des mots **de grammaire, non des mots de la langue** : `مُخْتَصٌّ`, `مُشْتَرَكٌ`, `قَسَمٌ`, `عَلَامَةٌ`, `تَنْفِيسٌ`, `تَقْلِيلٌ`, `تَقْرِيبٌ`, `عَوَامِلُ`, `تَقْدِيرِيٌّ`, `لَفْظِيٌّ`, `مُنَاسَبَةٌ`, `ثِقَلٌ`, `أَيِّمٌ`, `مَوْضِعٌ`, `أَبَانَ`, `أَعْرَبَ`, `سَبَّبَ`, `أَثَّرَ`, `لَفَظَ`, `نَطَقَ`, `اِسْتَحَالَ`, `قَدَّرَ`, `أَصْلِيٌّ`, `قَطْعٌ`, `نَابَ عَنْ`, `اِشْتَرَكَ`, `تَسَفَّلَ`, `فَرْعِيٌّ`, `مَوَاضِعُ`, `عَاقِلٌ`, `صِفَةٌ`, `سَالِمٌ`, `مُتَّصِلٌ`, `حَمٌ`, `ذُو`, `مَقَامٌ`, `اِشْتَرَطَ`, `تَوَفَّرَ`. Beaucoup sont déjà des cartes (tomes 3 et 4, `sarf-1`) : `deja_enseigne.py` tranche. Ce sont des **termes de grammaire** : pour chacun une carte seulement s'il sert ailleurs (comme `sarf-1/l08`), sinon il est présenté dans l'astuce. Les homographes d'un autre sens reçoivent une nouvelle carte (`w:…-2`), jamais dans le même exercice que leur jumeau.

## 7. Ce qui manque pour écrire, et points à confirmer **maintenant**

- **Les PDF** (ou au moins celui du chapitre à écrire, joint à la conversation) : la procédure interdit de rédiger depuis un texte brut mélangé, et ce texte-ci l'est **beaucoup**. Chaque chapitre = sa conversation = ses PDF (de un à trois).
- **Le nombre exact de PDF** et leur découpage : le texte ne les numérote pas. Je les devine d'après l'avis de fin et les cinq tableaux de vocabulaire ; **à confirmer** (combien y en a-t-il ? un par thème du § 3, ou plusieurs par thème ?).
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

## 8. Décisions à prendre (avec une recommandation)

1. **Découpage** (le plus urgent : il fixe les ids).
   - **A. Un chapitre par thème du matn** : 37 chapitres (§ 3). Chaque conversation est courte, les reprises sont rapides ; ids stables.
   - **B. Regroupement : environ 25 chapitres.** Regroupements naturels : `l03`+`l04`, `l06`+`l07`, `l09`+`l10`, `l13`+`l14`, `l15`+`l16`, `l17`+`l18`, `l23`+`l24`, `l25`+`l26`, `l29`+`l30`, `l31`+`l32`, `l33`+`l34`, `l35`+`l36`. Moins de reprise, plus de nouveau par chapitre.
   - **Recommandé : B.** L'élève connaît déjà les accusatifs, les compléments et la condition par cœur (tome 4) ; il vaut mieux concentrer le temps sur ce qui est nouveau (les `التَّوَابِعُ`, les outils du présent, les sœurs) que refaire un chapitre complet par complément.
2. **Le texte du matn en cartes** : `p:` (phrases) pour les **définitions** (`الْكَلَامُ هُوَ…`, `الْإِعْرَابُ هُوَ…`, `الْفَاعِلُ هُوَ…`), lues par la voix, dans **Réviser** (répétition espacée). **Recommandé : oui**, limité aux phrases courtes du matn (une vingtaine à une quarantaine dans tout le cours) ; c'est ce que la tradition fait de ce livre (on le mémorise). Alternative : le matn n'apparaît que dans les astuces.
3. **L'analyse (`إِعْرَابٌ`)** : les tomes 3 et 4 l'ont déjà exercée avec les types existants (`question` à choix arabes, `fill_gap` aux morceaux d'analyse, `order` d'une analyse : `docs/pedagogie.md`). Ici elle est **partout**. Deux choix :
   - **A. Aucun code** : on continue avec les types existants.
   - **B. Un nouveau type d'écran « analyse »** (sur le modèle de `fill_table`, livré dans un **commit séparé** avant le premier chapitre qui s'en sert) : une phrase du professeur s'affiche mot par mot ; on touche un mot, puis on choisit **sa fonction**, **son cas**, **sa marque** (et « apparente » / « sous-entendue » avec sa cause), et la correction recompose l'analyse **dans la formule du professeur** (lue par la voix). Cahier des charges à écrire avec toi si tu choisis B (limites : 1 phrase, 1 à 4 mots analysés, choix guidés, jamais de saisie de la formule entière).
   - **Recommandé : B**, mais seulement si tu veux vraiment **pratiquer** l'analyse ; sinon A suffit pour un cours qui sert surtout à ranger.
4. **Bilans** : (a) examen final maison seul (comme `sarf-1`) ; (b) **+ trois chapitres de révision de bloc** (`label` « Révision », sans carte) : après les marques de l'iʿrāb (fin du bloc E), après les nominatifs et les suivants (bloc H et I), après les accusatifs (bloc J) ; (c) + défis intermédiaires `qNN` (ils ne sont pas dans le cours du professeur : écrits par nous). **Recommandé : (b).** L'examen reste dans le style des tomes de Médine (`exam`, `question` et `multi`, 12/20 pour réussir, énoncés en arabe).
5. **Voyelles** : les tomes et le sarf masquent ou montrent les voyelles selon le réglage. Le sarf force (`keepHarakat`) car la leçon **porte** sur les voyelles ; ici, **les marques de l'iʿrāb sont des voyelles** (une grande partie du cours). **Recommandé : `keepHarakat` activé pour tout le niveau** (aucune question ne doit dépendre d'une voyelle masquée).

Hypothèses retenues sans les redemander (dis-moi si l'une est fausse) : palier d'immersion 7 ; nom du niveau `ajroumiya` ; titre `{ar|النَّحْوُ} • Al-Ajroumiya` ; cours bonus (`bonus: true`), placé après `sarf-1` ; un chapitre par conversation avec son PDF ; examen maison à la fin.

## 9. Étapes suivantes

1. Tes réponses aux décisions du § 8 → je pose la **structure** (niveau, `level.json`, `tools/ajroumiya_plan.json`, adaptation des outils, § 1), dans un commit séparé : le niveau apparaît dans le menu des tomes avec « Bientôt ». Éventuellement le **nouveau type d'écran** (décision 3 B) dans son propre commit.
2. Puis chapitre par chapitre : le PDF du chapitre joint à la conversation (lu **visuellement**), `LURATA_NIVEAU=ajroumiya python3 tools/nouveau_chapitre.py N`, procédure `.claude/skills/nouvelle-lecon/SKILL.md` (§ 2 untricies, à étendre à ce cours).
3. À la fin des chapitres : l'examen maison (`exam`, § 10).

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

| Chapitres | État |
|---|---|
| Structure (niveau, plan, outils) | **à faire** (en attente des décisions du § 8) |
| Chapitres 1 à 37 (ou 25) | **à faire** |
| Examen final maison | **à faire** |
