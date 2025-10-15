package com.game.test.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameAttemptDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(attempt: GameAttemptDBO)

    @Query("SELECT * FROM game_attempts ORDER BY completionTime ASC LIMIT 10")
    fun getTopTen(): Flow<List<GameAttemptDBO>>

    @Query("SELECT completionTime FROM game_attempts ORDER BY completionTime ASC LIMIT 10")
    suspend fun getTopTenCompletionTimes(): List<Long>

    @Query("DELETE FROM game_attempts WHERE completionTime NOT IN (:topTimes)")
    suspend fun deleteWorstAttempts(topTimes: List<Long>)
}