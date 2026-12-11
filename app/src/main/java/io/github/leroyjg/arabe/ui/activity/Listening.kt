package io.github.leroyjg.arabe.ui.activity

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.DialogueScreen
import io.github.leroyjg.arabe.content.ListeningFormat
import io.github.leroyjg.arabe.content.ListeningScreen
import io.github.leroyjg.arabe.content.TranscriptScreen
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// Compréhension orale (docs/comprehension-orale.md) : l'écoute sans le texte, le petit lecteur des questions,
// puis la transcription.

private fun vectorIcon(name: String, path: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black))
        .build()

/** Icône « casque » (tracé Material Icons, licence Apache 2.0) : la compréhension orale dans le parcours. */
val HeadphonesIcon: ImageVector by lazy {
    vectorIcon(
        "headphones",
        "M12,1c-4.97,0 -9,4.03 -9,9v7c0,1.66 1.34,3 3,3h3v-8H5v-2c0,-3.87 3.13,-7 7,-7s7,3.13 7,7v2h-4v8h3" +
            "c1.66,0 3,-1.34 3,-3v-7c0,-4.97 -4.03,-9 -9,-9z",
    )
}

// Tracés Material Icons (licence Apache 2.0).
private val PlayIcon: ImageVector by lazy { vectorIcon("play", "M8,5v14l11,-7z") }
private val PauseIcon: ImageVector by lazy { vectorIcon("pause", "M6,19h4V5H6v14zM14,5v14h4V5h-4z") }
private val PreviousIcon: ImageVector by lazy { vectorIcon("previous", "M6,6h2v12H6zM9.5,12l8.5,6V6z") }

/** Emoji du genre de document. */
fun ListeningFormat.emoji(): String = when (this) {
    ListeningFormat.VOICE_MESSAGE -> "🎙️"
    ListeningFormat.PHONE_CALL -> "📞"
    ListeningFormat.CONVERSATION -> "💬"
    ListeningFormat.PODCAST -> "🎧"
    ListeningFormat.RADIO -> "📻"
    ListeningFormat.ANNOUNCEMENT -> "📢"
    ListeningFormat.GUIDED_TOUR -> "🗺️"
}

@StringRes
fun ListeningFormat.label(): Int = when (this) {
    ListeningFormat.VOICE_MESSAGE -> R.string.listening_format_voice_message
    ListeningFormat.PHONE_CALL -> R.string.listening_format_phone_call
    ListeningFormat.CONVERSATION -> R.string.listening_format_conversation
    ListeningFormat.PODCAST -> R.string.listening_format_podcast
    ListeningFormat.RADIO -> R.string.listening_format_radio
    ListeningFormat.ANNOUNCEMENT -> R.string.listening_format_announcement
    ListeningFormat.GUIDED_TOUR -> R.string.listening_format_guided_tour
}

/** L'écoute [id], cherchée dans tout le cours (une fois par écran : le cours compte des milliers d'écrans). */
internal fun findListening(course: Course, id: String): ListeningScreen? =
    course.activities.firstNotNullOfOrNull { a -> a.screens.firstOrNull { it.id == id } } as? ListeningScreen

/** Joue un son et attend sa fin ; renvoie faux s'il a été interrompu (par un autre son, ou par [Playback.stop]). */
private suspend fun Playback.playAndWait(sound: Sound): Boolean = suspendCancellableCoroutine { cont ->
    play(
        sound,
        onDone = { if (cont.isActive) cont.resume(true) },
        onStopped = { if (cont.isActive) cont.resume(false) },
    )
}

/** Lecture d'une écoute, ligne après ligne, avec une courte pause entre deux lignes (un peu plus quand on change de voix). */
@Stable
class ListeningPlayer(
    private val screen: ListeningScreen,
    private val playback: Playback,
    private val scope: CoroutineScope,
) {
    /** La ligne à jouer (ou en train d'être jouée) ; vaut le nombre de lignes à la fin de l'écoute. */
    var position by mutableIntStateOf(0)
        private set

    var playing by mutableStateOf(false)
        private set

    /** Nombre d'écoutes complètes. */
    var listens by mutableIntStateOf(0)
        private set

    /** Nombre de lignes de l'écoute. */
    val lineCount: Int get() = screen.lines.size

    private var job: Job? = null

    /** Numéro de la lecture en cours : une lecture arrêtée ne touche plus à l'état en se terminant. */
    private var run = 0

    val progress: Float get() = position.toFloat() / screen.lines.size

    fun toggle() = if (playing) pause() else play()

    fun play() {
        job?.cancel()
        val mine = ++run
        if (position >= screen.lines.size) position = 0
        playing = true
        job = scope.launch {
            try {
                while (position < screen.lines.size) {
                    val line = screen.lines[position]
                    val done = playback.playAndWait(Sound.OfText(line.ar, screen.speakers[line.speaker]?.voice))
                    if (!done) return@launch
                    val next = screen.lines.getOrNull(position + 1)
                    position++
                    if (next != null) delay(if (next.speaker == line.speaker) PAUSE_MS else TURN_MS)
                }
                listens++
            } finally {
                if (run == mine) playing = false
            }
        }
    }

    fun pause() {
        run++
        job?.cancel()
        job = null
        playback.stop()
        playing = false
    }

    /** Rejoue la phrase précédente (ou la dernière entendue, à l'arrêt), puis continue. */
    fun previous() {
        val from = position - 1
        pause()
        position = from.coerceIn(0, screen.lines.size - 1)
        play()
    }

    private companion object {
        const val PAUSE_MS = 450L
        const val TURN_MS = 700L
    }
}

@Composable
private fun rememberListeningPlayer(screen: ListeningScreen, playback: Playback): ListeningPlayer {
    val scope = rememberCoroutineScope()
    val player = remember(screen.id) { ListeningPlayer(screen, playback, scope) }
    DisposableEffect(player) { onDispose { player.pause() } }
    return player
}

// ---------------------------------------------------------------- l'écoute

@Composable
fun ListeningContent(screen: ListeningScreen, playback: Playback) {
    val player = rememberListeningPlayer(screen, playback)
    val accent = AppTheme.colors.listening
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) { Text(screen.format.emoji(), fontSize = 28.sp) }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(screen.format.label()).uppercase(), style = MaterialTheme.typography.labelLarge, color = accent)
                RichText(screen.title, style = MaterialTheme.typography.titleLarge)
            }
        }
        RichText(screen.intro, style = MaterialTheme.typography.bodyLarge)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Equalizer(player.playing, accent)
                ProgressLine(player.progress, accent)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    IconButton(onClick = { player.previous() }, enabled = player.position > 0) {
                        Icon(PreviousIcon, contentDescription = stringResource(R.string.listening_previous))
                    }
                    PlayPauseButton(player, accent, 84.dp)
                    // Même largeur que le bouton de gauche : le bouton principal reste au centre.
                    Spacer(Modifier.size(48.dp))
                }
                ListenCount(player.listens, accent)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("💡 " + stringResource(R.string.listening_tip_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.listening_tip),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PlayPauseButton(player: ListeningPlayer, accent: Color, size: Dp) {
    val label = when {
        player.playing -> R.string.listening_pause
        player.position in 1 until player.lineCount -> R.string.listening_resume
        else -> R.string.listening_play
    }
    FilledIconButton(
        onClick = { player.toggle() },
        modifier = Modifier.size(size),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = accent, contentColor = Color.White),
    ) {
        Icon(
            if (player.playing) PauseIcon else PlayIcon,
            contentDescription = stringResource(label),
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
private fun ProgressLine(progress: Float, accent: Color) {
    val shown by animateFloatAsState(progress.coerceIn(0f, 1f), label = "avancement")
    Box(
        Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent.copy(alpha = 0.18f)),
    ) {
        if (shown > 0f) Box(Modifier.fillMaxWidth(shown).fillMaxHeight().background(accent))
    }
}

/** Le nombre d'écoutes complètes : trois points, les deux premiers remplis après deux écoutes. */
@Composable
private fun ListenCount(listens: Int, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.listening_listens, listens),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        repeat(3) { i ->
            Box(
                Modifier.size(10.dp).clip(CircleShape)
                    .background(if (i < listens) accent else accent.copy(alpha = 0.22f)),
            )
        }
    }
}

/** Barres qui dansent pendant la lecture, immobiles à l'arrêt. */
@Composable
private fun Equalizer(playing: Boolean, color: Color) {
    Row(
        Modifier.height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (playing) {
            val transition = rememberInfiniteTransition(label = "egaliseur")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = (2 * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
                label = "phase",
            )
            repeat(BARS) { i ->
                Box(
                    Modifier.width(8.dp).fillMaxHeight()
                        .graphicsLayer { scaleY = 0.3f + 0.7f * abs(sin(phase * (1 + i % 3) / 2f + i * 0.9f)) }
                        .clip(RoundedCornerShape(4.dp))
                        .background(color),
                )
            }
        } else {
            repeat(BARS) { i ->
                Box(
                    Modifier.width(8.dp).fillMaxHeight()
                        .graphicsLayer { scaleY = STILL[i % STILL.size] }
                        .clip(RoundedCornerShape(4.dp))
                        .background(color.copy(alpha = 0.45f)),
                )
            }
        }
    }
}

private const val BARS = 9
private val STILL = floatArrayOf(0.25f, 0.4f, 0.3f, 0.55f, 0.35f, 0.5f, 0.3f, 0.45f, 0.25f)

// ---------------------------------------------------------------- réécouter pendant les questions

/** Petit lecteur au-dessus d'une question : réécouter le document, sans le texte. */
@Composable
fun ListeningReplay(screen: ListeningScreen, playback: Playback) {
    val player = rememberListeningPlayer(screen, playback)
    val accent = AppTheme.colors.listening
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(accent.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlayPauseButton(player, accent, 48.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                screen.format.emoji() + "  " + stringResource(R.string.listening_replay),
                style = MaterialTheme.typography.labelLarge,
            )
            ProgressLine(player.progress, accent)
        }
        IconButton(onClick = { player.previous() }, enabled = player.position > 0) {
            Icon(PreviousIcon, contentDescription = stringResource(R.string.listening_previous))
        }
    }
}

// ---------------------------------------------------------------- la transcription

@Composable
fun TranscriptContent(screen: TranscriptScreen, playback: Playback) {
    val listening = remember(screen.listening) { findListening(playback.course, screen.listening) } ?: return
    val accent = AppTheme.colors.listening
    val intro = stringResource(R.string.transcript_intro)
    val text = remember(listening, intro) {
        DialogueScreen(screen.id, listening.title, intro, listening.speakers, listening.lines)
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            listening.format.emoji() + "  " + stringResource(R.string.transcript_title).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = accent,
        )
        DialogueContent(text, playback, playAllLabel = R.string.transcript_play_all)
        if (screen.glossary.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.transcript_glossary), style = MaterialTheme.typography.titleSmall, color = accent)
                    screen.glossary.forEach { word ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SpeakerButton(onClick = { playback.play(Sound.OfText(word.ar)) }, size = 36.dp)
                            Column(Modifier.weight(1f)) {
                                ArabicText(word.ar, size = 24.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                RichText(
                                    word.fr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
