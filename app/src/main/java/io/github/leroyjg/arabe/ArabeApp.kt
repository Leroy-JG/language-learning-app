package io.github.leroyjg.arabe

import android.app.Application
import android.content.Context
import io.github.leroyjg.arabe.audio.AudioPlayer
import io.github.leroyjg.arabe.audio.SoundEffects
import io.github.leroyjg.arabe.data.BackupManager
import io.github.leroyjg.arabe.data.BadgeRepository
import io.github.leroyjg.arabe.data.BadgeStore
import io.github.leroyjg.arabe.data.ContentRepository
import io.github.leroyjg.arabe.data.DailyReviewStore
import io.github.leroyjg.arabe.data.ProgressDatabase
import io.github.leroyjg.arabe.data.ProgressRepository
import io.github.leroyjg.arabe.data.ReviewDatabase
import io.github.leroyjg.arabe.data.ReviewRepository
import io.github.leroyjg.arabe.data.SettingsRepository
import io.github.leroyjg.arabe.data.StudyTimeStore
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.reminder.DailyReminder

class ArabeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Rappel quotidien : le canal de notification, et l'alarme reprogrammée à chaque lancement.
        DailyReminder.createChannel(this)
        DailyReminder.syncAll(this, container.settings.current)
    }
}

/** Dépendances de l'app, créées une seule fois (injection manuelle). */
class AppContainer(context: Context) {
    val settings = SettingsRepository(context)
    val content = ContentRepository(context.assets, readingFirst = settings.current.world == World.READING)
    val progress: ProgressRepository by lazy { ProgressRepository(ProgressDatabase.create(context).progressDao()) }
    val review: ReviewRepository by lazy { ReviewRepository(ReviewDatabase.create(context).reviewDao()) }
    val studyTime: StudyTimeStore by lazy { StudyTimeStore(context) }
    val dailyReview: DailyReviewStore by lazy { DailyReviewStore(context) }
    val badgeStore: BadgeStore by lazy { BadgeStore(context) }
    val badges: BadgeRepository by lazy { BadgeRepository(context.applicationContext, progress, review, settings, dailyReview, badgeStore, content::awaitReading) }
    val backup: BackupManager by lazy { BackupManager(progress.dao, review.dao, studyTime, dailyReview, badgeStore) }
    private val player = lazy { AudioPlayer(context) }
    val audio: AudioPlayer by player

    /** L'app quitte l'écran ([on] faux) ou y revient ; sans créer le lecteur s'il n'a jamais servi. */
    fun setAudible(on: Boolean) {
        if (player.isInitialized()) audio.muted = !on
    }

    val sounds: SoundEffects by lazy { SoundEffects(context, settings) }
}
