package com.game.test.repositories

import com.game.test.data.GameAttemptDBO
import com.game.test.data.GameAttemptDao
import kotlinx.coroutines.flow.Flow

class AttemptDbRepository(private val gameAttemptDao: GameAttemptDao) {

    fun getTopTen(): Flow<List<GameAttemptDBO>> {
        return gameAttemptDao.getTopTen()
    }

    suspend fun saveNewAttempt(completionTime: Long) {
        val attempt = GameAttemptDBO(completionTime = completionTime)
        gameAttemptDao.insert(attempt)
    }

    suspend fun cleanupWorstAttempts() {
        val topTimes = gameAttemptDao.getTopTenCompletionTimes()
        if (topTimes.size >= 10) {
            gameAttemptDao.deleteWorstAttempts(topTimes)
        }
    }
}