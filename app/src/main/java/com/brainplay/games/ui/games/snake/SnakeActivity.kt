package com.brainplay.games.ui.games.snake

import android.os.Bundle
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager

class SnakeActivity : BaseGameActivity(), SnakeGameView.GameCallback {

    override val gameId = ScoreManager.SNAKE
    override val gameName = "Snake"

    private lateinit var gameView: SnakeGameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        gameView = SnakeGameView(this)
        gameView.callback = this
        gameContainer.addView(gameView)
        gameView.startGame()
    }

    override fun onScoreChanged(score: Int) {
        updateScore(score)
    }

    override fun onGameOver(score: Int) {
        updateScore(score)
        showGameOver()
    }

    override fun onGamePaused() {
        gameView.pauseGame()
    }

    override fun onGameResumed() {
        gameView.resumeGame()
    }

    override fun onRestartGame() {
        gameView.initGame()
        gameView.startGame()
    }
}
