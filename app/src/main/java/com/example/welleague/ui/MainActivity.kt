package com.example.welleague.ui

import android.content.Intent
import android.os.Bundle
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityMainBinding
import com.example.welleague.util.DateUtils

class MainActivity : BaseActivity() {
    override val showUpButton: Boolean = false
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)

        binding.btnRecord.setOnClickListener { open(RecordActivity::class.java) }
        binding.btnLeague.setOnClickListener { open(LeagueActivity::class.java) }
        binding.btnReward.setOnClickListener { open(RewardActivity::class.java) }
    }

    override fun onResume() {
        super.onResume()
        renderSummary()
    }

    private fun open(target: Class<*>) = startActivity(Intent(this, target))

    private fun renderSummary() {
        val me = LeagueRepository.me
        val standings = LeagueRepository.standings(me.tier)
        val mine = standings.first { it.participant.isMe }
        binding.tvLeagueName.text = getString(me.tier.labelRes)
        binding.tvMyRank.text = getString(R.string.main_rank_format, mine.rank, standings.size)
        binding.tvMyScore.text = getString(R.string.main_score_format, mine.thisWeekScore, mine.improvement)

        val today = me.recordOn(DateUtils.todayEpochDay())
        val empty = getString(R.string.empty_value)
        binding.tvTodaySteps.text = today?.let { getString(R.string.stat_steps_value, it.steps) } ?: empty
        binding.tvTodaySleep.text = today?.let { getString(R.string.stat_sleep_value, it.sleepHours) } ?: empty
        binding.tvTodayWater.text = today?.let { getString(R.string.stat_water_value, it.waterCups) } ?: empty
    }
}
