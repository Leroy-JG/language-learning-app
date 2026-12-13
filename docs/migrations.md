# Bases de données : ne jamais perdre la progression

L'app a deux bases Room :

- `ProgressDatabase` (`progression.db`) : les activités terminées, leur score, leur date et leurs XP (colonne conservée, plus affichée depuis la bêta 1) ;
- `ReviewDatabase` (`revision.db`) : les cartes de révision (FSRS) et leur historique.

Les réglages sont dans les `SharedPreferences` « reglages » (`data/Settings.kt`) : un réglage ajouté a une valeur
par défaut et ne demande aucune migration.

## Le garde-fou de la CI

Room exporte à chaque build le schéma de chaque base dans `app/schemas/<classe>/<version>.json`. Ces fichiers sont
versionnés. L'étape « Schémas des bases de données » de `.github/workflows/android.yml` échoue (et la version n'est
pas publiée) si un schéma diffère de celui du dépôt : une entité a changé sans qu'on ait prévu la migration. Le
nouveau schéma est affiché dans le journal de l'étape, entre `===== debut` et `===== fin`.

## Modifier une table (ajouter une colonne, une table…)

1. Modifier l'entité, **augmenter `version`** dans `@Database`.
2. Écrire la migration et l'ajouter au `Room.databaseBuilder(...)` avec `.addMigrations(...)`. Exemple, pour une
   colonne ajoutée avec une valeur par défaut :

   ```kotlin
   val MIGRATION_1_2 = object : Migration(1, 2) {
       override fun migrate(db: SupportSQLiteDatabase) {
           db.execSQL("ALTER TABLE activity_result ADD COLUMN duration_ms INTEGER NOT NULL DEFAULT 0")
       }
   }
   ```

   Ne jamais utiliser `fallbackToDestructiveMigration` (il efface tout).
3. Pousser : la CI échoue et affiche le nouveau schéma `2.json` dans son journal ; le récupérer
   (`gh api repos/Leroy-JG/language-learning-app/actions/jobs/<id>/logs`) et le commiter dans `app/schemas/`,
   à côté de `1.json`, qu'on ne touche jamais.
4. Mettre à jour l'export et l'import de sauvegarde (`data/Backup.kt`) si la nouvelle colonne doit y figurer :
   un ancien fichier de sauvegarde doit toujours pouvoir être importé.
