package lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.CalamDot
import io.github.leroyjg.arabe.ui.calamDot
import io.github.leroyjg.arabe.ui.highlighted
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand

private const val PENTE = 0.44f // la pente du bec du logo

private fun DrawScope.poly(color: Color, p: List<Offset>, rayon: Float = 0f) {
    val path = Path().apply { moveTo(p[0].x, p[0].y); p.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    if (rayon <= 0f) drawPath(path, color)
    else drawIntoCanvas { it.drawPath(path, Paint().apply { this.color = color; pathEffect = PathEffect.cornerPathEffect(rayon) }) }
}

/** Le bouton principal : « bec » (le bout doré du logo) ou « calame » (un trait de plume plein). */
@Composable
fun EssaiBouton(text: String, enabled: Boolean, onClick: () -> Unit, color: Color?) {
    val scheme = MaterialTheme.colorScheme
    val fond = when { !enabled -> scheme.onSurface.copy(alpha = 0.12f); color != null -> color; else -> scheme.primary }
    val or = if (enabled) Brand.Gold else scheme.onSurface.copy(alpha = 0.12f)
    val encre = if (enabled) scheme.onPrimary else scheme.onSurface.copy(alpha = 0.38f)
    Box(
        Modifier.fillMaxWidth().height(56.dp)
            .then(if (Essai.bouton == "bec") Modifier.clip(RoundedCornerShape(16.dp)) else Modifier)
            .drawBehind {
                val h = size.height; val w = size.width; val pas = h * PENTE
                if (Essai.bouton == "bec") {
                    val x = w - 26.dp.toPx(); val fente = 4.dp.toPx()
                    poly(fond, listOf(Offset(0f, 0f), Offset(x, 0f), Offset(x - pas, h), Offset(0f, h)))
                    poly(or, listOf(Offset(x + fente, 0f), Offset(w, 0f), Offset(w, h), Offset(x - pas + fente, h)))
                } else {
                    val f = 5.dp.toPx(); val bec = 30.dp.toPx(); val r = 7.dp.toPx(); val p2 = pas * 0.62f
                    poly(fond, listOf(Offset(p2, 0f), Offset(w - bec - f, 0f), Offset(w - bec - f - p2, h), Offset(0f, h)), rayon = r)
                    poly(or, listOf(Offset(w - bec, 0f), Offset(w, 0f), Offset(w - p2, h), Offset(w - bec - p2, h)), rayon = r)
                }
            }
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp), color = encre) }
}

/** Le titre d'une correction : « maitre » (le trait du professeur) ou « surligne ». */
@Composable
fun EssaiTitre(mode: String, title: String, juste: Boolean, accent: Color, trait: Color) {
    val scheme = MaterialTheme.colorScheme
    if (mode == "surligne") {
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp), color = scheme.onSurface, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp).highlighted(trait))
        return
    }
    val or = AppTheme.colors.gold; val vert = scheme.primary
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(40.dp)) {
            scale(size.minDimension / 24f, pivot = Offset.Zero) {
                if (juste) {
                    poly(or, listOf(Offset(2.4f, 12.6f), Offset(6.1f, 10.4f), Offset(10.6f, 16.6f), Offset(8.2f, 20.2f)))
                    poly(vert, listOf(Offset(9.2f, 21.2f), Offset(11.4f, 17.0f), Offset(19.2f, 3.4f), Offset(22.6f, 5.2f), Offset(12.2f, 21.6f)))
                } else {
                    poly(accent, listOf(Offset(3.2f, 5.6f), Offset(6.6f, 3.2f), Offset(20.8f, 18.4f), Offset(17.6f, 20.9f)))
                    poly(accent, listOf(Offset(17.6f, 3.0f), Offset(21.0f, 5.2f), Offset(6.4f, 21.2f), Offset(3.0f, 18.8f)))
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp), color = scheme.onSurface)
    }
}

// Réglages : deux glissières aux curseurs en point de calame.
private fun DrawScope.reglages(trait: Color, point: Color, fond: Color) {
    val k = size.minDimension / 24f
    for ((y, x) in listOf(7.4f to 15.4f, 16.6f to 8.6f)) {
        drawLine(trait, Offset(3.2f * k, y * k), Offset(20.8f * k, y * k), 2.7f * k, StrokeCap.Round)
        calamDot(Offset(x * k, y * k), 5.9f * k, fond); calamDot(Offset(x * k, y * k), 4.4f * k, point)
    }
}

@Composable
fun EssaiBarre(labels: List<String>, tab: Int, onTab: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme; val or = AppTheme.colors.gold
    Row(Modifier.fillMaxWidth().background(scheme.surface).height(80.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { i, label ->
            val actif = i == tab
            val gris = Color(0xFF8B8E87)
            Column(Modifier.weight(1f).clickable { onTab(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                if (Essai.barre == "point") { if (actif) CalamDot(or, size = 9.dp) else Spacer(Modifier.size(9.dp)); Spacer(Modifier.height(5.dp)) }
                Box(
                    if (Essai.barre == "trait") Modifier.size(66.dp, 36.dp).drawBehind {
                        val h = size.height; val pas = h * PENTE
                        if (actif) poly(Color(0xFFCDEBDB), listOf(Offset(pas, 0f), Offset(size.width, 0f), Offset(size.width - pas, h), Offset(0f, h)), rayon = 5.dp.toPx())
                    } else Modifier,
                    contentAlignment = Alignment.Center,
                ) {
                    when (i) {
                        0 -> if (actif) LouraIcon(LouraIcon.BOOK, size = 27.dp) else LouraIcon(LouraIcon.BOOK, size = 27.dp, tint = gris)
                        1 -> if (actif) LouraIcon(LouraIcon.LOOP, size = 27.dp) else LouraIcon(LouraIcon.LOOP, size = 27.dp, tint = gris)
                        else -> Canvas(Modifier.size(27.dp)) { if (actif) reglages(scheme.primary, or, scheme.surface) else reglages(gris, gris, scheme.surface) }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = if (actif) FontWeight.Bold else FontWeight.Medium), color = if (actif) scheme.primary else scheme.onSurfaceVariant)
            }
        }
    }
}

/** Les trois chiffres de Réviser : « trait » (une ligne d'encre partagée en trois) ou « points » (trois points de calame). */
@Composable
fun EssaiBlocs(e: List<Triple<String, Int, Color>>) {
    val scheme = MaterialTheme.colorScheme
    val total = e.sumOf { it.second }.coerceAtLeast(1)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp).background(scheme.surface, RoundedCornerShape(18.dp)).padding(16.dp)) {
        if (Essai.blocs == "trait") {
            Canvas(Modifier.fillMaxWidth().height(24.dp)) {
                val fente = 4.dp.toPx(); val h = size.height; val pas = h * PENTE; val utile = size.width - pas - fente * 2
                var x = 0f
                e.forEach { (_, n, c) ->
                    val w = (utile * n / total).coerceAtLeast(18.dp.toPx())
                    poly(c, listOf(Offset(x + pas, 0f), Offset(x + w + pas, 0f), Offset(x + w, h), Offset(x, h)), rayon = 3.dp.toPx())
                    x += w + fente
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        Row(Modifier.fillMaxWidth()) {
            e.forEach { (label, n, c) ->
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    CalamDot(c, size = if (Essai.blocs == "points") 22.dp else 12.dp)
                    Spacer(Modifier.width(if (Essai.blocs == "points") 10.dp else 8.dp))
                    Column {
                        Text("$n", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, lineHeight = 27.sp))
                        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 17.sp), color = scheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
