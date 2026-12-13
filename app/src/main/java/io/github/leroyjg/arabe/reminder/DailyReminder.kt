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
import io.github.leroyjg.arabe.data.Settings
import io.github.leroyjg.arabe.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Les deux rappels : celui des leçons et celui des révisions, chacun avec sa série de jours et son heure. */
enum class ReminderKind(val action: String, val requestCode: Int, val notificationId: Int) {
    /** Le rappel d'origine : son action, son code et son numéro ne changent pas (l'alarme déjà programmée reste la bonne). */
    LESSONS("io.github.leroyjg.arabe.RAPPEL", 1, 1),
    REVIEWS("io.github.leroyjg.arabe.RAPPEL_REVISION", 2, 2),
}

/**
 * Rappels quotidiens : des notifications locales (aucun Internet), à l'heure et à la minute choisies dans les
 * Paramètres, une pour les leçons et une pour les révisions. L'alarme est inexacte (Android peut la décaler de
 * quelques minutes pour économiser la batterie) et reprogrammée au démarrage du téléphone et à chaque lancement
 * de l'app. Un rappel ne s'affiche pas si la leçon (ou la révision) du jour est déjà faite.
 */
object DailyReminder {
    private const val CHANNEL_ID = "rappel_quotidien"

    /** Programme le rappel [kind] (ou l'annule) selon les réglages. */
    fun sync(context: Context, kind: ReminderKind, enabled: Boolean, hour: Int, minute: Int) {
        if (enabled) schedule(context, kind, hour, minute) else cancel(context, kind)
    }

    /** Programme (ou annule) les deux rappels selon les réglages. */
    fun syncAll(context: Context, s: Settings) {
        sync(context, ReminderKind.LESSONS, s.reminderEnabled, s.reminderHour, s.reminderMinute)
        sync(context, ReminderKind.REVIEWS, s.reviewReminderEnabled, s.reviewReminderHour, s.reviewReminderMinute)
    }

    /** Le moment du prochain rappel : aujourd'hui à [hour] h [minute], ou demain si l'heure est passée. */
    fun nextTrigger(now: LocalDateTime, hour: Int, minute: Int = 0): LocalDateTime {
        val today = now.toLocalDate().atTime(LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)))
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    private fun schedule(context: Context, kind: ReminderKind, hour: Int, minute: Int) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val at = nextTrigger(LocalDateTime.now(), hour, minute).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, at, AlarmManager.INTERVAL_DAY, pendingIntent(context, kind))
    }

    private fun cancel(context: Context, kind: ReminderKind) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context, kind))
    }

    private fun pendingIntent(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(kind.action)
        return PendingIntent.getBroadcast(
            context,
            kind.requestCode,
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

    /** Affiche le rappel [kind] avec la série de jours [streak] de sa catégorie (0 : pas de série à garder). */
    fun show(context: Context, kind: ReminderKind, streak: Int) {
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
        val res = context.resources
        val title = context.getString(if (kind == ReminderKind.LESSONS) R.string.reminder_title else R.string.reminder_review_title)
        val text = when {
            kind == ReminderKind.LESSONS && streak > 0 -> res.getQuantityString(R.plurals.reminder_text_streak, streak, streak)
            kind == ReminderKind.LESSONS -> context.getString(R.string.reminder_text)
            streak > 0 -> res.getQuantityString(R.plurals.reminder_text_review_streak, streak, streak)
            else -> context.getString(R.string.reminder_review_text)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(kind.notificationId, notification)
        } catch (_: SecurityException) {
            // Autorisation retirée entre-temps : rien à faire.
        }
    }
}

/** Reçoit les alarmes des rappels (leçons et révisions). */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = ReminderKind.entries.firstOrNull { it.action == intent.action } ?: return
        val settings = SettingsRepository(context).current
        val enabled = if (kind == ReminderKind.LESSONS) settings.reminderEnabled else settings.reviewReminderEnabled
        if (!enabled) return
        val app = context.applicationContext as? ArabeApp ?: return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val (lessons, reviews) = app.container.progress.statsNow()
                // Pas de rappel si la leçon (ou la révision) du jour est déjà faite ; et pas de rappel de révision
                // tant qu'aucune leçon n'a été terminée (il n'y a encore rien à réviser).
                when (kind) {
                    ReminderKind.LESSONS -> if (!lessons.activeToday) DailyReminder.show(context, kind, lessons.currentStreak)
                    ReminderKind.REVIEWS ->
                        if (!reviews.activeToday && lessons.activeDays > 0) DailyReminder.show(context, kind, reviews.currentStreak)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

/** Reprogramme les rappels après un redémarrage du téléphone ou une mise à jour de l'app. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                DailyReminder.syncAll(context, SettingsRepository(context).current)
            }
        }
    }
}
