package com.brainplay.games.ui.games.maze

import android.os.Bundle
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager

class MazeActivity : BaseGameActivity(), MazeView.GameCallback {
    override val gameId = ScoreManager.MAZE
    override val gameName = "Maze Escape"

    private lateinit var mazeView: MazeView
    private var totalScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mazeView = MazeView(this)
        mazeView.callback = this
        gameContainer.addView(mazeView)
        mazeView.post { mazeView.generateMaze() }
    }

    override fun onScoreChanged(score: Int) { updateScore(totalScore + score) }

    override fun onMazeCompleted(score: Int) {
        totalScore += score
        updateScore(totalScore)
        soundManager.playSuccess()
        mazeView.nextLevel()
    }

    override fun onRestartGame() {
        totalScore = 0
        mazeView.reset()
    }
}
