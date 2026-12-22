package io.github.leroyjg.arabe.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class StudyTimeTest {
    private val minute = 60_000L

    @Test
    fun `le temps compte entre l'ouverture et la fermeture de la séance`() {
        val clock = StudyClock()
        clock.resume(0)
        clock.touch(1 * minute)
        clock.touch(2 * minute)
        clock.pause(3 * minute)
        assertEquals(3 * minute, clock.take(3 * minute))
        assertEquals(0, clock.take(10 * minute))
    }

    @Test
    fun `sans geste le temps s'arrête de compter au bout de cinq minutes`() {
        val clock = StudyClock()
        clock.resume(0)
        clock.touch(1 * minute)
        // Téléphone posé sur la leçon pendant une heure.
        assertEquals(6 * minute, clock.take(61 * minute))
        // Un nouveau geste relance le compteur, sans rattraper l'heure perdue.
        clock.touch(62 * minute)
        clock.pause(64 * minute)
        assertEquals(2 * minute, clock.take(70 * minute))
    }

    @Test
    fun `le temps en arrière-plan ne compte pas`() {
        val clock = StudyClock()
        clock.resume(0)
        clock.pause(2 * minute)
        clock.resume(30 * minute)
        clock.pause(31 * minute)
        assertEquals(3 * minute, clock.take(40 * minute))
    }

    @Test
    fun `des relevés réguliers ne comptent rien deux fois`() {
        val clock = StudyClock()
        clock.resume(0)
        var total = 0L
        for (t in 1..4) total += clock.take(t * minute)
        clock.touch(4 * minute)
        total += clock.take(5 * minute)
        clock.pause(5 * minute)
        total += clock.take(5 * minute)
        assertEquals(5 * minute, total)
    }

    @Test
    fun `un instant qui recule est ignoré`() {
        val clock = StudyClock()
        clock.resume(10 * minute)
        clock.touch(5 * minute)
        assertEquals(2 * minute, clock.take(12 * minute))
        clock.pause(8 * minute)
        assertEquals(0, clock.take(8 * minute))
    }

    @Test
    fun `rien ne compte avant l'ouverture de la séance`() {
        val clock = StudyClock()
        clock.touch(1 * minute)
        assertEquals(0, clock.take(5 * minute))
    }

    @Test
    fun `les totaux additionnent les jours par sorte, aujourd'hui et cette semaine`() {
        val days = listOf(
            StudyDay(100, lessonsMillis = 10 * minute, vocabularyMillis = 5 * minute),
            StudyDay(104, grammarMillis = 3 * minute),
            StudyDay(106, lessonsMillis = 2 * minute, grammarMillis = 1 * minute),
            // Jour « dans le futur » (horloge remise à l'heure) : dans le total seulement.
            StudyDay(110, vocabularyMillis = 4 * minute, conjugationMillis = 2 * minute),
        )
        val totals = StudyTotals(days, today = 106, weekStart = 103)
        assertEquals(27 * minute, totals.totalMillis)
        assertEquals(2 * minute, totals.millis(StudyKind.CONJUGATION))
        assertEquals(12 * minute, totals.millis(StudyKind.LESSONS))
        assertEquals(9 * minute, totals.millis(StudyKind.VOCABULARY))
        assertEquals(4 * minute, totals.millis(StudyKind.GRAMMAR))
        assertEquals(3 * minute, totals.todayMillis)
        assertEquals(6 * minute, totals.weekMillis)
    }
}
