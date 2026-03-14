package com.brainplay.games

import android.app.Application
import com.brainplay.games.utils.SoundManager
import com.brainplay.games.utils.ScoreManager

class BrainPlayApp : Application() {

    lateinit var soundManager: SoundManager
    lateinit var scoreManager: ScoreManager

    override fun onCreate() {
        super.onCreate()
        instance = this
        soundManager = SoundManager(this)
        scoreManager = ScoreManager(this)
    }

    companion object {
        lateinit var instance: BrainPlayApp
            private set
    }
}
