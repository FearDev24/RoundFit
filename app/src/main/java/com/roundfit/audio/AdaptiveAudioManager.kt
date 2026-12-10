package com.roundfit.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.io.BufferedOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin

class AdaptiveAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val player = ExoPlayer.Builder(appContext).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }

    fun start(energy: Float) {
        val file = GeneratedAudio.ensureLoop(appContext.filesDir, energy)
        player.setMediaItem(MediaItem.fromUri(file.toURI().toString()))
        player.volume = 0.18f
        player.prepare()
        player.play()
    }

    fun setEnergy(energy: Float) {
        player.volume = (0.10f + energy.coerceIn(0f, 1f) * 0.18f)
    }

    fun cue(high: Boolean = false) {
        GeneratedAudio.playTone(high)
    }

    fun pause() {
        player.pause()
    }

    fun stop() {
        player.stop()
        player.clearMediaItems()
    }

    fun release() {
        player.release()
    }
}

private object GeneratedAudio {
    private const val SAMPLE_RATE = 44_100
    private const val LOOP_SECONDS = 8

    fun ensureLoop(directory: File, energy: Float): File {
        val bucket = (energy.coerceIn(0f, 1f) * 4).toInt()
        val target = File(directory, "roundfit_ambient_$bucket.wav")
        if (!target.exists()) writeLoop(target, bucket)
        return target
    }

    fun playTone(high: Boolean) {
        Thread {
            val frequency = if (high) 880.0 else 523.25
            val length = SAMPLE_RATE / 7
            val samples = ShortArray(length) { index ->
                val envelope = 1.0 - index.toDouble() / length
                (sin(2.0 * PI * frequency * index / SAMPLE_RATE) * envelope * 0.34 * Short.MAX_VALUE).toInt().toShort()
            }
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(180)
            track.stop()
            track.release()
        }.start()
    }

    private fun writeLoop(target: File, bucket: Int) {
        target.parentFile?.mkdirs()
        val base = 110.0 + bucket * 22.0
        val totalSamples = SAMPLE_RATE * LOOP_SECONDS
        DataOutputStream(BufferedOutputStream(FileOutputStream(target))).use { out ->
            out.writeBytes("RIFF")
            out.writeIntLE(36 + totalSamples * 2)
            out.writeBytes("WAVE")
            out.writeBytes("fmt ")
            out.writeIntLE(16)
            out.writeShortLE(1)
            out.writeShortLE(1)
            out.writeIntLE(SAMPLE_RATE)
            out.writeIntLE(SAMPLE_RATE * 2)
            out.writeShortLE(2)
            out.writeShortLE(16)
            out.writeBytes("data")
            out.writeIntLE(totalSamples * 2)
            repeat(totalSamples) { index ->
                val t = index.toDouble() / SAMPLE_RATE
                val beat = (sin(2.0 * PI * (base / 2.0) * t) * 0.12) +
                    (sin(2.0 * PI * base * t) * 0.08) +
                    (sin(2.0 * PI * (base * 2.0) * t) * (0.02 + bucket * 0.006))
                val fade = minOf(1.0, t * 4.0, (LOOP_SECONDS - t) * 4.0)
                out.writeShortLE((beat * fade * Short.MAX_VALUE).toInt())
            }
        }
    }

    private fun DataOutputStream.writeIntLE(value: Int) {
        writeByte(value and 0xFF)
        writeByte(value shr 8 and 0xFF)
        writeByte(value shr 16 and 0xFF)
        writeByte(value shr 24 and 0xFF)
    }

    private fun DataOutputStream.writeShortLE(value: Int) {
        writeByte(value and 0xFF)
        writeByte(value shr 8 and 0xFF)
    }
}

