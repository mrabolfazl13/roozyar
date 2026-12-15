package ir.roozkav.app.domain

import ir.roozkav.app.data.Recurrence
import java.time.LocalDate

/**
 * Pure calendar arithmetic for repeating tasks. Kept free of Android and of the clock so
 * the next-date rules can be unit-tested deterministically.
 */
object RecurrenceRule {

    /** Next occurrence's epoch day, or the same day when there is no repetition. */
    fun next(fromEpochDay: Long, recurrence: Recurrence): Long = when (recurrence) {
        Recurrence.NONE -> fromEpochDay
        Recurrence.DAILY -> fromEpochDay + 1
        Recurrence.WEEKLY -> fromEpochDay + 7
        // LocalDate.plusMonths clamps the day, so 31st of a month lands on the 28/29/30th.
        Recurrence.MONTHLY -> LocalDate.ofEpochDay(fromEpochDay).plusMonths(1).toEpochDay()
    }
}
