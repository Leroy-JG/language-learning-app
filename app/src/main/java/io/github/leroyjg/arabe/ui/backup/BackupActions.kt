package io.github.leroyjg.arabe.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.ui.LocalAppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Les deux façons de sauvegarder sa progression, partagées par les Paramètres et le rappel de sauvegarde. */
class BackupActions(
    /** Enregistre un fichier de sauvegarde là où l'utilisateur le choisit (une fois). */
    val exportNow: () -> Unit,
    /** Choisit un dossier et active la sauvegarde automatique (une première sauvegarde est faite tout de suite). */
    val chooseAutoFolder: () -> Unit,
)

/** [onMessage] reçoit le message à montrer (réussite ou échec). */
@Composable
fun rememberBackupActions(onMessage: (String) -> Unit): BackupActions {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val msgExported = stringResource(R.string.settings_exported)
    val msgExportFailed = stringResource(R.string.settings_export_failed)
    val msgAutoOn = stringResource(R.string.auto_backup_enabled)
    val msgAutoFailed = stringResource(R.string.auto_backup_failed_now)

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { container.backup.export(it) } ?: error("flux indisponible")
                    }.isSuccess
                }
                if (ok) container.settings.update { it.copy(lastBackupDay = LocalDate.now().toEpochDay()) }
                onMessage(if (ok) msgExported else msgExportFailed)
            }
        }
    }
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            scope.launch {
                val enabled = runCatching { container.autoBackup.enable(uri) }.isSuccess
                val ok = enabled && container.autoBackup.backupNow()
                onMessage(if (ok) msgAutoOn else msgAutoFailed)
            }
        }
    }
    return remember(exportLauncher, folderLauncher) {
        BackupActions(
            exportNow = { exportLauncher.launch("loura-progression-${LocalDate.now()}.json") },
            chooseAutoFolder = { folderLauncher.launch(null) },
        )
    }
}
