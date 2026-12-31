package io.github.leroyjg.arabe.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.MultiParagraphIntrinsics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.content.TableBlock
import io.github.leroyjg.arabe.engine.TableColumns
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.ReadingPrefs
import io.github.leroyjg.arabe.ui.text.isArabicOnly
import io.github.leroyjg.arabe.ui.text.rememberRichText
import io.github.leroyjg.arabe.ui.text.richTextStyle
import kotlin.math.ceil

/** Une case prête à mesurer : son texte et son style. */
private class CellText(val text: AnnotatedString, val style: TextStyle, val rtl: Boolean) {
    fun styled(scale: Float): TextStyle = richTextStyle(text, style.copy(fontSize = style.fontSize * scale), rtl = rtl)
}

private typealias Cells = List<List<CellText>>

/** Ce qui change la mesure d'un tableau. */
private fun Cells.contents() = map { row -> row.map { it.text to it.style } }

/** Marge de chaque côté d'une case ; plus étroite au-delà de quatre colonnes, et en dernier recours. */
private val CELL_MARGIN = 8.dp
private val NARROW_MARGIN = 6.dp
private val LAST_MARGIN = 4.dp

/** Les cases d'un tableau, l'en-tête d'abord, avec l'arabe à la taille que donnent [prefs]. */
@Composable
private fun rememberCells(block: TableBlock, prefs: ReadingPrefs): Cells {
    val headerStyle = MaterialTheme.typography.labelLarge
    val cellStyle = MaterialTheme.typography.bodyMedium
    return (listOf(block.header) + block.rows).mapIndexed { r, row ->
        val style = if (r == 0) headerStyle else cellStyle
        row.map { cell -> CellText(rememberRichText(cell, style.fontSize, keepHarakat = true, prefs), style, isArabicOnly(cell)) }
    }
}

/**
 * Tableau d'une astuce. Les colonnes prennent la largeur que demande leur contenu, pour qu'aucun mot ne soit coupé en deux
 * (un mot arabe coupé ne se lit plus) : voir [TableColumns]. Trop étroit pour l'arabe à sa taille, il le montre un peu plus petit, plutôt que
 * de rapetisser aussi le français ou de défiler.
 */
@Composable
internal fun TipTable(block: TableBlock) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val roomy = rememberCells(block, LocalReadingPrefs.current)
    val compact = rememberCells(block, LocalReadingPrefs.current.compact())
    val density = LocalDensity.current
    val resolver = LocalFontFamilyResolver.current
    val margin = if (block.header.size > 4) NARROW_MARGIN else CELL_MARGIN
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val available = constraints.maxWidth.toFloat()
        val (rows, plan) = remember(roomy.contents(), compact.contents(), density, resolver, available) {
            fun planned(cells: Cells) = TableColumns.plan(with(density) { listOf((margin * 2).toPx(), (LAST_MARGIN * 2).toPx()) }, available) { scale ->
                val sizes = cells.map { row -> row.map { MultiParagraphIntrinsics(it.text, it.styled(scale), emptyList(), density, resolver) } }
                // Arrondi au-dessus, avec un pixel de plus : un mot ne doit pas se couper pour une fraction de pixel.
                fun widest(c: Int, size: (MultiParagraphIntrinsics) -> Float) = ceil(sizes.maxOf { size(it[c]) }) + 1f
                TableColumns.Needs(
                    words = block.header.indices.map { c -> widest(c) { it.minIntrinsicWidth } },
                    lines = block.header.indices.map { c -> widest(c) { it.maxIntrinsicWidth } },
                )
            }
            val wished = planned(roomy)
            val spare = if (wished.scale < 1f) planned(compact) else wished
            if (wished.asReadableAs(spare)) roomy to wished else compact to spare
        }
        val side = with(density) { (plan.margin / 2).toDp() }
        val scroll = rememberScrollState()
        Column {
            // Un tableau trop large (très rare) : rien ne montrerait sinon qu'il a une colonne de plus à droite.
            if (plan.scrolls) {
                Text(
                    stringResource(R.string.table_swipe),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp).alpha(if (scroll.canScrollForward) 1f else 0f),
                )
            }
            Column(Modifier.clip(shape).border(1.dp, scheme.outline, shape).then(if (plan.scrolls) Modifier.horizontalScroll(scroll) else Modifier)) {
                rows.forEachIndexed { r, row ->
                    Row(
                        if (r == 0) Modifier.background(scheme.surfaceVariant) else Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEachIndexed { c, cell ->
                            Box(Modifier.width(with(density) { plan.widths[c].toDp() }).padding(horizontal = side, vertical = 6.dp)) {
                                Text(cell.text, style = cell.styled(plan.scale))
                            }
                        }
                    }
                }
            }
        }
    }
}
