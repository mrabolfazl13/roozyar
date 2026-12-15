package ir.roozkav.app.widget

import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.Task
import ir.roozkav.app.data.TaskPriority
import java.time.LocalDate
import java.time.ZoneId

data class WidgetTask(
    val id: Long,
    val title: String,
    val time: String?,
    val done: Boolean,
    val isHigh: Boolean
)

/**
 * Immutable summary the home-screen widget renders. Built from the very same AppData the
 * screens use, so the widget can never drift away from what the app shows.
 *
 * Pure and time-injectable so the ordering and counting rules stay unit-testable.
 */
data class TodaySnapshot(
    val day: Long = 0L,
    val jalaliTitle: String = "",
    val weekday: String = "",
    val done: Int = 0,
    val total: Int = 0,
    val focusMinutes: Int = 0,
    val habitStreak: Int = 0,
    val tasks: List<WidgetTask> = emptyList()
) {
    val progress: Float
        get() = if (total == 0) 0f else done.toFloat() / total

    val hasNothingToday: Boolean get() = total == 0 && tasks.isEmpty()

    companion object {
        const val MAX_TASKS = 4

        fun from(
            data: AppData,
            today: Long = PersianDate.todayEpochDay(),
            nowMillis: Long = System.currentTimeMillis(),
            zone: ZoneId = ZoneId.systemDefault()
        ): TodaySnapshot {
            val jalali = PersianDate.fromEpochDay(today)
            val todays = data.tasks.filter { it.dueDate == today }
            val open = todays.filter { !it.completed }
            val ordered = open.sortedWith(
                compareBy<Task> { if (it.dueTime == null) 1 else 0 }
                    .thenBy { it.dueTime ?: "99:99" }
                    .thenByDescending { it.priority == TaskPriority.HIGH }
            )
            val startOfDay = LocalDate.ofEpochDay(today).atStartOfDay(zone).toInstant().toEpochMilli()
            val focusMinutes = data.focusSessions
                .filter { it.completed && it.startedAt in startOfDay until (nowMillis + 1) }
                .sumOf { it.minutes }
            val bestStreak = data.habits.filter { !it.archived }
                .maxOfOrNull { data.habitStreak(it.id, today) } ?: 0
            return TodaySnapshot(
                day = today,
                jalaliTitle = PersianDate.toPersianDigits(jalali.day.toString()) + " " + jalali.monthName,
                weekday = jalali.weekdayName,
                done = todays.count { it.completed },
                total = todays.size,
                focusMinutes = focusMinutes,
                habitStreak = bestStreak,
                tasks = ordered.take(MAX_TASKS).map {
                    WidgetTask(
                        id = it.id,
                        title = it.title,
                        time = it.dueTime,
                        done = it.completed,
                        isHigh = it.priority == TaskPriority.HIGH
                    )
                }
            )
        }
    }
}
