package com.example.habbitflow

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/*
 * HabitAdapter manages how each habit item is displayed in the ListView.
 * It handles user interactions like checking, editing, and deleting habits,
 * and ensures both the UI and database remain in sync.
 */
class HabitAdapter(
    private val context: Context,
    private val habits: MutableList<Habit>,
    private val dbManager: DatabaseManager,
    private val onHabitUpdated: () -> Unit // Callback to refresh progress in parent fragment/activity
) : BaseAdapter() {

    override fun getCount(): Int = habits.size
    override fun getItem(position: Int): Any = habits[position]
    override fun getItemId(position: Int): Long = habits[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_habit, parent, false)

        val cbCompleted = view.findViewById<CheckBox>(R.id.cbHabitCompleted)
        val habitName = view.findViewById<TextView>(R.id.tvHabitName)
        val editBtn = view.findViewById<ImageButton>(R.id.btnEditHabit)
        val deleteBtn = view.findViewById<ImageButton>(R.id.btnDeleteHabit)

        val habit = habits[position]

        cbCompleted.setOnCheckedChangeListener(null)
        cbCompleted.isChecked = habit.isCompleted

        // ------------------ Checkbox Toggle ------------------
        cbCompleted.setOnCheckedChangeListener { _, isChecked ->
            habit.isCompleted = isChecked
            habit.lastCompletedDate = if (isChecked) {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            } else {
                ""
            }

            // Update DB in coroutine
            CoroutineScope(Dispatchers.IO).launch {
                dbManager.updateHabit(habit)
            }

            onHabitUpdated()
            updateWidget()
        }

        habitName.text = habit.name

        // ------------------ Delete Habit ------------------
        deleteBtn.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                dbManager.deleteHabit(habit.id)
            }
            habits.removeAt(position)
            notifyDataSetChanged()
            onHabitUpdated()
            updateWidget()

            if (context is MainActivity) {
                (context as MainActivity).showCustomToast("Habit deleted")
            }
        }

        // ------------------ Edit Habit ------------------
        editBtn.setOnClickListener {
            val builder = android.app.AlertDialog.Builder(context)
            builder.setTitle("Edit Habit")

            val input = EditText(context)
            input.setText(habit.name)
            builder.setView(input)

            builder.setPositiveButton("Update") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    habit.name = newName

                    CoroutineScope(Dispatchers.IO).launch {
                        dbManager.updateHabit(habit)
                    }

                    notifyDataSetChanged()
                    onHabitUpdated()
                    updateWidget()

                    if (context is MainActivity) {
                        (context as MainActivity).showCustomToast("Habit updated")
                    }
                }
            }

            builder.setNegativeButton("Cancel", null)
            builder.show()
        }

        return view
    }

    // ---------------------- Widget Update ----------------------
    private fun updateWidget() {
        val intent = android.content.Intent(context, HabitProgressWidget::class.java)
        intent.action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context, HabitProgressWidget::class.java))
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        context.sendBroadcast(intent)
    }
}
