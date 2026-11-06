package io.github.leroyjg.arabe.ui.activity

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import io.github.leroyjg.arabe.ui.text.ArabicText
import io.github.leroyjg.arabe.ui.text.RichText

/**
 * Comment s'affichent les consignes **par défaut** de l'écran en cours : français seul, arabe puis
 * français, ou arabe avec le français sur un appui. Il vient du palier d'immersion du chapitre et du
 * réglage de l'utilisateur (voir [io.github.leroyjg.arabe.content.Immersion]).
 */
val LocalInstructionStyle = staticCompositionLocalOf { InstructionStyle.FRENCH }

/**
 * La consigne d'un exercice. Une consigne écrite à la main dans le contenu ([explicit]) s'affiche
 * toujours en français, telle quelle ; sinon on prend la consigne par défaut du type d'exercice,
 * en français ([french]) ou en arabe ([arabic]) selon le style.
 */
@Composable
fun InstructionLine(explicit: String?, @StringRes french: Int, @StringRes arabic: Int) {
    val style = LocalInstructionStyle.current
    if (explicit != null || style == InstructionStyle.FRENCH) {
        Instruction(explicit ?: stringResource(french))
        return
    }
    val textFr = stringResource(french)
    var helpOpen by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ArabicText(
            stringResource(arabic),
            size = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            keepHarakat = true,
        )
        if (style == InstructionStyle.BOTH || helpOpen) {
            RichText(
                textFr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            TextButton(onClick = { helpOpen = true }) { Text(stringResource(R.string.instruction_help_fr)) }
        }
    }
}
