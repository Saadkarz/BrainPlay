package com.brainplay.games.ui.games.blockpuzzle

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class BlockPuzzleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface GameCallback {
        fun onScoreChanged(score: Int)
        fun onGameOver(score: Int)
    }

    var callback: GameCallback? = null

    private val cols = 10
    private val rows = 20
    private var cellSize = 0f
    private var startX = 0f
    private var startY = 0f
    private var score = 0

    private val board = Array(rows) { IntArray(cols) }
    private var currentPiece: Piece? = null
    private var pieceRow = 0
    private var pieceCol = 0
    private var isRunning = false
    private var dropSpeed = 500L

    private val pieceColors = listOf(
        Color.parseColor("#6C63FF"), // I
        Color.parseColor("#FF6584"), // O
        Color.parseColor("#00E5FF"), // T
        Color.parseColor("#6BCB77"), // S
        Color.parseColor("#FFD93D"), // Z
        Color.parseColor("#FF8C42"), // J
        Color.parseColor("#9D4EDD")  // L
    )

    // Tetromino shapes
    private val pieces = listOf(
        arrayOf(intArrayOf(1, 1, 1, 1)), // I
        arrayOf(intArrayOf(1, 1), intArrayOf(1, 1)), // O
        arrayOf(intArrayOf(0, 1, 0), intArrayOf(1, 1, 1)), // T
        arrayOf(intArrayOf(0, 1, 1), intArrayOf(1, 1, 0)), // S
        arrayOf(intArrayOf(1, 1, 0), intArrayOf(0, 1, 1)), // Z
        arrayOf(intArrayOf(1, 0, 0), intArrayOf(1, 1, 1)), // J
        arrayOf(intArrayOf(0, 0, 1), intArrayOf(1, 1, 1))  // L
    )

    data class Piece(val shape: Array<IntArray>, val colorIndex: Int)

    private val bgPaint = Paint().apply { color = Color.parseColor("#0A0A1A"); style = Paint.Style.FILL }
    private val gridPaint = Paint().apply { color = Color.parseColor("#1A1A2E"); style = Paint.Style.STROKE; strokeWidth = 0.5f }
    private val borderPaint = Paint().apply { color = Color.parseColor("#6C63FF"); style = Paint.Style.STROKE; strokeWidth = 2f }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            rotatePiece()
            return true
        }
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (Math.abs(dy) > Math.abs(dx) && dy > 100) {
                hardDrop()
                return true
            }
            if (Math.abs(dx) > 50) {
                if (dx > 0) movePiece(1) else movePiece(-1)
                return true
            }
            return false
        }
    })

    private val dropRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                dropPiece()
                invalidate()
                postDelayed(this, dropSpeed)
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cellSize = minOf(w.toFloat() / cols, h.toFloat() / rows)
        startX = (w - cellSize * cols) / 2
        startY = (h - cellSize * rows) / 2
    }

    fun initGame() {
        for (r in 0 until rows) for (c in 0 until cols) board[r][c] = 0
        score = 0
        dropSpeed = 500L
        currentPiece = null
        callback?.onScoreChanged(0)
        spawnPiece()
        invalidate()
    }

    fun startGame() {
        isRunning = true
        post(dropRunnable)
    }

    fun pauseGame() {
        isRunning = false
        removeCallbacks(dropRunnable)
    }

    fun resumeGame() {
        isRunning = true
        post(dropRunnable)
    }

    private fun spawnPiece() {
        val index = Random.nextInt(pieces.size)
        currentPiece = Piece(pieces[index].map { it.copyOf() }.toTypedArray(), index)
        pieceRow = 0
        pieceCol = cols / 2 - 1

        if (!canPlace(pieceRow, pieceCol, currentPiece!!.shape)) {
            isRunning = false
            removeCallbacks(dropRunnable)
            callback?.onGameOver(score)
        }
    }

    private fun dropPiece() {
        val piece = currentPiece ?: return
        if (canPlace(pieceRow + 1, pieceCol, piece.shape)) {
            pieceRow++
        } else {
            lockPiece()
            clearLines()
            spawnPiece()
        }
    }

    private fun hardDrop() {
        val piece = currentPiece ?: return
        while (canPlace(pieceRow + 1, pieceCol, piece.shape)) {
            pieceRow++
        }
        lockPiece()
        clearLines()
        spawnPiece()
        invalidate()
    }

    private fun movePiece(dir: Int) {
        val piece = currentPiece ?: return
        if (canPlace(pieceRow, pieceCol + dir, piece.shape)) {
            pieceCol += dir
            invalidate()
        }
    }

    private fun rotatePiece() {
        val piece = currentPiece ?: return
        val rotated = rotate(piece.shape)
        if (canPlace(pieceRow, pieceCol, rotated)) {
            currentPiece = Piece(rotated, piece.colorIndex)
            invalidate()
        }
    }

    private fun rotate(shape: Array<IntArray>): Array<IntArray> {
        val rows = shape.size
        val cols = shape[0].size
        val rotated = Array(cols) { IntArray(rows) }
        for (r in 0 until rows) for (c in 0 until cols) {
            rotated[c][rows - 1 - r] = shape[r][c]
        }
        return rotated
    }

    private fun canPlace(row: Int, col: Int, shape: Array<IntArray>): Boolean {
        for (r in shape.indices) for (c in shape[r].indices) {
            if (shape[r][c] == 0) continue
            val br = row + r
            val bc = col + c
            if (br < 0 || br >= rows || bc < 0 || bc >= cols) return false
            if (board[br][bc] != 0) return false
        }
        return true
    }

    private fun lockPiece() {
        val piece = currentPiece ?: return
        for (r in piece.shape.indices) for (c in piece.shape[r].indices) {
            if (piece.shape[r][c] != 0) {
                board[pieceRow + r][pieceCol + c] = piece.colorIndex + 1
            }
        }
    }

    private fun clearLines() {
        var linesCleared = 0
        for (r in rows - 1 downTo 0) {
            if (board[r].all { it != 0 }) {
                // Shift down
                for (rr in r downTo 1) {
                    board[rr] = board[rr - 1].copyOf()
                }
                board[0] = IntArray(cols)
                linesCleared++
            }
        }
        if (linesCleared > 0) {
            val points = when (linesCleared) {
                1 -> 100; 2 -> 300; 3 -> 500; 4 -> 800; else -> 0
            }
            score += points
            callback?.onScoreChanged(score)
            if (dropSpeed > 100) dropSpeed -= 10
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Board border
        canvas.drawRect(startX, startY, startX + cols * cellSize, startY + rows * cellSize, borderPaint)

        // Grid lines
        for (r in 0..rows) {
            canvas.drawLine(startX, startY + r * cellSize, startX + cols * cellSize, startY + r * cellSize, gridPaint)
        }
        for (c in 0..cols) {
            canvas.drawLine(startX + c * cellSize, startY, startX + c * cellSize, startY + rows * cellSize, gridPaint)
        }

        // Board cells
        for (r in 0 until rows) for (c in 0 until cols) {
            if (board[r][c] != 0) {
                drawCell(canvas, r, c, pieceColors[board[r][c] - 1])
            }
        }

        // Current piece
        currentPiece?.let { piece ->
            for (r in piece.shape.indices) for (c in piece.shape[r].indices) {
                if (piece.shape[r][c] != 0) {
                    drawCell(canvas, pieceRow + r, pieceCol + c, pieceColors[piece.colorIndex])
                }
            }

            // Ghost piece
            var ghostRow = pieceRow
            while (canPlace(ghostRow + 1, pieceCol, piece.shape)) ghostRow++
            if (ghostRow != pieceRow) {
                val ghostPaint = Paint().apply {
                    color = pieceColors[piece.colorIndex]; style = Paint.Style.STROKE; strokeWidth = 2f; alpha = 100
                }
                for (r in piece.shape.indices) for (c in piece.shape[r].indices) {
                    if (piece.shape[r][c] != 0) {
                        val x = startX + (pieceCol + c) * cellSize + 2
                        val y = startY + (ghostRow + r) * cellSize + 2
                        canvas.drawRect(x, y, x + cellSize - 4, y + cellSize - 4, ghostPaint)
                    }
                }
            }
        }
    }

    private fun drawCell(canvas: Canvas, row: Int, col: Int, color: Int) {
        val x = startX + col * cellSize + 1
        val y = startY + row * cellSize + 1
        val paint = Paint().apply { this.color = color; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawRoundRect(x, y, x + cellSize - 2, y + cellSize - 2, 4f, 4f, paint)
        // Highlight
        val hlPaint = Paint().apply { this.color = Color.argb(40, 255, 255, 255); style = Paint.Style.FILL }
        canvas.drawRect(x, y, x + cellSize - 2, y + (cellSize - 2) / 2, hlPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isRunning = false
        removeCallbacks(dropRunnable)
    }
}
