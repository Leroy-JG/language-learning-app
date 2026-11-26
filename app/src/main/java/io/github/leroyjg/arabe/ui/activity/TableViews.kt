package io.github.leroyjg.arabe.ui.activity

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.AnswerMatcher
import io.github.leroyjg.arabe.engine.PreparedTable
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.theme.AppTheme

/**
 * Tableau à remplir (cours de sarf) : les colonnes se lisent de droite à gauche, comme sur la feuille du professeur.
 * Toucher une case à écrire la rend active ; le clavier arabe (en bas de l'écran) écrit dans la case active.
 * À la correction, chaque case passe au vert ou au rouge, et une case fausse montre la réponse attendue.
 */
@Composable
fun FillTableContent(p: PreparedTable, vm: PlayerViewModel, playback: Playback) {
    val screen = p.screen
    val scheme = MaterialTheme.colorScheme
    val checked = vm.feedback != null
    val results = vm.tableResults
    // Les mots sont plus petits quand il y a quatre colonnes (largeur d'un téléphone).
    val wordSize = if (screen.columns.size >= 4) 16.sp else 20.sp
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InstructionLine(screen.instruction, R.string.instruction_fill_table, R.string.consigne_ar_fill_table, screen.instructionAr)
        ContextView(screen, playback)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    screen.columns.forEach { header ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            ArabicText(header, size = 15.sp, color = scheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                screen.rows.forEachIndexed { r, row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.cells.forEachIndexed { c, cell ->
                            val w = p.writableIndex(r, c)
                            if (w == null) {
                                GivenCell(cell.given.orEmpty(), wordSize, screen.harakat, Modifier.weight(1f))
                            } else {
                                WritableCell(
                                    typed = vm.tableInputs.getOrElse(w) { "" },
                                    expected = p.writable[w].answers.first(),
                                    result = results?.getOrNull(w),
                                    focused = !checked && vm.tableFocus == w,
                                    checked = checked,
                                    size = wordSize,
                                    onClick = { if (!checked) vm.tableFocus = w },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
        if (checked) {
            // Le sens de chaque ligne, une fois corrigé.
            screen.rows.mapNotNull { it.fr }.forEach { fr ->
                RichText(fr, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        } else if (p.writable.size > 1) {
            TextButton(onClick = { vm.tableFocus = (vm.tableFocus + 1) % p.writable.size }) {
                Text(stringResource(R.string.table_next_cell))
            }
        }
        screen.hint?.let { WritingHint(it) }
    }
}

@Composable
private fun GivenCell(text: String, size: androidx.compose.ui.unit.TextUnit, keepHarakat: Boolean, modifier: Modifier) {
    Box(
        modifier
            .heightIn(min = 56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { ArabicText(text, size = size, fontWeight = FontWeight.Bold, keepHarakat = keepHarakat) }
}

@Composable
private fun WritableCell(
    typed: String,
    expected: String,
    result: AnswerMatcher.Result?,
    focused: Boolean,
    checked: Boolean,
    size: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val scheme = MaterialTheme.colorScheme
    val (border, background) = when {
        checked && result?.verdict == AnswerMatcher.Verdict.WRONG -> colors.wrong to colors.wrongContainer
        checked && result?.verdict == AnswerMatcher.Verdict.CORRECT_WITH_REMARK -> colors.remark to colors.remarkContainer
        checked -> colors.correct to colors.correctContainer
        focused -> scheme.primary to scheme.surface
        else -> scheme.outline to scheme.surface
    }
    Column(
        modifier
            .heightIn(min = 56.dp)
            .background(background, RoundedCornerShape(12.dp))
            .border(BorderStroke(if (focused || checked) 2.dp else 1.dp, border), RoundedCornerShape(12.dp))
            .clickable(enabled = !checked, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (typed.isEmpty()) {
            Text("…", style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
        } else {
            ArabicText(typed, size = size, keepHarakat = true)
        }
        // Une case fausse montre ce qui était attendu.
        if (checked && result?.verdict == AnswerMatcher.Verdict.WRONG) {
            ArabicText(expected, size = size, color = colors.correct, fontWeight = FontWeight.Bold, keepHarakat = true)
        }
    }
}
