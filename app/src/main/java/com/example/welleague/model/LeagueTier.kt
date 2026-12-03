package com.example.welleague.model

import androidx.annotation.StringRes
import com.example.welleague.R

enum class LeagueTier(val minSteps: Int, val stepTarget: Int, @param:StringRes val labelRes: Int) {
    WARMUP(0, 5_000, R.string.league_warmup),
    STEPUP(5_000, 10_000, R.string.league_stepup),
    HIGHSTEP(10_000, 12_500, R.string.league_highstep);

    companion object {
        fun fromAverageSteps(averageSteps: Int): LeagueTier = when {
            averageSteps >= HIGHSTEP.minSteps -> HIGHSTEP
            averageSteps >= STEPUP.minSteps -> STEPUP
            else -> WARMUP
        }
    }
}
