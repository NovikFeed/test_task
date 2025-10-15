package com.game.test.viewModels

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.game.test.singletone.EncryptSharedPreferences
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants

class SettingViewModel(application: Application): AndroidViewModel(application) {
    private val _isMusicEnabled = MutableLiveData<Boolean>()
    val isMusicEnabled: LiveData<Boolean> = _isMusicEnabled

    private val _areSoundsEnabled = MutableLiveData<Boolean>()
    val areSoundsEnabled: LiveData<Boolean> = _areSoundsEnabled

    init {
        _isMusicEnabled.value = SoundManager.isMusicEnabled()
        _areSoundsEnabled.value = SoundManager.areSoundsEnabled()
    }

    fun toggleMusic() {
        val newState = !(_isMusicEnabled.value ?: true)
        SoundManager.setMusicEnabled(newState, getApplication())
        EncryptSharedPreferences.putBoolean(getApplication(), "music", newState)
        _isMusicEnabled.value = newState
    }

    fun toggleSounds() {
        val newState = !(_areSoundsEnabled.value ?: true)
        SoundManager.setSoundsEnabled(newState)
        EncryptSharedPreferences.putBoolean(getApplication(), "sounds", newState)
        _areSoundsEnabled.value = newState
    }
}