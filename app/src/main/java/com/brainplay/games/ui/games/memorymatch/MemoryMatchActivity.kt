package com.brainplay.games.ui.games.memorymatch

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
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

class MemoryMatchActivity : BaseGameActivity() {
    override val gameId = ScoreManager.MEMORY_MATCH
    override val gameName = "Memory Match"

    private lateinit var gridLayout: GridLayout
    private var gridSize = 4
    private var cards = mutableListOf<String>()
    private var cardButtons = mutableListOf<TextView>()
    private var flippedCards = mutableListOf<Int>()
    private var matchedPairs = 0
    private var totalPairs = 0
    private var moves = 0
    private var isProcessing = false
    private val handler = Handler(Looper.getMainLooper())

    private val emojis = listOf("🎮", "🎲", "🎯", "🎪", "🎭", "🎨", "🎬", "🎤",
        "🎵", "🎷", "🎸", "🎹", "🎺", "🎻", "🏀", "⚽",
        "🏈", "🎾", "🏐", "🎳", "🚀", "🌟", "💎", "🔥",
        "❄️", "🌈", "🦄", "🐉", "🌺", "🍕", "🍩", "🎂")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSizeSelection()
    }

    private fun showSizeSelection() {
        val selectionLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Select Grid Size"
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        selectionLayout.addView(title)

        listOf(4 to "4×4 (Easy)", 6 to "6×6 (Medium)").forEach { (size, label) ->
            val btn = Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(ContextCompat.getColor(context, R.color.white))
                setBackgroundResource(R.drawable.btn_primary)
                setPadding(32, 16, 32, 16)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                layoutParams = params
                setOnClickListener {
                    gridSize = size
                    gameContainer.removeAllViews()
                    setupGame()
                }
            }
            selectionLayout.addView(btn)
        }

        gameContainer.addView(selectionLayout)
    }

    private fun setupGame() {
        totalPairs = (gridSize * gridSize) / 2
        matchedPairs = 0
        moves = 0
        flippedCards.clear()
        isProcessing = false

        // Create card pairs
        val selectedEmojis = emojis.shuffled().take(totalPairs)
        cards = (selectedEmojis + selectedEmojis).shuffled().toMutableList()
        cardButtons.clear()

        gridLayout = GridLayout(this).apply {
            columnCount = gridSize
            rowCount = gridSize
            setPadding(16, 16, 16, 16)
        }

        val screenWidth = resources.displayMetrics.widthPixels
        val cardSize = (screenWidth - 64) / gridSize

        for (i in 0 until gridSize * gridSize) {
            val card = TextView(this).apply {
                width = cardSize - 8
                height = cardSize - 8
                gravity = Gravity.CENTER
                textSize = if (gridSize <= 4) 28f else 20f
                text = "?"
                setTextColor(ContextCompat.getColor(context, R.color.primary))
                setBackgroundResource(R.drawable.bg_surface_card)
                val params = GridLayout.LayoutParams().apply {
                    setMargins(4, 4, 4, 4)
                }
                layoutParams = params
                setOnClickListener { onCardClick(i) }
            }
            cardButtons.add(card)
            gridLayout.addView(card)
        }

        gameContainer.addView(gridLayout)
        updateScore(0)
    }

    private fun onCardClick(index: Int) {
        if (isProcessing || flippedCards.contains(index) || cardButtons[index].tag == "matched") return

        soundManager.playClick()
        flipCard(index, true)
        flippedCards.add(index)

        if (flippedCards.size == 2) {
            moves++
            isProcessing = true
            val first = flippedCards[0]
            val second = flippedCards[1]

            if (cards[first] == cards[second]) {
                // Match found
                handler.postDelayed({
                    cardButtons[first].tag = "matched"
                    cardButtons[second].tag = "matched"
                    cardButtons[first].alpha = 0.6f
                    cardButtons[second].alpha = 0.6f
                    matchedPairs++
                    addScore(10)
                    soundManager.playSuccess()
                    flippedCards.clear()
                    isProcessing = false

                    if (matchedPairs >= totalPairs) {
                        showGameOver()
                    }
                }, 500)
            } else {
                // No match
                handler.postDelayed({
                    flipCard(first, false)
                    flipCard(second, false)
                    flippedCards.clear()
                    isProcessing = false
                }, 1000)
            }
        }
    }

    private fun flipCard(index: Int, reveal: Boolean) {
        val card = cardButtons[index]
        val flipOut = ObjectAnimator.ofFloat(card, "scaleX", 1f, 0f).setDuration(150)
        val flipIn = ObjectAnimator.ofFloat(card, "scaleX", 0f, 1f).setDuration(150)

        flipOut.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                card.text = if (reveal) cards[index] else "?"
                card.setTextColor(ContextCompat.getColor(this@MemoryMatchActivity,
                    if (reveal) R.color.text_primary else R.color.primary))
            }
        })

        AnimatorSet().apply {
            playSequentially(flipOut, flipIn)
            start()
        }
    }

    override fun onRestartGame() {
        gameContainer.removeAllViews()
        showSizeSelection()
    }
}
