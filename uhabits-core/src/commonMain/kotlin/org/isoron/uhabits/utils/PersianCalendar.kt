/*
 * Copyright (C) 2026 Royesh contributors
 *
 * This file is part of Royesh, a derivative work of Loop Habit Tracker.
 * Royesh is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License version 3 or later.
 */
package org.isoron.uhabits.utils

data class PersianDate(val year: Int, val month: Int, val day: Int)

/**
 * Display-only Jalali conversion. Habit records continue to use Gregorian
 * LocalDate values internally, so this formatter never changes stored dates.
 * The conversion follows the break-year method used by the jalaali-js algorithm.
 */
object PersianCalendar {
    /** When true, month, quarter and year boundaries and labels follow the Jalali calendar. */
    var enabled = false

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    fun fromGregorian(year: Int, month: Int, day: Int): PersianDate {
        require(year in 1600..3799) { "Gregorian year is outside the supported Jalali range" }
        require(month in 1..12) { "Gregorian month must be between 1 and 12" }
        require(day in 1..gregorianMonthLength(year, month)) { "Invalid Gregorian day" }

        var jalaliYear = year - 621
        val (leap, march) = jalaliYearInfo(jalaliYear)
        var offset = gregorianToJulianDay(year, month, day) -
            gregorianToJulianDay(year, 3, march)

        if (offset >= 0) {
            if (offset <= 185) {
                val jalaliMonth = 1 + offset / 31
                val jalaliDay = 1 + offset % 31
                return PersianDate(jalaliYear, jalaliMonth, jalaliDay)
            }
            offset -= 186
        } else {
            jalaliYear -= 1
            offset += 179
            if (leap == 1) offset += 1
        }

        val jalaliMonth = 7 + offset / 30
        val jalaliDay = 1 + offset % 30
        return PersianDate(jalaliYear, jalaliMonth, jalaliDay)
    }

    fun Int.toPersianDigits(): String = toString().map { ch ->
        if (ch in '0'..'9') ('۰'.code + (ch.code - '0'.code)).toChar() else ch
    }.joinToString("")

    private fun jalaliYearInfo(jalaliYear: Int): Pair<Int, Int> {
        val gregorianYear = jalaliYear + 621
        var leapJ = -14
        var previousBreak = breaks[0]
        var jump = 0

        for (index in 1 until breaks.size) {
            val currentBreak = breaks[index]
            jump = currentBreak - previousBreak
            if (jalaliYear < currentBreak) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            previousBreak = currentBreak
        }

        val yearOffset = jalaliYear - previousBreak
        leapJ += (yearOffset / 33) * 8 + ((yearOffset % 33) + 3) / 4
        if (jump % 33 == 4 && jump - yearOffset == 4) leapJ += 1

        val leapG = gregorianYear / 4 -
            (((gregorianYear / 100) + 1) * 3) / 4 - 150
        val marchDay = 20 + leapJ - leapG

        var leap = (((yearOffset + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return leap to marchDay
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    private fun gregorianMonthLength(year: Int, month: Int): Int = when (month) {
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> 31
    }

    private fun isGregorianLeapYear(year: Int): Boolean =
        year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
}
