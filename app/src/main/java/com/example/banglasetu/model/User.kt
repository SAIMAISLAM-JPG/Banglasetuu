package com.example.banglasetu.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val name: String,
    val email: String,
    val preferredLanguage: String,
    val detectionCount: Int,
    val rank: String,
    val joinedDate: String
) : Parcelable
