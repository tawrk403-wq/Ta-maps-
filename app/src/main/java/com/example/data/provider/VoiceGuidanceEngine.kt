package com.example.data.provider

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceGuidanceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private val mainHandler = Handler(Looper.getMainLooper())

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                isReady = status == TextToSpeech.SUCCESS
            }
        }
    }

    fun speak(
        text: String,
        languageCode: String = "en",
        volume: Float = 1.0f,
    ) {
        val engine = tts ?: return
        if (!isReady || text.isBlank()) return

        runCatching {
            val locale = if (languageCode == "ur") Locale("ur", "PK") else Locale.US
            val support = engine.isLanguageAvailable(locale)
            engine.language = if (support >= TextToSpeech.LANG_AVAILABLE) locale else Locale.US

            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "ta_maps_nav_${System.currentTimeMillis()}")
        }
    }

    fun playWarningBuzzer(volume: Float = 0.85f) {
        playToneSafe(ToneGenerator.TONE_PROP_BEEP2, 360, volume)
    }

    fun playShortcutChime(volume: Float = 0.8f) {
        playToneSafe(ToneGenerator.TONE_PROP_ACK, 240, volume)
    }

    private fun playToneSafe(toneType: Int, durationMs: Int, volume: Float) {
        runCatching {
            val pct = (volume.coerceIn(0.1f, 1.0f) * 100).toInt()
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, pct)
            tg.startTone(toneType, durationMs)
            mainHandler.postDelayed({ runCatching { tg.release() } }, durationMs + 80L)
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
