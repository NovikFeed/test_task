package com.game.test.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.game.test.R
import com.game.test.base.BaseFragment
import com.game.test.databinding.FragmentSettingBinding
import com.game.test.receiver.NetworkChangeReceiver
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants
import com.game.test.utils.changeFragment
import com.game.test.viewModels.SettingViewModel

class SettingFragment : BaseFragment<FragmentSettingBinding>() {
    private val viewModel: SettingViewModel by activityViewModels()
    private lateinit var networkMonitor: NetworkChangeReceiver

    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentSettingBinding {
        return FragmentSettingBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        networkMonitor = NetworkChangeReceiver(requireContext())
        setupNetworkMonitoring()
        setupClickListeners()
        observeViewModel()
        updateButtonsState(networkMonitor.isNetworkAvailable())
    }

    private fun setupNetworkMonitoring() {
        networkMonitor.onNetworkAvailable = {
            activity?.runOnUiThread {
                updateButtonsState(true)
            }
        }

        networkMonitor.onNetworkLost = {
            activity?.runOnUiThread {
                updateButtonsState(false)
            }
        }

        networkMonitor.startMonitoring()
    }

    private fun updateButtonsState(isNetworkAvailable: Boolean) {
        getBinding()?.let {
            it.btnPrivacy.isEnabled = isNetworkAvailable
            it.btnTerms.isEnabled = isNetworkAvailable

            val alpha = if (isNetworkAvailable) 1.0f else 0.5f
            it.btnPrivacy.alpha = alpha
            it.btnTerms.alpha = alpha
        }
    }

    private fun setupClickListeners() {
        getBinding()?.let {
            with(it) {
                btnPrivacy.setOnClickListener {
                    if (networkMonitor.isNetworkAvailable()) {
                        openWebView("https://github.com/404", "Privacy Policy")
                    }
                }

                btnTerms.setOnClickListener {
                    if (networkMonitor.isNetworkAvailable()) {
                        openWebView("https://github.com/404", "Terms of use")
                    }
                }

                switchMusic.setOnClickListener {
                    SoundManager.playClickSound(requireContext())
                    viewModel.toggleMusic()
                }

                switchSound.setOnClickListener {
                    SoundManager.playClickSound(requireContext())
                    viewModel.toggleSounds()
                }

                btnBack.setOnClickListener {
                    SoundManager.playClickSound(requireContext())
                    getBaseActivity().supportFragmentManager.popBackStack()
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isMusicEnabled.observe(viewLifecycleOwner) { isEnabled ->
            val drawableRes = if (isEnabled) R.drawable.switch_on else R.drawable.switch_off
            getBinding()?.switchMusic?.setImageResource(drawableRes)
        }

        viewModel.areSoundsEnabled.observe(viewLifecycleOwner) { isEnabled ->
            val drawableRes = if (isEnabled) R.drawable.switch_on else R.drawable.switch_off
            getBinding()?.switchSound?.setImageResource(drawableRes)
        }
    }

    private fun openWebView(url: String, title: String) {
        SoundManager.playClickSound(requireContext())
        WebsiteViewFragment(url, title)
            .changeFragment(Constants.HOME_CONTAINER, getBaseActivity(), true)
    }

    override fun onResume() {
        super.onResume()
        if (!networkMonitor.isMonitoring()) {
            networkMonitor.startMonitoring()
        }
        updateButtonsState(networkMonitor.isNetworkAvailable())
    }

    override fun onPause() {
        super.onPause()
        networkMonitor.stopMonitoring()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        networkMonitor.stopMonitoring()
    }
}