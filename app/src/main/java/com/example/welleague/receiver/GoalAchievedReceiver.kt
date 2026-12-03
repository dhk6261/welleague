package com.example.welleague.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.model.Badge
import com.example.welleague.util.LOG_TAG
import com.example.welleague.util.NotificationHelper
import com.example.welleague.util.VibrationHelper

class GoalAchievedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_GOAL_ACHIEVED) return
        val steps = intent.getIntExtra(EXTRA_STEPS, 0)
        val target = intent.getIntExtra(EXTRA_TARGET, 0)
        val newBadge = LeagueRepository.award(Badge.STEP_GOAL)
        Log.d(LOG_TAG, "GOAL_ACHIEVED received: steps=$steps target=$target newBadge=$newBadge")

        VibrationHelper.vibrateSuccess(context)
        val notified = NotificationHelper.notifyGoalAchieved(context, steps, target, newBadge)
        if (!notified) {
            Toast.makeText(context, context.getString(R.string.toast_goal_fallback, steps, target), Toast.LENGTH_LONG)
                .show()
        }
    }

    companion object {
        const val ACTION_GOAL_ACHIEVED = "com.example.welleague.action.GOAL_ACHIEVED"
        const val EXTRA_STEPS = "com.example.welleague.extra.STEPS"
        const val EXTRA_TARGET = "com.example.welleague.extra.TARGET"

        fun send(context: Context, steps: Int, target: Int) {
            context.sendBroadcast(
                Intent(ACTION_GOAL_ACHIEVED)
                    .setPackage(context.packageName)
                    .putExtra(EXTRA_STEPS, steps)
                    .putExtra(EXTRA_TARGET, target)
            )
        }
    }
}
