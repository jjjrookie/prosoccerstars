package com.example.audio

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates crisp original procedural WAV sound effects in app cache
 * so the game ships 100% offline with zero external or copyrighted audio assets.
 */
object SoundSynthesizer {
    private const val SAMPLE_RATE = 22050

    fun writeWavToFile(file: File, samples: ShortArray) {
        val pcmBytes = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            val s = samples[i].toInt()
            pcmBytes[i * 2] = (s and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
        }
        val header = buildWavHeader(pcmBytes.size)
        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }

    fun generateUiClick(): ShortArray = synth(0.055f) { t, dur ->
        val env = exp(-t * 65f)
        val tone = sin(2f * PI.toFloat() * (760f - 280f * (t / dur)) * t)
        tone * env * 0.45f
    }

    fun generateDiscSelect(): ShortArray = synth(0.08f) { t, _ ->
        val env = exp(-t * 42f)
        val tone = sin(2f * PI.toFloat() * 520f * t) + 0.4f * sin(2f * PI.toFloat() * 1040f * t)
        tone * env * 0.40f
    }

    fun generateDiscSlide(): ShortArray = synth(0.16f) { t, dur ->
        val env = sin(PI.toFloat() * (t / dur)) * exp(-t * 10f)
        val whoosh = (Random.nextFloat() * 2f - 1f) * 0.25f + sin(2f * PI.toFloat() * (220f + 180f * t) * t) * 0.35f
        whoosh * env
    }

    fun generatePowerfulShot(): ShortArray = synth(0.22f) { t, _ ->
        val env = exp(-t * 16f)
        val punch = sin(2f * PI.toFloat() * (340f * exp(-t * 8f) + 95f) * t)
        val air = (Random.nextFloat() * 2f - 1f) * 0.35f * exp(-t * 24f)
        (punch * 0.72f + air) * env
    }

    fun generateDiscCollision(): ShortArray = synth(0.10f) { t, _ ->
        val env = exp(-t * 50f)
        val clack = sin(2f * PI.toFloat() * 680f * t) * 0.6f +
            sin(2f * PI.toFloat() * 1240f * t) * 0.35f +
            (Random.nextFloat() * 2f - 1f) * 0.18f
        clack * env * 0.65f
    }

    fun generateBallCollision(): ShortArray = synth(0.13f) { t, _ ->
        val env = exp(-t * 32f)
        val thump = sin(2f * PI.toFloat() * (190f * exp(-t * 14f) + 65f) * t)
        val snap = sin(2f * PI.toFloat() * 440f * t) * exp(-t * 55f) * 0.35f
        (thump * 0.78f + snap) * env
    }

    fun generateWallPing(): ShortArray = synth(0.11f) { t, _ ->
        val env = exp(-t * 38f)
        val ping = sin(2f * PI.toFloat() * 880f * t) * 0.5f + sin(2f * PI.toFloat() * 1320f * t) * 0.25f
        ping * env * 0.55f
    }

    fun generateGoalCheer(): ShortArray = synth(0.85f) { t, dur ->
        val env = (1f - exp(-t * 25f)) * exp(-maxOf(0f, t - 0.35f) * 3.8f)
        val chord = sin(2f * PI.toFloat() * 261.6f * t) * 0.30f +
            sin(2f * PI.toFloat() * 329.6f * t) * 0.28f +
            sin(2f * PI.toFloat() * 392.0f * t) * 0.28f +
            sin(2f * PI.toFloat() * 523.2f * t) * 0.25f
        val crowd = (Random.nextFloat() * 2f - 1f) * 0.28f * sin(PI.toFloat() * (t / dur))
        (chord * 0.68f + crowd) * env
    }

    fun generateWhistle(): ShortArray = synth(0.32f) { t, dur ->
        val env = (1f - exp(-t * 45f)) * exp(-maxOf(0f, t - 0.16f) * 14f)
        val trill = 1f + 0.04f * sin(2f * PI.toFloat() * 42f * t)
        val tone = sin(2f * PI.toFloat() * 2450f * trill * t) * 0.55f +
            sin(2f * PI.toFloat() * 2680f * trill * t) * 0.30f
        tone * env * 0.50f
    }

    fun generateTurnChange(): ShortArray = synth(0.14f) { t, _ ->
        val freq = if (t < 0.065f) 523.25f else 659.25f
        val env = exp(-(t % 0.065f) * 28f)
        sin(2f * PI.toFloat() * freq * t) * env * 0.42f
    }

    fun generateVictoryFanfare(): ShortArray = synth(0.95f) { t, _ ->
        val freq = when {
            t < 0.16f -> 523.25f
            t < 0.32f -> 659.25f
            t < 0.48f -> 783.99f
            else -> 1046.50f
        }
        val localT = when {
            t < 0.16f -> t
            t < 0.32f -> t - 0.16f
            t < 0.48f -> t - 0.32f
            else -> t - 0.48f
        }
        val decay = if (t >= 0.48f) 4.2f else 12f
        val env = (1f - exp(-localT * 60f)) * exp(-localT * decay)
        val brass = sin(2f * PI.toFloat() * freq * t) * 0.6f +
            sin(2f * PI.toFloat() * freq * 1.5f * t) * 0.25f
        brass * env * 0.58f
    }

    fun generateDefeatSting(): ShortArray = synth(0.65f) { t, _ ->
        val freq = if (t < 0.26f) 392.0f else 311.13f
        val localT = if (t < 0.26f) t else t - 0.26f
        val env = (1f - exp(-localT * 45f)) * exp(-localT * 5.2f)
        sin(2f * PI.toFloat() * freq * t) * env * 0.50f
    }

    fun generateAmbientLoop(): ShortArray = synth(2.0f) { t, dur ->
        // Seamless warm low-frequency stadium ambience pad
        val phase = 2f * PI.toFloat() * t / dur
        val pad = sin(phase * 110f) * 0.18f +
            sin(phase * 165f) * 0.12f +
            sin(phase * 220f) * 0.08f
        pad * 0.35f
    }

    private inline fun synth(durationSec: Float, generator: (t: Float, dur: Float) -> Float): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / SAMPLE_RATE
            val v = generator(t, durationSec).coerceIn(-1f, 1f)
            out[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun buildWavHeader(pcmDataSize: Int): ByteArray {
        val totalDataLen = pcmDataSize + 36
        val byteRate = SAMPLE_RATE * 2
        val baos = ByteArrayOutputStream(44)
        fun writeString(s: String) = baos.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            baos.write(v and 0xFF)
            baos.write((v shr 8) and 0xFF)
            baos.write((v shr 16) and 0xFF)
            baos.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            baos.write(v and 0xFF)
            baos.write((v shr 8) and 0xFF)
        }
        writeString("RIFF")
        writeIntLE(totalDataLen)
        writeString("WAVE")
        writeString("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeString("data")
        writeIntLE(pcmDataSize)
        return baos.toByteArray()
    }
}
