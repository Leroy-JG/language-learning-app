package io.github.leroyjg.arabe.ui.activity

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.content.InstructionStyle
import io.github.leroyjg.arabe.ui.QuietButton
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText

/**
 * Comment s'affichent les consignes de l'écran en cours : français seul, arabe puis français, ou arabe
 * avec le français sur un appui. Il vient du palier d'immersion du chapitre et du réglage de
 * l'utilisateur (voir [io.github.leroyjg.arabe.content.Immersion]).
 */
val LocalInstructionStyle = staticCompositionLocalOf { InstructionStyle.FRENCH }

/**
 * Les rappels de règles (blocs `rappel` des astuces) s'ouvrent-ils en arabe, le français sur un appui ?
 * Vrai à partir du palier 5 du chapitre, ou si l'utilisateur a choisi « Arabe » (voir
 * [io.github.leroyjg.arabe.content.Immersion.rulesInArabic]).
 */
val LocalRulesInArabic = staticCompositionLocalOf { false }

/**
 * La carte d'un mot montre-t-elle d'abord ses synonymes, contraires et pluriel en arabe, puis la traduction
 * française ? Vrai à partir du palier 6 du chapitre, ou si l'utilisateur a choisi « Arabe » (voir
 * [io.github.leroyjg.arabe.content.Immersion.wordsInArabic]).
 */
val LocalWordsInArabic = staticCompositionLocalOf { false }

/**
 * L'explication française d'une correction s'ouvre-t-elle sur un bouton « Pourquoi ? » (la réponse juste, en
 * arabe, reste affichée d'office) ? Vrai à partir du palier 7 du chapitre, ou si l'utilisateur a choisi
 * « Arabe » (voir [io.github.leroyjg.arabe.content.Immersion.explanationOnDemand]).
 */
val LocalExplanationOnDemand = staticCompositionLocalOf { false }

/**
 * La consigne d'un exercice. Si le contenu en écrit une à la main ([explicit], en français), c'est elle
 * qui s'affiche, accompagnée de sa version arabe ([explicitAr]) quand le style le permet ; sinon on
 * prend la consigne par défaut du type d'exercice, en français ([french]) ou en arabe ([arabic]).
 */
@Composable
fun InstructionLine(explicit: String?, @StringRes french: Int, @StringRes arabic: Int, explicitAr: String? = null) {
    if (explicit != null) {
        ExplicitInstruction(explicit, explicitAr)
        return
    }
    val style = LocalInstructionStyle.current
    val textFr = stringResource(french)
    if (style == InstructionStyle.FRENCH) {
        Instruction(textFr)
        return
    }
    ArabicInstruction(stringResource(arabic), textFr, style)
}

/** Une consigne écrite à la main : en français, ou en arabe avec le français en aide si elle a une version arabe. */
@Composable
fun ExplicitInstruction(explicit: String, explicitAr: String?) {
    val style = LocalInstructionStyle.current
    if (explicitAr == null || style == InstructionStyle.FRENCH) {
        Instruction(explicit)
        return
    }
    ArabicInstruction(explicitAr, explicit, style)
}

/** La consigne arabe en grand ; le français juste dessous (style [InstructionStyle.BOTH]) ou derrière un bouton « FR ». */
@Composable
private fun ArabicInstruction(arabic: String, french: String, style: InstructionStyle) {
    var helpOpen by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ArabicText(
            arabic,
            size = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            keepHarakat = true,
        )
        if (style == InstructionStyle.BOTH || helpOpen) {
            RichText(
                french,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            QuietButton(onClick = { helpOpen = true }) { Text(stringResource(R.string.instruction_help_fr)) }
        }
    }
}

/**
 * La traduction française d'un énoncé arabe ([hint]) : tout de suite visible en style « Français » ou
 * « arabe puis français », sinon derrière un bouton « FR ».
 */
@Composable
fun HintLine(hint: String) {
    val style = LocalInstructionStyle.current
    var helpOpen by remember { mutableStateOf(false) }
    if (style != InstructionStyle.ARABIC || helpOpen) {
        RichText(
            hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    } else {
        QuietButton(onClick = { helpOpen = true }) { Text(stringResource(R.string.instruction_help_fr)) }
    }
}

/**
 * La traduction française d'un énoncé vrai/faux écrit en arabe ([french]). Elle n'est offerte que dans les
 * chapitres en immersion (ou si l'utilisateur a choisi « Arabe »), et **toujours derrière le bouton « FR »** :
 * un vrai/faux se fait en lisant l'arabe, la traduction affichée d'office supprimerait l'exercice. En style
 * « Français », rien ne change : l'exercice reste une lecture de l'arabe seul, comme avant.
 */
@Composable
fun StatementHintLine(french: String) {
    if (LocalInstructionStyle.current == InstructionStyle.FRENCH) return
    var helpOpen by remember { mutableStateOf(false) }
    if (helpOpen) {
        RichText(
            french,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    } else {
        QuietButton(onClick = { helpOpen = true }) { Text(stringResource(R.string.instruction_help_fr)) }
    }
}

