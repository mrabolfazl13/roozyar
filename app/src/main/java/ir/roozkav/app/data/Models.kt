package ir.roozkav.app.data

enum class TaskPriority(val label: String, val shortLabel: String) {
    LOW("اهمیت کم", "کم"),
    MEDIUM("اهمیت متوسط", "متوسط"),
    HIGH("اهمیت بالا", "بالا")
}

enum class TaskCategory(val key: String, val label: String) {
    WORK("work", "کار"),
    PERSONAL("personal", "شخصی"),
    HEALTH("health", "سلامت"),
    LEARNING("learning", "یادگیری"),
    FINANCE("finance", "مالی"),
    HOME("home", "خانه");

    companion object {
        fun from(key: String?): TaskCategory = entries.firstOrNull { it.key == key } ?: PERSONAL
    }
}

enum class ColorKey(val label: String) {
    INDIGO("نیلی"),
    LAVENDER("اسطوخودوس"),
    MINT("نعنا"),
    AMBER("کهربا"),
    CORAL("مرجانی"),
    EMERALD("زمرد");

    companion object {
        fun from(key: String?): ColorKey = entries.firstOrNull { it.name.equals(key, true) } ?: INDIGO
    }
}

data class Task(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val dueDate: Long = PersianDate.todayEpochDay(),
    val dueTime: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
    val goalId: Long? = null,
    val reminderEnabled: Boolean = false
) {
    val isOverdue: Boolean
        get() = !completed && dueDate < PersianDate.todayEpochDay()

    /** A reminder is only meaningful when the task is still open and has a clock time. */
    val canRemind: Boolean
        get() = !completed && dueTime != null
}

data class Habit(
    val id: Long = 0L,
    val title: String,
    val note: String = "",
    val emoji: String = "🌿",
    val color: ColorKey = ColorKey.INDIGO,
    val targetPerWeek: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
    val sortOrder: Int = 0
)

data class HabitLog(
    val habitId: Long,
    val epochDay: Long
)

data class Goal(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val targetDate: Long = PersianDate.todayEpochDay() + 30,
    val color: ColorKey = ColorKey.INDIGO,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
    val sortOrder: Int = 0
)

data class Milestone(
    val id: Long = 0L,
    val goalId: Long,
    val title: String,
    val done: Boolean = false,
    val sortOrder: Int = 0
)

data class Note(
    val id: Long = 0L,
    val title: String,
    val content: String = "",
    val color: ColorKey = ColorKey.LAVENDER,
    val pinned: Boolean = false,
    val tag: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class FocusSession(
    val id: Long = 0L,
    val startedAt: Long,
    val minutes: Int,
    val completed: Boolean = true,
    val label: String = ""
)

data class AppData(
    val tasks: List<Task> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val habitLogs: List<HabitLog> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val milestones: List<Milestone> = emptyList(),
    val notes: List<Note> = emptyList(),
    val focusSessions: List<FocusSession> = emptyList()
) {
    fun task(id: Long?): Task? = tasks.firstOrNull { it.id == id }
    fun habit(id: Long?): Habit? = habits.firstOrNull { it.id == id }
    fun goal(id: Long?): Goal? = goals.firstOrNull { it.id == id }
    fun note(id: Long?): Note? = notes.firstOrNull { it.id == id }
    fun isHabitDone(habitId: Long, epochDay: Long): Boolean =
        habitLogs.any { it.habitId == habitId && it.epochDay == epochDay }

    fun habitStreak(habitId: Long, from: Long = PersianDate.todayEpochDay()): Int {
        val done = habitLogs.filter { it.habitId == habitId }.map { it.epochDay }.toHashSet()
        var day = from
        if (!done.contains(day)) day -= 1
        var streak = 0
        while (done.contains(day)) {
            streak++
            day--
        }
        return streak
    }

    fun milestonesOf(goalId: Long): List<Milestone> =
        milestones.filter { it.goalId == goalId }.sortedBy { it.sortOrder }

    fun goalProgress(goalId: Long): Float {
        val items = milestonesOf(goalId)
        if (items.isEmpty()) return 0f
        return items.count { it.done }.toFloat() / items.size
    }

    fun focusMinutes(from: Long, to: Long): Int = focusSessions
        .filter { it.completed && it.startedAt in from until to }
        .sumOf { it.minutes }
}
