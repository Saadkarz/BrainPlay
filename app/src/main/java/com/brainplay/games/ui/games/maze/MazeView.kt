package com.brainplay.games.ui.games.maze

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class MazeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface GameCallback {
        fun onScoreChanged(score: Int)
        fun onMazeCompleted(score: Int)
    }

    var callback: GameCallback? = null

    private var mazeWidth = 15
    private var mazeHeight = 21
    private var cellSize = 0f
    private var startX = 0f
    private var startY = 0f

    // Maze walls: [row][col] = bitmask (1=top, 2=right, 4=bottom, 8=left)
    private var walls = Array(0) { IntArray(0) }
    private var playerR = 0
    private var playerC = 0
    private var exitR = 0
    private var exitC = 0
    private var moves = 0
    private var level = 1

    private val wallPaint = Paint().apply {
        color = Color.parseColor("#6C63FF"); strokeWidth = 3f; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val bgPaint = Paint().apply { color = Color.parseColor("#0A0A1A"); style = Paint.Style.FILL }
    private val playerPaint = Paint().apply { color = Color.parseColor("#00E5FF"); style = Paint.Style.FILL; isAntiAlias = true }
    private val exitPaint = Paint().apply { color = Color.parseColor("#6BCB77"); style = Paint.Style.FILL; isAntiAlias = true }
    private val pathPaint = Paint().apply { color = Color.parseColor("#1A1A3E"); style = Paint.Style.FILL }
    private val glowPaint = Paint().apply {
        color = Color.parseColor("#3300E5FF"); style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
    }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (abs(dx) > abs(dy)) {
                if (dx > 30) movePlayer(0, 1) else if (dx < -30) movePlayer(0, -1)
            } else {
                if (dy > 30) movePlayer(1, 0) else if (dy < -30) movePlayer(-1, 0)
            }
            return true
        }
        override fun onDown(e: MotionEvent): Boolean = true
    })

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cellSize = minOf(w.toFloat() / mazeWidth, h.toFloat() / mazeHeight)
        startX = (w - cellSize * mazeWidth) / 2
        startY = (h - cellSize * mazeHeight) / 2
    }

    fun generateMaze() {
        walls = Array(mazeHeight) { IntArray(mazeWidth) { 15 } } // All walls

        val visited = Array(mazeHeight) { BooleanArray(mazeWidth) }
        val stack = mutableListOf<Pair<Int, Int>>()

        visited[0][0] = true
        stack.add(0 to 0)

        while (stack.isNotEmpty()) {
            val (cr, cc) = stack.last()
            val neighbors = mutableListOf<Triple<Int, Int, Int>>()

            if (cr > 0 && !visited[cr - 1][cc]) neighbors.add(Triple(cr - 1, cc, 0)) // top
            if (cc < mazeWidth - 1 && !visited[cr][cc + 1]) neighbors.add(Triple(cr, cc + 1, 1)) // right
            if (cr < mazeHeight - 1 && !visited[cr + 1][cc]) neighbors.add(Triple(cr + 1, cc, 2)) // bottom
            if (cc > 0 && !visited[cr][cc - 1]) neighbors.add(Triple(cr, cc - 1, 3)) // left

            if (neighbors.isEmpty()) {
                stack.removeAt(stack.size - 1)
            } else {
                val (nr, nc, dir) = neighbors[Random.nextInt(neighbors.size)]
                // Remove wall between current and neighbor
                when (dir) {
                    0 -> { walls[cr][cc] = walls[cr][cc] and 0b1110; walls[nr][nc] = walls[nr][nc] and 0b1011 } // remove top/bottom
                    1 -> { walls[cr][cc] = walls[cr][cc] and 0b1101; walls[nr][nc] = walls[nr][nc] and 0b0111 } // remove right/left
                    2 -> { walls[cr][cc] = walls[cr][cc] and 0b1011; walls[nr][nc] = walls[nr][nc] and 0b1110 } // remove bottom/top
                    3 -> { walls[cr][cc] = walls[cr][cc] and 0b0111; walls[nr][nc] = walls[nr][nc] and 0b1101 } // remove left/right
                }
                visited[nr][nc] = true
                stack.add(nr to nc)
            }
        }

        playerR = 0; playerC = 0
        exitR = mazeHeight - 1; exitC = mazeWidth - 1
        moves = 0
        callback?.onScoreChanged(0)
        invalidate()
    }

    private fun movePlayer(dr: Int, dc: Int) {
        val newR = playerR + dr
        val newC = playerC + dc
        if (newR < 0 || newR >= mazeHeight || newC < 0 || newC >= mazeWidth) return

        // Check wall
        val wallBit = when {
            dr == -1 -> 1  // top
            dc == 1 -> 2   // right
            dr == 1 -> 4   // bottom
            dc == -1 -> 8  // left
            else -> return
        }
        if (walls[playerR][playerC] and wallBit != 0) return

        playerR = newR; playerC = newC
        moves++
        callback?.onScoreChanged(maxOf(0, 500 - moves * 2))
        invalidate()

        if (playerR == exitR && playerC == exitC) {
            level++
            callback?.onMazeCompleted(maxOf(0, 500 - moves * 2))
        }
    }

    fun nextLevel() {
        mazeWidth = minOf(mazeWidth + 2, 25)
        mazeHeight = minOf(mazeHeight + 2, 31)
        cellSize = minOf(width.toFloat() / mazeWidth, height.toFloat() / mazeHeight)
        startX = (width - cellSize * mazeWidth) / 2
        startY = (height - cellSize * mazeHeight) / 2
        generateMaze()
    }

    fun reset() {
        mazeWidth = 15; mazeHeight = 21; level = 1
        cellSize = minOf(width.toFloat() / mazeWidth, height.toFloat() / mazeHeight)
        startX = (width - cellSize * mazeWidth) / 2
        startY = (height - cellSize * mazeHeight) / 2
        generateMaze()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (walls.isEmpty()) return

        // Draw cells
        for (r in 0 until mazeHeight) for (c in 0 until mazeWidth) {
            val x = startX + c * cellSize; val y = startY + r * cellSize
            canvas.drawRect(x, y, x + cellSize, y + cellSize, pathPaint)
        }

        // Draw walls
        for (r in 0 until mazeHeight) for (c in 0 until mazeWidth) {
            val x = startX + c * cellSize; val y = startY + r * cellSize
            if (walls[r][c] and 1 != 0) canvas.drawLine(x, y, x + cellSize, y, wallPaint)
            if (walls[r][c] and 2 != 0) canvas.drawLine(x + cellSize, y, x + cellSize, y + cellSize, wallPaint)
            if (walls[r][c] and 4 != 0) canvas.drawLine(x, y + cellSize, x + cellSize, y + cellSize, wallPaint)
            if (walls[r][c] and 8 != 0) canvas.drawLine(x, y, x, y + cellSize, wallPaint)
        }

        // Exit
        val ex = startX + exitC * cellSize + cellSize / 2
        val ey = startY + exitR * cellSize + cellSize / 2
        canvas.drawCircle(ex, ey, cellSize * 0.35f, exitPaint)

        // Player glow
        val px = startX + playerC * cellSize + cellSize / 2
        val py = startY + playerR * cellSize + cellSize / 2
        canvas.drawCircle(px, py, cellSize * 0.5f, glowPaint)

        // Player
        canvas.drawCircle(px, py, cellSize * 0.3f, playerPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }
}
