package ir.roozkav.app.data

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Freezes the version 1 schema exactly as it shipped, so a genuine v1 database file can be
 * upgraded and inspected. If this test starts failing, a migration is not backward compatible.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        context.deleteDatabase(RoozkavDatabase.DATABASE_NAME)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(RoozkavDatabase.DATABASE_NAME)
    }

    @Test
    fun upgradesVersionOneWithoutLosingRows() {
        createVersionOneDatabase()

        val helper = RoozkavDatabase(context)
        val db = helper.writableDatabase

        assertEquals(RoozkavDatabase.DATABASE_VERSION, db.version)

        db.rawQuery("SELECT title, dueTime, reminderEnabled FROM tasks", null).use { cursor ->
            assertTrue("the v1 task must survive the upgrade", cursor.moveToFirst())
            assertEquals("کار قدیمی", cursor.getString(0))
            assertEquals("09:15", cursor.getString(1))
            assertEquals(0, cursor.getInt(2))
        }

        db.rawQuery("SELECT title FROM habits", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("عادت قدیمی", cursor.getString(0))
        }

        db.rawQuery("SELECT title FROM notes", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("یادداشت قدیمی", cursor.getString(0))
        }

        assertTrue(hasColumn(db, "tasks", "reminderEnabled"))
        assertTrue(hasColumn(db, "tasks", "recurrence"))
        assertTrue(hasColumn(db, "tasks", "parentId"))
        db.rawQuery("SELECT recurrence, parentId FROM tasks", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("none", cursor.getString(0))
            assertTrue(cursor.isNull(1))
        }
        helper.close()
    }

    @Test
    fun upgradeIsIdempotentWhenRunTwice() {
        createVersionOneDatabase()
        val db = RoozkavDatabase(context).writableDatabase
        RoozkavDatabase.migrate(db, 1, 2)
        RoozkavDatabase.migrate(db, 1, 2)

        db.rawQuery("SELECT COUNT(*) FROM tasks", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
    }

    @Test
    fun freshInstallHasReminderColumnFromTheStart() {
        val helper = RoozkavDatabase(context)
        val db = helper.writableDatabase
        assertTrue(hasColumn(db, "tasks", "reminderEnabled"))

        db.execSQL(
            "INSERT INTO tasks (title, dueDate, priority, category, createdAt, reminderEnabled) " +
                "VALUES ('تازه', 20000, 'HIGH', 'work', 0, 1)"
        )
        db.rawQuery("SELECT reminderEnabled FROM tasks", null).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        helper.close()
    }

    @Test
    fun repositoryRoundTripsReminderFlag() {
        val repository = RoozkavRepository(context)
        repository.initialize(seedIfEmpty = false)
        val task = repository.addTask(
            Task(title = "با یادآور", dueTime = "18:45", reminderEnabled = true)
        )
        assertTrue(repository.data.value.task(task.id)!!.reminderEnabled)

        repository.updateTask(task.copy(reminderEnabled = false))
        assertFalse(repository.data.value.task(task.id)!!.reminderEnabled)

        val exported = repository.exportJson()
        repository.clearAll()
        repository.importJson(exported)
        assertFalse(repository.data.value.task(task.id)!!.reminderEnabled)
    }

    private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean =
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) {
                if (nameIndex >= 0 && cursor.getString(nameIndex) == column) return true
            }
            false
        }

    /** Verbatim v1 schema: no reminderEnabled column on tasks. */
    private fun createVersionOneDatabase() {
        val file = context.getDatabasePath(RoozkavDatabase.DATABASE_NAME)
        file.parentFile?.mkdirs()
        if (file.exists()) file.delete()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        db.execSQL(
            """
            CREATE TABLE tasks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                notes TEXT NOT NULL DEFAULT '',
                dueDate INTEGER NOT NULL,
                dueTime TEXT,
                priority TEXT NOT NULL,
                category TEXT NOT NULL,
                completed INTEGER NOT NULL DEFAULT 0,
                completedAt INTEGER,
                createdAt INTEGER NOT NULL,
                sortOrder INTEGER NOT NULL DEFAULT 0,
                goalId INTEGER
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE habits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                emoji TEXT NOT NULL DEFAULT '🌿',
                color TEXT NOT NULL,
                targetPerWeek INTEGER NOT NULL DEFAULT 7,
                createdAt INTEGER NOT NULL,
                archived INTEGER NOT NULL DEFAULT 0,
                sortOrder INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE habit_logs (
                habitId INTEGER NOT NULL,
                epochDay INTEGER NOT NULL,
                PRIMARY KEY (habitId, epochDay)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                targetDate INTEGER NOT NULL,
                color TEXT NOT NULL,
                category TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                archived INTEGER NOT NULL DEFAULT 0,
                sortOrder INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE milestones (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                goalId INTEGER NOT NULL,
                title TEXT NOT NULL,
                done INTEGER NOT NULL DEFAULT 0,
                sortOrder INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL DEFAULT '',
                color TEXT NOT NULL DEFAULT 'LAVENDER',
                pinned INTEGER NOT NULL DEFAULT 0,
                tag TEXT NOT NULL DEFAULT '',
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE focus_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                startedAt INTEGER NOT NULL,
                minutes INTEGER NOT NULL,
                completed INTEGER NOT NULL DEFAULT 1,
                label TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_tasks_due ON tasks(dueDate)")
        db.execSQL("CREATE INDEX idx_habit_logs_day ON habit_logs(epochDay)")
        db.execSQL("CREATE INDEX idx_milestones_goal ON milestones(goalId)")

        db.execSQL(
            "INSERT INTO tasks (title, dueDate, dueTime, priority, category, createdAt) " +
                "VALUES ('کار قدیمی', 20000, '09:15', 'HIGH', 'work', 1000)"
        )
        db.execSQL(
            "INSERT INTO habits (title, color, createdAt) VALUES ('عادت قدیمی', 'INDIGO', 1000)"
        )
        db.execSQL(
            "INSERT INTO notes (title, createdAt, updatedAt) VALUES ('یادداشت قدیمی', 1000, 1000)"
        )
        db.version = 1
        db.close()
    }
}
