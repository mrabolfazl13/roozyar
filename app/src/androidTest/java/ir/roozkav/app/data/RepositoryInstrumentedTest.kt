package ir.roozkav.app.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositoryInstrumentedTest {

    private lateinit var repository: RoozkavRepository

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        repository = RoozkavRepository(context)
        repository.initialize(seedIfEmpty = false)
        repository.clearAll()
    }

    @After
    fun tearDown() {
        repository.clearAll()
    }

    @Test
    fun taskCrudPersistsAcrossRepositoryInstances() {
        val created = repository.addTask(
            Task(
                title = "آزمون ماندگاری",
                notes = "داده واقعی",
                dueDate = PersianDate.todayEpochDay(),
                dueTime = "09:30",
                priority = TaskPriority.HIGH,
                category = TaskCategory.WORK
            )
        )
        assertTrue(created.id > 0)

        repository.setTaskCompleted(created.id, true)
        val reopened = RoozkavRepository(context)
        reopened.initialize(seedIfEmpty = false)
        val restored = reopened.data.value.task(created.id)

        assertNotNull(restored)
        assertEquals("آزمون ماندگاری", restored!!.title)
        assertEquals("09:30", restored.dueTime)
        assertTrue(restored.completed)
        assertNotNull(restored.completedAt)

        reopened.deleteTask(created.id)
        assertNull(reopened.data.value.task(created.id))
    }

    @Test
    fun habitToggleAndDeleteCascadesLogs() {
        val habit = repository.addHabit(Habit(title = "قدم زدن", targetPerWeek = 5))
        val day = PersianDate.todayEpochDay()

        assertTrue(repository.toggleHabit(habit.id, day))
        assertTrue(repository.data.value.isHabitDone(habit.id, day))

        assertFalse(repository.toggleHabit(habit.id, day))
        assertFalse(repository.data.value.isHabitDone(habit.id, day))

        repository.toggleHabit(habit.id, day)
        repository.deleteHabit(habit.id)
        assertNull(repository.data.value.habit(habit.id))
        assertFalse(repository.data.value.habitLogs.any { it.habitId == habit.id })
    }

    @Test
    fun goalMilestonesAndTaskUnlinkOnDelete() {
        val goal = repository.addGoal(Goal(title = "آزمون هدف"))
        val milestone = repository.addMilestone(goal.id, "گام اول")
        repository.updateMilestone(milestone.copy(done = true))
        assertEquals(1f, repository.data.value.goalProgress(goal.id))

        val task = repository.addTask(Task(title = "کار وابسته", goalId = goal.id))
        assertEquals(goal.id, repository.data.value.task(task.id)?.goalId)

        repository.deleteGoal(goal.id)
        assertNull(repository.data.value.goal(goal.id))
        assertNull(repository.data.value.task(task.id)?.goalId)
        assertTrue(repository.data.value.milestonesOf(goal.id).isEmpty())
    }

    @Test
    fun backupRoundTripRestoresEveryEntity() {
        val task = repository.addTask(Task(title = "کار پشتیبان"))
        val habit = repository.addHabit(Habit(title = "عادت پشتیبان"))
        repository.toggleHabit(habit.id, PersianDate.todayEpochDay())
        val goal = repository.addGoal(Goal(title = "هدف پشتیبان"))
        repository.addMilestone(goal.id, "گام پشتیبان")
        repository.addNote(Note(title = "یادداشت پشتیبان", content = "متن", pinned = true))
        repository.addFocusSession(
            FocusSession(startedAt = System.currentTimeMillis(), minutes = 25, label = "تمرکز")
        )
        val json = repository.exportJson()

        repository.clearAll()
        assertTrue(repository.data.value.tasks.isEmpty())

        val result = repository.importJson(json)
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow() >= 3)
        assertNotNull(repository.data.value.task(task.id))
        assertTrue(repository.data.value.isHabitDone(habit.id, PersianDate.todayEpochDay()))
        assertEquals(1, repository.data.value.milestonesOf(goal.id).size)
        assertEquals(1, repository.data.value.notes.size)
        assertEquals(1, repository.data.value.focusSessions.size)
    }

    @Test
    fun invalidBackupKeepsExistingData() {
        val task = repository.addTask(Task(title = "نباید حذف شود"))
        val result = repository.importJson("{\"hello\":\"world\"}")
        assertTrue(result.isFailure)
        assertNotNull(repository.data.value.task(task.id))
    }

    @Test
    fun completingRecurringTaskSpawnsNextOccurrenceAndUndoRemovesIt() {
        val task = repository.addTask(
            Task(
                title = "اجاره خانه",
                dueDate = 20_000L,
                dueTime = "09:00",
                priority = TaskPriority.HIGH,
                category = TaskCategory.FINANCE,
                recurrence = Recurrence.MONTHLY,
                reminderEnabled = true
            )
        )

        val nextId = repository.setTaskCompleted(task.id, true)
        assertNotNull(nextId)
        val next = repository.data.value.task(nextId!!)
        assertNotNull(next)
        assertEquals(task.id, next!!.parentId)
        assertEquals(Recurrence.MONTHLY, next.recurrence)
        assertEquals("09:00", next.dueTime)
        assertEquals(TaskPriority.HIGH, next.priority)
        assertEquals(TaskCategory.FINANCE, next.category)
        assertTrue(next.reminderEnabled)
        assertFalse(next.completed)
        assertTrue(next.dueDate > 20_000L)
        assertTrue(repository.data.value.task(task.id)!!.completed)

        // Marking the same task done again must not spawn a second occurrence.
        assertNull(repository.setTaskCompleted(task.id, true))

        // Undo removes the untouched next occurrence again.
        repository.setTaskCompleted(task.id, false)
        assertNull(repository.data.value.task(nextId))
        assertFalse(repository.data.value.task(task.id)!!.completed)
    }

    @Test
    fun plainTaskDoesNotSpawnAnythingWhenCompleted() {
        val task = repository.addTask(Task(title = "کار ساده"))
        assertNull(repository.setTaskCompleted(task.id, true))
        assertEquals(1, repository.data.value.tasks.size)
    }

    @Test
    fun backupRoundTripKeepsRecurrenceFields() {
        val task = repository.addTask(
            Task(title = "ورزش صبح", dueDate = 20_000L, recurrence = Recurrence.DAILY)
        )
        val nextId = repository.setTaskCompleted(task.id, true)!!
        val json = repository.exportJson()

        repository.clearAll()
        repository.importJson(json).getOrThrow()

        val restoredParent = repository.data.value.task(task.id)!!
        val restoredNext = repository.data.value.task(nextId)!!
        assertEquals(Recurrence.DAILY, restoredParent.recurrence)
        assertEquals(Recurrence.DAILY, restoredNext.recurrence)
        assertEquals(task.id, restoredNext.parentId)
    }
}
