package com.studio49.magoosh1000word.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class TtsManager(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isSpeaking = false
    private var initCallback: ((Boolean) -> Unit)? = null

    fun initialize(onInit: (Boolean) -> Unit) {
        initCallback = onInit
        if (tts == null) {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    initCallback?.invoke(true)
                } else {
                    isInitialized = false
                    initCallback?.invoke(false)
                }
            }
        } else if (isInitialized) {
            onInit(true)
        }
    }

    fun speak(text: String, language: Locale, onComplete: (() -> Unit)? = null) {
        if (tts == null) return
        
        // If not initialized yet, wait a bit and try again
        if (!isInitialized) {
            // TTS might still be initializing, try to speak anyway
            // The TTS engine will queue it if needed
        }

        tts?.let { textToSpeech ->
            val result = textToSpeech.setLanguage(language)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                return
            }

            // Stop any current speech
            textToSpeech.stop()
            isSpeaking = true
            
            textToSpeech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // TTS started
                }

                override fun onDone(utteranceId: String?) {
                    isSpeaking = false
                    onComplete?.invoke()
                }

                override fun onError(utteranceId: String?) {
                    isSpeaking = false
                    onComplete?.invoke()
                }
            })

            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance")
        }
    }

    fun stop() {
        tts?.stop()
        isSpeaking = false
    }

    fun isCurrentlySpeaking(): Boolean = isSpeaking

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}

@Composable
fun rememberTtsManager(): TtsManager {
    val context = LocalContext.current
    val ttsManager = remember { TtsManager(context) }
    var isInitialized by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        ttsManager.initialize { initialized ->
            isInitialized = initialized
        }
        onDispose {
            ttsManager.shutdown()
        }
    }

    return ttsManager
}

