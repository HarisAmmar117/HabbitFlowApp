package com.example.habbitflow

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

/*
 * HydrationReminderFragment handles scheduling periodic hydration reminders.
 * Uses AlarmManager for notifications via HydrationReceiver and
 * a CountDownTimer for displaying remaining time.
 */
class HydrationReminderFragment : Fragment() {

    private lateinit var spinnerInterval: Spinner
    private lateinit var btnStartReminder: Button
    private lateinit var btnStopReminder: Button
    private lateinit var tvCountdown: TextView

    private var countDownTimer: CountDownTimer? = null
    private var currentIntervalMinutes: Int = 0
    private var isReminderActive = false

    private val intervalMap = linkedMapOf(
        "1 min" to 1,
        "30 min" to 30,
        "1 hour" to 60,
        "2 hours" to 120,
        "4 hours" to 240,
        "5 hours" to 300,
        "6 hours" to 360
    )

    private val prefs by lazy { requireContext().getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_hydration_reminder, container, false)

        spinnerInterval = view.findViewById(R.id.spinnerInterval)
        btnStartReminder = view.findViewById(R.id.btnStartReminder)
        btnStopReminder = view.findViewById(R.id.btnStopReminder)
        tvCountdown = view.findViewById(R.id.tvCountdown)

        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, intervalMap.keys.toList())
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerInterval.adapter = adapter

        restoreCountdownFromPrefs()

        btnStartReminder.setOnClickListener {
            val selected = spinnerInterval.selectedItem as? String
            currentIntervalMinutes = intervalMap[selected] ?: 0
            if (currentIntervalMinutes > 0) {
                isReminderActive = true
                scheduleReminder(currentIntervalMinutes)
                startCountdown(currentIntervalMinutes)
                (activity as? MainActivity)?.showCustomToast("Reminder set for $selected")
            } else {
                (activity as? MainActivity)?.showCustomToast("Select a valid interval")
            }
        }

        btnStopReminder.setOnClickListener {
            isReminderActive = false
            cancelReminder()
            cancelCountdown()
            prefs.edit().remove("next_hydration_time").apply()
            (activity as? MainActivity)?.showCustomToast("Reminder stopped")
        }

        return view
    }

    // --------------------------- ALARM ---------------------------
    private fun scheduleReminder(minutes: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerTime = System.currentTimeMillis() + minutes * 60 * 1000L
        prefs.edit().putLong("next_hydration_time", triggerTime).apply()

        val intent = Intent(requireContext(), HydrationReceiver::class.java).apply {
            putExtra("interval", minutes)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            HydrationReceiver.PENDING_INTENT_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } catch (e: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                settingsIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                requireContext().startActivity(settingsIntent)
                (activity as? MainActivity)?.showCustomToast("Enable exact alarms in settings")
            }
        }
    }

    private fun cancelReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            HydrationReceiver.PENDING_INTENT_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    // --------------------------- COUNTDOWN ---------------------------
    private fun startCountdown(minutes: Int) = startCountdownMillis(minutes * 60 * 1000L)

    private fun restoreCountdownFromPrefs() {
        val nextTime = prefs.getLong("next_hydration_time", 0L)
        if (nextTime > System.currentTimeMillis()) {
            startCountdownMillis(nextTime - System.currentTimeMillis())
        } else {
            tvCountdown.text = "Next reminder in --:--"
        }
    }

    private fun startCountdownMillis(millis: Long) {
        cancelCountdown()
        countDownTimer = object : CountDownTimer(millis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000
                val m = totalSeconds / 60
                val s = totalSeconds % 60
                tvCountdown.text = String.format("Next reminder in %02d:%02d", m, s)
            }

            override fun onFinish() {
                tvCountdown.text = "💧 Time to drink water!"
                if (isReminderActive) {
                    scheduleReminder(currentIntervalMinutes)
                    startCountdown(currentIntervalMinutes)
                }
            }
        }.start()
    }

    private fun cancelCountdown() {
        countDownTimer?.cancel()
        tvCountdown.text = "Next reminder in --:--"
    }
}
