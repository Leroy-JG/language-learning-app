package io.github.leroyjg.arabe.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.DotItem
import io.github.leroyjg.arabe.ui.LouraButton
import io.github.leroyjg.arabe.ui.lamLogo
import io.github.leroyjg.arabe.ui.reading.WorldChoiceScreen
import io.github.leroyjg.arabe.ui.theme.AppTheme

/**
 * Message d'accueil des cours, la première fois qu'on les ouvre : par où commencer. Il ne se ferme que par son bouton (pas en
 * touchant à côté), pour être lu au moins une fois. Savoir si l'élève lit l'arabe a été demandé juste avant ([WorldChoiceScreen]).
 */
@Composable
fun WelcomeDialog(onDone: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val gold = AppTheme.colors.gold
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
        icon = { Canvas(Modifier.size(56.dp)) { lamLogo(center, size.height, scheme.primary, nibColor = gold) } },
        title = { Text(stringResource(R.string.welcome_title), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(R.string.welcome_core, R.string.welcome_bonus, R.string.welcome_letters).forEach { line ->
                    DotItem { Text(stringResource(line), it, style = MaterialTheme.typography.bodyLarge) }
                }
            }
        },
        confirmButton = { LouraButton(stringResource(R.string.welcome_ok), onClick = onDone, small = true) },
    )
}
