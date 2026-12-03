package com.example.welleague.model

open class Participant(
    val id: Int,
    val name: String,
    val tier: LeagueTier,
    val records: MutableList<DailyRecord> = mutableListOf()
) {
    open val isMe: Boolean = false

    fun recordOn(epochDay: Long): DailyRecord? = records.find { it.epochDay == epochDay }

    fun upsert(record: DailyRecord) {
        records.removeAll { it.epochDay == record.epochDay }
        records.add(record)
    }

    override fun toString(): String = "$name#$id(${tier.name})"
}

class SyntheticUser(
    id: Int,
    name: String,
    tier: LeagueTier,
    records: MutableList<DailyRecord>
) : Participant(id, name, tier, records)

class MeUser(
    name: String,
    tier: LeagueTier,
    records: MutableList<DailyRecord>
) : Participant(ME_ID, name, tier, records) {
    override val isMe: Boolean = true

    companion object {
        const val ME_ID = 0
    }
}
