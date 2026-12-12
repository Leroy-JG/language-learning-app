package io.github.leroyjg.arabe.data

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackupReminderTest {
    private val start = Settings(backupReminderStart = 100)

    @Test
    fun `pas de rappel avant quatorze jours`() {
        assertFalse(BackupReminder.isDue(start, today = 113, hasProgress = true))
        assertTrue(BackupReminder.isDue(start, today = 114, hasProgress = true))
    }

    @Test
    fun `une sauvegarde ou un rappel recent repousse le rappel`() {
        assertFalse(BackupReminder.isDue(start.copy(lastBackupDay = 110), today = 120, hasProgress = true))
        assertFalse(BackupReminder.isDue(start.copy(backupReminderShown = 115), today = 120, hasProgress = true))
        assertTrue(BackupReminder.isDue(start.copy(backupReminderShown = 115), today = 129, hasProgress = true))
    }

    @Test
    fun `jamais avec la sauvegarde automatique, apres ne plus afficher ou sans progression`() {
        assertFalse(BackupReminder.isDue(start.copy(autoBackupFolder = "dossier"), today = 200, hasProgress = true))
        assertFalse(BackupReminder.isDue(start.copy(backupReminderOff = true), today = 200, hasProgress = true))
        assertFalse(BackupReminder.isDue(start, today = 200, hasProgress = false))
        assertFalse(BackupReminder.isDue(Settings(), today = 200, hasProgress = true))
    }
}
