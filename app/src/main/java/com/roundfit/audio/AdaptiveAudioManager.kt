package com.roundfit.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.io.BufferedOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/** Offline-first audio: original local music, effects, and installed offline PT-BR TTS. */
class AdaptiveAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val players = arrayOf(newPlayer(), newPlayer())
    private var activeIndex = 0
    private var currentFile: File? = null
    private var fadeToken = 0
    private var musicVolume = 0.24f
    private var voiceEnabled = true
    private var effectsEnabled = true
    private var musicEnabled = true
    private var effectsVolume = 0.72f
    private var duckFactor = 1f
    private var voiceVolume = 1f
    private var ttsReady = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status != TextToSpeech.SUCCESS) return@TextToSpeech
            val language = tts?.setLanguage(Locale("pt", "BR")) ?: TextToSpeech.LANG_MISSING_DATA
            ttsReady = language == TextToSpeech.LANG_AVAILABLE || language == TextToSpeech.LANG_COUNTRY_AVAILABLE
        }.also { engine ->
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = setDucked(true)
                override fun onDone(utteranceId: String?) = setDucked(false)
                override fun onError(utteranceId: String?) = setDucked(false)
            })
        }
    }

    fun start(energy: Float) {
        val file = GeneratedAudio.ensureLoop(appContext.filesDir, energy)
        val active = players[activeIndex]
        if (currentFile == file && active.currentMediaItem != null) {
            active.volume = effectiveMusicVolume()
            active.play()
            return
        }
        if (active.currentMediaItem == null) {
            active.setMediaItem(MediaItem.fromUri(file.toURI().toString()))
            active.prepare()
            active.volume = effectiveMusicVolume()
            active.play()
            currentFile = file
        } else {
            crossfadeTo(file)
        }
    }

    fun setEnergy(energy: Float) {
        val file = currentFile ?: return
        val target = GeneratedAudio.ensureLoop(appContext.filesDir, energy)
        if (file != target && players[activeIndex].isPlaying) crossfadeTo(target)
        else players[activeIndex].volume = effectiveMusicVolume()
    }

    fun setMusicEnabled(enabled: Boolean) { musicEnabled = enabled; players[activeIndex].volume = effectiveMusicVolume() }
    fun setVoiceEnabled(enabled: Boolean) { voiceEnabled = enabled; if (!enabled) tts?.stop() }
    fun setEffectsEnabled(enabled: Boolean) { effectsEnabled = enabled }
    fun setMusicVolume(volume: Float) { musicVolume = volume.coerceIn(0f, 1f); players[activeIndex].volume = effectiveMusicVolume() }
    fun setVoiceVolume(volume: Float) { voiceVolume = volume.coerceIn(0f, 1f) }
    fun setEffectsVolume(volume: Float) { effectsVolume = volume.coerceIn(0f, 1f) }

    fun speak(text: String): Boolean {
        if (!voiceEnabled || !ttsReady || text.isBlank()) return false
        val params = android.os.Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, voiceVolume) }
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "roundfit-${SystemClock.uptimeMillis()}")
        return result == TextToSpeech.SUCCESS
    }

    fun cue(high: Boolean = false) { if (effectsEnabled) GeneratedAudio.playTone(high, effectsVolume) }

    fun pause() {
        players.forEach { it.pause() }
        tts?.stop()
        setDucked(false)
    }

    fun stop() {
        fadeToken++
        players.forEach { it.stop(); it.clearMediaItems() }
        currentFile = null
        tts?.stop()
        setDucked(false)
    }

    fun release() {
        fadeToken++
        handler.removeCallbacksAndMessages(null)
        players.forEach(ExoPlayer::release)
        tts?.shutdown()
        tts = null
    }

    private fun newPlayer(): ExoPlayer = ExoPlayer.Builder(appContext).build().apply { repeatMode = Player.REPEAT_MODE_ONE }
    private fun effectiveMusicVolume(): Float = if (musicEnabled) musicVolume * duckFactor else 0f

    private fun setDucked(ducked: Boolean) {
        duckFactor = if (ducked) 0.24f else 1f
        players[activeIndex].volume = effectiveMusicVolume()
    }

    private fun crossfadeTo(file: File) {
        val outgoingIndex = activeIndex
        val incomingIndex = 1 - activeIndex
        val outgoing = players[outgoingIndex]
        val incoming = players[incomingIndex]
        val token = ++fadeToken
        incoming.stop()
        incoming.clearMediaItems()
        incoming.setMediaItem(MediaItem.fromUri(file.toURI().toString()))
        incoming.prepare()
        incoming.volume = 0f
        incoming.play()
        val startedAt = SystemClock.uptimeMillis()
        val durationMs = 650L
        val tick = object : Runnable {
            override fun run() {
                if (token != fadeToken) return
                val progress = ((SystemClock.uptimeMillis() - startedAt).toFloat() / durationMs).coerceIn(0f, 1f)
                outgoing.volume = effectiveMusicVolume() * (1f - progress)
                incoming.volume = effectiveMusicVolume() * progress
                if (progress < 1f) handler.postDelayed(this, 32L) else {
                    outgoing.stop()
                    outgoing.clearMediaItems()
                    activeIndex = incomingIndex
                    currentFile = file
                    players[activeIndex].volume = effectiveMusicVolume()
                }
            }
        }
        handler.post(tick)
    }
}

private object GeneratedAudio {
    private const val SAMPLE_RATE = 44_100
    private const val LOOP_SECONDS = 8

    fun ensureLoop(directory: File, energy: Float): File {
        val bucket = (energy.coerceIn(0f, 1f) * 4).toInt()
        val target = File(directory, "roundfit_sport_loop_$bucket.wav")
        if (!target.exists()) writeLoop(target, bucket)
        return target
    }

    fun playTone(high: Boolean, volume: Float) {
        Thread {
            val frequency = if (high) 880.0 else 523.25
            val length = SAMPLE_RATE / 7
            val samples = ShortArray(length) { index ->
                val envelope = 1.0 - index.toDouble() / length
                (sin(2.0 * PI * frequency * index / SAMPLE_RATE) * envelope * 0.34 * volume * Short.MAX_VALUE).toInt().toShort()
            }
            val format = AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(SAMPLE_RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            val track = AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(format).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(samples.size * 2).build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(180)
            track.stop()
            track.release()
        }.start()
    }

    /** Four bars of an original deterministic sports groove: kick, snare, hats, bass, pad and arp. */
    private fun writeLoop(target: File, bucket: Int) {
        target.parentFile?.mkdirs()
        val totalSamples = SAMPLE_RATE * LOOP_SECONDS
        val root = 110.0 + bucket * 12.0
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
                val beatLength = 0.5
                val beatPosition = t % beatLength
                val barPosition = t % 2.0
                val kick = exp(-beatPosition * 18.0) * sin(2.0 * PI * (74.0 - 28.0 * beatPosition) * beatPosition) * 0.44
                val snareHit = if (abs(barPosition - 0.5) < 0.045 || abs(barPosition - 1.5) < 0.045) sin(index * 12.9898 + bucket * 17.0) * exp(-(barPosition % 0.5) * 26.0) * 0.14 else 0.0
                val hatPosition = t % 0.25
                val hat = sin(index * 91.173 + bucket * 5.0) * exp(-hatPosition * 34.0) * 0.035
                val noteIndex = (t / beatLength).toInt() % 8
                val scale = doubleArrayOf(1.0, 1.1892, 1.3348, 1.4983, 1.6818, 1.4983, 1.3348, 1.1892)[noteIndex]
                val bass = sin(2.0 * PI * root * scale * t) * 0.11
                val pad = sin(2.0 * PI * root * 0.5 * t) * 0.045 + sin(2.0 * PI * root * 0.75 * t) * 0.028
                val arp = sin(2.0 * PI * root * 2.0 * scale * t) * 0.026
                out.writeShortLE(((kick + snareHit + hat + bass + pad + arp).coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt())
            }
        }
    }

    private fun DataOutputStream.writeIntLE(value: Int) { writeByte(value and 0xFF); writeByte(value shr 8 and 0xFF); writeByte(value shr 16 and 0xFF); writeByte(value shr 24 and 0xFF) }
    private fun DataOutputStream.writeShortLE(value: Int) { writeByte(value and 0xFF); writeByte(value shr 8 and 0xFF) }
}
