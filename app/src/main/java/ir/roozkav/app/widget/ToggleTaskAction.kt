package ir.roozkav.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import ir.roozkav.app.data.RoozkavRepository

/**
 * Toggles a task straight from the home screen and repaints the widget in place.
 * No activity launch, so checking something off costs a single tap.
 */
class ToggleTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TASK_ID] ?: return
        val repository = RoozkavRepository(context)
        val task = repository.readSnapshot().task(taskId) ?: return
        repository.setTaskCompleted(taskId, !task.completed)
        TodayWidget.refreshAll(context)
    }

    companion object {
        val TASK_ID = ActionParameters.Key<Long>("task_id")
    }
}
