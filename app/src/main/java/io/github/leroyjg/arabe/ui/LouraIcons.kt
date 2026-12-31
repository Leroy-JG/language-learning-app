package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand

/** L'encre d'une forme ; [HOLE] : un trou, qui laisse voir le fond. */
internal enum class Ink { GREEN, GREEN_SOFT, GOLD, FIRE, HOLE }

/** Une forme d'une icône, dans un carré de 24 : pleine, ou un trait épais de [width]. */
internal class Trace(val ink: Ink, data: String, val width: Float = 0f) {
    val path: Path by lazy { PathParser().parsePathString(data).toPath() }
}

/**
 * Les petites images de l'interface, dessinées pour Loura : des formes pleines, vertes et dorées comme le logo. Elles sont les
 * mêmes sur tous les téléphones, contrairement aux emojis.
 */
enum class LouraIcon(internal vararg val traces: Trace) {
    /** Une flamme : la série de jours de leçons, les bonnes réponses d'affilée. */
    FLAME(
        Trace(Ink.FIRE, "M12.9 1.6C13.5 5.2 19.2 8.2 19.2 14.4C19.2 18.9 16 22.2 12 22.2C8 22.2 4.8 19 4.8 14.7" +
            "C4.8 11.4 6.6 9.3 8 7.4C8.4 9.1 9.2 10.2 10.3 10.7C9.9 7.3 10.6 4 12.9 1.6Z"),
        Trace(Ink.GOLD, "M12.4 12.6C12.8 14.6 15.2 15.4 15.2 18C15.2 19.9 13.8 21.2 12 21.2C10.2 21.2 8.8 20 8.8 18.2" +
            "C8.8 16 11.2 14.9 12.4 12.6Z"),
    ),

    /** Deux flèches qui tournent : la série de jours de révisions. */
    LOOP(
        Trace(Ink.GREEN, "M4.61 10.7A7.5 7.5 0 0 1 17 6.4", 2.8f),
        Trace(Ink.GREEN, "M19.9 9.5L19.8 3.9L14.2 8.9Z"),
        Trace(Ink.GOLD, "M19.39 13.3A7.5 7.5 0 0 1 7 17.6", 2.8f),
        Trace(Ink.GOLD, "M4.1 14.5L4.2 20.1L9.8 15.1Z"),
    ),

    /** Une horloge : le temps d'étude. */
    CLOCK(
        Trace(Ink.GREEN, "M2 12A10 10 0 1 1 22 12A10 10 0 1 1 2 12Z"),
        Trace(Ink.GOLD, "M12 6.6V12.4L15.8 14.8", 2.5f),
    ),

    /** Un sablier : une manche de 60 secondes. */
    SANDGLASS(
        Trace(Ink.GREEN, "M6.4 4.4C6.4 9 10.9 9.6 10.9 12C10.9 14.4 6.4 15 6.4 19.6H17.6C17.6 15 13.1 14.4 13.1 12C13.1 9.6 17.6 9 17.6 4.4Z", 2.2f),
        Trace(Ink.GOLD, "M8.9 6.9H15.1C14.4 8.7 12.5 9.4 12 10.8C11.5 9.4 9.6 8.7 8.9 6.9Z"),
        Trace(Ink.GOLD, "M8 18.6C8.4 16.4 10.6 15.5 12 14.4C13.4 15.5 15.6 16.4 16 18.6Z"),
        Trace(Ink.GREEN, "M4.8 2.9H19.2M4.8 21.1H19.2", 3f),
    ),

    /** Une ampoule : une astuce. */
    BULB(
        Trace(Ink.GOLD, "M12 2C7.9 2 4.7 5.1 4.7 9.1C4.7 11.6 6 13.3 7.3 14.8C8.1 15.7 8.5 16.5 8.6 17.3H15.4" +
            "C15.5 16.5 15.9 15.7 16.7 14.8C18 13.3 19.3 11.6 19.3 9.1C19.3 5.1 16.1 2 12 2Z"),
        Trace(Ink.GREEN, "M9.2 19H14.8M10.6 21.8H13.4", 2.1f),
    ),

    HEADPHONES(
        Trace(Ink.GREEN, "M4.9 15V11.6A7.1 7.1 0 0 1 19.1 11.6V15", 2.8f),
        Trace(Ink.GOLD, "M4.6 12.8H5.3999999999999995A2.2 2.2 0 0 1 7.6 15V19.400000000000002" +
            "A2.2 2.2 0 0 1 5.3999999999999995 21.6H4.6A2.2 2.2 0 0 1 2.4 19.400000000000002V15" +
            "A2.2 2.2 0 0 1 4.6 12.8Z"),
        Trace(Ink.GOLD, "M18.599999999999998 12.8H19.4A2.2 2.2 0 0 1 21.599999999999998 15V19.400000000000002" +
            "A2.2 2.2 0 0 1 19.4 21.6H18.599999999999998A2.2 2.2 0 0 1 16.4 19.400000000000002V15" +
            "A2.2 2.2 0 0 1 18.599999999999998 12.8Z"),
    ),

    MIC(
        Trace(Ink.GOLD, "M12 1.8H12A3.7 3.7 0 0 1 15.700000000000001 5.5V10.3A3.7 3.7 0 0 1 12 14H12A3.7 3.7 0 0 1 8.3 10.3V5.5" +
            "A3.7 3.7 0 0 1 12 1.8Z"),
        Trace(Ink.GREEN, "M4.9 11.3A7.1 7.1 0 0 0 19.1 11.3M12 18.4V21.4M8.4 21.7H15.6", 2.5f),
    ),

    PHONE(
        Trace(Ink.GREEN, "M5.2 4.4C5.2 13 11 18.8 19.6 18.8", 3.6f),
        Trace(Ink.GREEN, "M3.6 2.6H8L9 7.8L5.6 9.8L2.8 5Z", 1.6f),
        Trace(Ink.GREEN, "M3.6 2.6H8L9 7.8L5.6 9.8L2.8 5Z"),
        Trace(Ink.GREEN, "M21.4 20.4V16L16.2 15L14.2 18.4L19 21.2Z", 1.6f),
        Trace(Ink.GREEN, "M21.4 20.4V16L16.2 15L14.2 18.4L19 21.2Z"),
        Trace(Ink.GOLD, "M13.6 2.8A7.6 7.6 0 0 1 21.2 10.4M13.6 7A3.4 3.4 0 0 1 17 10.4", 2.3f),
    ),

    CHAT(
        Trace(Ink.GOLD, "M11 8.4H19.4A2.4 2.4 0 0 1 21.8 10.8V15.8A2.4 2.4 0 0 1 19.4 18.2V21.4L15.6 18.2H11" +
            "A2.4 2.4 0 0 1 8.6 15.8V10.8A2.4 2.4 0 0 1 11 8.4Z"),
        Trace(Ink.GREEN, "M4.6 2.6H13.4A2.4 2.4 0 0 1 15.8 5V10.2A2.4 2.4 0 0 1 13.4 12.6H8.8L5 15.8V12.6H4.6" +
            "A2.4 2.4 0 0 1 2.2 10.2V5A2.4 2.4 0 0 1 4.6 2.6Z"),
    ),

    RADIO(
        Trace(Ink.GOLD, "M6.4 8L17.2 2.6", 2.2f),
        Trace(Ink.GREEN, "M5 8H19A2.8 2.8 0 0 1 21.8 10.8V18.2A2.8 2.8 0 0 1 19 21H5A2.8 2.8 0 0 1 2.2 18.2V10.8A2.8 2.8 0 0 1 5 8" +
            "Z"),
        Trace(Ink.GOLD, "M5 14.5A3.4 3.4 0 1 1 11.8 14.5A3.4 3.4 0 1 1 5 14.5Z"),
        Trace(Ink.HOLE, "M14.6 12.4H18.4M14.6 16.6H18.4", 1.9f),
    ),

    MEGAPHONE(
        Trace(Ink.GOLD, "M7.2 14L8.8 21.2H12.2L10.8 14Z"),
        Trace(Ink.GREEN, "M3.6 8.6H8L17.6 3.2V19.4L8 14.6H3.6A1.6 1.6 0 0 1 2 13V10.2A1.6 1.6 0 0 1 3.6 8.6Z"),
        Trace(Ink.GOLD, "M20.2 7.8A5 5 0 0 1 20.2 14.8", 2.3f),
    ),

    MAP(
        Trace(Ink.GREEN, "M2.4 6.6L8.4 4.4V18.8L2.4 21Z"),
        Trace(Ink.GREEN_SOFT, "M9 4.4L15 6.6V21L9 18.8Z"),
        Trace(Ink.GREEN, "M15.6 6.6L21.6 4.4V18.8L15.6 21Z"),
        Trace(Ink.GOLD, "M12.2 15.2C9.6 12.2 8.2 10 8.2 7.8A4 4 0 0 1 16.2 7.8C16.2 10 14.8 12.2 12.2 15.2Z"),
        Trace(Ink.HOLE, "M10.7 7.7A1.5 1.5 0 1 1 13.7 7.7A1.5 1.5 0 1 1 10.7 7.7Z"),
    ),

    /** Un cadenas : des voyelles obligatoires. */
    LOCK(
        Trace(Ink.GOLD, "M8 11V7.4A4 4 0 0 1 16 7.4V11", 2.6f),
        Trace(Ink.GREEN, "M7.2 10.2H16.8A2.8 2.8 0 0 1 19.6 13V18.8A2.8 2.8 0 0 1 16.8 21.6H7.2A2.8 2.8 0 0 1 4.4 18.8V13" +
            "A2.8 2.8 0 0 1 7.2 10.2Z"),
        Trace(Ink.HOLE, "M12 14.4V17.4", 2.2f),
    ),

    /** Un calame et son trait : des exercices. */
    PEN(
        Trace(Ink.GREEN, "M17.2 3.1L20.9 6.8L9.3 18.4L5.6 14.7Z"),
        Trace(Ink.GREEN, "M17.2 3.1L20.9 6.8L9.3 18.4L5.6 14.7Z", 1.4f),
        Trace(Ink.GOLD, "M4.2 16.6L7.4 19.8L2.6 21.4Z"),
        Trace(Ink.GOLD, "M4.2 16.6L7.4 19.8L2.6 21.4Z", 1.4f),
        Trace(Ink.GOLD, "M13.2 21.4H20.6", 2.3f),
    ),

    BOOK(
        Trace(Ink.GREEN, "M11 6.2C9.4 5 7.3 4.5 4.8 4.5C3.9 4.5 3 4.6 2.2 4.8C1.8 4.9 1.5 5.2 1.5 5.6V18.6C1.5 19.1 2 19.5 2.5 19.4" +
            "C3.2 19.3 4 19.2 4.8 19.2C7.1 19.2 9.2 19.8 11 20.9Z"),
        Trace(Ink.GOLD, "M13 6.2C14.6 5 16.7 4.5 19.2 4.5C20.1 4.5 21 4.6 21.8 4.8C22.2 4.9 22.5 5.2 22.5 5.6V18.6C22.5 19.1 22 19.5 21.5 19.4" +
            "C20.8 19.3 20 19.2 19.2 19.2C16.9 19.2 14.8 19.8 13 20.9Z"),
    ),

    /** Deux glissières aux curseurs en point de calame : les réglages. */
    SLIDERS(
        Trace(Ink.GREEN, "M3 7.4H21M3 16.6H21", 2.8f),
        Trace(Ink.HOLE, "M15.45 2.1L19.9 8.25L13.75 12.7L9.3 6.55ZM10.25 11.3L14.7 17.45L8.55 21.9L4.1 15.75Z"),
        Trace(Ink.GOLD, "M15.24 3.4L18.6 8.04L13.96 11.4L10.6 6.76ZM10.04 12.6L13.4 17.24L8.76 20.6L5.4 15.96Z"),
    ),
}

/** Affiche [icon] ; avec [tint], d'une seule couleur (sur un bouton, une touche). */
@Composable
fun LouraIcon(icon: LouraIcon, modifier: Modifier = Modifier, size: Dp = 22.dp, tint: Color = Color.Unspecified) {
    val green = MaterialTheme.colorScheme.primary
    val colors = AppTheme.colors
    // Dessinée à part, puis posée : un trou perce l'icône, pas l'écran.
    Canvas(modifier.size(size).graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
        scale(this.size.minDimension / 24f, pivot = Offset.Zero) {
            icon.traces.forEach { t ->
                val color = when {
                    t.ink == Ink.HOLE -> Color.Black
                    tint.isSpecified -> tint
                    t.ink == Ink.GREEN -> green
                    t.ink == Ink.GREEN_SOFT -> green.copy(alpha = 0.6f)
                    t.ink == Ink.GOLD -> colors.gold
                    else -> colors.fire
                }
                drawPath(
                    t.path,
                    color,
                    style = if (t.width > 0f) Stroke(t.width, cap = StrokeCap.Round, join = StrokeJoin.Round) else Fill,
                    blendMode = if (t.ink == Ink.HOLE) BlendMode.Clear else DrawScope.DefaultBlendMode,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- la coupe et le drapeau

/** Dessine dans un carré de 96, étiré à la taille du composant. */
@Composable
private fun Drawing(size: Dp, modifier: Modifier, draw: DrawScope.() -> Unit) {
    Canvas(modifier.size(size)) { scale(this.size.minDimension / 96f, pivot = Offset.Zero, block = draw) }
}

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private object Shapes {
    val handles by lazy { path("M25 21H14.5C14.5 35 20 43 31 45M71 21H81.5C81.5 35 76 43 65 45") }
    val cup by lazy { path("M23 12H73V33C73 50 62.5 61 48 61C33.5 61 23 50 23 33Z") }
    val shine by lazy { path("M23 12H33V37C33 48 37 56 43 60.4C31 58 23 47.6 23 33Z") }
    val flag by lazy { path("M29 17C42 9 55 25 80 16V52C55 61 42 45 29 53Z") }
}

/** La coupe de Loura : dorée, le lām du logo gravé dessus. */
@Composable
fun LouraTrophy(modifier: Modifier = Modifier, size: Dp = 96.dp) = Drawing(size, modifier) {
    val soft = Stroke(3f, join = StrokeJoin.Round)
    drawPath(Shapes.handles, Brand.GoldDeep, style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRect(Brand.GoldDeep, Offset(42f, 58f), Size(12f, 14f))
    for ((shape, color) in listOf(Shapes.cup to Brand.Gold, Shapes.shine to Brand.GoldPale)) {
        drawPath(shape, color)
        drawPath(shape, color, style = soft)
    }
    lamLogo(Offset(49f, 34f), 31f, Brand.Emerald, nibColor = Color.White)
    drawRoundRect(Brand.Emerald, Offset(32f, 70f), Size(32f, 9f), CornerRadius(3f))
    drawRoundRect(Brand.EmeraldDeep, Offset(25f, 77f), Size(46f, 10f), CornerRadius(3.5f))
}

/** Le drapeau du bilan : doré, à damier de points de calame. */
@Composable
fun LouraFlag(modifier: Modifier = Modifier, size: Dp = 96.dp) {
    // Sur fond sombre, une hampe vert foncé ne se verrait pas.
    val pole = MaterialTheme.colorScheme.primary
    Drawing(size, modifier) {
        val line = Stroke(6f, cap = StrokeCap.Round)
        drawLine(pole, Offset(25f, 12f), Offset(25f, 86f), line.width, line.cap)
        drawLine(pole, Offset(15f, 87f), Offset(37f, 87f), line.width, line.cap)
        drawPath(Shapes.flag, Brand.Gold)
        drawPath(Shapes.flag, Brand.Gold, style = Stroke(3f, join = StrokeJoin.Round))
        for (row in 0..1) {
            listOf(0f, 1.8f, 3.6f, 1.8f).forEachIndexed { i, wave ->
                val color = if ((i + row) % 2 == 0) Brand.Emerald else Color.White
                calamDot(Offset(37f + i * 11.6f, 25.5f + row * 17f + wave), 4.9f, color)
            }
        }
    }
}
