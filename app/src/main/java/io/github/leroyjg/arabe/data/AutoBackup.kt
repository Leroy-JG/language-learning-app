package io.github.leroyjg.arabe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Sauvegarde automatique : à l'ouverture de l'app, si la dernière date d'au moins [Settings.autoBackupEvery] jours,
 * la progression est écrite dans le dossier choisi par l'utilisateur (`loura-sauvegarde-AAAA-MM-JJ.json`). Les
 * [KEEP] fichiers les plus récents sont gardés : si une écriture est interrompue, le précédent reste intact.
 * Tout se passe sur le téléphone, sans Internet ; le dossier est choisi avec le sélecteur d'Android, qui donne une
 * autorisation durable sur ce seul dossier.
 */
class AutoBackup(context: Context, private val settings: SettingsRepository, private val backup: BackupManager) {
    private val app = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()

    /** Lance la sauvegarde si elle est activée et due ; ne fait rien sinon (appelé à chaque retour dans l'app). */
    fun runIfDue() {
        val s = settings.current
        if (s.autoBackupFolder == null) return
        val today = LocalDate.now().toEpochDay()
        if (s.lastAutoBackupDay != Settings.NEVER && today - s.lastAutoBackupDay < s.autoBackupEvery) return
        scope.launch { backupNow() }
    }

    /** Écrit une sauvegarde maintenant dans le dossier choisi ; renvoie vrai si elle a réussi. */
    suspend fun backupNow(): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            val folder = settings.current.autoBackupFolder ?: return@withLock false
            val date = LocalDate.now()
            val ok = runCatching { write(Uri.parse(folder), date) }.isSuccess
            settings.update {
                if (ok) {
                    it.copy(lastAutoBackupDay = date.toEpochDay(), lastBackupDay = date.toEpochDay(), autoBackupFailed = false)
                } else {
                    it.copy(autoBackupFailed = true)
                }
            }
            ok
        }
    }

    /** Active la sauvegarde automatique dans [folder] (rendu par le sélecteur de dossier d'Android). */
    fun enable(folder: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        app.contentResolver.takePersistableUriPermission(folder, flags)
        val previous = settings.current.autoBackupFolder
        settings.update { it.copy(autoBackupFolder = folder.toString(), lastAutoBackupDay = Settings.NEVER, autoBackupFailed = false) }
        previous?.takeIf { it != folder.toString() }?.let { release(it) }
    }

    /** Désactive la sauvegarde automatique et rend l'autorisation sur le dossier (les fichiers déjà écrits restent). */
    fun disable() {
        val previous = settings.current.autoBackupFolder
        settings.update { it.copy(autoBackupFolder = null, autoBackupFailed = false) }
        previous?.let { release(it) }
    }

    /** Nom du dossier choisi, pour l'afficher (null s'il n'est plus accessible). */
    fun folderName(folder: String): String? = runCatching {
        val tree = Uri.parse(folder)
        val uri = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        app.contentResolver.query(uri, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    private fun release(folder: String) {
        runCatching {
            app.contentResolver.releasePersistableUriPermission(
                Uri.parse(folder),
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
    }

    private suspend fun write(tree: Uri, date: LocalDate) {
        val resolver = app.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val name = "$PREFIX$date.json"
        // Le fichier du jour est réécrit s'il existe déjà (sinon Android en créerait un second, « (1) »).
        val target = children(tree).firstOrNull { it.first == name }?.second
            ?: DocumentsContract.createDocument(resolver, parent, "application/json", name)
            ?: error("création impossible")
        val out = resolver.openOutputStream(target, "wt") ?: error("écriture impossible")
        out.use { backup.export(it) }
        // Les plus anciennes sauvegardes automatiques sont effacées (jamais les autres fichiers du dossier).
        children(tree)
            .filter { it.first.startsWith(PREFIX) && it.first.endsWith(".json") }
            .sortedByDescending { it.first }
            .drop(KEEP)
            .forEach { runCatching { DocumentsContract.deleteDocument(resolver, it.second) } }
    }

    /** Les fichiers du dossier : nom et adresse. */
    private fun children(tree: Uri): List<Pair<String, Uri>> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val out = mutableListOf<Pair<String, Uri>>()
        app.contentResolver.query(uri, arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(1) ?: continue
                out += name to DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0))
            }
        }
        return out
    }

    companion object {
        const val PREFIX = "loura-sauvegarde-"
        const val KEEP = 3
    }
}
