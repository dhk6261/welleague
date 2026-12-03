package com.example.welleague.model

data class LeagueStanding(
    val participant: Participant,
    val rank: Int,
    val thisWeekScore: Double,
    val lastWeekScore: Double,
    val improvement: Double,
    val isPositiveDeviant: Boolean = false
)
