package ir.roozkav.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.roozkav.app.data.SettingsStore

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val settings = SettingsStore(context).state.value
        when (intent.action) {
            ReminderScheduler.ACTION_DAILY -> {
                if (!settings.notificationsEnabled) return
                ReminderScheduler.showDaily(context, settings)
            }
            ReminderScheduler.ACTION_WEEKLY -> {
                if (!settings.notificationsEnabled) return
                ReminderScheduler.showWeekly(context)
            }
            TaskReminderScheduler.ACTION_TASK_REMINDER -> {
                if (!settings.notificationsEnabled || !settings.taskReminders) return
                val taskId = intent.getLongExtra(TaskReminderScheduler.EXTRA_TASK_ID, 0L)
                if (taskId == 0L) return
                ReminderScheduler.showTask(
                    context,
                    taskId = taskId,
                    title = intent.getStringExtra(TaskReminderScheduler.EXTRA_TASK_TITLE).orEmpty(),
                    dueTime = intent.getStringExtra(TaskReminderScheduler.EXTRA_TASK_TIME)
                )
            }
        }
    }
}
