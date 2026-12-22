@file:Suppress("PackageDirectoryMismatch", "unused", "UNUSED_PARAMETER")
package io.github.leroyjg.arabe.reminder

import android.content.Context
import io.github.leroyjg.arabe.data.Settings

enum class ReminderKind { LESSONS, REVIEWS }

object DailyReminder {
    fun createChannel(context: Context) {}
    fun syncAll(context: Context, s: Settings) {}
    fun canNotify(context: Context) = true
}
