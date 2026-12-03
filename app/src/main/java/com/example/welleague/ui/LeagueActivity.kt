package com.example.welleague.ui

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityLeagueBinding
import com.example.welleague.databinding.ItemStandingBinding
import com.example.welleague.model.LeagueStanding
import com.example.welleague.model.LeagueTier
import com.example.welleague.util.DateUtils
import com.example.welleague.util.ScoreCalculator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LeagueActivity : BaseActivity() {
    private val binding by lazy { ActivityLeagueBinding.inflate(layoutInflater) }
    private lateinit var currentTier: LeagueTier
    private var renderJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)
        val tierName = savedInstanceState?.getString(STATE_TIER) ?: intent.getStringExtra(EXTRA_TIER)
        val tier = tierName
            ?.let { name -> LeagueTier.entries.find { it.name == name } }
            ?: LeagueRepository.me.tier
        binding.btnChangeLeague.setOnClickListener { showLeagueChooser() }
        render(tier)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_TIER, currentTier.name)
    }

    private fun render(tier: LeagueTier) {
        currentTier = tier
        binding.tvLeagueTitle.text = getString(tier.labelRes)
        binding.llStandings.removeAllViews()
        binding.progressLeague.visibility = View.VISIBLE
        renderJob?.cancel()
        renderJob = lifecycleScope.launch {
            val standings = withContext(Dispatchers.Default) { LeagueRepository.standings(tier) }
            for (standing in standings) {
                binding.llStandings.addView(createRow(standing))
            }
            binding.progressLeague.visibility = View.GONE
        }
    }

    private fun showLeagueChooser() {
        val tiers = LeagueTier.entries
        val labels = tiers.map { getString(it.labelRes) }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.league_choose_title)
            .setSingleChoiceItems(labels, tiers.indexOf(currentTier)) { dialog, which ->
                if (tiers[which] != currentTier) render(tiers[which])
                dialog.dismiss()
            }
            .show()
    }

    private fun createRow(s: LeagueStanding): View {
        val row = ItemStandingBinding.inflate(layoutInflater, binding.llStandings, false)
        row.tvRank.text = getString(R.string.league_rank_format, s.rank)
        row.tvName.text = s.participant.name
        row.tvScore.text = getString(R.string.league_score_format, s.thisWeekScore)
        val (diffText, diffColor) = when {
            s.improvement > 0 -> getString(R.string.league_diff_up, s.improvement) to R.color.wl_up
            s.improvement < 0 -> getString(R.string.league_diff_down, -s.improvement) to R.color.wl_down
            else -> getString(R.string.league_diff_same) to R.color.wl_text_secondary
        }
        row.tvDiff.text = diffText
        row.tvDiff.setTextColor(ContextCompat.getColor(this, diffColor))
        row.tvRoleModel.visibility = if (s.isPositiveDeviant) View.VISIBLE else View.GONE
        if (s.participant.isMe) {
            row.root.setBackgroundResource(R.drawable.selector_standing_card_me)
            row.tvName.setTypeface(row.tvName.typeface, Typeface.BOLD)
        }
        row.root.setOnLongClickListener {
            showDetail(s)
            true
        }
        return row.root
    }

    private fun showDetail(s: LeagueStanding) {
        val today = DateUtils.todayEpochDay()
        val thisWeek = ScoreCalculator.weeklyAverage(s.participant, today)
        val lastWeek = ScoreCalculator.weeklyAverage(s.participant, today - ScoreCalculator.DAYS_PER_WEEK)
        var message = getString(
            R.string.detail_message_format,
            thisWeek.recordedDays, thisWeek.steps, thisWeek.sleepHours, thisWeek.waterCups,
            lastWeek.recordedDays, lastWeek.steps, lastWeek.sleepHours, lastWeek.waterCups,
            s.lastWeekScore, s.thisWeekScore, s.improvement
        )
        if (s.isPositiveDeviant) message += getString(R.string.detail_role_model_suffix)
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.detail_title_format, s.participant.name, s.rank))
            .setMessage(message)
            .setPositiveButton(R.string.dialog_ok, null)
            .show()
    }

    companion object {
        const val EXTRA_TIER = "com.example.welleague.extra.TIER"
        private const val STATE_TIER = "state_tier"
    }
}
