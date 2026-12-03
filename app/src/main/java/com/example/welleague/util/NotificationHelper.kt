package com.example.welleague.util

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import com.example.welleague.R
import com.example.welleague.ui.MainActivity
import com.example.welleague.ui.RewardActivity

object NotificationHelper {
    const val CHANNEL_LEAGUE = "league_news"
    const val CHANNEL_GOAL = "goal_achieved"
    private const val ID_LEAGUE_NEWS = 1001
    private const val ID_GOAL = 1002
    private const val REQUEST_MAIN = 0
    private const val REQUEST_REWARD = 1

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val league = NotificationChannel(
            CHANNEL_LEAGUE,
            context.getString(R.string.channel_league_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.channel_league_desc) }
        val goal = NotificationChannel(
            CHANNEL_GOAL,
            context.getString(R.string.channel_goal_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = context.getString(R.string.channel_goal_desc) }
        manager.createNotificationChannels(listOf(league, goal))
    }

    fun notifyLeagueNews(context: Context): Boolean {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val pending = PendingIntent.getActivity(
            context, REQUEST_MAIN, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_LEAGUE)
            .setSmallIcon(R.drawable.ic_stat_league)
            .setContentTitle(context.getString(R.string.notif_league_title))
            .setContentText(context.getString(R.string.notif_league_boot_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        return post(context, ID_LEAGUE_NEWS, notification)
    }

    fun notifyGoalAchieved(context: Context, steps: Int, target: Int, newBadge: Boolean): Boolean {
        val pending = TaskStackBuilder.create(context)
            .addNextIntentWithParentStack(Intent(context, RewardActivity::class.java))
            .getPendingIntent(REQUEST_REWARD, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val textRes = if (newBadge) R.string.notif_goal_text_new else R.string.notif_goal_text_again
        val notification = NotificationCompat.Builder(context, CHANNEL_GOAL)
            .setSmallIcon(R.drawable.ic_stat_league)
            .setContentTitle(context.getString(R.string.notif_goal_title))
            .setContentText(context.getString(textRes, steps, target))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        return post(context, ID_GOAL, notification)
    }

    private fun post(context: Context, id: Int, notification: Notification): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        NotificationManagerCompat.from(context).notify(id, notification)
        return true
    }
}
