package ir.roozkav.app.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ir.roozkav.app.domain.RecurrenceRule
import ir.roozkav.app.widget.WidgetRefresh
import org.json.JSONArray
import org.json.JSONObject

class RoozkavRepository(context: Context) {
    private val appContext = context.applicationContext
    private val helper = RoozkavDatabase(appContext)
    private val _data = MutableStateFlow(AppData())
    val data: StateFlow<AppData> = _data.asStateFlow()

    private val db: SQLiteDatabase get() = helper.writableDatabase

    fun initialize(seedIfEmpty: Boolean = true) {
        val database = db
        val count = database.rawQuery(
            "SELECT (SELECT COUNT(*) FROM tasks) + (SELECT COUNT(*) FROM habits) + " +
                "(SELECT COUNT(*) FROM goals) + (SELECT COUNT(*) FROM notes)", null
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        if (seedIfEmpty && count == 0) {
            database.beginTransaction()
            try {
                SeedData.insert(database)
                database.setTransactionSuccessful()
            } finally {
                database.endTransaction()
            }
        }
        refresh()
    }

    @Synchronized
    fun seedDemo() {
        db.beginTransaction()
        try {
            SeedData.insert(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refresh()
    }

    @Synchronized
    fun refresh() {
        _data.value = readAll()
        // Every write path funnels through refresh(), so this is the one place the
        // home-screen widget needs to hear about. Debounced inside WidgetRefresh.
        WidgetRefresh.request(appContext)
    }

    /**
     * Fresh read straight from SQLite without touching shared state or notifying anyone.
     * Used by the widget, which must not trigger another refresh cycle from inside a refresh.
     */
    @Synchronized
    fun readSnapshot(): AppData = readAll()

    private fun readAll(): AppData = AppData(
        tasks = readTasks(),
        habits = readHabits(),
        habitLogs = readHabitLogs(),
        goals = readGoals(),
        milestones = readMilestones(),
        notes = readNotes(),
        focusSessions = readFocusSessions()
    )

    // ---------- Tasks ----------
    @Synchronized
    fun addTask(task: Task): Task {
        val values = taskValues(task)
        val id = db.insertOrThrow("tasks", null, values)
        refresh()
        return task.copy(id = id)
    }

    @Synchronized
    fun updateTask(task: Task) {
        db.update("tasks", taskValues(task), "id = ?", arrayOf(task.id.toString()))
        refresh()
    }

    /**
     * Marks a task done or open.
     *
     * Completing a recurring task also creates its next occurrence and returns its id, so the
     * caller can tell the user when the next one is due. Re-opening the task removes that
     * untouched occurrence again, which keeps undo symmetric.
     */
    @Synchronized
    fun setTaskCompleted(taskId: Long, completed: Boolean): Long? {
        val values = ContentValues().apply {
            put("completed", if (completed) 1 else 0)
            put("completedAt", if (completed) System.currentTimeMillis() else null)
        }
        db.update("tasks", values, "id = ?", arrayOf(taskId.toString()))

        var spawnedId: Long? = null
        val snapshot = readAll()
        val task = snapshot.task(taskId)
        if (task != null) {
            if (completed && task.recurrence != Recurrence.NONE) {
                val alreadySpawned = snapshot.tasks.any { it.parentId == taskId && !it.completed }
                if (!alreadySpawned) {
                    val next = task.copy(
                        id = 0L,
                        dueDate = RecurrenceRule.next(task.dueDate, task.recurrence),
                        completed = false,
                        completedAt = null,
                        createdAt = System.currentTimeMillis(),
                        parentId = taskId
                    )
                    spawnedId = db.insertOrThrow("tasks", null, taskValues(next))
                }
            } else if (!completed) {
                db.delete("tasks", "parentId = ? AND completed = 0", arrayOf(taskId.toString()))
            }
        }
        refresh()
        return spawnedId
    }

    @Synchronized
    fun deleteTask(taskId: Long) {
        db.delete("tasks", "id = ?", arrayOf(taskId.toString()))
        refresh()
    }

    @Synchronized
    fun restoreTask(task: Task) {
        val values = taskValues(task)
        values.put("id", task.id)
        db.insertWithOnConflict("tasks", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        refresh()
    }

    @Synchronized
    fun reorderTasks(ids: List<Long>) {
        db.beginTransaction()
        try {
            ids.forEachIndexed { index, id ->
                db.update("tasks", ContentValues().apply { put("sortOrder", index) }, "id = ?", arrayOf(id.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refresh()
    }

    // ---------- Habits ----------
    @Synchronized
    fun addHabit(habit: Habit): Habit {
        val id = db.insertOrThrow("habits", null, habitValues(habit))
        refresh()
        return habit.copy(id = id)
    }

    @Synchronized
    fun updateHabit(habit: Habit) {
        db.update("habits", habitValues(habit), "id = ?", arrayOf(habit.id.toString()))
        refresh()
    }

    @Synchronized
    fun deleteHabit(habitId: Long) {
        db.beginTransaction()
        try {
            db.delete("habit_logs", "habitId = ?", arrayOf(habitId.toString()))
            db.delete("habits", "id = ?", arrayOf(habitId.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refresh()
    }

    @Synchronized
    fun toggleHabit(habitId: Long, epochDay: Long): Boolean {
        val exists = db.rawQuery(
            "SELECT 1 FROM habit_logs WHERE habitId = ? AND epochDay = ?",
            arrayOf(habitId.toString(), epochDay.toString())
        ).use { it.moveToFirst() }
        if (exists) {
            db.delete("habit_logs", "habitId = ? AND epochDay = ?", arrayOf(habitId.toString(), epochDay.toString()))
        } else {
            db.insertWithOnConflict("habit_logs", null, ContentValues().apply {
                put("habitId", habitId)
                put("epochDay", epochDay)
            }, SQLiteDatabase.CONFLICT_REPLACE)
        }
        refresh()
        return !exists
    }

    @Synchronized
    fun reorderHabits(ids: List<Long>) {
        ids.forEachIndexed { index, id ->
            db.update("habits", ContentValues().apply { put("sortOrder", index) }, "id = ?", arrayOf(id.toString()))
        }
        refresh()
    }

    // ---------- Goals ----------
    @Synchronized
    fun addGoal(goal: Goal): Goal {
        val id = db.insertOrThrow("goals", null, goalValues(goal))
        refresh()
        return goal.copy(id = id)
    }

    @Synchronized
    fun updateGoal(goal: Goal) {
        db.update("goals", goalValues(goal), "id = ?", arrayOf(goal.id.toString()))
        refresh()
    }

    @Synchronized
    fun deleteGoal(goalId: Long) {
        db.beginTransaction()
        try {
            db.delete("milestones", "goalId = ?", arrayOf(goalId.toString()))
            db.update("tasks", ContentValues().apply { putNull("goalId") }, "goalId = ?", arrayOf(goalId.toString()))
            db.delete("goals", "id = ?", arrayOf(goalId.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refresh()
    }

    @Synchronized
    fun addMilestone(goalId: Long, title: String): Milestone {
        val order = _data.value.milestonesOf(goalId).size
        val id = db.insertOrThrow("milestones", null, ContentValues().apply {
            put("goalId", goalId)
            put("title", title)
            put("done", 0)
            put("sortOrder", order)
        })
        refresh()
        return Milestone(id, goalId, title, false, order)
    }

    @Synchronized
    fun updateMilestone(milestone: Milestone) {
        db.update("milestones", ContentValues().apply {
            put("title", milestone.title)
            put("done", if (milestone.done) 1 else 0)
            put("sortOrder", milestone.sortOrder)
        }, "id = ?", arrayOf(milestone.id.toString()))
        refresh()
    }

    @Synchronized
    fun deleteMilestone(milestoneId: Long) {
        db.delete("milestones", "id = ?", arrayOf(milestoneId.toString()))
        refresh()
    }

    // ---------- Notes ----------
    @Synchronized
    fun addNote(note: Note): Note {
        val id = db.insertOrThrow("notes", null, noteValues(note))
        refresh()
        return note.copy(id = id)
    }

    @Synchronized
    fun updateNote(note: Note) {
        db.update("notes", noteValues(note.copy(updatedAt = System.currentTimeMillis())), "id = ?", arrayOf(note.id.toString()))
        refresh()
    }

    @Synchronized
    fun deleteNote(noteId: Long) {
        db.delete("notes", "id = ?", arrayOf(noteId.toString()))
        refresh()
    }

    @Synchronized
    fun togglePin(noteId: Long) {
        val note = _data.value.notes.firstOrNull { it.id == noteId } ?: return
        db.update("notes", ContentValues().apply {
            put("pinned", if (note.pinned) 0 else 1)
            put("updatedAt", System.currentTimeMillis())
        }, "id = ?", arrayOf(noteId.toString()))
        refresh()
    }

    // ---------- Focus ----------
    @Synchronized
    fun addFocusSession(session: FocusSession): FocusSession {
        val id = db.insertOrThrow("focus_sessions", null, ContentValues().apply {
            put("startedAt", session.startedAt)
            put("minutes", session.minutes)
            put("completed", if (session.completed) 1 else 0)
            put("label", session.label)
        })
        refresh()
        return session.copy(id = id)
    }

    // ---------- Backup ----------
    fun exportJson(): String {
        val data = _data.value
        val root = JSONObject().apply {
            put("app", "Roozkav")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("tasks", JSONArray().apply { data.tasks.forEach { put(taskJson(it)) } })
            put("habits", JSONArray().apply { data.habits.forEach { put(habitJson(it)) } })
            put("habitLogs", JSONArray().apply {
                data.habitLogs.forEach { put(JSONObject().put("habitId", it.habitId).put("epochDay", it.epochDay)) }
            })
            put("goals", JSONArray().apply { data.goals.forEach { put(goalJson(it)) } })
            put("milestones", JSONArray().apply { data.milestones.forEach { put(milestoneJson(it)) } })
            put("notes", JSONArray().apply { data.notes.forEach { put(noteJson(it)) } })
            put("focusSessions", JSONArray().apply { data.focusSessions.forEach { put(focusJson(it)) } })
        }
        return root.toString(2)
    }

    fun importJson(text: String): Result<Int> = runCatching {
        val root = JSONObject(text)
        require(root.optString("app") == "Roozkav") { "این فایل پشتیبان متعلق به روزکاو نیست." }
        val database = db
        database.beginTransaction()
        try {
            database.delete("tasks", null, null)
            database.delete("habit_logs", null, null)
            database.delete("habits", null, null)
            database.delete("milestones", null, null)
            database.delete("goals", null, null)
            database.delete("notes", null, null)
            database.delete("focus_sessions", null, null)

            var imported = 0
            root.optJSONArray("tasks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("tasks", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("title", o.getString("title"))
                        put("notes", o.optString("notes"))
                        put("dueDate", o.getLong("dueDate"))
                        put("dueTime", if (o.isNull("dueTime")) null else o.getString("dueTime"))
                        put("priority", o.optString("priority", "MEDIUM"))
                        put("category", o.optString("category", "PERSONAL"))
                        put("completed", o.optInt("completed"))
                        put("completedAt", if (o.isNull("completedAt")) null else o.getLong("completedAt"))
                        put("createdAt", o.optLong("createdAt", System.currentTimeMillis()))
                        put("sortOrder", o.optInt("sortOrder"))
                        put("goalId", if (o.isNull("goalId")) null else o.getLong("goalId"))
                        put("reminderEnabled", o.optInt("reminderEnabled", 0))
                        put("recurrence", o.optString("recurrence", Recurrence.NONE.key))
                        put("parentId", if (o.isNull("parentId")) null else o.optLong("parentId"))
                    })
                    imported++
                }
            }
            root.optJSONArray("habits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("habits", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("title", o.getString("title"))
                        put("note", o.optString("note"))
                        put("emoji", o.optString("emoji", "🌿"))
                        put("color", o.optString("color", "INDIGO"))
                        put("targetPerWeek", o.optInt("targetPerWeek", 7))
                        put("createdAt", o.optLong("createdAt", System.currentTimeMillis()))
                        put("archived", o.optInt("archived"))
                        put("sortOrder", o.optInt("sortOrder"))
                    })
                    imported++
                }
            }
            root.optJSONArray("habitLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertWithOnConflict("habit_logs", null, ContentValues().apply {
                        put("habitId", o.getLong("habitId"))
                        put("epochDay", o.getLong("epochDay"))
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
            root.optJSONArray("goals")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("goals", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("title", o.getString("title"))
                        put("description", o.optString("description"))
                        put("targetDate", o.getLong("targetDate"))
                        put("color", o.optString("color", "INDIGO"))
                        put("category", o.optString("category", "PERSONAL"))
                        put("createdAt", o.optLong("createdAt", System.currentTimeMillis()))
                        put("archived", o.optInt("archived"))
                        put("sortOrder", o.optInt("sortOrder"))
                    })
                    imported++
                }
            }
            root.optJSONArray("milestones")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("milestones", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("goalId", o.getLong("goalId"))
                        put("title", o.getString("title"))
                        put("done", o.optInt("done"))
                        put("sortOrder", o.optInt("sortOrder"))
                    })
                }
            }
            root.optJSONArray("notes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("notes", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("title", o.getString("title"))
                        put("content", o.optString("content"))
                        put("color", o.optString("color", "LAVENDER"))
                        put("pinned", o.optInt("pinned"))
                        put("tag", o.optString("tag"))
                        put("createdAt", o.optLong("createdAt", System.currentTimeMillis()))
                        put("updatedAt", o.optLong("updatedAt", System.currentTimeMillis()))
                    })
                    imported++
                }
            }
            root.optJSONArray("focusSessions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    database.insertOrThrow("focus_sessions", null, ContentValues().apply {
                        put("id", o.getLong("id"))
                        put("startedAt", o.getLong("startedAt"))
                        put("minutes", o.getInt("minutes"))
                        put("completed", o.optInt("completed", 1))
                        put("label", o.optString("label"))
                    })
                }
            }
            database.setTransactionSuccessful()
            imported
        } finally {
            database.endTransaction()
        }.also { refresh() }
    }

    @Synchronized
    fun clearAll() {
        db.beginTransaction()
        try {
            db.delete("tasks", null, null)
            db.delete("habit_logs", null, null)
            db.delete("habits", null, null)
            db.delete("milestones", null, null)
            db.delete("goals", null, null)
            db.delete("notes", null, null)
            db.delete("focus_sessions", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refresh()
    }

    // ---------- Mapping ----------
    private fun taskValues(task: Task) = ContentValues().apply {
        put("title", task.title)
        put("notes", task.notes)
        put("dueDate", task.dueDate)
        put("dueTime", task.dueTime)
        put("priority", task.priority.name)
        put("category", task.category.key)
        put("completed", if (task.completed) 1 else 0)
        put("completedAt", task.completedAt)
        put("createdAt", task.createdAt)
        put("sortOrder", task.sortOrder)
        put("goalId", task.goalId)
        put("reminderEnabled", if (task.reminderEnabled) 1 else 0)
        put("recurrence", task.recurrence.key)
        put("parentId", task.parentId)
    }

    private fun habitValues(habit: Habit) = ContentValues().apply {
        put("title", habit.title)
        put("note", habit.note)
        put("emoji", habit.emoji)
        put("color", habit.color.name)
        put("targetPerWeek", habit.targetPerWeek)
        put("createdAt", habit.createdAt)
        put("archived", if (habit.archived) 1 else 0)
        put("sortOrder", habit.sortOrder)
    }

    private fun goalValues(goal: Goal) = ContentValues().apply {
        put("title", goal.title)
        put("description", goal.description)
        put("targetDate", goal.targetDate)
        put("color", goal.color.name)
        put("category", goal.category.key)
        put("createdAt", goal.createdAt)
        put("archived", if (goal.archived) 1 else 0)
        put("sortOrder", goal.sortOrder)
    }

    private fun noteValues(note: Note) = ContentValues().apply {
        put("title", note.title)
        put("content", note.content)
        put("color", note.color.name)
        put("pinned", if (note.pinned) 1 else 0)
        put("tag", note.tag)
        put("createdAt", note.createdAt)
        put("updatedAt", note.updatedAt)
    }

    private fun taskJson(task: Task) = JSONObject().apply {
        put("id", task.id)
        put("title", task.title)
        put("notes", task.notes)
        put("dueDate", task.dueDate)
        put("dueTime", task.dueTime ?: JSONObject.NULL)
        put("priority", task.priority.name)
        put("category", task.category.key)
        put("completed", if (task.completed) 1 else 0)
        put("completedAt", task.completedAt ?: JSONObject.NULL)
        put("createdAt", task.createdAt)
        put("sortOrder", task.sortOrder)
        put("goalId", task.goalId ?: JSONObject.NULL)
        put("reminderEnabled", if (task.reminderEnabled) 1 else 0)
        put("recurrence", task.recurrence.key)
        put("parentId", task.parentId ?: JSONObject.NULL)
    }

    private fun habitJson(habit: Habit) = JSONObject().apply {
        put("id", habit.id)
        put("title", habit.title)
        put("note", habit.note)
        put("emoji", habit.emoji)
        put("color", habit.color.name)
        put("targetPerWeek", habit.targetPerWeek)
        put("createdAt", habit.createdAt)
        put("archived", if (habit.archived) 1 else 0)
        put("sortOrder", habit.sortOrder)
    }

    private fun goalJson(goal: Goal) = JSONObject().apply {
        put("id", goal.id)
        put("title", goal.title)
        put("description", goal.description)
        put("targetDate", goal.targetDate)
        put("color", goal.color.name)
        put("category", goal.category.key)
        put("createdAt", goal.createdAt)
        put("archived", if (goal.archived) 1 else 0)
        put("sortOrder", goal.sortOrder)
    }

    private fun milestoneJson(item: Milestone) = JSONObject().apply {
        put("id", item.id)
        put("goalId", item.goalId)
        put("title", item.title)
        put("done", if (item.done) 1 else 0)
        put("sortOrder", item.sortOrder)
    }

    private fun noteJson(note: Note) = JSONObject().apply {
        put("id", note.id)
        put("title", note.title)
        put("content", note.content)
        put("color", note.color.name)
        put("pinned", if (note.pinned) 1 else 0)
        put("tag", note.tag)
        put("createdAt", note.createdAt)
        put("updatedAt", note.updatedAt)
    }

    private fun focusJson(item: FocusSession) = JSONObject().apply {
        put("id", item.id)
        put("startedAt", item.startedAt)
        put("minutes", item.minutes)
        put("completed", if (item.completed) 1 else 0)
        put("label", item.label)
    }

    private fun readTasks(): List<Task> = db.query("tasks", null, null, null, null, null, "sortOrder ASC, dueDate ASC, dueTime ASC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                Task(
                    id = c.long("id"),
                    title = c.str("title"),
                    notes = c.str("notes"),
                    dueDate = c.long("dueDate"),
                    dueTime = c.nullableStr("dueTime"),
                    priority = runCatching { TaskPriority.valueOf(c.str("priority")) }.getOrDefault(TaskPriority.MEDIUM),
                    category = TaskCategory.from(c.str("category")),
                    completed = c.int("completed") == 1,
                    completedAt = c.nullableLong("completedAt"),
                    createdAt = c.long("createdAt"),
                    sortOrder = c.int("sortOrder"),
                    goalId = c.nullableLong("goalId"),
                    reminderEnabled = c.int("reminderEnabled") == 1,
                    recurrence = Recurrence.from(c.nullableStr("recurrence")),
                    parentId = c.nullableLong("parentId")
                )
            )
        }
    }

    private fun readHabits(): List<Habit> = db.query("habits", null, null, null, null, null, "sortOrder ASC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                Habit(
                    id = c.long("id"),
                    title = c.str("title"),
                    note = c.str("note"),
                    emoji = c.str("emoji"),
                    color = ColorKey.from(c.str("color")),
                    targetPerWeek = c.int("targetPerWeek"),
                    createdAt = c.long("createdAt"),
                    archived = c.int("archived") == 1,
                    sortOrder = c.int("sortOrder")
                )
            )
        }
    }

    private fun readHabitLogs(): List<HabitLog> = db.query("habit_logs", null, null, null, null, null, null).use { c ->
        buildList {
            while (c.moveToNext()) add(HabitLog(c.long("habitId"), c.long("epochDay")))
        }
    }

    private fun readGoals(): List<Goal> = db.query("goals", null, null, null, null, null, "sortOrder ASC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                Goal(
                    id = c.long("id"),
                    title = c.str("title"),
                    description = c.str("description"),
                    targetDate = c.long("targetDate"),
                    color = ColorKey.from(c.str("color")),
                    category = TaskCategory.from(c.str("category")),
                    createdAt = c.long("createdAt"),
                    archived = c.int("archived") == 1,
                    sortOrder = c.int("sortOrder")
                )
            )
        }
    }

    private fun readMilestones(): List<Milestone> = db.query("milestones", null, null, null, null, null, "sortOrder ASC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                Milestone(
                    id = c.long("id"),
                    goalId = c.long("goalId"),
                    title = c.str("title"),
                    done = c.int("done") == 1,
                    sortOrder = c.int("sortOrder")
                )
            )
        }
    }

    private fun readNotes(): List<Note> = db.query("notes", null, null, null, null, null, "pinned DESC, updatedAt DESC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                Note(
                    id = c.long("id"),
                    title = c.str("title"),
                    content = c.str("content"),
                    color = ColorKey.from(c.str("color")),
                    pinned = c.int("pinned") == 1,
                    tag = c.str("tag"),
                    createdAt = c.long("createdAt"),
                    updatedAt = c.long("updatedAt")
                )
            )
        }
    }

    private fun readFocusSessions(): List<FocusSession> = db.query("focus_sessions", null, null, null, null, null, "startedAt DESC").use { c ->
        buildList {
            while (c.moveToNext()) add(
                FocusSession(
                    id = c.long("id"),
                    startedAt = c.long("startedAt"),
                    minutes = c.int("minutes"),
                    completed = c.int("completed") == 1,
                    label = c.str("label")
                )
            )
        }
    }

    private fun Cursor.long(name: String): Long = getLong(getColumnIndexOrThrow(name))
    private fun Cursor.int(name: String): Int = getInt(getColumnIndexOrThrow(name))
    private fun Cursor.str(name: String): String = getString(getColumnIndexOrThrow(name)) ?: ""
    private fun Cursor.nullableStr(name: String): String? {
        val index = getColumnIndexOrThrow(name)
        return if (isNull(index)) null else getString(index)
    }
    private fun Cursor.nullableLong(name: String): Long? {
        val index = getColumnIndexOrThrow(name)
        return if (isNull(index)) null else getLong(index)
    }
}
