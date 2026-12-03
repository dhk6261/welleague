package com.example.welleague

import android.app.Application
import com.example.welleague.data.LeagueRepository
import com.example.welleague.util.NotificationHelper

class WellLeagueApp : Application() {
    override fun onCreate() {
        super.onCreate()
        LeagueRepository.init(this)
        NotificationHelper.createChannels(this)
        LeagueRepository.logStandings()
    }
}
