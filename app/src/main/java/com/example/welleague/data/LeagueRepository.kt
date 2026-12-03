package com.example.welleague.data

import android.content.Context
import android.util.Log
import com.example.welleague.R
import com.example.welleague.model.Badge
import com.example.welleague.model.DailyRecord
import com.example.welleague.model.LeagueStanding
import com.example.welleague.model.LeagueTier
import com.example.welleague.model.MeUser
import com.example.welleague.model.Participant
import com.example.welleague.util.DateUtils
import com.example.welleague.util.LOG_TAG

// 앱 사용자는 데모 사용자 '나' 1명뿐이며, 나머지 참가자는 비교용 합성 데이터다(서버·다중 사용자 아님).
class LeagueRepository {
    companion object {
        const val TOP_RANK_FOR_BADGE = 3

        val participants: MutableList<Participant> = mutableListOf()
        val earnedBadges: MutableList<Badge> = mutableListOf()
        private val lock = Any()

        val me: MeUser
            get() = participants.first { it.isMe } as MeUser

        fun init(context: Context) {
            if (participants.isNotEmpty()) return
            val names = context.resources.getStringArray(R.array.synthetic_names).toList()
            participants.addAll(
                DemoDataGenerator.generate(
                    today = DateUtils.todayEpochDay(),
                    meName = context.getString(R.string.me_name),
                    syntheticNames = names
                )
            )
            Log.d(LOG_TAG, "demo data created: ${participants.size} participants, me=${me.tier}")
        }

        fun membersOf(tier: LeagueTier): List<Participant> = participants.filter { it.tier == tier }

        fun standings(tier: LeagueTier, today: Long = DateUtils.todayEpochDay()): List<LeagueStanding> =
            synchronized(lock) { LeagueRanker.rank(membersOf(tier), today) }

        fun saveMyRecord(record: DailyRecord): Boolean = synchronized(lock) {
            val updated = me.recordOn(record.epochDay) != null
            me.upsert(record)
            updated
        }

        fun award(badge: Badge): Boolean {
            if (badge in earnedBadges) return false
            earnedBadges.add(badge)
            return true
        }

        fun awardRankBadges(mine: LeagueStanding): List<Badge> {
            val newBadges = mutableListOf<Badge>()
            if (mine.rank <= TOP_RANK_FOR_BADGE && award(Badge.TOP3)) newBadges.add(Badge.TOP3)
            if (mine.isPositiveDeviant && award(Badge.ROLE_MODEL)) newBadges.add(Badge.ROLE_MODEL)
            return newBadges
        }

        fun logStandings(today: Long = DateUtils.todayEpochDay()) {
            for (tier in LeagueTier.entries) {
                Log.d(LOG_TAG, "== ${tier.name} (${membersOf(tier).size} members)")
                for (s in standings(tier, today)) {
                    val mark = if (s.isPositiveDeviant) " *ROLE MODEL*" else ""
                    Log.d(
                        LOG_TAG,
                        "#${s.rank} ${s.participant} this=${s.thisWeekScore} last=${s.lastWeekScore} " +
                            "diff=${s.improvement}$mark"
                    )
                }
            }
        }
    }
}
