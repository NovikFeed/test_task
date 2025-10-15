package com.game.test.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.game.test.base.BaseFragment
import com.game.test.databinding.FragmentMenuBinding
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants
import com.game.test.utils.changeFragment
import com.game.test.viewModels.GameplayViewModel

class MenuFragment : BaseFragment<FragmentMenuBinding>() {
    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentMenuBinding {
        return FragmentMenuBinding.inflate(inflater, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
       setupClickListeners()
    }

    private fun setupClickListeners() {
        getBinding()?.let {
            with(it) {
                btnSetting.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    SettingFragment().changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        true
                    )
                }
                btnRating.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    RatingFragment().changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        true
                    )
                }
                btnPlay.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    GameFragment().changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        true
                    )
                }
            }
        }
    }

}