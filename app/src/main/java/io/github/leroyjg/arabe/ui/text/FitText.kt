package io.github.leroyjg.arabe.ui.text

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Tailles essayées pour faire tenir un texte : de la sienne à 50 %, par petits pas. Les deux dernières ne servent qu'avec un très gros texte. */
private val FIT_SCALES = listOf(1f, 0.95f, 0.9f, 0.85f, 0.8f, 0.75f, 0.7f, 0.65f, 0.6f, 0.55f, 0.5f)

/** Sous cette échelle, un texte qui a une forme courte prend plutôt sa forme courte. */
private const val SHORT_FROM = 0.8f

/** Un texte mesuré avant d'être affiché : la taille qui convient, et la hauteur qu'il prend alors (en pixels). */
class Fit(val scale: Float, val height: Int)

/**
 * La plus grande taille où [text] n'a aucun mot coupé en deux dans [width] pixels et tient dans [height] pixels. Un mot
 * coupé se lit mal ; un mot arabe coupé ne se lit plus du tout, ses lettres ne se tiennent plus.
 */
fun TextMeasurer.fit(text: AnnotatedString, style: TextStyle, width: Int, height: Int = Constraints.Infinity): Fit {
    fun at(scale: Float) = measure(text, style.scaled(scale), constraints = Constraints(maxWidth = width.coerceAtLeast(1)))
    for (scale in FIT_SCALES) {
        val layout = at(scale)
        if (ceil(layout.multiParagraph.intrinsics.minIntrinsicWidth) <= width && layout.size.height <= height) return Fit(scale, layout.size.height)
    }
    return Fit(FIT_SCALES.last(), at(FIT_SCALES.last()).size.height)
}

/** La plus grande taille où chacun des [texts] tient sur une ligne de [width] pixels. */
fun TextMeasurer.oneLineScale(texts: List<String>, style: TextStyle, width: Int): Float =
    FIT_SCALES.firstOrNull { s -> texts.all { measure(it, style.scaled(s), softWrap = false, maxLines = 1).size.width <= width } } ?: FIT_SCALES.last()

/** Le même style, à une autre taille (l'interligne suit). */
fun TextStyle.scaled(scale: Float): TextStyle = when {
    scale == 1f -> this
    lineHeight.isSp -> copy(fontSize = fontSize * scale, lineHeight = lineHeight * scale)
    else -> copy(fontSize = fontSize * scale)
}

/** Un texte qui rapetisse un peu, si besoin, pour ne couper aucun mot et tenir dans sa place. */
@Composable
private fun FitText(text: AnnotatedString, style: TextStyle, modifier: Modifier, color: Color) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val scale = remember(text, style, constraints, measurer) {
            if (constraints.hasBoundedWidth) measurer.fit(text, style, constraints.maxWidth, constraints.maxHeight).scale else 1f
        }
        Text(text, color = if (color == Color.Unspecified) LocalContentColor.current else color, style = style.scaled(scale))
    }
}

/** Le texte arabe d'une case large de [width] pixels : un peu plus petit s'il faut, plutôt qu'un mot coupé. */
@Composable
fun ArabicCell(
    text: String,
    width: Int,
    size: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    val prefs = LocalReadingPrefs.current
    val shown = AnnotatedString(displayArabic(text, prefs.hideHarakat))
    CellText(shown, arabicStyle(prefs.arabicSize(size)).copy(textAlign = TextAlign.Center, fontWeight = fontWeight), width, modifier, color)
}

/** Comme [ArabicCell], pour une traduction. */
@Composable
fun FrenchCell(text: String, width: Int, style: TextStyle, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val shown = rememberRichText(text, style.fontSize)
    CellText(shown, richTextStyle(shown, style, TextAlign.Center), width, modifier, color)
}

@Composable
private fun CellText(text: AnnotatedString, style: TextStyle, width: Int, modifier: Modifier, color: Color) {
    val measurer = rememberTextMeasurer()
    val scale = remember(text, style, width, measurer) { measurer.fit(text, style, width).scale }
    Text(text, modifier, color, style = style.scaled(scale))
}

/** [ArabicText] qui rapetisse un peu plutôt que de couper un mot en deux ou de dépasser de sa case. */
@Composable
fun FitArabicText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 26.sp,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
    keepHarakat: Boolean = false,
) {
    val prefs = LocalReadingPrefs.current
    val shown = displayArabic(text, prefs.hideHarakat && !keepHarakat)
    val style = arabicStyle(prefs.arabicSize(size)).copy(textAlign = TextAlign.Center, fontWeight = fontWeight)
    FitText(remember(shown) { AnnotatedString(shown) }, style, modifier, color)
}

/** [RichText] centré, qui rapetisse un peu plutôt que de couper un mot en deux ou de dépasser de sa case. */
@Composable
fun FitRichText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    keepHarakat: Boolean = false,
) {
    val annotated = rememberRichText(text, style.fontSize, keepHarakat)
    FitText(annotated, richTextStyle(annotated, style, TextAlign.Center), modifier, color)
}

/**
 * Texte d'une seule ligne, affiché en entier : s'il est trop large pour sa place, il rapetisse un peu, puis laisse sa place
 * à [short] (une forme plus courte) ; en tout dernier recours, points de suspension. À ne pas mettre dans un parent qui
 * demande des tailles « intrinsèques ».
 */
@Composable
fun OneLineText(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Color.Unspecified, short: String = text) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val (shown, scale) = remember(text, short, style, width, measurer) {
            fun fits(t: String, s: Float) = measurer.measure(t, style.scaled(s), softWrap = false, maxLines = 1).size.width <= width
            val full = FIT_SCALES.filter { short == text || it >= SHORT_FROM }.firstOrNull { fits(text, it) }
            if (full != null) text to full else short to (FIT_SCALES.firstOrNull { fits(short, it) } ?: FIT_SCALES.last())
        }
        Text(
            shown,
            color = if (color == Color.Unspecified) LocalContentColor.current else color,
            style = style.scaled(scale),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rapetisse ce texte s'il faut, pour que son mot le plus long tienne sur une ligne. Sa ligne d'écriture reste connue de qui le place. */
fun Modifier.shrinkToFit(): Modifier = layout { text, constraints ->
    val word = text.minIntrinsicWidth(Constraints.Infinity)
    val scale = if (constraints.hasBoundedWidth && word > constraints.maxWidth) constraints.maxWidth / word.toFloat() else 1f
    val placed = text.measure(if (scale == 1f) constraints else Constraints(maxWidth = word))
    val line = if (scale == 1f) emptyMap() else mapOf<AlignmentLine, Int>(FirstBaseline to (placed[FirstBaseline] * scale).roundToInt())
    layout((placed.width * scale).roundToInt(), (placed.height * scale).roundToInt(), line) {
        if (scale == 1f) placed.place(0, 0) else placed.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}
