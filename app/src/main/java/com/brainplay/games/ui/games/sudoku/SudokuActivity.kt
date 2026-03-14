package com.brainplay.games.ui.games.sudoku

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ToggleButton
import androidx.core.content.ContextCompat
import com.brainplay.games.R
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager

class SudokuActivity : BaseGameActivity(), SudokuView.Callback {
    override val gameId = ScoreManager.SUDOKU
    override val gameName = "Sudoku"

    private lateinit var sudokuView: SudokuView
    private var difficulty = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDifficultySelection()
    }

    private fun showDifficultySelection() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Select Difficulty"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        layout.addView(title)

        listOf(0 to "😊 Easy", 1 to "🤔 Medium", 2 to "😈 Hard").forEach { (diff, label) ->
            val btn = Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(ContextCompat.getColor(context, R.color.white))
                setBackgroundResource(R.drawable.btn_primary)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                layoutParams = params
                setOnClickListener {
                    difficulty = diff
                    gameContainer.removeAllViews()
                    setupGame()
                }
            }
            layout.addView(btn)
        }
        gameContainer.addView(layout)
    }

    private fun setupGame() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
        }

        sudokuView = SudokuView(this).apply {
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            layoutParams = params
            callback = this@SudokuActivity
        }
        layout.addView(sudokuView)

        // Number pad
        val numPad = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 8, 8, 4)
        }
        for (n in 1..9) {
            val btn = Button(this).apply {
                text = n.toString()
                textSize = 18f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_surface_card)
                val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(2, 2, 2, 2) }
                layoutParams = params
                setOnClickListener {
                    soundManager.playClick()
                    sudokuView.placeNumber(n)
                }
            }
            numPad.addView(btn)
        }
        layout.addView(numPad)

        // Action buttons
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 4, 8, 8)
        }

        listOf("Erase" to { sudokuView.erase() },
            "Notes" to { sudokuView.notesMode = !sudokuView.notesMode },
            "Hint" to { sudokuView.giveHint(); addScore(-5) }
        ).forEach { (label, action) ->
            val btn = Button(this).apply {
                text = label
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.accent))
                setBackgroundResource(R.drawable.bg_surface_card)
                val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(4, 2, 4, 2) }
                layoutParams = params
                setOnClickListener { soundManager.playClick(); action() }
            }
            actions.addView(btn)
        }
        layout.addView(actions)

        gameContainer.addView(layout)
        sudokuView.generatePuzzle(difficulty)
    }

    override fun onCellSelected(row: Int, col: Int) {}

    override fun onCompleted() {
        addScore(100 + difficulty * 50)
        soundManager.playSuccess()
        showGameOver()
    }

    override fun onRestartGame() {
        gameContainer.removeAllViews()
        showDifficultySelection()
    }
}
