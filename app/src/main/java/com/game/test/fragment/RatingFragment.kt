package com.game.test.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.game.test.adapters.GameAttemptsAdapter
import com.game.test.base.BaseFragment
import com.game.test.data.GameAttemptDatabase
import com.game.test.databinding.FragmentRatingBinding
import com.game.test.factories.GameViewModelFactory
import com.game.test.repositories.AttemptDbRepository
import com.game.test.singletone.SoundManager
import com.game.test.viewModels.GameStateViewModel
import kotlinx.coroutines.launch


class RatingFragment : BaseFragment<FragmentRatingBinding>() {
    private val gameViewModel: GameStateViewModel by activityViewModels {
        val database = GameAttemptDatabase.getDatabase(requireContext())
        val repository = AttemptDbRepository(database.gameAttemptDao())
        GameViewModelFactory(repository)
    }
    private lateinit var attemptsAdapter: GameAttemptsAdapter
    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): FragmentRatingBinding {
        return FragmentRatingBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setClickListener()
        setRecycleView()
        observeAttempts()
    }

    private fun setRecycleView() {
        attemptsAdapter = GameAttemptsAdapter()
        getBinding()?.let {
            with(it) {
                recycler.layoutManager = LinearLayoutManager(requireContext())
                recycler.adapter = attemptsAdapter
            }
        }
    }

    private fun observeAttempts() {
        viewLifecycleOwner.lifecycleScope.launch {
            gameViewModel.topTenAttempts.collect { topScores ->
                if(topScores.isEmpty()){
                    getBinding()?.emptyTextView?.visibility= View.VISIBLE
                }
                else{
                    getBinding()?.emptyTextView?.visibility= View.GONE
                    attemptsAdapter.submitList(topScores)
                }
            }
        }
    }
    fun setClickListener(){
        getBinding()?.let {
            with(it){
                btnBack.setOnClickListener {
                    SoundManager.playClickSound(requireContext())
                    getBaseActivity().supportFragmentManager.popBackStack()
                }
            }
        }
    }

}