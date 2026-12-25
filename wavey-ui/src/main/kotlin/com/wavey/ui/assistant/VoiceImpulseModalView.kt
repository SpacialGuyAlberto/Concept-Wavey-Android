package com.wavey.ui.assistant

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wavey.core.data.SeedPeopleData
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun VoiceImpulseModalView(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    onSelectPhrase: (String) -> Unit,
    onOpenVoiceSelector: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            friendWaveVM.startVoiceCapture { spoken -> onSelectPhrase(spoken) }
        } else {
            friendWaveVM.voiceStatusMessage = "Activa el permiso de micrófono para hablar con Wavey."
        }
    }

    fun toggleMic() {
        if (friendWaveVM.isListening) {
            friendWaveVM.stopVoiceCapture()
            if (friendWaveVM.liveTranscript.isNotBlank()) {
                onSelectPhrase(friendWaveVM.liveTranscript)
            }
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            friendWaveVM.startVoiceCapture { spoken -> onSelectPhrase(spoken) }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    EditorialModalContainer(
        kicker = "GESPRÄCH KI · MICRÓFONO & VOZ GEMINI",
        title = "Habla con Wavey",
        isDark = isDark,
        onClose = {
            friendWaveVM.stopVoiceCapture()
            onClose()
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (friendWaveVM.isListening) Color(0xFFEF4444) else coral)
                        .clickable { toggleMic() }
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (friendWaveVM.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = "Micrófono",
                        tint = WaveyPalette.ivory,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (friendWaveVM.isListening) "Escuchando... (toca para enviar)" else "Pulsa para hablar",
                        style = WaveyTypography.body(12.5f, FontWeight.Bold),
                        color = WaveyPalette.ivory,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(WaveyPalette.subtleSurface(isDark))
                        .border(1.dp, teal.copy(alpha = 0.6f), CircleShape)
                        .clickable { onOpenVoiceSelector() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = "Cambiar voz IA", tint = teal, modifier = Modifier.size(18.dp))
                }
            }

            if (friendWaveVM.liveTranscript.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(teal.copy(alpha = 0.14f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("TRANSCRIPCIÓN EN VIVO", style = WaveyTypography.mono(9f), color = teal)
                    Text(friendWaveVM.liveTranscript, style = WaveyTypography.body(13f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
                }
            }

            friendWaveVM.voiceStatusMessage?.let { msg ->
                Text(msg, style = WaveyTypography.body(11.5f), color = coral)
            }

            Text("O elige un impulso rápido:", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))

            SeedPeopleData.voiceSuggestions.forEach { phrase ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { onSelectPhrase(phrase) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(phrase, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
