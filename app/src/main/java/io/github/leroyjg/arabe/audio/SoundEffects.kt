package io.github.leroyjg.arabe.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.SettingsRepository
import io.github.leroyjg.arabe.ui.LocalAppContainer

/**
 * Bruitages de l'app (bonne réponse, erreur, paire trouvée, fin de leçon, manche de 60 secondes), selon le réglage. Comme les voix ([AudioPlayer]),
 * ils ont leur propre fil : l'écran n'attend jamais le service audio d'Android.
 */
class SoundEffects(context: Context, private val settings: SettingsRepository) {
    enum class Effect { CORRECT, WRONG, PAIR, COMPLETE, START, TICK, TIME }

    private val work = backgroundHandler("bruitages")

    /** Les bruitages chargés et leurs numéros ; seul le fil [work] y touche. */
    private lateinit var pool: SoundPool
    private var ids: Map<Effect, Int> = emptyMap()

    init {
        val app = context.applicationContext
        work.post {
            pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .build()
            ids = mapOf(
                Effect.CORRECT to pool.load(app, R.raw.sfx_correct, 1),
                Effect.WRONG to pool.load(app, R.raw.sfx_wrong, 1),
                Effect.PAIR to pool.load(app, R.raw.sfx_pair, 1),
                Effect.COMPLETE to pool.load(app, R.raw.sfx_complete, 1),
                Effect.START to pool.load(app, R.raw.sfx_start, 1),
                Effect.TICK to pool.load(app, R.raw.sfx_tick, 1),
                Effect.TIME to pool.load(app, R.raw.sfx_time, 1),
            )
        }
    }

    /** [pitch] : plus haut que 1, le même coup de bois sonne plus clair (les bonnes réponses d'affilée). */
    fun play(effect: Effect, pitch: Float = 1f) {
        if (!settings.current.soundEffects) return
        // Un bruitage pas encore chargé ne se joue pas (Android l'ignore).
        work.post { ids[effect]?.let { pool.play(it, VOLUME, VOLUME, 1, 0, pitch) } }
    }

    private companion object {
        const val VOLUME = 0.8f
    }
}

/** Retour haptique (vibration légère), selon le réglage ; aucune permission n'est nécessaire. */
class Haptics(private val view: View, private val settings: SettingsRepository) {
    fun success() = perform(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY)

    fun error() = perform(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)

    fun tick() = perform(HapticFeedbackConstants.CLOCK_TICK)

    private fun perform(constant: Int) {
        if (settings.current.haptics) view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    val settings = LocalAppContainer.current.settings
    return remember(view, settings) { Haptics(view, settings) }
}
