@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.reading

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.reading.Mouth
import io.github.leroyjg.arabe.reading.MouthGesture
import io.github.leroyjg.arabe.reading.MouthPosition
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay

/*
 * La bouche en coupe : un profil, la langue qui bouge, l'air qui passe ou qui s'arrête, la gorge qui vibre. Tout le dessin vient de
 * `tools/lire/bouche.py` ; ici, on ne fait que l'animer.
 */

/** Les couleurs du dessin, les mêmes de jour et de nuit : le corps, l'os, la chair, la langue. */
private object Flesh {
    val skin = Color(0xFFE8C6A2)
    val pale = Color(0xFFF3DFC6)
    val bone = Color(0xFFF6E9D6)
    val soft = Color(0xFFD98E7A)
    val lip = Color(0xFFC97868)
    val tongue = Color(0xFFC4533F)
    val toothEdge = Color(0xFFC9B69B)
    val air = Color(0xFF2F6DA8)
    val ink = Color(0xFF7A5A38)
}

private class MouthPaths(mouth: Mouth) {
    private val fixed = mouth.fixed.mapValues { parse(it.value) }
    fun of(name: String): Path = fixed.getValue(name)
}

private typealias Points = List<List<Int>>

private fun mix(a: Points, b: Points, t: Float): List<Offset> =
    a.indices.map { i -> Offset(a[i][0] + (b[i][0] - a[i][0]) * t, a[i][1] + (b[i][1] - a[i][1]) * t) }

/** Courbe lisse par tous les points (Catmull-Rom), fermée ou non. */
private fun curve(p: List<Offset>, closed: Boolean): Path = Path().apply {
    val n = p.size
    val at = { i: Int -> if (closed) p[((i % n) + n) % n] else p[i.coerceIn(0, n - 1)] }
    moveTo(p[0].x, p[0].y)
    for (i in 0 until if (closed) n else n - 1) {
        val c1 = at(i) + (at(i + 1) - at(i - 1)) / 6f
        val c2 = at(i + 1) - (at(i + 2) - at(i)) / 6f
        cubicTo(c1.x, c1.y, c2.x, c2.y, at(i + 1).x, at(i + 1).y)
    }
    if (closed) close()
}

/**
 * La bouche en coupe, dans la position de [letter] (clé de [Mouth.letters]). À l'arrivée, la langue part du repos et se place ; un appui
 * recommence.
 */
@Composable
fun MouthDrawing(mouth: Mouth, letter: String, modifier: Modifier = Modifier) {
    val position = mouth.letters.getValue(letter)
    val paths = remember(mouth) { MouthPaths(mouth) }
    // D'où part la langue : du repos la première fois, puis de la lettre précédente (comparaison de deux lettres).
    var from by remember(mouth) { mutableStateOf(Mouth.REST) }
    var shown by remember(mouth) { mutableStateOf(position.tongue) }
    var replay by remember { mutableIntStateOf(0) }
    val move = remember(mouth) { Animatable(0f) }
    LaunchedEffect(letter, replay) {
        if (shown != position.tongue) from = shown
        shown = position.tongue
        move.snapTo(0f)
        delay(if (replay == 0 && from == Mouth.REST) 450 else 120)
        move.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    val endless = rememberInfiniteTransition(label = "bouche")
    val flow by endless.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "air")
    val beat by endless.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "repère")
    val surface = MaterialTheme.colorScheme.surface
    val description = stringResource(R.string.reading_mouth, position.place)
    // Deux mots suffisent pour se repérer dans la coupe : le nez en haut, la langue au milieu.
    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    val nose = measurer.measure(stringResource(R.string.reading_mouth_nose), label.copy(color = Flesh.ink))
    val tongueName = measurer.measure(stringResource(R.string.reading_mouth_tongue), label.copy(color = Color.White))
    Canvas(
        modifier.aspectRatio(mouth.frame[0] / mouth.frame[1].toFloat())
            .clip(CardShape)
            .background(surface)
            .clickable {
                from = Mouth.REST
                replay++
            }
            .semantics { contentDescription = description },
    ) {
        scale(size.width / mouth.frame[0], pivot = Offset.Zero) {
            mouthScene(mouth, position, paths, from, move.value, flow, beat, surface)
        }
        val unit = size.width / mouth.frame[0]
        name(nose, NOSE * unit)
        name(tongueName, centre(mix(mouth.tongues.getValue(from), mouth.tongues.getValue(position.tongue), move.value)) * unit)
    }
}

/** Le milieu des fosses nasales, dans les unités du dessin. */
private val NOSE = Offset(496f, 152f)

private fun centre(points: List<Offset>): Offset = Offset((points.minOf { it.x } + points.maxOf { it.x }) / 2, (points.minOf { it.y } + points.maxOf { it.y }) / 2)

private fun DrawScope.name(text: TextLayoutResult, at: Offset) = drawText(text, topLeft = at - Offset(text.size.width / 2f, text.size.height / 2f))

private fun DrawScope.mouthScene(mouth: Mouth, position: MouthPosition, paths: MouthPaths, from: String, t: Float, flow: Float, beat: Float, background: Color) {
    drawPath(paths.of("tete"), Flesh.skin)
    drawPath(paths.of("vertebres"), Flesh.pale)
    drawPath(paths.of("nez"), Flesh.pale)
    drawPath(paths.of("air"), background)
    drawPath(paths.of("machoire"), Flesh.bone)
    drawPath(paths.of("os"), Flesh.bone)
    val placed = t >= 1f
    val zone = { drawn: Boolean ->
        position.zones.forEach { (x, y, r) ->
            val at = Offset(x.toFloat(), y.toFloat())
            if (drawn) drawCircle(Brand.Gold, r.toFloat(), at, alpha = 0.55f * t) else {
                drawCircle(Color(0xFFE0A92E), r.toFloat(), at, alpha = t, style = Stroke(9f))
                if (placed) drawCircle(Color(0xFFE0A92E), r + 34f * beat, at, alpha = 0.6f * (1f - beat), style = Stroke(6f))
            }
        }
    }
    zone(true)

    // La langue ; pour le « r » roulé, sa pointe bat.
    val tongue = mix(mouth.tongues.getValue(from), mouth.tongues.getValue(position.tongue), t).toMutableList()
    if (position.gesture == MouthGesture.TAP && placed) {
        val tap = abs(sin(flow * 6 * PI.toFloat())) * 26f
        for (i in 2..4) tongue[i] = tongue[i] + Offset(0f, tap * if (i == 3) 1f else 0.6f)
    }
    drawPath(curve(tongue, closed = true), Flesh.tongue)
    drawPath(paths.of("voile"), Flesh.soft)
    drawPath(curve(mix(mouth.epiglottisFor(from), mouth.epiglottisFor(position.tongue), t), closed = true), Flesh.soft)

    // Les cordes vocales : ouvertes, presque collées quand elles vibrent, fermées pour l'arrêt de la hamza.
    val glottis = position.gesture == MouthGesture.STOP && position.tongue == Mouth.REST
    // Un arrêt : l'air attend derrière l'obstacle, puis part d'un coup.
    val released = flow > 0.55f
    val open = when {
        glottis -> if (released) 1f else 0f
        position.voiced == true -> 0.22f + 0.1f * abs(sin(flow * 40 * PI.toFloat()))
        else -> 1f
    }
    drawPath(vocalCords(1f + (open - 1f) * t), Flesh.soft)
    drawPath(paths.of("levre_haut"), Flesh.lip)
    drawPath(paths.of("levre_bas"), Flesh.lip)
    for (tooth in listOf("dent_haut", "dent_bas")) {
        drawPath(paths.of(tooth), Color.White)
        drawPath(paths.of(tooth), Flesh.toothEdge, style = Stroke(3f))
    }

    if (placed) {
        val air = mouth.air.getValue(position.air).map { Offset(it[0].toFloat(), it[1].toFloat()) }
        val route = if (position.gesture == MouthGesture.STOP && !released) air.take(blockedAt(air, position)) else air
        drawPath(
            curve(route, closed = false), Flesh.air,
            // Des bulles d'air qui avancent de la trachée vers les lèvres.
            style = Stroke(13f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 33f), -flow * 34f * 12)),
        )
    }
    if (position.voiced == true && placed) {
        for (k in 0..2) {
            val wave = ((beat * 3 - k * 0.55f) % 1.65f).let { if (it in 0f..1f) 1f - it * 0.7f else 0.3f }
            val x = 640f - k * 26
            val y = 742f - k * 6
            val path = Path().apply {
                moveTo(x, y)
                quadraticTo(x - 20 - k * 4, y + 30 + k * 6, x, y + 60 + k * 12)
            }
            drawPath(path, Brand.Emerald, alpha = wave, style = Stroke(11f, cap = StrokeCap.Round))
        }
    }
    zone(false)
}

/** Jusqu'où va l'air quand il est bloqué : le point du chemin le plus proche de l'obstacle, celui des lèvres s'il y en a deux. */
private fun blockedAt(air: List<Offset>, position: MouthPosition): Int {
    val (x, y) = position.zones.minBy { it[0] }
    return air.indices.minBy { (air[it] - Offset(x.toFloat(), y.toFloat())).getDistance() }.coerceAtLeast(2)
}

/** Deux replis dans la trachée ; [open] : 0 fermés, 1 écartés. */
private fun vocalCords(open: Float): Path = Path().apply {
    val gap = 4 + 34 * open
    for (side in listOf(-1f, 1f)) {
        val x = { d: Float -> 720 + side * d }
        moveTo(x(57f), 750f)
        cubicTo(x(45f), 752f, x(gap + 14), 758f, x(gap), 770f)
        cubicTo(x(gap - 2), 776f, x(gap + 6), 782f, x(gap + 20), 784f)
        cubicTo(x(31f), 788f, x(45f), 792f, x(57f), 800f)
        close()
    }
}

/** Le dessin, dans son cadre. */
@Composable
fun MouthFrame(reading: Reading, letter: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(modifier, shape = CardShape, border = BorderStroke(1.dp, scheme.outlineVariant), color = scheme.surface) { MouthDrawing(reading.course.mouth, letter, Modifier.fillMaxWidth()) }
}

/** Le dessin d'une lettre, hors des leçons ; [said] : rien d'autre à l'écran ne l'explique, on dit dessous où ça se passe, et si la voix vibre. */
@Composable
fun MouthCard(reading: Reading, letter: String, modifier: Modifier = Modifier, said: Boolean = false) {
    val position = reading.course.mouth.letters.getValue(letter)
    Column(modifier.widthIn(max = 340.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MouthFrame(reading, letter, Modifier.fillMaxWidth())
        if (!said) return@Column
        val place = position.place.replaceFirstChar { it.uppercase() }
        Text(
            position.voiced?.let { stringResource(if (it) R.string.reading_mouth_voiced else R.string.reading_mouth_breath, place) } ?: place,
            style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
        )
    }
}
