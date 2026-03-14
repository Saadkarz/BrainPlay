package com.brainplay.games.ui.games.game2048

import android.os.Bundle
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager

class Game2048Activity : BaseGameActivity(), Game2048View.GameCallback {
    override val gameId = ScoreManager.GAME_2048
    override val gameName = "2048"

    private lateinit var gameView: Game2048View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = Game2048View(this)
        gameView.callback = this
        gameContainer.addView(gameView)
        gameView.initGame()
    }

    override fun onScoreChanged(score: Int) { updateScore(score) }
    override fun onGameOver(score: Int) { updateScore(score); showGameOver() }
    override fun onWin() { soundManager.playSuccess() }
    override fun onRestartGame() { gameView.initGame() }
}
