package io.github.leroyjg.arabe.data

/**
 * Rappel de sauvegarde, discret : au plus une fois tous les [EVERY_DAYS] jours, compté depuis le premier lancement de
 * l'app, la dernière sauvegarde ou le dernier rappel (le plus récent des trois). Jamais si la sauvegarde automatique
 * est active, si l'utilisateur a coché « Ne plus afficher », ou s'il n'a encore rien fait (rien à sauvegarder).
 */
object BackupReminder {
    const val EVERY_DAYS = 14

    fun isDue(s: Settings, today: Long, hasProgress: Boolean): Boolean {
        if (s.backupReminderOff || s.autoBackupFolder != null || !hasProgress) return false
        if (s.backupReminderStart == Settings.NEVER) return false
        val since = maxOf(s.backupReminderStart, s.lastBackupDay, s.backupReminderShown)
        return today - since >= EVERY_DAYS
    }
}
