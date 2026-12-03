package com.example.welleague.data

import com.example.welleague.model.LeagueTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoDataGeneratorTest {
    private val names = (1..DemoDataGenerator.syntheticCount()).map { "n$it" }
    private val today = 20_000L

    @Test
    fun createsThreeLeaguesOfTenWithOneMe() {
        val all = DemoDataGenerator.generate(today, "me", names)
        assertEquals(30, all.size)
        assertEquals(1, all.count { it.isMe })
        for (tier in LeagueTier.entries) {
            assertEquals(DemoDataGenerator.LEAGUE_SIZE, all.count { it.tier == tier })
        }
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test
    fun meHasFullTwoWeeksOfRecords() {
        val me = DemoDataGenerator.generate(today, "me", names).single { it.isMe }
        assertEquals(DemoDataGenerator.DEMO_DAYS, me.records.size)
        assertEquals((today - 13..today).toList(), me.records.map { it.epochDay })
    }

    @Test
    fun syntheticBaselineMatchesAssignedTier() {
        for (p in DemoDataGenerator.generate(today, "me", names)) {
            val avg = p.records.map { it.steps }.average().toInt()
            assertEquals(p.toString(), p.tier, LeagueTier.fromAverageSteps(avg))
        }
    }

    @Test
    fun sameSeedIsDeterministicAndEveryLeagueHasRoleModel() {
        val a = DemoDataGenerator.generate(today, "me", names)
        val b = DemoDataGenerator.generate(today, "me", names)
        assertEquals(a.map { it.records }, b.map { it.records })
        for (tier in LeagueTier.entries) {
            val standings = LeagueRanker.rank(a.filter { it.tier == tier }, today)
            assertTrue(tier.name, standings.count { it.isPositiveDeviant } == 1)
        }
    }
}
