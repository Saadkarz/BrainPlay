package com.brainplay.games.ui.games.numbermemory

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.brainplay.games.R
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager
import kotlin.random.Random

class NumberMemoryActivity : BaseGameActivity() {
    override val gameId = ScoreManager.NUMBER_MEMORY
    override val gameName = "Number Memory"

    private var currentLevel = 1
    private var currentNumber = ""
    private val handler = Handler(Looper.getMainLooper())
    private var displayTime = 1500L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startLevel()
    }

    private fun startLevel() {
        gameContainer.removeAllViews()

        // Generate number
        val sb = StringBuilder()
        for (i in 0 until currentLevel + 2) {
            sb.append(Random.nextInt(10))
        }
        currentNumber = sb.toString()
        displayTime = (1000L + currentLevel * 500L).coerceAtMost(5000L)

        // Show number
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val levelText = TextView(this).apply {
            text = "Level $currentLevel"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setPadding(0, 0, 0, 16)
        }
        layout.addView(levelText)

        val instruction = TextView(this).apply {
            text = "Remember this number:"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setPadding(0, 0, 0, 32)
        }
        layout.addView(instruction)

        val numberText = TextView(this).apply {
            text = currentNumber
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setPadding(0, 0, 0, 16)
        }
        layout.addView(numberText)

        val timerBar = TextView(this).apply {
            text = "Memorize!"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.primary))
        }
        layout.addView(timerBar)

        gameContainer.addView(layout)

        // After display time, show input
        handler.postDelayed({
            showInput()
        }, displayTime)
    }

    private fun showInput() {
        gameContainer.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val instruction = TextView(this).apply {
            text = "Enter the number:"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, 0, 0, 24)
        }
        layout.addView(instruction)

        val input = EditText(this).apply {
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setHintTextColor(ContextCompat.getColor(context, R.color.text_hint))
            hint = "???"
            inputType = InputType.TYPE_CLASS_NUMBER
            setBackgroundResource(R.drawable.bg_surface_card)
            setPadding(24, 16, 24, 16)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
            layoutParams = params
        }
        layout.addView(input)

        val submitBtn = Button(this).apply {
            text = "Submit"
            textSize = 18f
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setBackgroundResource(R.drawable.btn_primary)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutParams = params
            setOnClickListener {
                val answer = input.text.toString()
                checkAnswer(answer)
            }
        }
        layout.addView(submitBtn)

        gameContainer.addView(layout)
        input.requestFocus()
    }

    private fun checkAnswer(answer: String) {
        gameContainer.removeAllViews()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        if (answer == currentNumber) {
            soundManager.playSuccess()
            addScore(currentLevel * 10)

            val emoji = TextView(this).apply {
                text = "✅"
                textSize = 60f
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 16)
            }
            layout.addView(emoji)

            val result = TextView(this).apply {
                text = "Correct!"
                textSize = 24f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.success))
                setPadding(0, 0, 0, 8)
            }
            layout.addView(result)

            val number = TextView(this).apply {
                text = currentNumber
                textSize = 28f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.accent))
            }
            layout.addView(number)

            gameContainer.addView(layout)

            currentLevel++
            handler.postDelayed({ startLevel() }, 1500)
        } else {
            soundManager.playGameOver()

            val emoji = TextView(this).apply {
                text = "❌"
                textSize = 60f
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 16)
            }
            layout.addView(emoji)

            val result = TextView(this).apply {
                text = "Wrong!"
                textSize = 24f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.error))
                setPadding(0, 0, 0, 8)
            }
            layout.addView(result)

            val correctLabel = TextView(this).apply {
                text = "The number was:"
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }
            layout.addView(correctLabel)

            val number = TextView(this).apply {
                text = currentNumber
                textSize = 28f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.accent))
                setPadding(0, 0, 0, 8)
            }
            layout.addView(number)

            val yourAnswer = TextView(this).apply {
                text = "You entered: $answer"
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.text_hint))
            }
            layout.addView(yourAnswer)

            gameContainer.addView(layout)
            handler.postDelayed({ showGameOver() }, 2000)
        }
    }

    override fun onGamePaused() { handler.removeCallbacksAndMessages(null) }
    override fun onGameResumed() { }

    override fun onRestartGame() {
        handler.removeCallbacksAndMessages(null)
        currentLevel = 1
        startLevel()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
