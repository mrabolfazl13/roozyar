package ir.roozyaar.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RoozyaarDatabase(context: Context) : SQLiteOpenHelper(context, "roozyar.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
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
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // نسخه اولیه؛ برای مهاجرت‌های آینده اینجا مسیر ارتقا اضافه می‌شود.
    }
}
