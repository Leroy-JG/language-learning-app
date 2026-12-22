# Le design de l'interface

Décisions de l'utilisateur du 22 décembre, et ce qui en a été fait. À lire avant de dessiner un nouvel écran.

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
| Les **icônes vertes et dorées**, en formes pleines | flamme (série des leçons), boucle (révisions), horloge, ampoule, calame (exercices), bulles (dialogue), casque, micro, téléphone… | `LouraIcon` |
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
- **Les images à contour noir** (OpenMoji) illustrent un mot de vocabulaire, jamais l'interface : un écran vide montre la pastille
  du cours (`CourseBadge`).
- **Les couleurs du thème** sont toutes fixées dans `Theme.kt` : un rôle oublié garde la lavande ou le rose d'usine d'Android.
- **Le médaillon d'une leçon** montre ce qu'elle enseigne : son image, sinon un mot arabe de la leçon (`content/LessonArt.kt`,
  champ `word` de `docs/content-format.md`), sinon le symbole de sa nature.
- **Les textes** (`strings.xml`) : d'abord un titre qui se suffit. Une phrase seulement si elle apprend quelque chose d'utile à ce
  moment-là (« Elles restent dans les explications de grammaire. » n'apparaît que quand on masque les voyelles).
- **Rien sur les outils de développement** dans l'app : la CI refuse le mot dans `app/src` et `core/src`.
