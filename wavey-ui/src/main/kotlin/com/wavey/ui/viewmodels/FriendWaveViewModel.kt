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
import com.wavey.core.models.VisibilitySettings
import com.wavey.core.protocols.FriendWaveIntelligenceProviding
import com.wavey.core.protocols.SupabaseAuthProviding
import com.wavey.core.services.FriendWaveSupabaseConfig
import com.wavey.core.services.SafetyProtectionVectorGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class FriendWaveViewModel(
    val supabaseConfig: FriendWaveSupabaseConfig,
    private val authService: SupabaseAuthProviding,
    private val intelligenceService: FriendWaveIntelligenceProviding,
    private val scope: CoroutineScope,
) {
    var session by mutableStateOf<SupabaseSession?>(authService.currentSession)
    var isAuthLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)
    var authModalOpen by mutableStateOf(false)

    // Oral Affinity 12D Interview
    val questions: List<OralAffinityQuestion> = OralAffinityQuestion.defaultFiveQuestions
    var oralModalOpen by mutableStateOf(false)
    var oralStepIndex by mutableIntStateOf(0)
    var oralAnswers by mutableStateOf(List(questions.size) { "" })
    var isSubmittingOral by mutableStateOf(false)
    var oralResult by mutableStateOf<OralAffinityResult?>(null)

    // Social Assistant (Gespräch KI) & Safety Protection Vector Guard
    var isAssistantLoading by mutableStateOf(false)
    var lastAssistantResult by mutableStateOf<SocialAssistantResult?>(null)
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
            val result = intelligenceService.completeOralAffinityTest(turns = turns, language = "es")
            oralResult = result
            onVectorUpdated(result.toPersonalityVector5D(), result)
            isSubmittingOral = false
        }
    }

    fun evaluateSafety(rawText: String, language: String = "es"): SafetyShieldVerdict {
        val verdict = SafetyProtectionVectorGuard.evaluate(rawText, language)
        if (verdict.isBlocked) {
            activeSafetyVerdict = verdict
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
                language = "es",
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
            } else {
                lastAssistantResult = result
                onReply(result)
            }
            isAssistantLoading = false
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
}
