package com.wavey.ui.assistant

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.friendwave.FriendWaveIntelligenceProviding
import com.wavey.core.friendwave.FriendWaveSupabaseConfig
import com.wavey.core.friendwave.OralAffinityQuestion
import com.wavey.core.friendwave.OralAffinityResult
import com.wavey.core.friendwave.OralAffinityTurn
import com.wavey.core.friendwave.SafetyProtectionVectorGuard
import com.wavey.core.friendwave.SafetyShieldVerdict
import com.wavey.core.friendwave.SocialAssistantResult
import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.friendwave.SupabaseSession
import com.wavey.core.friendwave.SyncIntentWaveResult
import com.wavey.core.friendwave.VisibilitySettings
import com.wavey.core.friendwave.WaveyVoiceOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class FriendWaveViewModel(
    val supabaseConfig: FriendWaveSupabaseConfig,
    val authService: SupabaseAuthProviding,
    internal val intelligenceService: FriendWaveIntelligenceProviding,
    internal val voiceEngine: AndroidVoiceEngine,
    internal val scope: CoroutineScope,
) {
    var session by mutableStateOf<SupabaseSession?>(authService.currentSession)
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

    /** Synchronizes the session produced by `WaveyAuthViewModel`. */
    fun applySession(newSession: SupabaseSession?) {
        session = newSession
        authModalOpen = false
    }

    fun signOut(onDone: () -> Unit) {
        scope.launch {
            authService.signOut()
            session = null
            onDone()
        }
    }

    fun updateOralAnswer(index: Int, text: String) {
        if (index !in oralAnswers.indices) return
        oralAnswers = oralAnswers.toMutableList().apply { this[index] = text }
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
