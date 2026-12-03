package com.example.welleague.data

import com.example.welleague.model.Badge
import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueStanding
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.MeUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LeagueRepositoryTest {
    private lateinit var me: MeUser

    @Before
    fun setUp() {
        LeagueRepository.participants.clear()
        LeagueRepository.earnedBadges.clear()
        me = MeUser("me", LeagueTier.STEPUP, mutableListOf())
        LeagueRepository.participants.add(me)
    }

    @Test
    fun saveReportsNewThenUpdatedAndKeepsOneRecordPerDay() {
        assertFalse(LeagueRepository.saveMyRecord(DailyRecord(10, 5_000, 7f, 4)))
        assertTrue(LeagueRepository.saveMyRecord(DailyRecord(10, 9_000, 8f, 8)))
        assertEquals(1, me.records.size)
        assertEquals(9_000, me.recordOn(10)?.steps)
    }

    @Test
    fun badgeIsAwardedOnlyOnce() {
        assertTrue(LeagueRepository.award(Badge.FIRST_RECORD))
        assertFalse(LeagueRepository.award(Badge.FIRST_RECORD))
        assertEquals(listOf(Badge.FIRST_RECORD), LeagueRepository.earnedBadges)
    }

    @Test
    fun rankBadgesFollowRankAndRoleModel() {
        val fourth = LeagueStanding(me, rank = 4, thisWeekScore = 70.0, lastWeekScore = 69.0, improvement = 1.0)
        assertTrue(LeagueRepository.awardRankBadges(fourth).isEmpty())

        val third = fourth.copy(rank = 3)
        assertEquals(listOf(Badge.TOP3), LeagueRepository.awardRankBadges(third))
        assertTrue(LeagueRepository.awardRankBadges(third).isEmpty())

        val roleModel = third.copy(isPositiveDeviant = true)
        assertEquals(listOf(Badge.ROLE_MODEL), LeagueRepository.awardRankBadges(roleModel))
    }
}
