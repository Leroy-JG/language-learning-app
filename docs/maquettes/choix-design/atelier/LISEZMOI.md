# Atelier des choix de design (23 décembre)

Essais montrés à l'utilisateur dans `../index.html` (sept choix, trois options chacun). Rien de tout cela n'est dans l'app.

- `variantes.patch` : ce qui change dans `app/src/main/java` pour brancher les variantes (à appliquer sur une **copie** du code).
- `Essai.kt`, `EssaiVues.kt`, `EssaiEcriture.kt` : les variantes elles-mêmes (bouton, barre du bas, correction, chiffres de Réviser),
  à poser à côté du code de `tools/apercu-ecrans/`. Une scène les choisit par `v.clé=valeur` : `accueil:v.titre=bhai:v.barre=point`.
- `svg/` : dix images de mots redessinées (formes pleines, sans contour, sans visage).
- `images.js`, `images_encre.js` : la version « encre verte » des images OpenMoji, faite automatiquement (visages retirés).
- Polices essayées, toutes libres (OFL), depuis npm : `@fontsource/baloo-bhaijaan-2`, `@fontsource/scheherazade-new`, `@fontsource/amiri`,
  `@fontsource/noto-naskh-arabic`. Elles ont toutes les voyelles, l'alif suscrit et la waṣla.
