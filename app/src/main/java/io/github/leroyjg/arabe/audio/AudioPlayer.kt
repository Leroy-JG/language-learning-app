package io.github.leroyjg.arabe.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.data.SettingsRepository
import java.io.IOException
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/** Un son à jouer : celui d'un élément, ou d'un texte arabe avec une voix. */
sealed interface Sound {
    data class OfItem(val item: Item) : Sound
    data class OfText(val text: String, val voiceKey: String? = null) : Sound
}

/**
 * Joue les audios du cours : le fichier généré s'il est dans l'APK (assets/audio, Opus ou MP3), sinon la synthèse
 * vocale arabe du téléphone en dernier recours.
 *
 * Pour savoir si un audio existe, on ouvre son fichier (immédiat). Ne jamais demander la liste du dossier
 * (`assets.list`) : avec des dizaines de milliers de fichiers, Android met de longues secondes à la trier et bloque
 * pendant ce temps tous les textes et toutes les images de l'app, même si la demande vient d'un autre fil
 * (« Loura ne répond pas » à l'ouverture de la première leçon, 24 décembre).
 */
class AudioPlayer(context: Context, private val settings: SettingsRepository) {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val speech = PhoneSpeech(app)
    private var media: MediaPlayer? = null

    /** Les audios déjà cherchés par [isRecorded] : présents dans l'APK ou non. */
    private val present = ConcurrentHashMap<String, Boolean>()

    /** Son en cours (numéro croissant) et ce qu'il faut faire s'il est interrompu avant sa fin. */
    private var token = 0
    private var onStopped: (() -> Unit)? = null

    /** État de la voix du téléphone (utile seulement quand un MP3 manque). */
    val speechStatus: PhoneSpeech.Status get() = speech.status

    /** Ce texte est-il enregistré dans l'app (voix par défaut) ? À appeler en arrière-plan. */
    fun isRecorded(course: Course, text: String): Boolean =
        Audio.variants(Audio.path(course, AudioNeed(ArabicScript.nfc(text), course.file.defaultVoice)))
            .any { path -> present.getOrPut(path) { exists(path) } }

    private fun exists(path: String): Boolean = try {
        app.assets.openFd(path).close()
        true
    } catch (_: IOException) {
        false
    }

    /** Suite de sons en cours (numéro croissant) : un autre son ou [stop] l'interrompt. */
    private var sequence = 0

    /** Pendant le silence entre deux sons d'une suite : ce qu'il faut faire si elle est interrompue à ce moment-là. */
    private var onGapStopped: (() -> Unit)? = null

    /** L'app n'est plus à l'écran : le son en cours s'arrête, et rien d'autre ne se joue tant qu'elle n'y revient pas. */
    var muted = false
        set(value) {
            field = value
            if (value) stop()
        }

    /**
     * Joue [sound] ; [onDone] est appelé à la fin, [onStopped] si le son est interrompu avant (par [stop] ou par un
     * autre son).
     */
    fun play(course: Course, sound: Sound, onDone: (() -> Unit)? = null, onStopped: (() -> Unit)? = null) {
        interruptSequence()
        start(course, sound, onDone, onStopped)
    }

    private fun interruptSequence() {
        sequence++
        val stopped = onGapStopped
        onGapStopped = null
        stopped?.invoke()
    }

    /**
     * Joue [sounds] l'un après l'autre, avec une courte pause entre deux (les répliques d'un dialogue). [onIndex]
     * reçoit le numéro du son en cours, puis null à la fin ou quand la suite est interrompue pendant un son.
     *
     * La fin d'un son de la voix du téléphone n'est pas toujours signalée par tous les téléphones : une minuterie
     * de secours passe au son suivant si la fin n'arrive pas dans un délai largement suffisant.
     */
    fun playSequence(course: Course, sounds: List<Sound>, onIndex: (Int?) -> Unit) {
        interruptSequence()
        if (muted) {
            onIndex(null)
            return
        }
        val run = sequence
        fun step(i: Int) {
            if (run != sequence) return
            val sound = sounds.getOrNull(i)
            if (sound == null) {
                halt()
                onIndex(null)
                return
            }
            onIndex(i)
            var finished = false
            val rescue = Runnable { if (run == sequence && !finished) halt() }
            val next: () -> Unit = {
                if (!finished && run == sequence) {
                    finished = true
                    main.removeCallbacks(rescue)
                    onGapStopped = { onIndex(null) }
                    main.postDelayed({
                        if (run == sequence) onGapStopped = null
                        step(i + 1)
                    }, GAP_MS)
                }
            }
            start(course, sound, onDone = next, onStopped = {
                main.removeCallbacks(rescue)
                // Arrêt par la minuterie de secours : on continue ; arrêt par l'élève ou par un autre son : fin.
                if (run == sequence && !finished) next() else if (!finished) onIndex(null)
            })
            main.postDelayed(rescue, rescueDelay(sound))
        }
        step(0)
    }

    fun stop() {
        interruptSequence()
        halt()
    }

    /** Délai au bout duquel un son est tenu pour fini même si sa fin n'est pas signalée (très large). */
    private fun rescueDelay(sound: Sound): Long {
        val letters = when (sound) {
            is Sound.OfItem -> (sound.item.tts ?: sound.item.ar).length
            is Sound.OfText -> sound.text.length
        }
        val rate = settings.current.speechRate.coerceAtLeast(0.3f)
        return ((RESCUE_BASE_MS + RESCUE_PER_CHAR_MS * letters) / rate).toLong()
    }

    private fun start(course: Course, sound: Sound, onDone: (() -> Unit)?, onStopped: (() -> Unit)?) {
        halt()
        if (muted) {
            onStopped?.invoke()
            return
        }
        val mine = token
        this.onStopped = onStopped
        val done: () -> Unit = {
            if (token == mine) this.onStopped = null
            onDone?.invoke()
        }
        val (path, text) = when (sound) {
            is Sound.OfItem -> Audio.itemPath(course, sound.item) to (sound.item.tts ?: sound.item.ar)
            is Sound.OfText -> Audio.path(
                course,
                AudioNeed(ArabicScript.nfc(sound.text), sound.voiceKey ?: course.file.defaultVoice),
            ) to sound.text
        }
        val rate = settings.current.speechRate
        // Le fichier existe en Opus (WebM) ou en MP3 : le premier présent qui se lit.
        if (Audio.variants(path).any { playAsset(it, rate, done) }) return
        speech.speak(text, rate, done)
    }

    private fun halt() {
        token++
        val interrupted = onStopped
        onStopped = null
        media?.let {
            it.setOnCompletionListener(null)
            runCatching { it.stop() }
            it.release()
        }
        media = null
        speech.stop()
        interrupted?.invoke()
    }

    /** Joue le fichier [path] ; faux s'il n'est pas dans l'APK ou s'il est illisible. */
    private fun playAsset(path: String, rate: Float, onDone: (() -> Unit)?): Boolean = try {
        app.assets.openFd(path).use { fd ->
            val player = MediaPlayer()
            player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            player.setOnCompletionListener {
                if (media === it) {
                    it.release()
                    media = null
                }
                onDone?.let { done -> main.post { done() } }
            }
            player.prepare()
            // Vitesse réglée sans changer la hauteur de la voix.
            if (rate != 1f) runCatching { player.playbackParams = player.playbackParams.setSpeed(rate) }
            player.start()
            media = player
        }
        true
    } catch (_: Exception) {
        false
    }

    private companion object {
        /** Silence entre deux répliques d'un dialogue. */
        const val GAP_MS = 450L
        const val RESCUE_BASE_MS = 4_000L
        const val RESCUE_PER_CHAR_MS = 250L
    }
}

/** Synthèse vocale arabe du téléphone. */
class PhoneSpeech(context: Context) : TextToSpeech.OnInitListener {
    enum class Status { STARTING, READY, NO_ARABIC_VOICE, UNAVAILABLE }

    var status by mutableStateOf(Status.STARTING)
        private set

    private val main = Handler(Looper.getMainLooper())
    private val callbacks = mutableMapOf<String, () -> Unit>()

    /** Phrase en cours de lecture : on n'arrête la voix que si elle parle (l'arrêter puis la relancer aussitôt fait
     * perdre la phrase suivante sur certains téléphones). */
    private var current: String? = null
    private var pending: Triple<String, Float, (() -> Unit)?>? = null
    private val tts = TextToSpeech(context, this)

    override fun onInit(result: Int) {
        main.post {
            if (result != TextToSpeech.SUCCESS) {
                ready(Status.UNAVAILABLE)
            } else {
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String) = Unit
                    override fun onDone(utteranceId: String) = finish(utteranceId)

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String) = finish(utteranceId)
                    override fun onStop(utteranceId: String, interrupted: Boolean) {
                        main.post {
                            callbacks.remove(utteranceId)
                            if (current == utteranceId) current = null
                        }
                    }
                })
                // Charger la voix arabe peut prendre un moment : jamais sur le fil de l'affichage.
                thread(isDaemon = true, name = "voix-arabe") {
                    val lang = tts.setLanguage(Locale.forLanguageTag("ar"))
                    val missing = lang == TextToSpeech.LANG_MISSING_DATA || lang == TextToSpeech.LANG_NOT_SUPPORTED
                    main.post { ready(if (missing) Status.NO_ARABIC_VOICE else Status.READY) }
                }
            }
        }
    }

    /** La voix est prête, ou absente : la phrase demandée entre-temps est lue maintenant. */
    private fun ready(result: Status) {
        status = result
        pending?.let { (text, rate, done) ->
            pending = null
            speak(text, rate, done)
        }
    }

    private fun finish(utteranceId: String) {
        main.post {
            if (current == utteranceId) current = null
            callbacks.remove(utteranceId)?.invoke()
        }
    }

    fun speak(text: String, rate: Float, onDone: (() -> Unit)?) {
        when (status) {
            Status.STARTING -> pending = Triple(text, rate, onDone)
            Status.READY -> {
                tts.setSpeechRate(BASE_RATE * rate)
                val id = UUID.randomUUID().toString()
                if (onDone != null) callbacks[id] = onDone
                current = id
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            }
            // Pas de voix : on n'enchaîne pas en silence, mais on ne bloque pas non plus un dialogue.
            Status.NO_ARABIC_VOICE, Status.UNAVAILABLE -> onDone?.let { done -> main.post { done() } }
        }
    }

    fun stop() {
        pending = null
        callbacks.clear()
        if (status == Status.READY && current != null) tts.stop()
        current = null
    }

    private companion object {
        /** La voix du téléphone est un peu ralentie : elle parle vite pour un débutant. */
        const val BASE_RATE = 0.85f
    }
}
