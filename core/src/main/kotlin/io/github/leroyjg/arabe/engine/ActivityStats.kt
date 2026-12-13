package io.github.leroyjg.arabe.engine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters

/** Une séance terminée, réduite à ce que compte la régularité : le jour. */
data class DayEntry(
    /** Date locale du téléphone au moment où la séance s'est terminée (« 2026-12-10 »). */
    val localDate: String,
)

/** Bilan d'une journée : le nombre de séances terminées. */
data class DayTotal(val date: LocalDate, val sessions: Int)

/**
 * Statistiques de régularité (série de jours, jours d'étude, calendrier), calculées à partir de l'historique daté
 * (une ligne par séance terminée). L'app en tient deux : une pour les leçons, une pour les révisions.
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
            byDay[date] = DayTotal(date, (byDay[date]?.sessions ?: 0) + 1)
        }
        days = byDay
    }

    val activeToday: Boolean get() = today in days
    val activeDays: Int get() = days.size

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
        private fun parse(text: String): LocalDate? = try {
            LocalDate.parse(text)
        } catch (_: DateTimeParseException) {
            null
        }
    }
}
