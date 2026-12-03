package com.example.welleague.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.welleague.util.LOG_TAG
import com.example.welleague.util.NotificationHelper

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val posted = NotificationHelper.notifyLeagueNews(context)
        Log.d(LOG_TAG, "BOOT_COMPLETED received: league news posted=$posted")
    }
}
