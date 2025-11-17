package com.example.habbitflow

import androidx.room.*

@Dao
interface HabitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("DELETE FROM Habits WHERE id = :id")
    suspend fun deleteHabit(id: Int)

    @Query("SELECT * FROM Habits ORDER BY id DESC")
    suspend fun getAllHabits(): List<Habit>
}
