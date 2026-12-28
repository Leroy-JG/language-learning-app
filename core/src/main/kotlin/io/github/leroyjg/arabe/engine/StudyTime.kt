package io.github.leroyjg.arabe.engine

/** Ce que compte le temps d'étude : les leçons (et les défis), puis la révision des mots, de la grammaire, de la conjugaison et des lettres. */
enum class StudyKind {
    LESSONS,
    VOCABULARY,
    GRAMMAR,
    CONJUGATION,
    LETTERS,
    ;

    companion object {
        /** Les sortes de révision : tout, sauf les leçons. */
        val REVIEWS: List<StudyKind> = entries - LESSONS
    }
}

/** Temps d'étude d'une journée, en millisecondes ; [epochDay] : jours depuis le 1er janvier 1970 (date locale). */
data class StudyDay(
    val epochDay: Long,
    val lessonsMillis: Long = 0,
    val vocabularyMillis: Long = 0,
    val grammarMillis: Long = 0,
    val conjugationMillis: Long = 0,
    val lettersMillis: Long = 0,
) {
    val totalMillis: Long get() = StudyKind.entries.sumOf { millis(it) }

    fun millis(kind: StudyKind): Long = when (kind) {
        StudyKind.LESSONS -> lessonsMillis
        StudyKind.VOCABULARY -> vocabularyMillis
        StudyKind.GRAMMAR -> grammarMillis
        StudyKind.CONJUGATION -> conjugationMillis
        StudyKind.LETTERS -> lettersMillis
    }

    fun millis(kinds: Collection<StudyKind>): Long = kinds.sumOf { millis(it) }

    fun plus(kind: StudyKind, millis: Long): StudyDay = when (kind) {
        StudyKind.LESSONS -> copy(lessonsMillis = lessonsMillis + millis)
        StudyKind.VOCABULARY -> copy(vocabularyMillis = vocabularyMillis + millis)
        StudyKind.GRAMMAR -> copy(grammarMillis = grammarMillis + millis)
        StudyKind.CONJUGATION -> copy(conjugationMillis = conjugationMillis + millis)
        StudyKind.LETTERS -> copy(lettersMillis = lettersMillis + millis)
    }
}

/**
 * Totaux du temps d'étude, ou d'une partie seulement ([kinds], par exemple [StudyKind.REVIEWS]) : en tout, aujourd'hui
 * ([today]), cette semaine (depuis lundi) et ce mois (depuis le 1er). Les jours sont des numéros de jour
 * ([StudyDay.epochDay]) : un jour postérieur à aujourd'hui (horloge remise à l'heure) ne compte que dans le total.
 */
class StudyTotals(days: List<StudyDay>, today: Long, kinds: Collection<StudyKind> = StudyKind.entries) {
    val totalMillis: Long = days.sumOf { it.millis(kinds) }
    val todayMillis: Long = days.since(today, today, kinds)
    val weekMillis: Long = days.since(CivilDate.mondayOf(today), today, kinds)
    val monthMillis: Long = days.since(CivilMonth.of(today).firstDay, today, kinds)

    private fun List<StudyDay>.since(first: Long, today: Long, kinds: Collection<StudyKind>): Long =
        filter { it.epochDay in first..today }.sumOf { it.millis(kinds) }
}

/** Une minute, en millisecondes. */
const val MINUTE_MILLIS = 60_000L

/**
 * Un temps d'étude en minutes entières, qui s'additionnent juste : leçons et révision font toujours le total. Le total et la révision sont
 * arrondis au-dessous, comme dans [StudyTotals] ; les leçons prennent ce qui reste.
 */
class StudyMinutes(totalMillis: Long, reviewMillis: Long) {
    val total: Int = (totalMillis / MINUTE_MILLIS).toInt()
    val reviews: Int = (reviewMillis / MINUTE_MILLIS).toInt()
    val lessons: Int = total - reviews
}

/**
 * Partage [total] minutes entre [parts] (des durées en millisecondes affichées sous ce total), pour qu'elles s'additionnent juste.
 * Chaque part est arrondie au-dessous ; les minutes qui manquent vont aux plus gros restes.
 */
fun splitMinutes(total: Int, parts: List<Long>): List<Int> {
    val minutes = parts.map { (it / MINUTE_MILLIS).toInt() }
    val missing = (total - minutes.sum()).coerceIn(0, parts.size)
    val rounded = parts.indices.sortedByDescending { parts[it] % MINUTE_MILLIS }.take(missing).toSet()
    return minutes.mapIndexed { i, m -> if (i in rounded) m + 1 else m }
}

/**
 * Chronomètre d'une séance : il ne compte que le temps « actif ». Il tourne entre [resume] et [pause] (l'écran de
 * la séance est visible) et, après le dernier geste de l'élève ([touch]), au plus [idleCapMillis] : un téléphone
 * laissé allumé sur une leçon ne gonfle pas le compteur. [take] rend le temps compté depuis l'appel précédent.
 *
 * Les instants viennent d'une horloge qui ne recule pas (temps écoulé depuis le démarrage du téléphone) ; un instant
 * antérieur au dernier reçu est ignoré.
 */
class StudyClock(private val idleCapMillis: Long = IDLE_CAP_MILLIS) {
    private var running = false
    private var lastTouch = 0L
    private var countedUntil = 0L
    private var pending = 0L

    /** L'écran de la séance devient visible. */
    fun resume(now: Long) {
        if (running) return
        running = true
        lastTouch = maxOf(now, countedUntil)
        countedUntil = lastTouch
    }

    /** Un geste de l'élève (toucher l'écran) : le temps compte de nouveau pendant [idleCapMillis]. */
    fun touch(now: Long) {
        if (!running || now < countedUntil) return
        accumulate(now)
        lastTouch = now
        countedUntil = now
    }

    /** L'écran de la séance est caché (app en arrière-plan, séance quittée). */
    fun pause(now: Long) {
        if (!running) return
        accumulate(now)
        running = false
    }

    /** Le temps compté depuis l'appel précédent (en millisecondes), remis à zéro. */
    fun take(now: Long): Long {
        accumulate(now)
        val taken = pending
        pending = 0
        return taken
    }

    private fun accumulate(now: Long) {
        if (!running) return
        val limit = minOf(now, lastTouch + idleCapMillis)
        if (limit > countedUntil) {
            pending += limit - countedUntil
            countedUntil = limit
        }
    }

    companion object {
        /** Cinq minutes sans geste : assez pour lire un long rappel ou écouter un dialogue en entier. */
        const val IDLE_CAP_MILLIS = 5 * 60_000L
    }
}
