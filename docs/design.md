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
| Le **point de calame** (un losange un peu penché, la nuqṭa) | puce d'une remarque, séparateur « Grammaire ◆ 5 min », chemin entre deux leçons, damier du drapeau | `calamDot`, `CalamDot`, `DotItem`, `MetaLine` |
| Le **trait de surligneur** aux bouts coupés en biais | titre d'un encadré : or pour « Pour retenir », corail pour « Attention », bleu pour « Le savais-tu ? » | `Modifier.highlighted` |
| Les **icônes vertes et dorées**, en formes pleines | flamme (série des leçons), boucle (révisions), livre et glissières (barre du bas), horloge, ampoule, calame (exercices), bulles (dialogue), casque, micro, téléphone… | `LouraIcon` |
| La **coupe au lām** et le **drapeau** à points de calame | fin de leçon, bilan du chapitre | `LouraTrophy`, `LouraFlag` |

## Comment écrire un écran

- **Titre d'une partie** : `SectionTitle`, en minuscules, à l'encre normale. Jamais de majuscules, jamais de couleur.
- **Nature et durée** : une ligne discrète sous le titre (`MetaLine`), pas d'étiquette au-dessus.
- **Un chiffre** (score, série) : `Figure`, le chiffre puis ce qu'il compte dessous, séparés par un filet (`FigureRow`) ; pas de case
  colorée.
- **La maîtrise** : les trois barres (`MasteryBars`), partout pareilles, sans mot à côté.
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

## Les petits choix (page du 23 décembre, en attente de sa réponse)

Page à écouter et à regarder : `docs/maquettes/petits-choix/index.html` ; essais dans `atelier/`. **Ne rien changer dans l'app avant sa
réponse.** L'option A garde l'app comme elle est.

| N° | Élément | Option B | Option C | Conseil |
|---|---|---|---|---|
| 1 | Bruitages | bois et plume, sans instrument de musique | cordes de l'oud | B |
| 2 | Couleurs de la nuit | émeraude profond, textes ivoire | brun d'encre, textes couleur de papier | B |
| 3 | Chemin des leçons | un anneau seulement si la leçon est faite ou proposée | un trait de plume relie les leçons | B |
| 4 | Barre d'avancement | trait coupé en biais, la pointe dorée avance | points de calame | B |
| 5 | Haut-parleur | vert et or, sans rond | rond vert plein, ondes dorées | B |
| 6 | Jauge à côté des mots | le trait de Réviser en petit | trois points de calame | B |
| 7 | Titres des encadrés | trait de plume dessous | icône devant | A (le surligneur) |

Les losanges restent : il a pris le point de calame pour la barre du bas. S'il garde les bruitages actuels, adoucir la fin de
chaque note dans `tools/make_sounds.py` (coupée net, elle fait un petit clic).
