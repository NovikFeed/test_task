package com.game.test.fragment

import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.game.test.R
import com.game.test.base.BaseFragment
import com.game.test.data.GameAttemptDatabase
import com.game.test.databinding.FragmentGameBinding
import com.game.test.factories.GameViewModelFactory
import com.game.test.factories.GameplayViewModelFactory
import com.game.test.repositories.AttemptDbRepository
import com.game.test.repositories.GameDataRepository
import com.game.test.singletone.EncryptSharedPreferences
import com.game.test.singletone.SoundManager
import com.game.test.utils.Constants
import com.game.test.utils.changeFragment
import com.game.test.viewModels.GameState
import com.game.test.viewModels.GameStateViewModel
import com.game.test.viewModels.GameplayViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


class GameFragment : BaseFragment<FragmentGameBinding>() {
    private val gameStateViewModel: GameStateViewModel by activityViewModels {
        val database = GameAttemptDatabase.getDatabase(requireContext())
        val repository = AttemptDbRepository(database.gameAttemptDao())
        GameViewModelFactory(repository)
    }

    private val gameplayViewModel: GameplayViewModel by viewModels {
        val repository = GameDataRepository(requireContext().applicationContext)
        GameplayViewModelFactory(repository, getBaseActivity())
    }

    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentGameBinding {
        return FragmentGameBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isRetry = arguments?.getBoolean("isRetry", false) ?: false
        gameplayViewModel.setupNewGame(changeTarget = !isRetry)
        setClickListeners()
        observeGameState()
    }

    private fun setClickListeners() {
        getBinding()?.let{
            with(it){
                goButton.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    gameplayViewModel.startGame()
                }
                btnSetting.setOnClickListener {
                    SoundManager.playClickSound(getBaseActivity())
                    SettingFragment().changeFragment(
                        Constants.HOME_CONTAINER,
                        getBaseActivity(),
                        true
                    )
                }
                btnBack.setOnClickListener {
                    SoundManager.playClickSound(requireContext())
                    getBaseActivity().supportFragmentManager.popBackStack()
                }
            }
        }
    }

    private fun observeGameState() {
        gameplayViewModel.gameState
            .onEach { state ->
                updateUi(state)
            }
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun updateUi(state: GameState) {
        state.targetItemResId?.let { getBinding()?.targetImageView?.setImageResource(it) }
        getBinding()?.instructionTextView?.text = state.instructionText
        getBinding()?.goButton?.visibility =
            if (state.isGameActive || state.gameResult != null) View.INVISIBLE else View.VISIBLE
        updateTimerProgress(state)

        val container = getBinding()?.gridContainer
        val currentChildCount = container?.childCount ?: 0
        if (currentChildCount != state.gridItems.size) {
            populateGrid(state.gridItems)
        }
        updateGridItems(state)

        if (state.gameResult != null) {
            handleGameResult(state)
        }
    }
    private fun updateTimerProgress(state: GameState) {
        val progressBar = getBinding()?.timerProgressBar ?: return
        val container = getBinding()?.timerContainer ?: return

        val layoutParams = progressBar.layoutParams
        layoutParams.width = (container.width * state.timerProgress).toInt()
        progressBar.layoutParams = layoutParams

        container.visibility = if (state.isGameActive) View.VISIBLE else View.INVISIBLE
    }


    private fun Int.dpToPx(): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            this.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun populateGrid(items: List<Int>) {
        val container = getBinding()?.gridContainer as? GridLayout ?: return
        val gridColumns = 3
        val itemCount = items.size
        val gridRows = if (itemCount == 0) 0 else ((itemCount + gridColumns - 1) / gridColumns)

        container.removeAllViews()
        container.columnCount = gridColumns
        container.rowCount = gridRows

        val margin = 6.dpToPx()

        for ((index, itemResId) in items.withIndex()) {
            val frameLayout = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_element, container, false)

            val imageView = frameLayout.findViewById<ImageView>(R.id.elementImageView)

            imageView?.let { iv ->
                iv.id = View.generateViewId()
                iv.setImageResource(itemResId)
                iv.isClickable = true
                iv.setOnClickListener {
                    gameplayViewModel.onItemClicked(iv.id, itemResId)
                }

                frameLayout.tag = iv

            }

            val row = index / gridColumns
            val col = index % gridColumns

            val params = GridLayout.LayoutParams(
                GridLayout.spec(row, 1f),
                GridLayout.spec(col, 1f)
            ).apply {
                width = 0
                height = 0
                setMargins(margin, margin, margin, margin)
            }

            frameLayout.layoutParams = params
            container.addView(frameLayout)
        }
    }

    private fun updateGridItems(state: GameState) {

        val container = getBinding()?.gridContainer as? GridLayout
        if (container == null) {
            return
        }

        val childCount = container.childCount

        for (i in 0 until childCount) {
            val child = container.getChildAt(i)

            val imageView = (child.tag as? ImageView) ?: child.findViewById<ImageView>(R.id.elementImageView)

            imageView?.let {
                val revealedById = state.revealedItems[imageView.id]

                if (state.isGameActive) {
                    if (revealedById != null) {
                        imageView.visibility = View.VISIBLE
                        imageView.setImageResource(revealedById)
                    } else {
                        imageView.visibility = View.VISIBLE
                        imageView.setImageResource(R.drawable.item_spoiler)
                    }
                } else {
                    val itemResId = state.gridItems.getOrNull(i)
                    if (itemResId != null) {
                        imageView.visibility = View.VISIBLE
                        imageView.setImageResource(itemResId)
                    } else {
                        imageView.visibility = View.INVISIBLE
                    }
                }
            } ?: run {
            }
        }
    }

    private fun handleGameResult(state: GameState) {
        gameplayViewModel.saveTargetId(getBaseActivity())
        if (state.gameResult == com.game.test.viewModels.GameResult.WIN) {
            gameStateViewModel.saveNewAttempt(state.elapsedTime)
            gameStateViewModel.cleanupWorstAttempts()
        }

        view?.postDelayed({
            val resultFragment = GameResultFragment()
            resultFragment.arguments = GameResultFragment.newBundle(
                result = state.gameResult ?: return@postDelayed,
                elapsedTime = state.elapsedTime
            )

            resultFragment.changeFragment(
                Constants.HOME_CONTAINER,
                getBaseActivity(),
                false
            )
        }, 500)
    }

}