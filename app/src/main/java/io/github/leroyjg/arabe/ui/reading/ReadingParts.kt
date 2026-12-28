package io.github.leroyjg.arabe.ui.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.AudioPlayer
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.reading.Handwriting
import io.github.leroyjg.arabe.reading.Letter
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingScript
import io.github.leroyjg.arabe.reading.ReadingSounds
import io.github.leroyjg.arabe.reading.WordShape
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.WithContent
import io.github.leroyjg.arabe.ui.activity.SpeakerGlyph
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlinx.coroutines.delay
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/** Ce dont tous les écrans du monde « Lire l'arabe » ont besoin : le cours, et de quoi faire entendre un son. */
class Reading(val course: ReadingCourse, private val words: Course, val audio: AudioPlayer) {

    /** Le son de [key] : une syllabe découpée (la prise [take], ou l'une d'elles au hasard), ou un mot enregistré. */
    fun sound(key: String, take: Int? = null): Sound {
        val takes = course.sounds[key] ?: return Sound.OfText(key)
        return Sound.OfFile(ReadingSounds.path(takes[(take ?: Random.nextInt(takes.size)).mod(takes.size)]), key.removePrefix(Letter.NAME))
    }

    /** Peut-on toucher [ar] pour l'entendre ? Une lettre sans voyelle se regarde seulement. */
    fun canPlay(ar: String): Boolean = ar in course.sounds || (ReadingScript.letters(ar) > 1 && ReadingScript.hasMarks(ar))

    fun play(key: String, take: Int? = null) = audio.play(words, sound(key, take))

    /** Plusieurs sons de suite, avec une courte pause entre deux ; deux fois le même : deux prises différentes, si elles existent. */
    fun playAll(keys: List<String>) = audio.playSequence(words, keys.mapIndexed { i, key -> sound(key, if (keys.count { it == key } > 1) i else null) }) { }

    /** Le nom d'une lettre, puis son son. */
    fun playName(letter: Letter) = playAll(listOf(letter.nameSound, letter.syllables.first()))

    fun stop() = audio.stop()

    /** Lit une lettre écrite au doigt. À n'employer que hors du fil de l'affichage. */
    val handwriting: Handwriting by lazy { Handwriting(course) }
}

/** Montre [content] quand le cours est chargé. Les voyelles sont toujours visibles ici, même si l'élève les masque ailleurs. */
@Composable
fun WithReading(content: @Composable (Reading) -> Unit) {
    WithContent { ready ->
        val container = LocalAppContainer.current
        val course by container.content.reading.collectAsStateWithLifecycle()
        val loaded = course
        if (loaded == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@WithContent
        }
        val reading = remember(loaded) { Reading(loaded, ready.course, container.audio) }
        CompositionLocalProvider(LocalReadingPrefs provides LocalReadingPrefs.current.copy(hideHarakat = false)) { content(reading) }
    }
}

/** De l'arabe dans la police de l'app, toujours avec ses signes. Trop large pour sa case, il rapetisse : jamais un mot coupé en deux. */
@Composable
fun Script(ar: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = Color.Unspecified) =
    ArabicText(ReadingScript.display(ar), modifier.shrinkToFit(), size = size, color = color, keepHarakat = true)

/** Rapetisse ce texte s'il faut, pour que son mot le plus long tienne sur une ligne. */
private fun Modifier.shrinkToFit(): Modifier = layout { text, constraints ->
    val word = text.minIntrinsicWidth(Constraints.Infinity)
    val scale = if (constraints.hasBoundedWidth && word > constraints.maxWidth) constraints.maxWidth / word.toFloat() else 1f
    val placed = text.measure(if (scale == 1f) constraints else Constraints(maxWidth = word))
    layout((placed.width * scale).roundToInt(), (placed.height * scale).roundToInt()) {
        if (scale == 1f) placed.place(0, 0) else placed.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}

private val ARABIC_PART = Regex("\\{ar\\|([^}]*)\\}")

/** Une phrase en français, avec ses lettres arabes. */
@Composable
fun Prose(text: String, modifier: Modifier = Modifier, style: TextStyle = LocalTextStyle.current, color: Color = LocalContentColor.current, align: TextAlign = TextAlign.Center) =
    RichText(remember(text) { text.replace(ARABIC_PART) { "{ar|${ReadingScript.display(it.groupValues[1])}}" } }, modifier, style, color, align, keepHarakat = true)

/** Baloo n'a pas les symboles de la phonétique : ils ont leur petite police (`tools/lire/police_phonetique.py`). */
private val PhoneticFont = FontFamily(Font(R.font.phonetique))

/** « [baːʔ] » : comment ça se lit en phonétique, petit et gris, sous toute lecture écrite en lettres latines. */
@Composable
fun Phonetic(ipa: String?, modifier: Modifier = Modifier, size: TextUnit = 15.sp, align: TextAlign = TextAlign.Center) {
    if (ipa.isNullOrEmpty()) return
    Text(
        remember(ipa) { ipa.split(", ").joinToString(", ") { "[$it]" } },
        modifier,
        style = TextStyle(fontFamily = PhoneticFont, fontSize = size, lineHeight = size * 1.35f, textAlign = align, textDirection = TextDirection.Ltr),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Le nom d'une lettre (« bâ' »), toujours de gauche à droite : dans une rangée arabe, son apostrophe passerait devant. */
@Composable
fun LatinName(name: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyMedium) =
    Text(name, modifier, style = style.copy(textDirection = TextDirection.Ltr), textAlign = TextAlign.Center, maxLines = 1)

/** Une lettre qu'on entend et dont on lit le nom, puis la phonétique. */
@Composable
fun NamedLetter(letter: Letter, reading: Reading, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        MiniSpeaker { reading.playName(letter) }
        LetterName(letter)
    }
}

/** Son nom, sa phonétique, et ce qui la distingue d'une lettre de même nom. */
@Composable
fun LetterName(letter: Letter) {
    Column {
        Text(letter.name, style = MaterialTheme.typography.headlineSmall)
        Phonetic(letter.ipa, size = 16.sp, align = TextAlign.Start)
        letter.hint?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Joue [key] à l'arrivée de l'écran (réglage « lecture automatique »). */
@Composable
fun PlayOnArrival(turn: Any, reading: Reading, vararg keys: String) {
    val auto = LocalReadingPrefs.current.autoPlay
    LaunchedEffect(turn) {
        if (!auto || keys.isEmpty()) return@LaunchedEffect
        delay(350)
        if (keys.size == 1) reading.play(keys[0]) else reading.playAll(keys.toList())
    }
}

/** Une case d'arabe : on la touche pour l'entendre, si elle a un son. */
@Composable
fun SoundTile(reading: Reading, ar: String, modifier: Modifier = Modifier, label: String? = null, ipa: String? = null, sound: String = ar, size: TextUnit = 40.sp) {
    val scheme = MaterialTheme.colorScheme
    val plays = reading.canPlay(sound)
    Surface(
        modifier.clip(TileShape).then(if (plays) Modifier.clickable { reading.play(sound) } else Modifier),
        shape = TileShape,
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        // Le haut-parleur toujours dans le même coin, même dans une rangée qui se lit de droite à gauche.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { Box {
            Column(
                Modifier.padding(horizontal = 14.dp, vertical = 8.dp).align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Script(ar, size)
                if (label != null) Prose(label, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                Phonetic(ipa, size = 14.sp)
            }
            if (plays) Box(Modifier.align(Alignment.TopEnd).padding(9.dp)) { SpeakerGlyph(18.dp, body = Brand.Emerald, waves = AppTheme.colors.gold) }
        } }
    }
}

val TileShape = RoundedCornerShape(18.dp)
val CardShape = RoundedCornerShape(24.dp)

/** Un tracé de la police (`d` d'un SVG), lu une seule fois. */
internal fun parse(d: String): Path = PathParser().parsePathString(d).toPath()

/** Un vrai mot dessiné, une de ses lettres en couleur : la liaison reste intacte. */
@Composable
fun WordDrawing(shape: WordShape, modifier: Modifier = Modifier, height: Dp = 64.dp) {
    val rest = remember(shape) { parse(shape.rest) }
    val letter = remember(shape) { parse(shape.letter) }
    val ink = LocalContentColor.current
    val accent = AppTheme.colors.dialogue
    val (left, top, width, tall) = shape.frame
    Canvas(modifier.height(height).aspectRatio((width / tall.toFloat()).coerceIn(0.5f, 3f), matchHeightConstraintsFirst = true)) {
        // Deux mots côte à côte gardent la même taille de lettres, sauf s'ils sont trop hauts ou trop longs pour leur case.
        val scale = min(size.height / tall, size.width / width)
        withTransform({
            translate((size.width - width * scale) / 2 - left * scale, (size.height - tall * scale) / 2 - top * scale)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(rest, ink)
            drawPath(letter, accent)
        }
    }
}

/** Le titre d'un écran du cours. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Center) =
    Prose(text, modifier, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, align = align)

/** Ce que l'écran demande de faire. */
@Composable
fun Ask(text: String, modifier: Modifier = Modifier) =
    Prose(text, modifier, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp), color = MaterialTheme.colorScheme.onBackground)

/** Une petite légende grise. */
@Composable
fun Caption(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
