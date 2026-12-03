package com.example.welleague.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.example.welleague.R
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityRecordBinding
import com.example.welleague.model.DailyRecord
import com.example.welleague.util.DateUtils

class RecordActivity : BaseActivity() {
    private lateinit var binding: ActivityRecordBinding
    private var epochDay: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)

        epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, DateUtils.todayEpochDay())
        renderDate()
        if (savedInstanceState == null) prefill(LeagueRepository.me.recordOn(epochDay))

        binding.cbNote.setOnCheckedChangeListener { _, checked ->
            binding.etNote.visibility = if (checked) View.VISIBLE else View.GONE
        }
        binding.btnSave.setOnClickListener { save() }
    }

    private fun renderDate() {
        val formatted = DateUtils.format(epochDay)
        binding.tvDate.text = if (epochDay == DateUtils.todayEpochDay()) {
            getString(R.string.record_date_today_format, formatted)
        } else {
            formatted
        }
    }

    private fun prefill(record: DailyRecord?) {
        if (record == null) return
        binding.etSteps.setText(record.steps.toString())
        binding.etSleep.setText(record.sleepHours.toString())
        binding.rgWater.check(radioIdFor(record.waterCups))
        record.note?.let {
            binding.cbNote.isChecked = true
            binding.etNote.visibility = View.VISIBLE
            binding.etNote.setText(it)
        }
    }

    private fun save() {
        val steps = binding.etSteps.text.toString().toIntOrNull()
        if (steps == null) {
            binding.etSteps.error = getString(R.string.record_error_steps)
            return
        }
        val sleep = binding.etSleep.text.toString().toFloatOrNull()
        if (sleep == null || sleep !in 0f..MAX_SLEEP_HOURS) {
            binding.etSleep.error = getString(R.string.record_error_sleep)
            return
        }
        val water = WATER_CUPS[binding.rgWater.checkedRadioButtonId]
        if (water == null) {
            Toast.makeText(this, R.string.record_error_water, Toast.LENGTH_SHORT).show()
            return
        }
        val note = binding.etNote.text.toString().trim().takeIf { binding.cbNote.isChecked && it.isNotEmpty() }

        val updated = LeagueRepository.saveMyRecord(
            DailyRecord(epochDay = epochDay, steps = steps, sleepHours = sleep, waterCups = water, note = note)
        )
        setResult(
            RESULT_OK,
            Intent().putExtra(EXTRA_SAVED_DAY, epochDay).putExtra(EXTRA_UPDATED, updated)
        )
        finish()
    }

    private fun radioIdFor(cups: Int): Int = when {
        cups <= 2 -> R.id.rb_water_2
        cups <= 4 -> R.id.rb_water_4
        cups <= 6 -> R.id.rb_water_6
        else -> R.id.rb_water_8
    }

    companion object {
        const val EXTRA_EPOCH_DAY = "com.example.welleague.extra.EPOCH_DAY"
        const val EXTRA_SAVED_DAY = "com.example.welleague.extra.SAVED_DAY"
        const val EXTRA_UPDATED = "com.example.welleague.extra.UPDATED"
        private const val MAX_SLEEP_HOURS = 24f

        private val WATER_CUPS: Map<Int, Int> = mapOf(
            R.id.rb_water_2 to 2,
            R.id.rb_water_4 to 4,
            R.id.rb_water_6 to 6,
            R.id.rb_water_8 to 8
        )
    }
}
