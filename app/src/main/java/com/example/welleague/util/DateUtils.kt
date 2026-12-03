package com.example.welleague.util

import java.text.DateFormat
import java.util.Calendar
import java.util.TimeZone

object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long = toEpochDay(Calendar.getInstance())

    fun toEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
        val calendar = Calendar.getInstance().apply {
            clear()
            set(year, month, dayOfMonth)
        }
        return toEpochDay(calendar)
    }

    fun toCalendar(epochDay: Long): Calendar {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        return Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        }
    }

    fun format(epochDay: Long): String =
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(toCalendar(epochDay).time)

    private fun toEpochDay(calendar: Calendar): Long {
        val millis = calendar.timeInMillis
        val localMillis = millis + calendar.timeZone.getOffset(millis)
        return Math.floorDiv(localMillis, MILLIS_PER_DAY)
    }
}
