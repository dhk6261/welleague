package com.example.welleague.ui

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityMainBinding
import com.example.welleague.model.Badge
import com.example.welleague.model.MeUser
import com.example.welleague.util.DateUtils
import com.example.welleague.util.LOG_TAG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : BaseActivity() {
    override val showUpButton: Boolean = false
    private lateinit var binding: ActivityMainBinding
    private var rankingJob: Job? = null
    private var lastBackPressedAt = 0L

    private val recordLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result -> onRecordResult(result) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)

        binding.btnRecord.setOnClickListener { openRecord() }
        binding.btnLeague.setOnClickListener {
            startActivity(
                Intent(this, LeagueActivity::class.java)
                    .putExtra(LeagueActivity.EXTRA_TIER, LeagueRepository.me.tier.name)
            )
        }
        binding.btnReward.setOnClickListener { startActivity(Intent(this, RewardActivity::class.java)) }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val now = SystemClock.elapsedRealtime()
                if (now - lastBackPressedAt <= BACK_EXIT_WINDOW_MS) {
                    finish()
                } else {
                    lastBackPressedAt = now
                    Toast.makeText(this@MainActivity, R.string.main_back_to_exit, Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        refreshSummary()
    }

    private fun openRecord(epochDay: Long = DateUtils.todayEpochDay()) {
        recordLauncher.launch(
            Intent(this, RecordActivity::class.java).putExtra(RecordActivity.EXTRA_EPOCH_DAY, epochDay)
        )
    }

    private fun onRecordResult(result: ActivityResult) {
        if (result.resultCode != RESULT_OK) return
        val data = result.data ?: return
        val day = data.getLongExtra(RecordActivity.EXTRA_SAVED_DAY, NO_DAY)
        if (day == NO_DAY) return
        val updated = data.getBooleanExtra(RecordActivity.EXTRA_UPDATED, false)
        val messageRes = if (updated) R.string.toast_record_updated else R.string.toast_record_saved
        Toast.makeText(this, getString(messageRes, DateUtils.format(day)), Toast.LENGTH_SHORT).show()
        if (LeagueRepository.award(Badge.FIRST_RECORD)) showNewBadges(listOf(Badge.FIRST_RECORD))
    }

    private fun refreshSummary() {
        val me = LeagueRepository.me
        binding.tvLeagueName.text = getString(me.tier.labelRes)
        renderToday(me)

        binding.groupRank.visibility = View.INVISIBLE
        binding.progressRank.visibility = View.VISIBLE
        rankingJob?.cancel()
        rankingJob = lifecycleScope.launch {
            val standings = withContext(Dispatchers.Default) {
                Log.d(LOG_TAG, "ranking on ${Thread.currentThread().name}")
                LeagueRepository.standings(me.tier)
            }
            val mine = standings.first { it.participant.isMe }
            binding.tvMyRank.text = getString(R.string.main_rank_format, mine.rank, standings.size)
            binding.tvMyScore.text = getString(R.string.main_score_format, mine.thisWeekScore, mine.improvement)
            binding.progressRank.visibility = View.GONE
            binding.groupRank.visibility = View.VISIBLE
            showNewBadges(LeagueRepository.awardRankBadges(mine))
        }
    }

    private fun renderToday(me: MeUser) {
        val today = me.recordOn(DateUtils.todayEpochDay())
        val empty = getString(R.string.empty_value)
        binding.tvTodaySteps.text = today?.let { getString(R.string.stat_steps_value, it.steps) } ?: empty
        binding.tvTodaySleep.text = today?.let { getString(R.string.stat_sleep_value, it.sleepHours) } ?: empty
        binding.tvTodayWater.text = today?.let { getString(R.string.stat_water_value, it.waterCups) } ?: empty
    }

    private fun showNewBadges(badges: List<Badge>) {
        if (badges.isEmpty()) return
        val names = badges.joinToString(getString(R.string.badge_separator)) { getString(it.titleRes) }
        Toast.makeText(this, getString(R.string.toast_new_badges, names), Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val NO_DAY = -1L
        private const val BACK_EXIT_WINDOW_MS = 2_000L
    }
}
