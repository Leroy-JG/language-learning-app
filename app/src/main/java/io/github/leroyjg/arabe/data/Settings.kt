package io.github.leroyjg.arabe.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Les deux mondes de Loura : les cours, pour qui sait lire l'arabe, et « L'alphabet arabe », pour apprendre les lettres. */
enum class World { COURSES, READING }

/** Réglages de l'app (écran Paramètres). */
data class Settings(
    val showHarakat: Boolean = true,
    val showTranslit: Boolean = true,
    val arabicScale: Float = 1f,
    val autoPlay: Boolean = true,
    val soundEffects: Boolean = true,
    val haptics: Boolean = true,
    val typingInReview: Boolean = true,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    /** Tome choisi à la main dans l'onglet « Apprendre » (null : celui de la prochaine leçon). */
    val chosenLevel: String? = null,
    /** Rappel quotidien des leçons (notification locale, sans Internet). */
    val reminderEnabled: Boolean = false,
    /** Heure du rappel des leçons (0 à 23). */
    val reminderHour: Int = 19,
    /** Minute du rappel des leçons (0 à 59). */
    val reminderMinute: Int = 0,
    /** Rappel quotidien des révisions. */
    val reviewReminderEnabled: Boolean = false,
    val reviewReminderHour: Int = 12,
    val reviewReminderMinute: Int = 0,
    /** Le message d'accueil (savoir lire l'arabe, le cœur de l'app) a été lu : il ne s'affiche qu'une fois. */
    val welcomeSeen: Boolean = false,
    /** Le monde ouvert ; nul tant qu'on n'a pas répondu à la question du premier lancement. */
    val world: World? = null,
    /** « L'alphabet arabe » : la fenêtre qui explique Réviser a été lue. */
    val lettersIntroSeen: Boolean = false,
    /** « L'alphabet arabe » : la fenêtre qui explique « J'avais bon » s'est ouverte, au premier tracé de mémoire du cursus ; elle ne revient jamais. */
    val mineIntroSeen: Boolean = false,
    /** Le jour où l'on a proposé, à l'ouverture, ce qu'il y a à revoir (une fois par journée, dans l'un ou l'autre monde). */
    val greetedDay: Long = NEVER,
) {
    companion object {
        val ARABIC_SCALES = listOf(0.85f, 1f, 1.15f, 1.3f)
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
            soundEffects = prefs.getBoolean(SOUND_EFFECTS, d.soundEffects),
            haptics = prefs.getBoolean(HAPTICS, d.haptics),
            typingInReview = prefs.getBoolean(TYPING_IN_REVIEW, d.typingInReview),
            theme = ThemeMode.entries.firstOrNull { it.name == prefs.getString(THEME, null) } ?: d.theme,
            chosenLevel = prefs.getString(LEVEL, null),
            reminderEnabled = prefs.getBoolean(REMINDER, d.reminderEnabled),
            reminderHour = prefs.getInt(REMINDER_HOUR, d.reminderHour).takeIf { it in 0..23 } ?: d.reminderHour,
            reminderMinute = prefs.getInt(REMINDER_MINUTE, d.reminderMinute).takeIf { it in 0..59 } ?: d.reminderMinute,
            reviewReminderEnabled = prefs.getBoolean(REVIEW_REMINDER, d.reviewReminderEnabled),
            reviewReminderHour = prefs.getInt(REVIEW_REMINDER_HOUR, d.reviewReminderHour).takeIf { it in 0..23 } ?: d.reviewReminderHour,
            reviewReminderMinute = prefs.getInt(REVIEW_REMINDER_MINUTE, d.reviewReminderMinute).takeIf { it in 0..59 } ?: d.reviewReminderMinute,
            welcomeSeen = prefs.getBoolean(WELCOME_SEEN, d.welcomeSeen),
            // Qui utilisait déjà l'app sait lire : on ne lui pose pas la question.
            world = World.entries.firstOrNull { it.name == prefs.getString(WORLD, null) } ?: World.COURSES.takeIf { prefs.getBoolean(WELCOME_SEEN, false) },
            lettersIntroSeen = prefs.getBoolean(LETTERS_INTRO, d.lettersIntroSeen),
            mineIntroSeen = prefs.getBoolean(MINE_INTRO, d.mineIntroSeen),
            greetedDay = prefs.getLong(GREETED_DAY, d.greetedDay),
        )
    }

    private fun write(s: Settings) {
        prefs.edit()
            .putBoolean(HARAKAT, s.showHarakat)
            .putBoolean(TRANSLIT, s.showTranslit)
            .putFloat(ARABIC_SCALE, s.arabicScale)
            .putBoolean(AUTO_PLAY, s.autoPlay)
            .putBoolean(SOUND_EFFECTS, s.soundEffects)
            .putBoolean(HAPTICS, s.haptics)
            .putBoolean(TYPING_IN_REVIEW, s.typingInReview)
            .putString(THEME, s.theme.name)
            .putString(LEVEL, s.chosenLevel)
            .putBoolean(REMINDER, s.reminderEnabled)
            .putInt(REMINDER_HOUR, s.reminderHour)
            .putInt(REMINDER_MINUTE, s.reminderMinute)
            .putBoolean(REVIEW_REMINDER, s.reviewReminderEnabled)
            .putInt(REVIEW_REMINDER_HOUR, s.reviewReminderHour)
            .putInt(REVIEW_REMINDER_MINUTE, s.reviewReminderMinute)
            .putBoolean(WELCOME_SEEN, s.welcomeSeen)
            .putString(WORLD, s.world?.name)
            .putBoolean(LETTERS_INTRO, s.lettersIntroSeen)
            .putBoolean(MINE_INTRO, s.mineIntroSeen)
            .putLong(GREETED_DAY, s.greetedDay)
            .apply()
    }

    private companion object {
        const val HARAKAT = "harakat"
        const val TRANSLIT = "translitteration"
        const val ARABIC_SCALE = "taille_arabe"
        const val AUTO_PLAY = "lecture_auto"
        const val SOUND_EFFECTS = "effets_sonores"
        const val HAPTICS = "vibrations"
        const val TYPING_IN_REVIEW = "ecriture_revisions"
        const val THEME = "theme"
        const val LEVEL = "tome"
        const val REMINDER = "rappel"
        const val REMINDER_HOUR = "heure_rappel"
        const val REMINDER_MINUTE = "minute_rappel"
        const val REVIEW_REMINDER = "rappel_revision"
        const val REVIEW_REMINDER_HOUR = "heure_rappel_revision"
        const val REVIEW_REMINDER_MINUTE = "minute_rappel_revision"
        const val WELCOME_SEEN = "accueil_vu"
        const val WORLD = "monde"
        const val LETTERS_INTRO = "lettres_reviser_vu"
        const val MINE_INTRO = "lettres_javais_bon_vu"
        const val GREETED_DAY = "lettres_jour"
    }
}
