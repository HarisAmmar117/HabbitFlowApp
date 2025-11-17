package com.example.habbitflow

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/*
 * DatabaseManager (Room version)
 * Handles all CRUD operations for Habits and Moods using Room ORM.
 * Room internally manages the SQLite database (HabitFlow.db).
 */
class DatabaseManager(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val habitDao = db.habitDao()
    private val moodDao = db.moodDao()

    // ----------------- Habit functions -----------------

    // Inserts a new habit
    suspend fun addHabit(habit: Habit) = withContext(Dispatchers.IO) {
        habitDao.insertHabit(habit)
    }

    // Retrieves all habi
    suspend fun getHabits(): List<Habit> = withContext(Dispatchers.IO) {
        habitDao.getAllHabits()
    }

    // Deletes a habit by ID
    suspend fun deleteHabit(id: Int) = withContext(Dispatchers.IO) {
        habitDao.deleteHabit(id)
    }

    // Updates a habit
    suspend fun updateHabit(habit: Habit) = withContext(Dispatchers.IO) {
        habitDao.updateHabit(habit)
    }

    // Resets all habits if a new day has started
    suspend fun resetHabitsIfNewDay() = withContext(Dispatchers.IO) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val habits = habitDao.getAllHabits()

        habits.forEach { habit ->
            if (habit.isCompleted && habit.lastCompletedDate != today) {
                habit.isCompleted = false
                habit.lastCompletedDate = ""
                habitDao.updateHabit(habit)
            }
        }
    }

    // ----------------- Mood functions -----------------

    // Inserts a new mood
    suspend fun addMood(mood: Mood) = withContext(Dispatchers.IO) {
        moodDao.insertMood(mood)
    }

    // Retrieves all moods
    suspend fun getAllMoods(): List<Mood> = withContext(Dispatchers.IO) {
        moodDao.getAllMoods()
    }

    // Deletes a mood by ID
    suspend fun deleteMood(id: Int) = withContext(Dispatchers.IO) {
        moodDao.deleteMood(id)
    }
}
