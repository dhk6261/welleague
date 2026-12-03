package com.example.welleague.ui

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityLeagueBinding
import com.example.welleague.databinding.ItemStandingBinding
import com.example.welleague.model.LeagueStanding
import com.example.welleague.model.LeagueTier

class LeagueActivity : BaseActivity() {
    private val binding by lazy { ActivityLeagueBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)
        render(LeagueRepository.me.tier)
    }

    private fun render(tier: LeagueTier) {
        binding.tvLeagueTitle.text = getString(tier.labelRes)
        binding.llStandings.removeAllViews()
        for (standing in LeagueRepository.standings(tier)) {
            binding.llStandings.addView(createRow(standing))
        }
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
            row.root.setBackgroundResource(R.drawable.bg_card_me)
            row.tvName.setTypeface(row.tvName.typeface, Typeface.BOLD)
        }
        return row.root
    }
}
