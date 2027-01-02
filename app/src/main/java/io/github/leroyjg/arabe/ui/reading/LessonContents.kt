@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.reading.FigureBlock
import io.github.leroyjg.arabe.reading.FormsScreen
import io.github.leroyjg.arabe.reading.InkFault
import io.github.leroyjg.arabe.reading.InkTip
import io.github.leroyjg.arabe.reading.InkVerdict
import io.github.leroyjg.arabe.reading.Letter
import io.github.leroyjg.arabe.reading.LetterForm
import io.github.leroyjg.arabe.reading.LetterScreen
import io.github.leroyjg.arabe.reading.LetterShape
import io.github.leroyjg.arabe.reading.MouthScreen
import io.github.leroyjg.arabe.reading.NoteScreen
import io.github.leroyjg.arabe.reading.ReadItem
import io.github.leroyjg.arabe.reading.ReadScreen
import io.github.leroyjg.arabe.reading.ShowBlock
import io.github.leroyjg.arabe.reading.TextBlock
import io.github.leroyjg.arabe.reading.TraceScreen
import io.github.leroyjg.arabe.reading.WordScreen
import io.github.leroyjg.arabe.reading.WordShape
import io.github.leroyjg.arabe.reading.WriteScreen
import io.github.leroyjg.arabe.ui.CalamDot
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.activity.ContentIcon
import io.github.leroyjg.arabe.ui.activity.EvenRow
import io.github.leroyjg.arabe.ui.activity.SpeakerGlyph
import io.github.leroyjg.arabe.ui.activity.keepVisible
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.calamStroke
import io.github.leroyjg.arabe.ui.text.FitRichText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/* Les écrans qui montrent : une explication, une lettre, la bouche, les formes, le tracé, la lecture. */

/** Le corps commun : tout est centré, une chose sous l'autre. */
@Composable
internal fun Lesson(spacing: Int = 18, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.dp), content = content)

// ---------------------------------------------------------------- une explication

@Composable
fun NoteContent(screen: NoteScreen, reading: Reading) = Lesson(20) {
    ScreenTitle(screen.title)
    screen.blocks.forEach { block ->
        when (block) {
            is TextBlock -> Prose(block.text, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 27.sp))
            // De droite à gauche, comme on lit ; un exemple seul reste au milieu ; quatre se mettent deux par deux, trois longs aussi.
            is ShowBlock -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val columns = if (block.items.size == 4 || block.items.size == 3 && block.items.any { item -> item.ar.count { it in '\u0621'..'\u064a' } > 5 }) 2 else block.items.size
                block.items.chunked(columns).forEach { row ->
                    EvenRow(12.dp, columns = row.size, modifier = Modifier.widthIn(max = if (columns == 1) 220.dp else 420.dp).fillMaxWidth(if (row.size < columns) 0.48f else 1f)) {
                        row.forEach { item ->
                            SoundTile(reading, item.ar, label = item.label, ipa = item.ipa, sound = item.sound ?: item.ar, size = if (item.ar.length > 12) 26.sp else if (item.ar.length > 7) 32.sp else 42.sp)
                        }
                    }
                }
            }
            is FigureBlock -> FigureContent(block, reading)
        }
    }
}

@Composable
private fun FigureContent(figure: FigureBlock, reading: Reading) {
    when (figure.name) {
        "sens" -> DirectionFigure()
        "attache" -> JoiningFigure(figure.ar.orEmpty())
        "mot" -> Surface(shape = CardShape, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            WordModel(reading.course.words.getValue(figure.ar!!), 260.dp)
        }
        "orpheline" -> OrphanFigure()
        "suite" -> AfterOrphanFigure(figure.ar.orEmpty(), reading)
        "points" -> DotsFigure(figure.ar.orEmpty(), reading)
        "alphabet" -> AlphabetFigure(figure.ar.orEmpty(), reading)
    }
}

/** Le sens de lecture : le français avance vers la droite, l'arabe vers la gauche. */
@Composable
private fun DirectionFigure() {
    val scheme = MaterialTheme.colorScheme
    val travel = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            travel.snapTo(0f)
            delay(300)
            travel.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
            delay(1100)
        }
    }
    Column(Modifier.widthIn(max = 360.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (arabic in listOf(false, true)) {
            Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(if (arabic) 2.dp else 1.dp, if (arabic) scheme.primary else scheme.outlineVariant)) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (arabic) Script("الْعَرَبِيَّةُ", 38.sp) else Text(stringResource(R.string.reading_french), style = MaterialTheme.typography.headlineMedium)
                    val gold = AppTheme.colors.gold
                    val ink = if (arabic) scheme.primary else scheme.outline
                    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
                        val end = size.width - 8.dp.toPx()
                        val x = travel.value * end
                        val sweep = { from: Float, to: Float -> if (arabic) (size.width - to) to (size.width - from) else from to to }
                        val (a, b) = sweep(0f, x.coerceAtLeast(1f))
                        drawLine(ink, Offset(a, center.y), Offset(b, center.y), 5.dp.toPx(), StrokeCap.Round)
                        calamDot(Offset(if (arabic) a else b, center.y), 8.dp.toPx(), gold)
                    }
                }
            }
        }
    }
}

/** Des lettres séparées qui se rapprochent, puis le mot attaché. */
@Composable
private fun JoiningFigure(word: String) {
    val scheme = MaterialTheme.colorScheme
    val close = remember { Animatable(0f) }
    LaunchedEffect(word) {
        while (true) {
            close.snapTo(0f)
            delay(900)
            close.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
            delay(1900)
        }
    }
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()) {
        Box(Modifier.heightIn(min = 150.dp), contentAlignment = Alignment.Center) {
            val t = close.value
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(Modifier.graphicsLayer { alpha = ((0.92f - t) * 9f).coerceIn(0f, 1f) }, horizontalArrangement = Arrangement.spacedBy((34 * (1 - t)).dp)) {
                    word.forEach { Script(it.toString(), 58.sp) }
                }
            }
            Script(word, 66.sp, Modifier.graphicsLayer { alpha = ((t - 0.86f) * 8f).coerceIn(0f, 1f) }, color = AppTheme.colors.accent)
        }
    }
}

/** Une orpheline : attachée à droite, seule à gauche. */
@Composable
private fun OrphanFigure() {
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    Row(Modifier.widthIn(max = 380.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Neighbour(stringResource(R.string.reading_after), Modifier.weight(1f), scheme.surface, scheme.onSurfaceVariant)
        // Pas de lien à gauche : un vide, et un petit point.
        Box(Modifier.width(38.dp), contentAlignment = Alignment.Center) { CalamDot(colors.wrong, size = 12.dp) }
        Neighbour(stringResource(R.string.reading_orphan), Modifier.weight(1.15f), colors.dialogue, Color.White)
        Box(Modifier.width(30.dp).height(10.dp).background(colors.dialogue))
        Neighbour(stringResource(R.string.reading_before), Modifier.weight(1f), scheme.surface, scheme.onSurface)
    }
}

@Composable
private fun Neighbour(text: String, modifier: Modifier, color: Color, ink: Color) {
    Surface(modifier, shape = RoundedCornerShape(14.dp), color = color, contentColor = ink, border = BorderStroke(1.5.dp, if (color == MaterialTheme.colorScheme.surface) MaterialTheme.colorScheme.outline else color)) {
        FitRichText(text, Modifier.padding(horizontal = 6.dp, vertical = 14.dp), style = MaterialTheme.typography.titleMedium.copy(lineHeight = 20.sp))
    }
}

/** La lettre qui suit une orpheline, en couleur dans deux mots ([words] : l'orpheline, puis eux) : d'autres lettres viennent après elle, ou c'est la dernière. */
@Composable
private fun AfterOrphanFigure(words: String, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    val (orphan, more, last) = words.split(' ')
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        EvenRow(12.dp, columns = 2, modifier = Modifier.widthIn(max = 420.dp)) {
            listOf(more to R.string.reading_orphan_more, last to R.string.reading_orphan_last).forEach { (word, text) ->
                Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            WordDrawing(reading.course.words.getValue("$word>$orphan"), height = 84.dp)
                            Prose(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** Des lettres dont on remarque les points. */
@Composable
private fun DotsFigure(letters: String, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
            letters.forEach { l ->
                val shape = reading.course.shapes["$l.seule"] ?: return@forEach
                val letter = reading.course.letters.first { it.ar == l.toString() }
                Surface(onClick = { reading.playName(letter) }, shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.weight(1f).widthIn(max = 180.dp)) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        LetterDrawing(shape, Modifier.fillMaxWidth().aspectRatio(if (letters.length == 1) 1.5f else 0.95f), dots = AppTheme.colors.dialogue)
                        LatinName(letter.name, style = MaterialTheme.typography.titleMedium)
                        Phonetic(letter.ipa, size = 14.sp)
                    }
                }
            }
        }
    }
}

/** Les lettres dans l'ordre de l'alphabet : on touche pour entendre leur nom. */
@Composable
private fun AlphabetFigure(letters: String, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            letters.split(' ').chunked(4).forEach { row ->
                EvenRow(8.dp, columns = 4) {
                    row.forEach { ar ->
                        val letter = reading.course.letters.firstOrNull { it.ar == ar } ?: return@forEach
                        Surface(onClick = { reading.play(letter.nameSound) }, shape = TileShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
                            Column(Modifier.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Script(ar, 32.sp)
                                LatinName(letter.name)
                                Phonetic(letter.ipa, size = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- une lettre

@Composable
fun LetterContent(screen: LetterScreen, reading: Reading, turn: Any) {
    val letter = reading.course.letter(screen.letter) ?: return
    PlayOnArrival(turn, reading, reading.nameAndSounds(letter))
    Lesson {
        LetterHero(letter, reading)
        Prose(letter.sound, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                screen.syllables.forEach { SoundTile(reading, it, Modifier.widthIn(min = 92.dp)) }
            }
        }
        screen.text?.let { Prose(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** La lettre en grand, posée sur ses lignes, le haut-parleur qui dit son nom, et sa place dans l'alphabet. */
@Composable
fun LetterHero(letter: Letter, reading: Reading, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = reading.course.shapes.getValue(letter.forms.first().trace)
    Surface(modifier.widthIn(max = 380.dp).fillMaxWidth(), shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant)) {
        Column(Modifier.clickable { reading.playName(letter) }.padding(bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            RuledLetter(shape, Modifier.fillMaxWidth().height(168.dp).semantics { contentDescription = letter.name })
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(letter.name, style = MaterialTheme.typography.headlineSmall)
                SpeakerGlyph(26.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
            }
            Phonetic(letter.ipa, size = 17.sp)
            letter.hint?.let { Caption(it) }
            Prose(letter.aside ?: rankText(letter.rank!!), Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
        }
    }
}

/** « 2e lettre de l'alphabet ». */
@Composable
private fun rankText(rank: Int): String = if (rank == 1) stringResource(R.string.reading_rank_first) else stringResource(R.string.reading_rank, rank)

// ---------------------------------------------------------------- la bouche

/**
 * Le dessin, puis une carte par lettre : ce que fait la bouche, à côté d'elle. Deux lettres : le dessin passe tout seul de la première à la seconde, une fois, pour qu'on voie bouger la
 * langue ; ensuite, on touche celle qu'on veut revoir et réentendre.
 */
@Composable
fun MouthContent(screen: MouthScreen, reading: Reading, turn: Any) {
    PlayOnArrival(turn, reading, *screen.sounds.take(1).toTypedArray())
    val compared = screen.letters.size > 1
    var chosen by rememberSaveable(turn) { mutableIntStateOf(0) }
    var touched by rememberSaveable(turn) { mutableStateOf(false) }
    val auto = LocalReadingPrefs.current.autoPlay
    LaunchedEffect(turn) {
        if (!compared || touched) return@LaunchedEffect
        delay(COMPARE_AFTER_MILLIS)
        if (touched) return@LaunchedEffect
        touched = true
        chosen = 1
        if (auto) screen.sounds.getOrNull(1)?.let { reading.play(it) }
    }
    DrawingFirst(
        title = { ScreenTitle(screen.title) },
        drawing = { MouthFrame(reading, screen.letters[chosen]) },
    ) {
        Column(Modifier.widthIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            screen.letters.forEachIndexed { i, letter ->
                MouthLetter(letter, screen.steps[i], chosen = compared && i == chosen) {
                    touched = true
                    chosen = i
                    screen.sounds.getOrNull(i)?.let { reading.play(it) }
                }
            }
        }
        screen.tryIt?.let { TryIt(it) }
    }
}

/** Le temps de regarder la première lettre avant de passer à la seconde. */
private const val COMPARE_AFTER_MILLIS = 3_600L

/** Une lettre, ce que fait la bouche, et son haut-parleur. */
@Composable
private fun MouthLetter(ar: String, text: String, chosen: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = TileShape, color = scheme.surface,
        border = BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) scheme.primary else scheme.outlineVariant),
    ) {
        Row(Modifier.padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(60.dp), contentAlignment = Alignment.Center) { Script(ar, 38.sp, Modifier.centeredByLine(LocalReadingPrefs.current.arabicSize(38.sp) * 0.2f), color = AppTheme.colors.accent) }
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            SpeakerGlyph(24.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
        }
    }
}

/** Un titre, un dessin, et ce qui l'explique : le dessin prend la place qui reste à l'écran, pour qu'on voie le tout sans faire défiler quand c'est possible. */
@Composable
private fun DrawingFirst(title: @Composable () -> Unit, drawing: @Composable () -> Unit, below: @Composable () -> Unit) {
    val room = LocalRoom.current
    Layout(contents = listOf(title, drawing, below), modifier = Modifier.fillMaxWidth()) { (titles, drawings, others), constraints ->
        val gap = 16.dp.roundToPx()
        val free = constraints.copy(minWidth = 0, minHeight = 0)
        val head = titles.single().measure(free)
        val rest = others.map { it.measure(free) }
        val widest = min(380.dp.roundToPx(), constraints.maxWidth)
        // Les marges de la page comptent aussi : 12 en haut, et 16 des 40 du bas.
        val left = (room - 28.dp).roundToPx() - head.height - rest.sumOf { it.height + gap } - gap
        val picture = drawings.single().measure(Constraints.fixedWidth((left / MOUTH_RATIO).toInt().coerceIn(min(212.dp.roundToPx(), widest), widest)))
        val all = listOf(head, picture) + rest
        layout(constraints.maxWidth, all.sumOf { it.height } + gap * (all.size - 1)) {
            var y = 0
            all.forEach {
                it.place((constraints.maxWidth - it.width) / 2, y)
                y += it.height + gap
            }
        }
    }
}

/** La hauteur du dessin de la bouche, pour une largeur de 1 (`tools/lire/bouche.py`). */
private const val MOUTH_RATIO = 0.86f

/** « À toi » : ce que l'élève fait sur lui-même. */
@Composable
fun TryIt(text: String) {
    val colors = AppTheme.colors
    Surface(shape = CardShape, color = colors.remarkContainer, modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.reading_try), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Prose(text, style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start)
        }
    }
}

// ---------------------------------------------------------------- les formes

@Composable
fun FormsContent(screen: FormsScreen, reading: Reading) {
    val letter = reading.course.letter(screen.letter) ?: return
    Lesson {
        ScreenTitle(stringResource(if (letter.id == "hamza") R.string.reading_forms_hamza else R.string.reading_forms, letter.called))
        screen.text?.let { Prose(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        FormsList(letter, screen.forms.mapNotNull { id -> letter.forms.firstOrNull { it.id == id } }, reading)
    }
}

/** Chaque forme, et un vrai mot où la voir ; un appui fait entendre le mot. */
@Composable
fun FormsList(letter: Letter, forms: List<LetterForm>, reading: Reading) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.widthIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        forms.forEach { form ->
            val word = form.word
            val shape = word?.let { reading.course.words["$it#${letter.id}.${form.id}"] }
            Surface(
                Modifier.fillMaxWidth().clip(TileShape).then(if (word != null) Modifier.clickable { reading.play(word) } else Modifier),
                shape = TileShape,
                color = scheme.surface,
                border = BorderStroke(1.dp, scheme.outlineVariant),
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(112.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Script(form.show, 38.sp, color = AppTheme.colors.dialogue)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (shape != null) WordDrawing(shape, height = 62.dp)
                        Prose(form.place, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    }
                    if (word != null) SpeakerGlyph(22.dp, body = Brand.Emerald, waves = AppTheme.colors.gold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- le tracé

/**
 * Le bas de l'écran pendant qu'on écrit au doigt : le grand bouton, « Vérifier », « Comparer » ou « Continuer » ([label]) ; avec un [verdict], la correction,
 * où [mine] veut dire que l'app a compté faux un dessin que l'élève trouve bon ; avec [judge], la question à laquelle il répond lui-même. Tant qu'il n'est pas [ready], le bouton attend.
 */
class TraceStep(val label: Int, val verdict: InkVerdict? = null, val mine: (() -> Unit)? = null, val judge: ((Boolean) -> Unit)? = null, val ready: Boolean = true, val run: () -> Unit = {})

/**
 * Tracer une ou plusieurs formes. [onReady] : les flèches sont suivies, l'élève peut continuer. [onTraced] : tout est tracé de mémoire, avec les
 * formes ratées. [onStep] : le bas de l'écran, nul s'il n'y a rien à faire.
 */
@Composable
fun TraceContent(screen: TraceScreen, reading: Reading, turn: Any, known: Set<String>, onReady: () -> Unit, onTraced: (List<String>) -> Unit, onStep: (TraceStep?) -> Unit) {
    val letter = reading.course.letter(screen.letter) ?: return
    var index by remember(turn) { mutableIntStateOf(0) }
    val missed = remember(turn) { mutableSetOf<String>() }
    // Gardé par chaque bouton : deux touchers très rapprochés ne font pas sauter une forme.
    val at = index
    val key = screen.forms[at]
    val form = letter.forms.firstOrNull { it.trace == key }
    val sounds = letter.soundsOf(form)
    val ready = !screen.memory || mineIntroRead(first = screen.id == reading.course.firstMemoryTrace)
    Lesson(14) {
        // De mémoire, on ne donne que le nom : la lettre écrite serait déjà le modèle.
        WritingTitle(letter, stringResource(if (screen.memory) R.string.reading_trace_memory else R.string.reading_trace, letter.called), reading, turn, ready)
        Prose(form?.place.orEmpty(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (screen.forms.size > 1) Steps(at, screen.forms.size)
        val last = at == screen.forms.lastIndex
        if (screen.memory) {
            MemoryTrace(key, reading, known, onStep) { right ->
                if (!right) missed += key
                if (last) onTraced(missed.toList()) else index = at + 1
            }
        } else {
            GuidedTrace(key, reading, sounds, last) { if (last) onReady() else index = at + 1 }
        }
    }
}

/** Ce qu'on écrit : la lettre se dit à l'arrivée, puis chaque fois qu'on touche le haut-parleur. */
@Composable
private fun WritingTitle(letter: Letter, title: String, reading: Reading, turn: Any, ready: Boolean = true) {
    PlayOnArrival(turn, reading, listOf(letter.nameSound), ready)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        MiniSpeaker { reading.playName(letter) }
        Column(Modifier.weight(1f, fill = false)) {
            ScreenTitle(title, align = TextAlign.Start)
            Phonetic(letter.ipa, size = 16.sp, align = TextAlign.Start)
        }
    }
}

/** De petits traits de calame : où l'on en est. */
@Composable
private fun Steps(index: Int, count: Int) {
    val scheme = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(count) { i -> Canvas(Modifier.size(26.dp, 8.dp)) { calamStroke(0f, size.width - size.height * 0.44f, if (i <= index) scheme.primary else scheme.outline) } }
        }
    }
}

@Composable
private fun GuidedTrace(key: String, reading: Reading, sounds: List<String>, last: Boolean, onNext: () -> Unit) {
    val shape = reading.course.shapes.getValue(key)
    val scheme = MaterialTheme.colorScheme
    var round by remember(key) { mutableIntStateOf(0) }
    val state = remember(key, round) { TraceState(shape) }
    var demo by remember(key) { mutableIntStateOf(0) }
    val effects = LocalAppContainer.current.sounds
    val haptics = rememberHaptics()
    var complete by remember(key, round) { mutableStateOf(false) }
    LaunchedEffect(complete) {
        if (!complete) return@LaunchedEffect
        effects.play(SoundEffects.Effect.PAIR)
        haptics.success()
        delay(250)
        reading.playAll(sounds)
        delay(if (last) 0 else 1000)
        onNext()
    }
    Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(if (complete) 3.dp else 1.dp, if (complete) scheme.primary else scheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        TracePad(state, demo, onDone = { complete = true }, modifier = Modifier.fillMaxWidth().height(rememberPageHeight()))
    }
    val hint = when {
        complete -> R.string.reading_trace_done
        state.strokesDone -> R.string.reading_trace_dots
        else -> R.string.reading_trace_hint
    }
    Caption(stringResource(hint))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuietButton(onClick = {
            round++
            demo++
        }) { Text(stringResource(R.string.reading_trace_again)) }
        if (!complete) QuietButton(onClick = onNext) { Text(stringResource(R.string.reading_trace_skip)) }
    }
}

/** Une forme, sans modèle : l'app la vérifie. */
@Composable
private fun MemoryTrace(key: String, reading: Reading, known: Set<String>, onStep: (TraceStep?) -> Unit, onNext: (right: Boolean) -> Unit) {
    val shape = reading.course.shapes.getValue(key)
    val state = remember(key) { DrawingState() }
    val check = rememberInkCheck(state, key, reading, known)
    MemoryCard(state, shape)
    val verdict = state.verdict
    AnswerFeel(verdict.isRight())
    LaunchedEffect(key, state.empty, state.compared, verdict) {
        onStep(
            when (verdict) {
                null -> TraceStep(R.string.check, run = check).takeIf { !state.empty && !state.compared }
                is InkVerdict.Right -> TraceStep(R.string.continue_, verdict) { onNext(true) }
                is InkVerdict.Wrong -> TraceStep(R.string.continue_, verdict, mine = { onNext(true) }) { onNext(false) }
            },
        )
    }
}

/** Juste, faux, ou nul tant que le dessin n'est pas vérifié. */
fun InkVerdict?.isRight(): Boolean? = this?.let { it is InkVerdict.Right }

/** Le détail d'une correction : ce que l'app dit du dessin, et le dernier mot de l'élève si elle s'est trompée ([onMine]). */
@Composable
fun InkDetail(verdict: InkVerdict, onMine: (() -> Unit)?) {
    inkText(verdict)?.let { Prose(it, style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start) }
    if (onMine != null) QuietButton(onClick = onMine) { Text(stringResource(R.string.reading_ink_mine)) }
}

/** Ce qu'il y a à dire de ce dessin : ce qui manque, la lettre écrite à la place, ou un conseil pour la poser sur ses lignes. */
@Composable
fun inkText(verdict: InkVerdict): String? = when (verdict) {
    is InkVerdict.Right -> when (verdict.tip) {
        null -> null
        InkTip.ON_THE_LINE -> stringResource(R.string.reading_ink_on_line)
        InkTip.BELOW_THE_LINE -> stringResource(R.string.reading_ink_below_line)
        InkTip.TALLER -> stringResource(R.string.reading_ink_taller)
        InkTip.SMALLER -> stringResource(R.string.reading_ink_smaller)
    }
    is InkVerdict.Wrong -> when (verdict.fault) {
        InkFault.OTHER_LETTER -> stringResource(R.string.reading_ink_other, verdict.other!!.called)
        InkFault.OTHER_FORM -> stringResource(R.string.reading_ink_other_form, verdict.form!!.place.substringBefore(" :"))
        InkFault.MISSING_DOT -> counted(R.array.reading_ink_missing, verdict.dots)
        InkFault.EXTRA_DOT -> counted(R.array.reading_ink_extra, verdict.dots)
        InkFault.DOTS_ABOVE -> pluralStringResource(R.plurals.reading_ink_above, verdict.dots)
        InkFault.DOTS_INSIDE -> pluralStringResource(R.plurals.reading_ink_inside, verdict.dots)
        InkFault.DOTS_BELOW -> pluralStringResource(R.plurals.reading_ink_below, verdict.dots)
        InkFault.MISSING_PART -> stringResource(R.string.reading_ink_missing_part)
        InkFault.EXTRA_PART -> stringResource(R.string.reading_ink_extra_part)
        InkFault.SHAPE -> stringResource(R.string.reading_ink_shape)
    }
}

/** La phrase d'un point, de deux, ou de trois et plus. */
@Composable
private fun counted(texts: Int, dots: Int): String = stringArrayResource(texts).let { it[(dots - 1).coerceIn(it.indices)] }

/** La page lignée où l'on écrit de mémoire, et de quoi tout effacer. */
@Composable
fun MemoryCard(state: DrawingState, shape: LetterShape) {
    val scheme = MaterialTheme.colorScheme
    val right = state.verdict.isRight()
    val border = if (right == null) BorderStroke(1.dp, scheme.outlineVariant) else BorderStroke(3.dp, if (right) AppTheme.colors.correct else AppTheme.colors.wrong)
    // La correction monte du bas et prend de la place : la page reste en vue au-dessus d'elle.
    val visible = Modifier.keepVisible(state.verdict != null, LocalRoom.current)
    Surface(shape = CardShape, color = scheme.surface, border = border, modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().then(visible)) {
        MemoryPad(state, shape, Modifier.fillMaxWidth().height(rememberPageHeight()))
    }
    if (!state.compared) Box(Modifier.heightIn(min = 48.dp)) { if (!state.empty) QuietButton(onClick = { state.clear() }) { Text(stringResource(R.string.reading_trace_erase)) } }
}

/**
 * La hauteur de la page où l'on écrit : ses quatre lignes y tiennent, et la lettre reste assez grande pour un doigt. Un peu moins sur un petit
 * écran : les boutons du dessous restent en vue. Fixée à l'arrivée, elle ne bouge pas sous le dessin.
 */
@Composable
private fun rememberPageHeight(): Dp {
    val room = LocalRoom.current
    val texts = LocalDensity.current.fontScale
    return remember { (room - 150.dp - 122.dp * texts).coerceIn(230.dp, 310.dp) }
}

/**
 * Écrire la même forme plusieurs fois de suite. Le modèle est sous le doigt, puis s'efface ; chaque essai se range à côté des autres, de droite à gauche, comme une ligne d'écriture.
 * C'est de l'entraînement : rien n'est vérifié ni compté (demande de l'utilisateur, 30 décembre). [onStep] : le bas de l'écran.
 */
@Composable
fun WriteContent(screen: WriteScreen, reading: Reading, turn: Any, onStep: (TraceStep?) -> Unit, onWritten: () -> Unit) {
    val letter = reading.course.letter(screen.letter) ?: return
    val shape = reading.course.shapes.getValue(screen.form)
    val scheme = MaterialTheme.colorScheme
    val colors = AppTheme.colors
    val written = remember(turn) { mutableStateListOf<List<List<Offset>>>() }
    var page by remember(turn) { mutableStateOf(Size.Zero) }
    val state = remember(turn, written.size) { DrawingState() }
    // La ligne d'écriture reste en vue sous la page, même sur un petit écran.
    val height = (rememberPageHeight() - 40.dp).coerceAtLeast(196.dp)
    val last = written.size >= screen.times - 1
    LaunchedEffect(written.size, state.empty) {
        onStep(
            TraceStep(if (last) R.string.continue_ else R.string.reading_write_again, ready = !state.empty) {
                page = state.page
                written += state.strokes.toList()
                if (last) onWritten() else reading.play(letter.nameSound)
            },
        )
    }
    Lesson(14) {
        WritingTitle(letter, stringResource(R.string.reading_write, letter.called, stringArrayResource(R.array.reading_times).let { it[(screen.times - 1).coerceIn(it.indices)] }), reading, turn)
        Prose(letter.forms.firstOrNull { it.trace == screen.form }?.place.orEmpty(), style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
        Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            MemoryPad(state, shape, Modifier.fillMaxWidth().height(height), model = MODEL_FADES.getOrElse(written.size) { 0f })
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(screen.times) { i ->
                    val edge = if (i < written.size) BorderStroke(2.dp, scheme.primary) else if (i == written.size) BorderStroke(2.dp, colors.gold) else BorderStroke(1.dp, scheme.outlineVariant)
                    Surface(shape = RoundedCornerShape(12.dp), color = scheme.surface, border = edge, modifier = Modifier.weight(1f)) {
                        SmallPage(written.getOrNull(i), shape, page, Modifier.fillMaxWidth().height(58.dp))
                    }
                }
            }
        }
        // La place du bouton reste, même quand il n'y a rien à effacer : la page ne bouge pas.
        Box(Modifier.heightIn(min = 48.dp)) { if (!state.empty) QuietButton(onClick = { state.clear() }) { Text(stringResource(R.string.reading_trace_erase)) } }
    }
}

/**
 * Écrire au doigt un mot entier : on l'entend, on choisit la forme de chaque lettre, on l'attache ou non. Puis le modèle vient dessous, sur les mêmes
 * lignes, et l'élève dit s'il a bien écrit le mot. [above] : ce qui est déjà au-dessus, dans la place qui reste à l'écran.
 */
@Composable
fun WordContent(screen: WordScreen, reading: Reading, turn: Any, above: Dp, onStep: (TraceStep?) -> Unit, onJudged: (right: Boolean) -> Unit) {
    val word = reading.course.words.getValue(screen.word)
    val page = remember(word) { word.page() }
    val scheme = MaterialTheme.colorScheme
    val state = remember(turn) { DrawingState() }
    PlayOnArrival(turn, reading, screen.word)
    LaunchedEffect(state.empty, state.compared) {
        onStep(
            when {
                state.compared -> TraceStep(R.string.continue_, judge = onJudged)
                state.empty -> null
                else -> TraceStep(R.string.reading_compare) {
                    state.compared = true
                    reading.play(screen.word)
                }
            },
        )
    }
    val height = rememberPageHeight()
    val density = LocalDensity.current
    var title by remember { mutableStateOf(0.dp) }
    BoxWithConstraints(Modifier.fillMaxWidth().keepVisible(state.compared, LocalRoom.current), contentAlignment = Alignment.Center) {
        val model = wordHeight(word, minOf(maxWidth, 420.dp), height)
        // Comparer, c'est voir les deux pages à la fois : s'il le faut, elles rapetissent ensemble, puis le titre leur laisse sa place.
        val room = LocalRoom.current - above - 34.dp
        val beside = (room - title - 14.dp) / (height + model)
        val alone = state.compared && beside < 0.7f
        val scale = if (state.compared) (if (alone) room / (height + model) else beside).coerceIn(0.5f, 1f) else 1f
        Lesson(14) {
            if (!alone) {
                Row(Modifier.onSizeChanged { title = with(density) { it.height.toDp() } }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    MiniSpeaker { reading.play(screen.word) }
                    Column(Modifier.weight(1f, fill = false)) {
                        ScreenTitle(stringResource(R.string.reading_word), align = TextAlign.Start)
                        screen.fr?.let { Prose(it, style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant, align = TextAlign.Start) }
                    }
                }
            }
            val card = Modifier.shrunk(scale).widthIn(max = 420.dp).fillMaxWidth()
            Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(1.dp, scheme.outlineVariant), modifier = card) {
                MemoryPad(state, page, Modifier.fillMaxWidth().height(height), pen = 7.dp)
            }
            if (state.compared) {
                Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(2.dp, AppTheme.colors.gold), modifier = card) { RuledWord(word, Modifier.fillMaxWidth().height(model)) }
            } else {
                Box(Modifier.heightIn(min = 48.dp)) { if (!state.empty) QuietButton(onClick = { state.clear() }) { Text(stringResource(R.string.reading_trace_erase)) } }
            }
        }
    }
}

/** Montré plus petit, sans rien recomposer : ce qui a été dessiné garde ses proportions. */
private fun Modifier.shrunk(scale: Float) = if (scale == 1f) this else layout { measurable, constraints ->
    val whole = measurable.measure(constraints)
    layout((whole.width * scale).roundToInt(), (whole.height * scale).roundToInt()) {
        whole.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}

/** Le modèle d'un mot, à la même échelle que la page où on l'a écrit ([page] : sa hauteur). */
@Composable
private fun WordModel(word: WordShape, page: Dp) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        RuledWord(word, Modifier.fillMaxWidth().height(wordHeight(word, maxWidth, page)))
    }
}

/** Combien le modèle se voit, d'un essai au suivant ; aux derniers, on écrit de mémoire. */
private val MODEL_FADES = listOf(1f, 0.6f, 0.28f)

// ---------------------------------------------------------------- lire

/** Lire à voix haute, puis toucher pour vérifier ; le sens et l'image apparaissent alors. [onReady] : tout a été vérifié. */
@Composable
fun ReadContent(screen: ReadScreen, reading: Reading, onReady: () -> Unit) {
    var opened by remember(screen.id) { mutableStateOf(emptySet<Int>()) }
    LaunchedEffect(opened) { if (opened.size == screen.items.size) onReady() }
    Lesson {
        ScreenTitle(stringResource(R.string.reading_read))
        Prose(stringResource(R.string.reading_read_hint), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.widthIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            screen.items.forEachIndexed { i, item ->
                ReadCard(item, opened = i in opened) {
                    opened = opened + i
                    reading.play(item.sound ?: item.ar)
                }
            }
        }
    }
}

@Composable
private fun ReadCard(item: ReadItem, opened: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val phrase = ' ' in item.ar
    Surface(onClick = onClick, shape = CardShape, color = scheme.surface, border = BorderStroke(if (opened) 2.dp else 1.5.dp, if (opened) scheme.primary else scheme.outline), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            SpeakerGlyph(26.dp, body = Brand.Emerald, waves = AppTheme.colors.gold, description = stringResource(R.string.listen))
            Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Script(item.ar, if (phrase) 32.sp else 46.sp)
                AnimatedVisibility(opened && item.fr != null, enter = expandVertically() + fadeIn()) {
                    Prose(item.fr.orEmpty(), Modifier.padding(bottom = 6.dp), style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
                }
            }
            Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                when {
                    opened && item.icon != null -> ContentIcon(item.icon, size = 50.dp)
                    opened -> Box(Modifier.size(26.dp).background(scheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
                    }
                    else -> Box(Modifier.size(26.dp).border(2.dp, scheme.outline, CircleShape))
                }
            }
        }
    }
}
