package io.github.leroyjg.arabe.reminder

import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyReminderTest {
    @Test
    fun `avant l'heure choisie le rappel sonne le jour même`() {
        val now = LocalDateTime.of(2026, 12, 10, 8, 30)
        assertEquals(LocalDateTime.of(2026, 12, 10, 19, 0), DailyReminder.nextTrigger(now, 19))
    }

    @Test
    fun `après l'heure choisie le rappel sonne le lendemain`() {
        val now = LocalDateTime.of(2026, 12, 10, 19, 0, 1)
        assertEquals(LocalDateTime.of(2026, 12, 11, 19, 0), DailyReminder.nextTrigger(now, 19))
    }

    @Test
    fun `à l'heure pile le rappel passe au lendemain`() {
        val now = LocalDateTime.of(2026, 12, 31, 20, 0)
        assertEquals(LocalDateTime.of(2027, 1, 1, 20, 0), DailyReminder.nextTrigger(now, 20))
    }

    @Test
    fun `l'heure se règle à la minute près`() {
        val now = LocalDateTime.of(2026, 12, 10, 18, 40)
        assertEquals(LocalDateTime.of(2026, 12, 10, 18, 45), DailyReminder.nextTrigger(now, 18, 45))
        assertEquals(LocalDateTime.of(2026, 12, 11, 18, 30), DailyReminder.nextTrigger(now, 18, 30))
    }
}
