# La fiche du Play Store : les six images de présentation

Une seule fresque de 6480 × 1920 (`index.html`), coupée en six images : quand on les fait défiler, les couleurs, le trait de calame et
les téléphones passent d'une image à la suivante. Les fichiers à envoyer dans la Play Console sont dans `images/` (`loura-1.png` à
`loura-6.png`, 2160 × 3840, PNG sans transparence), **dans cet ordre**.

| N° | Titre | Phrase | Écrans |
|---|---|---|---|
| 1 | L'arabe, enfin clair. | Des leçons de cinq minutes, du premier mot aux vrais textes. | Apprendre, une fiche de mot |
| 2 | Les Tomes de Médine, pas à pas. | Les quatre tomes, puis la morphologie et Al-Ajroumiya. | le menu des cours |
| 3 | Tu joues, l'arabe rentre. | Paires, mémoire, mots à remettre en ordre. Corrigé et expliqué tout de suite. | le jeu de mémoire, une phrase remise en ordre |
| 4 | Touche un mot, il te répond. | Son sens, sa prononciation, son rôle dans la phrase. | un dialogue et la bulle d'un mot |
| 5 | Révise juste avant d'oublier. | Loura choisit les mots, les règles et les verbes du jour. | Réviser, un tableau de conjugaison |
| 6 | Un jour, tu liras sans traduire. | D'ici là, Loura te suit partout, même sans Internet. | un dialogue du tome 4, la nuit |

## Règles suivies

- **De vrais écrans de l'app**, jamais redessinés (Google le demande) : seules la barre d'état et la coque du téléphone sont ajoutées, et la
  bulle de l'image 4 et les deux cartes entre 2 et 3 sont des morceaux d'écran agrandis.
- **Google n'accepte pas** sur ces images un prix ni un classement ; « gratuit », « n° 1 » et « meilleur » sont à éviter aussi. Donc rien de tout cela ici.
- **Chaque promesse est vérifiée** : `tools/apercu-ecrans/run.sh fiche:chiffres` donne la durée des leçons (4,7 minutes en moyenne, 5 de
  médiane) ; chaque dialogue a des mots à toucher.
- Les fonds sont les encres des leçons (émeraude, vermillon, lapis, or), puis la nuit ; le mot important est surligné comme dans l'app.
- Chaque image doit se lire seule : un titre ne passe jamais d'une image à l'autre (`rendre.js` prévient s'il s'approche du bord).

## Refaire les images

```bash
cd tools/apercu-ecrans
./run.sh fiche:accueil:serie3:w411:h862:d4 fiche:cours:serie180:w360:h752:d4      # puis les autres, un run.sh par élève
cp out/fiche_….png ../fiche-play/ecrans/accueil.png                              # même nom que dans ecrans/
node tools/fiche-play/rendre.js                                                    # depuis la racine du dépôt
```

| Fichier de `ecrans/` | Scène |
|---|---|
| `accueil` | `fiche:accueil:serie3:w411:h862:d4` |
| `cours` | `fiche:cours:serie180:w360:h752:d4` |
| `mot` | `fiche:medine-t1.l01.vocab-1#1:w360:h752:d4` |
| `memoire` | `fiche:medine-t1.l01.vocab-5#14b:moitie:w360:h752:d4` |
| `ordre` | `fiche:medine-t1.l03.grammar-3#2:juste:w360:h752:d4` |
| `dialogue` | `fiche:medine-t1.l01.dialogue-2#1:mot-3:w360:h752:d4` |
| `reviser` | `fiche:reviser:serie30:w360:h752:d4` |
| `verbe` | `fiche:verbe:w360:h752:d4` (image `-passe`) |
| `nuit` | `fiche:medine-t4.l08.dialogue-1#1:nuit:w360:h752:d4` |

Le jeu de mémoire mélange ses cartes : après une nouvelle capture, vérifier les deux cartes découpées dans `index.html` (`decoupe`).
