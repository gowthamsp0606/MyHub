package com.gowth.myhub.music

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.PI
import kotlin.math.sin

enum class Soundscape(val displayName: String, val subtitle: String) {
    RAIN("Calm Rain & Drizzle", "Soothing rainfall and gentle droplets"),
    BROWN_NOISE("Deep Brown Noise", "Science-backed focus and ADHD noise masking"),
    OCEAN_WAVES("Rolling Ocean Surf", "Gentle ocean waves rhythmic swell"),
    FIREPLACE("Cozy Campfire", "Warm crackling embers and fireside"),
    ALPHA_DRONE("432Hz Alpha Calm", "Harmonic meditation and deep study tone")
}

object AmbientSoundManager {

    private const val SAMPLE_RATE = 22050
    private const val BUFFER_SIZE_SAMPLES = 2048

    private var audioTrack: AudioTrack? = null
    private var playbackJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    var currentSoundscape: Soundscape = Soundscape.BROWN_NOISE
        private set

    var isPlaying: Boolean = false
        private set

    private val random = Random()
    private var lastBrown = 0f
    private var wavePhase = 0.0
    private var dronePhase1 = 0.0
    private var dronePhase2 = 0.0

    fun selectSoundscape(soundscape: Soundscape) {
        currentSoundscape = soundscape
        updateMusicManager()
    }

    fun togglePlay() {
        if (isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        if (isPlaying) return
        isPlaying = true
        startAudioTrackIfNeeded()
        updateMusicManager()
    }

    fun pause() {
        isPlaying = false
        playbackJob?.cancel()
        playbackJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (_: Exception) {}
        updateMusicManager()
    }

    fun skipNext() {
        val soundscapes = Soundscape.values()
        val nextIndex = (currentSoundscape.ordinal + 1) % soundscapes.size
        selectSoundscape(soundscapes[nextIndex])
    }

    fun skipPrevious() {
        val soundscapes = Soundscape.values()
        val prevIndex = if (currentSoundscape.ordinal - 1 < 0) soundscapes.size - 1 else currentSoundscape.ordinal - 1
        selectSoundscape(soundscapes[prevIndex])
    }

    private fun startAudioTrackIfNeeded() {
        if (audioTrack == null) {
            val minBufSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBufSize, BUFFER_SIZE_SAMPLES * 2 * 2))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }

        try {
            audioTrack?.play()
        } catch (_: Exception) {}

        playbackJob?.cancel()
        playbackJob = scope.launch {
            val pcmBuffer = ShortArray(BUFFER_SIZE_SAMPLES)

            while (isActive && isPlaying) {
                fillBuffer(pcmBuffer, currentSoundscape)
                audioTrack?.write(pcmBuffer, 0, pcmBuffer.size)
            }
        }
    }

    private fun fillBuffer(buffer: ShortArray, soundscape: Soundscape) {
        when (soundscape) {
            Soundscape.BROWN_NOISE -> {
                for (i in buffer.indices) {
                    val white = (random.nextFloat() * 2f - 1f)
                    lastBrown = (lastBrown + (0.02f * white)) / 1.02f
                    val sample = (lastBrown * 4.5f).coerceIn(-1f, 1f)
                    buffer[i] = (sample * 16000).toInt().toShort()
                }
            }
            Soundscape.RAIN -> {
                for (i in buffer.indices) {
                    val white = (random.nextFloat() * 2f - 1f)
                    lastBrown = (lastBrown + (0.08f * white)) / 1.08f
                    // subtle drops
                    val drop = if (random.nextFloat() < 0.0015f) (random.nextFloat() * 0.4f) else 0f
                    val sample = ((lastBrown * 2.2f) + drop).coerceIn(-1f, 1f)
                    buffer[i] = (sample * 14000).toInt().toShort()
                }
            }
            Soundscape.OCEAN_WAVES -> {
                val waveFrequency = 0.12 // ~8 second wave cycle
                for (i in buffer.indices) {
                    val white = (random.nextFloat() * 2f - 1f)
                    lastBrown = (lastBrown + (0.025f * white)) / 1.025f
                    wavePhase += (2.0 * PI * waveFrequency) / SAMPLE_RATE
                    if (wavePhase > 2 * PI) wavePhase -= 2 * PI
                    val waveSwell = 0.4f + 0.6f * ((sin(wavePhase).toFloat() + 1f) / 2f)
                    val sample = (lastBrown * 4f * waveSwell).coerceIn(-1f, 1f)
                    buffer[i] = (sample * 16000).toInt().toShort()
                }
            }
            Soundscape.FIREPLACE -> {
                for (i in buffer.indices) {
                    val white = (random.nextFloat() * 2f - 1f)
                    lastBrown = (lastBrown + (0.03f * white)) / 1.03f
                    // random pops and crackles
                    val crackle = if (random.nextFloat() < 0.0008f) (random.nextFloat() * 0.9f - 0.45f) else 0f
                    val sample = ((lastBrown * 2.5f) + crackle).coerceIn(-1f, 1f)
                    buffer[i] = (sample * 15000).toInt().toShort()
                }
            }
            Soundscape.ALPHA_DRONE -> {
                val f1 = 432.0
                val f2 = 436.0 // 4 Hz binaural beat difference for deep calm
                for (i in buffer.indices) {
                    dronePhase1 += (2.0 * PI * f1) / SAMPLE_RATE
                    dronePhase2 += (2.0 * PI * f2) / SAMPLE_RATE
                    if (dronePhase1 > 2 * PI) dronePhase1 -= 2 * PI
                    if (dronePhase2 > 2 * PI) dronePhase2 -= 2 * PI

                    val s1 = sin(dronePhase1).toFloat()
                    val s2 = sin(dronePhase2).toFloat()
                    val sample = (s1 * 0.5f + s2 * 0.5f) * 0.35f
                    buffer[i] = (sample * 24000).toInt().toShort()
                }
            }
        }
    }

    private fun updateMusicManager() {
        MusicManager.setTrackInfo(
            MediaTrackInfo(
                title = currentSoundscape.displayName,
                artist = currentSoundscape.subtitle,
                isPlaying = isPlaying,
                durationMs = 0L,
                positionMs = 0L,
                packageName = "com.gowth.myhub"
            )
        )
    }
}
