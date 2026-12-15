package ir.roozkav.app.widget

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Single choke point that keeps the home-screen widget in sync with the database.
 *
 * Debounced because a single user action (marking a habit, saving a task) can touch the
 * repository several times and each repaint is a full remote-views rebuild.
 */
object WidgetRefresh {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pending: Job? = null

    @Synchronized
    fun request(context: Context) {
        val appContext = context.applicationContext
        pending?.cancel()
        pending = scope.launch {
            delay(DEBOUNCE_MS)
            runCatching { TodayWidget.refreshAll(appContext) }
        }
    }

    private const val DEBOUNCE_MS = 400L
}
