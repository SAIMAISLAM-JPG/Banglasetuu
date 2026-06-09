package com.example.banglasetu.data.local.dao

import androidx.room.*
import com.example.banglasetu.data.local.entity.DictionaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
    @Query("SELECT * FROM dictionary")
    fun getAllSigns(): Flow<List<DictionaryEntity>>

    @Query("SELECT * FROM dictionary WHERE category = :category")
    fun getSignsByCategory(category: String): Flow<List<DictionaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSigns(signs: List<DictionaryEntity>)
}
