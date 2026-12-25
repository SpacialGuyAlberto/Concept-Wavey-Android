package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.data.SeedEventsData
import com.wavey.core.discovery.Person
import com.wavey.core.map.MapPlace
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCard

@Composable
fun EventComposerModalView(
    mapVM: MapCalendarViewModel,
    people: List<Person>,
    isDark: Boolean,
    onPreviewPlaceOnMap: (MapPlace) -> Unit,
    onStartPickingLocationOnMap: () -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTheme = mapVM.activeComposerTheme
    val activePlace = mapVM.activeComposerPlace
    val quickTimes = listOf("17:30", "18:30", "19:30", "20:30")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 26.dp, tintOpacity = 0.52f),
    ) {
        // 1. Editable Event Profile Photo Gallery Header
        EventCardTopGalleryView(
            images = mapVM.composerImages,
            stampKind = activeTheme.stampKind,
            badgeText = "${mapVM.compactDateLabel(mapVM.composerDayOffset)} · ${mapVM.composerTime}",
            height = 186.dp,
            editable = true,
            onClose = onClose,
            onOpenGalleryPicker = { mapVM.composerPhotoPickerOpen = !mapVM.composerPhotoPickerOpen },
            onRemoveCurrentImage = { idx -> mapVM.removeComposerImage(idx) },
            onPickPhotoUri = { uri -> mapVM.addPickedPhotoUri(uri) },
        )

        // 2. Scrollable Form Content
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            if (mapVM.composerPhotoPickerOpen) {
                CuratedPhotoPickerDrawer(mapVM = mapVM, isDark = isDark)
            }

            // Theme & Quick Times
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("THEMA WÄHLEN", style = WaveyTypography.mono(10f).copy(letterSpacing = 1.sp), color = WaveyPalette.secondaryText(isDark))
                    Spacer(modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        quickTimes.forEach { t ->
                            val active = mapVM.composerTime == t
                            Text(
                                text = t,
                                style = WaveyTypography.mono(10f),
                                color = if (active) Color.fromHex("#1D1405") else WaveyPalette.secondaryText(isDark),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (active) WaveyPalette.ochre else if (isDark) Color.fromHex("#0E1416").copy(alpha = 0.68f) else Color.fromHex("#EFE8DE"))
                                    .clickable { mapVM.composerTime = t }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeedEventsData.themes.chunked(2).forEach { rowThemes ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowThemes.forEach { theme ->
                                val isSel = theme.id == mapVM.composerThemeId
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSel) {
                                                if (isDark) Color.fromHex("#192C30").copy(alpha = 0.82f) else Color.fromHex("#E5F2F3")
                                            } else {
                                                if (isDark) Color.fromHex("#0E1416").copy(alpha = 0.56f) else Color.fromHex("#EFE8DE").copy(alpha = 0.80f)
                                            },
                                        )
                                        .border(
                                            width = if (isSel) 1.3.dp else 1.dp,
                                            color = if (isSel) WaveyPalette.petrol else if (isDark) Color.fromHex("#263538") else Color.fromHex("#DDD1C4"),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { mapVM.selectComposerTheme(theme) }
                                        .padding(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    WaveyFlatStampView(kind = theme.stampKind, size = 28.dp)
                                    Text(
                                        text = theme.shortLabel,
                                        style = WaveyTypography.body(12.5f, FontWeight.Bold),
                                        color = WaveyPalette.primaryText(isDark),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isSel) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Location Section
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "STANDORT (KLICK ZEIGT ORT AUF KARTE)",
                        style = WaveyTypography.mono(9.5f),
                        color = WaveyPalette.secondaryText(isDark),
                        modifier = Modifier.weight(1f),
                    )
                    Row(
                        modifier = Modifier.clickable(onClick = onStartPickingLocationOnMap),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(12.dp))
                        Text("Frei auf Karte tippen", style = WaveyTypography.mono(10f), color = WaveyPalette.petrol)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(if (isDark) Color.fromHex("#142226").copy(alpha = 0.72f) else Color.fromHex("#E6F2F3"))
                        .border(1.1.dp, WaveyPalette.petrol.copy(alpha = 0.62f), RoundedCornerShape(15.dp))
                        .clickable { onPreviewPlaceOnMap(activePlace) }
                        .padding(11.dp),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(WaveyPalette.petrol.copy(alpha = 0.88f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(activePlace.name, style = WaveyTypography.body(13.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1)
                        Text("${activePlace.area} · ${activePlace.distanceLabel}", style = WaveyTypography.body(11.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1)
                    }
                    Text(
                        text = "Auf Karte →",
                        style = WaveyTypography.mono(10f),
                        color = if (isDark) Color.fromHex("#84CCD8") else WaveyPalette.petrol,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.petrol.copy(alpha = 0.20f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    mapVM.places.forEach { place ->
                        val selected = place.id == mapVM.composerPlaceId
                        Text(
                            text = place.name,
                            style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                            color = if (selected) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(if (selected) WaveyPalette.petrol else if (isDark) Color.fromHex("#0E1416").copy(alpha = 0.58f) else Color.fromHex("#EFE8DE"))
                                .border(1.dp, if (selected) WaveyPalette.petrol else if (isDark) Color.fromHex("#28373A") else Color.fromHex("#DDD1C4"), RoundedCornerShape(percent = 50))
                                .clickable { mapVM.selectComposerPlace(place) }
                                .padding(horizontal = 12.dp, vertical = 6.5.dp),
                        )
                    }
                }
            }

            EventComposerFriendsAndVisibility(
                mapVM = mapVM,
                people = people,
                isDark = isDark,
            )
        }

        // 3. Pinned Bottom Glass Publish Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) Color.fromHex("#10171A").copy(alpha = 0.68f) else Color.fromHex("#FAF6F0").copy(alpha = 0.85f)),
        ) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 12.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (mapVM.composerIsPublic) WaveyPalette.sage else WaveyPalette.petrol)
                    .clickable(onClick = onSubmit),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                Text(
                    text = if (mapVM.composerIsPublic) "„${activeTheme.shortLabel}“ veröffentlichen" else "Privaten Plan erstellen",
                    style = WaveyTypography.body(14f, FontWeight.Bold),
                    color = WaveyPalette.ivory,
                )
            }
        }
    }
}
