@file:OptIn(ExperimentalLayoutApi::class)

package io.github.leroyjg.arabe.ui.activity

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.audio.Sound
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.Tense
import io.github.leroyjg.arabe.conjugation.VerbTable
import io.github.leroyjg.arabe.content.DialogueLine
import io.github.leroyjg.arabe.content.Gloss
import io.github.leroyjg.arabe.content.GlossKind
import io.github.leroyjg.arabe.content.GlossTag
import io.github.leroyjg.arabe.content.WordClass
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.conjugation.VerbSheet
import io.github.leroyjg.arabe.ui.theme.AppTheme
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText

/**
 * Le texte arabe d'une réplique. Ses mots cliquables (docs/dialogues.md § 5) sont soulignés en pointillé : on les
 * touche, ils sont prononcés seuls (voix [voiceKey] du personnage) et une bulle donne leur sens et leur analyse. Le
 * pointillé est toujours gris (demande de l'utilisateur, 16 décembre : sa couleur aurait trahi la nature du mot) ;
 * la couleur nom / verbe / particule n'apparaît qu'une fois le mot touché, sur le mot et dans la bulle.
 */
@Composable
internal fun DialogueLineText(line: DialogueLine, voiceKey: String?, playback: Playback) {
    if (line.glosses.isEmpty()) {
        ArabicText(line.ar, size = 26.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
        return
    }
    val glosses = remember(line) { line.glosses.associateBy { it.w } }
    val classes = remember(line) {
        line.glosses.associate { g ->
            g.w to GlossTag.parse(g.tags)?.let { GlossTag.wordClass(it, line.words.getOrElse(g.w) { "" }) }
        }
    }
    var open by remember(line) { mutableStateOf<Int?>(null) }
    val conjugations by LocalAppContainer.current.content.conjugations.collectAsStateWithLifecycle()
    // Le tableau du verbe touché s'ouvre par-dessus le dialogue, au temps du mot.
    var table by remember(line) { mutableStateOf<Pair<VerbTable, Tense>?>(null) }
    table?.let { (verb, tense) -> VerbSheet(playback.course, verb, onDismiss = { table = null }, initialTense = tense) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            line.words.forEachIndexed { i, word ->
                val gloss = glosses[i]
                if (gloss == null) {
                    ArabicText(word, size = 26.sp)
                } else {
                    val spoken = GlossTag.spoken(word)
                    val accent = wordClassColor(classes[i])
                    Box {
                        ArabicText(
                            word,
                            size = 26.sp,
                            color = if (open == i) accent else Color.Unspecified,
                            modifier = Modifier
                                .dottedUnderline(MaterialTheme.colorScheme.outline)
                                .clickable {
                                    open = i
                                    playback.play(Sound.OfText(spoken, voiceKey))
                                },
                        )
                        if (open == i) {
                            Popup(
                                popupPositionProvider = remember { BelowWord(gapPx = 8) },
                                onDismissRequest = { open = null },
                                properties = PopupProperties(focusable = true),
                            ) {
                                // La bulle est en français : elle se lit de gauche à droite.
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    val found = remember(conjugations, gloss) {
                                        val tense = ConjugationIndex.tense(gloss.tags)
                                        conjugations?.ofGloss(spoken, gloss.tags)?.let { verb -> tense?.let { verb to it } }
                                    }
                                    GlossBubble(
                                        spoken,
                                        gloss,
                                        classes[i],
                                        onOpenTable = found?.let { cell ->
                                            {
                                                open = null
                                                table = cell
                                            }
                                        },
                                        onReplay = { playback.play(Sound.OfText(spoken, voiceKey)) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** La couleur d'un nom, d'un verbe ou d'une particule ; celle de l'app pour une expression. */
@Composable
private fun wordClassColor(wordClass: WordClass?): Color = when (wordClass) {
    WordClass.NOUN -> AppTheme.colors.wordNoun
    WordClass.VERB -> AppTheme.colors.wordVerb
    WordClass.PARTICLE -> AppTheme.colors.wordParticle
    null -> MaterialTheme.colorScheme.primary
}

@StringRes
private fun WordClass.label(): Int = when (this) {
    WordClass.NOUN -> R.string.gloss_class_noun
    WordClass.VERB -> R.string.gloss_class_verb
    WordClass.PARTICLE -> R.string.gloss_class_particle
}

/** Souligne d'un trait pointillé, sous les lettres (la boîte du texte arabe est haute : marge des voyelles). */
private fun Modifier.dottedUnderline(color: Color): Modifier = drawBehind {
    val y = size.height * 0.86f
    drawLine(
        color = color,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 1.6.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
    )
}

/** Place la bulle sous le mot, centrée sur lui et gardée dans l'écran ; au-dessus s'il n'y a pas la place dessous. */
private class BelowWord(private val gapPx: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val x = (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(0, maxX)
        val below = anchorBounds.bottom + gapPx
        val y = if (below + popupContentSize.height <= windowSize.height) {
            below
        } else {
            (anchorBounds.top - gapPx - popupContentSize.height).coerceAtLeast(0)
        }
        return IntOffset(x, y)
    }
}

@Composable
private fun GlossBubble(word: String, gloss: Gloss, wordClass: WordClass?, onOpenTable: (() -> Unit)?, onReplay: () -> Unit) {
    val tags = remember(gloss.tags) { GlossTag.parse(gloss.tags).orEmpty() }
    val accent = wordClassColor(wordClass)
    var legend by remember(gloss) { mutableStateOf(false) }
    Card(
        modifier = Modifier.padding(horizontal = 12.dp).widthIn(min = 180.dp, max = 320.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SpeakerButton(onClick = onReplay, size = 36.dp)
                ArabicText(word, size = 28.sp, color = if (wordClass != null) accent else Color.Unspecified)
            }
            RichText(
                stringResource(R.string.gloss_meaning, gloss.fr),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            if (wordClass != null || tags.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (wordClass != null) {
                        RichText(
                            stringResource(wordClass.label()),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            modifier = Modifier
                                .background(accent.copy(alpha = 0.14f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }
                    if (tags.isNotEmpty()) {
                        Text(
                            glossLabel(tags),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
            gloss.note?.let {
                RichText(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onOpenTable != null) {
                OutlinedButton(onClick = onOpenTable, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text(stringResource(R.string.conjugation_open), style = MaterialTheme.typography.labelLarge)
                }
            }
            if (tags.isNotEmpty()) {
                if (legend) {
                    HorizontalDivider()
                    tags.forEach { tag ->
                        val short = stringResource(tag.abbreviation())
                        val full = stringResource(tag.fullName())
                        // « passé », « duel »… ne sont pas abrégés : rien à expliquer.
                        if (short != full) {
                            Text(
                                stringResource(R.string.gloss_legend_line, short, full),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    TextButton(onClick = { legend = true }, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.gloss_show_legend), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

/**
 * L'analyse en abrégé, par groupes séparés de « · » : pour un verbe, « v. présent · 3ᵉ p. m. sing. · acc. » ; pour
 * les autres mots, « n. m. plur. · acc. ».
 */
@Composable
private fun glossLabel(tags: List<GlossTag>): String {
    val verb = tags.first() == GlossTag.VERB
    val groups: List<List<GlossKind>> = if (verb) {
        listOf(
            listOf(GlossKind.NATURE, GlossKind.TENSE, GlossKind.VOICE),
            listOf(GlossKind.PERSON, GlossKind.GENDER, GlossKind.NUMBER),
            listOf(GlossKind.CASE),
        )
    } else {
        listOf(
            listOf(GlossKind.NATURE, GlossKind.PERSON, GlossKind.GENDER, GlossKind.NUMBER),
            listOf(GlossKind.CASE),
        )
    }
    return groups.mapNotNull { kinds ->
        val words = kinds.flatMap { kind -> tags.filter { it.kind == kind } }.map { stringResource(it.abbreviation()) }
        words.takeIf { it.isNotEmpty() }?.joinToString(" ")
    }.joinToString(" · ")
}

@StringRes
private fun GlossTag.abbreviation(): Int = when (this) {
    GlossTag.NOUN -> R.string.gloss_tag_n
    GlossTag.PROPER_NOUN -> R.string.gloss_tag_npr
    GlossTag.ADJECTIVE -> R.string.gloss_tag_adj
    GlossTag.VERBAL_NOUN -> R.string.gloss_tag_nact
    GlossTag.ACTIVE_PARTICIPLE -> R.string.gloss_tag_pa
    GlossTag.PASSIVE_PARTICIPLE -> R.string.gloss_tag_pp
    GlossTag.VERB -> R.string.gloss_tag_v
    GlossTag.PRONOUN -> R.string.gloss_tag_pron
    GlossTag.DEMONSTRATIVE -> R.string.gloss_tag_dem
    GlossTag.RELATIVE -> R.string.gloss_tag_rel
    GlossTag.INTERROGATIVE -> R.string.gloss_tag_interr
    GlossTag.ADVERB -> R.string.gloss_tag_adv
    GlossTag.PREPOSITION -> R.string.gloss_tag_prep
    GlossTag.PARTICLE -> R.string.gloss_tag_part
    GlossTag.EXPRESSION -> R.string.gloss_tag_expr
    GlossTag.PAST -> R.string.gloss_tag_passe
    GlossTag.PRESENT -> R.string.gloss_tag_present
    GlossTag.IMPERATIVE -> R.string.gloss_tag_imp
    GlossTag.PASSIVE -> R.string.gloss_tag_passif
    GlossTag.FIRST -> R.string.gloss_tag_p1
    GlossTag.SECOND -> R.string.gloss_tag_p2
    GlossTag.THIRD -> R.string.gloss_tag_p3
    GlossTag.MASCULINE -> R.string.gloss_tag_m
    GlossTag.FEMININE -> R.string.gloss_tag_f
    GlossTag.SINGULAR -> R.string.gloss_tag_sg
    GlossTag.DUAL -> R.string.gloss_tag_du
    GlossTag.PLURAL -> R.string.gloss_tag_pl
    GlossTag.NOMINATIVE -> R.string.gloss_tag_nom
    GlossTag.ACCUSATIVE -> R.string.gloss_tag_acc
    GlossTag.GENITIVE -> R.string.gloss_tag_gen
    GlossTag.INVARIABLE -> R.string.gloss_tag_inv
    GlossTag.JUSSIVE -> R.string.gloss_tag_jus
}

@StringRes
private fun GlossTag.fullName(): Int = when (this) {
    GlossTag.NOUN -> R.string.gloss_name_n
    GlossTag.PROPER_NOUN -> R.string.gloss_name_npr
    GlossTag.ADJECTIVE -> R.string.gloss_name_adj
    GlossTag.VERBAL_NOUN -> R.string.gloss_name_nact
    GlossTag.ACTIVE_PARTICIPLE -> R.string.gloss_name_pa
    GlossTag.PASSIVE_PARTICIPLE -> R.string.gloss_name_pp
    GlossTag.VERB -> R.string.gloss_name_v
    GlossTag.PRONOUN -> R.string.gloss_name_pron
    GlossTag.DEMONSTRATIVE -> R.string.gloss_name_dem
    GlossTag.RELATIVE -> R.string.gloss_name_rel
    GlossTag.INTERROGATIVE -> R.string.gloss_name_interr
    GlossTag.ADVERB -> R.string.gloss_name_adv
    GlossTag.PREPOSITION -> R.string.gloss_name_prep
    GlossTag.PARTICLE -> R.string.gloss_name_part
    GlossTag.EXPRESSION -> R.string.gloss_name_expr
    GlossTag.PAST -> R.string.gloss_name_passe
    GlossTag.PRESENT -> R.string.gloss_name_present
    GlossTag.IMPERATIVE -> R.string.gloss_name_imp
    GlossTag.PASSIVE -> R.string.gloss_name_passif
    GlossTag.FIRST -> R.string.gloss_name_p1
    GlossTag.SECOND -> R.string.gloss_name_p2
    GlossTag.THIRD -> R.string.gloss_name_p3
    GlossTag.MASCULINE -> R.string.gloss_name_m
    GlossTag.FEMININE -> R.string.gloss_name_f
    GlossTag.SINGULAR -> R.string.gloss_name_sg
    GlossTag.DUAL -> R.string.gloss_name_du
    GlossTag.PLURAL -> R.string.gloss_name_pl
    GlossTag.NOMINATIVE -> R.string.gloss_name_nom
    GlossTag.ACCUSATIVE -> R.string.gloss_name_acc
    GlossTag.GENITIVE -> R.string.gloss_name_gen
    GlossTag.INVARIABLE -> R.string.gloss_name_inv
    GlossTag.JUSSIVE -> R.string.gloss_name_jus
}
