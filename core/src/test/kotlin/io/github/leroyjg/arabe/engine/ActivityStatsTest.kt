package io.github.leroyjg.arabe.engine

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActivityStatsTest {
    private val today = LocalDate.of(2026, 12, 10) // un jeudi

    private fun stats(vararg days: Pair<String, Int>) = ActivityStats(days.map { DayEntry(it.first, it.second) }, today)

    @Test
    fun `sans historique, aucune série`() {
        val s = stats()
        assertEquals(0, s.currentStreak)
        assertEquals(0, s.bestStreak)
        assertEquals(0, s.todayXp)
    }

    @Test
    fun `la série compte les jours d'affilée jusqu'à aujourd'hui`() {
        val s = stats("2026-12-08" to 30, "2026-12-09" to 10, "2026-12-10" to 50)
        assertEquals(3, s.currentStreak)
        assertEquals(50, s.todayXp)
    }

    @Test
    fun `la série n'est pas rompue tant que la journée n'est pas finie`() {
        val s = stats("2026-12-08" to 30, "2026-12-09" to 10)
        assertEquals(2, s.currentStreak)
    }

    @Test
    fun `un jour manqué rompt la série`() {
        val s = stats("2026-12-06" to 30, "2026-12-07" to 30, "2026-12-09" to 10, "2026-12-10" to 10)
        assertEquals(2, s.currentStreak)
        assertEquals(2, s.bestStreak)
    }

    @Test
    fun `deux jours sans activité remettent la série à zéro`() {
        val s = stats("2026-12-07" to 30, "2026-12-08" to 30)
        assertEquals(0, s.currentStreak)
        assertEquals(2, s.bestStreak)
    }

    @Test
    fun `la meilleure série garde la plus longue de l'historique`() {
        val s = stats(
            "2026-11-01" to 10, "2026-11-02" to 10, "2026-11-03" to 10, "2026-11-04" to 10,
            "2026-12-09" to 10, "2026-12-10" to 10,
        )
        assertEquals(4, s.bestStreak)
        assertEquals(2, s.currentStreak)
    }

    @Test
    fun `plusieurs activités le même jour s'additionnent`() {
        val s = stats("2026-12-10" to 40, "2026-12-10" to 70)
        assertEquals(110, s.todayXp)
        assertEquals(2, s.days.getValue(today).sessions)
        assertEquals(1, s.currentStreak)
    }

    @Test
    fun `une date à venir compte comme aujourd'hui et une date illisible est ignorée`() {
        val s = stats("2026-12-11" to 20, "n'importe quoi" to 99, "2026-12-09" to 5)
        assertEquals(20, s.todayXp)
        assertEquals(2, s.currentStreak)
        assertEquals(25, s.totalXp)
    }

    @Test
    fun `une XP négative ne fait pas reculer la journée`() {
        assertEquals(10, stats("2026-12-10" to 10, "2026-12-10" to -5).todayXp)
    }

    @Test
    fun `l'objectif du jour est une fraction bornée`() {
        val s = stats("2026-12-10" to 50)
        assertEquals(0.5f, s.goalFraction(100))
        assertEquals(1f, s.goalFraction(20))
        assertEquals(1f, s.goalFraction(0))
    }

    @Test
    fun `le calendrier va du lundi au dimanche et finit par la semaine d'aujourd'hui`() {
        val weeks = stats().calendar(5)
        assertEquals(5, weeks.size)
        assertTrue(weeks.all { it.size == 7 && it.first().dayOfWeek == DayOfWeek.MONDAY })
        assertTrue(today in weeks.last())
        assertEquals(weeks.first().first().plusDays(34), weeks.last().last())
    }

    @Test
    fun `les objectifs proposés contiennent l'objectif par défaut`() {
        assertTrue(ActivityStats.DEFAULT_GOAL in ActivityStats.GOALS)
    }
}
