package com.example.habbitflow

import androidx.room.*

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMood(mood: Mood)

    @Delete
    suspend fun deleteMood(mood: Mood)

    @Query("DELETE FROM Mood WHERE id = :id")
    suspend fun deleteMood(id: Int)

    @Query("SELECT * FROM Mood ORDER BY id DESC")
    suspend fun getAllMoods(): List<Mood>
}
