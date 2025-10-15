package com.game.test.repositories

import android.content.Context

class GameDataRepository(private val context: Context) {

    private val totalItemCount = 10

    fun getAvailableItems(): List<Int> {
        val resources = context.resources
        val packageName = context.packageName
        return (1..totalItemCount).mapNotNull { i ->
            val resourceName = "item_$i"
            val resourceId = resources.getIdentifier(resourceName, "drawable", packageName)
            if (resourceId != 0) resourceId else null
        }
    }
}