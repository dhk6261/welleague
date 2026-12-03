package com.example.welleague.ui

import android.os.Bundle
import android.widget.GridLayout
import androidx.core.content.res.ResourcesCompat
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityRewardBinding
import com.example.welleague.databinding.ItemBadgeBinding
import com.example.welleague.model.Badge

class RewardActivity : BaseActivity() {
    private val binding by lazy { ActivityRewardBinding.inflate(layoutInflater) }
    private val lockedAlpha by lazy { ResourcesCompat.getFloat(resources, R.dimen.locked_alpha) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val grid = binding.gridBadges
        grid.removeViews(1, grid.indexOfChild(binding.tvRewardFooter) - 1)
        val margin = resources.getDimensionPixelSize(R.dimen.space_s)
        for (badge in Badge.entries) {
            val cell = ItemBadgeBinding.inflate(layoutInflater, grid, false)
            val earned = badge in LeagueRepository.earnedBadges
            cell.tvBadgeEmoji.setText(badge.emojiRes)
            cell.tvBadgeTitle.setText(badge.titleRes)
            cell.tvBadgeDesc.setText(badge.descRes)
            cell.tvBadgeState.setText(if (earned) R.string.badge_earned else R.string.badge_locked)
            cell.root.alpha = if (earned) 1f else lockedAlpha
            if (earned) cell.root.setBackgroundResource(R.drawable.bg_badge_earned)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                setMargins(margin, margin, margin, margin)
            }
            grid.addView(cell.root, grid.indexOfChild(binding.tvRewardFooter), params)
        }
        binding.tvRewardFooter.text = getString(
            R.string.reward_footer_format,
            LeagueRepository.earnedBadges.size,
            Badge.entries.size
        )
    }
}
