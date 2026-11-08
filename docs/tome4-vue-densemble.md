# Tome de Médine 4 : vue d'ensemble

Niveau `medine-t4` (« Tome de Médine 4 »), créé avec le cours 1 : `course.json` liste `medine-t4` après `medine-t3`, `medine-t4/level.json` donne le titre, la description et la liste des chapitres. Aucune modification du code (`core/`, `app/`) n'a été nécessaire : le menu des tomes de l'écran d'accueil lit la liste des niveaux. Dossiers et ids en `lNN` (le numéro du cours), `number` = ordre d'affichage (« Chapitre N »), comme aux tomes 2 et 3.

## État

| Cours | Dossier | Chapitre affiché | Contenu | Doc |
|---|---|---|---|---|
| 1 | `l01` | 1 | Un rappel de l'analyse des mots (`الْإِعْرَابُ وَالْبِنَاءُ` : variable et invariable, marques de base et secondaires, prononcé, sous-entendu, local), les cinq noms (`الْأَسْمَاءُ الْخَمْسَةُ`) et leurs conditions, puis `الْفِعْلُ اللَّازِمُ وَالْمُتَعَدِّي` : un, deux ou trois compléments, les trois sortes de verbes intransitifs, la préposition (`مَفْعُولٌ بِهِ غَيْرُ صَرِيحٍ`), la hamza `أَفْعَلَ` et le doublement `فَعَّلَ` qui rendent transitif, `فَعَّلَ` pour « beaucoup », `أُسْلُوبُ التَّحْذِيرِ` (`إِيَّاكَ وَالظَّنَّ`), le verbe `أَمْسَى`, le texte du livre (après la prière de l'après-midi) et les exercices | `docs/sources-t4-lecon-1.md` |
| 2 | `l02` | 2 | Un rappel du verbe de trois lettres augmenté d'une lettre (le verbe dépouillé et augmenté, les mesures `فَاعَلَ`, `فَعَّلَ`, `أَفْعَلَ` et leurs quatre formes, les participes actif et passif ; blocs `rappel` bilingues au palier 5), puis `قَدْ` (quatre sens), `ذَوُو` et `أُولُو` (le rattaché au pluriel masculin sain), `لَكِنْ` allégé, le `ك` de `ذٰلِكَ`, le jussif après un ordre (`يَغْفِرْ لَكُمْ`), le nom d'action en `فِعَالَةٌ` ; 40 éléments nouveaux (21 verbes), trois textes du livre (Mujāhid, la sourate aṣ-Ṣaff, `كَأَنَّ`, le surveillant) et les huit exercices du livre | `docs/sources-t4-lecon-2.md` |

Le cours 3 n'est pas encore fourni. Pour en ajouter un : suivre `.claude/skills/nouvelle-lecon/SKILL.md` (partie « Tome 4 »), ajouter le dossier à la fin de `chapters` dans `medine-t4/level.json` et une ligne au tableau ci-dessus. Le tome n'a pas encore de défis ni de grand défi final (`exam`) : le badge « Tome validé » de l'accueil n'apparaît donc pas. Quand le professeur fournira ses quiz du tome 4, les ajouter comme pour les tomes 2 et 3 (`docs/sources-quiz-t3.md`).

## Particularités du tome 4

- **Immersion en arabe** : le tome 4 prolonge les quatre paliers du tome 3 par trois autres (5 à 7) et bascule en « arabe, sauf là où le français est nécessaire » au **chapitre 5** : plan dans `docs/plan-immersion-arabe-t4.md`. Le chapitre 1 est au palier 4, le **chapitre 2 au palier 5** (étape A du code livrée : bloc d'astuce `rappel`, `Immersion.rulesInArabic`, voir `docs/content-format.md` § 9.2).

- Les supports sont des diapositives (comme aux tomes 2 et 3) et des pages du livre (images, peu vocalisées : les zoomer avec `pdfimages -png`, puis Read ; une page de diapositive se lit avec `pdftoppm -r 260`).
- Le cours 1 a deux PDF (`1a` : rappel, `1b` : la leçon proprement dite). Le début de `1a` redonne presque tout le cours 1 du tome 3 : il est repris en trois activités `review` (`revue-1` à `revue-3`), sans aucune carte nouvelle ; la seule nouveauté de `1a` est le détail des conditions des cinq noms (`grammar-1`).
- Les ids d'éléments (`w:` / `p:`) restent uniques dans tout le cours : chercher chaque id avec `grep` avant d'écrire `items.json` (`w:suaal` existait déjà : « une question », le mot « toux » est `w:sual-toux`).
- Un cours dont le premier PDF reprend un cours du tome précédent (ici les diapositives 3 à 23 du cours 2, qui redonnent le cours 16 du tome 3) : le reprendre en activités `review` sans carte, dont l'astuce d'ouverture porte des blocs `rappel` (palier 5) ; les nouveautés (ici `قَدْ`, `ذَوُو`…) passent par des `grammar`. Le vocabulaire se place **avant** les notes de grammaire quand les exemples de celles-ci en ont besoin.
- Outils : `LURATA_NIVEAU=medine-t4 LURATA_CHAPITRE=02 python3 mon_script.py` (générateur), `LURATA_NIVEAU=medine-t4 python3 tools/lire_chapitre.py 02 grammar-1.json`, `LURATA_NIVEAU=medine-t4 python3 tools/controle_qualite.py l02`, `LURATA_NIVEAU=medine-t4 python3 tools/nouveau_chapitre.py …`.
