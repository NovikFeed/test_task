package com.game.test.viewModels
import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.game.test.repositories.GameDataRepository
import com.game.test.singletone.EncryptSharedPreferences
import com.game.test.singletone.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameState(
    val targetItemResId: Int? = null,
    val targetCount: Int = 0,
    val instructionText: String = "",
    val gridItems: List<Int> = emptyList(),
    val isGameActive: Boolean = false,
    val revealedItems: Map<Int, Int> = emptyMap(),
    val gameResult: GameResult? = null,
    val elapsedTime: Long = 0L,
    val remainingTimeMs: Long = 30_000L,
    val timerProgress: Float = 1f
)

enum class GameResult { WIN, LOSE }

@SuppressLint("DiscouragedApi")
class GameplayViewModel(private val repository: GameDataRepository, private val context: Context) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState = _gameState.asStateFlow()

    private var shouldChangeTarget = true
    private val totalItemCount = 10
    private val gridRows = 4
    private val gridColumns = 3
    private val totalGameTimeMs = 30_000L

    private val userSelections = mutableMapOf<Int, Int>()
    private var timerJob: Job? = null
    private var gameStartTime: Long = 0L
    private var currentTarget : Int? = null

    init {
        setupNewGame()
    }

    fun setupNewGame(changeTarget: Boolean = true) {
        shouldChangeTarget = changeTarget
        viewModelScope.launch {
            val allItems = repository.getAvailableItems()

            currentTarget = if (!shouldChangeTarget) {
                val savedTarget = EncryptSharedPreferences.getInt(context, "target_id", 0)
                if (savedTarget != 0) savedTarget else _gameState.value.targetItemResId
            } else {
                null
            }

            if (shouldChangeTarget || currentTarget == null) {
                currentTarget = allItems.random()
            }

            val count = listOf(2, 3).random()
            val instruction = when (count) {
                2 -> "You need to find a pair"
                else -> "You need to find three!"
            }

            currentTarget?.let {
                val grid = generateGridItems(it, allItems, count)
                userSelections.clear()
                _gameState.value = GameState(
                    targetItemResId = currentTarget,
                    targetCount = count,
                    instructionText = instruction,
                    gridItems = grid,
                    isGameActive = false,
                    revealedItems = emptyMap()
                )
            }
        }
    }

    fun startGame() {
        userSelections.clear()
        gameStartTime = System.currentTimeMillis()

        _gameState.value = _gameState.value.copy(
            isGameActive = true,
            revealedItems = emptyMap(),
            gameResult = null,
            remainingTimeMs = totalGameTimeMs,
            timerProgress = 1f
        )

        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_gameState.value.isGameActive && _gameState.value.remainingTimeMs > 0) {
                delay(100)

                val elapsed = System.currentTimeMillis() - gameStartTime
                val remaining = (totalGameTimeMs - elapsed).coerceAtLeast(0)
                val progress = remaining.toFloat() / totalGameTimeMs

                _gameState.value = _gameState.value.copy(
                    remainingTimeMs = remaining,
                    timerProgress = progress
                )

                if (remaining <= 0) {
                    onTimeExpired()
                    break
                }
            }
        }
    }

    private fun onTimeExpired() {
        _gameState.value = _gameState.value.copy(
            isGameActive = false,
            gameResult = GameResult.LOSE,
            remainingTimeMs = 0L,
            timerProgress = 0f
        )
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    fun onItemClicked(viewId: Int, itemResId: Int) {
        SoundManager.playClickSound(context)
        if (!_gameState.value.isGameActive || userSelections.containsKey(viewId)) return

        userSelections[viewId] = itemResId
        _gameState.value = _gameState.value.copy(
            revealedItems = _gameState.value.revealedItems + (viewId to itemResId)
        )

        if (userSelections.size == _gameState.value.targetCount) {
            checkResult()
        }
    }

    private fun checkResult() {
        timerJob?.cancel()

        val finalTime = System.currentTimeMillis() - gameStartTime
        val isWin = userSelections.values.all { it == _gameState.value.targetItemResId }
        _gameState.value = _gameState.value.copy(
            isGameActive = false,
            elapsedTime = finalTime,
            gameResult = if (isWin) GameResult.WIN else GameResult.LOSE
        )
    }

    private fun generateGridItems(targetResId: Int, allItems: List<Int>, count: Int): List<Int> {
        val gridItems = mutableListOf<Int>()
        val totalSlots = gridRows * gridColumns

        repeat(count) { gridItems.add(targetResId) }

        val otherItems = allItems.filter { it != targetResId }.toMutableList()
        val neededRandoms = totalSlots - count
        val randoms = mutableListOf<Int>()

        if (otherItems.isEmpty()) {
            repeat(neededRandoms) { randoms.add(targetResId) }
        } else {
            if (otherItems.size >= neededRandoms) {
                randoms.addAll(otherItems.shuffled().take(neededRandoms))
            } else {
                randoms.addAll(otherItems)
                while (randoms.size < neededRandoms) {
                    randoms.add(otherItems.random())
                }
            }
        }

        gridItems.addAll(randoms)
        return gridItems.shuffled()
    }
    fun saveTargetId(context: Context){
        EncryptSharedPreferences.putInt(context, "target_id", gameState.value.targetItemResId ?: 0)
    }
}