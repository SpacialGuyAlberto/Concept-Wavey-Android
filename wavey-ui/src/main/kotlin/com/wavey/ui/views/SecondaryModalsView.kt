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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wavey.core.models.FlatStampKind
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel
import com.wavey.ui.viewmodels.FriendWaveViewModel
import com.wavey.ui.viewmodels.ProfileHubViewModel
import java.util.Locale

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

@Composable
fun TopMatchModalView(
    router: AppRouterViewModel,
    discoveryVM: DiscoveryViewModel,
    onOpenMap: () -> Unit,
) {
    val isDark = router.isDark
    val match = SeedPeopleData.highPrecisionMatches[router.topMatchIndex % SeedPeopleData.highPrecisionMatches.size]
    val sent = match.id in router.sentTopMatchIds

    EditorialModalContainer(
        kicker = "${match.freqCode} · ${match.precisionLabel}",
        title = match.title,
        isDark = isDark,
        onClose = { router.topMatchModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row {
                    match.memberIds.mapNotNull { discoveryVM.personById(it) }.forEachIndexed { idx, person ->
                        ProfileAvatarView(
                            person = person,
                            size = 44.dp,
                            teardropFrame = true,
                            isDark = isDark,
                            modifier = Modifier.offset(x = (-8 * idx).dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { router.topMatchIndex += 1 }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(13.dp))
                    Text("Nächster Kanal", style = WaveyTypography.mono(10f), color = WaveyPalette.primaryText(isDark))
                }
            }

            Text(match.description, style = WaveyTypography.body(13f), color = WaveyPalette.primaryText(isDark))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.petrol)
                        .clickable {
                            val nowSent = router.toggleSentTopMatch(match.id)
                            router.showToast(if (nowSent) "Welle an ${match.title} gesendet" else "Welle zurückgezogen")
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (sent) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = WaveyPalette.ivory,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(if (sent) "Welle gesendet" else "Welle senden", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.ivory)
                }

                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable {
                            router.topMatchModalOpen = false
                            onOpenMap()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("3D-Karte", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
            }
        }
    }
}

@Composable
fun KineticMedalsModalView(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
) {
    val isDark = router.isDark
    EditorialModalContainer(
        kicker = "WELLEN-KAPSEL & STAMMGAST-MEDAILLEN",
        title = "Kinetic VU & Kiez-Echo",
        isDark = isDark,
        onClose = { router.kineticModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = FlatStampKind.KAPSEL, size = 34.dp)
                Text(
                    text = "${String.format(Locale.GERMANY, "%.1f", profileVM.kineticKm)} von 2,0 km",
                    style = WaveyTypography.serif(24f),
                    color = WaveyPalette.primaryText(isDark),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "+400 m simulieren",
                    style = WaveyTypography.body(11.5f, FontWeight.Bold),
                    color = WaveyPalette.ivory,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.sage)
                        .clickable { router.showToast(profileVM.simulateWalk400m()) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }

            profileVM.medals.forEach { medal ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WaveyFlatStampView(kind = FlatStampKind.STAMMGAST, size = 28.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(medal.placeName, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                        Text(medal.perkLabel, style = WaveyTypography.body(11f), color = WaveyPalette.secondaryText(isDark))
                    }
                    Text(
                        text = medal.tier,
                        style = WaveyTypography.mono(10f),
                        color = WaveyPalette.ochre,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(WaveyPalette.ochre.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun IdentityStampBreakdownModalView(
    memberIds: List<String>,
    discoveryVM: DiscoveryViewModel,
    isDark: Boolean,
    onClose: () -> Unit,
) {
    EditorialModalContainer(
        kicker = "ECHTHEIT DURCH ECHTE MENSCHEN",
        title = "Gemeinschafts-Siegel",
        isDark = isDark,
        onClose = onClose,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Kein anonymer Algorithmus: Dieses Siegel zählt, wie viele echte Nachbarn die Identität persönlich vor Ort im Kiez oder per kurzem Live-Video-Check bestätigt haben.",
                style = WaveyTypography.body(12f),
                color = WaveyPalette.secondaryText(isDark),
            )

            memberIds.mapNotNull { discoveryVM.personById(it) }.forEach { person ->
                val meta = discoveryVM.verifications[person.id]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color.fromHex("#141E17") else Color.fromHex("#EEF5EC"))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatarView(person = person, size = 38.dp, teardropFrame = true, isDark = isDark)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(person.name, style = WaveyTypography.body(13.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                            Text("${meta?.count ?: 9} Personen bestätigten die Identität", style = WaveyTypography.mono(10f), color = WaveyPalette.sage)
                        }
                        WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = 28.dp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "☕ ${meta?.inPersonCount ?: 7}× vor Ort",
                            style = WaveyTypography.body(11f, FontWeight.SemiBold),
                            color = WaveyPalette.primaryText(isDark),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WaveyPalette.subtleSurface(isDark))
                                .padding(7.dp),
                        )
                        Text(
                            text = "📹 ${meta?.videoCount ?: 2}× Video-Check",
                            style = WaveyTypography.body(11f, FontWeight.SemiBold),
                            color = WaveyPalette.primaryText(isDark),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WaveyPalette.subtleSurface(isDark))
                                .padding(7.dp),
                        )
                    }
                }
            }
        }
    }
}
