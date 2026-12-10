package com.tavernroulette.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes 16-bit PCM WAV effects procedurally and loads them into SoundPool
 * so every sound effect works out-of-the-box with zero external audio files.
 */
class ProceduralAudioEngine(private val context: Context) {

    private val sampleRate = 22050
    private val soundPool: SoundPool
    private var tickId = 0
    private var emptyClickId = 0
    private var shotBlastId = 0
    private var glassClinkId = 0
    private var fanfareId = 0
    private var heartbeatId = 0

    @Volatile
    var isEnabled: Boolean = true

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        loadSynthesizedSounds()
    }

    private fun loadSynthesizedSounds() {
        val dir = File(context.cacheDir, "sfx").apply { mkdirs() }
        tickId = loadWav(File(dir, "tick.wav"), synthesizeTick())
        emptyClickId = loadWav(File(dir, "empty_click.wav"), synthesizeEmptyClick())
        shotBlastId = loadWav(File(dir, "shot_blast.wav"), synthesizeShotBlast())
        glassClinkId = loadWav(File(dir, "glass_clink.wav"), synthesizeGlassClink())
        fanfareId = loadWav(File(dir, "fanfare.wav"), synthesizeFanfare())
        heartbeatId = loadWav(File(dir, "heartbeat.wav"), synthesizeHeartbeat())
    }

    private fun loadWav(file: File, pcm: ShortArray): Int {
        if (!file.exists()) {
            FileOutputStream(file).use { it.write(encodeWav(pcm)) }
        }
        return soundPool.load(file.absolutePath, 1)
    }

    fun playTick(volume: Float = 0.55f) = play(tickId, volume)
    fun playEmptyClick() = play(emptyClickId, 0.85f)
    fun playShotBlast() = play(shotBlastId, 1.0f)
    fun playGlassClink() = play(glassClinkId, 0.9f)
    fun playFanfare() = play(fanfareId, 0.85f)
    fun playHeartbeat(intensity: Float = 0.7f) = play(heartbeatId, intensity.coerceIn(0.2f, 1.0f))

    private fun play(soundId: Int, volume: Float) {
        if (!isEnabled || soundId == 0) return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }

    private fun synthesizeTick(): ShortArray {
        val count = (sampleRate * 0.035).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 140.0)
            val sig = sin(2 * PI * 1400.0 * t) * 0.6 + sin(2 * PI * 3200.0 * t) * 0.4
            (sig * env * 18000).toInt().toShort()
        }
    }

    private fun synthesizeEmptyClick(): ShortArray {
        val count = (sampleRate * 0.09).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 65.0)
            val snap = sin(2 * PI * 980.0 * t) * 0.5 + sin(2 * PI * 2450.0 * t) * 0.35
            val noise = (Random.nextDouble() * 2 - 1) * 0.25 * exp(-t * 120.0)
            ((snap * env + noise) * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeShotBlast(): ShortArray {
        val count = (sampleRate * 0.42).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val boomEnv = exp(-t * 10.0)
            val punchFreq = 160.0 * exp(-t * 14.0) + 45.0
            val punch = sin(2 * PI * punchFreq * t) * boomEnv * 0.75
            val crackle = (Random.nextDouble() * 2 - 1) * exp(-t * 18.0) * 0.55
            ((punch + crackle) * 30000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeGlassClink(): ShortArray {
        val count = (sampleRate * 0.35).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 11.0)
            val f1 = sin(2 * PI * 2180.0 * t) * 0.5
            val f2 = sin(2 * PI * 3270.0 * t) * 0.35
            val f3 = sin(2 * PI * 4420.0 * t) * 0.2
            ((f1 + f2 + f3) * env * 24000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeFanfare(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val noteDur = 0.11
        val total = (sampleRate * (notes.size * noteDur + 0.15)).toInt()
        return ShortArray(total) { i ->
            val t = i.toDouble() / sampleRate
            val idx = (t / noteDur).toInt().coerceAtMost(notes.lastIndex)
            val localT = t - idx * noteDur
            val env = exp(-localT * 8.0)
            val freq = notes[idx]
            val sig = sin(2 * PI * freq * localT) * 0.65 + sin(2 * PI * freq * 1.5 * localT) * 0.2
            (sig * env * 20000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeHeartbeat(): ShortArray {
        val count = (sampleRate * 0.12).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 32.0)
            val sig = sin(2 * PI * 68.0 * t)
            (sig * env * 26000).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun encodeWav(samples: ShortArray): ByteArray {
        val byteData = ByteArray(samples.size * 2)
        for (i in samples.indices) {
            val s = samples[i].toInt()
            byteData[i * 2] = (s and 0xFF).toByte()
            byteData[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
        }
        val out = ByteArrayOutputStream(44 + byteData.size)
        val totalDataLen = byteData.size + 36
        val byteRate = sampleRate * 2

        out.write("RIFF".toByteArray())
        out.write(intToLittleEndian(totalDataLen))
        out.write("WAVE".toByteArray())
        out.write("fmt ".toByteArray())
        out.write(intToLittleEndian(16))
        out.write(shortToLittleEndian(1))
        out.write(shortToLittleEndian(1))
        out.write(intToLittleEndian(sampleRate))
        out.write(intToLittleEndian(byteRate))
        out.write(shortToLittleEndian(2))
        out.write(shortToLittleEndian(16))
        out.write("data".toByteArray())
        out.write(intToLittleEndian(byteData.size))
        out.write(byteData)
        return out.toByteArray()
    }

    private fun intToLittleEndian(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte(),
        ((v shr 16) and 0xFF).toByte(),
        ((v shr 24) and 0xFF).toByte()
    )

    private fun shortToLittleEndian(v: Int): ByteArray = byteArrayOf(
        (v and 0xFF).toByte(),
        ((v shr 8) and 0xFF).toByte()
    )
}
