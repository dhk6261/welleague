package com.example.welleague.ui

import android.os.Bundle
import android.view.View
import com.example.welleague.databinding.ActivityRecordBinding

class RecordActivity : BaseActivity() {
    private lateinit var binding: ActivityRecordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root, binding.toolbar.root)

        binding.cbNote.setOnCheckedChangeListener { _, checked ->
            binding.etNote.visibility = if (checked) View.VISIBLE else View.GONE
        }
    }
}
