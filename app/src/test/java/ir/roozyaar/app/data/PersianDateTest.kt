package ir.roozyaar.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PersianDateTest {

    @Test
    fun `nowruz 1403 maps to 20 March 2024`() {
        val date = PersianDate.fromGregorian(2024, 3, 20)
        assertEquals(JalaliDate(1403, 1, 1), date)
    }

    @Test
    fun `jalali first day round trips to gregorian`() {
        val epoch = PersianDate.epochDayOf(1403, 1, 1)
        assertEquals(LocalDate.of(2024, 3, 20).toEpochDay(), epoch)
    }

    @Test
    fun `round trip keeps day for a full solar year`() {
        var epoch = PersianDate.epochDayOf(1402, 1, 1)
        val end = PersianDate.epochDayOf(1403, 1, 1)
        while (epoch < end) {
            val jalali = PersianDate.fromEpochDay(epoch)
            assertEquals(epoch, PersianDate.toEpochDay(jalali))
            epoch += 1
        }
    }

    @Test
    fun `weekday index starts on saturday`() {
        val wednesday = LocalDate.of(2024, 3, 20).toEpochDay()
        assertEquals(4, PersianDate.weekdayIndex(wednesday))
    }

    @Test
    fun `esfand has thirty days in leap year`() {
        assertTrue(PersianDate.isLeapYear(1403))
        assertEquals(30, PersianDate.daysInMonth(1403, 12))
        assertFalse(PersianDate.isLeapYear(1402))
        assertEquals(29, PersianDate.daysInMonth(1402, 12))
    }

    @Test
    fun `persian digits are converted both ways`() {
        assertEquals("۱۴۰۳/۰۱/۰۱", PersianDate.toPersianDigits("1403/01/01"))
        assertEquals("1403/01/01", PersianDate.toEnglishDigits("۱۴۰۳/۰۱/۰۱"))
    }

    @Test
    fun `grouping inserts thousands separators in persian digits`() {
        assertEquals("۱,۲۳۴,۵۶۷", PersianDate.grouped(1234567))
    }

    @Test
    fun `format uses persian month and weekday`() {
        val epoch = LocalDate.of(2024, 3, 20).toEpochDay()
        assertEquals("چهارشنبه، ۱ فروردین ۱۴۰۳", PersianDate.format(epoch))
    }
}
