package io.github.leroyjg.arabe.ui.backup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.R

/**
 * Rappel de sauvegarde, en bas de l'écran (voir [io.github.leroyjg.arabe.data.BackupReminder] pour quand il paraît).
 * Deux choix : sauvegarder maintenant ou activer la sauvegarde automatique ; une case « Ne plus afficher ».
 * [onClose] reçoit l'état de la case, quelle que soit la façon de fermer le rappel.
 */
@Composable
fun BackupReminderBanner(actions: BackupActions, onClose: (neverAgain: Boolean) -> Unit, modifier: Modifier = Modifier) {
    var neverAgain by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "💾  " + stringResource(R.string.backup_reminder_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onClose(neverAgain) }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), modifier = Modifier.size(20.dp))
                }
            }
            Text(
                stringResource(R.string.backup_reminder_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(end = 12.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = {
                    actions.exportNow()
                    onClose(neverAgain)
                }) { Text(stringResource(R.string.backup_reminder_now)) }
                // Bouton plein (couleur principale) : le fond du rappel est déjà de la couleur d'un bouton tonal.
                Button(onClick = {
                    actions.chooseAutoFolder()
                    onClose(neverAgain)
                }) { Text(stringResource(R.string.backup_reminder_auto), maxLines = 1) }
            }
            Row(
                Modifier.clickable { neverAgain = !neverAgain }.padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = neverAgain, onCheckedChange = { neverAgain = it })
                Text(
                    stringResource(R.string.backup_reminder_never),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}
