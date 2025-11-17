package com.example.habbitflow

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import android.content.Intent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.view.animation.DecelerateInterpolator
import kotlinx.coroutines.*

class HabitTrackerFragment : Fragment() {

    private lateinit var etNewHabit: EditText
    private lateinit var btnAddHabit: Button
    private lateinit var btnDeleteAll: Button
    private lateinit var lvHabits: ListView
    private lateinit var tvProgress: TextView
    private lateinit var pbHabits: ProgressBar

    private lateinit var dbManager: DatabaseManager
    private var habitList: MutableList<Habit> = mutableListOf()
    private lateinit var adapter: HabitAdapter

    private val fragmentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habit_tracker, container, false)

        etNewHabit = view.findViewById(R.id.etNewHabit)
        btnAddHabit = view.findViewById(R.id.btnAddHabit)
        btnDeleteAll = view.findViewById(R.id.btnDeleteAll)
        lvHabits = view.findViewById(R.id.lvHabits)
        tvProgress = view.findViewById(R.id.tvProgress)
        pbHabits = view.findViewById(R.id.pbHabits)

        dbManager = DatabaseManager(requireContext())

        // Reset habits and load list safely in a coroutine
        fragmentScope.launch {
            dbManager.resetHabitsIfNewDay()
            loadHabits()
        }

        btnAddHabit.setOnClickListener {
            val habitName = etNewHabit.text.toString().trim()
            if (habitName.isNotEmpty()) {
                fragmentScope.launch {
                    val habit = Habit(name = habitName, isCompleted = false)
                    dbManager.addHabit(habit)
                    etNewHabit.text.clear()
                    loadHabits()
                    updateWidget()
                }
            } else {
                (activity as? MainActivity)?.showCustomToast("Enter a habit")
            }
        }

        btnDeleteAll.setOnClickListener {
            fragmentScope.launch {
                habitList.forEach { dbManager.deleteHabit(it.id) }
                loadHabits()
                (activity as? MainActivity)?.showCustomToast("All habits deleted")
                updateWidget()
            }
        }

        return view
    }

    private suspend fun loadHabits() {
        habitList = withContext(Dispatchers.IO) { dbManager.getHabits().toMutableList() }
        adapter = HabitAdapter(requireContext(), habitList, dbManager) { updateProgress() }
        lvHabits.adapter = adapter
        updateProgress()
    }

    private fun updateProgress() {
        val total = habitList.size
        val completed = habitList.count { it.isCompleted }
        val progress = if (total == 0) 0 else (completed * 100) / total

        ObjectAnimator.ofInt(pbHabits, "progress", pbHabits.progress, progress).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            start()
        }

        tvProgress.text = "$progress%"
    }

    private fun updateWidget() {
        val intent = Intent(requireContext(), HabitProgressWidget::class.java)
        intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = AppWidgetManager.getInstance(requireContext())
            .getAppWidgetIds(ComponentName(requireContext(), HabitProgressWidget::class.java))
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        requireContext().sendBroadcast(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        fragmentScope.cancel() // Cancel coroutines when fragment is destroyed
    }
}
