package com.wavey.ui.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun FriendWaveHubCard(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    activeWaveTags: List<String>,
    onOpenAuth: () -> Unit,
    onOpenOralTest: () -> Unit,
    onOpenVoiceSelector: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")
    val vis = friendWaveVM.visibilitySettings

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (isDark) Color.fromHex("#111C24") else Color.fromHex("#FFF6EF"))
            .border(1.5.dp, teal.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.CloudDone, contentDescription = null, tint = teal, modifier = Modifier.size(16.dp))
                Text(
                    text = "FRIEND-WAVE · VOZ IA & SUPABASE",
                    style = WaveyTypography.mono(9.5f),
                    color = teal,
                )
            }
            Text(
                text = if (friendWaveVM.isAuthenticated) "AUTH OK" else "CONECTAR",
                style = WaveyTypography.mono(9.5f),
                color = WaveyPalette.ivory,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (friendWaveVM.isAuthenticated) teal else coral)
                    .clickable { onOpenAuth() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        Text(
            text = "Afinidad Oral 12D & Mapa Libre",
            style = WaveyTypography.serif(22f),
            color = WaveyPalette.primaryText(isDark),
        )
        Text(
            text = friendWaveVM.connectionSummary,
            style = WaveyTypography.body(11.5f),
            color = WaveyPalette.secondaryText(isDark),
        )

        // Voice Selector & Intent Wave Sync quick pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .border(1.dp, coral.copy(alpha = 0.5f), RoundedCornerShape(percent = 50))
                    .clickable { onOpenVoiceSelector() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = coral, modifier = Modifier.size(14.dp))
                Text(
                    text = "Voz: ${friendWaveVM.selectedVoice.displayName} (${friendWaveVM.selectedLanguage.uppercase()})",
                    style = WaveyTypography.mono(9.5f),
                    color = WaveyPalette.primaryText(isDark),
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .border(1.dp, teal.copy(alpha = 0.5f), RoundedCornerShape(percent = 50))
                    .clickable {
                        friendWaveVM.syncIntentWave(
                            rawText = "",
                            activeWaveTags = activeWaveTags,
                            onDone = onToast,
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = teal, modifier = Modifier.size(14.dp))
                Text(
                    text = "Sync Mood 12D",
                    style = WaveyTypography.mono(9.5f),
                    color = WaveyPalette.primaryText(isDark),
                )
            }
        }

        friendWaveVM.oralResult?.let { result ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "ARQUETIPO 12D · ${result.archetype.uppercase()}",
                    style = WaveyTypography.mono(9.5f),
                    color = coral,
                )
                Text(
                    text = result.summary,
                    style = WaveyTypography.body(11.5f),
                    color = WaveyPalette.primaryText(isDark),
                )
            }
        }

        friendWaveVM.lastAssistantResult?.let { ai ->
            if (ai.spokenReply.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(teal.copy(alpha = 0.12f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "GESPRÄCH KI · ${ai.intentBadge.ifBlank { "VECTOR ACTIVO" }}",
                            style = WaveyTypography.mono(9f),
                            color = teal,
                        )
                        Icon(
                            imageVector = if (friendWaveVM.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Escuchar respuesta",
                            tint = teal,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable {
                                    if (friendWaveVM.isSpeaking) friendWaveVM.stopSpeaking()
                                    else friendWaveVM.speak(ai.spokenReply)
                                },
                        )
                    }
                    Text(
                        text = ai.spokenReply,
                        style = WaveyTypography.body(11.5f),
                        color = WaveyPalette.primaryText(isDark),
                    )
                }
            }
        }

        FriendWaveVisibilityControls(
            visibility = vis,
            isDark = isDark,
            teal = teal,
            onRadiusChange = { friendWaveVM.updateVisibility(radiusKm = it) },
            onVisibleToggle = { visible ->
                friendWaveVM.updateVisibility(isInvisible = !visible, isLiveNow = visible)
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(coral)
                    .clickable { onOpenOralTest() }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Psychology, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                Text(
                    text = "Test Oral 12D",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = WaveyPalette.ivory,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .border(1.dp, teal.copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                    .clickable { onOpenAuth() }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = teal, modifier = Modifier.size(15.dp))
                Text(
                    text = if (friendWaveVM.isAuthenticated) "Cuenta" else "Supabase Auth",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = WaveyPalette.primaryText(isDark),
                )
            }
        }
    }
}
