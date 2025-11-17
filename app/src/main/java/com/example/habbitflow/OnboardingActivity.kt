package com.example.habbitflow

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {

    // -------------------------------
    // UI Components
    // -------------------------------
    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: Button

    // Adapter to provide onboarding screens
    private lateinit var adapter: OnboardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        // -------------------------------
        // Initialize views
        // -------------------------------
        viewPager = findViewById(R.id.viewPager)
        btnNext = findViewById(R.id.btnNext)

        // -------------------------------
        // Define layouts for each onboarding screen
        // -------------------------------
        val layouts = listOf(
            R.layout.onboarding_screen1,
            R.layout.onboarding_screen2,
            R.layout.onboarding_screen3
        )

        // -------------------------------
        // Setup ViewPager adapter
        // -------------------------------
        adapter = OnboardingAdapter(layouts)
        viewPager.adapter = adapter

        // -------------------------------
        // Update Next button text based on current page
        // -------------------------------
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                btnNext.text = if (position == adapter.itemCount - 1) {
                    // Last page: change text to "Get Started"
                    getString(R.string.get_started)
                } else {
                    // Other pages: show "Next"
                    "Next"
                }
            }
        })

        // -------------------------------
        // Next button click functionality
        // -------------------------------
        btnNext.setOnClickListener {
            if (viewPager.currentItem < adapter.itemCount - 1) {
                // Move to next onboarding screen
                viewPager.currentItem += 1
            } else {
                // Last screen: launch MainActivity and finish onboarding
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }
}
