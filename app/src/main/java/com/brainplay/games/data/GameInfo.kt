package com.brainplay.games.data

data class GameInfo(
    val id: String,
    val name: String,
    val category: String,
    val categoryColor: Int,
    val iconEmoji: String,
    val activityClass: Class<*>
)
