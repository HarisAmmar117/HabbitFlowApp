package com.example.habbitflow

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HabitProgressWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                ComponentName(context, HabitProgressWidget::class.java)
            )
            onUpdate(context, appWidgetManager, ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val dbManager = DatabaseManager(context.applicationContext)

        // Use coroutine to safely call suspend functions
        CoroutineScope(Dispatchers.IO).launch {
            dbManager.resetHabitsIfNewDay()
            val habits = dbManager.getHabits()
            val total = habits.size
            val completed = habits.count { it.isCompleted }
            val progress = if (total == 0) 0 else (completed * 100) / total

            // Update widget on the main thread
            withContext(Dispatchers.Main) {
                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
                    views.setTextViewText(R.id.tvWidgetProgress, "$progress%")
                    views.setProgressBar(R.id.pbWidgetProgress, 100, progress, false)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            }
        }
    }
}
