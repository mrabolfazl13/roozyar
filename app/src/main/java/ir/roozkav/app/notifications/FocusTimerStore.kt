package ir.roozkav.app.notifications

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Survives leaving the screen, screen-off and process death: the whole timer lives in
 * SharedPreferences and a foreground service, not in Compose state.
 */
data class FocusTimerState(
    val active: Boolean = false,
    val running: Boolean = false,
    val durationMin: Int = 25,
    val label: String = "کار عمیق",
    val endAt: Long = 0L,
    val remainingMs: Long = 0L,
    val sessionStartAt: Long = 0L
) {
    val remainingSeconds: Int
        get() = if (running) {
            ((endAt - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
        } else {
            (remainingMs / 1000L).toInt().coerceAtLeast(0)
        }

    val totalSeconds: Int get() = durationMin * 60

    val progress: Float
        get() = if (totalSeconds == 0) 0f else 1f - (remainingSeconds.toFloat() / totalSeconds)

    val elapsedMinutes: Int
        get() = ((totalSeconds - remainingSeconds) / 60).coerceAtLeast(0)
}

object FocusTimerStore {
    private const val PREFS = "roozkav_focus_timer"
    private val _state = MutableStateFlow(FocusTimerState())
    val state: StateFlow<FocusTimerState> = _state.asStateFlow()

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): FocusTimerState {
        val p = prefs(context)
        val state = FocusTimerState(
            active = p.getBoolean("active", false),
            running = p.getBoolean("running", false),
            durationMin = p.getInt("durationMin", 25),
            label = p.getString("label", "کار عمیق") ?: "کار عمیق",
            endAt = p.getLong("endAt", 0L),
            remainingMs = p.getLong("remainingMs", 0L),
            sessionStartAt = p.getLong("sessionStartAt", 0L)
        )
        val expired = state.active && state.running && state.endAt in 1 until System.currentTimeMillis()
        _state.value = if (expired) state.copy(running = false, remainingMs = 0L) else state
        return _state.value
    }

    fun save(context: Context, state: FocusTimerState) {
        prefs(context).edit()
            .putBoolean("active", state.active)
            .putBoolean("running", state.running)
            .putInt("durationMin", state.durationMin)
            .putString("label", state.label)
            .putLong("endAt", state.endAt)
            .putLong("remainingMs", state.remainingMs)
            .putLong("sessionStartAt", state.sessionStartAt)
            .apply()
        _state.value = state
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
        _state.value = FocusTimerState()
    }

    /** Refreshes [state] once so a screen returning from the background shows the right clock. */
    fun refresh(context: Context): FocusTimerState {
        val current = _state.value
        if (!current.active) return current
        if (current.running && current.endAt in 1 until System.currentTimeMillis()) {
            return current.copy(running = false, remainingMs = 0L)
        }
        return current
    }
}
