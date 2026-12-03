package com.example.welleague.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class DateUtilsTest {
    @Test
    fun epochDayRoundTripsThroughCalendar() {
        val day = DateUtils.toEpochDay(2026, Calendar.DECEMBER, 3)
        val cal = DateUtils.toCalendar(day)
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH))
        assertEquals(3, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun consecutiveDatesDifferByOne() {
        val a = DateUtils.toEpochDay(2026, Calendar.DECEMBER, 31)
        val b = DateUtils.toEpochDay(2027, Calendar.JANUARY, 1)
        assertEquals(1L, b - a)
    }

    @Test
    fun knownEpochDay() {
        assertEquals(0L, DateUtils.toEpochDay(1970, Calendar.JANUARY, 1))
    }
}
