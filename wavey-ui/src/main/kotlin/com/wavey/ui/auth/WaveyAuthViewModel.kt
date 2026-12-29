package com.wavey.ui.auth

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.auth.AuthFormValidator
import com.wavey.core.auth.AuthMode
import com.wavey.core.data.DatabaseClientError
import com.wavey.core.friendwave.FriendWaveSupabaseConfig
import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.friendwave.SupabaseAuthService
import com.wavey.core.friendwave.SupabaseSession
import com.wavey.ui.navigation.WaveyDebugLog
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Top-level stage of the account flow. */
enum class AuthStage { ACCOUNT, CONNECTION, DISCOVER }

data class WaveyAuthUiState(
    val isDark: Boolean = true,
    val isPaused: Boolean = false,
    val stage: AuthStage = AuthStage.ACCOUNT,
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val ageText: String = "",
    val email: String = "",
    val password: String = "",
    val isAdultConfirmed: Boolean = false,
    val hasAcceptedPrivacy: Boolean = false,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val ageError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val adultConsentError: String? = null,
    val privacyConsentError: String? = null,
    val errorMessage: String? = null,
    val notice: String? = null,
    val authenticatedSession: SupabaseSession? = null,
    val selectedActivityId: String? = null,
)

@Stable
class WaveyAuthViewModel(
    private val authService: SupabaseAuthProviding = SupabaseAuthService(
        FriendWaveSupabaseConfig(
            projectUrl = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_URL,
            apiKey = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY,
        ),
    ),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    private val onAuthenticated: ((SupabaseSession) -> Unit)? = null,
    private val onContinueAsGuest: (() -> Unit)? = null,
    initialIsDark: Boolean = true,
) {
    var uiState by mutableStateOf(WaveyAuthUiState(isDark = initialIsDark))
        private set

    private fun update(transform: (WaveyAuthUiState) -> WaveyAuthUiState) {
        uiState = transform(uiState)
    }

    fun toggleTheme() = update { it.copy(isDark = !it.isDark) }

    fun togglePause() = update { it.copy(isPaused = !it.isPaused) }

    fun changeMode(next: AuthMode) {
        if (uiState.mode == next) return
        update {
            it.copy(
                mode = next,
                password = "",
                passwordVisible = false,
                nameError = null,
                ageError = null,
                emailError = null,
                passwordError = null,
                adultConsentError = null,
                privacyConsentError = null,
                errorMessage = null,
                notice = null,
            )
        }
    }

    fun onNameChange(value: String) =
        update { it.copy(name = value, nameError = null, errorMessage = null, notice = null) }

    fun onAgeChange(value: String) =
        update { it.copy(ageText = value.filter(Char::isDigit).take(2), ageError = null, errorMessage = null, notice = null) }

    fun onToggleAdultConfirmed() =
        update { it.copy(isAdultConfirmed = !it.isAdultConfirmed, adultConsentError = null, errorMessage = null) }

    fun onTogglePrivacyAccepted() =
        update { it.copy(hasAcceptedPrivacy = !it.hasAcceptedPrivacy, privacyConsentError = null, errorMessage = null) }

    fun onEmailChange(value: String) =
        update { it.copy(email = value, emailError = null, errorMessage = null, notice = null) }

    fun onPasswordChange(value: String) =
        update { it.copy(password = value, passwordError = null, errorMessage = null, notice = null) }

    fun togglePasswordVisibility() = update { it.copy(passwordVisible = !it.passwordVisible) }

    fun submit() {
        val state = uiState
        if (state.isLoading) return

        val result = AuthFormValidator.validate(
            mode = state.mode,
            name = state.name,
            email = state.email,
            password = state.password,
            ageText = state.ageText,
            isAdultConfirmed = state.isAdultConfirmed,
            hasAcceptedPrivacy = state.hasAcceptedPrivacy,
        )
        if (!result.isValid) {
            update {
                it.copy(
                    nameError = result.nameError,
                    ageError = result.ageError,
                    emailError = result.emailError,
                    passwordError = result.passwordError,
                    adultConsentError = result.adultConsentError,
                    privacyConsentError = result.privacyConsentError,
                    errorMessage = null,
                    notice = null,
                )
            }
            return
        }

        val cleanName = state.name.trim()
        val parsedAge = AuthFormValidator.parseValidAge(state.ageText) ?: 18
        val cleanEmail = state.email.trim()
        val password = state.password

        update { it.copy(isLoading = true, errorMessage = null, notice = null) }

        scope.launch {
            when (state.mode) {
                AuthMode.LOGIN -> handleSignIn(cleanEmail, password)
                AuthMode.REGISTER -> handleSignUp(cleanName, parsedAge, cleanEmail, password)
                AuthMode.RESET -> handlePasswordReset(cleanEmail)
            }
        }
    }

    private suspend fun handleSignIn(email: String, password: String) {
        WaveyDebugLog.i("Auth", "Signing in $email via Supabase...")
        runCatching { authService.signInWithPassword(email, password) }
            .onSuccess { session ->
                WaveyDebugLog.i("Auth", "Sign-in success userId=${session.userId}")
                update {
                    it.copy(
                        isLoading = false,
                        password = "",
                        passwordVisible = false,
                        authenticatedSession = session,
                    )
                }
                if (onAuthenticated != null) {
                    onAuthenticated.invoke(session)
                } else {
                    openDiscovery()
                }
            }
            .onFailure { error ->
                val message = extractMessage(error)
                WaveyDebugLog.w("Auth", "Sign-in failed: $message")
                update { it.copy(isLoading = false, errorMessage = message) }
            }
    }

    private suspend fun handleSignUp(name: String, age: Int, email: String, password: String) {
        WaveyDebugLog.i("Auth", "Registering $email (18+ verified, age=$age) via Supabase...")
        val acceptedIso = Instant.now().toString()
        runCatching {
            authService.signUp(
                email = email,
                password = password,
                fullName = name,
                age = age,
                privacyAcceptedAtIso = acceptedIso,
            )
        }
            .onSuccess { session ->
                WaveyDebugLog.i("Auth", "Sign-up immediate session userId=${session.userId}")
                update {
                    it.copy(
                        isLoading = false,
                        password = "",
                        passwordVisible = false,
                        authenticatedSession = session,
                    )
                }
                if (onAuthenticated != null) {
                    onAuthenticated.invoke(session)
                } else {
                    openDiscovery()
                }
            }
            .onFailure { error ->
                if (error is DatabaseClientError.HttpError &&
                    error.statusCode == SupabaseAuthService.EMAIL_CONFIRMATION_REQUIRED_CODE
                ) {
                    WaveyDebugLog.i("Auth", "Sign-up created account; email confirmation required")
                    update {
                        it.copy(
                            isLoading = false,
                            mode = AuthMode.LOGIN,
                            password = "",
                            passwordVisible = false,
                            errorMessage = null,
                            notice = error.body,
                        )
                    }
                } else {
                    val message = extractMessage(error)
                    WaveyDebugLog.w("Auth", "Sign-up failed: $message")
                    update { it.copy(isLoading = false, errorMessage = message) }
                }
            }
    }

    private suspend fun handlePasswordReset(email: String) {
        WaveyDebugLog.i("Auth", "Sending password recovery email to $email...")
        runCatching { authService.resetPasswordForEmail(email) }
            .onSuccess {
                WaveyDebugLog.i("Auth", "Password recovery request sent")
                update {
                    it.copy(
                        isLoading = false,
                        notice = "Falls ein Konto existiert, wurde eine E-Mail zum Zurücksetzen gesendet.",
                    )
                }
            }
            .onFailure { error ->
                val message = extractMessage(error)
                WaveyDebugLog.w("Auth", "Password recovery failed: $message")
                update { it.copy(isLoading = false, errorMessage = message) }
            }
    }

    private fun extractMessage(error: Throwable): String = when (error) {
        is DatabaseClientError.HttpError -> error.body.ifBlank { "HTTP ${error.statusCode}" }
        else -> error.message?.takeIf { it.isNotBlank() } ?: "Verbindung zu Supabase fehlgeschlagen."
    }

    fun openDiscovery() {
        if (onContinueAsGuest != null) {
            WaveyDebugLog.i("Auth", "Continuing without account (guest mode)")
            onContinueAsGuest.invoke()
        } else {
            update { it.copy(stage = if (it.isPaused) AuthStage.DISCOVER else AuthStage.CONNECTION) }
        }
    }

    fun finishConnectionAnimation() = update { it.copy(stage = AuthStage.DISCOVER) }

    fun backToAccount() = update { it.copy(stage = AuthStage.ACCOUNT) }

    fun selectActivity(activityId: String) = update { it.copy(selectedActivityId = activityId) }
}
