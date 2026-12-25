package com.wavey.ui.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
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
import com.wavey.core.friendwave.WaveyVoiceOption
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun WaveyVoiceSelectorModalView(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    onClose: () -> Unit,
) {
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("✦ WAVEY · VOZ NEURAL GEMINI TTS", style = WaveyTypography.mono(9.5f), color = teal)
        Text("Elige la voz de Wavey", style = WaveyTypography.serif(24f), color = WaveyPalette.primaryText(isDark))

        // Language picker
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("es" to "Español", "de" to "Deutsch", "en" to "English").forEach { (code, label) ->
                val active = friendWaveVM.selectedLanguage == code
                Text(
                    text = label,
                    style = WaveyTypography.mono(10f),
                    color = if (active) Color(0xFF0B131A) else WaveyPalette.primaryText(isDark),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (active) teal else WaveyPalette.subtleSurface(isDark))
                        .clickable { friendWaveVM.selectedLanguage = code }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Voice options
        WaveyVoiceOption.entries.forEach { option ->
            val selected = friendWaveVM.selectedVoice == option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) teal.copy(alpha = 0.16f) else WaveyPalette.subtleSurface(isDark))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) teal else WaveyPalette.border(isDark),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable { friendWaveVM.previewVoice(option) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(option.displayName, style = WaveyTypography.body(14f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                    Text(option.subtitle, style = WaveyTypography.body(11.5f), color = WaveyPalette.secondaryText(isDark))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar muestra", tint = coral, modifier = Modifier.size(18.dp))
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = "Seleccionada", tint = teal, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Leer respuestas IA automáticamente",
                style = WaveyTypography.body(12.5f),
                color = WaveyPalette.primaryText(isDark),
            )
            Switch(
                checked = friendWaveVM.autoSpeakReplies,
                onCheckedChange = { friendWaveVM.autoSpeakReplies = it },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(teal)
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) {
            Text("Listo", style = WaveyTypography.body(13f, FontWeight.Bold), color = Color(0xFF0B131A))
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}
