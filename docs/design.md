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
  séries, badges et confettis, les écrans calés en haut.
- **Une intention se vit, elle ne s'écrit pas** (28 décembre, « pour tout le temps ») : rassurer, avancer pas à pas, ne pas écraser, cela se sent dans l'écran. Aucune
  phrase ne le dit à l'élève, et **aucune ligne n'annonce la suite** (« Ensuite : … »). Contrôlé en CI pour « L'alphabet arabe » (`tools/controle_textes.py`, point 11).

## Les marques de Loura

Elles viennent de la calligraphie arabe et du logo (un lām au bec coupé en biais). Tout est dans `ui/Calame.kt` et
`ui/LouraIcons.kt`.

| Marque | À quoi elle sert | Dans le code |
|---|---|---|
| Le **point de calame** (un losange un peu penché, la nuqṭa) | puce d'une remarque, séparateur « Grammaire ◆ 5 min », damier du drapeau | `calamDot`, `CalamDot`, `DotItem`, `MetaLine` |
| Le **trait de calame** aux bouts coupés en biais | maîtrise dans Réviser : le grand trait partagé en trois encres, et la petite jauge à côté d'un mot | `calamStroke`, `MasteryStroke`, `MasteryGauge` |
| Le **trait d'un jour**, debout comme le lām du logo : corps vert (leçons), pointe dorée (révision), lié au jour suivant comme une lettre arabe | la page d'écriture de « Ma régularité » (`docs/regularite.md`) | `WritingPage` |
| Le **trait de surligneur**, coupé pareil | titre d'un encadré : or pour « Pour retenir », corail pour « Attention », bleu pour « Le savais-tu ? » | `Modifier.highlighted` |
| Les **icônes vertes et dorées**, en formes pleines | flamme (série des leçons), boucle (révisions), livre et glissières (barre du bas), horloge, ampoule, calame (exercices), bulles (dialogue), casque, micro, téléphone… | `LouraIcon` |
| La **coupe au lām** et le **drapeau** à points de calame | fin de leçon, bilan du chapitre | `LouraTrophy`, `LouraFlag` |

## Comment écrire un écran

- **Titre d'une partie** : `SectionTitle`, en minuscules, à l'encre normale. Jamais de majuscules, jamais de couleur.
- **Nature et durée** : une ligne discrète sous le titre (`MetaLine`), pas d'étiquette au-dessus.
- **Un chiffre** (score, série) : `Figure`, le chiffre puis ce qu'il compte dessous, séparés par un filet (`FigureRow`) ; pas de case
  colorée.
- **La maîtrise** : le petit trait en trois parts (`MasteryGauge`), partout pareil, sans mot à côté.
- **La taille de l'arabe** : un écran demande une taille (`ArabicText(…, size = 26.sp)`), et `ReadingPrefs.arabicSize` (`ui/text/ArabicText.kt`) l'affiche **2 points plus grande**
  (demande de l'utilisateur, 31 décembre), puis applique le réglage « Taille de l'arabe » : c'est le seul endroit à changer. Dans une phrase en français, l'arabe la dépasse
  d'un cinquième, plus ces 2 points, et l'interligne suit pour laisser leur place aux voyelles (`richTextStyle`). Une lettre posée dans un dessin, à la mesure de sa case
  (manches, mots de la fenêtre du jour), garde exactement sa taille : `ReadingPrefs.drawn()`, avec `firstBaselineAt` pour la poser sur une ligne. Les lettres du clavier
  suivent la largeur de leurs touches, qu'elles remplissent déjà. Un tableau trop étroit (19 sur 2 214, à 360 points de large) garde l'arabe sans ces 2 points, plutôt que de
  rapetisser aussi le français ou de défiler (`TipTable`). Un mot arabe ne se coupe jamais en deux : trop large, il rapetisse (`shrinkToFit`, `FitArabicText`).
  Une lettre seule dans un rond se place par sa ligne d'écriture (`centeredByLine`, `ReadingHome.kt`) : Android laisse au-dessus d'un texte arabe une marge que l'aperçu sur
  ordinateur n'a pas, et la première lettre de « L'alphabet arabe » tombait de 36 points sous le milieu de son rond.
- **Écouter** : `ListenButtons`, partout pareil : le haut-parleur, un rond du vert de Loura et, à côté d'un **mot ou d'un groupe de mots**,
  une **tortue** qui le répète au ralenti (0,62 fois la vitesse normale, `AudioPlayer.SLOW_RATE` ; 5 % plus long qu'au départ, à sa demande). **Jamais de tortue à côté d'une
  phrase** (exemples, dialogues, énoncés) **ni dans un exercice d'écoute** (« Écris ce que tu entends », « Écoute et choisis », un
  mot à écrire avec ses lettres : `BigPlayButton`, ou `words = false`) : elle accompagne un mot affiché. C'est `WordGroups` (`core/`) qui fait la différence : la ponctuation, puis la
  traduction ; dans le doute, pas de tortue. Demande de l'utilisateur du 25 décembre, à la place du réglage « Vitesse de la voix ». La **note de correction** (en bas, après « Vérifier ») ne se
  lit jamais toute seule : on touche son haut-parleur ; et le son d'un écran s'arrête dès qu'on passe au suivant (demande de
  l'utilisateur, 24 décembre). Contrôle : `tools/apercu-ecrans/run.sh sons`.
- **Un encadré** (`note`) : une remarque en passant est une simple puce ; seuls « Attention », « Pour retenir » et « Le
  savais-tu ? » ont une carte, au titre surligné.
- **Une icône** : prendre ou dessiner une `LouraIcon` (carré de 24, formes pleines, vert et or) ; pas d'emoji dans l'app. Un animal n'y
  a pas d'œil non plus (la tortue en avait un : retiré à la demande de l'utilisateur, 25 décembre).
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

**Les dessins des astuces** (bloc `illustration`, 25 décembre) suivent les mêmes règles, en plus large : un fichier par dessin dans
`tools/illustrations/` (largeur 300), rendu par `node tools/images_mots.js --illustrations`, puis ajouté à `Icons.ILLUSTRATIONS` et à
`IconImages.illustrations`. Le premier, `tomes`, montre les quatre Tomes de Médine sur une étagère : le tome 1 doré et penché, comme sur
l'icône du cours. Il ferme l'écran « Les Tomes de Médine, c'est quoi ? », à la demande de l'utilisateur (à la place d'un encadré). `sarf` (la
plante et sa racine `ك ت ب`) et `ajroumiya` (le livre, l'encrier et le calame) font de même pour les deux cours bonus. L'arabe d'un dessin
s'écrit en `<text>` dans la police de l'app, que l'outil fournit ; un livre arabe a sa reliure à droite.

## Les pages d'histoire (29 décembre)

Trois cartes « Une page d'histoire » ouvrent trois leçons (`docs/sources.md`) : l'image d'un bord à l'autre, un titre, une ou deux phrases, rien d'autre (`PictureCard`, `ScreenContents.kt` : toute
astuce dont le premier bloc est un dessin).

- **Une seule famille d'images**, comme les pages d'un vieil atlas arabe : mers et ciel en lapis avec leurs petites vagues, terres en parchemin, terre cuite, or, émeraude, un chameau de Loura dans chacune.
- **Les marques de Loura y ont un sens** : les plus anciennes traces sont un champ de points de calame ; le voyage de l'arabe est un seul trait de calame, qui finit par la pointe dorée du logo.
- **Les cartes sont justes** : côtes de Natural Earth (domaine public), fleuves et noms à leur vraie place. **Aucune frontière**, et seulement les noms que cite le texte (plus deux mers pour se repérer).
- 400 sur 240, dessinées par `tools/pages_histoire.py`, rendues par `node tools/images_mots.js --illustrations petra traces voyage`. Les mêmes de jour et de nuit.

## Les sept choix du 23 décembre

L'utilisateur a demandé quels éléments avaient été décidés sans lui, avec des options tirées de ce qu'on avait choisi ensemble (logo
au bec doré, Baloo 2, émeraude, or, ivoire). La page de choix est dans `docs/maquettes/choix-design/index.html`. Ses réponses :

| N° | Élément | Choix | Dans le code |
|---|---|---|---|
| 1 | Écriture arabe | **A, garder** : Noto Naskh partout | `NotoNaskh` |
| 2 | Couleurs des leçons | **C, les encres d'un manuscrit** : émeraude (vocabulaire), lapis (grammaire), or (exercices, bilan, défis), vermillon (dialogue), brun (révision), garance (écoute) | `AppColors` |
| 3 | Bouton principal | **B, le bec doré** : la pointe du logo, coupée en biais, au bout du bouton ; au-dessus d'une liste, elle porte une flèche | `LouraButton`, `LouraFloatingButton` |
| 4 | Barre du bas | **B** : l'icône de l'onglet ouvert passe en vert et or ; plus de pastille. Le point doré au-dessus de l'onglet a été **retiré à sa demande** le soir même : ne pas le remettre | `TabItem` (`MainScreen.kt`) |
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
| 2 | Couleurs de la nuit | **A, garder** le fond presque noir, avec les vraies couleurs du jour (voir plus bas) | `DarkScheme`, `AppColors` |
| 3 | Chemin des leçons | **B, plus léger** : un anneau vert si la leçon est faite, doré si c'est la suivante, rien sinon ; plus de losanges entre les leçons | `LessonNode` (`HomeScreen.kt`) |
| 4 | Barre d'avancement | **A, garder** la barre arrondie | `PlayerTopBar`, `CourseProgressBar` |
| 5 | Haut-parleur | **C, le rond plein** : vert de Loura de jour comme de nuit, haut-parleur blanc, ondes dorées | `ListenButtons`, `SpeakerGlyph` |
| 6 | Jauge à côté des mots | **B, le petit trait** : le trait de Réviser en miniature, en trois parts | `MasteryGauge` |
| 7 | Titres des encadrés | **A, garder** le surligneur | `Modifier.highlighted` |

## La carte d'un chapitre (25 décembre)

Demande de l'utilisateur, dans `ChapterCard` et `ChapterRing` (`HomeScreen.kt`) :

- **Chapitre terminé** : un trait épais vert (4 dp) fait le tour de la carte, ouverte ou fermée. Plus de coche devant son nom.
- **L'anneau d'avancement est plein**, de la couleur de la carte : le filigrane ne passe plus derrière la flèche.
- **Un défi à relever n'écrit plus « Objectif : 12/20 »** (toujours pareil) : le premier défi du tome 1 s'ouvre sur une fiche qui
  explique la règle (`medine-t1.q01.test#0`).
- Contrôle : `tools/apercu-ecrans/run.sh termine termine:nuit`.

## Le mode sombre : les mêmes couleurs que le jour (23 décembre)

Demande de l'utilisateur, après des maquettes (`docs/maquettes/nuit/index.html`) : pas de « couleurs pastel clair bizarres » la nuit. **Tout ce
qui est vraiment une couleur (vert, rouge, or, encres…) est le même de jour et de nuit** ; seuls changent les fonds et les textes.

- **Une couleur ne s'écrit qu'une fois**, comme valeur par défaut de `AppColors` (`Theme.kt`). Ne jamais ajouter de version « claire »
  pour la nuit ; les deux thèmes ne donnent que leurs fonds (`…Container`) et leurs surligneurs.
- **Ce qui est plein** (bouton, anneau, barre, interrupteur, icône, trait) : la couleur telle quelle, `colorScheme.primary` pour le vert ;
  dessus, du blanc.
- **Un texte coloré** posé sur le fond sombre serait illisible (le vert de Loura n'y a qu'un contraste de 3,5 pour 4,5 attendus) : il
  devient blanc avec `AppTheme.colors.text(couleur)`, ou `AppTheme.colors.accent` pour un texte vert (lien, onglet ouvert…). Les
  boutons en texte et en contour sont `QuietButton` et `OutlineButton`, jamais ceux de Material, qui écriraient en vert foncé.
- **Un mot dont la couleur apprend quelque chose** (nom, verbe ou particule touché dans un dialogue ; réponse attendue dans un tableau) :
  en blanc sur son encre, `Modifier.inkLabel(encre)`. Un grand mot arabe orange (les verbes de Conjugaison) garde sa couleur : il se lit.
- **Le médaillon d'une leçon** : la nuit, le mot en blanc sur l'encre pleine ; derrière une image, la même encre en plus appuyé.
- À vérifier après tout changement : `tools/apercu-ecrans/run.sh chemin:nuit reviser:nuit verbe:nuit 'medine-t1.l01.vocab-1#4:faux:nuit'`.

## Le monde « L'alphabet arabe » (28 décembre)

Demande de l'utilisateur : attrayant, et surtout « qu'on ne sente pas une tonne de travail dès le début ». Pédagogie et choix : `docs/alphabet.md` ; ici, le dessin.

- **Toute première ouverture : une seule grande carte, au milieu**, sous le titre et la flamme. L'écran habituel vient après la première leçon, « Voir tout le parcours » après la deuxième.
- **Une seule carte bordée d'or**, en haut : la prochaine étape. Pas de filigrane sur elle : le lām de Loura se confondrait avec les lettres qu'on apprend.
- **Le chapitre est une ligne d'écriture** : les leçons se suivent de droite à gauche, reliées par un trait, vertes quand elles sont faites, dorées pour la prochaine.
- **Peu de choses à la fois** : au milieu de l'écran, centrées, avec de l'air ; une seule question, une phrase courte.
- **Le tracé** : quatre lignes fines en lapis, la ligne d'écriture plus marquée (`ruling`, `TraceViews.kt`) ; chaque lettre à sa vraie hauteur. Le modèle en gris, l'encre verte de la vraie épaisseur
  de la lettre, la démonstration et le modèle à comparer en doré. Un dessin vérifié : le bord de la page devient vert ou rouge, avec une coche ou une croix et une phrase courte.
- **La phonétique** : en petit et en gris, sous chaque lecture en lettres latines (`Phonetic`, `ReadingParts.kt`), dans sa propre police (Andika).
- **Les petites fenêtres** (`ReadingWindows.kt`) : une page lignée en haut, où la lettre elle-même sert d'image ; un titre, une ligne, le bouton au bec doré, « Plus tard ». Pas d'icône d'ampoule, pas de liste
  à puces, pas de dégradé violet : rien qui ait l'air fabriqué par une IA.
- **Un onglet fermé** : la même icône, grise, avec un petit cadenas ; touché, une bulle dit pourquoi, puis s'en va.
- **Les manches de 60 secondes** (31 décembre, `SpeedScreen.kt`, `docs/alphabet.md` § 13) : un tableau vert et quatre grandes cases ; les cases ne bougent pas, seul leur contenu change ; la couleur de la réponse tombe d'un coup
  sous le doigt et s'en va en fondu. Les seules choses qui bougent toutes seules : le sable du sablier (`Hourglass.kt`), et l'onde du haut-parleur quand il parle. Ni compte à rebours en plein écran, ni « Bravo ! »
  qui saute : un trait d'or qui s'allonge de droite à gauche, une flamme, un coup de bois qui monte. Sur le tableau, l'or et le blanc ; pas de filigrane.
- **La bouche** : les mêmes couleurs de jour et de nuit (peau, os, chair, langue), pas d'œil ; le doré montre l'endroit, le vert la voix, le bleu l'air.
- **Une lettre dans un mot** est en garance ; le reste du mot garde la couleur du texte.
- **De l'arabe trop large rapetisse** (`Script`, `ReadingParts.kt`) : jamais un mot coupé en deux, même avec les plus gros caractères du téléphone.
- Contrôle : `tools/apercu-ecrans/run.sh lire-choix lire:n3 lire:n24:nuit 'lire.c08.l01#05'`, et tous les écrans d'un coup avec `controle-lire.sh`.

