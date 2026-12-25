package com.wavey.ui.assistant

import com.wavey.core.friendwave.WaveyVoiceOption
import kotlinx.coroutines.launch

fun FriendWaveViewModel.speak(text: String, voiceOverride: WaveyVoiceOption = selectedVoice) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    scope.launch {
        isSpeaking = true
        val ttsRes = intelligenceService.synthesizeSpeech(
            text = clean,
            voice = voiceOverride.apiName,
            language = selectedLanguage,
        )
        val audio = ttsRes.audioBase64
        if (ttsRes.ok && !audio.isNullOrBlank()) {
            voiceEngine.playBase64Audio(
                audioBase64 = audio,
                mimeType = ttsRes.mimeType,
                onDone = { isSpeaking = false },
                onError = {
                    voiceEngine.speakNative(clean, selectedLanguage) { isSpeaking = false }
                },
            )
        } else {
            voiceEngine.speakNative(clean, selectedLanguage) { isSpeaking = false }
        }
    }
}

fun FriendWaveViewModel.stopSpeaking() {
    voiceEngine.stopSpeaking()
    isSpeaking = false
}

fun FriendWaveViewModel.previewVoice(option: WaveyVoiceOption) {
    selectedVoice = option
    val sample = when (selectedLanguage) {
        "de" -> "Hallo, ich bin Wavey mit der Stimme ${option.displayName}. Lass uns echte Treffen im Kiez finden."
        "en" -> "Hi, I'm Wavey speaking with ${option.displayName}. Let's discover real plans nearby."
        else -> "Hola, soy Wavey con la voz ${option.displayName}. Vamos a encontrar planes reales cerca de ti."
    }
    speak(sample, voiceOverride = option)
}

fun FriendWaveViewModel.startVoiceCapture(onCompletedTranscript: (String) -> Unit) {
    stopSpeaking()
    voiceStatusMessage = null
    liveTranscript = ""
    isListening = true
    voiceEngine.startListening(
        language = selectedLanguage,
        onPartial = { partial -> liveTranscript = partial },
        onFinal = { finalText ->
            isListening = false
            if (finalText.isNotBlank()) {
                liveTranscript = finalText
                onCompletedTranscript(finalText)
            } else {
                voiceStatusMessage = "No se detectó voz. Intenta de nuevo."
            }
        },
        onError = { err ->
            isListening = false
            voiceStatusMessage = err
        },
    )
}

fun FriendWaveViewModel.stopVoiceCapture() {
    voiceEngine.stopListening()
    isListening = false
}

fun FriendWaveViewModel.speakCurrentOralQuestion() {
    val step = oralStepIndex.coerceIn(0, questions.lastIndex)
    speak(questions[step].prompt)
}

fun FriendWaveViewModel.handleSpokenOralAnswer(stepIndex: Int, spokenText: String) {
    updateOralAnswer(stepIndex, spokenText)
    val question = questions.getOrNull(stepIndex) ?: return
    scope.launch {
        val res = intelligenceService.transcribeTurn(
            questionText = question.prompt,
            fallbackTranscript = spokenText,
            language = selectedLanguage,
        )
        if (res.transcript.isNotBlank()) {
            updateOralAnswer(stepIndex, res.transcript)
        }
        if (res.hostReaction.isNotBlank()) {
            lastHostReaction = res.hostReaction
            if (autoSpeakReplies) {
                speak(res.hostReaction)
            }
        }
    }
}
