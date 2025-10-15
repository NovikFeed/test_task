package com.game.test.activity

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.activityViewModels
import com.game.test.R
import com.game.test.base.BaseActivity
import com.game.test.databinding.ActivityHomeBinding
import com.game.test.fragment.MenuFragment
import com.game.test.fragment.NoInternetFragment
import com.game.test.fragment.RatingFragment
import com.game.test.receiver.NetworkChangeReceiver
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants
import com.game.test.utils.changeFragment
import com.game.test.utils.changeFragmentWithoutAnimation
import kotlin.getValue

class HomeActivity : BaseActivity<ActivityHomeBinding>(){
    private lateinit var networkMonitor: NetworkChangeReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        showFullScreen()
        setMenuContent()
        SoundManager.init(this)
        networkMonitor = NetworkChangeReceiver(this)
        setupNetworkCallbacks()
    }

    private fun setMenuContent() {
        MenuFragment().changeFragmentWithoutAnimation(
            Constants.HOME_CONTAINER,
            getBaseActivity(),
            false
        )
    }

    override fun createBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    override fun onResume() {
        super.onResume()
        SoundManager.startBackgroundMusic(this)
        networkMonitor.startMonitoring()

    }

    override fun onPause() {
        super.onPause()
        SoundManager.pauseBackgroundMusic()
        networkMonitor.stopMonitoring()

    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.stopBackgroundMusic()
    }
    private fun setupNetworkCallbacks() {
        networkMonitor.onNetworkLost = {
            runOnUiThread {
                SoundManager.playClickSound(getBaseActivity())
                NoInternetFragment().changeFragment(
                    Constants.HOME_CONTAINER,
                    getBaseActivity(),
                    true
                )
            }
        }
        networkMonitor.onNetworkAvailable = {
        }
    }

}