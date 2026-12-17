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
 */
object PersianCalendar {
    fun fromGregorian(year: Int, month: Int, day: Int): PersianDate {
        require(month in 1..12) { "Gregorian month must be between 1 and 12" }
        require(day in 1..gregorianMonthLength(year, month)) { "Invalid Gregorian day" }

        val julianDay = gregorianToJulianDay(year, month, day)
        var days = julianDay - gregorianToJulianDay(1600, 1, 1) + 79

        var jy = 979 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461

        if (days >= 366) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }

        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + days / 31
            jd = 1 + days % 31
        } else {
            jm = 7 + (days - 186) / 30
            jd = 1 + (days - 186) % 30
        }
        return PersianDate(jy, jm, jd)
    }

    fun Int.toPersianDigits(): String = toString().map { ch ->
        if (ch in '0'..'9') ('۰'.code + (ch.code - '0'.code)).toChar() else ch
    }.joinToString("")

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
