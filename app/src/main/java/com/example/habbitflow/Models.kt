package com.example.habbitflow

import androidx.room.Entity
import androidx.room.PrimaryKey

// 🧩 Habit Entity
@Entity(tableName = "Habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var name: String,
    var isCompleted: Boolean,
    var lastCompletedDate: String = ""
)

// 😊 Mood Entity
@Entity(tableName = "Mood")
data class Mood(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val moodText: String,
    val date: String
)

// 💧 Water Entity
@Entity(tableName = "Water")
data class Water(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val count: Int,
    val date: String
)
