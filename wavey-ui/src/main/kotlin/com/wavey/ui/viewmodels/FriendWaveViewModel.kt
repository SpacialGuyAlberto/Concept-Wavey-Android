package com.wavey.ui.viewmodels

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.models.OralAffinityQuestion
import com.wavey.core.models.OralAffinityResult
import com.wavey.core.models.OralAffinityTurn
import com.wavey.core.models.PersonalityVector
import com.wavey.core.models.SafetyShieldVerdict
import com.wavey.core.models.SocialAssistantResult
import com.wavey.core.models.SupabaseSession
import com.wavey.core.models.SyncIntentWaveResult
import com.wavey.core.models.VisibilitySettings
import com.wavey.core.models.WaveyVoiceOption
import com.wavey.core.protocols.FriendWaveIntelligenceProviding
import com.wavey.core.protocols.SupabaseAuthProviding
import com.wavey.core.services.FriendWaveSupabaseConfig
import com.wavey.core.services.SafetyProtectionVectorGuard
import com.wavey.ui.services.AndroidVoiceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class FriendWaveViewModel(
    val supabaseConfig: FriendWaveSupabaseConfig,
    private val authService: SupabaseAuthProviding,
    private val intelligenceService: FriendWaveIntelligenceProviding,
    private val voiceEngine: AndroidVoiceEngine,
    private val scope: CoroutineScope,
) {
    var session by mutableStateOf<SupabaseSession?>(authService.currentSession)
    var isAuthLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)
    var authModalOpen by mutableStateOf(false)

    // Voice & TTS / STT State
    var selectedVoice by mutableStateOf(WaveyVoiceOption.AOEDE)
    var selectedLanguage by mutableStateOf("es")
    var voiceSelectorModalOpen by mutableStateOf(false)
    var isSpeaking by mutableStateOf(false)
    var isListening by mutableStateOf(false)
    var liveTranscript by mutableStateOf("")
    var voiceStatusMessage by mutableStateOf<String?>(null)
    var lastHostReaction by mutableStateOf<String?>(null)
    var autoSpeakReplies by mutableStateOf(true)

    // Oral Affinity 12D Interview
    val questions: List<OralAffinityQuestion> = OralAffinityQuestion.defaultFiveQuestions
    var oralModalOpen by mutableStateOf(false)
    var oralStepIndex by mutableIntStateOf(0)
    var oralAnswers by mutableStateOf(List(questions.size) { "" })
    var isSubmittingOral by mutableStateOf(false)
    var oralResult by mutableStateOf<OralAffinityResult?>(null)

    // Social Assistant (Gespräch KI), Sync Intent Wave & Safety Protection Vector Guard
    var isAssistantLoading by mutableStateOf(false)
    var lastAssistantResult by mutableStateOf<SocialAssistantResult?>(null)
    var lastIntentSync by mutableStateOf<SyncIntentWaveResult?>(null)
    var activeSafetyVerdict by mutableStateOf<SafetyShieldVerdict?>(null)

    // Free Map Visibility (up to 5.0 km, no RunPass)
    var visibilitySettings by mutableStateOf(VisibilitySettings())

    val isAuthenticated: Boolean
        get() = session != null

    val connectionSummary: String
        get() = session?.let {
            if (it.isAnonymous) "Conectado (Invitado · Supabase)" else "Conectado: ${it.email}"
        } ?: "Friend-Wave Supabase · Modo Libre"

    fun signIn(email: String, password: String, onSuccess: (String) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            authError = "Introduce email y contraseña."
            return
        }
        scope.launch {
            isAuthLoading = true
            authError = null
            runCatching { authService.signInWithPassword(email, password) }
                .onSuccess { newSession ->
                    session = newSession
                    authModalOpen = false
                    onSuccess("Sesión Supabase iniciada (${newSession.email})")
                }
                .onFailure { err ->
                    authError = err.message ?: "Error al iniciar sesión en Supabase"
                }
            isAuthLoading = false
        }
    }

    fun signUp(email: String, password: String, fullName: String, onSuccess: (String) -> Unit) {
        if (email.isBlank() || password.length < 6) {
            authError = "Usa un email válido y contraseña de al menos 6 caracteres."
            return
        }
        scope.launch {
            isAuthLoading = true
            authError = null
            runCatching { authService.signUp(email, password, fullName.ifBlank { "Wavey Explorer" }) }
                .onSuccess { newSession ->
                    session = newSession
                    authModalOpen = false
                    onSuccess("Cuenta Friend-Wave creada en Supabase")
                }
                .onFailure { err ->
                    authError = err.message ?: "No se pudo crear la cuenta"
                }
            isAuthLoading = false
        }
    }

    fun signInAnonymously(onSuccess: (String) -> Unit) {
        scope.launch {
            isAuthLoading = true
            authError = null
            runCatching { authService.signInAnonymously() }
                .onSuccess { newSession ->
                    session = newSession
                    authModalOpen = false
                    onSuccess("Sesión invitada activa en Friend-Wave Supabase")
                }
                .onFailure { err ->
                    authError = err.message ?: "Inicio anónimo no disponible"
                }
            isAuthLoading = false
        }
    }

    fun signOut(onDone: () -> Unit) {
        scope.launch {
            authService.signOut()
            session = null
            onDone()
        }
    }

    // --- Voice Engine: Gemini TTS (`tts_question`) + Native Android Fallback ---

    fun speak(text: String, voiceOverride: WaveyVoiceOption = selectedVoice) {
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

    fun stopSpeaking() {
        voiceEngine.stopSpeaking()
        isSpeaking = false
    }

    fun previewVoice(option: WaveyVoiceOption) {
        selectedVoice = option
        val sample = when (selectedLanguage) {
            "de" -> "Hallo, ich bin Wavey mit der Stimme ${option.displayName}. Lass uns echte Treffen im Kiez finden."
            "en" -> "Hi, I'm Wavey speaking with ${option.displayName}. Let's discover real plans nearby."
            else -> "Hola, soy Wavey con la voz ${option.displayName}. Vamos a encontrar planes reales cerca de ti."
        }
        speak(sample, voiceOverride = option)
    }

    // --- Live Microphone Speech Recognition (STT) ---

    fun startVoiceCapture(
        onCompletedTranscript: (String) -> Unit,
    ) {
        stopSpeaking()
        voiceStatusMessage = null
        liveTranscript = ""
        isListening = true
        voiceEngine.startListening(
            language = selectedLanguage,
            onPartial = { partial ->
                liveTranscript = partial
            },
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

    fun stopVoiceCapture() {
        voiceEngine.stopListening()
        isListening = false
    }

    // --- Oral Affinity Test (`transcribe_turn` + 12D Vector) ---

    fun updateOralAnswer(index: Int, text: String) {
        if (index !in oralAnswers.indices) return
        oralAnswers = oralAnswers.toMutableList().apply { this[index] = text }
    }

    fun speakCurrentOralQuestion() {
        val step = oralStepIndex.coerceIn(0, questions.lastIndex)
        speak(questions[step].prompt)
    }

    fun handleSpokenOralAnswer(stepIndex: Int, spokenText: String) {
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

    fun submitOralAffinityTest(
        onVectorUpdated: (PersonalityVector, OralAffinityResult) -> Unit,
    ) {
        scope.launch {
            isSubmittingOral = true
            val turns = questions.mapIndexed { idx, q ->
                OralAffinityTurn(
                    questionId = q.id,
                    question = q.prompt,
                    transcript = oralAnswers.getOrElse(idx) { "" }.ifBlank { q.placeholder },
                )
            }
            val result = intelligenceService.completeOralAffinityTest(turns = turns, language = selectedLanguage)
            oralResult = result
            onVectorUpdated(result.toPersonalityVector5D(), result)
            if (autoSpeakReplies && result.summary.isNotBlank()) {
                speak("${result.archetype}. ${result.summary}")
            }
            isSubmittingOral = false
        }
    }

    // --- Social Assistant (Gespräch KI), Sync Intent Wave & Safety Shield ---

    fun evaluateSafety(rawText: String, language: String = selectedLanguage): SafetyShieldVerdict {
        val verdict = SafetyProtectionVectorGuard.evaluate(rawText, language)
        if (verdict.isBlocked) {
            activeSafetyVerdict = verdict
            if (autoSpeakReplies) speak(verdict.message)
        }
        return verdict
    }

    fun askSocialAssistant(
        prompt: String,
        city: String,
        onReply: (SocialAssistantResult) -> Unit,
    ) {
        val verdict = evaluateSafety(prompt)
        if (verdict.isBlocked) return
        scope.launch {
            isAssistantLoading = true
            val result = intelligenceService.askSocialAssistant(
                prompt = prompt,
                language = selectedLanguage,
                city = city,
            )
            if (result.safetyBlocked) {
                activeSafetyVerdict = SafetyShieldVerdict(
                    isBlocked = true,
                    category = result.safetyCategory,
                    riskScore = 0.98,
                    isSelfHarm = result.isSelfHarm,
                    title = "Escudo de Protección activado",
                    message = result.spokenReply,
                    helplineBadge = if (result.isSelfHarm) "Línea 024 / Emergencias 112" else null,
                )
                if (autoSpeakReplies) speak(result.spokenReply)
            } else {
                lastAssistantResult = result
                onReply(result)
                if (autoSpeakReplies && result.spokenReply.isNotBlank()) {
                    speak(result.spokenReply)
                }
            }
            isAssistantLoading = false
        }
    }

    fun syncIntentWave(rawText: String, activeWaveTags: List<String>, onDone: (String) -> Unit) {
        val verdict = evaluateSafety(rawText)
        if (verdict.isBlocked) return
        scope.launch {
            val badge = activeWaveTags.firstOrNull() ?: "Vector Activo"
            val result = intelligenceService.syncIntentWave(
                rawText = rawText.ifBlank { activeWaveTags.joinToString(", ") },
                intentBadge = badge,
            )
            lastIntentSync = result
            onDone("MoodVector 12D sincronizado (${result.groupCohesionPct}% cohesión)")
        }
    }

    fun updateVisibility(
        radiusKm: Double = visibilitySettings.radiusKm,
        isInvisible: Boolean = visibilitySettings.isInvisible,
        isLiveNow: Boolean = visibilitySettings.isLiveNow,
    ) {
        val updated = VisibilitySettings(
            radiusKm = radiusKm.coerceIn(0.5, 5.0),
            isInvisible = isInvisible,
            isLiveNow = isLiveNow,
        )
        visibilitySettings = updated
        scope.launch {
            intelligenceService.syncVisibilitySettings(updated)
        }
    }

    fun release() {
        voiceEngine.release()
    }
}
