package com.example

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

object FitTrackSynth {
    private const val SAMPLE_RATE = 22050
    
    // Proper CoroutineScope replacing dangerous GlobalScope
    private val synthScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Setting initialized at startup/runtime
    var soundEnabled: Boolean = true

    // Play a single pure sine tone with optional ramp/chirp
    private fun playTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Float = 0.5f
    ) {
        if (!soundEnabled) return
        
        synthScope.launch {
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val generatedSnd = ByteArray(2 * numSamples)

            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val currentFreq = startFreq + (endFreq - startFreq) * progress
                val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / currentFreq)
                val sample = (sin(angle) * Short.MAX_VALUE * volume).toInt().toShort()
                
                // 16-bit PCM Mono
                generatedSnd[2 * i] = (sample.toInt() and 0xff).toByte()
                generatedSnd[2 * i + 1] = ((sample.toInt() shr 8) and 0xff).toByte()
            }

            try {
                val audioTrack = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(generatedSnd.size)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        generatedSnd.size,
                        AudioTrack.MODE_STATIC
                    )
                }

                audioTrack.write(generatedSnd, 0, generatedSnd.size)
                audioTrack.play()
                
                // Block coroutine thread (not main thread!) for tone length
                delay(durationMs.toLong() + 30)
                
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Sound: Tick Grave Suave (Desmarcar / Click)
    fun playLowTick() {
        playTone(110.0, 110.0, 40, volume = 0.3f)
    }

    // Sound: Chirp Ascendente (Serie Completada)
    fun playSetChirp() {
        playTone(261.63, 329.63, 150, volume = 0.4f)
    }

    // Sound: Acorde Triunfal do->mi->sol -> do alto (Todas las series de un ejercicio)
    fun playExerciseComplete() {
        synthScope.launch {
            if (!soundEnabled) return@launch
            // Sequential fast arpeggio: C4 (261.6Hz), E4 (329.6Hz), G4 (392Hz), C5 (523.2Hz)
            playTone(261.63, 261.63, 80, volume = 0.4f)
            delay(70)
            playTone(329.63, 329.63, 80, volume = 0.4f)
            delay(70)
            playTone(392.00, 392.00, 80, volume = 0.4f)
            delay(70)
            playTone(523.25, 523.25, 250, volume = 0.5f)
        }
    }

    // Sound: Fanfarria de 5 notas RPG (Guardar sesión completa)
    fun playWorkoutSavedFanfare() {
        synthScope.launch {
            if (!soundEnabled) return@launch
            val notes = listOf(261.63, 349.23, 392.00, 523.25, 659.25, 783.99)
            val durations = listOf(100, 100, 100, 120, 120, 500)
            for (i in notes.indices) {
                playTone(notes[i], notes[i], durations[i], volume = 0.5f)
                delay((durations[i] * 0.9).toLong())
            }
        }
    }

    // Sound: Fanfarria Épica de Subida de Rango (Dramatic and grandiose scale up!)
    fun playEpicRankUpFanfare() {
        synthScope.launch {
            if (!soundEnabled) return@launch
            // Double scale rising majestically!
            val notes = listOf(196.00, 220.00, 261.63, 329.63, 392.00, 523.25, 659.25, 783.99, 1046.50, 1318.51)
            val durations = listOf(80, 80, 80, 80, 80, 120, 120, 120, 150, 850)
            for (i in notes.indices) {
                playTone(notes[i], notes[i], durations[i], volume = 0.6f)
                delay((durations[i] * 0.85).toLong())
            }
        }
    }
}
