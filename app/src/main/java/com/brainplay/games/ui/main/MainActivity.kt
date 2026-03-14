package com.brainplay.games.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.brainplay.games.BrainPlayApp
import com.brainplay.games.R
import com.brainplay.games.data.GameInfo
import com.brainplay.games.ui.games.sudoku.SudokuActivity
import com.brainplay.games.ui.games.snake.SnakeActivity
import com.brainplay.games.ui.games.memorymatch.MemoryMatchActivity
import com.brainplay.games.ui.games.blockpuzzle.BlockPuzzleActivity
import com.brainplay.games.ui.games.game2048.Game2048Activity
import com.brainplay.games.ui.games.tictactoe.TicTacToeActivity
import com.brainplay.games.ui.games.maze.MazeActivity
import com.brainplay.games.ui.games.reaction.ReactionActivity
import com.brainplay.games.ui.games.colortap.ColorTapActivity
import com.brainplay.games.ui.games.whackamole.WhackAMoleActivity
import com.brainplay.games.ui.games.numbermemory.NumberMemoryActivity
import com.brainplay.games.ui.settings.SettingsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GameGridAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.rvGames)
        val btnSettings = findViewById<ImageButton>(R.id.btnSettings)

        btnSettings.setOnClickListener {
            BrainPlayApp.instance.soundManager.playClick()
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        setupGameGrid()
    }

    private fun setupGameGrid() {
        val games = listOf(
            GameInfo("sudoku", "Sudoku", "Puzzle", R.color.category_puzzle, "🔢", SudokuActivity::class.java),
            GameInfo("snake", "Snake", "Arcade", R.color.category_arcade, "🐍", SnakeActivity::class.java),
            GameInfo("memory_match", "Memory Match", "Memory", R.color.category_memory, "🃏", MemoryMatchActivity::class.java),
            GameInfo("block_puzzle", "Block Puzzle", "Puzzle", R.color.category_puzzle, "🧱", BlockPuzzleActivity::class.java),
            GameInfo("game_2048", "2048", "Puzzle", R.color.category_puzzle, "🔥", Game2048Activity::class.java),
            GameInfo("tic_tac_toe", "Tic Tac Toe", "Strategy", R.color.category_strategy, "❌", TicTacToeActivity::class.java),
            GameInfo("maze", "Maze Escape", "Logic", R.color.category_logic, "🏃", MazeActivity::class.java),
            GameInfo("reaction", "Reaction Test", "Arcade", R.color.category_arcade, "⚡", ReactionActivity::class.java),
            GameInfo("color_tap", "Color Tap", "Skill", R.color.category_skill, "🎨", ColorTapActivity::class.java),
            GameInfo("whack_a_mole", "Whack-a-Mole", "Arcade", R.color.category_arcade, "🔨", WhackAMoleActivity::class.java),
            GameInfo("number_memory", "Number Memory", "Memory", R.color.category_memory, "🧠", NumberMemoryActivity::class.java)
        )

        adapter = GameGridAdapter(games) { gameInfo ->
            BrainPlayApp.instance.soundManager.playClick()
            startActivity(Intent(this, gameInfo.activityClass))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter
    }
}
