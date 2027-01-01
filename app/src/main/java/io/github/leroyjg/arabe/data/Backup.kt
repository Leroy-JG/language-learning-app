package io.github.leroyjg.arabe.data

import io.github.leroyjg.arabe.review.CardKind
import io.github.leroyjg.arabe.review.Grade
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import java.time.LocalDate

/** Fichier de sauvegarde de la progression (export / import manuel). */
@Serializable
data class BackupFile(
    val format: String,
    val version: Int,
    val exportedAt: String,
    val results: List<BackupResult>,
    val cards: List<BackupCard>,
    val logs: List<BackupLog>,
    val saved: List<BackupSaved>,
    /** Temps d'étude par jour (absent des sauvegardes faites avant son arrivée). */
    val studyTime: List<BackupStudyDay> = emptyList(),
    /** Badges gagnés et leurs compteurs (absents des sauvegardes faites avant leur arrivée). */
    val badges: BadgeBackup? = null,
)

@Serializable
data class BackupResult(
    val activityId: String,
    val finishedAt: Long,
    val localDate: String,
    val score: Double,
    val firstTryCorrect: Int,
    val exerciseCount: Int,
    val xp: Int,
    val passed: Boolean,
)

@Serializable
data class BackupCard(
    val key: String,
    val kind: Int,
    val stability: Double,
    val difficulty: Double,
    val lastReviewDay: Long,
    val dueDay: Long,
    val reps: Int,
    val lapses: Int,
    val lastGrade: Int,
)

@Serializable
data class BackupLog(val cardKey: String, val reviewedAt: Long, val day: Long, val grade: Int, val source: Int)

@Serializable
data class BackupSaved(val itemId: String, val savedAt: Long)

@Serializable
data class BackupStudyDay(
    val localDate: String,
    val lessonsMillis: Long,
    val vocabularyMillis: Long,
    val grammarMillis: Long,
    /** Absent des sauvegardes faites avant l'entraînement de conjugaison. */
    val conjugationMillis: Long = 0,
    /** Absent des sauvegardes faites avant « L'alphabet arabe ». */
    val lettersMillis: Long = 0,
)

/** Export et import de toute la progression (leçons, révisions, favoris, temps d'étude) dans un fichier JSON. */
class BackupManager(
    private val progress: ProgressDao,
    private val review: ReviewDao,
    private val studyTime: StudyTimeStore,
    private val dailyReview: DailyReviewStore,
    private val badges: BadgeStore,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun export(out: OutputStream) {
        val file = BackupFile(
            format = FORMAT,
            version = VERSION,
            exportedAt = Instant.now().toString(),
            results = progress.all().map {
                BackupResult(it.activityId, it.finishedAt, it.localDate, it.score, it.firstTryCorrect, it.exerciseCount, it.xp, it.passed)
            },
            cards = review.allCards().map {
                BackupCard(it.key, it.kind, it.stability, it.difficulty, it.lastReviewDay, it.dueDay, it.reps, it.lapses, it.lastGrade)
            },
            logs = review.allLogs().map { BackupLog(it.cardKey, it.reviewedAt, it.day, it.grade, it.source) },
            saved = review.allSaved().map { BackupSaved(it.itemId, it.savedAt) },
            studyTime = studyTime.days.value.map { BackupStudyDay(it.localDate, it.lessonsMillis, it.vocabularyMillis, it.grammarMillis, it.conjugationMillis, it.lettersMillis) },
            badges = badges.snapshot().copy(pending = emptyList()),
        )
        out.bufferedWriter(Charsets.UTF_8).use { it.write(json.encodeToString(BackupFile.serializer(), file)) }
    }

    /** Lit et vérifie un fichier ; renvoie null s'il n'est pas une sauvegarde de l'app (voir [BackupReader]). */
    fun read(input: InputStream): BackupFile? = BackupReader.read(input)

    /** Remplace toute la progression par celle de la sauvegarde. */
    suspend fun restore(file: BackupFile) {
        progress.replaceAll(
            file.results.map {
                ActivityResultEntity(
                    activityId = it.activityId, finishedAt = it.finishedAt, localDate = it.localDate, score = it.score,
                    firstTryCorrect = it.firstTryCorrect, exerciseCount = it.exerciseCount, xp = it.xp, passed = it.passed,
                )
            },
        )
        review.replaceAll(
            cards = file.cards.map {
                ReviewCardEntity(it.key, it.kind, it.stability, it.difficulty, it.lastReviewDay, it.dueDay, it.reps, it.lapses, it.lastGrade)
            },
            logs = file.logs.map { ReviewLogEntity(cardKey = it.cardKey, reviewedAt = it.reviewedAt, day = it.day, grade = it.grade, source = it.source) },
            saved = file.saved.map { SavedItemEntity(it.itemId, it.savedAt) },
        )
        studyTime.replaceAll(file.studyTime.map { StudyRecord(it.localDate, it.lessonsMillis, it.vocabularyMillis, it.grammarMillis, it.conjugationMillis, it.lettersMillis) })
        dailyReview.clear()
        // Une sauvegarde d'avant les badges : ils seront retrouvés en silence dans l'historique importé.
        badges.replace(file.badges ?: BadgeBackup())
    }

    /** Efface toute la progression. */
    suspend fun reset() {
        progress.replaceAll(emptyList())
        review.replaceAll(emptyList(), emptyList(), emptyList())
        studyTime.replaceAll(emptyList())
        dailyReview.clear()
        badges.replace(null)
    }

    companion object {
        const val FORMAT = "loura-progression"

        /** Les sauvegardes faites avant le changement de nom de l'app restent lisibles. */
        internal val ACCEPTED_FORMATS = setOf(FORMAT, "lurata-progression")
        const val VERSION = 1
    }
}

/**
 * Lecture d'un fichier de sauvegarde. Le fichier vient de l'extérieur (il a pu être modifié à la main, ou ne pas être
 * une sauvegarde du tout) : sa taille est bornée et chaque valeur est vérifiée avant de toucher aux bases.
 */
internal object BackupReader {
    /** Taille maximale d'un fichier de sauvegarde (une sauvegarde réelle pèse bien moins). */
    const val MAX_BYTES = 32L * 1024 * 1024
    private const val MAX_ID_LENGTH = 200
    private const val MAX_XP = 100_000
    private const val MAX_COUNT = 1_000_000
    private const val MAX_STABILITY = 1_000_000.0
    private const val MAX_DAY = 84_000L

    /** Une journée (temps d'étude d'une sorte en un jour, avec de la marge pour un changement d'heure). */
    private const val MAX_DAY_MILLIS = 26L * 3_600_000

    private val json = Json { ignoreUnknownKeys = true }

    /** Le texte du fichier, ou null s'il dépasse [MAX_BYTES] (un fichier énorme saturerait la mémoire). */
    private fun readLimited(input: InputStream): String? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            total += n
            if (total > MAX_BYTES) return null
            out.write(buffer, 0, n)
        }
        return String(out.toByteArray(), Charsets.UTF_8)
    }

    /** Le fichier lu, ou null s'il n'est pas une sauvegarde de l'app valable. */
    fun read(input: InputStream): BackupFile? = runCatching {
        val text = readLimited(input) ?: return null
        json.decodeFromString(BackupFile.serializer(), text)
    }.getOrNull()?.takeIf { it.format in BackupManager.ACCEPTED_FORMATS && it.version in 1..BackupManager.VERSION && it.isValid() }

    /** Chaque valeur est de celles que l'app écrit elle-même : un fichier modifié à la main ne peut rien casser. */
    private fun BackupFile.isValid(): Boolean =
        results.all { it.isValid() } && cards.all { it.isValid() } && logs.all { it.isValid() } && saved.all { it.isValid() } &&
            studyTime.all { it.isValid() } && studyTime.map { it.localDate }.toSet().size == studyTime.size &&
            cards.map { it.key }.toSet().size == cards.size &&
            saved.map { it.itemId }.toSet().size == saved.size

    private fun BackupResult.isValid(): Boolean =
        isId(activityId) && score in 0.0..1.0 && isDate(localDate) && finishedAt >= 0 &&
            xp in 0..MAX_XP && exerciseCount in 0..MAX_COUNT && firstTryCorrect in 0..MAX_COUNT

    private fun BackupCard.isValid(): Boolean =
        isId(key) && CardKind.of(kind) != null && Grade.of(lastGrade) != null &&
            stability.isFinite() && stability > 0 && stability <= MAX_STABILITY && difficulty in 1.0..10.0 &&
            isDay(lastReviewDay) && isDay(dueDay) && reps in 0..MAX_COUNT && lapses in 0..MAX_COUNT

    private fun BackupLog.isValid(): Boolean =
        isId(cardKey) && reviewedAt >= 0 && isDay(day) && Grade.of(grade) != null && source in 0..2

    private fun BackupSaved.isValid(): Boolean = isId(itemId) && savedAt >= 0

    private fun BackupStudyDay.isValid(): Boolean =
        isDate(localDate) && lessonsMillis in 0..MAX_DAY_MILLIS && vocabularyMillis in 0..MAX_DAY_MILLIS &&
            grammarMillis in 0..MAX_DAY_MILLIS && conjugationMillis in 0..MAX_DAY_MILLIS && lettersMillis in 0..MAX_DAY_MILLIS

    private fun isId(text: String): Boolean = text.isNotBlank() && text.length <= MAX_ID_LENGTH

    private fun isDate(text: String): Boolean = runCatching { LocalDate.parse(text) }.isSuccess

    /** Un jour (compté depuis le 1er janvier 1970) entre 1970 et l'an 2200. */
    private fun isDay(day: Long): Boolean = day in 0..MAX_DAY
}
