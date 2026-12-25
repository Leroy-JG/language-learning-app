# La fiche du Play Store : les huit images de présentation

Une seule fresque de 8640 × 1920 (`index.html`), coupée en huit images (huit : le maximum de Google pour un téléphone). Les fichiers à envoyer
dans la Play Console sont dans `images/` (`loura-1.png` à `loura-8.png`, 2160 × 3840, PNG sans transparence), **dans cet ordre**.

**L'idée** : le lām du logo, géant, porte le premier téléphone ; son trait de calame traverse toutes les images et remonte, sur la dernière,
jusqu'à un second bec doré (« et ça se voit »).

| N° | Titre | Écrans |
|---|---|---|
| 1 | L'arabe. 100 % gratuit. | Apprendre |
| 2 | La méthode des Tomes de Médine dans une app. | le menu des cours |
| 3 | Apprends l'arabe en t'amusant. | le jeu de mémoire |
| 4 | Jeux, dialogues, écoute : des leçons vraiment interactives. | une phrase remise en ordre, un dialogue et la bulle d'un mot, une écoute |
| 5 | 5 minutes, et ta leçon est faite. | la présentation d'une leçon, la fin d'une leçon |
| 6 | Retiens enfin ce que tu apprends. | Réviser, un tableau de conjugaison |
| 7 | Apprends partout, même sans Internet. | un dialogue du tome 4, la nuit, en mode avion |
| 8 | Progresse chaque jour, et ça se voit. | les badges, « Ma régularité » |

## Choix de l'utilisateur (25 décembre)

- **Un titre par image, pas de sous-titre** : tout se passe dans le titre, qui dit un avantage de l'app, en mode publicité.
- **Un mot surligné reste blanc**, jamais noir. L'or du surligneur est un peu plus foncé que celui du logo (`--trait-or`), pour que le blanc s'y lise.
- **Seulement la charte de Loura** : émeraude, ivoire, or (le vert profond pour varier). La première version avait un fond par encre de leçon
  (vermillon, lapis, or) : refusée, « pas vraiment les couleurs de Loura ».
- Le mot fort a la forme du bouton de l'app : une barre coupée en biais, une fente, le bec doré (en blanc, le bec se lisait « / »).

## Règles suivies

- **De vrais écrans de l'app**, jamais redessinés (Google le demande) : seules la barre d'état et la coque du téléphone sont ajoutées ; la bulle de
  l'image 4, les deux cartes entre 2 et 3 et « Ma régularité » sont des morceaux d'écran agrandis.
- **« Gratuit »** : Google déconseille ce mot sur les images et y interdit les mentions de prix ; l'utilisateur, prévenu, l'a gardé. S'il est
  refusé, ne refaire que l'image 1 (« Enfin une app d'arabe sans pub. »).
- **Chaque promesse est vérifiée** : `tools/apercu-ecrans/run.sh fiche:chiffres` donne la durée des leçons (4,7 minutes en moyenne, 5 de
  médiane) ; l'app n'a pas la permission Internet, ni publicité, ni achat. Ne pas promettre « pars de zéro » : l'alphabet n'est pas enseigné.
- Chaque image doit se lire seule : un titre ne passe jamais d'une image à l'autre (`rendre.js` prévient s'il s'approche du bord).

## Refaire les images

```bash
cd tools/apercu-ecrans
./run.sh fiche:accueil:serie3:w390:h815:d4      # puis les autres, un run.sh par élève
cp out/fiche_….png ../fiche-play/ecrans/accueil.png                              # même nom que dans ecrans/
node tools/fiche-play/rendre.js                                                    # depuis la racine du dépôt
```

| Fichier de `ecrans/` | Scène |
|---|---|
| `accueil` | `fiche:accueil:serie3:w390:h815:d4` |
| `cours` | `fiche:cours:serie180:w360:h752:d4` |
| `memoire` | `fiche:medine-t1.l01.vocab-5#14b:moitie:w360:h752:d4` |
| `ordre` | `fiche:medine-t1.l03.grammar-3#2:juste:w360:h752:d4` |
| `dialogue` | `fiche:medine-t1.l01.dialogue-2#1:mot-3:w360:h752:d4` |
| `reviser` | `fiche:reviser:serie30:w360:h752:d4` |
| `verbe` | `fiche:verbe:w360:h752:d4` (image `-passe`) |
| `podcast` | `fiche:medine-t4.l12.ecoute#1:w360:h752:d4` |
| `feuille` | `fiche:feuille:serie3:w360:h752:d4` |
| `fin` | `fiche:fin:w360:h752:d4` |
| `badges` | `fiche:badges:w360:h752:d4` |
| `regularite` | `fiche:regularite:serie47:w360:h752:d4` |
| `nuit` | `fiche:medine-t4.l08.dialogue-1#1:nuit:w360:h752:d4` |

Le jeu de mémoire mélange ses cartes : après une nouvelle capture, vérifier les deux cartes découpées dans `index.html` (`decoupe`).
