package io.github.leroyjg.arabe.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarTest {
    @Test
    fun `dates civiles et jours de la semaine`() {
        assertEquals(CivilDate(1970, 1, 1), CivilDate.of(0))
        assertEquals(4, CivilDate.dayOfWeek(0))
        assertEquals(CivilDate(2024, 2, 29), CivilDate.of(19_782))
        assertEquals(CivilDate(2025, 12, 15), CivilDate.of(20_437))
        assertEquals(1, CivilDate.dayOfWeek(20_437))
        assertEquals(CivilDate(1969, 12, 31), CivilDate.of(-1))
    }

    @Test
    fun `chaque date redonne son jour, années bissextiles comprises`() {
        for (day in -40_000L..60_000L) assertEquals(day, CivilDate.of(day).toEpochDay())
    }

    @Test
    fun `le lundi d'une semaine est le même pour ses sept jours`() {
        val monday = CivilDate(2026, 12, 21).toEpochDay()
        for (day in monday..monday + 6) assertEquals(monday, CivilDate.mondayOf(day))
        assertEquals(monday + 7, CivilDate.mondayOf(monday + 7))
    }

    @Test
    fun `les mois s'enchaînent d'une année à l'autre, avec leur nombre de jours`() {
        val december = CivilMonth(2026, 12)
        assertEquals(CivilMonth(2027, 1), december.next())
        assertEquals(december, CivilMonth(2027, 1).previous())
        assertEquals(31, december.lastDay - december.firstDay + 1)
        assertEquals(29, CivilMonth(2028, 2).run { lastDay - firstDay + 1 })
        assertEquals(28, CivilMonth(2027, 2).run { lastDay - firstDay + 1 })
        assertEquals(december, CivilMonth.of(CivilDate(2026, 12, 31).toEpochDay()))
        assertTrue(CivilMonth(2026, 12) < CivilMonth(2027, 1))
    }
}
