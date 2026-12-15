package io.github.leroyjg.arabe.ui.report

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.leroyjg.arabe.BuildConfig
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.AppIcons

/**
 * « Signaler un problème » : l'adresse du développeur, ce qu'il est utile de dire, et un bouton qui ouvre l'app de
 * messagerie avec un e-mail prérempli (version de l'app, téléphone, et l'écran en cours si on vient d'un exercice).
 * L'app n'envoie rien elle-même : c'est l'utilisateur qui envoie l'e-mail, après l'avoir relu.
 */
@Composable
fun ReportProblemDialog(screenId: String?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val email = stringResource(R.string.report_email)
    val subject = stringResource(if (screenId != null) R.string.report_subject_screen else R.string.report_subject)
    val body = stringResource(R.string.report_body, technicalInfo(screenId))
    val badges = LocalAppContainer.current.badges
    var noMailApp by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(AppIcons.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(stringResource(R.string.report_title)) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.report_intro), style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SelectionContainer(Modifier.weight(1f)) {
                        Text(email, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(email))
                        copied = true
                    }) { Text(stringResource(if (copied) R.string.report_copied else R.string.report_copy)) }
                }
                Text(stringResource(R.string.report_tips_title), style = MaterialTheme.typography.titleSmall)
                listOf(R.string.report_tip_where, R.string.report_tip_did, R.string.report_tip_what, R.string.report_tip_capture).forEach { tip ->
                    Text("• " + stringResource(tip), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 4.dp))
                }
                Text(
                    stringResource(if (screenId != null) R.string.report_auto_info_screen else R.string.report_auto_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (noMailApp) {
                    Text(stringResource(R.string.report_no_mail_app), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val opened = openEmail(context, email, subject, body)
                noMailApp = !opened
                if (opened) {
                    // Badge secret « Merci ! » : un premier signalement préparé.
                    badges.mark { it.copy(reported = true) }
                    onDismiss()
                }
            }) {
                Text(stringResource(R.string.report_write))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Les informations techniques ajoutées à l'e-mail (aucune donnée personnelle : version, téléphone, écran). */
private fun technicalInfo(screenId: String?): String = buildString {
    append("Loura ").append(BuildConfig.VERSION_NAME).append('\n')
    append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append(", Android ").append(Build.VERSION.RELEASE)
    if (screenId != null) append('\n').append(screenId)
}

/** Ouvre l'app de messagerie avec l'e-mail prérempli ; renvoie faux s'il n'y en a aucune sur le téléphone. */
private fun openEmail(context: Context, to: String, subject: String, body: String): Boolean {
    // L'adresse, l'objet et le texte sont dans le lien « mailto: » (lu par toutes les messageries) et aussi en extras.
    val uri = Uri.parse("mailto:$to?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
    val intent = Intent(Intent.ACTION_SENDTO, uri)
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, body)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
