package com.example.welleague.data

import com.example.welleague.model.LeagueStanding
import com.example.welleague.model.Participant
import com.example.welleague.util.ScoreCalculator

object LeagueRanker {
    private data class Scored(
        val participant: Participant,
        val thisWeek: Double,
        val lastWeek: Double,
        val weekSteps: Int
    ) {
        val improvement: Double get() = ScoreCalculator.round1(thisWeek - lastWeek)
    }

    fun rank(members: List<Participant>, today: Long): List<LeagueStanding> {
        val lastWeekEnd = today - ScoreCalculator.DAYS_PER_WEEK
        val scored = members.map {
            Scored(
                participant = it,
                thisWeek = ScoreCalculator.weeklyScore(it, today),
                lastWeek = ScoreCalculator.weeklyScore(it, lastWeekEnd),
                weekSteps = ScoreCalculator.weeklySteps(it, today)
            )
        }
        val deviantId = selectPositiveDeviant(scored)?.participant?.id
        return scored
            .sortedWith(
                compareByDescending<Scored> { it.thisWeek }
                    .thenByDescending { it.weekSteps }
                    .thenBy { it.participant.id }
            )
            .mapIndexed { index, s ->
                LeagueStanding(
                    participant = s.participant,
                    rank = index + 1,
                    thisWeekScore = s.thisWeek,
                    lastWeekScore = s.lastWeek,
                    improvement = s.improvement,
                    isPositiveDeviant = s.participant.id == deviantId
                )
            }
    }

    private fun selectPositiveDeviant(scored: List<Scored>): Scored? = scored
        .filter { it.improvement > 0.0 }
        .sortedWith(
            compareByDescending<Scored> { it.improvement }
                .thenBy { it.lastWeek }
                .thenBy { it.participant.id }
        )
        .firstOrNull()
}
