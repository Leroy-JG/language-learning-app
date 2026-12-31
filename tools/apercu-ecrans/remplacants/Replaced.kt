@file:Suppress("PackageDirectoryMismatch", "unused", "UNUSED_PARAMETER")
package io.github.leroyjg.arabe.audio

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.data.SettingsRepository

sealed interface Sound {
    data class OfItem(val item: Item) : Sound
    data class OfText(val text: String, val voiceKey: String? = null) : Sound
    data class OfFile(val path: String, val text: String) : Sound
}

class AudioPlayer(context: Context) {
    val speechStatus: PhoneSpeech.Status = PhoneSpeech.Status.READY
    fun isRecorded(course: Course, text: String) = true

    /** Ce que l'app demande au lecteur, dans l'ordre (contrôle `sons`, src/Sons.kt). */
    val journal = mutableListOf<String>()
    fun play(course: Course, sound: Sound, slow: Boolean = false, onDone: (() -> Unit)? = null, onStopped: (() -> Unit)? = null) { journal += "joue" }
    fun playSequence(course: Course, sounds: List<Sound>, onIndex: (Int?) -> Unit) { journal += "joue" }
    fun stop() { journal += "arrête" }
    var muted = false
}

class PhoneSpeech(context: Context) { enum class Status { STARTING, READY, NO_ARABIC_VOICE, UNAVAILABLE } }

class SoundEffects(context: Context, private val settings: SettingsRepository) {
    enum class Effect { CORRECT, WRONG, PAIR, COMPLETE, START, TICK, TIME }
    fun play(effect: Effect, pitch: Float = 1f) {}
}

class Haptics { fun success() {}; fun error() {}; fun tick() {} }
@Composable fun rememberHaptics(): Haptics = remember { Haptics() }
