package com.game.test.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.game.test.base.BaseFragment
import com.game.test.databinding.FragmentWebsiteViewBinding
import com.game.test.singletone.SoundManager

class WebsiteViewFragment : BaseFragment<FragmentWebsiteViewBinding> {

    private var webUrl: String = ""
    private var pageTitle: String = ""


    constructor()
    constructor(url: String, title: String) {
        this.webUrl = url
        this.pageTitle = title
    }

    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentWebsiteViewBinding {
        return FragmentWebsiteViewBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(getBinding()!!) {
            title.text = pageTitle
            webView.settings.javaScriptEnabled = true
            webView.settings.loadWithOverviewMode = true
            webView.settings.useWideViewPort = true
            webView.loadUrl(webUrl)

            backIcon.setOnClickListener {
                SoundManager.playClickSound(getBaseActivity())
                getBaseActivity().supportFragmentManager.popBackStack()
            }
        }
    }
}