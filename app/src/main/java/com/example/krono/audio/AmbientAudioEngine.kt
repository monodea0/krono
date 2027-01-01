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
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Warm, ear-safe real-time ambient DSP synthesizer (zero external MP3 files).
 * Uses Paul Kellet pink noise, cascaded low-pass warmth filters, organic modulation,
 * and tanh soft-limiting to eliminate harsh high-frequency hiss.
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
        val sysMin = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)
        // Must be an even multiple of frame size (2 bytes for 16-bit mono PCM)
        val minBuf = ((sysMin.coerceAtLeast(sampleRate) + 3) / 4) * 4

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

            // Smooth pink noise (Paul Kellet) state
            var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
            var b3 = 0.0; var b4 = 0.0; var b5 = 0.0; var b6 = 0.0

            // Deep brown noise state
            var brown = 0.0
            var brownSmooth = 0.0

            // Cascaded low-pass filter states for warm, hiss-free tones
            var rainLp1 = 0.0; var rainLp2 = 0.0
            var heavyLp1 = 0.0; var heavyLp2 = 0.0
            var thunderLp1 = 0.0; var thunderLp2 = 0.0
            var thunderEnv = 0.0
            var thunderCooldown = sampleRate * 5

            var oceanLp1 = 0.0; var oceanLp2 = 0.0
            var windLp1 = 0.0; var windLp2 = 0.0
            var windSlow = 0.0

            // Soft muffled campfire crackle state
            var dropEnv = 0.0
            var popEnv = 0.0
            var popLp = 0.0

            // Fan & train state
            var fanLp = 0.0
            var trainLp = 0.0
            var trainPhase = 0.0

            // Master final warmth filter (gentle roll-off above ~3.2 kHz)
            var outLp1 = 0.0; var outLp2 = 0.0
            var sampleIndex = 0L

            while (isActive) {
                val vols = channelVolumes
                val master = masterVolume * fadeMultiplier * 0.52

                val vRain = (vols["rain"] ?: 0f).toDouble()
                val vHeavy = (vols["heavyRain"] ?: 0f).toDouble()
                val vThunder = (vols["thunder"] ?: 0f).toDouble()
                val vOcean = (vols["ocean"] ?: 0f).toDouble()
                val vWind = (vols["wind"] ?: 0f).toDouble()
                val vFire = (vols["fire"] ?: 0f).toDouble()
                val vBrown = (vols["brown"] ?: 0f).toDouble()
                val vPink = (vols["pink"] ?: 0f).toDouble()
                val vFan = (vols["fan"] ?: 0f).toDouble()
                val vTrain = (vols["train"] ?: 0f).toDouble()
                val vDrone = (vols["drone"] ?: 0f).toDouble()
                val vBin = (vols["binaural"] ?: 0f).toDouble()

                for (i in buffer.indices) {
                    val t = sampleIndex.toDouble() / sampleRate
                    val white = Random.nextDouble() * 2.0 - 1.0

                    // 1. Balanced Pink Noise (smooth -3 dB/oct)
                    b0 = 0.99886 * b0 + white * 0.0555179
                    b1 = 0.99332 * b1 + white * 0.0750759
                    b2 = 0.96900 * b2 + white * 0.1538520
                    b3 = 0.86650 * b3 + white * 0.3104856
                    b4 = 0.55000 * b4 + white * 0.5329522
                    b5 = -0.7616 * b5 - white * 0.0168980
                    val pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.09
                    b6 = white * 0.115926

                    // 2. Velvet Brown Noise (deep, warm rumble)
                    brown = (brown + 0.018 * white) / 1.018
                    brownSmooth += 0.12 * (brown - brownSmooth)
                    val brownSample = brownSmooth * 2.8

                    // 3. Soft Rain (warm double low-pass + subtle pattering drops)
                    if (vRain > 0.001 && Random.nextDouble() > 0.9972) {
                        dropEnv = (0.35 + Random.nextDouble() * 0.65)
                    }
                    dropEnv *= 0.994
                    rainLp1 += 0.16 * (pink + white * 0.18 * dropEnv - rainLp1)
                    rainLp2 += 0.22 * (rainLp1 - rainLp2)
                    val rainSample = rainLp2 * 1.15

                    // 4. Heavy Rain (rich roof-resonance rainstorm with slow density swell)
                    val stormSwell = 0.78 + 0.22 * sin(2.0 * PI * 0.08 * t)
                    heavyLp1 += 0.20 * (pink * 1.15 + brownSample * 0.25 - heavyLp1)
                    heavyLp2 += 0.26 * (heavyLp1 - heavyLp2)
                    val heavySample = heavyLp2 * stormSwell * 1.05

                    // 5. Distant Thunder (realistic rolling sub-bass bursts with long tail)
                    if (vThunder > 0.001) {
                        thunderCooldown--
                        if (thunderCooldown <= 0) {
                            thunderEnv = 0.85 + Random.nextDouble() * 0.35
                            thunderCooldown = (sampleRate * (9 + Random.nextInt(12)))
                        }
                    }
                    thunderEnv *= 0.99993
                    val rumbleMod = 0.55 + 0.45 * sin(2.0 * PI * 0.27 * t)
                    thunderLp1 += 0.018 * (brownSample * 1.6 - thunderLp1)
                    thunderLp2 += 0.025 * (thunderLp1 - thunderLp2)
                    val thunderSample = thunderLp2 * thunderEnv * rumbleMod * 1.9

                    // 6. Ocean Surf (natural ~9-second slow rolling wave cycle)
                    val waveCycle = (0.5 + 0.5 * sin(2.0 * PI * 0.11 * t - PI / 2)).pow(2.1)
                    oceanLp1 += (0.04 + 0.10 * waveCycle) * (pink - oceanLp1)
                    oceanLp2 += 0.12 * (oceanLp1 - oceanLp2)
                    val oceanSample = (oceanLp2 * 1.25 + brownSample * 0.22) * (0.28 + 0.72 * waveCycle)

                    // 7. Night Breeze (gentle breathing forest wind, low-mid swept)
                    windSlow = 0.5 + 0.5 * sin(2.0 * PI * 0.13 * t)
                    val windCutoff = 0.025 + 0.055 * windSlow
                    windLp1 += windCutoff * (pink - windLp1)
                    windLp2 += (windCutoff * 1.3) * (windLp1 - windLp2)
                    val windSample = windLp2 * (0.55 + 0.65 * windSlow)

                    // 8. Warm Campfire (hearth glow + gentle low-passed wood pops)
                    if (vFire > 0.001 && Random.nextDouble() > 0.9991) {
                        popEnv = 0.4 + Random.nextDouble() * 0.5
                    }
                    popEnv *= 0.985
                    popLp += 0.25 * (white * popEnv - popLp)
                    val fireSample = brownSample * 0.45 + popLp * 0.55

                    // 9. Bedroom Box Fan (warm steady low harmonic hum + muffled air)
                    val fanHum = sin(2.0 * PI * 62.0 * t) * 0.06 + sin(2.0 * PI * 124.0 * t) * 0.025
                    fanLp += 0.10 * (pink * 0.9 + brownSample * 0.35 - fanLp)
                    val fanSample = fanLp + fanHum

                    // 10. Night Train (soft muffled rail cadence + steady cabin rumble)
                    trainPhase = (trainPhase + 1.15 / sampleRate) % 1.0
                    val beat1 = if (trainPhase in 0.0..0.06) sin(PI * trainPhase / 0.06) else 0.0
                    val beat2 = if (trainPhase in 0.14..0.20) sin(PI * (trainPhase - 0.14) / 0.06) else 0.0
                    val clack = (beat1 + beat2 * 0.8) * 0.55
                    trainLp += 0.05 * (brownSample * (1.0 + clack) + pink * 0.22 - trainLp)
                    val trainSample = trainLp * 1.35

                    // 11. Warm Ambient Pad Drone (peaceful A2 + E3 + A3 soft breathing chord)
                    val padBreath = 0.72 + 0.28 * sin(2.0 * PI * 0.07 * t)
                    val droneSample = (
                        sin(2.0 * PI * 110.0 * t) * 0.22 +
                        sin(2.0 * PI * 164.81 * t) * 0.13 +
                        sin(2.0 * PI * 220.0 * t) * 0.07
                    ) * padBreath * 0.45

                    // 12. Theta Sleep Hum (warm low 110Hz / 114Hz 4Hz beat)
                    val thetaSample = (
                        sin(2.0 * PI * 110.0 * t) +
                        sin(2.0 * PI * 114.0 * t)
                    ) * 0.11

                    val rawMix = (
                        rainSample * vRain +
                        heavySample * vHeavy +
                        thunderSample * vThunder +
                        oceanSample * vOcean +
                        windSample * vWind +
                        fireSample * vFire +
                        brownSample * vBrown +
                        pink * vPink +
                        fanSample * vFan +
                        trainSample * vTrain +
                        droneSample * vDrone +
                        thetaSample * vBin
                    ) * master

                    // Final gentle warmth low-pass + soft tanh limiter (zero clipping or harshness)
                    outLp1 += 0.34 * (rawMix - outLp1)
                    outLp2 += 0.38 * (outLp1 - outLp2)
                    val warmOut = tanh(outLp2)

                    buffer[i] = (warmOut * Short.MAX_VALUE * 0.92).toInt().toShort()
                    sampleIndex++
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
            val notes = if (strictTimebox) listOf(392.0, 493.88, 392.0, 293.66) else listOf(392.0, 493.88, 587.33)
            val noteSamples = (sampleRate * 0.28).toInt()
            val pcm = ShortArray(noteSamples * notes.size)
            notes.forEachIndexed { idx, freq ->
                val offset = idx * noteSamples
                for (i in 0 until noteSamples) {
                    val p = i.toDouble() / noteSamples
                    val env = sin(PI * p).coerceAtLeast(0.0) * (1.0 - p * 0.45)
                    val s = sin(2.0 * PI * freq * i / sampleRate) * env * 0.28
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
