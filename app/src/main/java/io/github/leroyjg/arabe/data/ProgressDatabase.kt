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
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Une activité terminée (une ligne par fin d'activité, jamais modifiée ni effacée).
 * La date locale (celle de la journée de l'élève, de 3 h à 3 h) sert à la série de jours ; l'heure exacte à l'historique.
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

/** Première réussite et meilleur score d'une activité. */
data class CompletionRow(
    @ColumnInfo(name = "activity_id") val activityId: String,
    @ColumnInfo(name = "first_date") val firstDate: String,
    @ColumnInfo(name = "best_score") val bestScore: Double,
)

/** Le plus de bonnes réponses qu'on ait eues à une activité. */
data class BestRow(
    @ColumnInfo(name = "activity_id") val activityId: String,
    val best: Int,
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

    /** Le plus de bonnes réponses qu'on ait eues à cette activité ; null si elle n'a jamais été finie. */
    @Query("SELECT MAX(first_try_correct) FROM activity_result WHERE activity_id = :id")
    abstract suspend fun best(id: String): Int?

    /** La même chose pour tout « L'alphabet arabe » : une manche se valide d'après son record. */
    @Query("SELECT activity_id, MAX(first_try_correct) AS best FROM activity_result WHERE activity_id LIKE 'lire.%' GROUP BY activity_id")
    abstract fun bests(): Flow<List<BestRow>>

    /** Les jours des leçons et des défis terminés (une ligne par séance). */
    @Query("SELECT local_date FROM activity_result WHERE activity_id NOT LIKE 'revision:%'")
    abstract fun lessonDays(): Flow<List<String>>

    /** Les jours des séances de révision terminées (une ligne par séance). */
    @Query("SELECT local_date FROM activity_result WHERE activity_id LIKE 'revision:%'")
    abstract fun reviewDays(): Flow<List<String>>

    @Query("SELECT local_date FROM activity_result WHERE activity_id NOT LIKE 'revision:%'")
    abstract suspend fun lessonDaysNow(): List<String>

    @Query("SELECT local_date FROM activity_result WHERE activity_id LIKE 'revision:%'")
    abstract suspend fun reviewDaysNow(): List<String>

    /** Ce qui a été terminé ce jour-là, dans l'ordre : ids des leçons et des défis, « revision:… » pour une révision. */
    @Query("SELECT activity_id FROM activity_result WHERE local_date = :date ORDER BY id")
    abstract suspend fun activitiesOn(date: String): List<String>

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

    /** Les jours de leçons, pour la série des leçons. */
    val lessonEntries: Flow<List<DayEntry>> = dao.lessonDays().map { days -> days.map { DayEntry(it) } }

    /** Les jours de révisions, pour la série des révisions. */
    val reviewEntries: Flow<List<DayEntry>> = dao.reviewDays().map { days -> days.map { DayEntry(it) } }

    /** Ce qui a été terminé le jour [epochDay] (voir [ProgressDao.activitiesOn]). */
    suspend fun activitiesOn(epochDay: Long): List<String> = dao.activitiesOn(LocalDate.ofEpochDay(epochDay).toString())

    /** Le record d'une manche de 60 secondes, en bonnes réponses (voir [ProgressDao.best]). */
    suspend fun best(activityId: String): Int? = dao.best(activityId)

    /** Les records de « L'alphabet arabe » (voir [ProgressDao.bests]). */
    val bests: Flow<Map<String, Int>> = dao.bests().map { rows -> rows.associate { it.activityId to it.best } }

    /** Les séries de leçons et de révisions telles qu'elles sont maintenant (rappel quotidien). */
    suspend fun statsNow(): Pair<ActivityStats, ActivityStats> {
        val today = learnerToday()
        return ActivityStats(dao.lessonDaysNow().map { DayEntry(it) }, today) to
            ActivityStats(dao.reviewDaysNow().map { DayEntry(it) }, today)
    }

    /** Écritures en cours (les badges attendent qu'elles soient faites avant de compter). */
    private val pending = mutableListOf<Job>()

    /** Attend la fin des écritures lancées jusqu'ici. */
    suspend fun idle() {
        synchronized(pending) { pending.toList() }.joinAll()
    }

    /** Enregistre une séance terminée ; rend son heure de fin (millisecondes). */
    fun record(
        activityId: String,
        score: Double,
        firstTryCorrect: Int,
        exerciseCount: Int,
        xp: Int,
        passed: Boolean,
    ): Long {
        val entity = ActivityResultEntity(
            activityId = activityId,
            finishedAt = System.currentTimeMillis(),
            localDate = learnerToday().toString(),
            score = score,
            firstTryCorrect = firstTryCorrect,
            exerciseCount = exerciseCount,
            xp = xp,
            passed = passed,
        )
        val job = writes.launch { dao.insert(entity) }
        synchronized(pending) {
            pending.removeAll { it.isCompleted }
            pending += job
        }
        return entity.finishedAt
    }

    companion object {
        /** Préfixe des séances de révision dans l'historique (aussi écrit en dur dans les requêtes ci-dessus). */
        const val REVIEW_PREFIX = "revision:"
    }
}
