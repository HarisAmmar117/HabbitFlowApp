package com.example.habbitflow

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/*
 * HydrationReceiver is a BroadcastReceiver responsible for sending hydration reminder notifications.
 * It triggers automatically based on a repeating alarm and reschedules itself to notify again
 * after the selected time interval.
 */
class HydrationReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "hydration_channel"        // Unique ID for the notification channel
        const val NOTIFICATION_ID = 1001                  // ID for the hydration notification
        const val PENDING_INTENT_ID = 1001                // ID for the scheduled alarm PendingIntent
    }

    override fun onReceive(context: Context, intent: Intent) {
        try {
            // Step 1: Ensure the notification channel exists
            createNotificationChannel(context)

            // Get the next interval in minutes (passed from the scheduler)
            val nextInterval = intent.getIntExtra("interval", 0)

            // Step 2: Build the hydration reminder notification
            val notificationIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_my_logo_white) // White icon for status bar
                .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.ic_my_logo)) // Colored logo for expanded view
                .setContentTitle("💧 Hydration Reminder")
                .setContentText("Time to drink some water!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true) // Dismiss notification when clicked

            // Step 3: Show the notification
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())

            // Step 4: Reschedule the next hydration reminder if interval > 0
            if (nextInterval > 0) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val newIntent = Intent(context, HydrationReceiver::class.java).apply {
                    putExtra("interval", nextInterval)
                }

                val newPendingIntent = PendingIntent.getBroadcast(
                    context,
                    PENDING_INTENT_ID,
                    newIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // Calculate trigger time (current time + interval in minutes)
                val triggerTime = System.currentTimeMillis() + nextInterval * 60 * 1000L

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        // On Android 12+ we need permission to schedule exact alarms
                        if (alarmManager.canScheduleExactAlarms()) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                triggerTime,
                                newPendingIntent
                            )
                        } else {
                            // Prompt user to grant "Exact alarm" permission
                            val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            settingsIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            context.startActivity(settingsIntent)
                            Log.w("HydrationReceiver", "Exact alarm permission not granted. Prompting user.")
                        }
                    } else {
                        // For older Android versions, schedule directly
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            newPendingIntent
                        )
                    }
                } catch (e: SecurityException) {
                    Log.w("HydrationReceiver", "Exact alarm permission not granted: ${e.message}")
                }
            }

        } catch (e: Exception) {
            Log.e("HydrationReceiver", "Error in onReceive: ${e.message}")
        }
    }

    /*
     * Creates a notification channel if it doesn’t exist (required for Android O and above).
     * Notification channels define how notifications behave (importance, vibration, etc.)
     */
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hydration Reminder",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for hydration reminders"
                enableVibration(true)
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
