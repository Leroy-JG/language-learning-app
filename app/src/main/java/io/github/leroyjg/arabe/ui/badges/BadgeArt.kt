package io.github.leroyjg.arabe.ui.badges

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as GraphicsCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.leroyjg.arabe.data.IconPart

/** Les couleurs d'un niveau : métal clair, moyen, sombre, et la gravure. */
class Metal(val light: Color, val mid: Color, val dark: Color, val engraved: Color, val label: Color)

object Metals {
    val BRONZE = Metal(Color(0xFFF3C08A), Color(0xFFC47F43), Color(0xFF7A4520), Color(0xFF5E3214), Color(0xFFA86A35))
    val SILVER = Metal(Color(0xFFF2F4F6), Color(0xFFB7BFC8), Color(0xFF717B87), Color(0xFF4D5661), Color(0xFF828B95))
    val GOLD = Metal(Color(0xFFFFF1B8), Color(0xFFE8B93A), Color(0xFFA87A12), Color(0xFF7A570B), Color(0xFFC9971C))
    val PLATINUM = Metal(Color(0xFFFFFFFF), Color(0xFFDCDDEA), Color(0xFF8F93AD), Color(0xFF555A75), Color(0xFF767C99))
    val DIAMOND = Metal(Color(0xFFFFFFFF), Color(0xFFC4EEF8), Color(0xFF5FA8C2), Color(0xFF2B6A82), Color(0xFF4A98B5))
    val EMERALD = Metal(Color(0xFFA9F2C8), Color(0xFF17A060), Color(0xFF0B5E36), Color(0xFF064028), Color(0xFF0B7A4B))

    /** Pièce pas encore gagnée : grise, sans reflet. */
    val LOCKED = Metal(Color(0xFFEEF0EF), Color(0xFFD3D7D5), Color(0xFFAAB0AD), Color(0xFFBFC4C1), Color(0xFF8E9590))

    fun of(level: Int): Metal = when (level) {
        1 -> BRONZE
        2 -> SILVER
        3 -> GOLD
        4 -> PLATINUM
        5 -> DIAMOND
        else -> EMERALD
    }
}

/** Les tracés d'une icône, préparés une fois. */
class PreparedIcon(parts: List<IconPart>) {
    class Part(val path: Path, val matrix: Matrix, val stroke: Float, val hole: Boolean)

    val parts: List<Part> = parts.map { p ->
        val path = PathParser().parsePathString(p.d).toPath()
        if (p.evenOdd) path.fillType = PathFillType.EvenOdd
        val m = Matrix()
        // Matrice SVG [a, b, c, d, e, f] : x' = a x + c y + e, y' = b x + d y + f.
        m[0, 0] = p.matrix[0]
        m[0, 1] = p.matrix[1]
        m[1, 0] = p.matrix[2]
        m[1, 1] = p.matrix[3]
        m[3, 0] = p.matrix[4]
        m[3, 1] = p.matrix[5]
        Part(path, m, p.stroke, p.hole)
    }
}

/**
 * Dessine la pièce gravée (style choisi : une pièce de métal, un reflet en diagonale, l'icône creusée au centre) dans
 * le carré [side] × [side] en haut à gauche de la zone de dessin. [locked] : pièce grise, sans reflet ni ombre.
 */
fun DrawScope.drawBadgeCoin(icon: PreparedIcon?, metal: Metal, locked: Boolean, side: Float) {
    val k = side / 100f
    val c = Offset(50f * k, 50f * k)
    fun shine(from: Color, middle: Color, to: Color, reverse: Boolean) = Brush.linearGradient(
        0f to from,
        (if (reverse) 0.5f else 0.45f) to middle,
        1f to to,
        start = if (reverse) Offset(side, side) else Offset.Zero,
        end = if (reverse) Offset.Zero else Offset(side, side),
    )
    val face = shine(metal.light, metal.mid, metal.dark, reverse = false)
    val rim = shine(metal.light, metal.mid, metal.dark, reverse = true)
    if (!locked) drawCircle(Color.Black.copy(alpha = 0.16f), radius = 46.5f * k, center = c + Offset(0f, 1.8f * k))
    drawCircle(rim, radius = 46f * k, center = c)
    drawCircle(face, radius = 42f * k, center = c)
    drawCircle(rim, radius = 36f * k, center = c)
    drawCircle(face, radius = 34f * k, center = c)
    if (icon != null) {
        if (locked) {
            drawIcon(icon, k, 0f, 0f, metal.dark.copy(alpha = 0.55f), metal.mid)
        } else {
            // Gravure : un liseré clair en bas à droite, une ombre en haut à gauche, puis le creux, plus sombre et mat.
            drawIcon(icon, k, 0.9f, 0.9f, metal.light.copy(alpha = 0.85f), metal.light.copy(alpha = 0.85f))
            drawIcon(icon, k, -0.7f, -0.7f, Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.3f))
            drawIcon(icon, k, 0f, 0f, metal.engraved, metal.mid)
        }
    }
    if (!locked) {
        val sheen = Brush.linearGradient(
            0.25f to Color.White.copy(alpha = 0f),
            0.36f to Color.White.copy(alpha = 0.5f),
            0.44f to Color.White.copy(alpha = 0f),
            0.52f to Color.White.copy(alpha = 0.22f),
            0.57f to Color.White.copy(alpha = 0f),
            start = Offset.Zero,
            end = Offset(side, side),
        )
        drawCircle(sheen, radius = 46f * k, center = c)
    }
}

/** L'icône dans sa boîte de 100, réduite au centre de la pièce (de 29 à 71). */
private fun DrawScope.drawIcon(icon: PreparedIcon, k: Float, dx: Float, dy: Float, color: Color, holeColor: Color) {
    scale(k, k, pivot = Offset.Zero) {
        translate(29f + dx, 29f + dy) {
            scale(0.42f, 0.42f, pivot = Offset.Zero) {
                for (part in icon.parts) {
                    withTransform({ transform(part.matrix) }) {
                        val paint = if (part.hole) holeColor else color
                        if (part.stroke > 0f) {
                            drawPath(part.path, paint, style = Stroke(width = part.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        } else {
                            drawPath(part.path, paint)
                        }
                    }
                }
            }
        }
    }
}

/** La pièce d'un badge, à la taille de [modifier]. */
@Composable
fun BadgeCoin(icon: List<IconPart>?, level: Int, locked: Boolean, description: String, modifier: Modifier = Modifier) {
    val prepared = remember(icon) { icon?.let { PreparedIcon(it) } }
    val metal = if (locked) Metals.LOCKED else Metals.of(level)
    Canvas(modifier.semantics { contentDescription = description }) {
        drawBadgeCoin(prepared, metal, locked, minOf(size.width, size.height))
    }
}

/** La pièce seule, sur fond transparent, en image (partage). */
fun badgeBitmap(icon: List<IconPart>?, level: Int, sidePx: Int): Bitmap {
    val image = ImageBitmap(sidePx, sidePx)
    val prepared = icon?.let { PreparedIcon(it) }
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, GraphicsCanvas(image), Size(sidePx.toFloat(), sidePx.toFloat())) {
        drawBadgeCoin(prepared, Metals.of(level), locked = false, side = sidePx.toFloat())
    }
    return image.asAndroidBitmap()
}
