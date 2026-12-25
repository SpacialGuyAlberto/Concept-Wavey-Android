package com.wavey.ui.discovery

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.ui.designsystem.CommunityIdentityStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun UserProfileDetailView(
    person: Person,
    resonancePct: Int,
    verification: IdentityVerification?,
    hasAcceptedMeeting: Boolean,
    myMoodLabel: String,
    currentIndex: Int,
    totalCount: Int,
    isDark: Boolean,
    isWaved: Boolean,
    onBack: () -> Unit,
    onToggleWave: () -> Unit,
    onRequestOrOpenMeeting: () -> Unit,
    onInspectIdentityStamp: () -> Unit,
    onOpenOn3DMap: () -> Unit,
    onNavigate: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.cardSurface(isDark))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
                Text("Zur Liste", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("${currentIndex + 1} / $totalCount", style = WaveyTypography.mono(11f), color = WaveyPalette.secondaryText(isDark))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(26.dp)),
        ) {
            // Cover photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                val fallbackColor = Color.fromHex(person.paletteHexes.firstOrNull() ?: "#3E92A3")
                if (!person.photoURL.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = person.photoURL,
                        contentDescription = person.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { Box(Modifier.fillMaxSize().background(fallbackColor)) },
                        error = { Box(Modifier.fillMaxSize().background(fallbackColor)) },
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(fallbackColor))
                }

                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (person.isLiveNow) WaveyPalette.sage else WaveyPalette.petrol),
                    )
                    Text("${person.distanceLabel} · ${person.spot}", style = WaveyTypography.body(11f, FontWeight.SemiBold), color = WaveyPalette.ivory)
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Text(person.name, style = WaveyTypography.serif(32f), color = WaveyPalette.primaryText(isDark))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("${person.age}", style = WaveyTypography.body(18f), color = WaveyPalette.secondaryText(isDark))
                    Spacer(modifier = Modifier.weight(1f))
                    Text(person.area, style = WaveyTypography.body(12f, FontWeight.Medium), color = WaveyPalette.secondaryText(isDark))
                }

                CommunityIdentityStampView(
                    members = listOf(person),
                    verifications = verification?.let { mapOf(person.id to it) } ?: emptyMap(),
                    isDark = isDark,
                    compact = true,
                    onTap = onInspectIdentityStamp,
                )

                // Mood affinity box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("MOOD-EINKLANG · ${person.moodLabel.uppercase()}", style = WaveyTypography.mono(9.5f), color = WaveyPalette.petrol)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("$resonancePct%", style = WaveyTypography.mono(11f), color = WaveyPalette.petrol)
                    }

                    Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                        val midY = size.height / 2f
                        val amp = size.height * 0.34f
                        val baseWave = Path()
                        val syncWave = Path()
                        val phase = (1.0 - resonancePct / 100.0) * 18.0
                        var x = 0f
                        while (x <= size.width) {
                            val t = (x / size.width) * PI * 4.0
                            val y1 = midY + sin(t).toFloat() * amp
                            val y2 = midY + sin(t + phase).toFloat() * amp
                            if (x == 0f) {
                                baseWave.moveTo(x, y1)
                                syncWave.moveTo(x, y2)
                            } else {
                                baseWave.lineTo(x, y1)
                                syncWave.lineTo(x, y2)
                            }
                            x += 2f
                        }
                        drawPath(baseWave, Color.Gray.copy(alpha = 0.45f), style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                        drawPath(syncWave, WaveyPalette.petrol, style = Stroke(width = 3.5f))
                    }

                    Text(person.moodAffinityNote, style = WaveyTypography.body(12.5f, FontWeight.Medium), color = WaveyPalette.primaryText(isDark))
                    HorizontalDivider(color = WaveyPalette.border(isDark).copy(alpha = 0.4f))
                    Text("Dein Mood: $myMoodLabel", style = WaveyTypography.body(10.5f), color = WaveyPalette.secondaryText(isDark))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(if (hasAcceptedMeeting) WaveyPalette.sage else WaveyPalette.petrol)
                            .clickable(onClick = onRequestOrOpenMeeting),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (hasAcceptedMeeting) Icons.Filled.EventAvailable else Icons.Filled.Waves,
                            contentDescription = null,
                            tint = WaveyPalette.ivory,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (hasAcceptedMeeting) "Zusage öffnen ✓" else "Treffen mit ${person.firstName}",
                            style = WaveyTypography.body(12.5f, FontWeight.Bold),
                            color = WaveyPalette.ivory,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isWaved) WaveyPalette.sage.copy(alpha = 0.25f) else WaveyPalette.subtleSurface(isDark))
                            .clickable(onClick = onToggleWave),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isWaved) Icons.Filled.Check else Icons.Filled.GraphicEq,
                            contentDescription = "Welle",
                            tint = if (isWaved) WaveyPalette.sage else WaveyPalette.primaryText(isDark),
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.subtleSurface(isDark))
                            .clickable(onClick = onOpenOn3DMap)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                        Text("Karte", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.cardSurface(isDark))
                    .clickable { onNavigate(-1) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
                Text("Vorherige", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.cardSurface(isDark))
                    .clickable { onNavigate(1) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Nächste", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
            }
        }
    }
}
