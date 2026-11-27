package ir.roozyaar.app.domain

import ir.roozyaar.app.data.AppData
import ir.roozyaar.app.data.FocusSession
import ir.roozyaar.app.data.Goal
import ir.roozyaar.app.data.Habit
import ir.roozyaar.app.data.HabitLog
import ir.roozyaar.app.data.Task
import ir.roozyaar.app.data.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DailyIntelligenceTest {

    private val today = 20_000L

    private fun task(
        id: Long,
        title: String = "کار $id",
        due: Long = today,
        priority: TaskPriority = TaskPriority.MEDIUM,
        completed: Boolean = false,
        dueTime: String? = null,
        goalId: Long? = null
    ) = Task(
        id = id,
        title = title,
        dueDate = due,
        priority = priority,
        completed = completed,
        dueTime = dueTime,
        goalId = goalId
    )

    @Test
    fun overdueHighPriorityIsPrioritized() {
        val data = AppData(
            tasks = listOf(
                task(1, "امروز معمولی"),
                task(2, "عقب‌افتاده مهم", due = today - 3, priority = TaskPriority.HIGH),
                task(3, "آینده", due = today + 1, priority = TaskPriority.HIGH),
                task(4, "انجام‌شده", completed = true)
            )
        )
        val ordered = DailyIntelligence.prioritized(data, today)
        assertEquals(listOf(2L, 1L), ordered.map { it.id })
        assertTrue(DailyIntelligence.score(data.tasks[1], today) >
            DailyIntelligence.score(data.tasks[0], today))
    }

    @Test
    fun emptyDataSuggestsFirstTask() {
        val suggestion = DailyIntelligence.suggestion(AppData(), today)
        assertNotNull(suggestion)
        assertEquals(SuggestionTargetType.NEW_TASK, suggestion!!.target.type)
    }

    @Test
    fun overdueTaskWinsOverHabitAndGoal() {
        val data = AppData(
            tasks = listOf(task(7, "عقب‌افتاده", due = today - 2)),
            habits = listOf(Habit(id = 1, title = "ورزش")),
            goals = listOf(Goal(id = 2, title = "هدف", targetDate = today + 2))
        )
        val suggestion = DailyIntelligence.suggestion(data, today)!!
        assertEquals(SuggestionTargetType.TASK, suggestion.target.type)
        assertEquals(7L, suggestion.target.id)
        assertTrue(suggestion.message.contains("موعد"))
    }

    @Test
    fun streakIsProtectedWhenNothingIsDue() {
        val habit = Habit(id = 4, title = "مطالعه")
        val data = AppData(
            habits = listOf(habit),
            habitLogs = (1L..3L).map { HabitLog(habit.id, today - it) }
        )
        val suggestion = DailyIntelligence.suggestion(data, today)!!
        assertEquals(SuggestionTargetType.HABIT, suggestion.target.type)
        assertEquals(4L, suggestion.target.id)
        assertTrue(suggestion.message.contains("۳ روز"))
    }

    @Test
    fun nearGoalIsSuggestedWhenProgressIsLow() {
        val goal = Goal(id = 6, title = "پروژه", targetDate = today + 3)
        val data = AppData(goals = listOf(goal))
        val suggestion = DailyIntelligence.suggestion(data, today)!!
        assertEquals(SuggestionTargetType.GOAL, suggestion.target.type)
        assertEquals(6L, suggestion.target.id)
    }

    @Test
    fun focusIsSuggestedWhenDayIsEmptyButFocusMissing() {
        val data = AppData(goals = listOf(Goal(id = 1, title = "هدف", targetDate = today + 30)))
        val suggestion = DailyIntelligence.suggestion(data, today)!!
        assertEquals(SuggestionTargetType.FOCUS, suggestion.target.type)
    }

    @Test
    fun briefingCountsOnlyTodayData() {
        val start = LocalDate.ofEpochDay(today).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val data = AppData(
            tasks = listOf(
                task(1, due = today),
                task(2, due = today - 1),
                task(3, due = today, completed = true)
            ),
            habits = listOf(Habit(id = 1, title = "عادت")),
            habitLogs = listOf(HabitLog(1, today)),
            focusSessions = listOf(
                FocusSession(startedAt = start, minutes = 25),
                FocusSession(startedAt = start - 86_400_000, minutes = 50)
            )
        )
        val briefing = DailyIntelligence.briefing(data, today)
        assertEquals(1, briefing.pendingToday)
        assertEquals(1, briefing.overdue)
        assertEquals(1, briefing.habitDone)
        assertEquals(25, briefing.focusMinutesToday)
    }

    @Test
    fun completedDayWithoutPendingWorkReturnsNoSuggestion() {
        val start = LocalDate.ofEpochDay(today).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val data = AppData(
            tasks = listOf(task(1, completed = true)),
            focusSessions = listOf(FocusSession(startedAt = start, minutes = 25))
        )
        assertNull(DailyIntelligence.suggestion(data, today))
    }
}
