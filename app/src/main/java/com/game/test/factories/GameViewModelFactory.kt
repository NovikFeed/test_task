package com.game.test.factories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.game.test.repositories.AttemptDbRepository
import com.game.test.viewModels.GameStateViewModel

class GameViewModelFactory(private val repository: AttemptDbRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameStateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameStateViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}