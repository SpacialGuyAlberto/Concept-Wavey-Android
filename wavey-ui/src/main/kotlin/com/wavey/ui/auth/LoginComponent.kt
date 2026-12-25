package com.wavey.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wavey.core.auth.AuthMode
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun LoginComponent(
    state: WaveyAuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onSwitchMode: (AuthMode) -> Unit,
    onExploreWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = state.isDark
    val isReset = state.mode == AuthMode.RESET

    Column(modifier = modifier.fillMaxWidth()) {
        AuthHeader(
            isDark = isDark,
            title = if (isReset) "Passwort" else "Willkommen",
            accent = if (isReset) "vergessen?" else "zurück.",
            detail = if (isReset) {
                "Gib die E-Mail-Adresse deines Kontos ein."
            } else {
                "Melde dich an und entdecke, was heute auf deiner Welle liegt."
            },
        )

        Spacer(Modifier.height(24.dp))

        if (isReset) {
            BackToLoginButton(isDark = isDark, onClick = { onSwitchMode(AuthMode.LOGIN) })
        } else {
            AuthModeSwitcher(
                isDark = isDark,
                isLoginSelected = true,
                onSelectLogin = {},
                onSelectRegister = { onSwitchMode(AuthMode.REGISTER) },
            )
        }

        Spacer(Modifier.height(24.dp))

        WaveyTextField(
            isDark = isDark,
            label = "E-Mail-Adresse",
            placeholder = "du@beispiel.de",
            value = state.email,
            onValueChange = onEmailChange,
            leadingIcon = Icons.Outlined.Email,
            errorText = state.emailError,
            keyboardType = KeyboardType.Email,
            imeAction = if (isReset) ImeAction.Done else ImeAction.Next,
            onImeAction = { if (isReset) onSubmit() },
        )

        if (isReset) {
            Spacer(Modifier.height(20.dp))
        } else {
            Spacer(Modifier.height(16.dp))
            WaveyTextField(
                isDark = isDark,
                label = "Passwort",
                placeholder = "Dein Passwort",
                value = state.password,
                onValueChange = onPasswordChange,
                leadingIcon = Icons.Outlined.Lock,
                errorText = state.passwordError,
                isPassword = true,
                passwordVisible = state.passwordVisible,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = onSubmit,
            )
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = { onSwitchMode(AuthMode.RESET) }) {
                    Text(
                        text = "Passwort vergessen?",
                        color = WaveyPalette.accentLabel(isDark),
                        style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
                    )
                }
            }
        }

        WaveyPrimaryButton(
            isDark = isDark,
            text = if (isReset) "E-Mail-Adresse prüfen" else "Anmelden",
            onClick = onSubmit,
        )

        state.notice?.let { noticeText ->
            Spacer(Modifier.height(16.dp))
            AuthNoticeBanner(isDark = isDark, text = noticeText)
        }

        if (!isReset) {
            Spacer(Modifier.height(16.dp))
            AuthFooterActions(
                isDark = isDark,
                prompt = "Neu bei Wavey?",
                actionLabel = "Konto erstellen",
                onActionClick = { onSwitchMode(AuthMode.REGISTER) },
                onExploreClick = onExploreWithoutAccount,
            )
        }
    }
}

@Composable
private fun BackToLoginButton(isDark: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = null,
            tint = WaveyPalette.accentLabel(isDark),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Zur Anmeldung",
            color = WaveyPalette.accentLabel(isDark),
            style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
        )
    }
}

@Composable
private fun AuthNoticeBanner(isDark: Boolean, text: String) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = WaveyPalette.cardSurface(isDark),
        border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = WaveyPalette.accentLabel(isDark),
                modifier = Modifier.size(18.dp),
            )
            Text(text = text, color = WaveyPalette.primaryText(isDark), style = WaveyTypography.body(size = 14f))
        }
    }
}
