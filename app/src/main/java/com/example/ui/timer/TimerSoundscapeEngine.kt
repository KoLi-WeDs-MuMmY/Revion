package com.example.ui.timer

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.SoundscapeNoiseProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Lightweight procedural Android AudioTrack synthesizer for White, Pink, and Brown noise.
 * - Zero audio assets or network permissions required.
 * - Smooth amplitude ramping to prevent clicks/pops.
 * - Fully lifecycle-safe and resilient on headless/emulator sinks.
 */
class ProceduralNoisePlayer {
    @Volatile
    private var currentProfile: SoundscapeNoiseProfile = SoundscapeNoiseProfile.WHITE

    @Volatile
    private var targetVolume: Float = 0.42f

    fun updateParameters(profile: SoundscapeNoiseProfile, volume: Float) {
        currentProfile = profile
        targetVolume = volume.coerceIn(0f, 1f)
    }

    suspend fun streamLoop() = withContext(Dispatchers.Default) {
        val sampleRate = 22050
        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufBytes <= 0) return@withContext

        val chunkSamples = (minBufBytes / 2).coerceAtLeast(1024)
        val buffer = ShortArray(chunkSamples)

        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(chunkSamples * 2 * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return@withContext

        // Paul Kellet pink-noise 7-pole state + leaky brown-noise integrator
        var b0 = 0.0
        var b1 = 0.0
        var b2 = 0.0
        var b3 = 0.0
        var b4 = 0.0
        var b5 = 0.0
        var b6 = 0.0
        var brownLast = 0.0
        var smoothGain = 0.0

        try {
            audioTrack.play()
            val rng = Random(System.nanoTime())
            while (isActive) {
                val profile = currentProfile
                val desiredGain = (targetVolume * targetVolume * 0.28).coerceIn(0.0, 0.30)

                for (i in buffer.indices) {
                    smoothGain += (desiredGain - smoothGain) * 0.002
                    val white = rng.nextDouble(-1.0, 1.0)
                    val sample = when (profile) {
                        SoundscapeNoiseProfile.WHITE -> white * 0.65
                        SoundscapeNoiseProfile.PINK -> {
                            b0 = 0.99886 * b0 + white * 0.0555179
                            b1 = 0.99332 * b1 + white * 0.0750759
                            b2 = 0.96900 * b2 + white * 0.1538520
                            b3 = 0.86650 * b3 + white * 0.3104856
                            b4 = 0.55000 * b4 + white * 0.5329522
                            b5 = -0.7616 * b5 - white * 0.0168980
                            val pink = b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362
                            b6 = white * 0.115926
                            (pink * 0.11).coerceIn(-1.0, 1.0)
                        }
                        SoundscapeNoiseProfile.BROWN -> {
                            brownLast = (brownLast + (0.024 * white)) / 1.024
                            (brownLast * 3.1).coerceIn(-1.0, 1.0)
                        }
                    }
                    val pcm = (sample * smoothGain * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[i] = pcm.toShort()
                }
                val written = audioTrack.write(buffer, 0, buffer.size)
                if (written < 0) break
            }
        } catch (_: Throwable) {
            // Gracefully stop if audio sink is unavailable or cancelled
        } finally {
            runCatching {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }
}

/**
 * Composable lifecycle host binding the procedural noise engine to Timer UI state.
 * Automatically silences audio when the screen leaves foreground or is disposed.
 */
@Composable
fun TimerSoundscapeHost(
    isPlaying: Boolean,
    profile: SoundscapeNoiseProfile,
    volume: Float,
    onAutoPauseForBackground: () -> Unit = {},
) {
    val player = remember { ProceduralNoisePlayer() }
    val lifecycleOwner = LocalLifecycleOwner.current

    player.updateParameters(profile = profile, volume = volume)

    DisposableEffect(lifecycleOwner, isPlaying) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && isPlaying) {
                onAutoPauseForBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            player.streamLoop()
        }
    }
}
