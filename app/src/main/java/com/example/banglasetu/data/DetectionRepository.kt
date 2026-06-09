package com.example.banglasetu.data

import com.example.banglasetu.data.local.dao.DictionaryDao
import com.example.banglasetu.data.local.dao.SignHistoryDao
import com.example.banglasetu.data.local.dao.UserProfileDao
import com.example.banglasetu.data.local.entity.DictionaryEntity
import com.example.banglasetu.data.local.entity.SignHistoryEntity
import com.example.banglasetu.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class DetectionRepository(
    private val signHistoryDao: SignHistoryDao,
    private val userProfileDao: UserProfileDao,
    private val dictionaryDao: DictionaryDao
) {
    // History
    val allHistory: Flow<List<SignHistoryEntity>> = signHistoryDao.getAllHistory()

    suspend fun insertHistory(item: SignHistoryEntity) {
        signHistoryDao.insertHistory(item)
    }

    suspend fun clearHistory() {
        signHistoryDao.clearAllHistory()
    }

    // Profile
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()

    suspend fun updateProfile(profile: UserProfileEntity) {
        userProfileDao.updateProfile(profile)
    }

    // Dictionary
    val allDictionarySigns: Flow<List<DictionaryEntity>> = dictionaryDao.getAllSigns()

    suspend fun insertDictionaryItems(items: List<DictionaryEntity>) {
        dictionaryDao.insertSigns(items)
    }
}
