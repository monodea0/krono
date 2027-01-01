package com.example.krono.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin real-time ambient audio synthesizer (zero external MP3 assets).
 * Mixes rain, downpour, thunder, ocean surf, wind, campfire crackle, brown noise, and 4Hz theta hum.
 */
class AmbientAudioEngine {
    private val sampleRate = 22050
    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile private var masterVolume: Float = 0.75f
    @Volatile private var fadeMultiplier: Float = 1f
    @Volatile private var channelVolumes: Map<String, Float> = emptyMap()

    fun updateVolumes(master: Float, channels: Map<String, Float>, fade: Float = fadeMultiplier) {
        masterVolume = master.coerceIn(0f, 1f)
        channelVolumes = channels
        fadeMultiplier = fade.coerceIn(0f, 1f)
    }

    fun start(scope: CoroutineScope) {
        if (audioJob?.isActive == true) return
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 4)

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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        audioJob = scope.launch(Dispatchers.Default) {
            val buffer = ShortArray(1024)
            var brown = 0.0
            var rainLp = 0.0
            var thunderLp = 0.0
            var oceanLp = 0.0
            var phase = 0L

            while (isActive) {
                val vols = channelVolumes
                val master = masterVolume * fadeMultiplier * 0.45

                val vRain = (vols["rain"] ?: 0f).toDouble()
                val vHeavy = (vols["heavyRain"] ?: 0f).toDouble()
                val vThunder = (vols["thunder"] ?: 0f).toDouble()
                val vOcean = (vols["ocean"] ?: 0f).toDouble()
                val vWind = (vols["wind"] ?: 0f).toDouble()
                val vFire = (vols["fire"] ?: 0f).toDouble()
                val vBrown = (vols["brown"] ?: 0f).toDouble()
                val vBin = (vols["binaural"] ?: 0f).toDouble()

                for (i in buffer.indices) {
                    val t = phase.toDouble() / sampleRate
                    val white = Random.nextDouble() * 2.0 - 1.0

                    brown = (brown + 0.02 * white) / 1.02
                    val brownSample = brown * 3.0

                    rainLp += 0.18 * (white - rainLp)
                    val rainSample = (white - rainLp) * 0.45

                    val heavySample = white * 0.25 + rainLp * 0.55

                    thunderLp += 0.015 * (brownSample - thunderLp)
                    val thunderMod = 0.5 + 0.5 * sin(2.0 * PI * 0.11 * t)
                    val thunderSample = thunderLp * thunderMod * 1.4

                    oceanLp += 0.06 * (white - oceanLp)
                    val oceanMod = 0.35 + 0.65 * (0.5 + 0.5 * sin(2.0 * PI * 0.14 * t))
                    val oceanSample = oceanLp * oceanMod * 0.9

                    val windMod = 0.4 + 0.6 * (0.5 + 0.5 * sin(2.0 * PI * 0.18 * t))
                    val windSample = rainLp * windMod * 0.7

                    val crackle = if (Random.nextDouble() > 0.9985) (Random.nextDouble() * 2.0 - 1.0) * 0.85 else 0.0
                    val fireSample = brownSample * 0.35 + crackle

                    val thetaSample = (sin(2.0 * PI * 136.0 * t) + sin(2.0 * PI * 140.0 * t)) * 0.14

                    val mixed = (
                        rainSample * vRain +
                        heavySample * vHeavy +
                        thunderSample * vThunder +
                        oceanSample * vOcean +
                        windSample * vWind +
                        fireSample * vFire +
                        brownSample * vBrown +
                        thetaSample * vBin
                    ) * master

                    val clamped = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    buffer[i] = clamped
                    phase++
                }
                track.write(buffer, 0, buffer.size)
            }
        }
    }

    fun stop() {
        audioJob?.cancel()
        audioJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {}
        audioTrack = null
        fadeMultiplier = 1f
    }

    fun playChime(scope: CoroutineScope, strictTimebox: Boolean = false) {
        scope.launch(Dispatchers.Default) {
            val notes = if (strictTimebox) listOf(440.0, 554.37, 440.0, 329.63) else listOf(440.0, 554.37, 659.25)
            val noteSamples = (sampleRate * 0.22).toInt()
            val total = noteSamples * notes.size
            val pcm = ShortArray(total)
            notes.forEachIndexed { idx, freq ->
                val offset = idx * noteSamples
                for (i in 0 until noteSamples) {
                    val env = 1.0 - (i.toDouble() / noteSamples)
                    val s = sin(2.0 * PI * freq * i / sampleRate) * env * 0.35
                    pcm[offset + i] = (s * Short.MAX_VALUE).toInt().toShort()
                }
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
        }
    }
}
