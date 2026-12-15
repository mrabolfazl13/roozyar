package ir.roozkav.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.data.FocusSession
import ir.roozkav.app.data.Goal
import ir.roozkav.app.data.Habit
import ir.roozkav.app.data.Milestone
import ir.roozkav.app.data.Note
import ir.roozkav.app.data.PersianDate
import ir.roozkav.app.data.RoozkavRepository
import ir.roozkav.app.data.SettingsStore
import ir.roozkav.app.data.Task
import ir.roozkav.app.notifications.ReminderScheduler
import ir.roozkav.app.notifications.TaskReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AppMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val repository = RoozkavRepository(application)
    val settingsStore = SettingsStore(application)

    val data = repository.data
    val settings: StateFlow<AppSettings> = settingsStore.state

    private val _message = MutableStateFlow<AppMessage?>(null)
    val message: StateFlow<AppMessage?> = _message

    init {
        val firstRun = settingsStore.isFirstRun()
        repository.initialize(seedIfEmpty = firstRun)
        if (firstRun) settingsStore.markSeeded()
        ReminderScheduler.sync(application, settings.value)
        TaskReminderScheduler.sync(application, settings.value, repository.data.value)
    }

    fun notify(text: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
        _message.value = AppMessage(text = text, actionLabel = actionLabel, action = action)
    }

    fun dismissMessage() {
        _message.value = null
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        settingsStore.update(transform)
        ReminderScheduler.sync(getApplication(), settings.value)
        TaskReminderScheduler.sync(getApplication(), settings.value, repository.data.value)
    }

    // ---------- Tasks ----------
    fun saveTask(task: Task): Task {
        val saved = if (task.id == 0L) repository.addTask(task) else {
            repository.updateTask(task)
            task
        }
        syncTaskReminders()
        notify(if (task.id == 0L) "وظیفه تازه ساخته شد" else "تغییرها ذخیره شد")
        return saved
    }

    fun toggleTask(task: Task) {
        val nextOccurrenceId = repository.setTaskCompleted(task.id, !task.completed)
        syncTaskReminders()
        if (task.completed) {
            notify("وظیفه به فهرست برگشت", "بازگردانی") {
                repository.setTaskCompleted(task.id, true)
                syncTaskReminders()
                notify("دوباره انجام‌شده شد")
            }
        } else {
            val next = nextOccurrenceId?.let { repository.data.value.task(it) }
            if (next != null) {
                notify(
                    "انجام شد؛ تکرار بعدی برای " + PersianDate.relativeDay(next.dueDate),
                    "بازگردانی"
                ) {
                    repository.setTaskCompleted(task.id, false)
                    syncTaskReminders()
                    notify("تکرار بعدی برداشته شد")
                }
            } else {
                notify("آفرین، یک قدم جلو رفت", "بازگردانی") {
                    repository.setTaskCompleted(task.id, false)
                    syncTaskReminders()
                    notify("وظیفه دوباره باز شد")
                }
            }
        }
    }

    fun deleteTaskWithUndo(task: Task) {
        repository.deleteTask(task.id)
        TaskReminderScheduler.cancel(getApplication(), task)
        syncTaskReminders()
        notify("«" + task.title + "» حذف شد", "بازگردانی") {
            repository.restoreTask(task)
            syncTaskReminders()
            notify("وظیفه بازگردانده شد")
        }
    }

    private fun syncTaskReminders() {
        TaskReminderScheduler.sync(getApplication(), settings.value, repository.data.value)
    }

    // ---------- Habits ----------
    fun saveHabit(habit: Habit): Habit {
        val saved = if (habit.id == 0L) repository.addHabit(habit) else {
            repository.updateHabit(habit)
            habit
        }
        notify(if (habit.id == 0L) "عادت تازه ساخته شد" else "تغییرهای عادت ذخیره شد")
        return saved
    }

    fun toggleHabit(habit: Habit, epochDay: Long) {
        val nowDone = repository.toggleHabit(habit.id, epochDay)
        if (nowDone) {
            notify("ثبت شد؛ زنجیره‌ات ادامه دارد", "لغو") {
                repository.toggleHabit(habit.id, epochDay)
                notify("ثبت امروز برداشته شد")
            }
        } else {
            notify("ثبت این روز برداشته شد", "بازگردانی") {
                repository.toggleHabit(habit.id, epochDay)
                notify("دوباره ثبت شد")
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        repository.deleteHabit(habit.id)
        notify("عادت حذف شد")
    }

    // ---------- Goals ----------
    fun saveGoal(goal: Goal): Goal {
        val saved = if (goal.id == 0L) repository.addGoal(goal) else {
            repository.updateGoal(goal)
            goal
        }
        notify(if (goal.id == 0L) "هدف تازه ساخته شد" else "تغییرهای هدف ذخیره شد")
        return saved
    }

    fun deleteGoal(goal: Goal) {
        repository.deleteGoal(goal.id)
        notify("هدف و گام‌هایش حذف شد")
    }

    fun addMilestone(goalId: Long, title: String) {
        if (title.isBlank()) return
        repository.addMilestone(goalId, title.trim())
        notify("گام تازه اضافه شد")
    }

    fun toggleMilestone(milestone: Milestone) {
        repository.updateMilestone(milestone.copy(done = !milestone.done))
        if (!milestone.done) notify("یک گام به هدف نزدیک‌تر شدی") else notify("گام دوباره باز شد")
    }

    fun deleteMilestone(milestone: Milestone) {
        repository.deleteMilestone(milestone.id)
        notify("گام حذف شد")
    }

    fun updateMilestoneTitle(milestone: Milestone, title: String) {
        if (title.isBlank()) return
        repository.updateMilestone(milestone.copy(title = title.trim()))
    }

    // ---------- Notes ----------
    fun saveNote(note: Note): Note {
        val saved = if (note.id == 0L) repository.addNote(note) else {
            repository.updateNote(note)
            note
        }
        notify("یادداشت ذخیره شد")
        return saved
    }

    fun deleteNote(note: Note) {
        repository.deleteNote(note.id)
        notify("یادداشت حذف شد")
    }

    fun togglePin(note: Note) {
        repository.togglePin(note.id)
        notify(if (note.pinned) "سنجاق برداشته شد" else "یادداشت سنجاق شد")
    }

    // ---------- Focus ----------
    fun recordFocus(minutes: Int, label: String, completed: Boolean = true, startedAt: Long? = null) {
        if (minutes <= 0) return
        repository.addFocusSession(
            FocusSession(
                startedAt = startedAt ?: (System.currentTimeMillis() - minutes * 60_000L),
                minutes = minutes,
                completed = completed,
                label = label
            )
        )
        if (completed) notify("جلسه تمرکز ثبت شد؛ " + minutes + " دقیقه برای خودت")
    }

    // ---------- Backup ----------
    fun exportJson(): String = repository.exportJson()

    fun importJson(text: String): Result<Int> = repository.importJson(text)

    fun seedDemo() {
        repository.clearAll()
        repository.seedDemo()
        notify("داده‌های نمونه جای داده‌های فعلی را گرفت")
    }

    fun replaceMilestones(goalId: Long, milestones: List<Milestone>) {
        val current = repository.data.value.milestonesOf(goalId)
        current.forEach { old ->
            if (milestones.none { it.id == old.id }) repository.deleteMilestone(old.id)
        }
        milestones.forEachIndexed { index, item ->
            if (item.id == 0L) {
                val added = repository.addMilestone(goalId, item.title)
                if (item.done) repository.updateMilestone(added.copy(done = true, sortOrder = index))
            } else {
                val old = current.firstOrNull { it.id == item.id }
                if (old == null || old.title != item.title || old.done != item.done) {
                    repository.updateMilestone(item.copy(goalId = goalId, sortOrder = index))
                }
            }
        }
    }

    fun clearAll() {
        repository.clearAll()
        notify("همه داده‌ها پاک شد")
    }
}
