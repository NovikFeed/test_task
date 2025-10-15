package com.game.test.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_attempts")
data class GameAttemptDBO(
    @PrimaryKey
    val completionTime: Long
)