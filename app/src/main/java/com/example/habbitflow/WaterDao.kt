package com.example.habbitflow

import androidx.room.*

@Dao
interface WaterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(water: Water)

    @Update
    suspend fun updateWater(water: Water)

    @Query("DELETE FROM Water WHERE id = :id")
    suspend fun deleteWater(id: Int)

    @Query("SELECT * FROM Water ORDER BY id DESC")
    suspend fun getAllWater(): List<Water>
}
