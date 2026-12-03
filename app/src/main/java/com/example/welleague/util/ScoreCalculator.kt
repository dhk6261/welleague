package com.example.welleague.util

import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.Participant
import com.example.welleague.model.WeeklyAverage

object ScoreCalculator {
    const val STEP_WEIGHT = 40.0
    const val SLEEP_WEIGHT = 35.0
    const val WATER_WEIGHT = 25.0
    const val SLEEP_MIN_HOURS = 7.0
    const val SLEEP_MAX_HOURS = 9.0
    const val SLEEP_FALLOFF_HOURS = 3.0
    const val WATER_TARGET_CUPS = 8
    const val DAYS_PER_WEEK = 7

    fun dailyScore(record: DailyRecord, tier: LeagueTier): Double {
        val stepRatio = (record.steps.toDouble() / tier.stepTarget).coerceIn(0.0, 1.0)
        val waterRatio = (record.waterCups.toDouble() / WATER_TARGET_CUPS).coerceIn(0.0, 1.0)
        return STEP_WEIGHT * stepRatio +
            SLEEP_WEIGHT * sleepRatio(record.sleepHours.toDouble()) +
            WATER_WEIGHT * waterRatio
    }

    fun sleepRatio(hours: Double): Double = when {
        hours < SLEEP_MIN_HOURS -> 1.0 - (SLEEP_MIN_HOURS - hours) / SLEEP_FALLOFF_HOURS
        hours > SLEEP_MAX_HOURS -> 1.0 - (hours - SLEEP_MAX_HOURS) / SLEEP_FALLOFF_HOURS
        else -> 1.0
    }.coerceIn(0.0, 1.0)

    fun weeklyScore(participant: Participant, weekEndDay: Long): Double {
        var sum = 0.0
        for (day in (weekEndDay - DAYS_PER_WEEK + 1)..weekEndDay) {
            val record = participant.recordOn(day) ?: continue
            sum += dailyScore(record, participant.tier)
        }
        return round1(sum / DAYS_PER_WEEK)
    }

    fun weeklySteps(participant: Participant, weekEndDay: Long): Int =
        ((weekEndDay - DAYS_PER_WEEK + 1)..weekEndDay).sumOf { participant.recordOn(it)?.steps ?: 0 }

    fun weeklyAverage(participant: Participant, weekEndDay: Long): WeeklyAverage {
        val records = ((weekEndDay - DAYS_PER_WEEK + 1)..weekEndDay).mapNotNull { participant.recordOn(it) }
        if (records.isEmpty()) return WeeklyAverage(0, 0, 0.0, 0.0)
        return WeeklyAverage(
            recordedDays = records.size,
            steps = records.map { it.steps }.average().toInt(),
            sleepHours = round1(records.map { it.sleepHours.toDouble() }.average()),
            waterCups = round1(records.map { it.waterCups }.average())
        )
    }

    fun round1(value: Double): Double = Math.round(value * 10) / 10.0
}
