package ir.roozkav.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import ir.roozkav.app.MainActivity
import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Task
import ir.roozkav.app.domain.ReminderTimes

/**
 * Schedules one exact alarm per task that carries both a date and a clock time.
 *
 * Exact alarms survive Doze far better than the repeating daily reminder, so they are used
 * whenever the platform allows it; otherwise the request degrades to an inexact alarm
 * instead of silently disappearing.
 */
object TaskReminderScheduler {
    const val CHANNEL_ID = "roozkav_task_reminders"
    const val ACTION_TASK_REMINDER = "ir.roozkav.app.action.TASK_REMINDER"
    const val EXTRA_TASK_ID = "task_id"
    const val EXTRA_TASK_TITLE = "task_title"
    const val EXTRA_TASK_TIME = "task_time"

    private const val ALARM_REQUEST_BASE = 71_000
    private const val KEY_IDS = "scheduled_task_ids"
    private const val PREFS = "roozkav_reminders"

    fun sync(context: Context, settings: AppSettings, data: AppData) {
        ensureChannel(context)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val active = if (settings.notificationsEnabled && settings.taskReminders &&
            hasNotificationPermission(context)
        ) {
            data.tasks.filter { it.reminderEnabled && !it.completed && it.dueTime != null }
        } else {
            emptyList()
        }
        cancelStale(context, manager, active.map { it.id }.toSet())
        val now = System.currentTimeMillis()
        active.forEach { task ->
            val triggerAt = ReminderTimes.triggerAt(task.dueDate, task.dueTime, settings.quietHours)
            if (triggerAt != null && triggerAt > now) {
                schedule(manager, triggerAt, broadcast(context, task, PendingIntent.FLAG_UPDATE_CURRENT))
            }
        }
        rememberScheduled(context, active)
    }

    fun cancel(context: Context, task: Task) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = broadcast(context, task, PendingIntent.FLAG_NO_CREATE) ?: return
        manager.cancel(pending)
        pending.cancel()
        rememberScheduled(context, emptyList(), removeId = task.id)
    }

    private fun cancelStale(context: Context, manager: AlarmManager, active: Set<Long>) {
        previouslyScheduled(context).minus(active).forEach { staleId ->
            val pending = broadcast(
                context,
                Task(id = staleId, title = ""),
                PendingIntent.FLAG_NO_CREATE
            )
            if (pending != null) {
                manager.cancel(pending)
                pending.cancel()
            }
        }
    }

    private fun schedule(manager: AlarmManager, triggerAt: Long, pending: PendingIntent?) {
        if (pending == null) return
        if (canScheduleExact(manager)) {
            runCatching {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }.onFailure {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun canScheduleExact(manager: AlarmManager): Boolean =
        Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms()

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun broadcast(context: Context, task: Task, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
            data = Uri.parse("roozkav://task/${task.id}")
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(TaskReminderScheduler.EXTRA_TASK_TIME, task.dueTime)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(task.id),
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun requestCodeFor(taskId: Long): Int = ALARM_REQUEST_BASE + (taskId % 10_000).toInt()

    private fun previouslyScheduled(context: Context): Set<Long> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_IDS, emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()

    private fun rememberScheduled(context: Context, tasks: List<Task>, removeId: Long? = null) {
        val ids = tasks
            .filter { it.reminderEnabled && !it.completed && it.dueTime != null }
            .map { it.id.toString() }
            .toMutableSet()
        if (removeId != null) {
            ids.addAll(previouslyScheduled(context).map { it.toString() })
            ids.remove(removeId.toString())
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_IDS, ids)
            .apply()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "یادآور کارها",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "اعلان دقیق برای کاری که ساعت مشخص دارد"
            enableVibration(true)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun openTaskIntent(context: Context, taskId: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            data = Uri.parse("roozkav://task/$taskId")
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getActivity(
            context,
            requestCodeFor(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun bodyFor(dueTime: String?): String =
        if (dueTime == null) "وقتش رسید"
        else "برای ساعت " + PersianDate.formatTime(dueTime) + " برنامه‌ریزی شده بود"
}
