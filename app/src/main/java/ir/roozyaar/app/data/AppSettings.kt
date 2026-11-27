package ir.roozyaar.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "هماهنگ با سیستم"),
    LIGHT("light", "روشن"),
    DARK("dark", "تاریک");
    companion object {
        fun from(value: String?) = entries.firstOrNull { it.key == value } ?: SYSTEM
    }
}

enum class AccentChoice(val key: String, val label: String) {
    INDIGO("indigo", "نیلی"),
    LAVENDER("lavender", "اسطوخودوس"),
    MINT("mint", "نعنا"),
    AMBER("amber", "کهربا");
    companion object {
        fun from(value: String?) = entries.firstOrNull { it.key == value } ?: INDIGO
    }
}

data class AppSettings(
    val userName: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentChoice = AccentChoice.INDIGO,
    val fontScale: Float = 1f,
    val hapticsEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val taskReminders: Boolean = true,
    val habitReminders: Boolean = true,
    val weeklyReport: Boolean = true,
    val quietHours: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 30,
    val lastBackupAt: Long = 0L
)

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("roozyar_settings", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<AppSettings> = _state

    private fun read(): AppSettings = AppSettings(
        userName = prefs.getString("userName", "") ?: "",
        themeMode = ThemeMode.from(prefs.getString("themeMode", "system")),
        accent = AccentChoice.from(prefs.getString("accent", "indigo")),
        fontScale = prefs.getFloat("fontScale", 1f),
        hapticsEnabled = prefs.getBoolean("haptics", true),
        reduceMotion = prefs.getBoolean("reduceMotion", false),
        notificationsEnabled = prefs.getBoolean("notifications", false),
        taskReminders = prefs.getBoolean("taskReminders", true),
        habitReminders = prefs.getBoolean("habitReminders", true),
        weeklyReport = prefs.getBoolean("weeklyReport", true),
        quietHours = prefs.getBoolean("quietHours", false),
        reminderHour = prefs.getInt("reminderHour", 8),
        reminderMinute = prefs.getInt("reminderMinute", 30),
        lastBackupAt = prefs.getLong("lastBackupAt", 0L)
    )

    fun isFirstRun(): Boolean = !prefs.getBoolean("hasSeeded", false)

    fun markSeeded() {
        prefs.edit().putBoolean("hasSeeded", true).apply()
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_state.value)
        prefs.edit()
            .putString("userName", next.userName)
            .putString("themeMode", next.themeMode.key)
            .putString("accent", next.accent.key)
            .putFloat("fontScale", next.fontScale)
            .putBoolean("haptics", next.hapticsEnabled)
            .putBoolean("reduceMotion", next.reduceMotion)
            .putBoolean("notifications", next.notificationsEnabled)
            .putBoolean("taskReminders", next.taskReminders)
            .putBoolean("habitReminders", next.habitReminders)
            .putBoolean("weeklyReport", next.weeklyReport)
            .putBoolean("quietHours", next.quietHours)
            .putInt("reminderHour", next.reminderHour)
            .putInt("reminderMinute", next.reminderMinute)
            .putLong("lastBackupAt", next.lastBackupAt)
            .apply()
        _state.value = next
    }
}
