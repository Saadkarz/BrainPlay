package com.brainplay.games.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.brainplay.games.R
import com.brainplay.games.data.GameInfo

class GameGridAdapter(
    private val games: List<GameInfo>,
    private val onGameClick: (GameInfo) -> Unit
) : RecyclerView.Adapter<GameGridAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardContainer: LinearLayout = view.findViewById(R.id.cardContainer)
        val tvIcon: TextView = view.findViewById(R.id.tvGameIcon)
        val tvName: TextView = view.findViewById(R.id.tvGameName)
        val tvCategory: TextView = view.findViewById(R.id.tvGameCategory)

        val btnPlay: View = view.findViewById(R.id.btnPlay)
        val btnSettings: View = view.findViewById(R.id.btnCardSettings)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = games[position]
        holder.tvIcon.text = game.iconEmoji
        holder.tvName.text = game.name
        holder.tvCategory.text = game.category


        // Animate card entrance
        holder.itemView.alpha = 0f
        holder.itemView.translationY = 50f
        holder.itemView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(300)
            .setStartDelay((position * 50).toLong())
            .start()

        holder.cardContainer.setOnClickListener {
            com.brainplay.games.BrainPlayApp.instance.soundManager.playClick()
            onGameClick(game)
        }

        holder.btnPlay.setOnClickListener {
            com.brainplay.games.BrainPlayApp.instance.soundManager.playClick()
            onGameClick(game)
        }

        holder.btnSettings.setOnClickListener {
            com.brainplay.games.BrainPlayApp.instance.soundManager.playClick()
            // In a real app, this might show game-specific options. 
            // For now, let's just trigger the same action or a toast.
            android.widget.Toast.makeText(holder.itemView.context, "Settings for ${game.name}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = games.size
}
