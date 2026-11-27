package ir.roozyaar.app.domain

import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.PersianDate
import ir.roozyaar.app.data.Task
import ir.roozyaar.app.data.TaskPriority
import java.time.Instant
import java.time.ZoneId

enum class SuggestionTargetType { NEW_TASK, TASK, HABIT, GOAL, FOCUS, TASKS }

data class SuggestionTarget(
    val type: SuggestionTargetType,
    val id: Long? = null
)

data class DailySuggestion(
    val kicker: String,
    val title: String,
    val message: String,
    val actionLabel: String,
    val target: SuggestionTarget
)

data class DailyBriefing(
    val pendingToday: Int,
    val overdue: Int,
    val habitDone: Int,
    val habitTotal: Int,
    val focusMinutesToday: Int
)

/**
 * Deterministic, explainable daily decisions over local data.
 * This is intentionally not an LLM: every suggestion is derived from a rule
 * that can be tested and shown to the user.
 */
object DailyIntelligence {

    fun briefing(data: AppData, today: Long = PersianDate.todayEpochDay()): DailyBriefing {
        val habits = data.habits.filter { !it.archived }
        return DailyBriefing(
            pendingToday = data.tasks.count { !it.completed && it.dueDate == today },
            overdue = data.tasks.count { !it.completed && it.dueDate < today },
            habitDone = habits.count { data.isHabitDone(it.id, today) },
            habitTotal = habits.size,
            focusMinutesToday = data.focusSessions
                .filter { it.completed && epochDayOf(it.startedAt) == today }
                .sumOf { it.minutes }
        )
    }

    fun score(task: Task, today: Long = PersianDate.todayEpochDay()): Int {
        if (task.completed || task.dueDate > today) return 0
        var score = 40
        if (task.dueDate < today) {
            score += 50 + ((today - task.dueDate).coerceAtMost(14) * 2).toInt()
        }
        score += when (task.priority) {
            TaskPriority.HIGH -> 24
            TaskPriority.MEDIUM -> 12
            TaskPriority.LOW -> 4
        }
        if (!task.dueTime.isNullOrBlank()) score += 6
        if (task.goalId != null) score += 5
        return score
    }

    fun prioritized(data: AppData, today: Long = PersianDate.todayEpochDay()): List<Task> =
        data.tasks
            .filter { !it.completed && it.dueDate <= today }
            .sortedWith(
                compareByDescending<Task> { score(it, today) }
                    .thenBy { PersianDate.timeToMinutes(it.dueTime) ?: (24 * 60) }
                    .thenBy { it.id }
            )

    fun suggestion(data: AppData, today: Long = PersianDate.todayEpochDay()): DailySuggestion? {
        val activeHabits = data.habits.filter { !it.archived }
        val activeGoals = data.goals.filter { !it.archived }
        val pending = data.tasks.filter { !it.completed }

        if (data.tasks.isEmpty() && activeHabits.isEmpty() && activeGoals.isEmpty()) {
            return DailySuggestion(
                kicker = "شروع آرام",
                title = "اولین قدم امروز",
                message = "هنوز چیزی برای امروز نساخته‌ای. یک کار کوچک، شروعِ نظم است.",
                actionLabel = "ساخت کار",
                target = SuggestionTarget(SuggestionTargetType.NEW_TASK)
            )
        }

        val todayTasks = prioritized(data, today)
        val overdue = todayTasks.filter { it.dueDate < today }
        if (overdue.isNotEmpty()) {
            val first = overdue.first()
            return DailySuggestion(
                kicker = "عقب‌افتاده",
                title = first.title,
                message = if (overdue.size == 1) {
                    "این کار از موعد گذشته و هنوز باز است. یک قدم کوچک برای بستنش کافی است."
                } else {
                    PersianDate.toPersianDigits(overdue.size.toString()) +
                        " کار از موعد گذشته‌اند. با «" + first.title + "» شروع کن."
                },
                actionLabel = "باز کردن کار",
                target = SuggestionTarget(SuggestionTargetType.TASK, first.id)
            )
        }

        if (todayTasks.isNotEmpty()) {
            val first = todayTasks.first()
            return DailySuggestion(
                kicker = "تمرکز امروز",
                title = first.title,
                message = "با توجه به اولویت، موعد و هدفِ متصل، این کار بیشترین اثر را دارد.",
                actionLabel = "دیدن کار",
                target = SuggestionTarget(SuggestionTargetType.TASK, first.id)
            )
        }

        val streakHabit = activeHabits
            .map { it to data.habitStreak(it.id, today) }
            .filter { (habit, streak) -> streak >= 3 && !data.isHabitDone(habit.id, today) }
            .maxByOrNull { it.second }
        if (streakHabit != null) {
            val (habit, streak) = streakHabit
            return DailySuggestion(
                kicker = "زنجیره",
                title = "زنجیره «" + habit.title + "» را نگه دار",
                message = PersianDate.toPersianDigits(streak.toString()) +
                    " روز پیوسته. امروز هم یک بار انجامش بده تا زنجیره نشکند.",
                actionLabel = "ثبت عادت",
                target = SuggestionTarget(SuggestionTargetType.HABIT, habit.id)
            )
        }

        val nearGoal = activeGoals
            .filter { it.targetDate in today..(today + 7) && data.goalProgress(it.id) < 0.6f }
            .minByOrNull { it.targetDate }
        if (nearGoal != null) {
            val days = (nearGoal.targetDate - today).toInt()
            return DailySuggestion(
                kicker = "هدف نزدیک",
                title = nearGoal.title,
                message = if (days == 0) {
                    "موعد این هدف امروز است و هنوز گام‌های باقی‌مانده دارد."
                } else {
                    PersianDate.toPersianDigits(days.toString()) +
                        " روز تا موعد این هدف مانده و پیشرفتش کمتر از نیمی است."
                },
                actionLabel = "دیدن هدف",
                target = SuggestionTarget(SuggestionTargetType.GOAL, nearGoal.id)
            )
        }

        val pendingHabit = activeHabits.firstOrNull { !data.isHabitDone(it.id, today) }
        if (pendingHabit != null) {
            return DailySuggestion(
                kicker = "عادت امروز",
                title = pendingHabit.title,
                message = "امروز هنوز ثبت نشده. یک تکرار کوچک از هیچ بهتر است.",
                actionLabel = "ثبت عادت",
                target = SuggestionTarget(SuggestionTargetType.HABIT, pendingHabit.id)
            )
        }

        val focusToday = briefing(data, today).focusMinutesToday
        if (focusToday == 0 && (pending.isNotEmpty() || activeGoals.isNotEmpty())) {
            return DailySuggestion(
                kicker = "تمرکز",
                title = "یک بازه کوتاه تمرکز",
                message = "امروز هنوز جلسه تمرکزی ثبت نکرده‌ای. ۲۵ دقیقه می‌تواند شروع خوبی باشد.",
                actionLabel = "شروع تمرکز",
                target = SuggestionTarget(SuggestionTargetType.FOCUS)
            )
        }

        return null
    }

    private fun epochDayOf(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
}