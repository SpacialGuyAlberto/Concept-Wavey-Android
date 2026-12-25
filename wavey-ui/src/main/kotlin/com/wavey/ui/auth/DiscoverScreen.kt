package com.wavey.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun DiscoverScreen(
    state: WaveyAuthUiState,
    onToggleTheme: () -> Unit,
    onTogglePause: () -> Unit,
    onSelectActivity: (String) -> Unit,
    onBack: () -> Unit,
) {
    val isDark = state.isDark
    val context = LocalContext.current
    val selected = discoverActivities.find { it.id == state.selectedActivityId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = WaveyPalette.primaryText(isDark),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Zum Konto",
                    color = WaveyPalette.primaryText(isDark),
                    style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
                )
            }
            AuthTopControls(isDark, state.isPaused, onToggleTheme, onTogglePause)
        }

        Spacer(Modifier.height(28.dp))
        DiscoverHero(isDark = isDark)
        Spacer(Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            discoverActivities.forEach { activity ->
                DiscoverActivityCard(
                    isDark = isDark,
                    activity = activity,
                    isSelected = selected?.id == activity.id,
                    onOpenMaps = { context.openMapsSearch(activity.search) },
                    onSelect = { onSelectActivity(activity.id) },
                )
            }
        }

        selected?.let { current ->
            Spacer(Modifier.height(16.dp))
            InvitationDraftCard(
                isDark = isDark,
                activity = current,
                onOpenDraft = { context.openInvitationDraft(current) },
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Vorschau · Ideen für eigene Treffen, keine gebuchten Events oder Matches.",
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 13f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DiscoverHero(isDark: Boolean) {
    val accent = WaveyPalette.accentLabel(isDark)
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = WaveyPalette.cardSurface(isDark),
            border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Text(
                    text = "Wavey · Entdecken",
                    color = accent,
                    style = WaveyTypography.body(size = 13f, weight = FontWeight.Bold),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = buildAnnotatedString {
                append("Raus aus dem Chat.\n")
                withStyle(
                    SpanStyle(
                        color = accent,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal,
                    ),
                ) { append("Rein ins echte Leben.") }
            },
            color = WaveyPalette.primaryText(isDark),
            style = WaveyTypography.display(size = 34f, weight = FontWeight.SemiBold).copy(lineHeight = 38.sp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Wähle eine Idee, finde einen öffentlichen Treffpunkt und lade jemanden ein.",
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 15f),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )
    }
}
