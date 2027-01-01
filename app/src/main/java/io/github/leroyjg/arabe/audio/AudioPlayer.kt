package io.github.leroyjg.arabe.audio

import android.content.Context
import android.media.MediaDataSource
import android.media.MediaPlayer
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.AudioPack
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.Item
import io.github.leroyjg.arabe.data.readPart
import java.io.File
import java.io.FileInputStream
import java.util.Locale
import java.util.UUID

/** Un son à jouer : celui d'un élément, ou d'un texte arabe avec une voix. */
sealed interface Sound {
    data class OfItem(val item: Item) : Sound
    data class OfText(val text: String, val voiceKey: String? = null) : Sound

    /** Un son rangé à part ([path]), comme les syllabes de « L'alphabet arabe » ; [text] : ce que dirait la voix du téléphone à sa place. */
    data class OfFile(val path: String, val text: String) : Sound
}

/**
 * Joue les audios du cours : le son enregistré s'il est dans l'app, sinon la synthèse vocale arabe du téléphone en
 * dernier recours.
 *
 * Les dizaines de milliers de sons sont rangés dans un seul fichier de l'APK ([AudioPack], docs/poids.md), qui rend
 * chacun d'eux exactement comme il a été fabriqué. Un dossier d'autant de fichiers ralentissait l'app : Android mettait
 * de longues secondes à en dresser la liste (« Loura ne répond pas » à l'ouverture de la première leçon, 24 décembre).
 *
 * **Rien de ce qui touche au son ne se fait sur le fil de l'affichage** (25 décembre) : lire le fichier des sons, ouvrir,
 * lancer ou arrêter un son, démarrer la voix du téléphone. Android peut y mettre un temps imprévisible (son service
 * audio est occupé ou redémarre) ; l'écran, lui, répond toujours. Les fonctions s'appellent depuis le fil de l'affichage et
 * rendent la main aussitôt ; leurs suites ([play] : `onDone`, `onStopped`) y reviennent.
 */
class AudioPlayer(context: Context) {
    private val app = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val work = backgroundHandler("sons")
    private val speech = PhoneSpeech(app)

    /** Le son en cours ; seul le fil des sons ([work]) y touche. */
    private var media: MediaPlayer? = null

    /** Les sons de l'app ; null s'ils sont illisibles (la voix du téléphone prend alors le relais). */
    private val recorded: AudioPack? by lazy {
        runCatching { AudioPack { offset, size -> app.assets.readPart(Audio.PACK, offset, size) } }.getOrNull()
    }

    /** Son en cours (numéro croissant, lu aussi par le fil des sons) et ce qu'il faut faire s'il est interrompu avant sa fin. */
    @Volatile
    private var token = 0
    private var onStopped: (() -> Unit)? = null

    /** État de la voix du téléphone (utile seulement quand un MP3 manque). */
    val speechStatus: PhoneSpeech.Status get() = speech.status

    /** Ce texte est-il enregistré dans l'app (voix par défaut) ? À appeler en arrière-plan. */
    fun isRecorded(course: Course, text: String): Boolean =
        recorded?.contains(Audio.path(course, AudioNeed(ArabicScript.nfc(text), course.file.defaultVoice))) == true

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
     * autre son). [slow] : au ralenti (la tortue à côté du haut-parleur).
     */
    fun play(course: Course, sound: Sound, slow: Boolean = false, onDone: (() -> Unit)? = null, onStopped: (() -> Unit)? = null) {
        interruptSequence()
        start(course, sound, if (slow) SLOW_RATE else 1f, onDone, onStopped)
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
            start(course, sound, rate = 1f, onDone = next, onStopped = {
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
            is Sound.OfFile -> sound.text.length
        }
        return RESCUE_BASE_MS + RESCUE_PER_CHAR_MS * letters
    }

    private fun start(course: Course, sound: Sound, rate: Float, onDone: (() -> Unit)?, onStopped: (() -> Unit)?) {
        halt()
        if (muted) {
            onStopped?.invoke()
            return
        }
        val mine = token
        this.onStopped = onStopped
        val done: () -> Unit = {
            if (token == mine) {
                this.onStopped = null
                onDone?.invoke()
            }
        }
        work.post {
            // Déjà arrêté, ou remplacé par un autre son, avant même d'avoir commencé.
            if (mine != token) return@post
            val (path, text) = when (sound) {
                is Sound.OfItem -> Audio.itemPath(course, sound.item) to (sound.item.tts ?: sound.item.ar)
                is Sound.OfText -> Audio.path(
                    course,
                    AudioNeed(ArabicScript.nfc(sound.text), sound.voiceKey ?: course.file.defaultVoice),
                ) to sound.text
                is Sound.OfFile -> sound.path to sound.text
            }
            if (!playRecorded(path, rate) { main.post(done) }) {
                main.post { if (mine == token) speech.speak(text, rate, done) }
            }
        }
    }

    private fun halt() {
        token++
        val interrupted = onStopped
        onStopped = null
        work.post { release() }
        speech.stop()
        interrupted?.invoke()
    }

    /** Arrête et libère le son en cours (fil des sons). */
    private fun release() {
        media?.let {
            it.setOnCompletionListener(null)
            runCatching { it.stop() }
            it.release()
        }
        media = null
    }

    /** Joue le son enregistré [path] (fil des sons) ; faux s'il n'est pas dans l'app ou s'il est illisible. */
    private fun playRecorded(path: String, rate: Float, onDone: () -> Unit): Boolean {
        val sound = runCatching { recorded?.load(path) }.getOrNull() ?: return false
        // Android lit un vrai fichier, effacé aussitôt ouvert ; si le téléphone est plein, il lit le son en mémoire.
        return play(rate, onDone) { it.setDataSource(sound, app.cacheDir) } || play(rate, onDone) { it.setDataSource(SoundInMemory(sound)) }
    }

    private fun play(rate: Float, onDone: () -> Unit, open: (MediaPlayer) -> Unit): Boolean {
        release()
        val player = MediaPlayer()
        try {
            open(player)
            // Appelé sur le fil où le son a été créé : celui des sons.
            player.setOnCompletionListener {
                if (media === it) {
                    it.release()
                    media = null
                }
                onDone()
            }
            player.prepare()
            // Vitesse réglée sans changer la hauteur de la voix.
            if (rate != 1f) runCatching { player.playbackParams = player.playbackParams.setSpeed(rate) }
            player.start()
        } catch (_: Exception) {
            player.release()
            return false
        }
        media = player
        return true
    }

    private companion object {
        /** Vitesse de la tortue : nettement plus lent, mais la voix reste naturelle (5 % plus long qu'à 0,65). */
        const val SLOW_RATE = 0.619f

        /** Silence entre deux répliques d'un dialogue. */
        const val GAP_MS = 450L
        const val RESCUE_BASE_MS = 4_000L
        const val RESCUE_PER_CHAR_MS = 250L
    }
}

/** Un fil d'arrière-plan qui fait une chose à la fois, dans l'ordre. */
internal fun backgroundHandler(name: String): Handler = Handler(HandlerThread(name).apply { start() }.looper)

/** Donne [sound] à lire dans un petit fichier du dossier [folder], effacé dès qu'il est ouvert. */
private fun MediaPlayer.setDataSource(sound: ByteArray, folder: File) {
    val file = File.createTempFile("son", null, folder)
    try {
        file.writeBytes(sound)
        FileInputStream(file).use { setDataSource(it.fd, 0, sound.size.toLong()) }
    } finally {
        file.delete()
    }
}

/** Donne [sound] à lire sans passer par un fichier. */
private class SoundInMemory(private val sound: ByteArray) : MediaDataSource() {
    override fun getSize(): Long = sound.size.toLong()

    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (size == 0) return 0
        if (position < 0 || position >= sound.size) return -1
        val count = minOf(size.toLong(), sound.size - position).toInt()
        sound.copyInto(buffer, offset, position.toInt(), position.toInt() + count)
        return count
    }

    override fun close() = Unit
}

/**
 * Synthèse vocale arabe du téléphone. Elle vit dans une autre app, qui peut être lente à répondre : tout ce qu'on lui
 * demande passe par un fil à part ([work]), jamais par celui de l'affichage. Les fonctions s'appellent depuis le fil de
 * l'affichage.
 */
class PhoneSpeech(context: Context) : TextToSpeech.OnInitListener {
    enum class Status { STARTING, READY, NO_ARABIC_VOICE, UNAVAILABLE }

    var status by mutableStateOf(Status.STARTING)
        private set

    private val main = Handler(Looper.getMainLooper())
    private val work = backgroundHandler("voix")
    private val callbacks = mutableMapOf<String, () -> Unit>()

    /** Phrase en cours de lecture : on n'arrête la voix que si elle parle (l'arrêter puis la relancer aussitôt fait
     * perdre la phrase suivante sur certains téléphones). */
    private var current: String? = null
    private var pending: Triple<String, Float, (() -> Unit)?>? = null

    /** La voix ; seul le fil [work] y touche. */
    private lateinit var tts: TextToSpeech

    init {
        work.post { tts = TextToSpeech(context, this) }
    }

    override fun onInit(result: Int) {
        // Après la création de la voix, qui se fait sur le même fil.
        work.post {
            if (result != TextToSpeech.SUCCESS) {
                main.post { ready(Status.UNAVAILABLE) }
                return@post
            }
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
            // Charger la voix arabe peut prendre un moment.
            val lang = runCatching { tts.setLanguage(Locale.forLanguageTag("ar")) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            val missing = lang == TextToSpeech.LANG_MISSING_DATA || lang == TextToSpeech.LANG_NOT_SUPPORTED
            main.post { ready(if (missing) Status.NO_ARABIC_VOICE else Status.READY) }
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
                val id = UUID.randomUUID().toString()
                if (onDone != null) callbacks[id] = onDone
                current = id
                work.post {
                    tts.setSpeechRate(BASE_RATE * rate)
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
                }
            }
            // Pas de voix : on n'enchaîne pas en silence, mais on ne bloque pas non plus un dialogue.
            Status.NO_ARABIC_VOICE, Status.UNAVAILABLE -> onDone?.let { done -> main.post { done() } }
        }
    }

    fun stop() {
        pending = null
        callbacks.clear()
        if (status == Status.READY && current != null) work.post { tts.stop() }
        current = null
    }

    private companion object {
        /** La voix du téléphone est un peu ralentie : elle parle vite pour un débutant. */
        const val BASE_RATE = 0.85f
    }
}
