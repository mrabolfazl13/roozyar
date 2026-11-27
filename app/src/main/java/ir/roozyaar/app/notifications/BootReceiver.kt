package ir.roozyaar.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.roozyaar.app.data.SettingsStore

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val store = SettingsStore(context)
        ReminderScheduler.sync(context, store.state.value)
    }
}
