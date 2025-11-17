package com.example.habbitflow

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 101
        const val HYDRATION_CHANNEL_ID = "hydration_channel"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ------------------ Notification Permission ------------------
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }

        // ------------------ Notification Channel ------------------
        createHydrationNotificationChannel()

        // ------------------ Load Default Fragment ------------------
        loadFragment(HabitTrackerFragment())

        // ------------------ Bottom Navigation ------------------
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_habit -> HabitTrackerFragment()
                R.id.nav_mood -> MoodCheckerFragment()
                R.id.nav_reminder -> HydrationReminderFragment()
                else -> HabitTrackerFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    // ------------------ Helper: Load Fragment ------------------
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    // ------------------ Helper: Create Notification Channel ------------------
    private fun createHydrationNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                HYDRATION_CHANNEL_ID,
                "Hydration Reminder",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for hydration reminders"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    // ------------------ Custom Toast ------------------
    fun showCustomToast(message: String) {
        val inflater = layoutInflater
        val layout = inflater.inflate(R.layout.custom_toast, null)
        val text = layout.findViewById<TextView>(R.id.toast_text)
        text.text = message
        Toast(applicationContext).apply {
            duration = Toast.LENGTH_SHORT
            view = layout
        }.show()
    }
}
