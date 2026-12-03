package com.example.welleague

import android.app.Application
import com.example.welleague.data.LeagueRepository

class WellLeagueApp : Application() {
    override fun onCreate() {
        super.onCreate()
        LeagueRepository.init(this)
        LeagueRepository.logStandings()
    }
}
