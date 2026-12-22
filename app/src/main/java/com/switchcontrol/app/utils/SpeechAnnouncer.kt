package com.switchcontrol.app.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Optional spoken labels for the in-app scanner ("audio guidance"). Uses the
 * platform TextToSpeech engine; when none is installed it stays silent instead
 * of failing.
 */
class SpeechAnnouncer(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null
    private var released = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                runCatching { tts?.language = Locale.getDefault() }
                pending?.let { text ->
                    pending = null
                    speak(text)
                }
            }
        }
    }

    fun speak(text: String, interrupt: Boolean = true) {
        if (released || text.isBlank()) return
        if (!ready) {
            pending = text
            return
        }
        runCatching {
            tts?.speak(
                text,
                if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                "switchcontrol-${text.hashCode()}"
            )
        }
    }

    fun release() {
        released = true
        pending = null
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
    }
}
