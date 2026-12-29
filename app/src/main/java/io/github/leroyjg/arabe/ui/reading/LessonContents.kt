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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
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
            // De droite à gauche, comme on lit ; un exemple seul reste au milieu, quatre se mettent deux par deux.
            is ShowBlock -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val columns = if (block.items.size == 4) 2 else block.items.size
                block.items.chunked(columns).forEach { row ->
                    EvenRow(12.dp, columns = columns, modifier = Modifier.widthIn(max = if (columns == 1) 220.dp else 420.dp)) {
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
        "orpheline" -> OrphanFigure()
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
    PlayOnArrival(turn, reading, letter.nameSound, screen.syllables.first())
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

@Composable
fun MouthContent(screen: MouthScreen, reading: Reading, turn: Any) {
    PlayOnArrival(turn, reading, *screen.sounds.take(1).toTypedArray())
    Lesson {
        ScreenTitle(screen.title)
        MouthCard(reading, screen.letters, sounds = screen.sounds)
        Column(Modifier.widthIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            screen.steps.forEach { step ->
                Row {
                    CalamDot(AppTheme.colors.gold, Modifier.padding(top = 9.dp), size = 10.dp)
                    Spacer(Modifier.width(10.dp))
                    Prose(step, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start)
                }
            }
        }
        screen.tryIt?.let { TryIt(it) }
    }
}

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
 * Le bas de l'écran pendant qu'on trace de mémoire : « Vérifier » si [check], sinon « Continuer » ; avec un [verdict], la correction. [mine] : l'app
 * a compté faux un dessin que l'élève trouve bon.
 */
class TraceStep(val check: Boolean, val verdict: InkVerdict? = null, val mine: (() -> Unit)? = null, val run: () -> Unit)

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
    val sound = letter.soundOf(form)
    Lesson(14) {
        // De mémoire, on ne donne que le nom : la lettre écrite serait déjà le modèle.
        WritingTitle(letter, if (screen.memory) R.string.reading_trace_memory else R.string.reading_trace, reading, turn)
        Prose(form?.place.orEmpty(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (screen.forms.size > 1) Steps(at, screen.forms.size)
        val last = at == screen.forms.lastIndex
        if (screen.memory) {
            MemoryTrace(key, reading, known, onStep) { right ->
                if (!right) missed += key
                if (last) onTraced(missed.toList()) else index = at + 1
            }
        } else {
            GuidedTrace(key, reading, sound, last) { if (last) onReady() else index = at + 1 }
        }
    }
}

/** Ce qu'on écrit : la lettre se dit à l'arrivée, puis chaque fois qu'on touche le haut-parleur. */
@Composable
private fun WritingTitle(letter: Letter, title: Int, reading: Reading, turn: Any) {
    PlayOnArrival(turn, reading, letter.nameSound)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        MiniSpeaker { reading.playName(letter) }
        Column(Modifier.weight(1f, fill = false)) {
            ScreenTitle(stringResource(title, letter.called), align = TextAlign.Start)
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
private fun GuidedTrace(key: String, reading: Reading, sound: String?, last: Boolean, onNext: () -> Unit) {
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
        sound?.let { reading.play(it) }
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

/** Une forme, sans modèle : l'app la vérifie. Quand elle hésite, elle ne compte rien : l'élève compare, et recommence s'il veut. */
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
                null -> TraceStep(check = true, run = check).takeIf { !state.empty && !state.compared }
                is InkVerdict.Right -> TraceStep(check = false, verdict) { onNext(true) }
                is InkVerdict.Wrong -> TraceStep(check = false, verdict, mine = { onNext(true) }) { onNext(false) }
                InkVerdict.Unsure -> TraceStep(check = false) { onNext(true) }
            },
        )
    }
    if (verdict == InkVerdict.Unsure) {
        Caption(stringResource(R.string.reading_trace_compared))
        QuietButton(onClick = { state.clear() }) { Text(stringResource(R.string.reading_trace_retry)) }
    }
}

/** Juste, faux, ou nul si l'app laisse l'élève juger. */
fun InkVerdict?.isRight(): Boolean? = when (this) {
    is InkVerdict.Right -> true
    is InkVerdict.Wrong -> false
    InkVerdict.Unsure, null -> null
}

/** Le détail d'une correction : ce que l'app dit du dessin, et le dernier mot de l'élève si elle s'est trompée ([onMine]). */
@Composable
fun InkDetail(verdict: InkVerdict, onMine: (() -> Unit)?) {
    inkText(verdict)?.let { Prose(it, style = MaterialTheme.typography.bodyLarge, align = TextAlign.Start) }
    if (onMine != null) QuietButton(onClick = onMine) { Text(stringResource(R.string.reading_ink_mine)) }
}

/** Ce qu'il y a à dire de ce dessin : ce qui manque, la lettre écrite à la place, ou un conseil pour la poser sur ses lignes. */
@Composable
fun inkText(verdict: InkVerdict): String? = when (verdict) {
    InkVerdict.Unsure -> stringResource(R.string.reading_trace_compared)
    is InkVerdict.Right -> when (verdict.tip) {
        null -> null
        InkTip.ON_THE_LINE -> stringResource(R.string.reading_ink_on_line)
        InkTip.BELOW_THE_LINE -> stringResource(R.string.reading_ink_below_line)
        InkTip.TALLER -> stringResource(R.string.reading_ink_taller)
        InkTip.SMALLER -> stringResource(R.string.reading_ink_smaller)
    }
    is InkVerdict.Wrong -> when (verdict.fault) {
        InkFault.OTHER_LETTER -> stringResource(R.string.reading_ink_other, verdict.other!!.called)
        InkFault.MISSING_DOT -> counted(R.array.reading_ink_missing, verdict.dots)
        InkFault.EXTRA_DOT -> counted(R.array.reading_ink_extra, verdict.dots)
        InkFault.DOTS_ABOVE -> pluralStringResource(R.plurals.reading_ink_above, verdict.dots)
        InkFault.DOTS_INSIDE -> pluralStringResource(R.plurals.reading_ink_inside, verdict.dots)
        InkFault.DOTS_BELOW -> pluralStringResource(R.plurals.reading_ink_below, verdict.dots)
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
 * Écrire la même lettre plusieurs fois de suite. Le modèle est sous le doigt, puis s'efface ; chaque essai fini se range à côté des autres, de
 * droite à gauche, comme une ligne d'écriture. Rien n'est noté : on compare soi-même.
 */
@Composable
fun WriteContent(screen: WriteScreen, reading: Reading, turn: Any, onReady: () -> Unit, onSkip: () -> Unit) {
    val letter = reading.course.letter(screen.letter) ?: return
    val shape = reading.course.shapes.getValue(screen.form)
    val scheme = MaterialTheme.colorScheme
    val written = remember(turn) { mutableStateListOf<List<List<Offset>>>() }
    var page by remember(turn) { mutableStateOf(Size.Zero) }
    val state = remember(turn, written.size) { DrawingState() }
    val over = written.size == screen.times
    val height = rememberPageHeight()
    Lesson(14) {
        WritingTitle(letter, R.string.reading_write, reading, turn)
        Surface(shape = CardShape, color = scheme.surface, border = BorderStroke(if (over) 3.dp else 1.dp, if (over) scheme.primary else scheme.outlineVariant), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            if (over) RuledLetter(shape, Modifier.fillMaxWidth().height(height), color = scheme.primary)
            else MemoryPad(state, shape, Modifier.fillMaxWidth().height(height), model = MODEL_FADES.getOrElse(written.size) { 0f })
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(screen.times) { i ->
                    val here = i == written.size
                    Surface(shape = RoundedCornerShape(12.dp), color = scheme.surface, border = BorderStroke(if (here) 2.dp else 1.dp, if (here) AppTheme.colors.gold else scheme.outlineVariant), modifier = Modifier.weight(1f)) {
                        SmallPage(written.getOrNull(i), shape, page, Modifier.fillMaxWidth().height(58.dp))
                    }
                }
            }
        }
        // La place des boutons reste, même quand il n'y en a plus : la page ne bouge pas.
        Row(Modifier.heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                over -> Unit
                state.empty -> QuietButton(onClick = onSkip) { Text(stringResource(R.string.reading_trace_skip)) }
                else -> {
                    QuietButton(onClick = { state.clear() }) { Text(stringResource(R.string.reading_trace_erase)) }
                    QuietButton(onClick = {
                        page = state.page
                        written += state.strokes.toList()
                        reading.play(letter.nameSound)
                        if (written.size == screen.times) onReady()
                    }) { Text(stringResource(if (written.size >= screen.times - 1) R.string.reading_write_last else R.string.reading_write_again)) }
                }
            }
        }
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
