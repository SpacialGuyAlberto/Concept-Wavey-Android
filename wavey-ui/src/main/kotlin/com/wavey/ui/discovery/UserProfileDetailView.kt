package com.wavey.ui.discovery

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.core.social.SocialRelationState
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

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
    activeWaveTags: List<String> = emptyList(),
    relationState: SocialRelationState? = null,
    onAcceptWave: ((String) -> Unit)? = null,
    onDeclineWave: ((String) -> Unit)? = null,
    onCancelWave: ((String) -> Unit)? = null,
    onRemoveFriend: ((String) -> Unit)? = null,
    onReportPerson: (() -> Unit)? = null,
    onBlockPerson: (() -> Unit)? = null,
) {
    val primary = if (isDark) Color.fromHex("#F3ECE4") else Color.fromHex("#261D1A")
    val muted = if (isDark) Color.fromHex("#A39E96") else Color.fromHex("#5A4B43")
    val glassCardBg = if (isDark) Color.fromHex("#1C1F21").copy(alpha = 0.80f) else WaveyPalette.ivory.copy(alpha = 0.90f)
    val glassPillBg = if (isDark) Color.fromHex("#141618").copy(alpha = 0.72f) else WaveyPalette.ivory.copy(alpha = 0.86f)
    val borderColor = WaveyPalette.border(isDark).copy(alpha = 0.88f)
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Minimalist top bar: < Zur Liste | 1 / N | ⋯ | ✕
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(glassPillBg)
                    .border(1.dp, borderColor, CircleShape)
                    .clickable(onClick = onBack)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                Text("Zur Liste", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = primary)
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${currentIndex + 1} / $totalCount", style = WaveyTypography.mono(11f, FontWeight.Bold), color = muted)
                if (onReportPerson != null || onBlockPerson != null || (relationState is SocialRelationState.Accepted && onRemoveFriend != null)) {
                    Box {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(glassPillBg)
                                .border(1.dp, borderColor, CircleShape).clickable { menuExpanded = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Optionen", tint = muted, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            if (relationState is SocialRelationState.Accepted && onRemoveFriend != null) {
                                DropdownMenuItem(
                                    text = { Text("Verbindung lösen") },
                                    onClick = { menuExpanded = false; onRemoveFriend(relationState.friendshipId) },
                                )
                            }
                            onReportPerson?.let { report ->
                                DropdownMenuItem(
                                    text = { Text("Nutzer melden") },
                                    onClick = { menuExpanded = false; report() },
                                )
                            }
                            onBlockPerson?.let { block ->
                                DropdownMenuItem(
                                    text = { Text("Nutzer blockieren", color = WaveyPalette.terracotta) },
                                    onClick = { menuExpanded = false; block() },
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(glassPillBg)
                        .border(1.dp, borderColor, CircleShape).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Profil schließen", tint = muted, modifier = Modifier.size(15.dp))
                }
            }
        }

        // Mineral-glass hero profile card
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(glassCardBg)
                .border(1.dp, borderColor, RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(218.dp)) {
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
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = if (isDark) 0.30f else 0.16f),
                                Color.Transparent,
                                if (isDark) Color.fromHex("#1C1F21") else Color.Black.copy(alpha = 0.30f),
                            ),
                        ),
                    ),
                )
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color.fromHex("#12191B").copy(alpha = 0.80f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (person.isLiveNow) WaveyPalette.sage else WaveyPalette.ochre))
                    Text("${person.distanceLabel} · ${person.spot}", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.ivory)
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    Text(person.name, style = WaveyTypography.body(22f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${person.age}", style = WaveyTypography.body(15f, FontWeight.Medium), color = muted, modifier = Modifier.padding(bottom = 2.dp))
                }

                val description = person.moodAffinityNote.ifBlank { person.moodLabel }
                if (description.isNotBlank()) {
                    Text(description, style = WaveyTypography.body(13f), color = primary.copy(alpha = 0.88f))
                }

                SharedInterestsRow(tags = person.tags, activeWaveTags = activeWaveTags, isDark = isDark)

                CommunitySealBanner(
                    verifiedCount = verification?.count ?: 0,
                    isDark = isDark,
                    primary = primary,
                    glassPillBg = glassPillBg,
                    onInspectIdentityStamp = onInspectIdentityStamp,
                )

                // Bottom action row (Social Graph state + Karte)
                ProfileActionRow(
                    relationState = relationState,
                    isWaved = isWaved,
                    hasAcceptedMeeting = hasAcceptedMeeting,
                    isDark = isDark,
                    onToggleWave = onToggleWave,
                    onAcceptWave = onAcceptWave,
                    onDeclineWave = onDeclineWave,
                    onCancelWave = onCancelWave,
                    onRequestOrOpenMeeting = onRequestOrOpenMeeting,
                    onOpenOn3DMap = onOpenOn3DMap,
                )
            }
        }

        // Minimalist bottom navigation: clean chevrons + dynamic indicator dots
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).clip(CircleShape).clickable { onNavigate(-1) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Vorheriges Profil", tint = primary.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
            }
            val dotCount = totalCount.coerceIn(1, 6)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(dotCount) { idx ->
                    val isCurrent = idx == currentIndex % dotCount
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (isCurrent) 16.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrent) {
                                    if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta
                                } else {
                                    muted.copy(alpha = 0.35f)
                                },
                            )
                            .clickable { onNavigate(idx - (currentIndex % dotCount)) },
                    )
                }
            }
            Box(Modifier.size(36.dp).clip(CircleShape).clickable { onNavigate(1) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Nächstes Profil", tint = primary.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
            }
        }
    }
}
