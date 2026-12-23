@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.activity

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.ui.LouraIcon
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.RichText
import io.github.leroyjg.arabe.ui.text.arabicStyle
import io.github.leroyjg.arabe.ui.theme.AppTheme

/** Lettres qui ne s'attachent jamais à la lettre suivante (pas de trait de liaison après elles). */
private const val NON_JOINING = "اأإآٱدذرزوؤءة"

/** Opacité du curseur qui clignote. */
@Composable
private fun caretAlpha(active: Boolean): Float {
    if (!active) return 0f
    val transition = rememberInfiniteTransition(label = "curseur")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(530, easing = LinearEasing), RepeatMode.Reverse),
        label = "curseur",
    )
    return if (alpha > 0.5f) 1f else 0f
}

/** Le texte tapé, suivi du curseur (un trait vert à la fin, du côté gauche en arabe). */
private fun typedWithCaret(typed: String, caret: Color): AnnotatedString = buildAnnotatedString {
    append(typed)
    withStyle(SpanStyle(color = caret)) { append("‏|") }
}

/** Zone de réponse : l'arabe tapé au clavier intégré, en grand, avec ses harakat toujours visibles. */
@Composable
fun AnswerField(typed: String, active: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val size = 30.sp * LocalReadingPrefs.current.arabicScale
    val caret = AppTheme.colors.accent.copy(alpha = caretAlpha(active))
    Box(
        modifier.fillMaxWidth()
            .heightIn(min = 72.dp)
            .background(scheme.surfaceContainerLow, RoundedCornerShape(16.dp))
            .border(2.dp, if (active) scheme.primary else scheme.outline, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        if (typed.isEmpty()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.typing_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(AnnotatedString("|"), style = arabicStyle(size), color = caret)
            }
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    typedWithCaret(typed, caret),
                    style = arabicStyle(size).copy(textAlign = TextAlign.Start, color = scheme.onSurface),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Phrase à trou à écrire : la traduction, puis la phrase arabe où la case dorée en pointillés reçoit
 * ce que l'élève tape. Collée à un début de mot (« ذَهَبْ » + case), la case suit un trait de liaison.
 */
@Composable
fun GapSentence(sentence: String, translation: String, typed: String, active: Boolean, keepHarakat: Boolean) {
    val size: TextUnit = 30.sp
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RichText(
            translation,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (word in sentence.split(' ').filter { it.isNotEmpty() }) {
                    val at = word.indexOf("{0}")
                    if (at < 0) {
                        ArabicText(word, size = size, keepHarakat = keepHarakat)
                        continue
                    }
                    val before = word.substring(0, at)
                    val after = word.substring(at + 3)
                    // Le début de mot finit-il par une lettre qui s'attache à la suivante ?
                    val last = before.trimEnd { ArabicScript.isMark(it) }.lastOrNull()
                    val joins = last != null && ArabicScript.isLetter(last) && last !in NON_JOINING
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (before.isNotEmpty()) {
                            ArabicText(if (joins) before + ArabicScript.TATWEEL else before, size = size, keepHarakat = keepHarakat)
                        }
                        GapSlot(typed, active, size)
                        if (after.isNotEmpty()) ArabicText(after, size = size, keepHarakat = keepHarakat)
                    }
                }
            }
        }
    }
}

/** La case à remplir : fond doré pâle, bord en pointillés, le texte tapé et le curseur. */
@Composable
private fun GapSlot(typed: String, active: Boolean, size: TextUnit) {
    val gold = MaterialTheme.colorScheme.secondary
    val fill = MaterialTheme.colorScheme.secondaryContainer
    val caret = AppTheme.colors.accent.copy(alpha = caretAlpha(active))
    val scaled = size * LocalReadingPrefs.current.arabicScale
    Box(
        Modifier
            .keepVisible(active, typed)
            .defaultMinSize(minWidth = 84.dp)
            .drawBehind {
                val radius = CornerRadius(12.dp.toPx())
                drawRoundRect(fill, cornerRadius = radius)
                drawRoundRect(
                    gold,
                    cornerRadius = radius,
                    style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx()))),
                )
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            typedWithCaret(typed, caret),
            style = arabicStyle(scaled).copy(color = MaterialTheme.colorScheme.onSecondaryContainer),
        )
    }
}

/** Petite aide sous la question (verbe de départ, sujet…). */
@Composable
fun WritingHint(hint: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.Top) {
        LouraIcon(LouraIcon.BULB, Modifier.padding(end = 8.dp, top = 2.dp), size = 20.dp)
        RichText(
            hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}
