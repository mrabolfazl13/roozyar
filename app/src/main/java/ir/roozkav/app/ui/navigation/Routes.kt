package ir.roozkav.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val TASKS = "tasks"
    const val CALENDAR = "calendar"
    const val HABITS = "habits"
    const val GOALS = "goals"
    const val NOTES = "notes"
    const val SEARCH = "search"
    const val FOCUS = "focus"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
    const val APPEARANCE = "appearance"
    const val BACKUP = "backup"
    const val ABOUT = "about"

    const val TASK_DETAIL = "task/{taskId}"
    const val HABIT_DETAIL = "habit/{habitId}"
    const val GOAL_DETAIL = "goal/{goalId}"
    const val NOTE_EDITOR = "note/{noteId}"

    fun task(id: Long) = "task/" + id
    fun habit(id: Long) = "habit/" + id
    fun goal(id: Long) = "goal/" + id
    fun note(id: Long) = "note/" + id
}
