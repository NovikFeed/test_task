package com.game.test.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.game.test.data.GameAttemptDBO
import com.game.test.repositories.AttemptDbRepository
import com.game.test.singletone.EncryptSharedPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameStateViewModel(private val repository: AttemptDbRepository) : ViewModel() {

    val topTenAttempts: StateFlow<List<GameAttemptDBO>> = repository.getTopTen()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveNewAttempt(completionTime: Long) {
        viewModelScope.launch {
            repository.saveNewAttempt(completionTime)
        }
    }

    fun cleanupWorstAttempts() {
        viewModelScope.launch {
            repository.cleanupWorstAttempts()
        }
    }
}
