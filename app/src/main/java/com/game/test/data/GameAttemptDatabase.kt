package com.game.test.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GameAttemptDBO::class], version = 1)
abstract class GameAttemptDatabase : RoomDatabase() {

    abstract fun gameAttemptDao(): GameAttemptDao

    companion object {
        @Volatile
        private var INSTANCE: GameAttemptDatabase? = null

        fun getDatabase(context: Context): GameAttemptDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameAttemptDatabase::class.java,
                    "game_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}