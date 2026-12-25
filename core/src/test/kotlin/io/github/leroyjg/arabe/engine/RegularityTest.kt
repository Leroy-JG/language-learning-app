package io.github.leroyjg.arabe.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegularityTest {
    private val today = december(25) // un vendredi

    private fun december(day: Int) = CivilDate(2026, 12, day).toEpochDay()
    private fun november(day: Int) = CivilDate(2026, 11, day).toEpochDay()
    private fun time(day: Long, lessons: Int = 0, vocabulary: Int = 0) =
        StudyDay(day, lessonsMillis = lessons * MINUTE_MILLIS, vocabularyMillis = vocabulary * MINUTE_MILLIS)

    @Test
    fun `sans historique, le mois en cours est vide`() {
        val regularity = Regularity(emptySet(), emptySet(), emptyList(), today)
        assertEquals(regularity.firstMonth, regularity.lastMonth)
        assertEquals(0, regularity.activeDays)
        assertNull(regularity.longestDay)
        val month = regularity.month(regularity.lastMonth)
        assertEquals(0, month.activeDays)
        assertEquals(0, month.longestMillis)
        assertTrue(month.weeks.flatten().all { it.isEmpty })
    }

    @Test
    fun `un mois est fait de semaines entières, du lundi au dimanche`() {
        val month = Regularity(setOf(november(30)), emptySet(), emptyList(), today).month(CivilMonth(2026, 12))
        assertEquals(5, month.weeks.size)
        assertTrue(month.weeks.all { week -> week.size == 7 && CivilDate.dayOfWeek(week.first().epochDay) == 1 })
        assertEquals(november(30), month.weeks.first().first().epochDay)
        assertEquals(CivilDate(2027, 1, 3).toEpochDay(), month.weeks.last().last().epochDay)
        assertFalse(month.weeks.first().first() in month)
        assertTrue(month.weeks.first()[1] in month)
        // Novembre 2026 commence un dimanche et finit un lundi : six semaines.
        assertEquals(6, Regularity(setOf(november(1)), emptySet(), emptyList(), today).month(CivilMonth(2026, 11)).weeks.size)
    }

    @Test
    fun `les jours comptent comme dans les séries, leçons et révisions ensemble`() {
        val regularity = Regularity(
            lessonDays = setOf(november(28), december(1), december(24)),
            reviewDays = setOf(december(1), december(3), december(25)),
            // Le 10, une leçon commencée mais pas finie : du temps, mais pas un jour compté.
            study = listOf(time(december(10), lessons = 4), time(december(24), lessons = 20)),
            today = today,
        )
        val month = regularity.month(CivilMonth(2026, 12))
        assertEquals(4, month.activeDays)
        assertEquals(25, month.elapsedDays)
        assertEquals(5, regularity.activeDays)
        val unfinished = regularity.day(december(10))
        assertFalse(unfinished.counts)
        assertTrue(unfinished.hasLessons)
        assertFalse(unfinished.isEmpty)
        assertTrue(regularity.day(december(3)).run { counts && hasReviews && !hasLessons })
    }

    @Test
    fun `aujourd'hui n'est pas un jour manqué tant qu'il n'est pas fini`() {
        val december = CivilMonth(2026, 12)
        val waiting = Regularity(setOf(december(1), december(24)), emptySet(), emptyList(), today).month(december)
        assertEquals(24, waiting.elapsedDays)
        val done = Regularity(setOf(december(1), december(24), today), emptySet(), emptyList(), today).month(december)
        assertEquals(25, done.elapsedDays)
        // Le matin du 1er, le mois n'a encore aucun jour passé.
        val firstOfMonth = Regularity(setOf(november(20)), emptySet(), emptyList(), december(1)).month(december)
        assertEquals(0, firstOfMonth.elapsedDays)
    }

    @Test
    fun `quelques secondes dans une leçon ne laissent pas de trace`() {
        val regularity = Regularity(emptySet(), emptySet(), listOf(StudyDay(december(20), lessonsMillis = 40_000)), today)
        assertTrue(regularity.day(december(20)).isEmpty)
        assertNull(regularity.longestDay)
        // Terminée, elle se voit, même si le temps n'a pas été compté.
        assertFalse(Regularity(setOf(december(20)), emptySet(), emptyList(), today).day(december(20)).isEmpty)
    }

    @Test
    fun `le premier mois compte à partir du premier jour d'étude`() {
        val regularity = Regularity(setOf(november(12), november(13)), emptySet(), emptyList(), today)
        val first = regularity.month(CivilMonth(2026, 11))
        assertEquals(CivilMonth(2026, 11), regularity.firstMonth)
        assertEquals(CivilMonth(2026, 12), regularity.lastMonth)
        assertEquals(2, first.activeDays)
        assertEquals(19, first.elapsedDays)
    }

    @Test
    fun `le temps du mois ne prend que ses jours, la semaine ses sept jours`() {
        val regularity = Regularity(
            lessonDays = setOf(november(30), december(2)),
            reviewDays = setOf(december(2)),
            study = listOf(time(november(30), lessons = 30), time(december(2), lessons = 12, vocabulary = 8)),
            today = today,
        )
        val month = regularity.month(CivilMonth(2026, 12))
        assertEquals(12 * MINUTE_MILLIS, month.millis(StudyKind.LESSONS))
        assertEquals(8 * MINUTE_MILLIS, month.millis(StudyKind.VOCABULARY))
        assertEquals(20 * MINUTE_MILLIS, month.longestMillis)
        assertEquals(50 * MINUTE_MILLIS, month.weeks.first().sumOf { it.totalMillis })
        assertEquals(november(30), regularity.longestDay?.epochDay)
        assertEquals(8 * MINUTE_MILLIS, regularity.day(december(2)).reviewMillis)
    }

    @Test
    fun `les jours à venir ne sont pas montrés`() {
        val regularity = Regularity(setOf(december(25), december(26)), emptySet(), listOf(time(december(27), lessons = 90)), today)
        assertTrue(regularity.day(december(26)).isEmpty)
        assertTrue(regularity.day(december(27)).isEmpty)
        assertEquals(1, regularity.activeDays)
        assertNull(regularity.longestDay)
        assertEquals(CivilMonth(2026, 12), regularity.firstMonth)
    }
}
