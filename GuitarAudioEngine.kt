package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

class GuitarAudioEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    private var droneTrack: AudioTrack? = null

    fun playMidiNote(midiPitch: Int, durationMs: Int = 520) {
        scope.launch {
            playPluckedStringSync(midiToFreq(midiPitch), durationMs)
        }
    }

    fun playMetronomeClick(accent: Boolean) {
        scope.launch {
            val freq = if (accent) 1320.0 else 880.0
            val durationMs = 45
            val numSamples = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 85.0)
                val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.1 * t)
                val sample = (wave * env * 0.55 * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = sample.toShort()
            }
            playBuffer(buffer)
        }
    }

    fun startDrone(rootPitchClass: Int) {
        stopDrone()
        scope.launch {
            val baseMidi = 36 + ((rootPitchClass + 4) % 12) + 0 // Keep comfortable bass range (C2..B2 around 36..47)
            val actualMidi = if (rootPitchClass >= 4) 36 + rootPitchClass else 48 + rootPitchClass
            val rootFreq = midiToFreq(actualMidi)
            val fifthFreq = rootFreq * 1.5
            val octaveFreq = rootFreq * 2.0

            // Generate exact seamless loop of ~2 seconds
            val cycleLength = sampleRate * 2
            val buffer = ShortArray(cycleLength)
            for (i in 0 until cycleLength) {
                val t = i.toDouble() / sampleRate
                // Smooth crossfade at boundaries
                val fadeIn = (i / 400.0).coerceAtMost(1.0)
                val fadeOut = ((cycleLength - 1 - i) / 400.0).coerceAtMost(1.0)
                val env = fadeIn * fadeOut

                val fundamental = sin(2.0 * PI * rootFreq * t) * 0.45
                val fifth = sin(2.0 * PI * fifthFreq * t) * 0.20
                val octave = sin(2.0 * PI * octaveFreq * t) * 0.15
                val warmth = sin(2.0 * PI * (rootFreq * 0.5) * t) * 0.12
                val shimmer = 0.85 + 0.15 * sin(2.0 * PI * 0.5 * t)

                val mixed = (fundamental + fifth + octave + warmth) * shimmer * env * 0.38
                buffer[i] = (mixed * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }

            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.setLoopPoints(0, buffer.size, -1)
                track.play()
                droneTrack = track
            } catch (_: Exception) {
                // Ignore audio errors on headless/restricted environments
            }
        }
    }

    fun stopDrone() {
        try {
            droneTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.stop()
                }
                it.release()
            }
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            droneTrack = null
        }
    }

    private fun playPluckedStringSync(freq: Double, durationMs: Int) {
        val numSamples = (sampleRate * durationMs) / 1000
        val delayLen = (sampleRate / freq).roundToInt().coerceAtLeast(2)
        val ring = DoubleArray(delayLen)
        val rng = Random(freq.toInt())
        // Initial warm noise burst shaped with a sine blend for mellow guitar pluck
        for (i in 0 until delayLen) {
            val noise = rng.nextDouble(-1.0, 1.0)
            val sine = sin(2.0 * PI * i / delayLen)
            ring[i] = 0.65 * noise + 0.35 * sine
        }

        val buffer = ShortArray(numSamples)
        var idx = 0
        val decay = 0.994
        val releaseSamples = (sampleRate * 0.04).toInt().coerceAtLeast(1)

        for (i in 0 until numSamples) {
            val nextIdx = (idx + 1) % delayLen
            val current = ring[idx]
            val next = ring[nextIdx]
            // Karplus-Strong two-point low-pass filter
            ring[idx] = decay * 0.5 * (current + next)

            val attackEnv = (i / 45.0).coerceAtMost(1.0)
            val releaseEnv = ((numSamples - i).toDouble() / releaseSamples).coerceIn(0.0, 1.0)
            val sample = (current * attackEnv * releaseEnv * 0.68 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
            idx = nextIdx
        }
        playBuffer(buffer)
    }

    private fun playBuffer(buffer: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.setNotificationMarkerPosition(buffer.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack?) {
                    try {
                        t?.release()
                    } catch (_: Exception) {
                    }
                }

                override fun onPeriodicNotification(t: AudioTrack?) {}
            })
            track.play()
        } catch (_: Exception) {
            // Ignore audio device errors gracefully
        }
    }

    private fun midiToFreq(midi: Int): Double =
        440.0 * 2.0.pow((midi - 69) / 12.0)

    fun release() {
        stopDrone()
    }
}
