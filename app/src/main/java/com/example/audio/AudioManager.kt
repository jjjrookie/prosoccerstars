package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.core.GameSettings
import java.io.File

enum class SoundEffect {
    UI_CLICK,
    DISC_SELECT,
    DISC_SLIDE,
    POWER_SHOT,
    DISC_COLLISION,
    BALL_COLLISION,
    WALL_PING,
    GOAL_CHEER,
    WHISTLE,
    TURN_CHANGE,
    VICTORY,
    DEFEAT,
    AMBIENT_LOOP
}

class AudioManager(context: Context) {
    private val appContext = context.applicationContext
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundEffect, Int>()
    private var ambientStreamId: Int = 0
    private var currentSettings = GameSettings()
    private var released = false

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val cacheDir = File(appContext.cacheDir, "sfx_v1").apply { mkdirs() }
            val generators: Map<SoundEffect, () -> ShortArray> = mapOf(
                SoundEffect.UI_CLICK to SoundSynthesizer::generateUiClick,
                SoundEffect.DISC_SELECT to SoundSynthesizer::generateDiscSelect,
                SoundEffect.DISC_SLIDE to SoundSynthesizer::generateDiscSlide,
                SoundEffect.POWER_SHOT to SoundSynthesizer::generatePowerfulShot,
                SoundEffect.DISC_COLLISION to SoundSynthesizer::generateDiscCollision,
                SoundEffect.BALL_COLLISION to SoundSynthesizer::generateBallCollision,
                SoundEffect.WALL_PING to SoundSynthesizer::generateWallPing,
                SoundEffect.GOAL_CHEER to SoundSynthesizer::generateGoalCheer,
                SoundEffect.WHISTLE to SoundSynthesizer::generateWhistle,
                SoundEffect.TURN_CHANGE to SoundSynthesizer::generateTurnChange,
                SoundEffect.VICTORY to SoundSynthesizer::generateVictoryFanfare,
                SoundEffect.DEFEAT to SoundSynthesizer::generateDefeatSting,
                SoundEffect.AMBIENT_LOOP to SoundSynthesizer::generateAmbientLoop
            )

            generators.forEach { (effect, gen) ->
                val wav = File(cacheDir, "${effect.name.lowercase()}.wav")
                if (!wav.exists() || wav.length() < 44) {
                    SoundSynthesizer.writeWavToFile(wav, gen())
                }
                val id = pool.load(wav.absolutePath, 1)
                if (id > 0) soundIds[effect] = id
            }

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == soundIds[SoundEffect.AMBIENT_LOOP] && !released) {
                    startAmbientIfAllowed()
                }
            }
        }
    }

    fun updateSettings(settings: GameSettings) {
        currentSettings = settings
        val musicVol = effectiveMusicVolume()
        runCatching {
            if (ambientStreamId != 0) {
                soundPool?.setVolume(ambientStreamId, musicVol, musicVol)
            } else if (musicVol > 0.01f) {
                startAmbientIfAllowed()
            }
        }
    }

    private fun startAmbientIfAllowed() {
        if (released) return
        val vol = effectiveMusicVolume()
        val id = soundIds[SoundEffect.AMBIENT_LOOP] ?: return
        if (ambientStreamId == 0 && vol > 0.01f) {
            runCatching {
                ambientStreamId = soundPool?.play(id, vol, vol, 0, -1, 1.0f) ?: 0
            }
        }
    }

    fun play(effect: SoundEffect, volumeScale: Float = 1.0f, rate: Float = 1.0f) {
        if (released || currentSettings.isMuted) return
        val vol = (currentSettings.masterVolume * currentSettings.sfxVolume * volumeScale).coerceIn(0f, 1f)
        if (vol <= 0.01f) return
        val id = soundIds[effect] ?: return
        runCatching {
            soundPool?.play(id, vol, vol, 1, 0, rate.coerceIn(0.8f, 1.25f))
        }
    }

    fun onPause() {
        runCatching { soundPool?.autoPause() }
    }

    fun onResume() {
        runCatching { soundPool?.autoResume() }
    }

    fun release() {
        released = true
        runCatching {
            soundPool?.release()
            soundPool = null
        }
    }

    private fun effectiveMusicVolume(): Float =
        if (currentSettings.isMuted) 0f
        else (currentSettings.masterVolume * currentSettings.musicVolume * 0.45f).coerceIn(0f, 1f)
}
