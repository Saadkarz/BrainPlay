package com.brainplay.games.ui.games.blockpuzzle

import android.os.Bundle
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager

class BlockPuzzleActivity : BaseGameActivity(), BlockPuzzleView.GameCallback {
    override val gameId = ScoreManager.BLOCK_PUZZLE
    override val gameName = "Block Puzzle"

    private lateinit var gameView: BlockPuzzleView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = BlockPuzzleView(this)
        gameView.callback = this
        gameContainer.addView(gameView)
        gameView.initGame()
        gameView.startGame()
    }

    override fun onScoreChanged(score: Int) { updateScore(score) }
    override fun onGameOver(score: Int) { updateScore(score); showGameOver() }
    override fun onGamePaused() { gameView.pauseGame() }
    override fun onGameResumed() { gameView.resumeGame() }
    override fun onRestartGame() { gameView.initGame(); gameView.startGame() }
}
