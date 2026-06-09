package com.example.banglasetu.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.banglasetu.data.local.dao.DictionaryDao
import com.example.banglasetu.data.local.dao.SignHistoryDao
import com.example.banglasetu.data.local.dao.UserProfileDao
import com.example.banglasetu.data.local.entity.DictionaryEntity
import com.example.banglasetu.data.local.entity.SignHistoryEntity
import com.example.banglasetu.data.local.entity.UserProfileEntity

@Database(
    entities = [
        DetectionHistory::class, 
        SignHistoryEntity::class, 
        UserProfileEntity::class, 
        DictionaryEntity::class
    ], 
    version = 2, 
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun detectionDao(): DetectionDao
    abstract fun signHistoryDao(): SignHistoryDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun dictionaryDao(): DictionaryDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "banglasetu_database")
                    .fallbackToDestructiveMigration() // Increment version to 2
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
