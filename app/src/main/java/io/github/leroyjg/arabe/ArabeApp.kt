package io.github.leroyjg.arabe

import android.app.Application
import android.content.Context
import io.github.leroyjg.arabe.audio.AudioPlayer
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.data.AssetContentSource
import io.github.leroyjg.arabe.data.AutoBackup
import io.github.leroyjg.arabe.data.BackupManager
import io.github.leroyjg.arabe.data.ContentRepository
import io.github.leroyjg.arabe.data.ProgressDatabase
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.ReviewDatabase
import io.github.leroyjg.arabe.data.ReviewRepository
import io.github.leroyjg.arabe.data.SettingsRepository
import io.github.leroyjg.arabe.data.StudyTimeStore
import io.github.leroyjg.arabe.reminder.DailyReminder

class ArabeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Rappel quotidien : le canal de notification, et l'alarme reprogrammée à chaque lancement.
        DailyReminder.createChannel(this)
        container.settings.current.let { DailyReminder.sync(this, it.reminderEnabled, it.reminderHour) }
    }
}

/** Dépendances de l'app, créées une seule fois (injection manuelle). */
class AppContainer(context: Context) {
    val settings = SettingsRepository(context)
    val content = ContentRepository(AssetContentSource(context.assets))
    val progress: ProgressRepository by lazy { ProgressRepository(ProgressDatabase.create(context).progressDao()) }
    val review: ReviewRepository by lazy { ReviewRepository(ReviewDatabase.create(context).reviewDao()) }
    val studyTime: StudyTimeStore by lazy { StudyTimeStore(context) }
    val backup: BackupManager by lazy { BackupManager(progress.dao, review.dao, studyTime) }
    val autoBackup: AutoBackup by lazy { AutoBackup(context, settings, backup) }
    val audio: AudioPlayer by lazy { AudioPlayer(context, settings) }
    val sounds: SoundEffects by lazy { SoundEffects(context, settings) }
}
