package com.example.banglasetu.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DetectionDao {
    @Query("SELECT * FROM detection_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<DetectionHistory>>

    @Insert
    suspend fun insert(item: DetectionHistory)

    @Query("DELETE FROM detection_history")
    suspend fun deleteAll()
}
