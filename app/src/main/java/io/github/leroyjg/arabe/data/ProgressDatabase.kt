package io.github.leroyjg.arabe.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import io.github.leroyjg.arabe.engine.ActivityStats
import io.github.leroyjg.arabe.engine.DayEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Une activité terminée (une ligne par fin d'activité, jamais modifiée ni effacée).
 * La date locale sert à la série de jours ; l'heure exacte à l'historique.
 * Les séances de révision sont enregistrées aussi, avec un id qui commence par « revision: ».
 */
@Entity(tableName = "activity_result", indices = [Index("activity_id")])
data class ActivityResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "activity_id") val activityId: String,
    @ColumnInfo(name = "finished_at") val finishedAt: Long,
    @ColumnInfo(name = "local_date") val localDate: String,
    val score: Double,
    @ColumnInfo(name = "first_try_correct") val firstTryCorrect: Int,
    @ColumnInfo(name = "exercise_count") val exerciseCount: Int,
    val xp: Int,
    val passed: Boolean,
)

/** Date et XP d'une activité terminée (statistiques : série de jours, objectif du jour, calendrier). */
data class DayEntryRow(
    @ColumnInfo(name = "local_date") val localDate: String,
    val xp: Int,
)

/** Première réussite et meilleur score d'une activité. */
data class CompletionRow(
    @ColumnInfo(name = "activity_id") val activityId: String,
    @ColumnInfo(name = "first_date") val firstDate: String,
    @ColumnInfo(name = "best_score") val bestScore: Double,
)

@Dao
abstract class ProgressDao {
    @Insert
    abstract suspend fun insert(result: ActivityResultEntity)

    @Query("SELECT DISTINCT activity_id FROM activity_result WHERE passed = 1")
    abstract fun completedActivityIds(): Flow<List<String>>

    @Query(
        "SELECT activity_id, MIN(local_date) AS first_date, MAX(score) AS best_score " +
            "FROM activity_result WHERE passed = 1 GROUP BY activity_id",
    )
    abstract suspend fun completions(): List<CompletionRow>

    @Query("SELECT local_date, xp FROM activity_result")
    abstract fun dayEntries(): Flow<List<DayEntryRow>>

    @Query("SELECT local_date, xp FROM activity_result")
    abstract suspend fun dayEntriesNow(): List<DayEntryRow>

    @Query("SELECT * FROM activity_result ORDER BY id")
    abstract suspend fun all(): List<ActivityResultEntity>

    @Query("DELETE FROM activity_result")
    abstract suspend fun deleteAll()

    @Insert
    abstract suspend fun insertAll(results: List<ActivityResultEntity>)

    /** Remplace tout l'historique (import d'une sauvegarde, réinitialisation). */
    @Transaction
    open suspend fun replaceAll(results: List<ActivityResultEntity>) {
        deleteAll()
        insertAll(results)
    }
}

/**
 * Base de la progression. Chaque changement de schéma passe par une migration écrite et testée :
 * la base n'est jamais effacée lors d'une mise à jour de l'app.
 */
@Database(entities = [ActivityResultEntity::class], version = 1, exportSchema = true)
abstract class ProgressDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        const val NAME = "progression.db"

        fun create(context: Context): ProgressDatabase =
            Room.databaseBuilder(context.applicationContext, ProgressDatabase::class.java, NAME).build()
    }
}

/** Accès à la progression ; les écritures continuent même si l'écran qui les demande se ferme. */
class ProgressRepository(val dao: ProgressDao) {
    private val writes = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Ids des activités terminées (réussies au moins une fois). */
    val completed: Flow<Set<String>> = dao.completedActivityIds().map { it.toSet() }

    /** L'historique daté, pour les statistiques (série de jours, objectif du jour, calendrier). */
    val dayEntries: Flow<List<DayEntry>> = dao.dayEntries().map { rows -> rows.map { DayEntry(it.localDate, it.xp) } }

    /** Les statistiques telles qu'elles sont maintenant (rappel quotidien). */
    suspend fun statsNow(): ActivityStats =
        ActivityStats(dao.dayEntriesNow().map { DayEntry(it.localDate, it.xp) }, LocalDate.now())

    fun record(
        activityId: String,
        score: Double,
        firstTryCorrect: Int,
        exerciseCount: Int,
        xp: Int,
        passed: Boolean,
    ) {
        val entity = ActivityResultEntity(
            activityId = activityId,
            finishedAt = System.currentTimeMillis(),
            localDate = LocalDate.now().toString(),
            score = score,
            firstTryCorrect = firstTryCorrect,
            exerciseCount = exerciseCount,
            xp = xp,
            passed = passed,
        )
        writes.launch { dao.insert(entity) }
    }

    companion object {
        /** Préfixe des séances de révision dans l'historique. */
        const val REVIEW_PREFIX = "revision:"
    }
}
