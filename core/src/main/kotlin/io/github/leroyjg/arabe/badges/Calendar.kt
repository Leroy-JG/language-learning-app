package io.github.leroyjg.arabe.badges

/**
 * Date civile tirée d'un jour (nombre de jours depuis le 1er janvier 1970), sans dépendre de `java.time`
 * (algorithme de H. Hinnant, « days from civil »).
 */
data class CivilDate(val year: Int, val month: Int, val day: Int) {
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
    }
}
