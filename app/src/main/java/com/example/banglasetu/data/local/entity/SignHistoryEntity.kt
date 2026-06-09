package com.example.banglasetu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sign_history")
data class SignHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val englishWord: String,
    val bengaliWord: String,
    val timestamp: Long = System.currentTimeMillis(),
    val confidence: Float = 0f
)
