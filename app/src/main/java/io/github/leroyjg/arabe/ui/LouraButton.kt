package io.github.leroyjg.arabe.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.theme.Brand

/*
 * Le bouton principal d'un écran : un aplat vert qui finit par la pointe dorée du logo, séparée de lui par la même coupe en
 * biais. Un seul par écran ; les autres boutons (« Voir la leçon », « Fermer ») sont en contour ([OutlineButton]) ou en texte ([QuietButton]).
 */

private val Corners = RoundedCornerShape(16.dp)

/** La pente de la coupe, celle du bec du lām, et ce qu'elle avance au plus sur un bouton très haut (gros caractères). */
private const val LEAN = 0.44f
private val MaxLean = 26.dp
private val Slit = 4.dp

/** Peint le corps du bouton et son bec, large de [nib] en haut. */
private fun DrawScope.body(color: Color, nibColor: Color, nib: Dp) {
    val lean = (size.height * LEAN).coerceAtMost(MaxLean.toPx())
    val end = size.width - nib.toPx()
    val cut = end - Slit.toPx()
    drawPath(slanted(0f, cut, 0f, cut - lean), color)
    drawPath(slanted(end, size.width, end - lean, size.width), nibColor)
}

private fun DrawScope.slanted(topLeft: Float, topRight: Float, bottomLeft: Float, bottomRight: Float) = Path().apply {
    moveTo(topLeft, 0f)
    lineTo(topRight, 0f)
    lineTo(bottomRight, size.height)
    lineTo(bottomLeft, size.height)
    close()
}

/** Le bouton principal, large comme son écran ([modifier]) ou, avec [small], comme son texte (fenêtres, écrans vides). */
@Composable
fun LouraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
    onColor: Color = MaterialTheme.colorScheme.onPrimary,
    small: Boolean = false,
) {
    val off = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val nib = if (small) 16.dp else 22.dp
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = if (small) 46.dp else 56.dp)
            .clip(Corners)
            .drawBehind { body(if (enabled) color else off, if (enabled) Brand.Gold else off, nib) },
        shape = Corners,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = onColor,
            disabledContainerColor = Color.Transparent,
        ),
        // Le texte ne touche jamais la coupe ; sur un grand bouton, il reste au milieu.
        contentPadding = if (small) PaddingValues(start = 22.dp, end = 50.dp, top = 8.dp, bottom = 8.dp) else PaddingValues(horizontal = 56.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = if (small) 16.sp else 17.sp), textAlign = TextAlign.Center)
    }
}

/** Le même bouton, posé au-dessus d'une liste : son bec porte [icon] (une flèche, un départ). */
@Composable
fun LouraFloatingButton(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // La fente est peinte : la liste qui défile dessous ne doit pas s'y voir.
    Surface(onClick = onClick, modifier = modifier, shape = Corners, color = scheme.background, contentColor = scheme.onPrimary, shadowElevation = 8.dp) {
        Row(
            Modifier.drawBehind { body(scheme.primary, Brand.Gold, 36.dp) }.heightIn(min = 56.dp).padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f, fill = false)) { content() }
            Spacer(Modifier.width(30.dp))
            Icon(icon, contentDescription = null, tint = Brand.EmeraldDeep, modifier = Modifier.size(26.dp))
        }
    }
}

/** Un bouton discret, fait d'un seul texte (« Fermer », « Pourquoi ? ») : vert le jour, blanc la nuit. */
@Composable
fun QuietButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) =
    TextButton(onClick, modifier, enabled, colors = ButtonDefaults.textButtonColors(contentColor = AppTheme.colors.accent), content = content)

/** Un bouton en contour, pour une seconde action (« Voir la leçon ») : son texte est vert le jour, blanc la nuit. */
@Composable
fun OutlineButton(onClick: () -> Unit, modifier: Modifier = Modifier, shape: Shape = Corners, content: @Composable RowScope.() -> Unit) =
    OutlinedButton(onClick, modifier, shape = shape, colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.colors.accent), content = content)
