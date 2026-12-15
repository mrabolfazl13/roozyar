package ir.roozkav.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.roozkav.app.data.RoozkavRepository
import ir.roozkav.app.data.SettingsStore

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val settings = SettingsStore(context).state.value
        ReminderScheduler.sync(context, settings)
        val data = RoozkavRepository(context).also { it.initialize(seedIfEmpty = false) }.data.value
        TaskReminderScheduler.sync(context, settings, data)
    }
}
