package com.brainplay.games.utils

import android.content.Context
import android.content.SharedPreferences

class ScoreManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("brainplay_scores", Context.MODE_PRIVATE)

    fun getBestScore(gameId: String): Int {
        return prefs.getInt("best_$gameId", 0)
    }

    fun saveBestScore(gameId: String, score: Int) {
        val currentBest = getBestScore(gameId)
        if (score > currentBest) {
            prefs.edit().putInt("best_$gameId", score).apply()
        }
    }

    fun getLastScore(gameId: String): Int {
        return prefs.getInt("last_$gameId", 0)
    }

    fun saveLastScore(gameId: String, score: Int) {
        prefs.edit().putInt("last_$gameId", score).apply()
    }

    fun resetAllScores() {
        prefs.edit().clear().apply()
    }

    companion object {
        // Game IDs
        const val SUDOKU = "sudoku"
        const val SNAKE = "snake"
        const val MEMORY_MATCH = "memory_match"
        const val BLOCK_PUZZLE = "block_puzzle"
        const val GAME_2048 = "game_2048"
        const val TIC_TAC_TOE = "tic_tac_toe"
        const val MAZE = "maze"
        const val REACTION = "reaction"
        const val COLOR_TAP = "color_tap"
        const val WHACK_A_MOLE = "whack_a_mole"
        const val NUMBER_MEMORY = "number_memory"
    }
}
