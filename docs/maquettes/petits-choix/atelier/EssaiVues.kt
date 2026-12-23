package lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.review.Mastery
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand

private const val PENTE = 0.44f

fun DrawScope.plume(x0: Float, x1: Float, y0: Float, y1: Float, c: Color, pente: Float = PENTE) {
    val p = (y1 - y0) * pente
    drawPath(Path().apply { moveTo(x0 + p, y0); lineTo(x1 + p, y0); lineTo(x1, y1); lineTo(x0, y1); close() }, c)
}

/** L'avancement d'une leçon ou d'un tome : « bec » (un trait dont la pointe dorée avance) ou « points ». */
@Composable
fun EssaiAvance(mode: String, f: Float, modifier: Modifier) {
    val vert = MaterialTheme.colorScheme.primary; val vide = MaterialTheme.colorScheme.surfaceVariant; val or = AppTheme.colors.gold
    val eteint = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val h = size.height
        if (mode == "bec") {
            val p = h * PENTE; val w = size.width - p; val bec = 12.dp.toPx(); val fente = 2.5.dp.toPx()
            plume(0f, w, 0f, h, vide)
            if (f > 0f) {
                val x = (bec + fente + (w - bec - fente) * f).coerceAtMost(w)
                plume(0f, x, 0f, h, MaterialThemeFond)
                plume(0f, x - bec - fente, 0f, h, vert); plume(x - bec, x, 0f, h, or)
            }
        } else {
            val n = 14; val r = h * 0.48f; val pas = (size.width - 2 * r) / (n - 1); val faits = (f * n).toInt()
            for (i in 0 until n) calamDot(Offset(r + i * pas, h / 2), if (i == faits && f > 0f) r * 1.25f else r, if (i < faits) vert else if (i == faits && f > 0f) or else eteint.copy(alpha = 0.55f))
        }
    }
}
private val MaterialThemeFond = Color(0xFFF6F4EE)

/** La maîtrise d'un mot : « trait » (un petit trait en trois parts) ou « points » (trois points de calame). */
@Composable
fun EssaiMaitrise(mode: String, m: Mastery?, modifier: Modifier) {
    val n = when (m) { null -> 0; Mastery.WEAK -> 1; Mastery.MEDIUM -> 2; Mastery.STRONG -> 3 }
    val c = m?.let { AppTheme.colors.forMastery(it) } ?: Color.Transparent
    val vide = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    if (mode == "trait") Canvas(modifier.size(38.dp, 11.dp)) {
        val p = size.height * PENTE; val f = 2.5.dp.toPx(); val w = (size.width - p - 2 * f) / 3
        for (i in 0..2) plume(i * (w + f), i * (w + f) + w, 0f, size.height, if (i < n) c else vide)
    } else Canvas(modifier.size(36.dp, 11.dp)) {
        val r = size.height / 2
        for (i in 0..2) calamDot(Offset(r + i * (size.width - 2 * r) / 2, r), r, if (i < n) c else vide)
    }
}

/** Le bouton pour écouter : « or » (vert et doré, sans rond) ou « plein » (un rond vert, une onde dorée). */
@Composable
fun EssaiEcoute(mode: String, onClick: () -> Unit, modifier: Modifier, size: Dp) {
    val vert = MaterialTheme.colorScheme.primary; val or = AppTheme.colors.gold
    val corps = PathParser().parsePathString("M3.4 9.2H7.2L12.4 4.6C13 4.1 13.8 4.5 13.8 5.3V18.7C13.8 19.5 13 19.900 12.4 19.4L7.2 14.8H3.4A1.4 1.4 0 0 1 2 13.4V10.6A1.4 1.4 0 0 1 3.4 9.2Z").toPath()
    val ondes = PathParser().parsePathString("M17 9.2A4 4 0 0 1 17 14.8M19.6 6.6A7.7 7.7 0 0 1 19.6 17.4").toPath()
    val fond = if (mode == "plein") Modifier.background(vert, CircleShape) else Modifier
    Box(modifier.size(size).clip(CircleShape).then(fond).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size * (if (mode == "plein") 0.56f else 0.78f))) {
            scale(this.size.minDimension / 24f, pivot = Offset.Zero) {
                drawPath(corps, if (mode == "plein") Color.White else vert)
                drawPath(ondes, if (mode == "plein") Brand.Gold else or, style = Stroke(2.5f, cap = StrokeCap.Round))
            }
        }
    }
}

/** Le titre d'un encadré : « souligne » (un trait de calame dessous) ou « icone ». */
@Composable
fun EssaiTitreNote(mode: String, titre: String, ton: String, trait: Color) {
    val style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    if (mode == "souligne") {
        Text(titre, Modifier.padding(bottom = 7.dp).drawBehind {
            val h = 5.dp.toPx(); val y = size.height + 1.dp.toPx(); plume(-2.dp.toPx(), size.width * 0.82f, y, y + h, trait)
            plume(size.width * 0.82f + 4.dp.toPx(), size.width * 0.82f + 13.dp.toPx(), y, y + h, trait)
        }, style = style)
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        when (ton) {
            "WARNING" -> Canvas(Modifier.size(24.dp)) {
                val r = size.minDimension / 2; calamDot(center, r, Color(0xFFC95F45))
                drawLine(Color.White, Offset(center.x, center.y - r * .42f), Offset(center.x, center.y + r * .12f), 2.6.dp.toPx(), StrokeCap.Round); calamDot(Offset(center.x, center.y + r * .45f), 2.dp.toPx(), Color.White)
            }
            "MEMO" -> LouraIcon(LouraIcon.PEN, size = 23.dp)
            else -> LouraIcon(LouraIcon.BULB, size = 23.dp)
        }
        Text(titre, style = style)
    }
}
