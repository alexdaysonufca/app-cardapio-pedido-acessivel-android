package com.temperoarretado.ordermealsrestaurantversion1.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class AudioDescriptionPlayer(
    context: Context,
    private val onStateChanged: (activeId: String?) -> Unit = {},
    private val onUnavailable: () -> Unit = {}
) : TextToSpeech.OnInitListener {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady: Boolean = false
    private var pendingSpeak: Pair<String, String>? = null

    var activeItemId: String? = null
        private set

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            isReady = false
            return
        }
        val engine = tts ?: return
        val ptBr = Locale("pt", "BR")
        val langResult = engine.setLanguage(ptBr)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.getDefault()
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                if (utteranceId == activeItemId) {
                    notifyState(null)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == activeItemId) {
                    notifyState(null)
                }
            }
        })
        isReady = true

        pendingSpeak?.let { (id, text) ->
            pendingSpeak = null
            speakNow(id, text)
        }
    }

    fun toggle(itemId: String, descriptionText: String) {
        if (descriptionText.isBlank()) return
        if (activeItemId == itemId) {
            stop()
            return
        }
        if (!isReady) {
            if (tts == null) {
                onUnavailable()
                return
            }
            pendingSpeak = itemId to descriptionText
            return
        }
        speakNow(itemId, descriptionText)
    }

    fun stop() {
        pendingSpeak = null
        tts?.stop()
        if (activeItemId != null) {
            notifyState(null)
        }
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun speakNow(itemId: String, text: String) {
        val engine = tts
        if (engine == null) {
            onUnavailable()
            return
        }
        notifyState(itemId)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, itemId)
    }

    private fun notifyState(newActiveId: String?) {
        activeItemId = newActiveId
        mainHandler.post { onStateChanged(newActiveId) }
    }
}
