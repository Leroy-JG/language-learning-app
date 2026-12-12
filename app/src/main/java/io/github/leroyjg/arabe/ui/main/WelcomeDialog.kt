package io.github.leroyjg.arabe.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.AppIcons

/**
 * Message d'accueil du tout premier lancement : il faut déjà savoir lire l'arabe, le cœur de l'app, ce sont les
 * Tomes de Médine 1 à 4, et tout reste sur le téléphone (app hors ligne). Il ne se ferme que par son bouton (pas en touchant à côté), pour être lu au moins une fois ;
 * le même rappel reste dans Paramètres, « À propos ».
 */
@Composable
fun WelcomeDialog(onDone: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
        icon = { Icon(AppIcons.Book, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp)) },
        title = { Text(stringResource(R.string.welcome_title), textAlign = TextAlign.Center) },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Paragraph(stringResource(R.string.welcome_reading_title), stringResource(R.string.welcome_reading))
                Paragraph(stringResource(R.string.welcome_core_title), stringResource(R.string.welcome_core))
                Paragraph(stringResource(R.string.welcome_offline_title), stringResource(R.string.welcome_offline))
            }
        },
        confirmButton = {
            Button(onClick = onDone) { Text(stringResource(R.string.welcome_ok)) }
        },
    )
}

@Composable
private fun Paragraph(title: String, text: String) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    Text(text, style = MaterialTheme.typography.bodyMedium)
}
