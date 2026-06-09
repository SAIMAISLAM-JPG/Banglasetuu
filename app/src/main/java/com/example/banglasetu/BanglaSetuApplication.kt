package com.example.banglasetu

import android.app.Application
import com.example.banglasetu.data.AppDatabase
import com.example.banglasetu.data.DetectionRepository

class BanglaSetuApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { 
        DetectionRepository(
            database.signHistoryDao(),
            database.userProfileDao(),
            database.dictionaryDao()
        ) 
    }
}
