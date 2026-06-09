package com.example.banglasetu.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val userId: Int = 1, // Usually a single user profile in local DB
    val name: String,
    val email: String,
    val preferredLanguage: String = "Bengali",
    val detectionCount: Int = 0,
    val rank: String = "Beginner",
    val joinedDate: String
)
