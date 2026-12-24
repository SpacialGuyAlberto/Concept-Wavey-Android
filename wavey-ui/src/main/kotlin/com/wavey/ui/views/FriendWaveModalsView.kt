package com.wavey.ui.views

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wavey.core.models.OralAffinityResult
import com.wavey.core.models.SafetyShieldVerdict
import com.wavey.core.models.WaveyVoiceOption
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.FriendWaveViewModel
import java.util.Locale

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

        // Visibility Radius Slider (0.5 km - 5.0 km, free without RunPass)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Radio visible en mapa (sin RunPass)",
                    style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                    color = WaveyPalette.primaryText(isDark),
                )
                Text(
                    text = String.format(Locale.US, "%.1f km", vis.radiusKm),
                    style = WaveyTypography.mono(10.5f),
                    color = teal,
                )
            }
            Slider(
                value = vis.radiusKm.toFloat(),
                onValueChange = { friendWaveVM.updateVisibility(radiusKm = it.toDouble()) },
                valueRange = 0.5f..5.0f,
                colors = SliderDefaults.colors(
                    thumbColor = teal,
                    activeTrackColor = teal,
                ),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (vis.isInvisible) "Modo Privado (oculto)" else "Live Now en tu barrio",
                style = WaveyTypography.body(12f),
                color = WaveyPalette.secondaryText(isDark),
            )
            Switch(
                checked = !vis.isInvisible,
                onCheckedChange = { visible ->
                    friendWaveVM.updateVisibility(isInvisible = !visible, isLiveNow = visible)
                },
            )
        }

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

@Composable
fun SupabaseAuthModalView(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    onToast: (String) -> Unit,
    onClose: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var isSignUpMode by remember { mutableStateOf(false) }
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "SUPABASE BACKEND · FRIEND-WAVE",
            style = WaveyTypography.mono(10f),
            color = teal,
        )
        Text(
            text = if (friendWaveVM.isAuthenticated) "Sesión Supabase Activa" else if (isSignUpMode) "Crear cuenta Friend-Wave" else "Iniciar sesión en Supabase",
            style = WaveyTypography.serif(24f),
            color = WaveyPalette.primaryText(isDark),
        )
        Text(
            text = friendWaveVM.supabaseConfig.projectUrl,
            style = WaveyTypography.mono(10f),
            color = WaveyPalette.secondaryText(isDark),
        )

        if (friendWaveVM.isAuthenticated) {
            val session = friendWaveVM.session!!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Email: ${session.email}", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                Text("User ID: ${session.userId.ifBlank { "session-active" }}", style = WaveyTypography.mono(10f), color = WaveyPalette.secondaryText(isDark))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(coral)
                    .clickable {
                        friendWaveVM.signOut {
                            onToast("Sesión Supabase cerrada")
                            onClose()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("Cerrar sesión", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.ivory)
            }
        } else {
            if (isSignUpMode) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )

            friendWaveVM.authError?.let { err ->
                Text(text = err, style = WaveyTypography.body(12f), color = Color(0xFFEF4444))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(teal)
                    .clickable(enabled = !friendWaveVM.isAuthLoading) {
                        if (isSignUpMode) {
                            friendWaveVM.signUp(email, password, fullName, onToast)
                        } else {
                            friendWaveVM.signIn(email, password, onToast)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (friendWaveVM.isAuthLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = WaveyPalette.ivory, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isSignUpMode) "Registrarme en Friend-Wave" else "Entrar con Supabase",
                        style = WaveyTypography.body(13f, FontWeight.Bold),
                        color = Color(0xFF0B131A),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isSignUpMode) "Ya tengo cuenta" else "Crear cuenta nueva",
                    style = WaveyTypography.body(12f, FontWeight.SemiBold),
                    color = coral,
                    modifier = Modifier.clickable { isSignUpMode = !isSignUpMode },
                )
                Text(
                    text = "Acceso invitado",
                    style = WaveyTypography.body(12f, FontWeight.SemiBold),
                    color = teal,
                    modifier = Modifier.clickable { friendWaveVM.signInAnonymously(onToast) },
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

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
            Text(result.archetype, style = WaveyTypography.serif(25f), color = WaveyPalette.primaryText(isDark))
            Text(result.summary, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))

            if (result.traits.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    result.traits.take(4).forEach { trait ->
                        Text(
                            text = trait,
                            style = WaveyTypography.mono(9.5f),
                            color = teal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(teal.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OralAffinityResult.dimensionLabels.take(6).forEachIndexed { idx, label ->
                    val score = result.vector12d.getOrElse(idx) { 0.25 }.coerceIn(0.0, 1.0)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, style = WaveyTypography.body(11.5f), color = WaveyPalette.primaryText(isDark))
                            Text("${(score * 100).toInt()}%", style = WaveyTypography.mono(10f), color = teal)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(WaveyPalette.subtleSurface(isDark)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = score.toFloat().coerceIn(0.08f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(if (idx % 2 == 0) teal else coral),
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable {
                            friendWaveVM.oralResult = null
                            friendWaveVM.oralStepIndex = 0
                            friendWaveVM.lastHostReaction = null
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Repetir test", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(teal)
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Aplicar al mapa", style = WaveyTypography.body(12f, FontWeight.Bold), color = Color(0xFF0B131A))
                }
            }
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

@Composable
fun SafetyShieldAlertModalView(
    verdict: SafetyShieldVerdict,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val accent = if (verdict.isSelfHarm) Color(0xFF0EA5A4) else Color(0xFFEF4444)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(verdict.title, style = WaveyTypography.serif(22f), color = WaveyPalette.primaryText(isDark))
        }
        Text(verdict.message, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))
        verdict.helplineBadge?.let { helpline ->
            Text(
                text = helpline,
                style = WaveyTypography.mono(11f),
                color = WaveyPalette.ivory,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent)
                    .padding(12.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.subtleSurface(isDark))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Text("Entendido", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
