package com.example.welleague.ui

import android.content.Intent
import android.os.Bundle
import com.example.welleague.databinding.ActivityIntroBinding

class IntroActivity : BaseActivity() {
    override val showUpButton: Boolean = false
    private lateinit var binding: ActivityIntroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupScreen(binding.root)

        binding.btnStart.setOnClickListener { goToMain() }
        binding.root.onSwipeLeft = { goToMain() }
    }

    private fun goToMain() {
        if (isFinishing) return
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
