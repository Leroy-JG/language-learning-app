# Sécurité de l'app (audit du 12 décembre)

L'app est **100 % hors ligne** : pas de permission Internet (retirée même si une bibliothèque en déclarait une), pas
de compte, pas de serveur, pas de collecte. Les seules données sont la progression de l'utilisateur, sur son téléphone.

## Ce qui a été vérifié

- **Manifeste** : seule l'activité principale est ouverte aux autres apps (obligatoire pour l'icône) et elle ne lit
  rien de ce qu'on lui envoie. Le récepteur du rappel n'est pas exporté ; celui du redémarrage n'agit que sur deux
  messages que seul Android peut envoyer (`BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`) et ne fait que reprogrammer
  l'alarme. Les `PendingIntent` sont explicites et immuables (`FLAG_IMMUTABLE`). Pas de `WebView`, pas de
  fournisseur de contenu, pas de fichier partagé.
- **Sauvegarde Android** (`allowBackup`) : gardée volontairement, pour que la progression suive l'utilisateur sur un
  nouveau téléphone. Elle ne contient que la progression et les réglages, rien de sensible.
- **Import d'une sauvegarde** : le fichier vient de l'extérieur. Corrigé : sa taille est bornée (32 Mo), chaque
  valeur est vérifiée (dates, scores, types de cartes, notes, difficulté, jours…) avant de toucher aux bases, et une
  erreur pendant l'import affiche un message au lieu de fermer l'app (`BackupReader`, testé par `BackupReaderTest`).
- **Liens** : le seul lien (le site des supports de cours, dans « À propos ») ouvre le navigateur du téléphone ;
  l'app elle-même ne se connecte à rien.
- **Dépôt GitHub (privé)** : l'historique ne contient ni clé, ni mot de passe, ni jeton (recherche dans tous les commits). La
  clé de signature n'y est que chiffrée (`signing/release.keystore.enc`, AES-256, PBKDF2 600 000 itérations) ; sa
  solidité dépend du secret `SIGNING_PASSPHRASE`, qui n'est que dans GitHub. `.gitignore` refuse aussi les PDF
  (droits d'auteur du professeur), les fichiers `.env` et les caches Python : précautions utiles si le dépôt
  redevenait public un jour.
- **Publication (GitHub Actions)** : les actions utilisées sont figées sur un commit précis (une étiquette « v4 » peut
  être déplacée par celui qui la contrôle) ; le jeton de GitHub n'est pas laissé dans le dépôt cloné ; la clé
  déchiffrée est effacée à la fin, même si une étape échoue. Les demandes de fusion venues d'un autre dépôt n'ont
  accès à aucun secret (règle de GitHub) et ne publient rien.
- **Clé Azure** (voix enregistrées) : jamais dans le dépôt ; c'est un secret réseau de l'environnement de travail,
  ajouté par le proxy.

## Choix laissés tels quels

- **R8 (réduction et brouillage du code)** non activé : le code est public de toute façon, et l'activer sans pouvoir
  tester l'app sur un téléphone risquerait des plantages (sérialisation, Room). À reconsidérer avec un test sur
  appareil.
- L'adresse e-mail du compte GitHub du propriétaire apparaît dans les commits de fusion faits depuis GitHub (dépôt
  privé : visible du seul propriétaire).

## Ajouts du 12 décembre

- **Sauvegarde automatique** (`data/AutoBackup.kt`) : l'utilisateur choisit un dossier avec le sélecteur d'Android,
  qui ne donne accès qu'à ce dossier ; l'autorisation est rendue quand la sauvegarde est désactivée. L'app n'efface
  que ses propres fichiers `loura-sauvegarde-*.json` (les trois plus récents sont gardés).
- **Signaler un problème** (`ui/report/ReportProblem.kt`) : l'app n'envoie rien elle-même ; elle ouvre la messagerie
  avec un e-mail prérempli (version de l'app, modèle du téléphone, version d'Android, identifiant de l'écran), que
  l'utilisateur relit avant de l'envoyer. L'adresse du développeur (`report_email`) est visible dans l'app.
