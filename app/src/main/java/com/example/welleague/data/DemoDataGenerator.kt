package com.example.welleague.data

import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.MeUser
import com.example.welleague.model.Participant
import com.example.welleague.model.SyntheticUser
import com.example.welleague.util.ScoreCalculator
import kotlin.random.Random

object DemoDataGenerator {
    const val DEMO_DAYS = 14
    const val LEAGUE_SIZE = 10
    const val DEFAULT_SEED = 2026L
    private const val SKIP_PROBABILITY = 0.07
    private const val DAILY_NOISE = 0.15

    private val baseStepRanges: Map<LeagueTier, IntRange> = mapOf(
        LeagueTier.WARMUP to 3_000..4_500,
        LeagueTier.STEPUP to 6_000..9_000,
        LeagueTier.HIGHSTEP to 11_000..14_000
    )

    fun syntheticCount(): Int = LeagueTier.entries.size * LEAGUE_SIZE - 1

    fun generate(
        today: Long,
        meName: String,
        syntheticNames: List<String>,
        seed: Long = DEFAULT_SEED
    ): List<Participant> {
        require(syntheticNames.size >= syntheticCount())
        val random = Random(seed)

        val meRecords = generateRecords(
            random, today,
            baseSteps = 7_000, baseSleep = 6.5, baseWater = 5,
            momentum = 0.06, allowSkip = false
        )
        val meTier = LeagueTier.fromAverageSteps(meRecords.map { it.steps }.average().toInt())
        val result = mutableListOf<Participant>(MeUser(meName, meTier, meRecords))

        var nextId = 1
        for (tier in LeagueTier.entries) {
            val count = if (tier == meTier) LEAGUE_SIZE - 1 else LEAGUE_SIZE
            val range = baseStepRanges.getValue(tier)
            repeat(count) {
                val records = generateRecords(
                    random, today,
                    baseSteps = random.nextInt(range.first, range.last + 1),
                    baseSleep = random.nextDouble(5.5, 8.5),
                    baseWater = random.nextInt(3, 9),
                    momentum = random.nextDouble(-0.10, 0.20)
                )
                result.add(SyntheticUser(nextId, syntheticNames[nextId - 1], tier, records))
                nextId++
            }
        }
        return result
    }

    private fun generateRecords(
        random: Random,
        today: Long,
        baseSteps: Int,
        baseSleep: Double,
        baseWater: Int,
        momentum: Double,
        allowSkip: Boolean = true
    ): MutableList<DailyRecord> {
        val records = mutableListOf<DailyRecord>()
        for (offset in DEMO_DAYS - 1 downTo 0) {
            if (allowSkip && random.nextDouble() < SKIP_PROBABILITY) continue
            val trend = if (offset < ScoreCalculator.DAYS_PER_WEEK) momentum else 0.0
            val noise = random.nextDouble(-DAILY_NOISE, DAILY_NOISE)
            val steps = (baseSteps * (1 + trend + noise)).toInt().coerceAtLeast(0)
            val sleep = (baseSleep + trend * 3 + random.nextDouble(-0.8, 0.8)).coerceIn(3.0, 11.0)
            val water = (baseWater + Math.round(trend * 10).toInt() + random.nextInt(-2, 3)).coerceAtLeast(0)
            records.add(
                DailyRecord(
                    epochDay = today - offset,
                    steps = steps,
                    sleepHours = (Math.round(sleep * 10) / 10.0).toFloat(),
                    waterCups = water
                )
            )
        }
        return records
    }
}
