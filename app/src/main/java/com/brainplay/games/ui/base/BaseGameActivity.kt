package com.brainplay.games.ui.base

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.brainplay.games.BrainPlayApp
import com.brainplay.games.R
import com.brainplay.games.utils.ScoreManager
import com.brainplay.games.utils.SoundManager

abstract class BaseGameActivity : AppCompatActivity() {

    protected lateinit var scoreManager: ScoreManager
    protected lateinit var soundManager: SoundManager

    // UI Elements
    protected lateinit var tvScore: TextView
    protected lateinit var tvBestScore: TextView
    protected lateinit var tvGameTitle: TextView
    protected lateinit var gameContainer: FrameLayout
    protected lateinit var btnPause: ImageButton
    protected lateinit var btnBack: ImageButton

    // Pause Overlay
    protected lateinit var pauseOverlay: LinearLayout
    protected lateinit var btnResume: Button
    protected lateinit var btnRestart: Button
    protected lateinit var btnMainMenu: Button

    // Game Over Overlay
    protected lateinit var gameOverOverlay: LinearLayout
    protected lateinit var tvGameOver: TextView
    protected lateinit var tvFinalScore: TextView
    protected lateinit var tvFinalBest: TextView
    protected lateinit var btnPlayAgain: Button
    protected lateinit var btnGameOverMenu: Button

    protected var currentScore = 0
    protected var isGamePaused = false
    protected var isGameOver = false

    abstract val gameId: String
    abstract val gameName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_game)

        scoreManager = BrainPlayApp.instance.scoreManager
        soundManager = BrainPlayApp.instance.soundManager

        initViews()
        setupListeners()
        tvGameTitle.text = gameName

        updateScoreDisplay()
    }

    private fun initViews() {
        tvScore = findViewById(R.id.tvScore)
        tvBestScore = findViewById(R.id.tvBestScore)
        tvGameTitle = findViewById(R.id.tvGameTitle)
        gameContainer = findViewById(R.id.gameContainer)
        btnPause = findViewById(R.id.btnPause)
        btnBack = findViewById(R.id.btnBack)

        pauseOverlay = findViewById(R.id.pauseOverlay)
        btnResume = findViewById(R.id.btnResume)
        btnRestart = findViewById(R.id.btnRestart)
        btnMainMenu = findViewById(R.id.btnMainMenu)

        gameOverOverlay = findViewById(R.id.gameOverOverlay)
        tvGameOver = findViewById(R.id.tvGameOver)
        tvFinalScore = findViewById(R.id.tvFinalScore)
        tvFinalBest = findViewById(R.id.tvFinalBest)
        btnPlayAgain = findViewById(R.id.btnPlayAgain)
        btnGameOverMenu = findViewById(R.id.btnGameOverMenu)
    }

    private fun setupListeners() {
        btnPause.setOnClickListener {
            soundManager.playClick()
            togglePause()
        }

        btnBack.setOnClickListener {
            soundManager.playClick()
            finish()
        }

        btnResume.setOnClickListener {
            soundManager.playClick()
            togglePause()
        }

        btnRestart.setOnClickListener {
            soundManager.playClick()
            hidePause()
            hideGameOver()
            restartGame()
        }

        btnMainMenu.setOnClickListener {
            soundManager.playClick()
            finish()
        }

        btnPlayAgain.setOnClickListener {
            soundManager.playClick()
            hideGameOver()
            restartGame()
        }

        btnGameOverMenu.setOnClickListener {
            soundManager.playClick()
            finish()
        }
    }

    protected fun updateScore(score: Int) {
        currentScore = score
        updateScoreDisplay()
    }

    protected fun addScore(points: Int) {
        currentScore += points
        updateScoreDisplay()
    }

    private fun updateScoreDisplay() {
        tvScore.text = getString(R.string.score, currentScore)
        tvBestScore.text = getString(R.string.best_score, scoreManager.getBestScore(gameId))
    }

    protected fun togglePause() {
        if (isGameOver) return
        isGamePaused = !isGamePaused
        if (isGamePaused) {
            showPause()
            onGamePaused()
        } else {
            hidePause()
            onGameResumed()
        }
    }

    private fun showPause() {
        pauseOverlay.visibility = View.VISIBLE
        pauseOverlay.alpha = 0f
        pauseOverlay.animate().alpha(1f).setDuration(200).start()
    }

    private fun hidePause() {
        isGamePaused = false
        pauseOverlay.animate().alpha(0f).setDuration(200).withEndAction {
            pauseOverlay.visibility = View.GONE
        }.start()
    }

    protected fun showGameOver() {
        isGameOver = true
        soundManager.playGameOver()
        scoreManager.saveLastScore(gameId, currentScore)
        scoreManager.saveBestScore(gameId, currentScore)

        tvFinalScore.text = getString(R.string.your_score, currentScore)
        tvFinalBest.text = getString(R.string.your_best, scoreManager.getBestScore(gameId))
        updateScoreDisplay()

        gameOverOverlay.visibility = View.VISIBLE
        gameOverOverlay.alpha = 0f
        gameOverOverlay.animate().alpha(1f).setDuration(300).start()

        onGameOver()
    }

    private fun hideGameOver() {
        isGameOver = false
        currentScore = 0
        updateScoreDisplay()
        gameOverOverlay.animate().alpha(0f).setDuration(200).withEndAction {
            gameOverOverlay.visibility = View.GONE
        }.start()
    }

    protected fun restartGame() {
        currentScore = 0
        isGamePaused = false
        isGameOver = false
        updateScoreDisplay()
        onRestartGame()
    }

    // Override in subclasses
    protected open fun onGamePaused() {}
    protected open fun onGameResumed() {}
    protected open fun onGameOver() {}
    protected abstract fun onRestartGame()

    override fun onPause() {
        super.onPause()
        if (!isGamePaused && !isGameOver) {
            togglePause()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isGamePaused) {
            togglePause()
        } else if (isGameOver) {
            finish()
        } else {
            togglePause()
        }
    }
}
