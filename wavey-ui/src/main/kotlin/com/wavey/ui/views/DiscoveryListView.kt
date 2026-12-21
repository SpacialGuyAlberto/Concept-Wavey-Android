package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Waves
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.models.Person
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel

@Composable
fun DiscoveryListView(
    router: AppRouterViewModel,
    discoveryVM: DiscoveryViewModel,
    acceptedMeetingsCount: Int,
    isMatchesMode: Boolean,
    onToggleWave: (Person) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    var searchBarOpen by remember { mutableStateOf(false) }
    val list = discoveryVM.filteredPeople(
        sortByResonance = isMatchesMode,
        activeWaveTags = router.activeWaveTags,
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Filter Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WaveyPalette.interiorBackground(isDark))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DiscoveryTabButton(
                        title = "Nähe",
                        icon = Icons.Filled.LocationOn,
                        selected = !isMatchesMode,
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                        onClick = { router.activeRoute = AppRoute.NEARBY },
                    )
                    DiscoveryTabButton(
                        title = "Resonanz",
                        icon = Icons.Filled.Waves,
                        selected = isMatchesMode,
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                        onClick = { router.activeRoute = AppRoute.MATCHES },
                    )
                    DiscoveryTabButton(
                        title = "Zusagen ($acceptedMeetingsCount)",
                        icon = Icons.Filled.VerifiedUser,
                        selected = false,
                        tint = WaveyPalette.sage,
                        isDark = isDark,
                        modifier = Modifier.weight(1.25f),
                        onClick = { router.activeRoute = AppRoute.TREFFEN },
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (searchBarOpen) WaveyPalette.petrol else WaveyPalette.cardSurface(isDark))
                        .clickable { searchBarOpen = !searchBarOpen },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Suchen",
                        tint = if (searchBarOpen) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            if (searchBarOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (discoveryVM.searchQuery.isEmpty()) {
                            Text("Name, Café oder Interesse…", style = WaveyTypography.body(12.5f), color = WaveyPalette.secondaryText(isDark))
                        }
                        BasicTextField(
                            value = discoveryVM.searchQuery,
                            onValueChange = { discoveryVM.searchQuery = it },
                            singleLine = true,
                            textStyle = WaveyTypography.body(12.5f).copy(color = WaveyPalette.primaryText(isDark)),
                            cursorBrush = SolidColor(WaveyPalette.petrol),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (discoveryVM.searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = "Leeren",
                            tint = WaveyPalette.secondaryText(isDark),
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { discoveryVM.searchQuery = "" },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SeedPeopleData.userListChannels.forEach { ch ->
                    val active = discoveryVM.selectedChannel == ch
                    Text(
                        text = ch,
                        style = WaveyTypography.body(11f, FontWeight.SemiBold),
                        color = if (active) WaveyPalette.ivory else WaveyPalette.secondaryText(isDark),
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(if (active) WaveyPalette.petrol else WaveyPalette.cardSurface(isDark))
                            .clickable { discoveryVM.selectedChannel = ch }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(list, key = { it.id }) { person ->
                PreliminaryUserCard(
                    person = person,
                    isMatchesMode = isMatchesMode,
                    resonancePct = discoveryVM.resonance(person, router.activeWaveTags),
                    verifiedCount = discoveryVM.verifications[person.id]?.count ?: 8,
                    isWaved = person.id in discoveryVM.wavedIds,
                    isDark = isDark,
                    onOpenProfile = { discoveryVM.selectedPersonId = person.id },
                    onToggleWave = { onToggleWave(person) },
                )
            }
            if (list.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Keine passende Welle gefunden", style = WaveyTypography.serif(22f), color = WaveyPalette.primaryText(isDark))
                        Text(
                            text = "Filter zurücksetzen",
                            style = WaveyTypography.body(12f, FontWeight.Bold),
                            color = WaveyPalette.ivory,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(WaveyPalette.petrol)
                                .clickable {
                                    discoveryVM.selectedChannel = "Alle"
                                    discoveryVM.searchQuery = ""
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveryTabButton(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    tint: Color = WaveyPalette.petrol,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val contentColor = when {
        selected -> WaveyPalette.ivory
        tint == WaveyPalette.sage -> WaveyPalette.sage
        else -> WaveyPalette.secondaryText(isDark)
    }
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(if (selected) tint else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(12.dp))
        Text(title, style = WaveyTypography.body(10.5f, FontWeight.Bold), color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PreliminaryUserCard(
    person: Person,
    isMatchesMode: Boolean,
    resonancePct: Int,
    verifiedCount: Int,
    isWaved: Boolean,
    isDark: Boolean,
    onOpenProfile: () -> Unit,
    onToggleWave: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenProfile)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatarView(
            person = person,
            size = 64.dp,
            teardropFrame = true,
            showLiveDot = person.isLiveNow,
            isDark = isDark,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isMatchesMode) "$resonancePct% Resonanz · ${person.area}" else "${person.distanceLabel} · ${person.spot}",
                    style = WaveyTypography.body(11f, FontWeight.SemiBold),
                    color = WaveyPalette.petrol,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (verifiedCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.sage.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = WaveyPalette.sage, modifier = Modifier.size(10.dp))
                        Text("${verifiedCount}×", style = WaveyTypography.mono(9.5f), color = WaveyPalette.sage)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                Text(person.name, style = WaveyTypography.serif(24f), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${person.age}", style = WaveyTypography.body(14f, FontWeight.Medium), color = WaveyPalette.secondaryText(isDark))
            }

            Text(
                text = person.tags.joinToString(" · "),
                style = WaveyTypography.body(12f, FontWeight.Medium),
                color = WaveyPalette.secondaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isWaved) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                .clickable(onClick = onToggleWave),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isWaved) Icons.Filled.Check else Icons.Filled.Waves,
                contentDescription = "Welle senden",
                tint = if (isWaved) WaveyPalette.ivory else WaveyPalette.petrol,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
