package com.wavey.ui.auth

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.auth.AuthFormValidator
import com.wavey.core.auth.AuthMode

/** Top-level stage of the account flow. */
enum class AuthStage { ACCOUNT, CONNECTION, DISCOVER }

data class WaveyAuthUiState(
    val isDark: Boolean = true,
    val isPaused: Boolean = false,
    val stage: AuthStage = AuthStage.ACCOUNT,
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val notice: String? = null,
    val selectedActivityId: String? = null,
)

@Stable
class WaveyAuthViewModel(initialIsDark: Boolean = true) {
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
                emailError = null,
                passwordError = null,
                notice = null,
            )
        }
    }

    fun onNameChange(value: String) = update { it.copy(name = value, nameError = null, notice = null) }

    fun onEmailChange(value: String) = update { it.copy(email = value, emailError = null, notice = null) }

    fun onPasswordChange(value: String) =
        update { it.copy(password = value, passwordError = null, notice = null) }

    fun togglePasswordVisibility() = update { it.copy(passwordVisible = !it.passwordVisible) }

    fun submit() {
        val state = uiState
        val result = AuthFormValidator.validate(state.mode, state.name, state.email, state.password)
        if (!result.isValid) {
            update {
                it.copy(
                    nameError = result.nameError,
                    emailError = result.emailError,
                    passwordError = result.passwordError,
                    notice = null,
                )
            }
            return
        }

        update { it.copy(password = "", passwordVisible = false) }
        if (state.mode == AuthMode.RESET) {
            update { it.copy(notice = "E-Mail-Adresse geprüft. Diese Vorschau verschickt keine E-Mails.") }
        } else {
            openDiscovery()
        }
    }

    fun openDiscovery() =
        update { it.copy(stage = if (it.isPaused) AuthStage.DISCOVER else AuthStage.CONNECTION) }

    fun finishConnectionAnimation() = update { it.copy(stage = AuthStage.DISCOVER) }

    fun backToAccount() = update { it.copy(stage = AuthStage.ACCOUNT) }

    fun selectActivity(activityId: String) = update { it.copy(selectedActivityId = activityId) }
}
