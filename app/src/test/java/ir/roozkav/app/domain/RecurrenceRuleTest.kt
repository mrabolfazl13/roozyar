package ir.roozkav.app.domain

import ir.roozkav.app.data.Recurrence
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RecurrenceRuleTest {

    private fun day(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).toEpochDay()

    @Test
    fun noneKeepsTheSameDay() {
        val today = day(2026, 12, 15)
        assertEquals(today, RecurrenceRule.next(today, Recurrence.NONE))
    }

    @Test
    fun dailyMovesOneDayForward() {
        val today = day(2026, 12, 15)
        assertEquals(day(2026, 12, 16), RecurrenceRule.next(today, Recurrence.DAILY))
    }

    @Test
    fun weeklyMovesSevenDaysForwardAcrossMonthEnd() {
        val today = day(2026, 12, 28)
        assertEquals(day(2027, 1, 4), RecurrenceRule.next(today, Recurrence.WEEKLY))
    }

    @Test
    fun monthlyKeepsDayOfMonth() {
        val today = day(2026, 12, 15)
        assertEquals(day(2027, 1, 15), RecurrenceRule.next(today, Recurrence.MONTHLY))
    }

    @Test
    fun monthlyClampsToShorterMonth() {
        assertEquals(day(2026, 2, 28), RecurrenceRule.next(day(2026, 1, 31), Recurrence.MONTHLY))
        assertEquals(day(2028, 2, 29), RecurrenceRule.next(day(2028, 1, 31), Recurrence.MONTHLY))
    }

    @Test
    fun monthlyHandlesYearRollover() {
        assertEquals(day(2027, 1, 10), RecurrenceRule.next(day(2026, 12, 10), Recurrence.MONTHLY))
    }

    @Test
    fun dailyCrossesLeapDay() {
        assertEquals(day(2028, 2, 29), RecurrenceRule.next(day(2028, 2, 28), Recurrence.DAILY))
        assertEquals(day(2028, 3, 1), RecurrenceRule.next(day(2028, 2, 29), Recurrence.DAILY))
    }
}
