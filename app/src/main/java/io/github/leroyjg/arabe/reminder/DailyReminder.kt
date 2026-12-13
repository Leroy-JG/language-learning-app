package io.github.leroyjg.arabe.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.github.leroyjg.arabe.ArabeApp
import io.github.leroyjg.arabe.MainActivity
import io.github.leroyjg.arabe.R
import io.github.leroyjg.arabe.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Rappel quotidien : une notification locale (aucun Internet), à l'heure choisie dans les Paramètres.
 * L'alarme est inexacte (Android peut la décaler de quelques minutes pour économiser la batterie) et
 * reprogrammée au démarrage du téléphone et à chaque lancement de l'app. Le rappel ne s'affiche pas si une
 * activité a déjà été faite dans la journée.
 */
object DailyReminder {
    private const val CHANNEL_ID = "rappel_quotidien"
    private const val NOTIFICATION_ID = 1
    private const val REQUEST_CODE = 1
    const val ACTION = "io.github.leroyjg.arabe.RAPPEL"

    /** Programme le rappel (ou l'annule) selon les réglages. */
    fun sync(context: Context, enabled: Boolean, hour: Int) {
        if (enabled) schedule(context, hour) else cancel(context)
    }

    /** Le moment du prochain rappel : aujourd'hui à [hour] h, ou demain si l'heure est passée. */
    fun nextTrigger(now: LocalDateTime, hour: Int): LocalDateTime {
        val today = now.toLocalDate().atTime(LocalTime.of(hour.coerceIn(0, 23), 0))
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    private fun schedule(context: Context, hour: Int) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val at = nextTrigger(LocalDateTime.now(), hour).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, at, AlarmManager.INTERVAL_DAY, pendingIntent(context))
    }

    private fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** Android 13 et plus demandent l'autorisation d'afficher des notifications. */
    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.reminder_channel_description) }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    /** Affiche le rappel, sauf si une activité a déjà été faite aujourd'hui. */
    fun show(context: Context, lessonStreak: Int, reviewStreak: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val text = if (lessonStreak > 0) {
            context.resources.getQuantityString(R.plurals.reminder_text_streak, lessonStreak, lessonStreak)
        } else if (reviewStreak > 0) {
            context.resources.getQuantityString(R.plurals.reminder_text_review_streak, reviewStreak, reviewStreak)
        } else {
            context.getString(R.string.reminder_text)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Autorisation retirée entre-temps : rien à faire.
        }
    }
}

/** Reçoit l'alarme du rappel quotidien. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DailyReminder.ACTION) return
        val settings = SettingsRepository(context).current
        if (!settings.reminderEnabled) return
        val app = context.applicationContext as? ArabeApp ?: return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val (lessons, reviews) = app.container.progress.statsNow()
                // Déjà une leçon ou une révision aujourd'hui : pas de rappel.
                if (!lessons.activeToday && !reviews.activeToday) {
                    DailyReminder.show(context, lessons.currentStreak, reviews.currentStreak)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

/** Reprogramme le rappel après un redémarrage du téléphone ou une mise à jour de l'app. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val settings = SettingsRepository(context).current
                DailyReminder.sync(context, settings.reminderEnabled, settings.reminderHour)
            }
        }
    }
}
