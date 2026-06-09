package com.example.banglasetu.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detection_history")
data class DetectionHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val englishWord: String,
    val bengaliWord: String,
    val timestamp: Long = System.currentTimeMillis()
)
