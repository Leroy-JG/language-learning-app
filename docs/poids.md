# Le poids de l'app

Demande de l'utilisateur (24 décembre) : alléger l'app **sans un seul bug et sans rien perdre en qualité** ; il préfère qu'elle ne
change pas de poids plutôt que de gagner des mégaoctets au prix d'un bug. Tout ce qui suit est donc **sans perte et vérifié
automatiquement** : l'app joue exactement les mêmes sons, lit exactement les mêmes textes et montre les mêmes images.

| | Version 984 | Version allégée |
|---|---|---|
| APK (ce qu'on télécharge) | 156,9 Mo | **119,1 Mo** |
| dont les sons | 138,6 Mo | 108,3 Mo |
| dont les textes des cours | 6,0 Mo | 3,7 Mo |
| dont le code | 7,8 Mo | 3,1 Mo (déplié sur le téléphone : 22,9 Mo → 7,6 Mo) |
| dont les textes des bibliothèques | 0,65 Mo | 0,09 Mo |
| **Place prise une fois installée** (Android 8) | 183 Mo | **129 Mo** |

## 1. Les sons : un seul fichier, sans l'emballage répété

Chaque son (`app/src/main/assets/audio/<empreinte>.webm`) est un petit fichier WebM écrit par ffmpeg. Sur 134 Mo, 26,7 Mo n'étaient
que de l'emballage, le même dans les 28 501 fichiers (étiquettes, index, un en-tête toutes les 20 ms), et l'APK ajoutait 4,4 Mo pour
retrouver autant de fichiers.

- À la compilation, `AudioPackWriter` range tous les sons dans `sons/loura.sons` : seulement la voix (les paquets Opus, sans aucune
  recompression) et les quelques octets qui permettent de refaire l'emballage. Forme du fichier : en tête de `AudioPack.kt`.
- Dans l'app, `AudioPack.load` refait le fichier WebM **à l'octet près** (`OpusWebm.write`), et le lecteur d'Android le lit comme avant :
  dans un petit fichier du dossier temporaire, effacé dès qu'il est ouvert ; si le téléphone est plein, directement en mémoire.
- Un fichier d'une autre forme (MP3, autre version de ffmpeg) est gardé tel quel : `AudioPack.pack` vérifie lui-même qu'il sait le
  refaire. La compilation dit combien (« gardés tels quels ») : si une nouvelle version de ffmpeg change l'emballage, l'app marche
  toujours, elle s'allège seulement moins ; il suffit alors d'adapter `OpusWebm`.
- **Les fichiers du dépôt ne changent pas** : `tools/generate_audio.py` et `tools/ecoute/` travaillent toujours sur
  `app/src/main/assets/audio/`.

Ranger les sons dans un seul fichier supprime aussi la cause de « Loura ne répond pas » à la première leçon : l'app demandait la liste
du dossier, Android triait les 28 501 noms en les insérant un à un (plus de deux minutes sur le téléphone virtuel du § 5, très lent) et
bloquait pendant ce temps tous les textes et toutes les images. Ne jamais demander la liste d'un dossier de l'APK (`assets.list`).

## 2. Les textes des cours : un seul fichier, compressé chapitre par chapitre

Les 3 061 fichiers JSON de `app/src/main/assets/content/` étaient compressés un par un dans l'APK. `ContentPackWriter` compresse
ensemble ceux d'un même chapitre (ils se ressemblent) dans `cours/loura.cours` ; `ContentPack` les rend tels quels. Le chargement au
démarrage est aussi plus rapide d'un quart à un tiers (mesuré sur le téléphone virtuel : 254 à 273 s au lieu de 376) : un chapitre se lit
d'un coup.

## 3. Le code : seulement ce qui sert

R8 (`isMinifyEnabled`, `app/proguard-rules.pro`) retire de l'APK le code des bibliothèques que l'app ne peut pas atteindre. Réglage
volontairement prudent : **rien n'est renommé, rien n'est réécrit, tout le code de Loura est gardé**. Le seul risque de cet outil est
de retirer du code qu'une bibliothèque cherche par son nom ; vérifié le 24 décembre (§ 5). **À revérifier de la même façon quand une
bibliothèque est ajoutée ou change de version.**

Les bibliothèques d'Android apportaient aussi leurs textes en 75 langues (lus par l'aide vocale) : l'app garde le français, l'arabe et
l'anglais (`localeFilters`).

## 4. Ce qui empêche une erreur de passer

- `./gradlew -p core test` : `AudioPackTest` range et relit les 28 501 sons ; `ContentPackTest` compare le cours chargé depuis le fichier
  rangé et celui du dépôt.
- À la compilation, la tâche `prepareAssets` relit tout ce qu'elle a rangé et s'arrête à la première différence.
- Sur l'APK final, avant de le publier, la CI lance `./gradlew -p core checkApk -Papk=…` : chaque son, chaque texte et chaque image doit
  être celui du dépôt, et les deux fichiers rangés ne doivent pas être compressés (sinon l'app ne pourrait pas les lire).

## 5. Essayer l'app sans téléphone

`tools/essai-telephone/essai.py` installe l'APK sur un téléphone virtuel sans écran et s'en sert : première leçon, un mot écouté jusqu'au
bout, Réviser, Paramètres. **À faire avant de publier un changement de bibliothèque, de `app/build.gradle.kts` ou de
`app/proguard-rules.pro`** (il faut que l'environnement autorise `dl.google.com` ; c'est le cas de « Default » depuis le 24 décembre) :

```bash
python3 tools/essai-telephone/essai.py preparer 26     # une fois : Android 8, le plus ancien accepté (30 : Android 11)
python3 tools/essai-telephone/essai.py demarrer 26
python3 tools/essai-telephone/essai.py essayer app/build/outputs/apk/release/app-release.apk 26
python3 tools/essai-telephone/essai.py lire app/build/outputs/apk/release/app-release.apk 26      # « L'alphabet arabe » : la première leçon, la révision du lendemain
python3 tools/essai-telephone/essai.py mot app/build/outputs/apk/release/app-release.apk 26       # « L'alphabet arabe » : une leçon qui finit par un mot écrit au doigt
python3 tools/essai-telephone/essai.py jour app/build/outputs/apk/release/app-release.apk 26      # la fenêtre du jour, qui change à 3 h du matin
```

**Quand GitHub refuse de compiler** (quota épuisé, dépôt privé) : `ANDROID_HOME=/opt/android-sdk python3 tools/version_essai.py loura-essai.apk` fabrique
« Loura essai », une dizaine de Mo, qui s'installe **à côté** de la vraie app sans toucher à sa progression. Elle n'a que les sons de « L'alphabet arabe » (ailleurs, la voix
du téléphone les remplace). À donner à l'utilisateur pour qu'il voie une nouveauté sans attendre ; ce n'est jamais une version à garder.

Avec le même accès, l'app entière se compile ici sans GitHub : `ANDROID_HOME=/opt/android-sdk ./gradlew :app:assembleRelease` (SDK :
`sdkmanager "platforms;android-35" "build-tools;35.0.0"`), signée avec une clé d'essai : à ne pas donner à l'utilisateur, elle ne s'installe
pas par-dessus la sienne.

Fait le 24 décembre pour la version allégée :

- **APK final** : les 28 501 sons, les 3 061 textes et les images sont identiques à ceux du dépôt (`checkApk`).
- **Android 8 (téléphone virtuel)** : première leçon ouverte puis jouée jusqu'à la fin, sons entendus jusqu'au bout (aussi quand le dossier temporaire
  est interdit), badge gagné et partagé, progression exportée puis importée (1 107 séances, 1 610 cartes), « Tout réviser », Conjugaison,
  Paramètres ; aucun plantage. Installée par-dessus la version 984 : série, badges, tome et mots à réviser inchangés.
- **Android 11 (téléphone virtuel)** : `essai.py` en entier, première leçon, son, Réviser, Paramètres.
- **Android 15 (Robolectric, le vrai code d'Android)** : les tests d'écran de l'app passent avec le code allégé par R8 ; les images sont
  identiques au pixel près, sauf là où l'app tire des questions au hasard.
- **R8** : aucun appel vers du code retiré (outil `tracereferences` de Google), et chacun des endroits où une bibliothèque cherche une
  classe ou un champ par son nom a été relu : tout y est.

## 6. Pistes écartées

- **Recompresser les voix** (moins de kilobits) : c'est la seule façon de gagner encore beaucoup, mais elles perdraient en qualité.
- **Regrouper les paquets Opus** (−6 Mo) : même son en théorie, mais une forme de fichier peu courante, à risque sur certains téléphones.
- **Images des mots en WebP sans perte** (−0,3 Mo) : trop peu pour toucher à 85 images et à leur outil.
- **Bruitages compressés** (−0,2 Mo) : ils doivent partir sans délai.
- **R8 en mode complet** (code réécrit et renommé, encore 1 à 2 Mo) : le gain ne vaut pas le risque.
