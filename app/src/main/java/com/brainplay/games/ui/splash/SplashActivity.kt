package com.brainplay.games.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.brainplay.games.R
import com.brainplay.games.ui.main.MainActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val tvTitle = findViewById<TextView>(R.id.tvSplashTitle)
        val tvSubtitle = findViewById<TextView>(R.id.tvSplashSubtitle)

        // Fade in animations
        tvTitle.alpha = 0f
        tvSubtitle.alpha = 0f

        tvTitle.animate()
            .alpha(1f)
            .setDuration(800)
            .setStartDelay(300)
            .start()

        tvSubtitle.animate()
            .alpha(1f)
            .setDuration(800)
            .setStartDelay(600)
            .start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2000)
    }
}
