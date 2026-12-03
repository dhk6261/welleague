package com.example.welleague.data

import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.Participant
import com.example.welleague.model.SyntheticUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LeagueRankerTest {
    private val today = 1_000L

    private fun user(id: Int, lastWeekSteps: Int, thisWeekSteps: Int): Participant {
        val records = mutableListOf<DailyRecord>()
        for (offset in 13 downTo 0) {
            val steps = if (offset < 7) thisWeekSteps else lastWeekSteps
            records.add(DailyRecord(today - offset, steps, sleepHours = 8f, waterCups = 8))
        }
        return SyntheticUser(id, "u$id", LeagueTier.STEPUP, records)
    }

    @Test
    fun ranksByThisWeekScore() {
        val result = LeagueRanker.rank(listOf(user(1, 5_000, 5_000), user(2, 5_000, 9_000)), today)
        assertEquals(listOf(2, 1), result.map { it.participant.id })
        assertEquals(listOf(1, 2), result.map { it.rank })
    }

    @Test
    fun scoreTieBrokenByIdWhenStepsEqual() {
        val result = LeagueRanker.rank(listOf(user(5, 8_000, 8_000), user(3, 8_000, 8_000)), today)
        assertEquals(listOf(3, 5), result.map { it.participant.id })
    }

    @Test
    fun positiveDeviantIsLargestImprovement() {
        val result = LeagueRanker.rank(
            listOf(user(1, 10_000, 10_000), user(2, 4_000, 7_000), user(3, 6_000, 8_000)),
            today
        )
        assertEquals(2, result.single { it.isPositiveDeviant }.participant.id)
        assertEquals(1, result.first().participant.id)
    }

    @Test
    fun improvementTieGoesToLowerLastWeekScore() {
        val result = LeagueRanker.rank(listOf(user(1, 6_000, 8_000), user(2, 4_000, 6_000)), today)
        assertEquals(2, result.single { it.isPositiveDeviant }.participant.id)
    }

    @Test
    fun noPositiveDeviantWhenNobodyImproved() {
        val result = LeagueRanker.rank(listOf(user(1, 8_000, 8_000), user(2, 9_000, 7_000)), today)
        assertTrue(result.none { it.isPositiveDeviant })
    }
}
