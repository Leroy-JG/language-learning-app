package io.github.leroyjg.arabe.ui.reading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.theme.Brand

/*
 * Le sablier d'une manche, dessiné dans un carré de 64 : un socle vert, du sable d'or dont les grains sont des points de calame. Le sable du haut baisse avec le temps qui passe, celui du
 * bas monte ; au départ, on le retourne.
 */

private val Glass by lazy { parse("M20 10C20 22 30.4 26 30.4 32C30.4 38 20 42 20 54H44C44 42 33.6 38 33.6 32C33.6 26 44 22 44 10Z") }

/**
 * [spent] : ce qui a déjà coulé, de 0 à 1 ; [turn] : son inclinaison, en degrés, quand on le retourne ; [fall] : où en est la chute des grains, de 0 à 1, ou nul si rien ne coule.
 * Lus au moment de dessiner : le sable bouge à chaque image sans rien recomposer.
 */
@Composable
fun Hourglass(size: Dp, frame: Color, glass: Color, sand: () -> Color, spent: () -> Float, turn: () -> Float, fall: () -> Float?, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 64f
        translate((this.size.width - 64f * k) / 2, (this.size.height - 64f * k) / 2) {
            scale(k, pivot = Offset.Zero) { rotate(turn(), pivot = Offset(32f, 32f)) { hourglass(frame, glass, sand(), spent().coerceIn(0f, 1f), fall()) } }
        }
    }
}

private fun DrawScope.hourglass(frame: Color, glass: Color, sand: Color, spent: Float, fall: Float?) {
    drawPath(Glass, glass)
    clipPath(Glass) {
        // Le haut se vide : son niveau baisse, un peu creusé au milieu, là où le sable s'en va.
        if (spent < 1f) {
            val level = 14f + 18f * spent
            val hollow = (3.2f * spent.coerceAtMost(0.4f) / 0.4f).coerceAtMost(32f - level)
            drawPath(Path().apply {
                moveTo(18f, level)
                quadraticTo(32f, level + hollow * 2, 46f, level)
                lineTo(46f, 32f)
                lineTo(18f, 32f)
                close()
            }, sand)
        }
        // Le bas se remplit, en petite dune.
        if (spent > 0f) {
            val height = 19f * spent
            drawPath(Path().apply {
                moveTo(18f, 56f)
                lineTo(18f, 54f - height * 0.62f)
                quadraticTo(32f, 54f - height * 1.35f, 46f, 54f - height * 0.62f)
                lineTo(46f, 56f)
                close()
            }, sand)
        }
        // Les grains tombent du col jusqu'à la dune.
        if (fall != null && spent < 1f) {
            val bottom = 53f - 19f * spent
            for (i in 0 until 3) {
                val t = (fall + i / 3f) % 1f
                calamDot(Offset(32f, 31f + (bottom - 31f) * t * t), 1.7f, sand)
            }
        }
    }
    drawPath(Glass, frame, style = Stroke(2.6f, join = StrokeJoin.Round))
    for (y in listOf(5f, 53f)) drawRoundRect(frame, Offset(14f, y), Size(36f, 6f), CornerRadius(3f))
}

/** Le socle et le sable du sablier sur le fond de l'app. */
val HourglassFrame: Color = Brand.Emerald
