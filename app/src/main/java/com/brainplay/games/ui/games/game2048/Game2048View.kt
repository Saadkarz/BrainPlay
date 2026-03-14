package com.brainplay.games.ui.games.game2048

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class Game2048View @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface GameCallback {
        fun onScoreChanged(score: Int)
        fun onGameOver(score: Int)
        fun onWin()
    }

    var callback: GameCallback? = null

    private val gridSize = 4
    private var grid = Array(gridSize) { IntArray(gridSize) }
    private var score = 0
    private var cellSize = 0f
    private var padding = 12f
    private var gridStartX = 0f
    private var gridStartY = 0f
    private var hasWon = false

    private val bgPaint = Paint().apply {
        color = Color.parseColor("#1A1A2E")
        style = Paint.Style.FILL
    }
    private val gridBgPaint = Paint().apply {
        color = Color.parseColor("#16213E")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val emptyCellPaint = Paint().apply {
        color = Color.parseColor("#1A2740")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val textPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        isAntiAlias = true
    }

    private val tileColors = mapOf(
        2 to Color.parseColor("#6C63FF"),
        4 to Color.parseColor("#7B73FF"),
        8 to Color.parseColor("#9D4EDD"),
        16 to Color.parseColor("#C77DFF"),
        32 to Color.parseColor("#FF6584"),
        64 to Color.parseColor("#FF4365"),
        128 to Color.parseColor("#FFD93D"),
        256 to Color.parseColor("#FFB627"),
        512 to Color.parseColor("#FF8C42"),
        1024 to Color.parseColor("#00E5FF"),
        2048 to Color.parseColor("#39FF14")
    )

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y

            if (abs(dx) > abs(dy)) {
                if (dx > 50) moveRight() else if (dx < -50) moveLeft()
            } else {
                if (dy > 50) moveDown() else if (dy < -50) moveUp()
            }
            return true
        }
        override fun onDown(e: MotionEvent): Boolean = true
    })

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val totalPadding = padding * (gridSize + 1)
        val availableSize = minOf(w, h) - 40f
        cellSize = (availableSize - totalPadding) / gridSize
        gridStartX = (w - availableSize) / 2 + 20f
        gridStartY = (h - availableSize) / 2
    }

    fun initGame() {
        grid = Array(gridSize) { IntArray(gridSize) }
        score = 0
        hasWon = false
        addRandomTile()
        addRandomTile()
        callback?.onScoreChanged(0)
        invalidate()
    }

    private fun addRandomTile() {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (grid[r][c] == 0) emptyCells.add(r to c)
            }
        }
        if (emptyCells.isNotEmpty()) {
            val (r, c) = emptyCells[Random.nextInt(emptyCells.size)]
            grid[r][c] = if (Random.nextFloat() < 0.9f) 2 else 4
        }
    }

    private fun moveLeft() {
        var moved = false
        for (r in 0 until gridSize) {
            val merged = BooleanArray(gridSize)
            for (c in 1 until gridSize) {
                if (grid[r][c] == 0) continue
                var targetC = c
                while (targetC > 0 && grid[r][targetC - 1] == 0) targetC--
                if (targetC > 0 && grid[r][targetC - 1] == grid[r][c] && !merged[targetC - 1]) {
                    grid[r][targetC - 1] *= 2
                    score += grid[r][targetC - 1]
                    grid[r][c] = 0
                    merged[targetC - 1] = true
                    moved = true
                    if (grid[r][targetC - 1] == 2048 && !hasWon) { hasWon = true; callback?.onWin() }
                } else if (targetC != c) {
                    grid[r][targetC] = grid[r][c]
                    grid[r][c] = 0
                    moved = true
                }
            }
        }
        if (moved) afterMove()
    }

    private fun moveRight() {
        var moved = false
        for (r in 0 until gridSize) {
            val merged = BooleanArray(gridSize)
            for (c in gridSize - 2 downTo 0) {
                if (grid[r][c] == 0) continue
                var targetC = c
                while (targetC < gridSize - 1 && grid[r][targetC + 1] == 0) targetC++
                if (targetC < gridSize - 1 && grid[r][targetC + 1] == grid[r][c] && !merged[targetC + 1]) {
                    grid[r][targetC + 1] *= 2
                    score += grid[r][targetC + 1]
                    grid[r][c] = 0
                    merged[targetC + 1] = true
                    moved = true
                    if (grid[r][targetC + 1] == 2048 && !hasWon) { hasWon = true; callback?.onWin() }
                } else if (targetC != c) {
                    grid[r][targetC] = grid[r][c]
                    grid[r][c] = 0
                    moved = true
                }
            }
        }
        if (moved) afterMove()
    }

    private fun moveUp() {
        var moved = false
        for (c in 0 until gridSize) {
            val merged = BooleanArray(gridSize)
            for (r in 1 until gridSize) {
                if (grid[r][c] == 0) continue
                var targetR = r
                while (targetR > 0 && grid[targetR - 1][c] == 0) targetR--
                if (targetR > 0 && grid[targetR - 1][c] == grid[r][c] && !merged[targetR - 1]) {
                    grid[targetR - 1][c] *= 2
                    score += grid[targetR - 1][c]
                    grid[r][c] = 0
                    merged[targetR - 1] = true
                    moved = true
                    if (grid[targetR - 1][c] == 2048 && !hasWon) { hasWon = true; callback?.onWin() }
                } else if (targetR != r) {
                    grid[targetR][c] = grid[r][c]
                    grid[r][c] = 0
                    moved = true
                }
            }
        }
        if (moved) afterMove()
    }

    private fun moveDown() {
        var moved = false
        for (c in 0 until gridSize) {
            val merged = BooleanArray(gridSize)
            for (r in gridSize - 2 downTo 0) {
                if (grid[r][c] == 0) continue
                var targetR = r
                while (targetR < gridSize - 1 && grid[targetR + 1][c] == 0) targetR++
                if (targetR < gridSize - 1 && grid[targetR + 1][c] == grid[r][c] && !merged[targetR + 1]) {
                    grid[targetR + 1][c] *= 2
                    score += grid[targetR + 1][c]
                    grid[r][c] = 0
                    merged[targetR + 1] = true
                    moved = true
                    if (grid[targetR + 1][c] == 2048 && !hasWon) { hasWon = true; callback?.onWin() }
                } else if (targetR != r) {
                    grid[targetR][c] = grid[r][c]
                    grid[r][c] = 0
                    moved = true
                }
            }
        }
        if (moved) afterMove()
    }

    private fun afterMove() {
        addRandomTile()
        callback?.onScoreChanged(score)
        invalidate()
        if (isGameOver()) callback?.onGameOver(score)
    }

    private fun isGameOver(): Boolean {
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (grid[r][c] == 0) return false
                if (c < gridSize - 1 && grid[r][c] == grid[r][c + 1]) return false
                if (r < gridSize - 1 && grid[r][c] == grid[r + 1][c]) return false
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val totalSize = cellSize * gridSize + padding * (gridSize + 1)
        canvas.drawRoundRect(
            gridStartX, gridStartY,
            gridStartX + totalSize, gridStartY + totalSize,
            16f, 16f, gridBgPaint
        )

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val x = gridStartX + padding + c * (cellSize + padding)
                val y = gridStartY + padding + r * (cellSize + padding)
                val value = grid[r][c]

                if (value == 0) {
                    canvas.drawRoundRect(x, y, x + cellSize, y + cellSize, 8f, 8f, emptyCellPaint)
                } else {
                    val tilePaint = Paint().apply {
                        color = tileColors[value] ?: Color.parseColor("#6C63FF")
                        style = Paint.Style.FILL
                        isAntiAlias = true
                    }
                    canvas.drawRoundRect(x, y, x + cellSize, y + cellSize, 8f, 8f, tilePaint)

                    textPaint.textSize = when {
                        value < 100 -> cellSize * 0.45f
                        value < 1000 -> cellSize * 0.35f
                        else -> cellSize * 0.28f
                    }
                    val textY = y + cellSize / 2 - (textPaint.ascent() + textPaint.descent()) / 2
                    canvas.drawText(value.toString(), x + cellSize / 2, textY, textPaint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }
}
