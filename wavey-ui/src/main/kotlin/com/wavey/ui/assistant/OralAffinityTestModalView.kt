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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wavey.core.friendwave.OralAffinityResult
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun OralAffinityTestModalView(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    onCompleted: (OralAffinityResult) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")
    val result = friendWaveVM.oralResult
    val step = friendWaveVM.oralStepIndex.coerceIn(0, friendWaveVM.questions.lastIndex)

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            friendWaveVM.startVoiceCapture { spoken ->
                friendWaveVM.handleSpokenOralAnswer(step, spoken)
            }
        } else {
            friendWaveVM.voiceStatusMessage = "Activa el permiso de micrófono para responder hablando."
        }
    }

    fun triggerVoiceForStep() {
        if (friendWaveVM.isListening) {
            friendWaveVM.stopVoiceCapture()
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            friendWaveVM.startVoiceCapture { spoken ->
                friendWaveVM.handleSpokenOralAnswer(step, spoken)
            }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = coral, modifier = Modifier.size(16.dp))
                Text("TEST ORAL · VECTOR 12D (GEMINI)", style = WaveyTypography.mono(9.5f), color = coral)
            }
            Text(
                text = friendWaveVM.selectedVoice.displayName,
                style = WaveyTypography.mono(9.5f),
                color = teal,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(teal.copy(alpha = 0.14f))
                    .clickable { friendWaveVM.voiceSelectorModalOpen = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        if (result != null) {
            OralAffinityResultSection(
                result = result,
                isDark = isDark,
                teal = teal,
                coral = coral,
                onRetry = {
                    friendWaveVM.oralResult = null
                    friendWaveVM.oralStepIndex = 0
                    friendWaveVM.lastHostReaction = null
                },
                onApply = onClose,
            )
        } else {
            val question = friendWaveVM.questions[step]
            Text(question.title, style = WaveyTypography.mono(10.5f), color = teal)
            Text(question.prompt, style = WaveyTypography.serif(21f), color = WaveyPalette.primaryText(isDark))

            // Voice Controls: Listen (Gemini TTS) + Speak Answer (Mic STT -> transcribe_turn)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .border(1.dp, teal.copy(alpha = 0.55f), RoundedCornerShape(percent = 50))
                        .clickable {
                            if (friendWaveVM.isSpeaking) friendWaveVM.stopSpeaking()
                            else friendWaveVM.speakCurrentOralQuestion()
                        }
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (friendWaveVM.isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = teal,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (friendWaveVM.isSpeaking) "Detener voz" else "Escuchar",
                        style = WaveyTypography.body(12f, FontWeight.Bold),
                        color = WaveyPalette.primaryText(isDark),
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (friendWaveVM.isListening) Color(0xFFEF4444) else coral)
                        .clickable { triggerVoiceForStep() }
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (friendWaveVM.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = null,
                        tint = WaveyPalette.ivory,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (friendWaveVM.isListening) "Escuchando..." else "Responder con voz",
                        style = WaveyTypography.body(12f, FontWeight.Bold),
                        color = WaveyPalette.ivory,
                    )
                }
            }

            friendWaveVM.voiceStatusMessage?.let { msg ->
                Text(msg, style = WaveyTypography.body(11.5f), color = coral)
            }

            friendWaveVM.lastHostReaction?.let { reaction ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(teal.copy(alpha = 0.12f))
                        .padding(10.dp),
                ) {
                    Text("REACCIÓN DEL HOST IA", style = WaveyTypography.mono(9f), color = teal)
                    Text(reaction, style = WaveyTypography.body(12f), color = WaveyPalette.primaryText(isDark))
                }
            }

            OutlinedTextField(
                value = friendWaveVM.oralAnswers[step],
                onValueChange = { friendWaveVM.updateOralAnswer(step, it) },
                placeholder = { Text(question.placeholder) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (step > 0) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.subtleSurface(isDark))
                            .clickable {
                                friendWaveVM.lastHostReaction = null
                                friendWaveVM.oralStepIndex = step - 1
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Anterior", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (step == friendWaveVM.questions.lastIndex) coral else teal)
                        .clickable(enabled = !friendWaveVM.isSubmittingOral) {
                            if (step < friendWaveVM.questions.lastIndex) {
                                friendWaveVM.lastHostReaction = null
                                friendWaveVM.oralStepIndex = step + 1
                            } else {
                                friendWaveVM.submitOralAffinityTest { _, res -> onCompleted(res) }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (friendWaveVM.isSubmittingOral) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = WaveyPalette.ivory, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (step == friendWaveVM.questions.lastIndex) "Calcular Vector 12D" else "Siguiente (${step + 1}/5)",
                            style = WaveyTypography.body(12.5f, FontWeight.Bold),
                            color = if (step == friendWaveVM.questions.lastIndex) WaveyPalette.ivory else Color(0xFF0B131A),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
