package ir.roozkav.app.domain

import ir.roozkav.app.data.PersianDate
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Pure conversion from stored task fields to an absolute trigger instant.
 *
 * Kept free of Android APIs so the scheduling rules can be unit-tested on the JVM
 * without a device or a clock.
 */
object ReminderTimes {

    const val QUIET_START_HOUR = 22
    const val QUIET_END_HOUR = 7

    /**
     * @param dueDate epoch day of the task date
     * @param dueTime "HH:mm" in English digits, or null when the task has no clock time
     * @param quietHours whether reminders must stay out of the night window
     * @return the millisecond timestamp to fire at, or null when the task cannot produce one
     */
    fun triggerAt(
        dueDate: Long,
        dueTime: String?,
        quietHours: Boolean,
        zone: ZoneId = ZoneId.systemDefault()
    ): Long? {
        val minutes = PersianDate.timeToMinutes(dueTime) ?: return null
        val date = LocalDate.ofEpochDay(dueDate)
        var at = LocalDateTime.of(date, LocalTime.of(minutes / 60, minutes % 60))
        if (quietHours) at = outsideQuietHours(at)
        return at.atZone(zone).toInstant().toEpochMilli()
    }

    /** Pushes a night-time instant to 07:00, either the same morning or the next one. */
    fun outsideQuietHours(at: LocalDateTime): LocalDateTime {
        val hour = at.hour
        return when {
            hour >= QUIET_START_HOUR -> at.toLocalDate().plusDays(1).atTime(QUIET_END_HOUR, 0)
            hour < QUIET_END_HOUR -> at.toLocalDate().atTime(QUIET_END_HOUR, 0)
            else -> at
        }
    }

    fun isInQuietHours(minutesOfDay: Int): Boolean {
        val hour = minutesOfDay / 60
        return hour >= QUIET_START_HOUR || hour < QUIET_END_HOUR
    }
}
