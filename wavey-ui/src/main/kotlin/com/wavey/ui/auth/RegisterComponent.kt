package com.wavey.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.auth.AuthFormValidator
import com.wavey.ui.profile.WaveyLegalDocumentKind
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun RegisterComponent(
    state: WaveyAuthUiState,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleAdultConfirmed: () -> Unit,
    onTogglePrivacyAccepted: () -> Unit,
    onOpenLegalDocument: (WaveyLegalDocumentKind) -> Unit,
    onSubmit: () -> Unit,
    onSwitchToLogin: () -> Unit,
    onExploreWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = state.isDark
    val errorColor = if (isDark) WaveyPalette.voiceOrange else WaveyPalette.terracotta

    Column(modifier = modifier.fillMaxWidth()) {
        AuthHeader(
            isDark = isDark,
            title = "Schön, dass du",
            accent = "da bist.",
            detail = "Erstelle dein Konto (ab 18 Jahren) und finde heraus, wer auf deiner Welle ist.",
        )

        Spacer(Modifier.height(20.dp))

        AuthModeSwitcher(
            isDark = isDark,
            isLoginSelected = false,
            onSelectLogin = onSwitchToLogin,
            onSelectRegister = {},
        )

        Spacer(Modifier.height(20.dp))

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

        Spacer(Modifier.height(14.dp))

        WaveyTextField(
            isDark = isDark,
            label = "Alter (mind. 18 Jahre)",
            placeholder = "z. B. 26",
            value = state.ageText,
            onValueChange = onAgeChange,
            leadingIcon = Icons.Outlined.Cake,
            errorText = state.ageError,
            hintText = "Wavey ist eine 18+-Community für reale Treffen.",
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next,
        )

        Spacer(Modifier.height(14.dp))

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

        Spacer(Modifier.height(14.dp))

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

        Spacer(Modifier.height(14.dp))

        ConsentCheckboxRow(
            checked = state.isAdultConfirmed,
            onToggle = onToggleAdultConfirmed,
            text = "Ich bestätige, dass ich mindestens 18 Jahre alt bin.",
            errorText = state.adultConsentError,
            isDark = isDark,
            errorColor = errorColor,
        )

        Spacer(Modifier.height(6.dp))

        ConsentCheckboxRow(
            checked = state.hasAcceptedPrivacy,
            onToggle = onTogglePrivacyAccepted,
            text = "Ich akzeptiere die Datenschutzerklärung (DSGVO) und Hinweise.",
            errorText = state.privacyConsentError,
            isDark = isDark,
            errorColor = errorColor,
            trailingLinkLabel = "DSGVO & Impressum lesen",
            onTrailingLinkClick = { onOpenLegalDocument(WaveyLegalDocumentKind.PRIVACY_DSGVO) },
        )

        Spacer(Modifier.height(20.dp))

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

@Composable
private fun ConsentCheckboxRow(
    checked: Boolean,
    onToggle: () -> Unit,
    text: String,
    errorText: String?,
    isDark: Boolean,
    errorColor: androidx.compose.ui.graphics.Color,
    trailingLinkLabel: String? = null,
    onTrailingLinkClick: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = WaveyPalette.accentLabel(isDark),
                    uncheckedColor = WaveyPalette.border(isDark),
                ),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = WaveyTypography.body(13f).copy(lineHeight = 18.sp),
                    color = WaveyPalette.primaryText(isDark),
                )
                if (trailingLinkLabel != null && onTrailingLinkClick != null) {
                    Text(
                        text = trailingLinkLabel,
                        style = WaveyTypography.body(12.5f, FontWeight.SemiBold),
                        color = WaveyPalette.accentLabel(isDark),
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.padding(top = 2.dp).clickable(onClick = onTrailingLinkClick),
                    )
                }
            }
        }
        if (errorText != null) {
            Text(
                text = errorText,
                style = WaveyTypography.body(12.5f),
                color = errorColor,
                modifier = Modifier.padding(start = 12.dp, top = 2.dp),
            )
        }
    }
}
