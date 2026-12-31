package io.github.leroyjg.arabe.engine

/**
 * Date civile tirée d'un jour (nombre de jours depuis le 1er janvier 1970), sans dépendre de `java.time`
 * (algorithme de H. Hinnant, « days from civil »).
 */
data class CivilDate(val year: Int, val month: Int, val day: Int) {
    /** Le nombre de jours depuis le 1er janvier 1970 : l'inverse de [of]. */
    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1L else year.toLong()
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (if (month > 2) month - 3 else month + 9) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    companion object {
        fun of(epochDay: Long): CivilDate {
            val z = epochDay + 719468
            val era = (if (z >= 0) z else z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = if (mp < 10) mp + 3 else mp - 9
            val y = yoe + era * 400 + if (m <= 2) 1 else 0
            return CivilDate(y.toInt(), m.toInt(), d.toInt())
        }

        /** Jour de la semaine : 1 lundi … 7 dimanche (le 1er janvier 1970 était un jeudi). */
        fun dayOfWeek(epochDay: Long): Int = (((epochDay + 3) % 7 + 7) % 7 + 1).toInt()

        /** Le lundi de la semaine de ce jour. */
        fun mondayOf(epochDay: Long): Long = epochDay - (dayOfWeek(epochDay) - 1)
    }
}

/** Un mois du calendrier : [month] va de 1 (janvier) à 12 (décembre). */
data class CivilMonth(val year: Int, val month: Int) : Comparable<CivilMonth> {
    val firstDay: Long get() = CivilDate(year, month, 1).toEpochDay()
    val lastDay: Long get() = next().firstDay - 1

    fun next(): CivilMonth = if (month == 12) CivilMonth(year + 1, 1) else CivilMonth(year, month + 1)

    fun previous(): CivilMonth = if (month == 1) CivilMonth(year - 1, 12) else CivilMonth(year, month - 1)

    override fun compareTo(other: CivilMonth): Int = compareValuesBy(this, other, { it.year }, { it.month })

    companion object {
        /** Le mois de ce jour (nombre de jours depuis le 1er janvier 1970). */
        fun of(epochDay: Long): CivilMonth = CivilDate.of(epochDay).let { CivilMonth(it.year, it.month) }
    }
}

/**
 * La journée de l'élève : de 3 h du matin à 3 h du matin (demande de l'utilisateur, 31 décembre). Qui étudie à minuit et demi finit sa
 * journée, il n'en commence pas une autre. La même pour tout : les cartes à revoir, les séries, le temps d'étude, les badges, la fenêtre du jour.
 */
object LearnerDay {
    /** L'heure où une nouvelle journée commence. */
    const val START_HOUR = 3

    /** La journée à laquelle appartient le jour civil [civilDay] à [hour] heures (0 à 23). */
    fun of(civilDay: Long, hour: Int): Long = if (hour < START_HOUR) civilDay - 1 else civilDay

    /** Les minutes écoulées depuis le début de la journée, à [minute] minutes après minuit. */
    fun minutesSinceStart(minute: Int): Int = (minute - START_HOUR * 60 + MINUTES) % MINUTES

    private const val MINUTES = 24 * 60
}
