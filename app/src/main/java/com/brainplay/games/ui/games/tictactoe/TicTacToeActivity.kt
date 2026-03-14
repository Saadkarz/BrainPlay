package com.brainplay.games.ui.games.tictactoe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.brainplay.games.R
import com.brainplay.games.ui.base.BaseGameActivity
import com.brainplay.games.utils.ScoreManager
import kotlin.random.Random

class TicTacToeActivity : BaseGameActivity() {
    override val gameId = ScoreManager.TIC_TAC_TOE
    override val gameName = "Tic Tac Toe"

    private var board = Array(3) { CharArray(3) { ' ' } }
    private var cells = Array<TextView?>(9) { null }
    private var currentPlayer = 'X'
    private var isVsAI = false
    private var gameActive = true
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showModeSelection()
    }

    private fun showModeSelection() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Select Mode"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        layout.addView(title)

        listOf(false to "👥 Player vs Player", true to "🤖 Player vs AI").forEach { (ai, label) ->
            val btn = Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(ContextCompat.getColor(context, R.color.white))
                setBackgroundResource(R.drawable.btn_primary)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                layoutParams = params
                setOnClickListener {
                    isVsAI = ai
                    gameContainer.removeAllViews()
                    setupGame()
                }
            }
            layout.addView(btn)
        }

        gameContainer.addView(layout)
    }

    private fun setupGame() {
        board = Array(3) { CharArray(3) { ' ' } }
        currentPlayer = 'X'
        gameActive = true

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val statusText = TextView(this).apply {
            id = View.generateViewId()
            text = "Player X's Turn"
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
            tag = "status"
        }
        mainLayout.addView(statusText)

        val screenWidth = resources.displayMetrics.widthPixels
        val cellSize = (screenWidth - 128) / 3

        val gridLayout = GridLayout(this).apply {
            columnCount = 3
            rowCount = 3
        }

        for (i in 0 until 9) {
            val cell = TextView(this).apply {
                width = cellSize
                height = cellSize
                gravity = Gravity.CENTER
                textSize = 48f
                text = ""
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_surface_card)
                val params = GridLayout.LayoutParams().apply { setMargins(4, 4, 4, 4) }
                layoutParams = params
                setOnClickListener { onCellClick(i) }
            }
            cells[i] = cell
            gridLayout.addView(cell)
        }

        mainLayout.addView(gridLayout)
        gameContainer.addView(mainLayout)
    }

    private fun onCellClick(index: Int) {
        if (!gameActive) return
        val r = index / 3
        val c = index % 3
        if (board[r][c] != ' ') return

        makeMove(r, c)

        if (gameActive && isVsAI && currentPlayer == 'O') {
            handler.postDelayed({ aiMove() }, 500)
        }
    }

    private fun makeMove(r: Int, c: Int) {
        board[r][c] = currentPlayer
        val cell = cells[r * 3 + c]
        cell?.text = currentPlayer.toString()
        cell?.setTextColor(ContextCompat.getColor(this,
            if (currentPlayer == 'X') R.color.primary else R.color.secondary))

        // Scale animation
        cell?.scaleX = 0f
        cell?.scaleY = 0f
        cell?.animate()?.scaleX(1f)?.scaleY(1f)?.setDuration(200)?.start()

        soundManager.playClick()

        when {
            checkWin(currentPlayer) -> {
                gameActive = false
                val msg = if (currentPlayer == 'X') "Player X Wins!" else "Player O Wins!"
                updateStatus(msg)
                addScore(if (currentPlayer == 'X') 10 else 5)
                soundManager.playSuccess()
                handler.postDelayed({ showGameOver() }, 1500)
            }
            isBoardFull() -> {
                gameActive = false
                updateStatus("It's a Draw!")
                addScore(3)
                handler.postDelayed({ showGameOver() }, 1500)
            }
            else -> {
                currentPlayer = if (currentPlayer == 'X') 'O' else 'X'
                updateStatus("Player ${currentPlayer}'s Turn")
            }
        }
    }

    private fun aiMove() {
        if (!gameActive) return

        // Try to win
        for (r in 0..2) for (c in 0..2) {
            if (board[r][c] == ' ') {
                board[r][c] = 'O'
                if (checkWin('O')) { board[r][c] = ' '; makeMove(r, c); return }
                board[r][c] = ' '
            }
        }

        // Try to block
        for (r in 0..2) for (c in 0..2) {
            if (board[r][c] == ' ') {
                board[r][c] = 'X'
                if (checkWin('X')) { board[r][c] = ' '; makeMove(r, c); return }
                board[r][c] = ' '
            }
        }

        // Take center
        if (board[1][1] == ' ') { makeMove(1, 1); return }

        // Random
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in 0..2) for (c in 0..2) if (board[r][c] == ' ') empty.add(r to c)
        if (empty.isNotEmpty()) {
            val (r, c) = empty[Random.nextInt(empty.size)]
            makeMove(r, c)
        }
    }

    private fun checkWin(player: Char): Boolean {
        // Rows, Columns, Diagonals
        for (i in 0..2) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) return true
            if (board[0][i] == player && board[1][i] == player && board[2][i] == player) return true
        }
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) return true
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) return true
        return false
    }

    private fun isBoardFull(): Boolean {
        return board.all { row -> row.all { it != ' ' } }
    }

    private fun updateStatus(text: String) {
        gameContainer.findViewWithTag<TextView>("status")?.text = text
    }

    override fun onRestartGame() {
        gameContainer.removeAllViews()
        showModeSelection()
    }
}
