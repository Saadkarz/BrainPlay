package com.brainplay.games.ui.games.colortap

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

class ColorTapActivity : BaseGameActivity() {
    override val gameId = ScoreManager.COLOR_TAP
    override val gameName = "Color Tap"

    private val colors = listOf(
        "Red" to Color.parseColor("#FF6584"),
        "Blue" to Color.parseColor("#6C63FF"),
        "Green" to Color.parseColor("#6BCB77"),
        "Yellow" to Color.parseColor("#FFD93D"),
        "Cyan" to Color.parseColor("#00E5FF"),
        "Purple" to Color.parseColor("#9D4EDD"),
        "Orange" to Color.parseColor("#FF8C42"),
        "Pink" to Color.parseColor("#FF6EC7")
    )

    private lateinit var targetText: TextView
    private lateinit var timerText: TextView
    private lateinit var gridLayout: GridLayout
    private var targetColorIndex = 0
    private var timeLeft = 30
    private var level = 1
    private var timer: CountDownTimer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var gridSize = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
        startRound()
    }

    private fun setupUI() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 16, 16, 16)
        }

        targetText = TextView(this).apply {
            text = "Tap RED"
            textSize = 28f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 8)
            setTextColor(Color.WHITE)
        }
        layout.addView(targetText)

        timerText = TextView(this).apply {
            text = "Time: 30"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
            setTextColor(ContextCompat.getColor(context, R.color.accent))
        }
        layout.addView(timerText)

        gridLayout = GridLayout(this).apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            layoutParams = params
        }
        layout.addView(gridLayout)

        gameContainer.addView(layout)

        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = (millisUntilFinished / 1000).toInt()
                timerText.text = "Time: $timeLeft"
            }
            override fun onFinish() { showGameOver() }
        }.start()
    }

    private fun startRound() {
        gridLayout.removeAllViews()
        gridSize = minOf(3 + level / 3, 6)
        gridLayout.columnCount = gridSize
        gridLayout.rowCount = gridSize

        targetColorIndex = Random.nextInt(colors.size)
        val (name, color) = colors[targetColorIndex]

        // Trick: display color name in a DIFFERENT color for challenge
        val displayColor = colors[(targetColorIndex + Random.nextInt(1, colors.size)) % colors.size].second
        targetText.text = "Tap $name"
        targetText.setTextColor(displayColor)

        val screenWidth = resources.displayMetrics.widthPixels
        val tileSize = (screenWidth - 64) / gridSize

        val colorIndices = mutableListOf<Int>()
        // Ensure at least one correct tile
        colorIndices.add(targetColorIndex)
        for (i in 1 until gridSize * gridSize) {
            colorIndices.add(Random.nextInt(colors.size))
        }
        colorIndices.shuffle()

        for (i in 0 until gridSize * gridSize) {
            val ci = colorIndices[i]
            val tile = View(this).apply {
                val params = GridLayout.LayoutParams().apply {
                    width = tileSize - 8
                    height = tileSize - 8
                    setMargins(4, 4, 4, 4)
                }
                layoutParams = params
                setBackgroundColor(colors[ci].second)
                setOnClickListener { onTileTap(ci) }
            }
            gridLayout.addView(tile)
        }
    }

    private fun onTileTap(colorIndex: Int) {
        if (colorIndex == targetColorIndex) {
            soundManager.playSuccess()
            addScore(10 + level * 2)
            level++
            startRound()
        } else {
            soundManager.playError()
            addScore(-5)
            // Flash error
            targetText.text = "Wrong! ❌"
            handler.postDelayed({ startRound() }, 500)
        }
    }

    override fun onGamePaused() { timer?.cancel() }
    override fun onGameResumed() {
        timer = object : CountDownTimer(timeLeft * 1000L, 1000) {
            override fun onTick(ms: Long) { timeLeft = (ms / 1000).toInt(); timerText.text = "Time: $timeLeft" }
            override fun onFinish() { showGameOver() }
        }.start()
    }

    override fun onRestartGame() {
        timer?.cancel()
        timeLeft = 30
        level = 1
        gameContainer.removeAllViews()
        setupUI()
        startRound()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
