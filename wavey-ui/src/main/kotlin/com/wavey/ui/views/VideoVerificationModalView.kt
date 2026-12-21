package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.models.AcceptedMeeting
import com.wavey.core.models.FlatStampKind
import com.wavey.core.models.IdentityVerification
import com.wavey.core.models.Person
import com.wavey.core.models.UserProfile
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoVerificationModalView(
    meeting: AcceptedMeeting,
    members: List<Person>,
    luisProfile: UserProfile,
    verifications: Map<String, IdentityVerification>,
    isDark: Boolean,
    onClose: () -> Unit,
    onCompleteVerification: () -> Unit,
) {
    var userConfirmed by remember(meeting.id) { mutableStateOf(meeting.videoVerified) }
    var partnerConfirmed by remember(meeting.id) { mutableStateOf(meeting.videoVerified) }
    var cameraOn by remember { mutableStateOf(true) }
    var completedOnce by remember(meeting.id) { mutableStateOf(meeting.videoVerified) }
    val scope = rememberCoroutineScope()

    val confirmCount = (if (userConfirmed) 1 else 0) + (if (partnerConfirmed) 1 else 0)
    val partnerLabel = if (members.size > 1) {
        "${members.firstOrNull()?.firstName ?: "Gruppe"} & Runde"
    } else {
        members.firstOrNull()?.firstName ?: "Kontakt"
    }

    fun checkCompletion() {
        if (userConfirmed && partnerConfirmed && !completedOnce) {
            completedOnce = true
            onCompleteVerification()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WaveyPalette.cardSurface(isDark))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("LIVE VIDEO-CHECK · $confirmCount/2 BESTÄTIGT", style = WaveyTypography.mono(9.5f), color = WaveyPalette.ochre)
                Text(
                    text = if (members.size > 1) "${meeting.groupTitle ?: "Gruppe"} (${members.size} Personen)" else "${members.firstOrNull()?.name.orEmpty()} · Echtheits-Check",
                    style = WaveyTypography.serif(22f),
                    color = WaveyPalette.primaryText(isDark),
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.subtleSurface(isDark))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
            }
        }

        // Camera Viewfinder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Color.fromHex("#2F454A"), RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (confirmCount == 2) it.blur(3.dp) else it },
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                members.forEach { member ->
                    val fallback = Color.fromHex(member.paletteHexes.firstOrNull() ?: "#1B2629")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        if (!member.photoURL.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = member.photoURL,
                                contentDescription = member.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = { Box(Modifier.fillMaxSize().background(fallback)) },
                                error = { Box(Modifier.fillMaxSize().background(fallback)) },
                            )
                        } else {
                            Box(Modifier.fillMaxSize().background(fallback))
                        }

                        Text(
                            text = "${member.firstName} (${verifications[member.id]?.count ?: 9}×)",
                            style = WaveyTypography.mono(9.5f),
                            color = Color.White,
                            modifier = Modifier
                                .padding(8.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color.Black.copy(alpha = 0.75f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // PiP Self Camera
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .width(60.dp)
                    .height(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                    .clickable { cameraOn = !cameraOn },
                contentAlignment = Alignment.Center,
            ) {
                if (cameraOn && !luisProfile.photoURL.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = luisProfile.photoURL,
                        contentDescription = "DU",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { Box(Modifier.fillMaxSize().background(Color.fromHex("#182427"))) },
                        error = { Box(Modifier.fillMaxSize().background(Color.fromHex("#182427"))) },
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(Color.fromHex("#182427")), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    text = "DU",
                    style = WaveyTypography.mono(8f),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(3.dp),
                )
            }

            // Shield Overlay when 2/2 confirmed
            if (confirmCount == 2) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .border(2.dp, WaveyPalette.sage.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = 78.dp)
                    }
                    Text(
                        text = "IDENTITÄT BESTÄTIGT · 2/2 ✓",
                        style = WaveyTypography.mono(10f),
                        color = WaveyPalette.ivory,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.sage)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                    Text("Gemeinschafts-Siegel wurde um +1 erhöht!", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = Color.White)
                }
            }
        }

        // Dual Confirmation Progress Bridge
        Row(modifier = Modifier.fillMaxWidth().height(7.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (userConfirmed) WaveyPalette.sage else WaveyPalette.subtleSurface(isDark)),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (partnerConfirmed) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark)),
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (userConfirmed) WaveyPalette.sage else WaveyPalette.subtleSurface(isDark))
                    .clickable {
                        userConfirmed = true
                        checkCompletion()
                        if (!partnerConfirmed) {
                            scope.launch {
                                delay(950)
                                partnerConfirmed = true
                                checkCompletion()
                            }
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (userConfirmed) Icons.Filled.Check else Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = if (userConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (userConfirmed) "Du bestätigt ✓" else "1. Du bestätigst",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = if (userConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (partnerConfirmed) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                    .clickable {
                        partnerConfirmed = true
                        checkCompletion()
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (partnerConfirmed) Icons.Filled.Check else Icons.Filled.Videocam,
                    contentDescription = null,
                    tint = if (partnerConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (partnerConfirmed) "$partnerLabel ✓" else "2. $partnerLabel",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = if (partnerConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "DSGVO Zero-Recording · Kein Video wird gespeichert",
                style = WaveyTypography.body(10.5f),
                color = WaveyPalette.secondaryText(isDark),
                modifier = Modifier.weight(1f),
            )
            if (confirmCount == 2) {
                Text(
                    text = "Fertig →",
                    style = WaveyTypography.mono(11f),
                    color = WaveyPalette.sage,
                    modifier = Modifier.clickable(onClick = onClose).padding(4.dp),
                )
            }
        }
    }
}
