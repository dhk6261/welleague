package com.example.welleague.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import com.example.welleague.R
import com.example.welleague.data.DemoDataGenerator
import com.example.welleague.data.LeagueRepository
import com.example.welleague.databinding.ActivityRecordBinding
import com.example.welleague.model.DailyRecord
import com.example.welleague.receiver.GoalAchievedReceiver
import com.example.welleague.util.DateUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class RecordActivity : BaseActivity() {
    private data class FormState(
        val steps: String = "",
        val sleep: String = "",
        val waterId: Int = View.NO_ID,
        val noteChecked: Boolean = false,
        val note: String = ""
    )

    private lateinit var binding: ActivityRecordBinding
    private var epochDay: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)

        epochDay = savedInstanceState?.takeIf { it.containsKey(STATE_EPOCH_DAY) }?.getLong(STATE_EPOCH_DAY)
            ?: intent.getLongExtra(EXTRA_EPOCH_DAY, DateUtils.todayEpochDay())
        renderDate()
        if (savedInstanceState == null) applyState(stateOf(LeagueRepository.me.recordOn(epochDay)))

        binding.cbNote.setOnCheckedChangeListener { _, checked ->
            binding.etNote.visibility = if (checked) View.VISIBLE else View.GONE
        }
        binding.btnPickDate.setOnClickListener { showDatePicker() }
        binding.btnSave.setOnClickListener { save() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (hasUnsavedChanges()) confirmLeave() else finish()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_EPOCH_DAY, epochDay)
    }

    private fun renderDate() {
        val formatted = DateUtils.format(epochDay)
        binding.tvDate.text = if (epochDay == DateUtils.todayEpochDay()) {
            getString(R.string.record_date_today_format, formatted)
        } else {
            formatted
        }
    }

    private fun showDatePicker() {
        val selected = DateUtils.toCalendar(epochDay)
        val today = DateUtils.todayEpochDay()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth -> changeDate(DateUtils.toEpochDay(year, month, dayOfMonth)) },
            selected.get(Calendar.YEAR),
            selected.get(Calendar.MONTH),
            selected.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = DateUtils.toCalendar(today - DemoDataGenerator.DEMO_DAYS + 1).timeInMillis
            datePicker.maxDate = DateUtils.toCalendar(today).timeInMillis
        }.show()
    }

    private fun changeDate(newDay: Long) {
        if (newDay == epochDay) return
        epochDay = newDay
        renderDate()
        LeagueRepository.me.recordOn(newDay)?.let { applyState(stateOf(it)) }
    }

    private fun stateOf(record: DailyRecord?): FormState {
        if (record == null) return FormState()
        return FormState(
            steps = record.steps.toString(),
            sleep = record.sleepHours.toString(),
            waterId = radioIdFor(record.waterCups),
            noteChecked = record.note != null,
            note = record.note.orEmpty()
        )
    }

    private fun currentState(): FormState = FormState(
        steps = binding.etSteps.text.toString(),
        sleep = binding.etSleep.text.toString(),
        waterId = binding.rgWater.checkedRadioButtonId,
        noteChecked = binding.cbNote.isChecked,
        note = if (binding.cbNote.isChecked) binding.etNote.text.toString() else ""
    )

    private fun applyState(state: FormState) {
        binding.etSteps.setText(state.steps)
        binding.etSleep.setText(state.sleep)
        if (state.waterId == View.NO_ID) binding.rgWater.clearCheck() else binding.rgWater.check(state.waterId)
        binding.cbNote.isChecked = state.noteChecked
        binding.etNote.visibility = if (state.noteChecked) View.VISIBLE else View.GONE
        binding.etNote.setText(state.note)
    }

    private fun hasUnsavedChanges(): Boolean =
        currentState() != stateOf(LeagueRepository.me.recordOn(epochDay))

    private fun confirmLeave() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.record_leave_title)
            .setMessage(R.string.record_leave_message)
            .setPositiveButton(R.string.record_leave_confirm) { _, _ -> finish() }
            .setNegativeButton(R.string.record_leave_cancel, null)
            .show()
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
        val target = LeagueRepository.me.tier.stepTarget
        if (steps >= target) GoalAchievedReceiver.send(this, steps = steps, target = target)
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
        private const val STATE_EPOCH_DAY = "state_epoch_day"

        private val WATER_CUPS: Map<Int, Int> = mapOf(
            R.id.rb_water_2 to 2,
            R.id.rb_water_4 to 4,
            R.id.rb_water_6 to 6,
            R.id.rb_water_8 to 8
        )
    }
}
