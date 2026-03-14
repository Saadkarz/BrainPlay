package com.brainplay.games.ui.games.reaction

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.brainplay.games.R
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager
import kotlin.random.Random

class ReactionActivity : BaseGameActivity() {
    override val gameId = ScoreManager.REACTION
    override val gameName = "Reaction Test"

    private var state = State.WAITING
    private var startTime = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val results = mutableListOf<Long>()
    private var round = 0
    private val maxRounds = 5

    private lateinit var tapArea: FrameLayout
    private lateinit var instructionText: TextView
    private lateinit var resultText: TextView

    enum class State { WAITING, READY, GO, RESULT }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
        startRound()
    }

    private fun setupUI() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        instructionText = TextView(this).apply {
            text = "Tap when GREEN!"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 16)
        }
        layout.addView(instructionText)

        resultText = TextView(this).apply {
            text = "Round 1 of $maxRounds"
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        layout.addView(resultText)

        tapArea = FrameLayout(this).apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
            ).apply { setMargins(32, 16, 32, 32) }
            layoutParams = params
            setBackgroundColor(Color.parseColor("#FF6584"))

            val tapLabel = TextView(context).apply {
                text = "⏳"
                textSize = 60f
                gravity = Gravity.CENTER
                val lp = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
                layoutParams = lp
                tag = "tapEmoji"
            }
            addView(tapLabel)

            setOnClickListener { onTap() }
        }
        layout.addView(tapArea)

        gameContainer.addView(layout)
    }

    private fun startRound() {
        state = State.READY
        round++
        resultText.text = "Round $round of $maxRounds"
        instructionText.text = "Wait for GREEN..."
        tapArea.setBackgroundColor(Color.parseColor("#FF6584"))
        tapArea.findViewWithTag<TextView>("tapEmoji")?.text = "⏳"

        val delay = Random.nextLong(2000, 5000)
        handler.postDelayed({
            if (state == State.READY) {
                state = State.GO
                startTime = System.currentTimeMillis()
                tapArea.setBackgroundColor(Color.parseColor("#6BCB77"))
                tapArea.findViewWithTag<TextView>("tapEmoji")?.text = "👆"
                instructionText.text = "TAP NOW!"
            }
        }, delay)
    }

    private fun onTap() {
        when (state) {
            State.READY -> {
                // Too early
                handler.removeCallbacksAndMessages(null)
                instructionText.text = "Too early! ❌"
                tapArea.setBackgroundColor(Color.parseColor("#FFD93D"))
                tapArea.findViewWithTag<TextView>("tapEmoji")?.text = "😬"
                soundManager.playError()
                handler.postDelayed({ startRound() }, 1500)
            }
            State.GO -> {
                val reactionTime = System.currentTimeMillis() - startTime
                results.add(reactionTime)
                soundManager.playSuccess()
                state = State.RESULT

                instructionText.text = "${reactionTime}ms"
                tapArea.setBackgroundColor(Color.parseColor("#6C63FF"))
                tapArea.findViewWithTag<TextView>("tapEmoji")?.text = when {
                    reactionTime < 200 -> "🏆"
                    reactionTime < 300 -> "⚡"
                    reactionTime < 400 -> "👍"
                    else -> "🐢"
                }

                // Score: faster = more points
                val points = maxOf(0, (500 - reactionTime).toInt())
                addScore(points)

                if (round >= maxRounds) {
                    val avg = results.average().toLong()
                    resultText.text = "Average: ${avg}ms"
                    handler.postDelayed({ showGameOver() }, 2000)
                } else {
                    resultText.text = "Tap to continue..."
                    handler.postDelayed({ startRound() }, 1500)
                }
            }
            else -> {}
        }
    }

    override fun onGamePaused() {
        handler.removeCallbacksAndMessages(null)
    }

    override fun onGameResumed() {
        if (state == State.READY || state == State.GO) {
            startRound()
        }
    }

    override fun onRestartGame() {
        handler.removeCallbacksAndMessages(null)
        results.clear()
        round = 0
        gameContainer.removeAllViews()
        setupUI()
        startRound()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
