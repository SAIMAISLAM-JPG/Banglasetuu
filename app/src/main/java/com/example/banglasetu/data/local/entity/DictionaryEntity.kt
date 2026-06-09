package com.example.banglasetu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dictionary")
data class DictionaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val signName: String,
    val meaningBengali: String,
    val meaningEnglish: String,
    val category: String, // e.g., Alphabets, Numbers, Greetings
    val imageUrl: String? = null
)
