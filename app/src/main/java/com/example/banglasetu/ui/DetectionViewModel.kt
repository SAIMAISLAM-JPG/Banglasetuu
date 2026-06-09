package com.example.banglasetu.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.banglasetu.data.DetectionRepository
import com.example.banglasetu.data.local.entity.DictionaryEntity
import com.example.banglasetu.data.local.entity.SignHistoryEntity
import com.example.banglasetu.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetectionViewModel(private val repository: DetectionRepository) : ViewModel() {

    // History
    val allHistory: StateFlow<List<SignHistoryEntity>> = repository.allHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addDetection(english: String, bengali: String, confidence: Float = 0.95f) {
        viewModelScope.launch {
            repository.insertHistory(
                SignHistoryEntity(
                    englishWord = english,
                    bengaliWord = bengali,
                    confidence = confidence
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // Profile
    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun updateProfile(name: String, email: String, lang: String = "Bengali") {
        viewModelScope.launch {
            repository.updateProfile(
                UserProfileEntity(
                    name = name,
                    email = email,
                    preferredLanguage = lang,
                    joinedDate = "May 2024"
                )
            )
        }
    }

    // Dictionary
    val dictionary: StateFlow<List<DictionaryEntity>> = repository.allDictionarySigns.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}

class DetectionViewModelFactory(private val repository: DetectionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetectionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
