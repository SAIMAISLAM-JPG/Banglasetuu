package com.example.banglasetu.data.local.dao

import androidx.room.*
import com.example.banglasetu.data.local.entity.SignHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SignHistoryDao {
    @Query("SELECT * FROM sign_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<SignHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: SignHistoryEntity)

    @Delete
    suspend fun deleteHistory(history: SignHistoryEntity)

    @Query("DELETE FROM sign_history")
    suspend fun clearAllHistory()
}
