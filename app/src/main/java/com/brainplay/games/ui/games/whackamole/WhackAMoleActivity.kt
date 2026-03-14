package com.brainplay.games.ui.games.whackamole

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.brainplay.games.R
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager
import kotlin.random.Random

class WhackAMoleActivity : BaseGameActivity() {
    override val gameId = ScoreManager.WHACK_A_MOLE
    override val gameName = "Whack-a-Mole"

    private val gridSize = 4
    private lateinit var cells: Array<TextView>
    private lateinit var timerText: TextView
    private var timer: CountDownTimer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var activeMoles = mutableSetOf<Int>()
    private var isRunning = false
    private var spawnDelay = 1000L
    private var moleLifetime = 1500L

    private val moleEmojis = listOf("🐹", "🦔", "🐿️", "🐰")
    private val badEmojis = listOf("💣", "🦨")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
        startGame()
    }

    private fun setupUI() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 16)
        }

        timerText = TextView(this).apply {
            text = "Time: 30"
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 16)
            setTextColor(ContextCompat.getColor(context, R.color.accent))
        }
        layout.addView(timerText)

        val screenWidth = resources.displayMetrics.widthPixels
        val cellSz = (screenWidth - 64) / gridSize

        val grid = GridLayout(this).apply {
            columnCount = gridSize
            rowCount = gridSize
        }

        cells = Array(gridSize * gridSize) { i ->
            TextView(this).apply {
                val params = GridLayout.LayoutParams().apply {
                    width = cellSz - 8; height = cellSz - 8; setMargins(4, 4, 4, 4)
                }
                layoutParams = params
                gravity = Gravity.CENTER
                textSize = 36f
                text = ""
                setBackgroundColor(Color.parseColor("#2A2A3E"))
                setOnClickListener { onCellTap(i) }
            }
        }
        cells.forEach { grid.addView(it) }

        layout.addView(grid)
        gameContainer.addView(layout)
    }

    private fun startGame() {
        isRunning = true
        spawnDelay = 1000L
        moleLifetime = 1500L

        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(ms: Long) {
                timerText.text = "Time: ${ms / 1000}"
                // Increase difficulty over time
                if (ms < 20000) spawnDelay = 800L
                if (ms < 15000) { spawnDelay = 600L; moleLifetime = 1200L }
                if (ms < 10000) { spawnDelay = 400L; moleLifetime = 1000L }
                if (ms < 5000) { spawnDelay = 300L; moleLifetime = 800L }
            }
            override fun onFinish() {
                isRunning = false
                showGameOver()
            }
        }.start()

        spawnMole()
    }

    private fun spawnMole() {
        if (!isRunning) return

        val emptyCells = (0 until gridSize * gridSize).filter { it !in activeMoles }
        if (emptyCells.isEmpty()) {
            handler.postDelayed({ spawnMole() }, spawnDelay)
            return
        }

        val cell = emptyCells[Random.nextInt(emptyCells.size)]
        val isBad = Random.nextFloat() < 0.15
        val emoji = if (isBad) badEmojis.random() else moleEmojis.random()

        activeMoles.add(cell)
        cells[cell].text = emoji
        cells[cell].tag = if (isBad) "bad" else "good"
        cells[cell].setBackgroundColor(Color.parseColor("#363650"))

        // Scale in animation
        cells[cell].scaleX = 0f; cells[cell].scaleY = 0f
        cells[cell].animate().scaleX(1f).scaleY(1f).setDuration(150).start()

        // Auto-hide after lifetime
        handler.postDelayed({
            if (activeMoles.contains(cell)) {
                hideMole(cell)
            }
        }, moleLifetime)

        // Schedule next spawn
        handler.postDelayed({ spawnMole() }, spawnDelay)
    }

    private fun onCellTap(index: Int) {
        if (!activeMoles.contains(index)) return
        val tag = cells[index].tag as? String

        if (tag == "bad") {
            soundManager.playError()
            addScore(-15)
        } else {
            soundManager.playSuccess()
            addScore(10)
            soundManager.vibrate(30)
        }

        // Whack animation
        cells[index].animate().scaleX(1.3f).scaleY(1.3f).setDuration(80).withEndAction {
            cells[index].animate().scaleX(0f).scaleY(0f).setDuration(100).withEndAction {
                hideMole(index)
            }.start()
        }.start()
    }

    private fun hideMole(index: Int) {
        activeMoles.remove(index)
        cells[index].text = ""
        cells[index].tag = null
        cells[index].scaleX = 1f; cells[index].scaleY = 1f
        cells[index].setBackgroundColor(Color.parseColor("#2A2A3E"))
    }

    override fun onGamePaused() {
        isRunning = false
        timer?.cancel()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onGameResumed() { /* simplified: restart timer is complex, handled via restart */ }

    override fun onRestartGame() {
        timer?.cancel()
        handler.removeCallbacksAndMessages(null)
        activeMoles.clear()
        cells.forEach { it.text = ""; it.tag = null; it.setBackgroundColor(Color.parseColor("#2A2A3E")) }
        gameContainer.removeAllViews()
        setupUI()
        startGame()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        handler.removeCallbacksAndMessages(null)
    }
}
