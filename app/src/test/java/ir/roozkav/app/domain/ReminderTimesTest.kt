package ir.roozkav.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReminderTimesTest {

    private val zone = ZoneId.of("Asia/Tehran")

    private fun epochDayOf(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).toEpochDay()

    @Test
    fun returnsNullWhenTaskHasNoClockTime() {
        assertNull(ReminderTimes.triggerAt(epochDayOf(2026, 12, 15), null, quietHours = false, zone = zone))
        assertNull(ReminderTimes.triggerAt(epochDayOf(2026, 12, 15), "  ", quietHours = false, zone = zone))
        assertNull(ReminderTimes.triggerAt(epochDayOf(2026, 12, 15), "not-a-time", quietHours = false, zone = zone))
    }

    @Test
    fun buildsInstantAtRequestedClockTime() {
        val day = epochDayOf(2026, 12, 15)
        val at = ReminderTimes.triggerAt(day, "09:30", quietHours = false, zone = zone)!!
        val local = java.time.Instant.ofEpochMilli(at).atZone(zone).toLocalDateTime()
        assertEquals(LocalDate.of(2026, 12, 15), local.toLocalDate())
        assertEquals(9, local.hour)
        assertEquals(30, local.minute)
    }

    @Test
    fun acceptsPersianDigitsInStoredTime() {
        val day = epochDayOf(2026, 12, 15)
        val english = ReminderTimes.triggerAt(day, "14:05", quietHours = false, zone = zone)!!
        val persian = ReminderTimes.triggerAt(day, "۱۴:۰۵", quietHours = false, zone = zone)!!
        assertEquals(english, persian)
    }

    @Test
    fun lateNightReminderMovesToNextMorningWhenQuietHoursOn() {
        val day = epochDayOf(2026, 12, 15)
        val at = ReminderTimes.triggerAt(day, "23:15", quietHours = true, zone = zone)!!
        val local = java.time.Instant.ofEpochMilli(at).atZone(zone).toLocalDateTime()
        assertEquals(LocalDate.of(2026, 12, 16), local.toLocalDate())
        assertEquals(7, local.hour)
        assertEquals(0, local.minute)
    }

    @Test
    fun earlyMorningReminderMovesToSameMorningWhenQuietHoursOn() {
        val day = epochDayOf(2026, 12, 15)
        val at = ReminderTimes.triggerAt(day, "05:20", quietHours = true, zone = zone)!!
        val local = java.time.Instant.ofEpochMilli(at).atZone(zone).toLocalDateTime()
        assertEquals(LocalDate.of(2026, 12, 15), local.toLocalDate())
        assertEquals(7, local.hour)
    }

    @Test
    fun daytimeReminderIsUntouchedByQuietHours() {
        val day = epochDayOf(2026, 12, 15)
        val quiet = ReminderTimes.triggerAt(day, "12:00", quietHours = true, zone = zone)!!
        val loud = ReminderTimes.triggerAt(day, "12:00", quietHours = false, zone = zone)!!
        assertEquals(loud, quiet)
    }

    @Test
    fun quietHoursWindowIsHalfOpenAtSevenAndTwentyTwo() {
        assertTrue(ReminderTimes.isInQuietHours(22 * 60))
        assertTrue(ReminderTimes.isInQuietHours(23 * 60 + 59))
        assertTrue(ReminderTimes.isInQuietHours(0))
        assertTrue(ReminderTimes.isInQuietHours(6 * 60 + 59))
        assertFalse(ReminderTimes.isInQuietHours(7 * 60))
        assertFalse(ReminderTimes.isInQuietHours(21 * 60 + 59))
    }

    @Test
    fun reminderOnAnotherDayKeepsItsOwnDate() {
        val day = epochDayOf(2027, 1, 3)
        val at = ReminderTimes.triggerAt(day, "08:00", quietHours = true, zone = zone)!!
        val local = java.time.Instant.ofEpochMilli(at).atZone(zone).toLocalDateTime()
        assertEquals(LocalDate.of(2027, 1, 3), local.toLocalDate())
    }
}
