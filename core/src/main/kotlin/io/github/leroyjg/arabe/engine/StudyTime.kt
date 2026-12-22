package io.github.leroyjg.arabe.engine

/** Ce que compte le temps d'étude : les leçons (et les défis), la révision du vocabulaire, celle de la grammaire, la conjugaison. */
enum class StudyKind { LESSONS, VOCABULARY, GRAMMAR, CONJUGATION }

/** Temps d'étude d'une journée, en millisecondes ; [epochDay] : jours depuis le 1er janvier 1970 (date locale). */
data class StudyDay(
    val epochDay: Long,
    val lessonsMillis: Long = 0,
    val vocabularyMillis: Long = 0,
    val grammarMillis: Long = 0,
    val conjugationMillis: Long = 0,
) {
    val totalMillis: Long get() = lessonsMillis + vocabularyMillis + grammarMillis + conjugationMillis

    fun millis(kind: StudyKind): Long = when (kind) {
        StudyKind.LESSONS -> lessonsMillis
        StudyKind.VOCABULARY -> vocabularyMillis
        StudyKind.GRAMMAR -> grammarMillis
        StudyKind.CONJUGATION -> conjugationMillis
    }

    fun plus(kind: StudyKind, millis: Long): StudyDay = when (kind) {
        StudyKind.LESSONS -> copy(lessonsMillis = lessonsMillis + millis)
        StudyKind.VOCABULARY -> copy(vocabularyMillis = vocabularyMillis + millis)
        StudyKind.GRAMMAR -> copy(grammarMillis = grammarMillis + millis)
        StudyKind.CONJUGATION -> copy(conjugationMillis = conjugationMillis + millis)
    }
}

/**
 * Totaux du temps d'étude : en tout, par sorte, aujourd'hui ([today]) et depuis le début de la semaine
 * ([weekStart], le lundi). Les jours sont des numéros de jour ([StudyDay.epochDay]) : un jour postérieur à
 * aujourd'hui (horloge remise à l'heure) compte dans le total mais pas dans la semaine.
 */
class StudyTotals(days: List<StudyDay>, today: Long, weekStart: Long) {
    val totalMillis: Long = days.sumOf { it.totalMillis }
    val todayMillis: Long = days.filter { it.epochDay == today }.sumOf { it.totalMillis }
    val weekMillis: Long = days.filter { it.epochDay in weekStart..today }.sumOf { it.totalMillis }
    private val byKind: Map<StudyKind, Long> = StudyKind.entries.associateWith { kind -> days.sumOf { it.millis(kind) } }

    fun millis(kind: StudyKind): Long = byKind.getValue(kind)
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
