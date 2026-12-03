package com.example.welleague.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.welleague.util.LOG_TAG

class PowerConnectedReceiver(private val onConnected: () -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_POWER_CONNECTED) return
        Log.d(LOG_TAG, "ACTION_POWER_CONNECTED received")
        onConnected()
    }
}
