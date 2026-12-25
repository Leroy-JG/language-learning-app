package io.github.leroyjg.arabe.engine

/** Une journée vue par la régularité : ce qui y a été terminé, et le temps passé. */
class RegularityDay(
    /** Le jour, compté depuis le 1er janvier 1970. */
    val epochDay: Long,
    /** Au moins une leçon ou un défi terminé. */
    val lessonDone: Boolean,
    /** Au moins une révision terminée. */
    val reviewDone: Boolean,
    /** Le temps compté ce jour-là ; null s'il n'y en a pas (le temps n'est compté que depuis décembre 2026). */
    val study: StudyDay?,
) {
    /** Le jour compte, avec la même règle que les séries : une leçon, un défi ou une révision est terminé. */
    val counts: Boolean get() = lessonDone || reviewDone

    val lessonMillis: Long get() = study?.lessonsMillis ?: 0
    val reviewMillis: Long get() = study?.millis(StudyKind.REVIEWS) ?: 0
    val totalMillis: Long get() = study?.totalMillis ?: 0
    val minutes: StudyMinutes get() = StudyMinutes(totalMillis, reviewMillis)

    /** Des leçons à montrer : terminées, ou commencées depuis une minute au moins. */
    val hasLessons: Boolean get() = lessonDone || lessonMillis >= MINUTE_MILLIS
    val hasReviews: Boolean get() = reviewDone || reviewMillis >= MINUTE_MILLIS

    /** Rien à montrer ce jour-là. */
    val isEmpty: Boolean get() = !hasLessons && !hasReviews
}

/** Un mois de régularité, en semaines entières : elles contiennent aussi les jours voisins des mois d'à côté. */
class RegularityMonth(
    val month: CivilMonth,
    /** Du lundi au dimanche ; une semaine à cheval sur deux mois est dans les deux. */
    val weeks: List<List<RegularityDay>>,
    /**
     * Jours du mois déjà passés (le premier mois, depuis le premier jour d'étude). Aujourd'hui n'y entre qu'une fois étudié : comme pour les
     * séries, une journée n'est pas manquée avant d'être finie.
     */
    val elapsedDays: Int,
) {
    private val days = weeks.flatten().filter { it in this }

    /** Jours du mois qui comptent (voir [RegularityDay.counts]). */
    val activeDays: Int = days.count { it.counts }

    /** Le temps de la plus longue journée du mois : la hauteur d'un trait plein. */
    val longestMillis: Long = days.maxOf { it.totalMillis }

    val minutes: StudyMinutes = StudyMinutes(days.sumOf { it.totalMillis }, days.sumOf { it.reviewMillis })

    operator fun contains(day: RegularityDay): Boolean = day.epochDay in month.firstDay..month.lastDay

    fun millis(kind: StudyKind): Long = days.sumOf { it.study?.millis(kind) ?: 0 }
}

/**
 * Toute la régularité, pour l'écran « Ma régularité » (docs/regularite.md) : les jours où une leçon ([lessonDays]) ou une révision
 * ([reviewDays]) a été terminée, et le temps d'étude de chaque jour ([study]). Les jours sont comptés depuis le 1er janvier 1970 ;
 * ceux qui suivent [today] (horloge remise à l'heure) ne sont pas montrés.
 */
class Regularity(
    private val lessonDays: Set<Long>,
    private val reviewDays: Set<Long>,
    study: List<StudyDay>,
    val today: Long,
) {
    private val studyDays = study.filter { it.epochDay <= today && it.totalMillis > 0 }.associateBy { it.epochDay }

    /** Tous les jours qui comptent, leçons et révisions ensemble. */
    val activeDays: Int = (lessonDays + reviewDays).count { it <= today }

    /** La journée la plus longue ; null tant qu'aucune n'atteint une minute. */
    val longestDay: RegularityDay? = studyDays.values.maxByOrNull { it.totalMillis }?.takeIf { it.totalMillis >= MINUTE_MILLIS }?.let { day(it.epochDay) }

    /** Le premier jour d'étude ; aujourd'hui s'il n'y en a pas encore. */
    private val firstDay: Long = (lessonDays + reviewDays + studyDays.keys).minOrNull()?.coerceAtMost(today) ?: today

    val firstMonth: CivilMonth = CivilMonth.of(firstDay)
    val lastMonth: CivilMonth = CivilMonth.of(today)

    fun day(epochDay: Long): RegularityDay {
        if (epochDay > today) return RegularityDay(epochDay, lessonDone = false, reviewDone = false, study = null)
        return RegularityDay(epochDay, epochDay in lessonDays, epochDay in reviewDays, studyDays[epochDay])
    }

    fun month(month: CivilMonth): RegularityMonth {
        val monday = CivilDate.mondayOf(month.firstDay)
        val weeks = (monday..month.lastDay step 7).map { first -> (first..first + 6).map { day(it) } }
        val lastPassed = if (day(today).counts) today else today - 1
        val elapsed = minOf(month.lastDay, lastPassed) - maxOf(month.firstDay, firstDay) + 1
        return RegularityMonth(month, weeks, elapsed.toInt().coerceAtLeast(0))
    }
}
