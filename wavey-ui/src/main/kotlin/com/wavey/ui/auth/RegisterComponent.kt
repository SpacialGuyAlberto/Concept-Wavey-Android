package com.wavey.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wavey.core.auth.AuthFormValidator

@Composable
fun RegisterComponent(
    state: WaveyAuthUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onSwitchToLogin: () -> Unit,
    onExploreWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = state.isDark

    Column(modifier = modifier.fillMaxWidth()) {
        AuthHeader(
            isDark = isDark,
            title = "Schön, dass du",
            accent = "da bist.",
            detail = "Erstelle dein Konto und finde heraus, wer auf deiner Welle ist.",
        )

        Spacer(Modifier.height(24.dp))

        AuthModeSwitcher(
            isDark = isDark,
            isLoginSelected = false,
            onSelectLogin = onSwitchToLogin,
            onSelectRegister = {},
        )

        Spacer(Modifier.height(24.dp))

        WaveyTextField(
            isDark = isDark,
            label = "Dein Name",
            placeholder = "Wie heißt du?",
            value = state.name,
            onValueChange = onNameChange,
            leadingIcon = Icons.Outlined.Person,
            errorText = state.nameError,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
        )

        Spacer(Modifier.height(16.dp))

        WaveyTextField(
            isDark = isDark,
            label = "E-Mail-Adresse",
            placeholder = "du@beispiel.de",
            value = state.email,
            onValueChange = onEmailChange,
            leadingIcon = Icons.Outlined.Email,
            errorText = state.emailError,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        )

        Spacer(Modifier.height(16.dp))

        WaveyTextField(
            isDark = isDark,
            label = "Passwort",
            placeholder = "Dein Passwort",
            value = state.password,
            onValueChange = onPasswordChange,
            leadingIcon = Icons.Outlined.Lock,
            errorText = state.passwordError,
            hintText = "Mindestens ${AuthFormValidator.MIN_PASSWORD_LENGTH} Zeichen",
            isPassword = true,
            passwordVisible = state.passwordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
        )

        Spacer(Modifier.height(24.dp))

        WaveyPrimaryButton(
            isDark = isDark,
            text = "Konto erstellen",
            onClick = onSubmit,
            isLoading = state.isLoading,
        )

        state.errorMessage?.let { errText ->
            Spacer(Modifier.height(16.dp))
            AuthStatusBanner(isDark = isDark, text = errText, isError = true)
        }

        state.notice?.let { noticeText ->
            Spacer(Modifier.height(16.dp))
            AuthStatusBanner(isDark = isDark, text = noticeText, isError = false)
        }

        Spacer(Modifier.height(16.dp))

        AuthFooterActions(
            isDark = isDark,
            prompt = "Schon bei Wavey?",
            actionLabel = "Jetzt anmelden",
            onActionClick = onSwitchToLogin,
            onExploreClick = onExploreWithoutAccount,
        )
    }
}
