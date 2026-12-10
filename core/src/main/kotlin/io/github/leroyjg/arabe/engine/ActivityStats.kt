package io.github.leroyjg.arabe.engine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters

/** Une activité (leçon ou révision) terminée, réduite à ce que comptent les statistiques. */
data class DayEntry(
    /** Date locale du téléphone au moment où l'activité s'est terminée (« 2026-12-10 »). */
    val localDate: String,
    val xp: Int,
)

/** Bilan d'une journée : l'XP gagnée et le nombre d'activités terminées. */
data class DayTotal(val date: LocalDate, val xp: Int, val sessions: Int)

/**
 * Statistiques de régularité, calculées à partir de l'historique daté (une ligne par activité terminée).
 *
 * La date de chaque ligne est la **date locale** enregistrée au moment de l'activité : un voyage ou un
 * changement d'heure ne déplace donc pas les jours déjà comptés. Une date postérieure à [today] (horloge
 * avancée puis remise à l'heure, voyage vers l'ouest) est comptée comme aujourd'hui, pour ne jamais casser la
 * série ; une date illisible est ignorée.
 *
 * La série en cours ne se rompt pas avant la fin de la journée : si rien n'a encore été fait aujourd'hui,
 * elle compte les jours jusqu'à hier.
 */
class ActivityStats(entries: List<DayEntry>, val today: LocalDate) {
    /** Les jours où au moins une activité a été terminée. */
    val days: Map<LocalDate, DayTotal>

    init {
        val byDay = HashMap<LocalDate, DayTotal>()
        for (e in entries) {
            val parsed = parse(e.localDate) ?: continue
            val date = if (parsed.isAfter(today)) today else parsed
            val old = byDay[date]
            byDay[date] = DayTotal(date, (old?.xp ?: 0) + e.xp.coerceAtLeast(0), (old?.sessions ?: 0) + 1)
        }
        days = byDay
    }

    val todayXp: Int get() = xpOn(today)
    val activeToday: Boolean get() = today in days
    val totalXp: Int get() = days.values.sumOf { it.xp }
    val activeDays: Int get() = days.size

    fun xpOn(date: LocalDate): Int = days[date]?.xp ?: 0

    /** Jours d'affilée jusqu'à aujourd'hui (ou jusqu'à hier, si rien n'a encore été fait aujourd'hui). */
    val currentStreak: Int
        get() {
            var day = if (activeToday) today else today.minusDays(1)
            var count = 0
            while (day in days) {
                count++
                day = day.minusDays(1)
            }
            return count
        }

    /** La plus longue série de jours d'affilée de tout l'historique. */
    val bestStreak: Int
        get() {
            var best = 0
            for (date in days.keys) {
                if (date.minusDays(1) in days) continue // pas le début d'une série
                var length = 0
                var day = date
                while (day in days) {
                    length++
                    day = day.plusDays(1)
                }
                best = maxOf(best, length)
            }
            return best
        }

    /** Part de l'objectif du jour atteinte, de 0 à 1. */
    fun goalFraction(goalXp: Int): Float =
        if (goalXp <= 0) 1f else (todayXp.toFloat() / goalXp).coerceIn(0f, 1f)

    /**
     * Les [weeks] dernières semaines, chacune du lundi au dimanche ; la dernière contient [today]
     * (ses jours à venir sont inclus, pour garder une grille régulière).
     */
    fun calendar(weeks: Int): List<List<LocalDate>> {
        require(weeks > 0)
        val lastMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val firstMonday = lastMonday.minusWeeks((weeks - 1).toLong())
        return (0 until weeks).map { w ->
            val monday = firstMonday.plusWeeks(w.toLong())
            (0 until 7).map { d -> monday.plusDays(d.toLong()) }
        }
    }

    companion object {
        /** Objectifs du jour proposés (XP) : une leçon rapporte environ 50 à 100 XP. */
        val GOALS = listOf(50, 100, 200, 300)
        const val DEFAULT_GOAL = 100

        private fun parse(text: String): LocalDate? = try {
            LocalDate.parse(text)
        } catch (_: DateTimeParseException) {
            null
        }
    }
}
