package ir.roozyaar.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import ir.roozyaar.app.data.AppSettings
import ir.roozyaar.app.data.FocusSession
import ir.roozyaar.app.data.Goal
import ir.roozyaar.app.data.Habit
import ir.roozyaar.app.data.Milestone
import ir.roozyaar.app.data.Note
import ir.roozyaar.app.data.RoozyaarRepository
import ir.roozyaar.app.data.SettingsStore
import ir.roozyaar.app.data.Task
import ir.roozyaar.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AppMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val repository = RoozyaarRepository(application)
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
    }

    // ---------- Tasks ----------
    fun saveTask(task: Task): Task {
        val saved = if (task.id == 0L) repository.addTask(task) else {
            repository.updateTask(task)
            task
        }
        notify(if (task.id == 0L) "وظیفه تازه ساخته شد" else "تغییرها ذخیره شد")
        return saved
    }

    fun toggleTask(task: Task) {
        repository.setTaskCompleted(task.id, !task.completed)
        if (task.completed) {
            notify("وظیفه به فهرست برگشت", "بازگردانی") {
                repository.setTaskCompleted(task.id, true)
                notify("دوباره انجام‌شده شد")
            }
        } else {
            notify("آفرین، یک قدم جلو رفت", "بازگردانی") {
                repository.setTaskCompleted(task.id, false)
                notify("وظیفه دوباره باز شد")
            }
        }
    }

    fun deleteTaskWithUndo(task: Task) {
        repository.deleteTask(task.id)
        notify("«" + task.title + "» حذف شد", "بازگردانی") {
            repository.restoreTask(task)
            notify("وظیفه بازگردانده شد")
        }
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
    fun recordFocus(minutes: Int, label: String, completed: Boolean = true) {
        if (minutes <= 0) return
        repository.addFocusSession(
            FocusSession(
                startedAt = System.currentTimeMillis() - minutes * 60_000L,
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
