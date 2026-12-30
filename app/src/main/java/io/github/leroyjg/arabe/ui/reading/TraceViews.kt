@file:OptIn(ExperimentalComposeUiApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.reading.InkPoint
import io.github.leroyjg.arabe.reading.InkVerdict
import io.github.leroyjg.arabe.reading.LetterShape
import io.github.leroyjg.arabe.reading.PenPath
import io.github.leroyjg.arabe.reading.PenPoint
import io.github.leroyjg.arabe.reading.Ruling
import io.github.leroyjg.arabe.reading.TraceFollower
import io.github.leroyjg.arabe.reading.WordShape
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Tracer une lettre : le modèle s'écrit d'abord tout seul, puis le doigt suit. Un point de départ, des flèches sur la suite du geste,
 * et l'encre qui n'avance que dans le bon sens (TraceFollower).
 */

/** Où la lettre est posée dans la zone de dessin : son échelle et son décalage. */
internal class Placement(val scale: Float, val dx: Float, val dy: Float) {
    fun onScreen(x: Float, y: Float) = Offset(x * scale + dx, y * scale + dy)
    fun onLetter(p: Offset) = Offset((p.x - dx) / scale, (p.y - dy) / scale)
}

/** La lettre à sa place sur les lignes du cahier, à la même échelle que les autres tant qu'elle tient dans la page. */
private fun ruled(shape: LetterShape, area: Size, margin: Float): Placement {
    val (left, top, width, height) = shape.frame
    val above = maxOf(-top.toFloat(), -Ruling.TOP)
    // Plus haute que la ligne du haut (une hamza sur un alif), elle n'a pas besoin de celle des queues.
    val below = maxOf((top + height).toFloat(), if (above > -Ruling.TOP * 1.1f) 0f else Ruling.TAILS)
    val scale = min((area.width - 2 * margin) / width, (area.height - 2 * margin) / (above + below))
    return Placement(scale, (area.width - width * scale) / 2 - left * scale, (area.height - (above + below) * scale) / 2 + above * scale)
}

private fun placement(shape: LetterShape, area: Size, margin: Float, largest: Float): Placement {
    val (left, top, width, height) = shape.frame
    val scale = min(min((area.width - 2 * margin) / width, (area.height - 2 * margin) / height), largest)
    return Placement(scale, (area.width - width * scale) / 2 - left * scale, (area.height - height * scale) / 2 - top * scale)
}

/** La lettre entière sur ses lignes ; ou, à mesure que [zoom] va vers 1, le petit signe [mark] en grand (la hamza d'un alif). */
internal fun Density.page(shape: LetterShape, area: Size, mark: PenPath?, zoom: Float): Placement {
    val whole = ruled(shape, area, MARGIN.dp.toPx())
    if (mark == null || zoom <= 0f) return whole
    val (left, top, width, height) = mark.frame
    val x = left + width / 2
    val y = top + height / 2
    val scale = whole.scale * (markScale(mark) / whole.scale).pow(zoom)
    val from = whole.onScreen(x, y)
    val centre = Offset(from.x + (area.width / 2 - from.x) * zoom, from.y + (area.height / 2 - from.y) * zoom)
    return Placement(scale, centre.x - x * scale, centre.y - y * scale)
}

private fun Density.markScale(mark: PenPath): Float = min(130.dp.toPx() / maxOf(mark.frame[2], mark.frame[3]), 0.72.dp.toPx())

/** Un trait posé après le corps, trop petit pour un doigt dans la lettre entière : on s'en approche. */
internal fun Density.isMark(shape: LetterShape, paths: List<PenPath>, index: Int, area: Size): Boolean {
    val scale = page(shape, area, null, 0f).scale
    return index > 0 && paths[index].frame.let { maxOf(it[2], it[3]) } * scale < 95.dp.toPx() && markScale(paths[index]) > scale * 1.2f
}

/** Le blanc autour des lignes, en dp. */
private const val MARGIN = 14

/** L'échelle habituelle d'une lettre sur ses lignes, en dp par unité de la police ; mesurée dès que le doigt se pose. */
private const val USUAL_SCALE = 0.3f

/** Le doigt est large : l'écart permis, en dp, quelle que soit la taille de la lettre. */
private const val FINGER = 25

/** La lettre en grand, sans rien à faire ; [dots] : la couleur de ses points, pour les faire remarquer. */
@Composable
fun LetterDrawing(shape: LetterShape, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface, dots: Color? = null) {
    val outline = remember(shape) { parse(shape.outline) }
    Canvas(modifier) {
        val at = placement(shape, size, 6.dp.toPx(), 0.6.dp.toPx())
        placed(at) {
            drawPath(outline, color)
            if (dots != null) clipPath(outline) { shape.dots.forEach { drawCircle(dots, it[2] * 1.3f, Offset(it[0].toFloat(), it[1].toFloat())) } }
        }
    }
}

/** Les lignes du cahier, d'un bord à l'autre de la page ; celle où l'on écrit est la plus marquée. */
private fun DrawScope.ruling(at: Placement, ink: Color) {
    for (line in Ruling.LINES) {
        val y = at.onScreen(0f, line).y
        val base = line == Ruling.BASE
        if (y in 0f..size.height) drawLine(ink, Offset(0f, y), Offset(size.width, y), if (base) 2.dp.toPx() else 1.dp.toPx(), alpha = if (base) 0.75f else 0.3f)
    }
}

/** La lettre sur les lignes du cahier, sans rien à faire : à sa vraie hauteur, et sous la ligne si elle y descend. */
@Composable
fun RuledLetter(shape: LetterShape, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface) {
    val outline = remember(shape) { parse(shape.outline) }
    val lines = AppTheme.colors.grammar
    Canvas(modifier) {
        val at = ruled(shape, size, 10.dp.toPx())
        ruling(at, lines)
        placed(at) { drawPath(outline, color) }
    }
}

/** Un mot sur ses lignes, une lettre sur deux d'une autre couleur : on voit la forme de chacune, et où elle s'attache. */
@Composable
fun RuledWord(word: WordShape, modifier: Modifier = Modifier) {
    val page = remember(word) { word.page() }
    val even = remember(word) { parse(word.letter) }
    val odd = remember(word) { parse(word.rest) }
    val signs = remember(word) { parse(word.signs) }
    val lines = AppTheme.colors.grammar
    val scheme = MaterialTheme.colorScheme
    Canvas(modifier) {
        val at = ruled(page, size, 10.dp.toPx())
        ruling(at, lines)
        placed(at) {
            drawPath(signs, scheme.onSurfaceVariant, alpha = 0.55f)
            drawPath(even, scheme.primary)
            drawPath(odd, Brand.GoldDeep)
        }
    }
}

/** La hauteur qu'il faut pour montrer [word] à la même échelle que sur une page de cette largeur et de cette hauteur. */
fun wordHeight(word: WordShape, width: Dp, page: Dp): Dp {
    val (_, top, wide, tall) = word.frame
    val lines = maxOf(-top.toFloat(), -Ruling.TOP) + maxOf((top + tall).toFloat(), Ruling.TAILS)
    val scale = min((width - (2 * MARGIN).dp).value / wide, (page - (2 * MARGIN).dp).value / lines)
    return (lines * scale + 20f).dp
}

/** La page où un mot s'écrit : ses lignes, et rien d'autre. */
fun WordShape.page() = LetterShape(outline = "", frame = frame, strokes = emptyList())

private inline fun DrawScope.placed(at: Placement, crossinline draw: DrawScope.() -> Unit) = withTransform({
    translate(at.dx, at.dy)
    scale(at.scale, at.scale, pivot = Offset.Zero)
}) { draw() }

/** Des lettres côte à côte sur les mêmes lignes, de droite à gauche. */
@Composable
fun RuledLine(shapes: List<LetterShape>, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val outlines = remember(shapes) { shapes.map { parse(it.outline) } }
    val lines = AppTheme.colors.grammar
    Canvas(modifier) {
        val margin = 12.dp.toPx()
        val above = shapes.maxOf { -it.frame[1] }.toFloat().coerceAtLeast(-Ruling.TOP)
        val below = shapes.maxOf { it.frame[1] + it.frame[3] }.toFloat().coerceAtLeast(Ruling.TAILS)
        val wide = shapes.sumOf { it.frame[2] } + LETTER_GAP * (shapes.size - 1)
        val scale = min((size.height - 2 * margin) / (above + below), (size.width - 4 * margin) / wide)
        val y = (size.height - (above + below) * scale) / 2 + above * scale
        ruling(Placement(scale, 0f, y), lines)
        var right = (size.width + wide * scale) / 2
        shapes.forEachIndexed { i, shape ->
            val left = right - shape.frame[2] * scale
            placed(Placement(scale, left - shape.frame[0] * scale, y)) { drawPath(outlines[i], color) }
            right = left - LETTER_GAP * scale
        }
    }
}

/** Le blanc entre deux lettres seules, en unités de la police. */
private const val LETTER_GAP = 190

/** L'encre posée le long d'un trait, jusqu'à la distance [until] : la largeur de la plume suit la lettre. */
private fun DrawScope.ink(path: PenPath, until: Float, color: Color) {
    var s = 0f
    while (s < until) {
        val p = path.point(s)
        drawCircle(color, p.radius * 1.22f, Offset(p.x, p.y))
        s += INK_STEP
    }
    val p = path.point(until)
    drawCircle(color, p.radius * 1.22f, Offset(p.x, p.y))
}

private const val INK_STEP = 6f

/** L'état d'une lettre en train d'être tracée. */
@Stable
class TraceState(val shape: LetterShape) {
    internal val follower = TraceFollower(shape, FINGER / USUAL_SCALE)

    /** Le trait à faire. */
    internal var stroke by mutableIntStateOf(0)
        private set

    /** Change à chaque avancée : redessine. */
    internal var version by mutableIntStateOf(0)
        private set
    var done by mutableStateOf(false)
        private set

    /** Les traits sont écrits : il ne reste que les points. */
    var strokesDone by mutableStateOf(false)
        private set

    /** L'élève a commencé : la démonstration s'efface. */
    var started by mutableStateOf(false)
        internal set

    internal fun changed() {
        version++
        stroke = follower.stroke
        strokesDone = follower.strokesDone
        done = follower.done
    }
}

/** Une lettre à suivre du doigt. [demo] : change pour revoir le geste. [onDone] : tout est tracé, points compris. */
@Composable
fun TracePad(state: TraceState, demo: Int, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val shape = state.shape
    val outline = remember(shape) { parse(shape.outline) }
    val scheme = MaterialTheme.colorScheme
    val dark = AppTheme.colors.dark
    val lines = AppTheme.colors.grammar
    val finished by rememberUpdatedState(onDone)

    // La démonstration : la plume parcourt tous les traits, puis pose les points.
    val paths = state.follower.paths
    val total = remember(state) { paths.sumOf { it.length.toDouble() }.toFloat() + state.follower.dots.size * DOT_LENGTH }
    val pen = remember(state) { Animatable(0f) }
    LaunchedEffect(state, demo) {
        if (state.started && demo == 0) return@LaunchedEffect
        pen.snapTo(0f)
        pen.animateTo(total, tween((400 + total * 1.7f).toInt(), delayMillis = 350, easing = LinearEasing))
    }
    val playing = !state.started && pen.value < total

    // La hamza d'un alif, le petit signe du kāf : quand vient leur tour, la page s'approche d'eux, puis recule.
    var area by remember { mutableStateOf(Size.Zero) }
    val density = LocalDensity.current
    val index by remember(state) { derivedStateOf { if (state.started) state.stroke else if (pen.value < total) strokeAt(paths, pen.value) else 0 } }
    val near = index in paths.indices && area != Size.Zero && density.isMark(shape, paths, index, area)
    var mark by remember(state) { mutableStateOf<PenPath?>(null) }
    val zoom = remember(state) { Animatable(0f) }
    LaunchedEffect(near, index) {
        if (near) mark = paths[index]
        zoom.animateTo(if (near) 1f else 0f, tween(450))
    }

    val beat by rememberInfiniteTransition(label = "départ").animateFloat(0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Restart), label = "départ")
    LaunchedEffect(state.done) { if (state.done) finished() }
    val zone = stringResource(R.string.reading_trace_zone)

    Canvas(
        modifier.semantics { contentDescription = zone }.onSizeChanged { area = Size(it.width.toFloat(), it.height.toFloat()) }.pointerInput(state) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                state.started = true
                val at = page(shape, area, mark, zoom.value)
                state.follower.tolerance = FINGER.dp.toPx() / at.scale
                val from = at.onLetter(down.position)
                val writing = state.follower.down(from.x, from.y)
                state.changed()
                // Parti du bon endroit, le doigt écrit et l'écran ne défile pas ; ailleurs, il fait défiler la page.
                if (!writing) return@awaitEachGesture
                down.consume()
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    change.consume()
                    if (!change.pressed) break
                    // Les positions intermédiaires d'un geste rapide comptent aussi.
                    val points = change.historical.map { it.position } + change.position
                    var moved = false
                    points.forEach { p -> at.onLetter(p).let { if (state.follower.move(it.x, it.y)) moved = true } }
                    if (moved) state.changed()
                }
                state.follower.up()
            }
        },
    ) {
        state.version // redessine quand l'encre avance
        val at = page(shape, size, mark, zoom.value)
        val unit = 1f / at.scale
        val f = state.follower
        ruling(at, lines)
        placed(at) {
            drawPath(outline, if (dark) scheme.surfaceContainerHighest else scheme.surfaceVariant)
            clipPath(outline) {
                if (playing) {
                    var rest = pen.value
                    for (p in paths) {
                        if (rest <= 0f) break
                        ink(p, min(rest, p.length), Brand.Gold)
                        rest -= p.length
                    }
                    f.dots.forEachIndexed { i, d -> if (rest > (i + 0.5f) * DOT_LENGTH) drawCircle(Brand.Gold, d.radius * 1.3f, Offset(d.x, d.y)) }
                } else {
                    val color = scheme.primary
                    paths.forEachIndexed { i, p -> if (i < f.stroke) ink(p, p.length, color) else if (i == f.stroke && f.reached > 0f) ink(p, f.reached, color) }
                    f.placed.forEach { i -> f.dots[i].let { drawCircle(color, it.radius * 1.3f, Offset(it.x, it.y)) } }
                }
            }
            if (playing) {
                penAt(paths, pen.value)?.let { p -> calamDot(Offset(p.x, p.y), 13.dp.toPx() * unit, scheme.primary) }
            } else if (!f.strokesDone) {
                guide(paths[f.stroke], f.reached, unit, beat, scheme.primary, scheme.onPrimary)
            } else if (!f.done) {
                // Il ne reste que les points : on les touche.
                f.dots.forEachIndexed { i, d ->
                    if (i !in f.placed) {
                        drawCircle(Brand.GoldDeep, (d.radius + 8.dp.toPx() * unit * (0.4f + beat)), Offset(d.x, d.y), alpha = 1f - beat, style = Stroke(3.dp.toPx() * unit))
                        calamDot(Offset(d.x, d.y), d.radius * 0.45f, Brand.GoldDeep)
                    }
                }
            }
        }
    }
}

/** La longueur de geste comptée pour poser un point, dans la démonstration. */
private const val DOT_LENGTH = 170f

/** Le trait que la démonstration écrit à cette [distance]. */
private fun strokeAt(paths: List<PenPath>, distance: Float): Int {
    var rest = distance
    paths.forEachIndexed { i, p ->
        if (rest <= p.length) return i
        rest -= p.length
    }
    return paths.size
}

private fun penAt(paths: List<PenPath>, distance: Float): PenPoint? {
    var rest = distance
    for (p in paths) {
        if (rest <= p.length) return p.point(rest)
        rest -= p.length
    }
    return null
}

/**
 * La suite du geste : le point de départ, qui bat, et des flèches jusqu'au prochain demi-tour (pas plus loin : au-delà, elles se
 * croiseraient). Une petite plume file devant pour montrer le sens.
 */
private fun DrawScope.guide(path: PenPath, from: Float, unit: Float, beat: Float, color: Color, onColor: Color) {
    val dp = 1.dp.toPx() * unit
    val stop = min(path.nextStop(from), from + 190.dp.toPx() * unit)
    // Des pointillés au milieu du trait.
    var s = from + 14 * dp
    while (s < stop) {
        val p = path.point(s)
        drawCircle(color, 1.7f * dp, Offset(p.x, p.y), alpha = 0.55f)
        s += 9 * dp
    }
    // Des flèches espacées de 40 dp environ, la dernière tout près du but.
    val first = from + 32 * dp
    val last = stop - 6 * dp
    val count = ((last - first) / (40 * dp)).roundToInt().coerceAtLeast(0)
    if (last > from + 24 * dp) for (i in 0..count) arrow(path, if (count == 0) last else first + (last - first) * i / count, 8.5f * dp, color)
    val start = path.point(from).let { Offset(it.x, it.y) }
    drawCircle(color, (13 + 13 * beat) * dp, start, alpha = 0.35f * (1f - beat))
    drawCircle(color, 12.5f * dp, start)
    // Le sens du départ, en blanc dans le point.
    val next = path.point(from + 18 * dp)
    chevron(start, atan2(next.y - start.y, next.x - start.x), 6.5f * dp, 2.8f * dp, onColor)
}

private fun DrawScope.arrow(path: PenPath, s: Float, size: Float, color: Color) {
    val a = path.point(s - size * 0.6f)
    val b = path.point(s + size * 0.6f)
    chevron(Offset(b.x, b.y), atan2(b.y - a.y, b.x - a.x), size, size * 0.38f, color)
}

private fun DrawScope.chevron(tip: Offset, angle: Float, size: Float, width: Float, color: Color) {
    val wing = { turn: Float -> Offset(tip.x - size * cos(angle + turn), tip.y - size * sin(angle + turn)) }
    val path = Path().apply {
        val centre = Offset(cos(angle), sin(angle)) * (size * 0.35f)
        (wing(0.72f) + centre).let { moveTo(it.x, it.y) }
        (tip + centre).let { lineTo(it.x, it.y) }
        (wing(-0.72f) + centre).let { lineTo(it.x, it.y) }
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Le dessin libre de l'élève : ses traits, et la comparaison avec le modèle. */
@Stable
class DrawingState {
    internal val strokes = mutableStateListOf<List<Offset>>()
    internal val current = mutableStateListOf<Offset>()

    /** La taille de la page où l'on dessine. */
    internal var page by mutableStateOf(Size.Zero)

    /** Le modèle vient se poser sur le dessin. */
    var compared by mutableStateOf(false)

    /** L'app lit le dessin : on n'y touche plus. */
    internal var busy by mutableStateOf(false)

    /** De combien déplacer le modèle pour qu'il tombe sur la lettre ; nul, il se met au milieu du dessin. */
    internal var shift: Float? = null

    /** Ce que l'app pense du dessin ; nul tant qu'il n'est pas vérifié. */
    var verdict by mutableStateOf<InkVerdict?>(null)
        internal set
    val empty: Boolean get() = strokes.isEmpty() && current.isEmpty()

    fun clear() {
        strokes.clear()
        current.clear()
        compared = false
        verdict = null
        shift = null
    }

    /** Le dessin, mesuré sur les lignes comme les lettres du cours. */
    internal fun ink(shape: LetterShape, density: Density): List<List<InkPoint>> {
        val at = ruled(shape, page, with(density) { MARGIN.dp.toPx() })
        return strokes.map { s -> s.map { p -> at.onLetter(p).let { InkPoint(it.x, it.y) } } }
    }
}

/** De quoi vérifier ce dessin : le calcul se fait en arrière-plan, puis le modèle vient se poser dessus. [known] : les lettres déjà vues. */
@Composable
fun rememberInkCheck(state: DrawingState, key: String, reading: Reading, known: Set<String>): () -> Unit {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shape = reading.course.shapes.getValue(key)
    // Ses modèles se préparent pendant qu'on écrit : la toute première vérification ne fait pas attendre.
    LaunchedEffect(reading) { withContext(Dispatchers.Default) { reading.handwriting } }
    return {
        if (!state.empty && !state.compared && !state.busy) {
            state.busy = true
            val ink = state.ink(shape, density)
            scope.launch {
                val read = withContext(Dispatchers.Default) { reading.handwriting.read(key, ink, known) }
                state.shift = read.shift
                state.verdict = read.verdict
                state.compared = true
                state.busy = false
            }
        }
    }
}

/**
 * Une page lignée où écrire [shape] librement. [model] : combien le modèle se voit sous le doigt, de 1 à 0. Une fois comparé, il revient en
 * doré, à sa place sur les lignes, au-dessus du dessin.
 */
@Composable
fun MemoryPad(state: DrawingState, shape: LetterShape, modifier: Modifier = Modifier, model: Float = 0f, pen: Dp = 11.dp) {
    val outline = remember(shape) { parse(shape.outline) }
    val scheme = MaterialTheme.colorScheme
    val lines = AppTheme.colors.grammar
    val pale = if (AppTheme.colors.dark) scheme.surfaceContainerHighest else scheme.surfaceVariant
    val show = remember(state) { Animatable(0f) }
    LaunchedEffect(state.compared) { if (state.compared) show.animateTo(1f, tween(450)) else show.snapTo(0f) }
    val zone = stringResource(R.string.reading_trace_zone)
    Box(modifier.semantics { contentDescription = zone }) {
        Canvas(
            Modifier.fillMaxSize().onSizeChanged { state.page = Size(it.width.toFloat(), it.height.toFloat()) }.pointerInput(state) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    if (state.compared || state.busy) return@awaitEachGesture
                    state.current += down.position
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (!change.pressed) break
                        change.historical.forEach { state.current += it.position }
                        state.current += change.position
                    }
                    state.strokes += state.current.toList()
                    state.current.clear()
                }
            },
        ) {
            val at = ruled(shape, size, MARGIN.dp.toPx())
            ruling(at, lines)
            if (model > 0f) placed(at) { drawPath(outline, pale, alpha = model) }
            (state.strokes + listOf(state.current.toList())).forEach { stroke(it, scheme.primary, pen.toPx()) }
            if (state.compared) {
                // À gauche ou à droite, peu importe : le modèle vient sur la lettre. En hauteur, ce sont les lignes qui commandent.
                val (left, _, width, _) = shape.frame
                val from = at.onScreen(left.toFloat(), 0f).x
                val to = (state.shift?.let { from + it * at.scale } ?: (bounds(state.strokes.flatten()).center.x - width * at.scale / 2)).coerceIn(0f, size.width - width * at.scale)
                placed(Placement(at.scale, at.dx + to - from, at.dy)) {
                    drawPath(outline, Brand.Gold, alpha = 0.42f * show.value)
                    drawPath(outline, Brand.GoldDeep, alpha = show.value, style = Stroke(2.5.dp.toPx() / at.scale, join = StrokeJoin.Round))
                }
            }
        }
    }
}

/** Une page déjà écrite, en petit ; vide, elle attend. [page] : la taille de la page où [strokes] ont été dessinés. */
@Composable
fun SmallPage(strokes: List<List<Offset>>?, shape: LetterShape, page: Size, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val lines = AppTheme.colors.grammar
    Canvas(modifier) {
        if (page == Size.Zero || strokes == null) return@Canvas ruling(ruled(shape, size, 4.dp.toPx()), lines)
        val scale = size.height / page.height
        val whole = page.let { ruled(shape, it, MARGIN.dp.toPx()) }
        ruling(Placement(whole.scale * scale, 0f, whole.dy * scale), lines)
        // Seulement le milieu de la page, là où est la lettre.
        val shift = size.width / 2 - bounds(strokes.flatten()).center.x * scale
        strokes.forEach { s -> stroke(s.map { Offset(it.x * scale + shift, it.y * scale) }, color, width = 11.dp.toPx() * scale * 1.35f) }
    }
}

private fun DrawScope.stroke(points: List<Offset>, color: Color, width: Float = 11.dp.toPx()) {
    when (points.size) {
        0 -> return
        // Un simple appui : un point de calame.
        1, 2 -> calamDot(points[0], width * 0.8f, color)
        else -> {
            val path = Path().apply {
                moveTo(points[0].x, points[0].y)
                for (i in 1 until points.size - 1) quadraticTo(points[i].x, points[i].y, (points[i].x + points[i + 1].x) / 2, (points[i].y + points[i + 1].y) / 2)
                lineTo(points.last().x, points.last().y)
            }
            drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private fun bounds(points: List<Offset>): Rect =
    if (points.isEmpty()) Rect.Zero else Rect(points.minOf { it.x }, points.minOf { it.y }, points.maxOf { it.x }, points.maxOf { it.y })
