package ir.roozkav.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RoozkavDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        createTasks(db)
        createHabits(db)
        createGoals(db)
        createNotes(db)
        createFocusSessions(db)
        createIndexes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        migrate(db, oldVersion, newVersion)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Downgrade is only reachable by sideloading an older build next to a newer database.
        // Keep tables intact so a re-upgrade does not lose data.
        migrate(db, oldVersion, newVersion)
    }

    companion object {
        const val DATABASE_NAME = "roozkav.db"
        const val DATABASE_VERSION = 3

        /**
         * Forward-only, additive migrations. Every step must be safe to run on a database
         * whose tables were created by an older schema, and must never drop user tables.
         * Adding a new version means appending one more branch and bumping [DATABASE_VERSION].
         */
        fun migrate(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            if (oldVersion >= newVersion) return
            var version = oldVersion
            if (version < 1) {
                // Defensive: a database file that exists without the version 1 tables.
                createTasks(db)
                createHabits(db)
                createGoals(db)
                createNotes(db)
                createFocusSessions(db)
                createIndexes(db)
                version = 1
            }
            if (version < 2) {
                addColumnIfMissing(db, "tasks", "reminderEnabled", "INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_reminder ON tasks(reminderEnabled, dueDate)")
                version = 2
            }
            if (version < 3) {
                addColumnIfMissing(db, "tasks", "recurrence", "TEXT NOT NULL DEFAULT 'none'")
                addColumnIfMissing(db, "tasks", "parentId", "INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_parent ON tasks(parentId)")
                version = 3
            }
        }

        private fun addColumnIfMissing(db: SQLiteDatabase, table: String, column: String, definition: String) {
            if (hasColumn(db, table, column)) return
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
        }

        private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean =
            db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0 && cursor.getString(nameIndex) == column) return true
                }
                false
            }

        private fun createTasks(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS tasks (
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
                    goalId INTEGER,
                    reminderEnabled INTEGER NOT NULL DEFAULT 0,
                    recurrence TEXT NOT NULL DEFAULT 'none',
                    parentId INTEGER
                )
                """.trimIndent()
            )
        }

        private fun createHabits(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS habits (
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
                CREATE TABLE IF NOT EXISTS habit_logs (
                    habitId INTEGER NOT NULL,
                    epochDay INTEGER NOT NULL,
                    PRIMARY KEY (habitId, epochDay)
                )
                """.trimIndent()
            )
        }

        private fun createGoals(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS goals (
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
                CREATE TABLE IF NOT EXISTS milestones (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    goalId INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    done INTEGER NOT NULL DEFAULT 0,
                    sortOrder INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }

        private fun createNotes(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS notes (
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
        }

        private fun createFocusSessions(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS focus_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    startedAt INTEGER NOT NULL,
                    minutes INTEGER NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 1,
                    label TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )
        }

        private fun createIndexes(db: SQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_due ON tasks(dueDate)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_logs_day ON habit_logs(epochDay)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_milestones_goal ON milestones(goalId)")
        }
    }
}
