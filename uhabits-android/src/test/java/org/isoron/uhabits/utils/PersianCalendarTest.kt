package org.isoron.uhabits.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianCalendarTest {
    @Test
    fun convertsNowruz2025() {
        assertEquals(PersianDate(1404, 1, 1), PersianCalendar.fromGregorian(2025, 3, 21))
    }

    @Test
    fun convertsNowruz2024() {
        assertEquals(PersianDate(1403, 1, 1), PersianCalendar.fromGregorian(2024, 3, 20))
    }

    @Test
    fun convertsDecember2026() {
        assertEquals(PersianDate(1405, 9, 26), PersianCalendar.fromGregorian(2026, 12, 17))
    }

    @Test
    fun convertsDigitsToPersian() {
        assertEquals("۱۴۰۵", PersianCalendar.run { 1405.toPersianDigits() })
    }
}
