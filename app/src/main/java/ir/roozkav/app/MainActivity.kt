package ir.roozkav.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.roozkav.app.notifications.TaskReminderScheduler
import ir.roozkav.app.ui.RoozkavRoot
import ir.roozkav.app.ui.theme.RoozkavTheme

class MainActivity : ComponentActivity() {

    private var deepLinkTaskId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        deepLinkTaskId = taskIdFrom(intent)
        setContent {
            val vm: AppViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            RoozkavTheme(settings) {
                RoozkavRoot(
                    vm = vm,
                    settings = settings,
                    deepLinkTaskId = deepLinkTaskId,
                    onDeepLinkConsumed = { deepLinkTaskId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkTaskId = taskIdFrom(intent)
    }

    private fun taskIdFrom(intent: Intent?): Long? {
        val id = intent?.getLongExtra(TaskReminderScheduler.EXTRA_TASK_ID, 0L) ?: 0L
        return id.takeIf { it > 0L }
    }
}
