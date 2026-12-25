package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.ui.theme.AppTheme

/*
 * Les marques de Loura, tirées de la calligraphie arabe : le point du calame (la nuqṭa, un losange : la plume posée une
 * fois) et le trait aux bouts coupés en biais, comme le bec doré du logo. Elles servent de puce, de séparateur, de jauge et de
 * surligneur.
 */

/** Dessine un point de calame centré sur [center] ; [radius] : la moitié de sa hauteur. */
fun DrawScope.calamDot(center: Offset, radius: Float, color: Color) {
    val lean = radius * 0.16f
    val path = Path().apply {
        moveTo(center.x + lean, center.y - radius)
        lineTo(center.x + radius, center.y + lean)
        lineTo(center.x - lean, center.y + radius)
        lineTo(center.x - radius, center.y - lean)
        close()
    }
    drawPath(path, color)
}

/** La pente des bouts d'un trait de calame, celle du bec du logo. */
const val CALAM_LEAN = 0.44f

/** Dessine un morceau de trait de calame de [from] à [to], haut comme le dessin, aux bouts coupés en biais. */
fun DrawScope.calamStroke(from: Float, to: Float, color: Color) {
    val lean = size.height * CALAM_LEAN
    val path = Path().apply {
        moveTo(from + lean, 0f)
        lineTo(to + lean, 0f)
        lineTo(to, size.height)
        lineTo(from, size.height)
        close()
    }
    drawPath(path, color)
}

@Composable
fun CalamDot(color: Color, modifier: Modifier = Modifier, size: Dp = 5.dp) {
    Canvas(modifier.size(size)) { calamDot(center, this.size.minDimension / 2, color) }
}

/** Une puce : un point de calame, posé sur la première ligne d'écriture de [content] (un texte, à qui donner le modificateur). */
@Composable
fun DotItem(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
    Row(modifier.fillMaxWidth()) {
        CalamDot(AppTheme.colors.gold, Modifier.alignBy { it.measuredHeight }, size = 9.dp)
        Spacer(Modifier.width(10.dp))
        content(Modifier.weight(1f).alignByBaseline())
    }
}

/** De courtes informations sur une ligne, séparées par un point de calame : « Grammaire ◆ 5 min ». */
@Composable
fun MetaLine(vararg parts: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyMedium) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        parts.forEachIndexed { i, part ->
            if (i > 0) CalamDot(MaterialTheme.colorScheme.outline)
            Text(part, style = style, color = color)
        }
    }
}

/** Titre d'une partie d'un écran (réglages, badges, régularité). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, lineHeight = 26.sp),
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = align,
        modifier = modifier,
    )
}

/** Passe un trait de surligneur sous le texte : large, un peu incurvé, aux bouts coupés en biais comme par un calame. */
fun Modifier.highlighted(color: Color): Modifier = drawBehind {
    val top = size.height * 0.36f
    val bottom = size.height * 0.96f
    val slant = (bottom - top) * 0.38f
    val left = -6.dp.toPx()
    val right = size.width - left
    val bend = 1.6.dp.toPx()
    val stroke = Path().apply {
        moveTo(left + slant, top + bend)
        quadraticTo(size.width * 0.45f, top - bend * 0.4f, right + slant, top)
        lineTo(right, bottom - bend)
        quadraticTo(size.width * 0.55f, bottom + bend * 0.5f, left, bottom)
        close()
    }
    drawPath(stroke, color)
}

/**
 * La nuit, un mot dont la couleur apprend quelque chose (nom, verbe ou particule ; la réponse attendue) s'écrit en blanc sur son
 * encre [ink] : posée telle quelle sur le noir, l'encre du jour se lirait mal. Le jour, ne fait rien. À donner avec la couleur de
 * texte [io.github.leroyjg.arabe.ui.theme.AppColors.text]. Au ras du mot : l'encre ne doit pas recouvrir ses voisins.
 */
@Composable
fun Modifier.inkLabel(ink: Color): Modifier = if (AppTheme.colors.dark) inkMark(ink) else this

/** Un court trait d'encre derrière un mot ou un nombre, à sa taille, coupé en biais comme par un calame. */
fun Modifier.inkMark(ink: Color): Modifier = drawBehind {
    val edge = 3.5.dp.toPx()
    val lean = 4.dp.toPx()
    val top = size.height * 0.24f
    val bottom = size.height * 0.97f
    val label = Path().apply {
        moveTo(lean - edge, top)
        lineTo(size.width + edge, top)
        lineTo(size.width + edge - lean, bottom)
        lineTo(-edge, bottom)
        close()
    }
    drawPath(label, ink)
}

// ---------------------------------------------------------------- compteurs et chiffres

/** Un compteur de l'en-tête (série de jours, badges) : une image et son nombre ; un appui ouvre le détail. */
@Composable
fun HeaderCount(count: Int, description: String, onClick: () -> Unit, image: @Composable () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                stateDescription = "$count"
            }
            .padding(horizontal = 9.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        image()
        Text("$count", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
    }
}

/** Des chiffres côte à côte, séparés par un filet. */
@Composable
fun FigureRow(modifier: Modifier = Modifier, vararg figures: @Composable (Modifier) -> Unit) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
        figures.forEachIndexed { i, figure ->
            if (i > 0) VerticalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            figure(Modifier.weight(1f))
        }
    }
}

/** Un chiffre et, dessous, ce qu'il compte. */
@Composable
fun Figure(value: String, label: String, modifier: Modifier = Modifier, icon: LouraIcon? = null) {
    Column(modifier.padding(horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (icon != null) LouraIcon(icon, size = 24.dp)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}
