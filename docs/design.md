# Le design de l'interface

Décisions de l'utilisateur des 22 et 23 décembre, et ce qui en a été fait. À lire avant de dessiner un nouvel écran.

## Ce que l'utilisateur a demandé

- Plus de **pastilles ni de titres en MAJUSCULES colorées** (« VOCABULAIRE », « SUIVANTE », « LECTURE DE L'ARABE ») : c'est ce qui
  donnait le plus à l'app un air fabriqué à la chaîne.
- Plus de **barre colorée à gauche** des encadrés : une autre façon de mettre en avant.
- Plus d'**emojis comme icônes**, ni de styles de dessin mélangés.
- **Pas de phrase sous un réglage** quand on comprend sans : les gens ont l'habitude des apps. S'il faut expliquer, le faire court,
  mais clair (pas cryptique). Ne pas répéter que l'app est hors ligne et que tout reste sur le téléphone.
- Restent comme ils sont : la palette (ivoire, émeraude, or), les cartes blanches arrondies, le bandeau vert au filigrane, les
  séries, badges et confettis, les écrans calés en haut. Le ton rassurant va bien **dans les leçons**.

## Les marques de Loura

Elles viennent de la calligraphie arabe et du logo (un lām au bec coupé en biais). Tout est dans `ui/Calame.kt` et
`ui/LouraIcons.kt`.

| Marque | À quoi elle sert | Dans le code |
|---|---|---|
| Le **point de calame** (un losange un peu penché, la nuqṭa) | puce d'une remarque, séparateur « Grammaire ◆ 5 min », point de l'onglet ouvert, damier du drapeau | `calamDot`, `CalamDot`, `DotItem`, `MetaLine` |
| Le **trait de calame** aux bouts coupés en biais | maîtrise dans Réviser : le grand trait partagé en trois encres, et la petite jauge à côté d'un mot | `calamStroke`, `MasteryStroke`, `MasteryGauge` |
| Le **trait de surligneur**, coupé pareil | titre d'un encadré : or pour « Pour retenir », corail pour « Attention », bleu pour « Le savais-tu ? » | `Modifier.highlighted` |
| Les **icônes vertes et dorées**, en formes pleines | flamme (série des leçons), boucle (révisions), livre et glissières (barre du bas), horloge, ampoule, calame (exercices), bulles (dialogue), casque, micro, téléphone… | `LouraIcon` |
| La **coupe au lām** et le **drapeau** à points de calame | fin de leçon, bilan du chapitre | `LouraTrophy`, `LouraFlag` |

## Comment écrire un écran

- **Titre d'une partie** : `SectionTitle`, en minuscules, à l'encre normale. Jamais de majuscules, jamais de couleur.
- **Nature et durée** : une ligne discrète sous le titre (`MetaLine`), pas d'étiquette au-dessus.
- **Un chiffre** (score, série) : `Figure`, le chiffre puis ce qu'il compte dessous, séparés par un filet (`FigureRow`) ; pas de case
  colorée.
- **La maîtrise** : le petit trait en trois parts (`MasteryGauge`), partout pareil, sans mot à côté.
- **Écouter** : `SpeakerButton`, un rond du vert de Loura, partout pareil.
- **Un encadré** (`note`) : une remarque en passant est une simple puce ; seuls « Attention », « Pour retenir » et « Le
  savais-tu ? » ont une carte, au titre surligné.
- **Une icône** : prendre ou dessiner une `LouraIcon` (carré de 24, formes pleines, vert et or) ; pas d'emoji dans l'app.
- **Les images des mots** illustrent un mot de vocabulaire ou une leçon, jamais l'interface : un écran vide montre la pastille du
  cours (`CourseBadge`).
- **Le bouton principal** : `LouraButton`, le bec doré du logo au bout ; un seul par écran.
- **Les couleurs du thème** sont toutes fixées dans `Theme.kt` : un rôle oublié garde la lavande ou le rose d'usine d'Android.
- **Le médaillon d'une leçon** montre ce qu'elle enseigne : son image, sinon un mot arabe de la leçon (`content/LessonArt.kt`,
  champ `word` de `docs/content-format.md`), sinon le symbole de sa nature.
- **Les textes** (`strings.xml`) : d'abord un titre qui se suffit. Une phrase seulement si elle apprend quelque chose d'utile à ce
  moment-là (« Elles restent dans les explications de grammaire. » n'apparaît que quand on masque les voyelles).
- **Rien sur les outils de développement** dans l'app : la CI refuse le mot dans `app/src` et `core/src`.

## Les images des mots

85 petits dessins faits pour Loura, un fichier par image dans `tools/images_mots/` (carré de 64), rendus par
`node tools/images_mots.js` ; `--planche sortie.png` les montre sur fond ivoire, blanc et nuit. Pour en ajouter une :

- **formes pleines, sans contour** ; la moitié droite d'une forme est un peu plus foncée (la lumière vient de la gauche) ;
- **jamais de visage**, et pas d'œil aux animaux (comme pour les scènes de dialogue et les badges) ; « un œil », « une bouche », « un
  nez » et « une oreille » sont des mots à apprendre : eux seuls montrent leur partie du corps, seule ;
- les couleurs de Loura d'abord : émeraude `#0B7A4B` / `#075C38`, or `#E3B24A` / `#C9971C`, terre cuite `#C95F45` / `#AC4A33`, bois
  `#9A6A3C` / `#7A5230`, bleu `#6FA8CB` / `#2F6594`, ivoire `#F8EED8` / `#E6D9BA` (jamais de blanc pur au bord : il disparaît sur une
  carte blanche). Une chose garde sa vraie couleur quand elle compte : les drapeaux, la viande, les six encres des couleurs ;
- reconnaissable à 40 dp (médaillon d'une leçon) comme à 120 dp (carte d'un mot), de jour et de nuit ;
- l'ajouter ensuite à `content/Icons.kt` et à `ui/IconImages.kt`.

## Les sept choix du 23 décembre

L'utilisateur a demandé quels éléments avaient été décidés sans lui, avec des options tirées de ce qu'on avait choisi ensemble (logo
au bec doré, Baloo 2, émeraude, or, ivoire). La page de choix est dans `docs/maquettes/choix-design/index.html`. Ses réponses :

| N° | Élément | Choix | Dans le code |
|---|---|---|---|
| 1 | Écriture arabe | **A, garder** : Noto Naskh partout | `NotoNaskh` |
| 2 | Couleurs des leçons | **C, les encres d'un manuscrit** : émeraude (vocabulaire), lapis (grammaire), or (exercices, bilan, défis), vermillon (dialogue), brun (révision), garance (écoute) | `AppColors` |
| 3 | Bouton principal | **B, le bec doré** : la pointe du logo, coupée en biais, au bout du bouton ; au-dessus d'une liste, elle porte une flèche | `LouraButton`, `LouraFloatingButton` |
| 4 | Barre du bas | **B, le point du calame** : icônes vertes et dorées, un point doré se pose au-dessus de l'onglet ouvert ; plus de pastille | `TabItem` (`MainScreen.kt`) |
| 5 | Images des mots | **C, redessinées** : formes pleines, sans contour ni visage | `tools/images_mots/` |
| 6 | Correction | **A, garder** : le grand panneau vert ou rouge | `FeedbackPanel` |
| 7 | Chiffres de Réviser | **B, un trait, trois encres** : un trait de calame partagé selon le nombre ; toucher un chiffre filtre la liste | `MasteryStroke` |

**Un seul bouton au bec doré par écran** : c'est l'action attendue. Les autres sont en contour (`OutlinedButton`) ou en texte ; des
choix équivalents côte à côte (2, 5 ou 10 minutes) restent de simples boutons verts.

## Les sept petits choix du 23 décembre

Même méthode, pour les détails qui restaient : page `docs/maquettes/petits-choix/index.html` (les sons s'y écoutent). Ses réponses :

| N° | Élément | Choix | Dans le code |
|---|---|---|---|
| 1 | Bruitages | **B, le bois et la plume** : des coups de bois et un trait de plume, aucun instrument de musique | `tools/make_sounds.py`, `res/raw/sfx_*.wav` |
| 2 | Couleurs de la nuit | **A, garder** le fond presque noir ; il a demandé à voir le même vert qu'en plein jour sur ce fond (maquettes, voir plus bas) | `DarkScheme` |
| 3 | Chemin des leçons | **B, plus léger** : un anneau vert si la leçon est faite, doré si c'est la suivante, rien sinon ; plus de losanges entre les leçons | `LessonNode` (`HomeScreen.kt`) |
| 4 | Barre d'avancement | **A, garder** la barre arrondie | `PlayerTopBar`, `CourseProgressBar` |
| 5 | Haut-parleur | **C, le rond plein** : vert de Loura de jour comme de nuit, haut-parleur blanc, ondes dorées | `SpeakerButton`, `SpeakerGlyph` |
| 6 | Jauge à côté des mots | **B, le petit trait** : le trait de Réviser en miniature, en trois parts | `MasteryGauge` |
| 7 | Titres des encadrés | **A, garder** le surligneur | `Modifier.highlighted` |

## Le mode sombre avec le vert du jour (maquettes du 23 décembre, en attente de sa réponse)

Il garde le fond presque noir, mais a demandé à voir **les mêmes couleurs qu'en plein jour** à la place du vert clair, avec des textes
blancs sur le fond sombre. Maquettes : `docs/maquettes/nuit/index.html` ; le code qui les fabrique : `variantes.patch` (à appliquer sur une
copie du code, avec `Essai.kt` à côté de `tools/apercu-ecrans/src/` ; scène `chemin:nuit:v.nuit=loura`). **Rien dans l'app avant sa réponse.**

- **A** : aujourd'hui (vert clair `#5ED3A0`, texte foncé dessus).
- **B, « loura »** (le conseil) : tout ce qui est plein (boutons, anneaux, barres, interrupteurs, icônes, traits de maîtrise, bouton et
  coche ou croix de la correction) prend la couleur du mode clair ; les petits textes qui étaient verts deviennent blancs, et le rond
  d'une leçon prend l'encre pleine sous un mot blanc.
  Vérifié aussi sur un dialogue, le clavier, les encadrés, « Ma régularité » et la grammaire. Reste à faire si elle est choisie : le bouton
  de lecture des écoutes, encore rose, prendra la garance du jour.
- **C, « loura2 »** : pareil, mais les petits textes gardent le vert clair.

Dans le code, cela demande de séparer la couleur des aplats (`fill`) de celle des textes (`primary`) : le vert du jour, posé en petit sur
le noir, n'a qu'un contraste de 3,4 (il en faut 4,5 pour lire).
