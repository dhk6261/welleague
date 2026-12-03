package com.example.welleague.util

import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.SyntheticUser
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {
    private val delta = 1e-9

    @Test
    fun perfectDayScores100() {
        val r = DailyRecord(0, steps = 10_000, sleepHours = 8f, waterCups = 8)
        assertEquals(100.0, ScoreCalculator.dailyScore(r, LeagueTier.STEPUP), delta)
    }

    @Test
    fun stepRatioUsesLeagueTarget() {
        val r = DailyRecord(0, steps = 5_000, sleepHours = 0f, waterCups = 0)
        assertEquals(40.0, ScoreCalculator.dailyScore(r, LeagueTier.WARMUP), delta)
        assertEquals(20.0, ScoreCalculator.dailyScore(r, LeagueTier.STEPUP), delta)
    }

    @Test
    fun sleepRatioFallsOffOutsideRecommendedRange() {
        assertEquals(1.0, ScoreCalculator.sleepRatio(7.0), delta)
        assertEquals(1.0, ScoreCalculator.sleepRatio(9.0), delta)
        assertEquals(0.5, ScoreCalculator.sleepRatio(5.5), delta)
        assertEquals(0.5, ScoreCalculator.sleepRatio(10.5), delta)
        assertEquals(0.0, ScoreCalculator.sleepRatio(3.0), delta)
    }

    @Test
    fun missingDaysCountAsZero() {
        val p = SyntheticUser(1, "a", LeagueTier.STEPUP, mutableListOf(
            DailyRecord(100, steps = 10_000, sleepHours = 8f, waterCups = 8)
        ))
        assertEquals(14.3, ScoreCalculator.weeklyScore(p, 100), delta)
        assertEquals(0.0, ScoreCalculator.weeklyScore(p, 93), delta)
    }

    @Test
    fun weeklyAverageIgnoresMissingDays() {
        val p = SyntheticUser(1, "a", LeagueTier.STEPUP, mutableListOf(
            DailyRecord(100, steps = 8_000, sleepHours = 7f, waterCups = 6),
            DailyRecord(98, steps = 6_000, sleepHours = 8f, waterCups = 3),
            DailyRecord(90, steps = 99_999, sleepHours = 1f, waterCups = 1)
        ))
        val avg = ScoreCalculator.weeklyAverage(p, 100)
        assertEquals(2, avg.recordedDays)
        assertEquals(7_000, avg.steps)
        assertEquals(7.5, avg.sleepHours, delta)
        assertEquals(4.5, avg.waterCups, delta)
        assertEquals(0, ScoreCalculator.weeklyAverage(p, 80).recordedDays)
    }
}
