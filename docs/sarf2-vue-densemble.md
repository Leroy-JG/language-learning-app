# « الصَّرْفُ • Morphologie 2 » : vue d'ensemble

Cours **bonus** qui suit la Morphologie 1 (`sarf-1`) : le cours « SARF, niveau avancé » du professeur (« مبادئ اللغة »), transmis **par supports PDF successifs**. Niveau `sarf-2` (dossier `app/src/main/assets/content/ar/sarf-2/`), ajouté à la fin de `levels` dans `course.json` (après `ajroumiya`), `bonus: true`, palier d'immersion 7, `keepHarakat` sur toutes les activités (le générateur le pose pour les niveaux `sarf-*`). Aucun code nouveau : le menu des tomes lit la liste des niveaux.

## Décisions

- **Le plan s'écrit au fil des supports** : on ne connaît ni le nombre de supports ni leur contenu à l'avance. `tools/sarf-2_plan.json` ne liste que les chapitres déjà écrits ; chaque nouveau support = un chapitre, dans une conversation, avec son PDF (à lire visuellement). Squelette : `LURATA_NIVEAU=sarf-2 python3 tools/nouveau_chapitre.py <dossier>` après avoir ajouté l'entrée au plan.
- **Le premier support est la « Révision 1 »** (nom donné par l'utilisateur) : dossier `r01`, `label` « Révision 1 », `number` 1. Il reprend la Morphologie 1 (les trois sciences, la balance, dépouillé / augmenté, l'arbre du verbe) puis donne du **nouveau** (les remarques du professeur sur les portes `فَعُلَ` et `فَعِلَ`) : par exception à la règle « un chapitre n'est « Révision » que s'il ne contient que des rappels », le libellé suit le mot de l'utilisateur (un seul champ `label` à retirer dans `chapter.json` pour en faire un « Chapitre 1 »).
- **Numérotation** : comme au cours `sarf-1` et à `ajroumiya`, le dossier est `rNN` pour un chapitre de révision et `lNN` sinon ; les dossiers et ids ne sont jamais renommés. Le générateur écrit dans `lNN` : un script pour un dossier `rNN` règle `g.CH` et `g.OUT` après l'import (voir `docs/sources-sarf2-revision-1.md`).
- **Examen final** : pas de quiz du professeur ; un examen final maison (`exam`) viendra à la fin du cours, comme pour `sarf-1`, quand on saura que le cours est fini.
- **Immersion** : palier 7 dès le premier chapitre (arabe d'abord, explication française sur le bouton « Pourquoi ? »). Les consignes arabes viennent de `tools/consignes_arabes.py` (`LURATA_NIVEAU=sarf-2 python3 tools/consignes_arabes.py r01 --ecrire`) ; tout ce qu'enseignent les tomes 3 et 4 et la Morphologie 1 y est disponible.

## État

| Dossier | Support | Contenu | État |
|---|---|---|---|
| `r01` | SARF niveau avancé, support 1 (26 diapositives) | Les trois sciences (nahw, sarf, balāgha), la balance, le verbe dépouillé et augmenté, les remarques du professeur sur `فَعُلَ` et `فَعِلَ` | écrit (`docs/sources-sarf2-revision-1.md`) |
| `r02` | SARF niveau avancé, support 2 (11 diapositives) | La porte `فَعَلَ` : les trois présents et les neuf familles qui fixent la voyelle (kasra, damma, fatha), la plus grande porte, les verbes tirés d'un nom, les sens, les verbes qui existent sur les trois portes | écrit (`docs/sources-sarf2-revision-2.md`) |
| `r03` | SARF niveau avancé, support 3 (14 diapositives) | Les noms d'action du verbe de trois lettres : `فَعَلَ` intransitif (`فُعُولٌ` et ses exceptions : sons, maux, fuite, refus, marche), le transitif `فَعْلٌ`, le nom d'unité `فَعْلَةٌ`, le nom de manière `فِعْلَةٌ`, le nom d'action à mīm (`مَفْعَلٌ` / `مَفْعِلٌ` selon le présent, forme du participe passif au-delà de trois lettres), huit versets | écrit (`docs/sources-sarf2-revision-3.md`) |
| `r04` | SARF niveau avancé, support 4 (11 diapositives) | Le verbe dépouillé de quatre lettres `فَعْلَلَ` : intransitif ou transitif, six sens (résumer une phrase et mettre dans, vus au tome 4 ; la ressemblance, l'atteinte, l'outil, l'imitation d'un son : nouveaux), le verbe doublé de trois lettres qui passe à `فَعْلَلَ` pour dire « beaucoup » (`كَبَّ` → `كَبْكَبَ`), le rattachement `الْإِلْحَاقُ` et les cinq verbes rattachés (`فَوْعَلَ`, `فَعْوَلَ`, `فَيْعَلَ`, `فَعْلَى`, `فَعْنَلَ`) | écrit (`docs/sources-sarf2-revision-4.md`) |
| `r05` | SARF niveau avancé, support 5 (20 diapositives) | Le verbe augmenté d'une lettre : l'ajout `الزِّيَادَةُ` et ses deux sortes (répéter une lettre de la racine, une lettre de `سَأَلْتُمُونِيهَا`), les trois moyens de reconnaître une lettre ajoutée, « une lettre pour un sens », puis les six sens de `أَفْعَلَ` (rendre transitif, entrer dans un lieu, ôter, trouver tel, devenir possesseur, même sens) | écrit (`docs/sources-sarf2-revision-5.md`) |

Le support 1 s'arrête au milieu des portes du verbe de trois lettres : il détaille `فَعُلَ` et `فَعِلَ` ; le support 2 détaille `فَعَلَ` (`يَفْعُلُ`, `يَفْعِلُ`, `يَفْعَلُ`) et ses sens. Les trois portes sont donc couvertes ; la suite du cours (les autres portes ? les verbes augmentés ?) dépend du support 3.


**Numérotation affichée (décision de l'utilisateur, 8 décembre)** : seuls les supports 1 à 3 (`r01` à `r03`) sont des révisions (`label` « Révision N »). À partir du support 4, c'est le vrai cours : `r04` s'affiche « Chapitre 1 » et `r05` « Chapitre 2 » (pas de `label`, `number` 1 et 2) ; les dossiers et les ids ne changent pas. Le support 6 sera le chapitre 3.
