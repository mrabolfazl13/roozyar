package ir.roozyaar.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * تبدیل و قالب‌بندی تاریخ شمسی/جلالی بدون وابستگی به کتابخانه خارجی.
 * مبنا: تقویم جلالی ۳۳ ساله، سازگار با بازه ۱۹۰۰ تا ۲۱۰۰ میلادی.
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int) : Comparable<JalaliDate> {
    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    val epochDay: Long get() = PersianDate.toEpochDay(this)
    val weekdayIndex: Int get() = PersianDate.weekdayIndex(epochDay)
    val weekdayName: String get() = PersianDate.weekdayNames[weekdayIndex]
    val monthName: String get() = PersianDate.monthNames[month - 1]
}

object PersianDate {
    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )
    val weekdayNames = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
    val weekdayShort = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val englishDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
    fun today(): JalaliDate = fromEpochDay(todayEpochDay())
    fun epochDayOf(year: Int, month: Int, day: Int): Long = toEpochDay(JalaliDate(year, month, day))

    fun fa(value: Number): String = toPersianDigits(value.toString())
    fun fa(value: String): String = toPersianDigits(value)

    fun toPersianDigits(input: String): String {
        val out = StringBuilder(input.length)
        for (ch in input) {
            val idx = englishDigits.indexOf(ch)
            out.append(if (idx >= 0) persianDigits[idx] else ch)
        }
        return out.toString()
    }

    fun toEnglishDigits(input: String): String {
        val out = StringBuilder(input.length)
        for (ch in input) {
            val idx = persianDigits.indexOf(ch)
            out.append(if (idx >= 0) englishDigits[idx] else ch)
        }
        return out.toString()
    }

    fun grouped(value: Long): String {
        val raw = value.toString()
        val out = StringBuilder()
        for ((i, ch) in raw.withIndex()) {
            if (i > 0 && (raw.length - i) % 3 == 0) out.append(',')
            out.append(ch)
        }
        return toPersianDigits(out.toString())
    }

    fun fromEpochDay(epochDay: Long): JalaliDate {
        val g = LocalDate.ofEpochDay(epochDay)
        return fromGregorian(g.year, g.monthValue, g.dayOfMonth)
    }

    fun toEpochDay(date: JalaliDate): Long {
        val g = toGregorian(date.year, date.month, date.day)
        return LocalDate.of(g[0], g[1], g[2]).toEpochDay()
    }

    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private fun div(a: Int, b: Int): Int = a / b
    private fun mod(a: Int, b: Int): Int = a - b * div(a, b)

    private data class JalCal(val leap: Int, val march: Int)

    private fun jalCal(jy: Int): JalCal {
        var gy = jy + 621
        var leapJ = -14
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4)
            jp = jm
        }
        var n = jy - jp
        leapJ += div(n, 33) * 8 + div(mod(n, 33) + 3, 4)
        if (mod(jump, 33) == 4 && jump - n == 4) leapJ++
        val leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33
        var leap = mod(mod(n + 1, 33) - 1, 4)
        if (leap == -1) leap = 4
        return JalCal(leap, march)
    }

    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4) +
            div(153 * mod(gm + 9, 12) + 2, 5) + gd - 34840408
        d = d - div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4) + 752
        return d
    }

    private fun d2g(jdn: Int): IntArray {
        var j = 4 * jdn + 139361631
        j = j + div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908
        val i = div(mod(j, 1461), 4) * 5 + 308
        val gd = div(mod(i, 153), 5) + 1
        val gm = mod(div(i, 153), 12) + 1
        val gy = div(j, 1461) - 100100 + div(8 - gm, 6)
        return intArrayOf(gy, gm, gd)
    }

    fun fromGregorian(gy: Int, gm: Int, gd: Int): JalaliDate {
        val jdn = g2d(gy, gm, gd)
        val g = d2g(jdn)
        var jy = g[0] - 621
        val r = jalCal(jy)
        val jdn1f = g2d(g[0], 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) return JalaliDate(jy, 1 + div(k, 31), 1 + mod(k, 31))
            k -= 186
        } else {
            jy--
            k += 179
            if (r.leap == 1) k++
        }
        return JalaliDate(jy, 7 + div(k, 30), 1 + mod(k, 30))
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): IntArray {
        val r = jalCal(jy)
        val jdn = g2d(jy + 621, 3, r.march) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1
        return d2g(jdn)
    }

    fun isLeapYear(year: Int): Boolean = jalCal(year).leap == 0

    fun daysInMonth(year: Int, month: Int): Int = when {
        month <= 6 -> 31
        month <= 11 -> 30
        isLeapYear(year) -> 30
        else -> 29
    }

    fun weekdayIndex(epochDay: Long): Int {
        val dow = LocalDate.ofEpochDay(epochDay).dayOfWeek.value // Mon=1 ... Sun=7
        return (dow + 1) % 7 // Sat=0 ... Fri=6
    }

    fun format(epochDay: Long, withWeekday: Boolean = true, withYear: Boolean = true): String {
        val d = fromEpochDay(epochDay)
        val body = toPersianDigits(d.day.toString()) + " " + d.monthName +
            if (withYear) " " + toPersianDigits(d.year.toString()) else ""
        return if (withWeekday) d.weekdayName + "، " + body else body
    }

    fun formatShort(epochDay: Long): String {
        val d = fromEpochDay(epochDay)
        return toPersianDigits(d.day.toString()) + " " + d.monthName
    }

    fun relativeDay(epochDay: Long): String {
        val today = todayEpochDay()
        return when (epochDay) {
            today -> "امروز"
            today + 1 -> "فردا"
            today - 1 -> "دیروز"
            else -> format(epochDay, withWeekday = false)
        }
    }

    fun greeting(hour: Int = java.time.LocalTime.now().hour): String = when (hour) {
        in 5..11 -> "صبح بخیر"
        in 12..15 -> "ظهر بخیر"
        in 16..19 -> "عصر بخیر"
        else -> "شب بخیر"
    }

    fun moodLine(hour: Int = java.time.LocalTime.now().hour): String = when (hour) {
        in 5..11 -> "امروز را با یک قدم کوچک و روشن شروع کن."
        in 12..15 -> "یک نفس عمیق؛ ادامه راه نزدیک است."
        in 16..19 -> "خستگی امروز را با یک کار دوست‌داشتنی کنار بگذار."
        else -> "شب، وقت جمع‌بندی آرام روز است."
    }

    fun daysBetween(fromEpochDay: Long, toEpochDay: Long): Long =
        ChronoUnit.DAYS.between(LocalDate.ofEpochDay(fromEpochDay), LocalDate.ofEpochDay(toEpochDay))

    fun twoDigits(value: Int): String =
        toPersianDigits(String.format(java.util.Locale.US, "%02d", value))

    fun clock(hour: Int, minute: Int): String =
        toPersianDigits(String.format(java.util.Locale.US, "%02d:%02d", hour, minute))

    fun clockEnglish(hour: Int, minute: Int): String =
        String.format(java.util.Locale.US, "%02d:%02d", hour, minute)

    fun formatTime(time: String?): String {
        if (time.isNullOrBlank()) return ""
        val parts = toEnglishDigits(time).split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return ""
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return clock(h, m)
    }

    fun nowMinutes(): Int {
        val now = java.time.LocalTime.now()
        return now.hour * 60 + now.minute
    }

    fun timeToMinutes(time: String?): Int? {
        if (time.isNullOrBlank()) return null
        val parts = toEnglishDigits(time).split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return h * 60 + m
    }
}
