package ir.roozkav.app.widget

import ir.roozkav.app.data.AppData
import ir.roozkav.app.data.FocusSession
import ir.roozkav.app.data.Habit
import ir.roozkav.app.data.HabitLog
import ir.roozkav.app.data.Task
import ir.roozkav.app.data.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class TodaySnapshotTest {

    private val today = 20_000L
    private val zone = ZoneId.of("Asia/Tehran")
    private val now = LocalDate.ofEpochDay(today)
        .atTime(15, 0)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    private fun task(
        id: Long,
        title: String = "کار $id",
        due: Long = today,
        dueTime: String? = null,
        priority: TaskPriority = TaskPriority.MEDIUM,
        completed: Boolean = false
    ) = Task(
        id = id,
        title = title,
        dueDate = due,
        dueTime = dueTime,
        priority = priority,
        completed = completed
    )

    @Test
    fun countsOnlyTasksDueToday() {
        val data = AppData(
            tasks = listOf(
                task(1, due = today, completed = true),
                task(2, due = today),
                task(3, due = today - 1),
                task(4, due = today + 1)
            )
        )
        val snapshot = TodaySnapshot.from(data, today, now, zone)
        assertEquals(2, snapshot.total)
        assertEquals(1, snapshot.done)
    }

    @Test
    fun openTasksAreOrderedByClockThenPriorityWithTimelessLast() {
        val data = AppData(
            tasks = listOf(
                task(1, title = "بی‌ساعت", dueTime = null),
                task(2, title = "ساعت ۱۸", dueTime = "18:00", priority = TaskPriority.HIGH),
                task(3, title = "ساعت ۰۸", dueTime = "08:00"),
                task(4, title = "ساعت ۰۸ مهم", dueTime = "08:00", priority = TaskPriority.HIGH)
            )
        )
        val titles = TodaySnapshot.from(data, today, now, zone).tasks.map { it.title }
        assertEquals(listOf("ساعت ۰۸ مهم", "ساعت ۰۸", "ساعت ۱۸", "بی‌ساعت"), titles)
    }

    @Test
    fun completedTasksDropOutOfTheListButStillCountInProgress() {
        val data = AppData(
            tasks = listOf(
                task(1, title = "انجام‌شده", dueTime = "09:00", completed = true),
                task(2, title = "باز", dueTime = "10:00")
            )
        )
        val snapshot = TodaySnapshot.from(data, today, now, zone)
        assertEquals(listOf("باز"), snapshot.tasks.map { it.title })
        assertEquals(1, snapshot.done)
        assertEquals(2, snapshot.total)
        assertEquals(0.5f, snapshot.progress, 0.001f)
    }

    @Test
    fun listIsCappedAtFourTasks() {
        val data = AppData(
            tasks = (1L..7L).map { task(it, title = "کار $it", dueTime = "1$it:00") }
        )
        val snapshot = TodaySnapshot.from(data, today, now, zone)
        assertEquals(TodaySnapshot.MAX_TASKS, snapshot.tasks.size)
        assertEquals(7, snapshot.total)
    }

    @Test
    fun focusMinutesCountOnlyCompletedSessionsFromToday() {
        val startOfDay = LocalDate.ofEpochDay(today).atStartOfDay(zone).toInstant().toEpochMilli()
        val data = AppData(
            focusSessions = listOf(
                FocusSession(startedAt = startOfDay + 60_000, minutes = 25, completed = true),
                FocusSession(startedAt = now - 60_000, minutes = 15, completed = true),
                FocusSession(startedAt = now - 60_000, minutes = 40, completed = false),
                FocusSession(startedAt = startOfDay - 60_000, minutes = 50, completed = true),
                FocusSession(startedAt = now + 3_600_000, minutes = 30, completed = true)
            )
        )
        val snapshot = TodaySnapshot.from(data, today, now, zone)
        assertEquals(40, snapshot.focusMinutes)
    }

    @Test
    fun bestHabitStreakWinsAndArchivedHabitsAreIgnored() {
        val data = AppData(
            habits = listOf(
                Habit(id = 1, title = "کوتاه"),
                Habit(id = 2, title = "بلند"),
                Habit(id = 3, title = "بایگانی", archived = true)
            ),
            habitLogs = listOf(
                HabitLog(1, today), HabitLog(1, today - 1),
                HabitLog(2, today), HabitLog(2, today - 1), HabitLog(2, today - 2),
                HabitLog(3, today), HabitLog(3, today - 1), HabitLog(3, today - 2),
                HabitLog(3, today - 3)
            )
        )
        assertEquals(3, TodaySnapshot.from(data, today, now, zone).habitStreak)
    }

    @Test
    fun emptyDayIsReportedAndProgressIsZero() {
        val snapshot = TodaySnapshot.from(AppData(), today, now, zone)
        assertTrue(snapshot.hasNothingToday)
        assertTrue(snapshot.tasks.isEmpty())
        assertEquals(0f, snapshot.progress, 0.001f)
    }

    @Test
    fun everyTaskDoneStillShowsFullProgress() {
        val data = AppData(tasks = listOf(task(1, completed = true), task(2, completed = true)))
        val snapshot = TodaySnapshot.from(data, today, now, zone)
        assertFalse(snapshot.hasNothingToday)
        assertEquals(1f, snapshot.progress, 0.001f)
        assertTrue(snapshot.tasks.isEmpty())
    }

    @Test
    fun jalaliHeaderIsLocalizedWithPersianDigits() {
        val snapshot = TodaySnapshot.from(AppData(), today, now, zone)
        assertTrue(snapshot.jalaliTitle.isNotBlank())
        assertTrue(snapshot.weekday.isNotBlank())
        assertTrue(snapshot.jalaliTitle.any { it in '۰'..'۹' })
    }
}
