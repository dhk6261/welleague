package com.example.welleague.model

data class DailyRecord(
    val epochDay: Long,
    val steps: Int,
    val sleepHours: Float,
    val waterCups: Int,
    val note: String? = null
)
