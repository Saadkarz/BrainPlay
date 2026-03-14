package com.brainplay.games.ui.settings

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.brainplay.games.BrainPlayApp
import com.brainplay.games.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val soundManager = BrainPlayApp.instance.soundManager
        val scoreManager = BrainPlayApp.instance.scoreManager

        val btnBack = findViewById<ImageButton>(R.id.btnSettingsBack)
        val switchSound = findViewById<Switch>(R.id.switchSound)
        val switchVibration = findViewById<Switch>(R.id.switchVibration)
        val tvResetScores = findViewById<TextView>(R.id.tvResetScores)
        val tvRateApp = findViewById<TextView>(R.id.tvRateApp)

        switchSound.isChecked = soundManager.isSoundEnabled
        switchVibration.isChecked = soundManager.isVibrationEnabled

        btnBack.setOnClickListener {
            soundManager.playClick()
            finish()
        }

        switchSound.setOnCheckedChangeListener { _, isChecked ->
            soundManager.isSoundEnabled = isChecked
        }

        switchVibration.setOnCheckedChangeListener { _, isChecked ->
            soundManager.isVibrationEnabled = isChecked
        }

        tvResetScores.setOnClickListener {
            AlertDialog.Builder(this, R.style.Theme_BrainPlay)
                .setTitle(R.string.reset_scores)
                .setMessage(R.string.reset_confirm)
                .setPositiveButton(R.string.yes) { _, _ ->
                    scoreManager.resetAllScores()
                    soundManager.playSuccess()
                }
                .setNegativeButton(R.string.no, null)
                .show()
        }

        tvRateApp.setOnClickListener {
            soundManager.playClick()
            // Would open Play Store in production
        }
    }
}
