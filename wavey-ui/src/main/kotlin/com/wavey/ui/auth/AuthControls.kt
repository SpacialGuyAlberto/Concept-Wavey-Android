package com.wavey.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun AuthTopControls(
    isDark: Boolean,
    isPaused: Boolean,
    onToggleTheme: () -> Unit,
    onTogglePause: () -> Unit,
) {
    val text = WaveyPalette.primaryText(isDark)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            onClick = onTogglePause,
            shape = CircleShape,
            color = WaveyPalette.cardSurface(isDark),
            border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                    contentDescription = if (isPaused) "Animation fortsetzen" else "Animation pausieren",
                    tint = text,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Surface(
            onClick = onToggleTheme,
            shape = CircleShape,
            color = WaveyPalette.cardSurface(isDark),
            border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
            modifier = Modifier.height(44.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Modus wechseln",
                    tint = text,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isDark) "Hell" else "Dunkel",
                    color = text,
                    style = WaveyTypography.body(size = 14f, weight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
internal fun AuthModeSwitcher(
    isDark: Boolean,
    isLoginSelected: Boolean,
    onSelectLogin: () -> Unit,
    onSelectRegister: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WaveyPalette.cardSurface(isDark),
        border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ModeTab(isDark, "Anmelden", isLoginSelected, onSelectLogin, Modifier.weight(1f))
            ModeTab(isDark, "Registrieren", !isLoginSelected, onSelectRegister, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ModeTab(isDark: Boolean, label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) WaveyPalette.interiorBackground(isDark) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, WaveyPalette.border(isDark)) else null,
        modifier = modifier.height(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) WaveyPalette.primaryText(isDark) else WaveyPalette.secondaryText(isDark),
                style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
internal fun WaveyPrimaryButton(
    isDark: Boolean,
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WaveyPalette.petrol,
            contentColor = WaveyPalette.ivory,
            disabledContainerColor = WaveyPalette.petrol.copy(alpha = 0.65f),
            disabledContentColor = WaveyPalette.ivory.copy(alpha = 0.85f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = WaveyPalette.ivory,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(text = text, style = WaveyTypography.body(size = 15f, weight = FontWeight.Bold))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(19.dp),
                )
            }
        }
    }
}

@Composable
internal fun AuthStatusBanner(isDark: Boolean, text: String, isError: Boolean) {
    val accent = if (isError) {
        if (isDark) WaveyPalette.voiceOrange else WaveyPalette.terracotta
    } else {
        WaveyPalette.accentLabel(isDark)
    }
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = WaveyPalette.cardSurface(isDark),
        border = BorderStroke(1.dp, if (isError) accent.copy(alpha = 0.7f) else WaveyPalette.border(isDark)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(text = text, color = WaveyPalette.primaryText(isDark), style = WaveyTypography.body(size = 14f))
        }
    }
}

@Composable
internal fun AuthFooterActions(
    isDark: Boolean,
    prompt: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    onExploreClick: () -> Unit,
) {
    val accent = WaveyPalette.accentLabel(isDark)
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = prompt, color = WaveyPalette.secondaryText(isDark), style = WaveyTypography.body(size = 14f))
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel, color = accent, style = WaveyTypography.body(size = 14f, weight = FontWeight.Bold))
            }
        }
        TextButton(onClick = onExploreClick) {
            Text(
                text = "Ohne Konto entdecken",
                color = accent,
                style = WaveyTypography.body(size = 14f, weight = FontWeight.Bold),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}
