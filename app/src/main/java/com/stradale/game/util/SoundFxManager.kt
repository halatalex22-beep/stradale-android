package com.stradale.game.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes lightweight, crisp, zero-asset game sound effects using Android AudioTrack.
 * Safe against audio hardware unavailability (never throws).
 */
object SoundFxManager {
    private const val SAMPLE_RATE = 22050

    @Volatile
    var enabled: Boolean = true

    fun playCashRegister() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(1318.5, 70, 0.28),  // E6
                ToneSpec(1760.0, 140, 0.32)  // A6 (cha-ching!)
            )
        )
    }

    fun playRewardFanfare() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(523.25, 75, 0.25),  // C5
                ToneSpec(659.25, 75, 0.26),  // E5
                ToneSpec(783.99, 85, 0.28),  // G5
                ToneSpec(1046.5, 190, 0.30)  // C6
            )
        )
    }

    fun playChatPing() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(880.0, 55, 0.20),
                ToneSpec(1174.66, 95, 0.22)
            )
        )
    }

    fun playBankStamp() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(330.0, 60, 0.28),
                ToneSpec(660.0, 110, 0.26)
            )
        )
    }

    fun playBidTick() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(740.0, 45, 0.22)
            )
        )
    }

    fun playEngineRev() {
        if (!enabled) return
        thread(isDaemon = true, name = "stradale-sfx-rev") {
            runCatching {
                val durationMs = 340
                val totalSamples = (SAMPLE_RATE * durationMs) / 1000
                val pcm = ShortArray(totalSamples)
                var phase = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / totalSamples
                    val freq = 95.0 + 210.0 * sin(t * PI) // low rumble -> rev up -> drop
                    val env = sin(t * PI).coerceIn(0.0, 1.0)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val wave = 0.65 * sin(phase) + 0.35 * sin(phase * 2.0)
                    pcm[i] = (wave * env * 0.26 * Short.MAX_VALUE).toInt().toShort()
                }
                playPcm(pcm)
            }
        }
    }

    private data class ToneSpec(val freqHz: Double, val durationMs: Int, val gain: Double)

    private fun playSequence(tones: List<ToneSpec>) {
        thread(isDaemon = true, name = "stradale-sfx") {
            runCatching {
                val totalSamples = tones.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (tone in tones) {
                    val count = (SAMPLE_RATE * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (progress * 18.0).coerceAtMost(1.0)
                        val decay = exp(-progress * 3.8)
                        val sample = sin(2.0 * PI * tone.freqHz * t) * attack * decay * tone.gain
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                playPcm(pcm)
            }
        }
    }

    private fun playPcm(pcm: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufBytes = maxOf(minBuf, pcm.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L) / SAMPLE_RATE + 40L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
