package com.game.test.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.game.test.R
import com.game.test.base.BaseFragment
import com.game.test.databinding.FragmentMenuBinding
import com.game.test.databinding.FragmentNoInternetBinding


class NoInternetFragment : BaseFragment<FragmentNoInternetBinding>() {
    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentNoInternetBinding {
        return FragmentNoInternetBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getBinding()?.play?.setOnClickListener {
            getBaseActivity().onBackPressedDispatcher.onBackPressed()
        }
    }
}