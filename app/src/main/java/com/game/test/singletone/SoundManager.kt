package com.game.test.singletone

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.game.test.R

object SoundManager {

    private const val VIBRATION_DURATION_MS = 50L

    private var backgroundMusicPlayer: MediaPlayer? = null
    private var isMusicEnabled = true
    private var areSoundsEnabled = true


    fun init(context: Context) {
        isMusicEnabled = EncryptSharedPreferences.getBoolean(context, "music")
        areSoundsEnabled = EncryptSharedPreferences.getBoolean(context,"sounds")
    }


    fun startBackgroundMusic(context: Context) {
        if (!isMusicEnabled || backgroundMusicPlayer?.isPlaying == true) {
            return
        }
        if (backgroundMusicPlayer == null) {
            backgroundMusicPlayer = MediaPlayer.create(context.applicationContext, R.raw.music)
            backgroundMusicPlayer?.isLooping = true
        }
        backgroundMusicPlayer?.start()
    }

    fun pauseBackgroundMusic() {
        if (backgroundMusicPlayer?.isPlaying == true) {
            backgroundMusicPlayer?.pause()
        }
    }

    fun stopBackgroundMusic() {
        backgroundMusicPlayer?.stop()
        backgroundMusicPlayer?.release()
        backgroundMusicPlayer = null
    }


    fun playClickSound(context: Context) {
        if (!areSoundsEnabled) {
            return
        }

        val clickPlayer = MediaPlayer.create(context.applicationContext, R.raw.click)
        clickPlayer?.setOnCompletionListener { it.release() }
        clickPlayer?.start()

        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (it.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(
                        VibrationEffect.createOneShot(
                            VIBRATION_DURATION_MS,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(VIBRATION_DURATION_MS)
                }
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean, context: Context ) {
        isMusicEnabled = enabled
        if (!enabled) {
            pauseBackgroundMusic()
        }
        else{
            startBackgroundMusic(context)
        }
    }

    fun setSoundsEnabled(enabled: Boolean) {
        areSoundsEnabled = enabled
    }
    fun isMusicEnabled() : Boolean {
        return isMusicEnabled
    }
    fun areSoundsEnabled() : Boolean{
        return areSoundsEnabled
    }
}