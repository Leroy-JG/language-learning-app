package io.github.leroyjg.arabe.ui.activity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.audio.rememberHaptics
import io.github.leroyjg.arabe.content.WordGroups
import io.github.leroyjg.arabe.ui.IconImages
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand
import kotlin.math.PI
import kotlin.math.sin

/** Le haut-parleur, dans un carré de 24 : le corps, plein, et deux ondes. */
private object Speaker {
    val body: Path by lazy {
        PathParser().parsePathString(
            "M3.4 9.2H7.2L12.4 4.6C13 4.1 13.8 4.5 13.8 5.3V18.7C13.8 19.5 13 19.9 12.4 19.4L7.2 14.8H3.4" +
                "A1.4 1.4 0 0 1 2 13.4V10.6A1.4 1.4 0 0 1 3.4 9.2Z",
        ).toPath()
    }
    val waves: Path by lazy { PathParser().parsePathString("M17 9.2A4 4 0 0 1 17 14.8M19.6 6.6A7.7 7.7 0 0 1 19.6 17.4").toPath() }
}

/** Dessine le haut-parleur ; [description] : ce que dit un lecteur d'écran (rien si le reste suffit). */
@Composable
fun SpeakerGlyph(size: Dp, body: Color, waves: Color, description: String? = null) {
    Canvas(Modifier.size(size).then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)) {
        scale(this.size.minDimension / 24f, pivot = Offset.Zero) {
            drawPath(Speaker.body, body)
            drawPath(Speaker.waves, waves, style = Stroke(2.5f, cap = StrokeCap.Round))
        }
    }
}

/** Le bouton pour écouter : un rond du vert de Loura, de jour comme de nuit, un haut-parleur blanc et ses ondes dorées. */
@Composable
private fun SpeakerButton(onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Brand.Emerald, contentColor = Color.White),
    ) {
        SpeakerGlyph(size * 0.56f, body = Color.White, waves = Brand.Gold, description = stringResource(R.string.listen))
    }
}

/** La tortue, dans un carré de 24, tournée vers la droite : la carapace et son bord, puis le cou, les pattes et la queue. */
private object Turtle {
    val shell: Path by lazy { PathParser().parsePathString("M2.4 13.2C2.4 8.2 5.6 5 10 5C14.4 5 17.6 8.2 17.6 13.2Z").toPath() }
    val limbs: Path by lazy { PathParser().parsePathString("M6 16.4V18.6M14 16.4V18.6M16 16.2C18.6 16.2 19.4 14.6 19.4 11.6").toPath() }
}

/** Dessine la tortue, blanche et dorée, sans œil ; le point de calame de sa carapace laisse voir le fond ([ground]). */
@Composable
private fun TurtleGlyph(size: Dp, ground: Color, description: String) {
    Canvas(Modifier.size(size).semantics { contentDescription = description }) {
        scale(this.size.minDimension / 24f, pivot = Offset.Zero) {
            drawPath(Turtle.limbs, Brand.Gold, style = Stroke(3.3f, cap = StrokeCap.Round))
            drawLine(Brand.Gold, Offset(3f, 16f), Offset(1.2f, 17f), strokeWidth = 2f, cap = StrokeCap.Round)
            drawOval(Brand.Gold, topLeft = Offset(17.2f, 7.1f), size = Size(6f, 5.4f))
            drawPath(Turtle.shell, Color.White)
            drawPath(Turtle.shell, Color.White, style = Stroke(1.2f, join = StrokeJoin.Round))
            drawLine(Color.White, Offset(2.6f, 15.4f), Offset(17.4f, 15.4f), strokeWidth = 2f, cap = StrokeCap.Round)
            calamDot(Offset(10f, 9.9f), 2.9f, ground)
        }
    }
}

/** Ce son est-il un mot ou un groupe de mots, et non une phrase ? [fr] : la traduction d'un texte, si l'écran la connaît. */
fun Sound.isWords(fr: String? = null): Boolean = when (this) {
    is Sound.OfItem -> WordGroups.of(item)
    is Sound.OfText -> WordGroups.of(text, fr)
    // Une syllabe seule ne se ralentit pas : elle deviendrait une voyelle longue.
    is Sound.OfFile -> false
}

/**
 * Écouter [sound] : le haut-parleur, et à côté, pour un mot ou un groupe de mots ([words]), la tortue, un peu plus petite, qui le
 * dit au ralenti. Une phrase garde son haut-parleur seul, et un mot qu'il faut reconnaître à l'oreille aussi (demande de l'utilisateur, 25 décembre ; la tortue remplace le réglage
 * de la vitesse de la voix).
 */
@Composable
fun ListenButtons(playback: Playback, sound: Sound, modifier: Modifier = Modifier, size: Dp = 44.dp, words: Boolean = sound.isWords()) {
    if (!words) {
        SpeakerButton(onClick = { playback.play(sound) }, modifier, size)
        return
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(size * 0.14f)) {
        SpeakerButton(onClick = { playback.play(sound) }, size = size)
        val small = (size * 0.8f).coerceIn(30.dp, 56.dp)
        FilledIconButton(
            onClick = { playback.play(sound, slow = true) },
            modifier = Modifier.size(small),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Brand.Emerald, contentColor = Color.White),
        ) {
            TurtleGlyph(small * 0.76f, ground = Brand.Emerald, description = stringResource(R.string.listen_slow))
        }
    }
}

@Composable
fun ContentIcon(name: String?, modifier: Modifier = Modifier, size: Dp = 120.dp) {
    val res = IconImages.of(name) ?: return
    Image(painterResource(res), contentDescription = null, modifier = modifier.size(size))
}

/** État visuel d'un choix. */
enum class ChoiceState { IDLE, SELECTED, CORRECT, WRONG, DISABLED }

@Composable
fun ChoiceCard(
    state: ChoiceState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val (border, background) = when (state) {
        ChoiceState.IDLE, ChoiceState.DISABLED -> scheme.outline to scheme.surface
        ChoiceState.SELECTED -> scheme.secondary to scheme.secondaryContainer
        ChoiceState.CORRECT -> colors.correct to colors.correctContainer
        ChoiceState.WRONG -> colors.wrong to colors.wrongContainer
    }
    val haptics = rememberHaptics()
    Surface(
        modifier = modifier
            .answerAnimation(state)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .alpha(if (state == ChoiceState.DISABLED) 0.45f else 1f),
        shape = RoundedCornerShape(16.dp),
        color = background,
        border = BorderStroke(if (state == ChoiceState.IDLE) 1.5.dp else 2.5.dp, border),
        onClick = {
            haptics.tick()
            onClick()
        },
        enabled = state == ChoiceState.IDLE || state == ChoiceState.SELECTED,
    ) {
        Box(Modifier.padding(padding), contentAlignment = Alignment.Center) { content() }
    }
}

/** Rebond quand la réponse est juste, tremblement quand elle est fausse. */
@Composable
fun Modifier.answerAnimation(state: ChoiceState): Modifier {
    val scale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state) {
        when (state) {
            ChoiceState.CORRECT -> {
                scale.animateTo(1.05f, tween(110))
                scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
            }
            ChoiceState.WRONG -> {
                shake.snapTo(0f)
                shake.animateTo(1f, tween(450, easing = LinearEasing))
            }
            else -> Unit
        }
    }
    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        // Oscillation amortie : trois allers-retours qui s'éteignent.
        val t = shake.value
        translationX = sin(t * 6 * PI.toFloat()) * 10f * (1f - t) * density
    }
}

/** Étiquette déplaçable (remise en ordre, texte à trous). */
@Composable
fun TokenChip(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    state: ChoiceState = ChoiceState.IDLE,
    invisible: Boolean = false,
    padding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
    content: @Composable () -> Unit,
) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val (border, background) = when (state) {
        ChoiceState.CORRECT -> colors.correct to colors.correctContainer
        ChoiceState.WRONG -> colors.wrong to colors.wrongContainer
        ChoiceState.SELECTED -> scheme.secondary to scheme.secondaryContainer
        else -> scheme.outline to scheme.surface
    }
    Box(
        modifier
            .alpha(if (invisible) 0f else 1f)
            .background(background, RoundedCornerShape(12.dp))
            .border(1.5.dp, border, RoundedCornerShape(12.dp))
            .then(if (onClick != null && !invisible) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/**
 * Le haut-parleur en grand : un exercice d'écoute (« Écris ce que tu entends »). Jamais de tortue : ralentir le son aiderait à
 * trouver la réponse (demande de l'utilisateur, 25 décembre).
 */
@Composable
fun BigPlayButton(playback: Playback, sound: Sound) = SpeakerButton(onClick = { playback.play(sound) }, size = 96.dp)

/** Une ligne de cases de même largeur et de même hauteur, celle de la plus haute. [columns] : le nombre de places. */
@Composable
fun EvenRow(spacing: Dp, columns: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier.fillMaxWidth()) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val width = ((constraints.maxWidth - gap * (columns - 1)) / columns).coerceAtLeast(0)
        val height = measurables.maxOfOrNull { it.maxIntrinsicHeight(width) } ?: 0
        val cells = measurables.map { it.measure(Constraints.fixed(width, height)) }
        layout(constraints.maxWidth, height) { cells.forEachIndexed { i, cell -> cell.placeRelative((width + gap) * i, 0) } }
    }
}

/**
 * Garde cet élément visible dans la zone qui défile, à son arrivée puis chaque fois que [key] change (une lettre tapée, une
 * autre case) : sur un petit téléphone, le clavier laisse peu de place, et l'on écrirait sinon sans voir ce qu'on écrit.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.keepVisible(active: Boolean, key: Any?): Modifier {
    if (!active) return this
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(key) {
        // Une image plus tard : l'élément a alors sa place à l'écran.
        withFrameNanos { }
        requester.bringIntoView()
    }
    return this.bringIntoViewRequester(requester)
}

/**
 * L'écran ne s'éteint pas tant que [on] : une écoute ou un dialogue dure plus longtemps que la mise en veille de bien des
 * téléphones, et le son s'arrête quand l'écran s'éteint.
 */
@Composable
fun KeepScreenOn(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}
