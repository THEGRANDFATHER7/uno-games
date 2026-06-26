package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundEffects {
    private const val SAMPLE_RATE = 22050

    fun playNote(frequency: Double, durationMs: Int, volume: Float = 0.5f, isSquare: Boolean = false) {
        GlobalScope.launch(Dispatchers.Default) {
            try {
                val numSamples = (durationMs * SAMPLE_RATE / 1000)
                val buffer = FloatArray(numSamples)
                
                // Synthesize sine or square wave with a cartoonish envelope (decay)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val rawSample = if (isSquare) {
                        if (sin(2.0 * Math.PI * frequency * t) >= 0) 1.0 else -1.0
                    } else {
                        sin(2.0 * Math.PI * frequency * t)
                    }
                    
                    // Simple linear decay to prevent clicking pops
                    val decay = if (i > numSamples * 0.8) {
                        ((numSamples - i).toFloat() / (numSamples * 0.2f))
                    } else if (i < numSamples * 0.1) {
                        (i.toFloat() / (numSamples * 0.1f))
                    } else {
                        1.0f
                    }
                    
                    buffer[i] = (rawSample * volume * decay).toFloat()
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 4)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size, AudioTrack.WRITE_NON_BLOCKING)
                audioTrack.play()
                
                // Wait for playback to complete before releasing
                kotlinx.coroutines.delay(durationMs.toLong() + 50)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Play a short cartoon "pop/boing" when card is played
    fun playCardPlay() {
        GlobalScope.launch(Dispatchers.Default) {
            try {
                val durationMs = 120
                val numSamples = (durationMs * SAMPLE_RATE / 1000)
                val buffer = FloatArray(numSamples)
                
                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    // Slide frequency from 300Hz to 650Hz
                    val freq = 300.0 + (350.0 * progress)
                    val t = i.toDouble() / SAMPLE_RATE
                    val sample = sin(2.0 * Math.PI * freq * t)
                    
                    val decay = if (i > numSamples * 0.7) {
                        ((numSamples - i).toFloat() / (numSamples * 0.3f))
                    } else {
                        1.0f
                    }
                    buffer[i] = (sample * 0.35f * decay).toFloat()
                }
                
                playBuffer(buffer)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Done UNO Fanfare music melody
    fun playUnoMelody() {
        GlobalScope.launch(Dispatchers.Default) {
            // High-tempo cartoon victory tune (C major arpeggio to C6 with accent notes)
            val notes = listOf(523.25, 659.25, 783.99, 1046.50, 1174.66, 1318.51) // C5, E5, G5, C6, D6, E6
            val durations = listOf(140, 140, 140, 180, 100, 400)
            for (idx in notes.indices) {
                playNote(notes[idx], durations[idx], volume = 0.4f, isSquare = idx % 2 == 1)
                kotlinx.coroutines.delay(durations[idx].toLong() - 20)
            }
        }
    }

    private fun playBuffer(buffer: FloatArray) {
        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 4)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size, AudioTrack.WRITE_NON_BLOCKING)
            audioTrack.play()
            
            GlobalScope.launch {
                kotlinx.coroutines.delay((buffer.size * 1000L / SAMPLE_RATE) + 100)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
