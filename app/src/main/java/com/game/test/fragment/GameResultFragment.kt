package com.game.test.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.game.test.R
import com.game.test.base.BaseFragment
import com.game.test.databinding.FragmentGameResultBinding
import com.game.test.factories.GameplayViewModelFactory
import com.game.test.repositories.GameDataRepository
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants
import com.game.test.utils.changeFragment
import com.game.test.viewModels.GameResult
import com.game.test.viewModels.GameStateViewModel
import com.game.test.viewModels.GameplayViewModel

class GameResultFragment : BaseFragment<FragmentGameResultBinding>() {

    private val gameplayViewModel: GameplayViewModel by viewModels {
        val repository = GameDataRepository(requireContext().applicationContext)
        GameplayViewModelFactory(repository, getBaseActivity())
    }

    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentGameResultBinding {
        return FragmentGameResultBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val result = arguments?.getSerializable("gameResult") as? GameResult
        val elapsedTime = arguments?.getLong("elapsedTime", 0L) ?: 0L

        setupUI(result, elapsedTime)
        setupClickListeners()
    }

    private fun setupUI(result: GameResult?, elapsedTime: Long) {
        val binding = getBinding() ?: return

        when (result) {
            GameResult.WIN -> {
                binding.resultTitle.setImageResource(R.drawable.win_title)
                binding.itemChicken.setImageResource(R.drawable.chicken)
                binding.textView.text = "Your Time: ${formatTime(elapsedTime)}"
                binding.btnNext.setImageResource(R.drawable.btn_next)
                binding.btnNext.isEnabled = true
            }
            GameResult.LOSE -> {
                binding.resultTitle.setImageResource(R.drawable.game_over_title)
                binding.itemChicken.setImageResource(R.drawable.chicken_sad)
                binding.textView.text = "Try Again"
                binding.btnNext.isEnabled = false
                binding.btnNext.setImageResource(R.drawable.btn_next_inactive)
            }
            else -> {
                // Fallback
                binding.resultTitle.setImageResource(R.drawable.game_over_title)
                binding.itemChicken.setImageResource(R.drawable.chicken_sad)
                binding.textView.text = "Try Again"
                binding.btnNext.visibility = View.GONE
            }
        }
    }

    private fun setupClickListeners() {
        getBinding()?.let {
            with(it) {
                btnHome.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    MenuFragment().changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        false
                    )
                }

                btnRetry.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    val fragment = GameFragment()
                    fragment.arguments = Bundle().apply {
                        putBoolean("isRetry", true)
                    }
                    fragment.changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        false
                    )
                }

                btnNext.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    val fragment = GameFragment()
                    fragment.arguments = Bundle().apply {
                        putBoolean("isRetry", false)
                    }
                    fragment.changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        false
                    )
                }
            }
        }
    }

    private fun formatTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }


    companion object {
        fun newBundle(result: GameResult, elapsedTime: Long = 0L): Bundle {
            return Bundle().apply {
                putSerializable("gameResult", result)
                putLong("elapsedTime", elapsedTime)
            }
        }
    }

}