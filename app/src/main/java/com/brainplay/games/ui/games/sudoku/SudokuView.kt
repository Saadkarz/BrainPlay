package com.brainplay.games.ui.games.sudoku

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class SudokuView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface Callback {
        fun onCellSelected(row: Int, col: Int)
        fun onCompleted()
    }

    var callback: Callback? = null

    var puzzle = Array(9) { IntArray(9) }
    var solution = Array(9) { IntArray(9) }
    var playerGrid = Array(9) { IntArray(9) }
    var givenCells = Array(9) { BooleanArray(9) }
    var notes = Array(9) { Array(9) { mutableSetOf<Int>() } }

    var selectedRow = -1
    var selectedCol = -1
    var highlightErrors = true
    var notesMode = false

    private var cellSize = 0f
    private var startX = 0f
    private var startY = 0f

    private val bgPaint = Paint().apply { color = Color.parseColor("#1A1A2E"); style = Paint.Style.FILL }
    private val cellPaint = Paint().apply { color = Color.parseColor("#16213E"); style = Paint.Style.FILL }
    private val selectedPaint = Paint().apply { color = Color.parseColor("#6C63FF"); style = Paint.Style.FILL; alpha = 80 }
    private val highlightPaint = Paint().apply { color = Color.parseColor("#2A2A4A"); style = Paint.Style.FILL }
    private val errorPaint = Paint().apply { color = Color.parseColor("#33FF6584"); style = Paint.Style.FILL }
    private val thinLinePaint = Paint().apply { color = Color.parseColor("#363650"); strokeWidth = 1f; style = Paint.Style.STROKE }
    private val thickLinePaint = Paint().apply { color = Color.parseColor("#6C63FF"); strokeWidth = 3f; style = Paint.Style.STROKE }
    private val givenTextPaint = Paint().apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER; isFakeBoldText = true; isAntiAlias = true
    }
    private val playerTextPaint = Paint().apply {
        color = Color.parseColor("#00E5FF"); textAlign = Paint.Align.CENTER; isAntiAlias = true
    }
    private val errorTextPaint = Paint().apply {
        color = Color.parseColor("#FF6584"); textAlign = Paint.Align.CENTER; isAntiAlias = true
    }
    private val noteTextPaint = Paint().apply {
        color = Color.parseColor("#6E6E80"); textAlign = Paint.Align.CENTER; isAntiAlias = true; textSize = 20f
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cellSize = (minOf(w, h) - 20f) / 9f
        startX = (w - cellSize * 9) / 2
        startY = (h - cellSize * 9) / 2
        givenTextPaint.textSize = cellSize * 0.55f
        playerTextPaint.textSize = cellSize * 0.55f
        errorTextPaint.textSize = cellSize * 0.55f
        noteTextPaint.textSize = cellSize * 0.22f
    }

    fun generatePuzzle(difficulty: Int) {
        // Generate a valid complete solution
        solution = Array(9) { IntArray(9) }
        fillGrid(solution)

        // Copy to puzzle and remove cells based on difficulty
        puzzle = Array(9) { r -> solution[r].copyOf() }
        givenCells = Array(9) { BooleanArray(9) { true } }

        val cellsToRemove = when (difficulty) {
            0 -> 35 // Easy
            1 -> 45 // Medium
            else -> 55 // Hard
        }

        val positions = (0 until 81).toMutableList().shuffled()
        for (i in 0 until cellsToRemove) {
            val pos = positions[i]
            val r = pos / 9
            val c = pos % 9
            puzzle[r][c] = 0
            givenCells[r][c] = false
        }

        playerGrid = Array(9) { r -> puzzle[r].copyOf() }
        notes = Array(9) { Array(9) { mutableSetOf() } }
        selectedRow = -1
        selectedCol = -1
        invalidate()
    }

    private fun fillGrid(grid: Array<IntArray>): Boolean {
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                if (grid[r][c] == 0) {
                    val nums = (1..9).shuffled()
                    for (n in nums) {
                        if (isValid(grid, r, c, n)) {
                            grid[r][c] = n
                            if (fillGrid(grid)) return true
                            grid[r][c] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    private fun isValid(grid: Array<IntArray>, row: Int, col: Int, num: Int): Boolean {
        for (i in 0 until 9) {
            if (grid[row][i] == num) return false
            if (grid[i][col] == num) return false
        }
        val boxR = (row / 3) * 3
        val boxC = (col / 3) * 3
        for (r in boxR until boxR + 3)
            for (c in boxC until boxC + 3)
                if (grid[r][c] == num) return false
        return true
    }

    fun placeNumber(num: Int) {
        if (selectedRow < 0 || selectedCol < 0) return
        if (givenCells[selectedRow][selectedCol]) return

        if (notesMode) {
            if (num == 0) {
                notes[selectedRow][selectedCol].clear()
            } else {
                val noteSet = notes[selectedRow][selectedCol]
                if (noteSet.contains(num)) noteSet.remove(num) else noteSet.add(num)
            }
        } else {
            playerGrid[selectedRow][selectedCol] = num
            notes[selectedRow][selectedCol].clear()

            // Check completion
            if (isComplete()) callback?.onCompleted()
        }
        invalidate()
    }

    fun erase() {
        if (selectedRow < 0 || selectedCol < 0) return
        if (givenCells[selectedRow][selectedCol]) return
        playerGrid[selectedRow][selectedCol] = 0
        notes[selectedRow][selectedCol].clear()
        invalidate()
    }

    fun giveHint() {
        if (selectedRow < 0 || selectedCol < 0) return
        if (givenCells[selectedRow][selectedCol]) return
        playerGrid[selectedRow][selectedCol] = solution[selectedRow][selectedCol]
        notes[selectedRow][selectedCol].clear()
        invalidate()
        if (isComplete()) callback?.onCompleted()
    }

    private fun isComplete(): Boolean {
        for (r in 0 until 9)
            for (c in 0 until 9)
                if (playerGrid[r][c] != solution[r][c]) return false
        return true
    }

    private fun hasError(row: Int, col: Int): Boolean {
        if (!highlightErrors) return false
        val num = playerGrid[row][col]
        if (num == 0) return false
        return num != solution[row][col]
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val x = startX + c * cellSize
                val y = startY + r * cellSize

                // Cell background
                canvas.drawRect(x, y, x + cellSize, y + cellSize, cellPaint)

                // Highlight selected row/col
                if (r == selectedRow || c == selectedCol) {
                    canvas.drawRect(x, y, x + cellSize, y + cellSize, highlightPaint)
                }

                // Selected cell
                if (r == selectedRow && c == selectedCol) {
                    canvas.drawRect(x, y, x + cellSize, y + cellSize, selectedPaint)
                }

                // Error highlight
                if (hasError(r, c)) {
                    canvas.drawRect(x, y, x + cellSize, y + cellSize, errorPaint)
                }

                // Number
                val num = playerGrid[r][c]
                if (num != 0) {
                    val paint = when {
                        hasError(r, c) -> errorTextPaint
                        givenCells[r][c] -> givenTextPaint
                        else -> playerTextPaint
                    }
                    val textY = y + cellSize / 2 - (paint.ascent() + paint.descent()) / 2
                    canvas.drawText(num.toString(), x + cellSize / 2, textY, paint)
                } else if (notes[r][c].isNotEmpty()) {
                    // Draw notes
                    val noteSize = cellSize / 3
                    for (n in notes[r][c]) {
                        val nr = (n - 1) / 3
                        val nc = (n - 1) % 3
                        val nx = x + nc * noteSize + noteSize / 2
                        val ny = y + nr * noteSize + noteSize / 2 - (noteTextPaint.ascent() + noteTextPaint.descent()) / 2
                        canvas.drawText(n.toString(), nx, ny, noteTextPaint)
                    }
                }
            }
        }

        // Grid lines
        for (i in 0..9) {
            val paint = if (i % 3 == 0) thickLinePaint else thinLinePaint
            canvas.drawLine(startX + i * cellSize, startY, startX + i * cellSize, startY + 9 * cellSize, paint)
            canvas.drawLine(startX, startY + i * cellSize, startX + 9 * cellSize, startY + i * cellSize, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val col = ((event.x - startX) / cellSize).toInt()
            val row = ((event.y - startY) / cellSize).toInt()
            if (row in 0 until 9 && col in 0 until 9) {
                selectedRow = row
                selectedCol = col
                callback?.onCellSelected(row, col)
                invalidate()
            }
        }
        return true
    }
}
