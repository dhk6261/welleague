package com.example.welleague.model

import androidx.annotation.StringRes
import com.example.welleague.R

enum class Badge(
    @param:StringRes val emojiRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int
) {
    FIRST_RECORD(R.string.badge_first_record_emoji, R.string.badge_first_record_title, R.string.badge_first_record_desc),
    STEP_GOAL(R.string.badge_step_goal_emoji, R.string.badge_step_goal_title, R.string.badge_step_goal_desc),
    TOP3(R.string.badge_top3_emoji, R.string.badge_top3_title, R.string.badge_top3_desc),
    ROLE_MODEL(R.string.badge_role_model_emoji, R.string.badge_role_model_title, R.string.badge_role_model_desc)
}
