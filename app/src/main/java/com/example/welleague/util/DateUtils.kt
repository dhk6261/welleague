package com.example.welleague.util

import java.util.Calendar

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

    private fun toEpochDay(calendar: Calendar): Long {
        val millis = calendar.timeInMillis
        val localMillis = millis + calendar.timeZone.getOffset(millis)
        return Math.floorDiv(localMillis, MILLIS_PER_DAY)
    }
}
