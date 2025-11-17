package com.example.habbitflow

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private val splashTimeOut: Long = 2500 // 2.5 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash) // create this layout with your logo or bg

        Handler(Looper.getMainLooper()).postDelayed({
            // Start OnboardingActivity
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }, splashTimeOut)
    }
}
