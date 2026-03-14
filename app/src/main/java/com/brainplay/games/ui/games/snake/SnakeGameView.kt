package com.brainplay.games.ui.games.snake

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class SnakeGameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    interface GameCallback {
        fun onScoreChanged(score: Int)
        fun onGameOver(score: Int)
    }

    var callback: GameCallback? = null

    private val cellSize = 40f
    private var cols = 0
    private var rows = 0

    // Snake
    private val snake = mutableListOf<Point>()
    private var direction = Direction.RIGHT
    private var nextDirection = Direction.RIGHT

    // Food
    private var food = Point(0, 0)

    // Game state
    private var score = 0
    private var isRunning = false
    private var gameSpeed = 200L // ms between updates

    // Paints
    private val snakeBodyPaint = Paint().apply {
        color = Color.parseColor("#6BCB77")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val snakeHeadPaint = Paint().apply {
        color = Color.parseColor("#4CAF50")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val foodPaint = Paint().apply {
        color = Color.parseColor("#FF6584")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val gridPaint = Paint().apply {
        color = Color.parseColor("#1A2A3A")
        style = Paint.Style.FILL
    }
    private val bgPaint = Paint().apply {
        color = Color.parseColor("#0A1628")
        style = Paint.Style.FILL
    }
    private val glowPaint = Paint().apply {
        color = Color.parseColor("#336BCB77")
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(15f, BlurMaskFilter.Blur.NORMAL)
    }
    private val foodGlowPaint = Paint().apply {
        color = Color.parseColor("#33FF6584")
        style = Paint.Style.FILL
        maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
    }

    // Gesture detector
    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y

            if (abs(dx) > abs(dy)) {
                nextDirection = if (dx > 0 && direction != Direction.LEFT) Direction.RIGHT
                else if (dx < 0 && direction != Direction.RIGHT) Direction.LEFT
                else return false
            } else {
                nextDirection = if (dy > 0 && direction != Direction.UP) Direction.DOWN
                else if (dy < 0 && direction != Direction.DOWN) Direction.UP
                else return false
            }
            return true
        }

        override fun onDown(e: MotionEvent): Boolean = true
    })

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                update()
                invalidate()
                postDelayed(this, gameSpeed)
            }
        }
    }

    enum class Direction { UP, DOWN, LEFT, RIGHT }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cols = (w / cellSize).toInt()
        rows = (h / cellSize).toInt()
        initGame()
    }

    fun initGame() {
        snake.clear()
        val startX = cols / 2
        val startY = rows / 2
        snake.add(Point(startX, startY))
        snake.add(Point(startX - 1, startY))
        snake.add(Point(startX - 2, startY))
        direction = Direction.RIGHT
        nextDirection = Direction.RIGHT
        score = 0
        gameSpeed = 200L
        spawnFood()
        callback?.onScoreChanged(0)
    }

    fun startGame() {
        if (!isRunning) {
            isRunning = true
            post(updateRunnable)
        }
    }

    fun pauseGame() {
        isRunning = false
        removeCallbacks(updateRunnable)
    }

    fun resumeGame() {
        if (!isRunning) {
            isRunning = true
            post(updateRunnable)
        }
    }

    private fun spawnFood() {
        var newFood: Point
        do {
            newFood = Point(Random.nextInt(cols), Random.nextInt(rows))
        } while (snake.contains(newFood))
        food = newFood
    }

    private fun update() {
        direction = nextDirection
        val head = snake.first()
        val newHead = when (direction) {
            Direction.UP -> Point(head.x, head.y - 1)
            Direction.DOWN -> Point(head.x, head.y + 1)
            Direction.LEFT -> Point(head.x - 1, head.y)
            Direction.RIGHT -> Point(head.x + 1, head.y)
        }

        // Check wall collision
        if (newHead.x < 0 || newHead.x >= cols || newHead.y < 0 || newHead.y >= rows) {
            gameOver()
            return
        }

        // Check self collision
        if (snake.contains(newHead)) {
            gameOver()
            return
        }

        snake.add(0, newHead)

        // Check food
        if (newHead == food) {
            score += 10
            callback?.onScoreChanged(score)
            spawnFood()
            // Increase speed
            if (gameSpeed > 80) gameSpeed -= 5
        } else {
            snake.removeAt(snake.size - 1)
        }
    }

    private fun gameOver() {
        isRunning = false
        removeCallbacks(updateRunnable)
        callback?.onGameOver(score)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Grid
        for (x in 0 until cols) {
            for (y in 0 until rows) {
                if ((x + y) % 2 == 0) {
                    canvas.drawRect(
                        x * cellSize, y * cellSize,
                        (x + 1) * cellSize, (y + 1) * cellSize,
                        gridPaint
                    )
                }
            }
        }

        // Food glow
        canvas.drawCircle(
            food.x * cellSize + cellSize / 2,
            food.y * cellSize + cellSize / 2,
            cellSize * 0.8f, foodGlowPaint
        )

        // Food
        canvas.drawCircle(
            food.x * cellSize + cellSize / 2,
            food.y * cellSize + cellSize / 2,
            cellSize * 0.4f, foodPaint
        )

        // Snake glow
        for (segment in snake) {
            canvas.drawRoundRect(
                segment.x * cellSize + 1, segment.y * cellSize + 1,
                (segment.x + 1) * cellSize - 1, (segment.y + 1) * cellSize - 1,
                8f, 8f, glowPaint
            )
        }

        // Snake body
        for (i in snake.indices) {
            val paint = if (i == 0) snakeHeadPaint else snakeBodyPaint
            val segment = snake[i]
            val padding = if (i == 0) 1f else 2f
            canvas.drawRoundRect(
                segment.x * cellSize + padding, segment.y * cellSize + padding,
                (segment.x + 1) * cellSize - padding, (segment.y + 1) * cellSize - padding,
                6f, 6f, paint
            )
        }

        // Eyes on head
        if (snake.isNotEmpty()) {
            val head = snake[0]
            val eyePaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
            val pupilPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
            val cx = head.x * cellSize + cellSize / 2
            val cy = head.y * cellSize + cellSize / 2
            when (direction) {
                Direction.RIGHT -> {
                    canvas.drawCircle(cx + 8, cy - 6, 4f, eyePaint)
                    canvas.drawCircle(cx + 8, cy + 6, 4f, eyePaint)
                    canvas.drawCircle(cx + 9, cy - 6, 2f, pupilPaint)
                    canvas.drawCircle(cx + 9, cy + 6, 2f, pupilPaint)
                }
                Direction.LEFT -> {
                    canvas.drawCircle(cx - 8, cy - 6, 4f, eyePaint)
                    canvas.drawCircle(cx - 8, cy + 6, 4f, eyePaint)
                    canvas.drawCircle(cx - 9, cy - 6, 2f, pupilPaint)
                    canvas.drawCircle(cx - 9, cy + 6, 2f, pupilPaint)
                }
                Direction.UP -> {
                    canvas.drawCircle(cx - 6, cy - 8, 4f, eyePaint)
                    canvas.drawCircle(cx + 6, cy - 8, 4f, eyePaint)
                    canvas.drawCircle(cx - 6, cy - 9, 2f, pupilPaint)
                    canvas.drawCircle(cx + 6, cy - 9, 2f, pupilPaint)
                }
                Direction.DOWN -> {
                    canvas.drawCircle(cx - 6, cy + 8, 4f, eyePaint)
                    canvas.drawCircle(cx + 6, cy + 8, 4f, eyePaint)
                    canvas.drawCircle(cx - 6, cy + 9, 2f, pupilPaint)
                    canvas.drawCircle(cx + 6, cy + 9, 2f, pupilPaint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isRunning = false
        removeCallbacks(updateRunnable)
    }
}
