package ir.roozyaar.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.roozyaar.app.data.SettingsStore

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val settings = SettingsStore(context).state.value
        if (!settings.notificationsEnabled) return
        when (intent.action) {
            ReminderScheduler.ACTION_DAILY -> ReminderScheduler.showDaily(context, settings)
            ReminderScheduler.ACTION_WEEKLY -> ReminderScheduler.showWeekly(context)
        }
    }
}
