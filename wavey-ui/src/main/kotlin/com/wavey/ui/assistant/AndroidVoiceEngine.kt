package com.wavey.ui.assistant

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Base64
import java.io.File
import java.util.Locale
import java.util.UUID

/**
 * Native Android Voice Engine combining:
 * 1. Gemini TTS audio playback (base64 WAV/MP3 from Supabase `oral-affinity-test`)
 * 2. Native Android TextToSpeech fallback (offline / quota fallback)
 * 3. Native Android SpeechRecognizer (live microphone STT)
 */
class AndroidVoiceEngine(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var mediaPlayer: MediaPlayer? = null
    private var lastAudioFile: File? = null

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var pendingTts: Pair<String, String>? = null
    private var pendingTtsCallback: (() -> Unit)? = null

    private var speechRecognizer: SpeechRecognizer? = null

    private fun ensureTtsInitialized() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                val queued = pendingTts
                val cb = pendingTtsCallback
                pendingTts = null
                pendingTtsCallback = null
                if (queued != null) {
                    speakNative(queued.first, queued.second, cb ?: {})
                }
            }
        }
    }

    fun playBase64Audio(
        audioBase64: String,
        mimeType: String = "audio/wav",
        onDone: () -> Unit,
        onError: () -> Unit,
    ) {
        stopSpeaking()
        runCatching {
            val bytes = Base64.decode(audioBase64, Base64.DEFAULT)
            val ext = when {
                mimeType.contains("mp3", ignoreCase = true) || mimeType.contains("mpeg", ignoreCase = true) -> "mp3"
                mimeType.contains("ogg", ignoreCase = true) -> "ogg"
                else -> "wav"
            }
            val file = File(appContext.cacheDir, "wavey_tts_${System.currentTimeMillis()}.$ext")
            file.writeBytes(bytes)
            lastAudioFile = file

            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    mainHandler.post {
                        stopSpeaking()
                        onDone()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    mainHandler.post {
                        stopSpeaking()
                        onError()
                    }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
        }.onFailure {
            stopSpeaking()
            onError()
        }
    }

    fun speakNative(
        text: String,
        language: String = "es",
        onDone: () -> Unit = {},
    ) {
        stopSpeaking()
        ensureTtsInitialized()
        if (!ttsReady) {
            pendingTts = text to language
            pendingTtsCallback = onDone
            return
        }
        val engine = tts ?: run {
            onDone()
            return
        }
        val locale = when (language.lowercase()) {
            "de" -> Locale.GERMANY
            "en" -> Locale.US
            else -> Locale("es", "ES")
        }
        engine.language = locale
        val utteranceId = UUID.randomUUID().toString()
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) = Unit
            override fun onDone(id: String?) {
                mainHandler.post { onDone() }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                mainHandler.post { onDone() }
            }
        })
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { lastAudioFile?.delete() }
        lastAudioFile = null
        runCatching { tts?.stop() }
    }

    fun startListening(
        language: String = "es",
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        mainHandler.post {
            stopListening()
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                onError("Reconocimiento de voz no disponible en este dispositivo.")
                return@post
            }
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (text.isNotBlank()) onPartial(text)
                }

                override fun onResults(results: Bundle?) {
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    onFinal(text)
                }

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Error de audio del micrófono."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono requerido."
                        SpeechRecognizer.ERROR_NO_MATCH -> "No se escuchó voz clara. Intenta de nuevo."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tiempo de espera agotado."
                        else -> "No se pudo transcribir (código $error)."
                    }
                    onError(msg)
                }
            })

            val bcp47 = when (language.lowercase()) {
                "de" -> "de-DE"
                "en" -> "en-US"
                else -> "es-ES"
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        }
    }

    fun stopListening() {
        mainHandler.post {
            runCatching {
                speechRecognizer?.stopListening()
                speechRecognizer?.destroy()
            }
            speechRecognizer = null
        }
    }

    fun release() {
        stopSpeaking()
        stopListening()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
