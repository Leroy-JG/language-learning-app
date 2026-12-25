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
    fun `les totaux additionnent les jours, aujourd'hui, cette semaine et ce mois`() {
        val today = CivilDate(2026, 12, 10).toEpochDay() // un jeudi
        val days = listOf(
            StudyDay(CivilDate(2026, 11, 30).toEpochDay(), lessonsMillis = 10 * minute),
            StudyDay(CivilDate(2026, 12, 1).toEpochDay(), vocabularyMillis = 5 * minute),
            StudyDay(CivilDate(2026, 12, 7).toEpochDay(), grammarMillis = 3 * minute),
            StudyDay(today, lessonsMillis = 2 * minute, grammarMillis = 1 * minute),
            // Jour « dans le futur » (horloge remise à l'heure) : dans le total seulement.
            StudyDay(today + 1, vocabularyMillis = 4 * minute, conjugationMillis = 2 * minute),
        )
        val all = StudyTotals(days, today)
        assertEquals(27 * minute, all.totalMillis)
        assertEquals(3 * minute, all.todayMillis)
        assertEquals(6 * minute, all.weekMillis)
        assertEquals(11 * minute, all.monthMillis)

        val reviews = StudyTotals(days, today, StudyKind.REVIEWS)
        assertEquals(15 * minute, reviews.totalMillis)
        assertEquals(1 * minute, reviews.todayMillis)
        assertEquals(4 * minute, reviews.weekMillis)
        assertEquals(9 * minute, reviews.monthMillis)
    }

    @Test
    fun `les minutes affichées s'additionnent juste`() {
        val second = 1_000L
        // 10 min 40 s de leçons et 5 min 30 s de révision : 16 minutes en tout, et non 10 + 5.
        val minutes = StudyMinutes(totalMillis = 16 * minute + 10 * second, reviewMillis = 5 * minute + 30 * second)
        assertEquals(listOf(16, 11, 5), listOf(minutes.total, minutes.lessons, minutes.reviews))
        assertEquals(0, StudyMinutes(7 * minute + 50 * second, 7 * minute + 50 * second).lessons)
        assertEquals(listOf(11, 5), splitMinutes(16, listOf(10 * minute + 40 * second, 5 * minute + 30 * second)))
        // Rien à répartir, et une part vide reste vide.
        assertEquals(listOf(3, 0, 2), splitMinutes(5, listOf(3 * minute, 0, 2 * minute + 59 * second)))
        assertEquals(listOf(1, 1, 0), splitMinutes(2, listOf(50 * second, 45 * second, 30 * second)))
        assertEquals(emptyList(), splitMinutes(4, emptyList()))
    }
}
