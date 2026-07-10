package com.example.ui

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.*
import java.util.Locale
import java.util.Random
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.PI

class SelahSynthEngine {
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val sampleRate = 22050 // 22.05 kHz

    fun startSound(type: String) {
        stopSound()

        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBufferSize,
            AudioTrack.MODE_STREAM
        )

        audioTrack?.play()

        synthJob = CoroutineScope(Dispatchers.Default).launch {
            val random = Random()
            val bufferSize = 2048
            val buffer = ShortArray(bufferSize)
            var sampleIndex = 0L

            var lpState = 0f
            var lpState2 = 0f

            while (isActive) {
                for (i in 0 until bufferSize) {
                    val t = sampleIndex / sampleRate.toDouble()
                    val rawNoise = random.nextFloat() * 2f - 1f

                    val sample = when (type) {
                        "Rain" -> {
                            lpState = lpState * 0.88f + rawNoise * 0.12f
                            lpState2 = lpState2 * 0.85f + lpState * 0.15f
                            lpState2 * 0.5f
                        }
                        "Ocean" -> {
                            lpState = lpState * 0.9f + rawNoise * 0.1f
                            lpState2 = lpState2 * 0.85f + lpState * 0.15f
                            
                            val angle = t * 2.0 * PI / 8.0 // 8-second swell cycle
                            val lfo = (cos(angle) + 1.0) / 2.0
                            lpState2 * lfo.toFloat() * 0.6f
                        }
                        "Breeze" -> {
                            lpState = lpState * 0.95f + rawNoise * 0.05f
                            lpState2 = lpState2 * 0.92f + lpState * 0.08f
                            
                            val slowLfo = (sin(t * 2.0 * PI / 6.0) * sin(t * 2.0 * PI / 4.0) + 1.0) / 2.0
                            val gust = 0.2f + 0.8f * slowLfo.toFloat()
                            lpState2 * gust * 0.4f
                        }
                        "Drone" -> {
                            // Deep meditative base pitch
                            val f1 = 136.1 // Om tone
                            val f2 = 204.15 // perfect fifth
                            val f3 = 272.2 // octave
                            
                            val wave = (sin(2.0 * PI * f1 * t) * 0.5 +
                                        sin(2.0 * PI * f2 * t) * 0.2 * sin(2.0 * PI * t / 8.0) +
                                        sin(2.0 * PI * f3 * t) * 0.1)
                            wave.toFloat() * 0.4f
                        }
                        else -> 0f
                    }

                    buffer[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                    sampleIndex++
                }

                audioTrack?.write(buffer, 0, bufferSize)
            }
        }
    }

    fun stopSound() {
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // ignore
        }
        audioTrack = null
    }
}

class SelahSpeechEngine(private val context: Context, private val onInit: () -> Unit = {}) {
    private var tts: TextToSpeech? = null
    var isInitialized = false
        private set
    private var pendingText: String? = null
    private var selectedVoiceName: String? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                isInitialized = true
                selectedVoiceName?.let { name ->
                    setVoice(name)
                }
                onInit()
                pendingText?.let {
                    speakNow(it)
                    pendingText = null
                }
            }
        }
    }

    fun getAvailableVoices(): List<android.speech.tts.Voice> {
        if (!isInitialized) return emptyList()
        return try {
            tts?.voices?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setVoice(voiceName: String): Boolean {
        if (!isInitialized) {
            selectedVoiceName = voiceName
            return false
        }
        return try {
            val voice = tts?.voices?.find { it.name == voiceName }
            if (voice != null) {
                tts?.setVoice(voice)
                selectedVoiceName = voiceName
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun getSelectedVoice(): android.speech.tts.Voice? {
        if (!isInitialized) return null
        return try {
            tts?.voice
        } catch (e: Exception) {
            null
        }
    }

    fun speak(text: String) {
        if (isInitialized) {
            speakNow(text)
        } else {
            pendingText = text
        }
    }

    private fun speakNow(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "SelahMornTTS")
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }

    fun shutdown() {
        tts?.shutdown()
    }
}
