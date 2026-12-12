package io.github.leroyjg.arabe.data

import android.content.Context
import io.github.leroyjg.arabe.content.InstructionSetting
import io.github.leroyjg.arabe.engine.ActivityStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Réglages de l'app (écran Paramètres). */
data class Settings(
    val showHarakat: Boolean = true,
    val showTranslit: Boolean = true,
    val arabicScale: Float = 1f,
    val autoPlay: Boolean = true,
    val speechRate: Float = 1f,
    val soundEffects: Boolean = true,
    val haptics: Boolean = true,
    val typingInReview: Boolean = true,
    val reviewSize: Int = 12,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    /** Langue des consignes par défaut des exercices (voir docs/plan-immersion-arabe-t3.md). */
    val instructionSetting: InstructionSetting = InstructionSetting.AUTO,
    /** Tome choisi à la main dans l'onglet « Apprendre » (null : celui de la prochaine leçon). */
    val chosenLevel: String? = null,
    /** Objectif du jour, en XP (voir [ActivityStats.GOALS]). */
    val dailyGoal: Int = ActivityStats.DEFAULT_GOAL,
    /** Rappel quotidien (notification locale, sans Internet). */
    val reminderEnabled: Boolean = false,
    /** Heure du rappel quotidien (0 à 23). */
    val reminderHour: Int = 19,
    /** Le message d'accueil (savoir lire l'arabe, le cœur de l'app) a été lu : il ne s'affiche qu'une fois. */
    val welcomeSeen: Boolean = false,
    /** Dossier de la sauvegarde automatique (adresse donnée par Android, autorisation gardée) ; null : désactivée. */
    val autoBackupFolder: String? = null,
    /** Fréquence de la sauvegarde automatique, en jours (voir [AUTO_BACKUP_DAYS]). */
    val autoBackupEvery: Int = 1,
    /** Jour (époque) de la dernière sauvegarde automatique réussie, [NEVER] sinon. */
    val lastAutoBackupDay: Long = NEVER,
    /** La dernière tentative de sauvegarde automatique a échoué (dossier supprimé, plus d'autorisation…). */
    val autoBackupFailed: Boolean = false,
    /** Jour de la dernière sauvegarde réussie, manuelle ou automatique ([NEVER] si aucune). */
    val lastBackupDay: Long = NEVER,
    /** Jour à partir duquel on compte pour le rappel de sauvegarde (le premier lancement de cette version). */
    val backupReminderStart: Long = NEVER,
    /** Jour où le rappel de sauvegarde a été montré pour la dernière fois. */
    val backupReminderShown: Long = NEVER,
    /** L'utilisateur a coché « Ne plus afficher » sur le rappel de sauvegarde. */
    val backupReminderOff: Boolean = false,
) {
    companion object {
        val REMINDER_HOURS = listOf(8, 12, 18, 19, 20, 21)
        val ARABIC_SCALES = listOf(0.85f, 1f, 1.15f, 1.3f)
        val SPEECH_RATES = listOf(0.75f, 1f, 1.25f)
        val REVIEW_SIZES = listOf(8, 12, 20)
        val AUTO_BACKUP_DAYS = listOf(1, 7)
        const val NEVER = -1L
    }
}

/** Réglages enregistrés sur le téléphone ; chaque changement est appliqué tout de suite. */
class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("reglages", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<Settings> = _state.asStateFlow()

    val current: Settings get() = _state.value

    /** Appelé aussi depuis la sauvegarde automatique (en arrière-plan) : un seul changement à la fois. */
    @Synchronized
    fun update(transform: (Settings) -> Settings) {
        val next = transform(_state.value)
        _state.value = next
        write(next)
    }

    private fun read(): Settings {
        val d = Settings()
        return Settings(
            showHarakat = prefs.getBoolean(HARAKAT, d.showHarakat),
            showTranslit = prefs.getBoolean(TRANSLIT, d.showTranslit),
            arabicScale = prefs.getFloat(ARABIC_SCALE, d.arabicScale).takeIf { it in Settings.ARABIC_SCALES } ?: d.arabicScale,
            autoPlay = prefs.getBoolean(AUTO_PLAY, d.autoPlay),
            speechRate = prefs.getFloat(SPEECH_RATE, d.speechRate).takeIf { it in Settings.SPEECH_RATES } ?: d.speechRate,
            soundEffects = prefs.getBoolean(SOUND_EFFECTS, d.soundEffects),
            haptics = prefs.getBoolean(HAPTICS, d.haptics),
            typingInReview = prefs.getBoolean(TYPING_IN_REVIEW, d.typingInReview),
            reviewSize = prefs.getInt(REVIEW_SIZE, d.reviewSize).takeIf { it in Settings.REVIEW_SIZES } ?: d.reviewSize,
            theme = ThemeMode.entries.firstOrNull { it.name == prefs.getString(THEME, null) } ?: d.theme,
            instructionSetting = InstructionSetting.entries.firstOrNull { it.name == prefs.getString(INSTRUCTIONS, null) }
                ?: d.instructionSetting,
            chosenLevel = prefs.getString(LEVEL, null),
            dailyGoal = prefs.getInt(DAILY_GOAL, d.dailyGoal).takeIf { it in ActivityStats.GOALS } ?: d.dailyGoal,
            reminderEnabled = prefs.getBoolean(REMINDER, d.reminderEnabled),
            reminderHour = prefs.getInt(REMINDER_HOUR, d.reminderHour).takeIf { it in Settings.REMINDER_HOURS } ?: d.reminderHour,
            welcomeSeen = prefs.getBoolean(WELCOME_SEEN, d.welcomeSeen),
            autoBackupFolder = prefs.getString(AUTO_BACKUP_FOLDER, null),
            autoBackupEvery = prefs.getInt(AUTO_BACKUP_EVERY, d.autoBackupEvery).takeIf { it in Settings.AUTO_BACKUP_DAYS } ?: d.autoBackupEvery,
            lastAutoBackupDay = prefs.getLong(LAST_AUTO_BACKUP, d.lastAutoBackupDay),
            autoBackupFailed = prefs.getBoolean(AUTO_BACKUP_FAILED, d.autoBackupFailed),
            lastBackupDay = prefs.getLong(LAST_BACKUP, d.lastBackupDay),
            backupReminderStart = prefs.getLong(REMINDER_START, d.backupReminderStart),
            backupReminderShown = prefs.getLong(REMINDER_SHOWN, d.backupReminderShown),
            backupReminderOff = prefs.getBoolean(REMINDER_OFF, d.backupReminderOff),
        )
    }

    private fun write(s: Settings) {
        prefs.edit()
            .putBoolean(HARAKAT, s.showHarakat)
            .putBoolean(TRANSLIT, s.showTranslit)
            .putFloat(ARABIC_SCALE, s.arabicScale)
            .putBoolean(AUTO_PLAY, s.autoPlay)
            .putFloat(SPEECH_RATE, s.speechRate)
            .putBoolean(SOUND_EFFECTS, s.soundEffects)
            .putBoolean(HAPTICS, s.haptics)
            .putBoolean(TYPING_IN_REVIEW, s.typingInReview)
            .putInt(REVIEW_SIZE, s.reviewSize)
            .putString(THEME, s.theme.name)
            .putString(INSTRUCTIONS, s.instructionSetting.name)
            .putString(LEVEL, s.chosenLevel)
            .putInt(DAILY_GOAL, s.dailyGoal)
            .putBoolean(REMINDER, s.reminderEnabled)
            .putInt(REMINDER_HOUR, s.reminderHour)
            .putBoolean(WELCOME_SEEN, s.welcomeSeen)
            .putString(AUTO_BACKUP_FOLDER, s.autoBackupFolder)
            .putInt(AUTO_BACKUP_EVERY, s.autoBackupEvery)
            .putLong(LAST_AUTO_BACKUP, s.lastAutoBackupDay)
            .putBoolean(AUTO_BACKUP_FAILED, s.autoBackupFailed)
            .putLong(LAST_BACKUP, s.lastBackupDay)
            .putLong(REMINDER_START, s.backupReminderStart)
            .putLong(REMINDER_SHOWN, s.backupReminderShown)
            .putBoolean(REMINDER_OFF, s.backupReminderOff)
            .apply()
    }

    private companion object {
        const val HARAKAT = "harakat"
        const val TRANSLIT = "translitteration"
        const val ARABIC_SCALE = "taille_arabe"
        const val AUTO_PLAY = "lecture_auto"
        const val SPEECH_RATE = "vitesse_voix"
        const val SOUND_EFFECTS = "effets_sonores"
        const val HAPTICS = "vibrations"
        const val TYPING_IN_REVIEW = "ecriture_revisions"
        const val REVIEW_SIZE = "taille_revisions"
        const val THEME = "theme"
        const val INSTRUCTIONS = "consignes"
        const val LEVEL = "tome"
        const val DAILY_GOAL = "objectif_jour"
        const val REMINDER = "rappel"
        const val REMINDER_HOUR = "heure_rappel"
        const val WELCOME_SEEN = "accueil_vu"
        const val AUTO_BACKUP_FOLDER = "sauvegarde_auto_dossier"
        const val AUTO_BACKUP_EVERY = "sauvegarde_auto_jours"
        const val LAST_AUTO_BACKUP = "sauvegarde_auto_derniere"
        const val AUTO_BACKUP_FAILED = "sauvegarde_auto_echec"
        const val LAST_BACKUP = "sauvegarde_derniere"
        const val REMINDER_START = "rappel_sauvegarde_depart"
        const val REMINDER_SHOWN = "rappel_sauvegarde_montre"
        const val REMINDER_OFF = "rappel_sauvegarde_off"
    }
}
