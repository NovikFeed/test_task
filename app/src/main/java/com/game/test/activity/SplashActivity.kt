package com.game.test.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import com.game.test.base.BaseActivity
import com.game.test.databinding.ActivitySplashBinding
import com.game.test.utils.startIntentActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    override fun createBinding(): ActivitySplashBinding {
        return ActivitySplashBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showFullScreen()
        proceedToHome()
    }

    private fun proceedToHome() {
        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)
            getBaseActivity().startIntentActivity<HomeActivity>(true)
        }
    }

}