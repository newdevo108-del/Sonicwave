package com.example

import android.app.Application
import com.example.audio.AudioEffectsEngine
import com.example.audio.MusicPlayerController
import com.example.data.db.SonicWaveDatabase
import com.example.data.repository.AudioPreferencesRepository
import com.example.data.repository.DemoAudioSynthesizer
import com.example.data.repository.LocalAudioScanner
import com.example.data.repository.MusicRepository

class AppContainer(application: Application) {
    val database = SonicWaveDatabase.getInstance(application)
    val prefsRepository = AudioPreferencesRepository(application)
    val localAudioScanner = LocalAudioScanner(application)
    val demoSynthesizer = DemoAudioSynthesizer(application)
    val musicRepository = MusicRepository(
        context = application,
        dao = database.musicDao(),
        scanner = localAudioScanner,
        demoSynthesizer = demoSynthesizer,
        prefs = prefsRepository
    )
    val effectsEngine = AudioEffectsEngine()
    val playerController = MusicPlayerController(application, effectsEngine)
}

class SonicWaveApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
