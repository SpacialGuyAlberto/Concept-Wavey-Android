package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.MapPlace
import com.wavey.core.shared.AnalogEmojiID
import com.wavey.ui.designsystem.AnalogReactionCapsuleBar
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCard

@Composable
fun EventDetailSheetView(
    event: CalendarEvent,
    place: MapPlace,
    dayHeader: String,
    isSaved: Boolean,
    selectedReaction: AnalogEmojiID?,
    isDark: Boolean,
    routeDistanceLabel: String? = null,
    onToggleSave: () -> Unit,
    onSelectReaction: (AnalogEmojiID) -> Unit,
    onShowOnMap: () -> Unit,
    onEditRoute: (() -> Unit)? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onReportEvent: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 26.dp, tintOpacity = 0.68f),
    ) {
        EventCardTopGalleryView(
            images = SeedEventsData.galleryImages(event),
            stampKind = event.stampKind,
            badgeText = event.seatsLabel,
            height = 186.dp,
            onClose = onClose,
        )

        Column(
            modifier = Modifier
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "${dayHeader.uppercase()} · ${event.time} UHR",
                    style = WaveyTypography.mono(10f).copy(letterSpacing = 1.sp),
                    color = WaveyPalette.ochre,
                )
                Text(event.title, style = WaveyTypography.serif(25f), color = WaveyPalette.primaryText(isDark))
                Text(event.description, style = WaveyTypography.body(12.5f), color = WaveyPalette.secondaryText(isDark))
            }

            // Location Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (isDark) Color.fromHex("#0E1518").copy(alpha = 0.65f) else WaveyPalette.subtleSurface(false))
                    .border(1.dp, if (isDark) Color.fromHex("#2B3D41") else Color.fromHex("#DDD1C4"), RoundedCornerShape(15.dp))
                    .clickable(onClick = onShowOnMap)
                    .padding(11.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = place.stampKind, size = 32.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(place.name, style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                    Text("${place.area} · ${place.distanceLabel}", style = WaveyTypography.body(11f), color = WaveyPalette.secondaryText(isDark))
                }
                Text("Auf Karte →", style = WaveyTypography.mono(10.5f), color = WaveyPalette.petrol)
            }

            // Outdoor Smart Route Timeline (if event has waypoints or supports outdoor route)
            if (event.routeWaypoints.isNotEmpty() || (event.supportsOutdoorRoute && onEditRoute != null)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(WaveyPalette.editorialCardSurface(isDark))
                        .border(1.dp, WaveyPalette.editorialBorder(isDark), RoundedCornerShape(15.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Route, contentDescription = null, tint = WaveyPalette.editorialAccent(isDark), modifier = Modifier.size(15.dp))
                        Text(
                            text = buildString {
                                append("OUTDOOR-ROUTE")
                                if (!routeDistanceLabel.isNullOrBlank()) append(" · $routeDistanceLabel")
                            },
                            style = WaveyTypography.mono(9.5f),
                            color = WaveyPalette.editorialAccent(isDark),
                            modifier = Modifier.weight(1f),
                        )
                        if (onEditRoute != null) {
                            Text(
                                text = if (event.routeWaypoints.isEmpty()) "Route planen" else "Bearbeiten",
                                style = WaveyTypography.body(11.5f, FontWeight.Bold),
                                color = WaveyPalette.editorialAccent(isDark),
                                modifier = Modifier.clickable(onClick = onEditRoute),
                            )
                        }
                    }

                    event.routeWaypoints.forEachIndexed { idx, wp ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (wp.isSpecialSubEvent) WaveyPalette.ochre else if (idx == 0) WaveyPalette.editorialAccent(isDark) else WaveyPalette.sage),
                            )
                            Text(wp.timeLabel, style = WaveyTypography.mono(10f), color = WaveyPalette.secondaryText(isDark))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(wp.label, style = WaveyTypography.body(12f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (wp.activityNote.isNotBlank()) {
                                    Text(
                                        text = if (wp.isSpecialSubEvent) "★ ${wp.activityNote}" else wp.activityNote,
                                        style = WaveyTypography.body(10.5f),
                                        color = if (wp.isSpecialSubEvent) WaveyPalette.ochre else WaveyPalette.secondaryText(isDark),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Normal-Event Sub-Schedule Timeline
            if (event.scheduleItems.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(WaveyPalette.editorialCardSurface(isDark))
                        .border(1.dp, WaveyPalette.editorialBorder(isDark), RoundedCornerShape(15.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text("ZEITPLAN", style = WaveyTypography.mono(9.5f), color = WaveyPalette.editorialAccent(isDark))
                    event.scheduleItems.forEach { item ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.timeLabel, style = WaveyTypography.mono(10f), color = WaveyPalette.secondaryText(isDark))
                            if (item.isSpecialSubEvent) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(12.dp))
                            }
                            Text(
                                text = item.title,
                                style = WaveyTypography.body(12f, if (item.isSpecialSubEvent) FontWeight.Bold else FontWeight.Normal),
                                color = if (item.isSpecialSubEvent) WaveyPalette.ochre else WaveyPalette.primaryText(isDark),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("DEINE 2D-REAKTION ZUM EVENT", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
                AnalogReactionCapsuleBar(selected = selectedReaction, isDark = isDark, compact = true, onSelect = onSelectReaction)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.petrol)
                    .clickable(onClick = onToggleSave),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (isSaved) Icons.Filled.Check else Icons.Filled.Bookmark, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                Text(if (isSaved) "Im Kalender gemerkt ✓" else "Termin merken", style = WaveyTypography.body(13.5f, FontWeight.Bold), color = WaveyPalette.ivory)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.petrol)
                .clickable(onClick = onToggleSave),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (isSaved) Icons.Filled.Check else Icons.Filled.Bookmark, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
            Text(if (isSaved) "Im Kalender gemerkt ✓" else "Termin merken", style = WaveyTypography.body(13.5f, FontWeight.Bold), color = WaveyPalette.ivory)
        }

        if (onReportEvent != null) {
            Text(
                text = "Event melden",
                style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                color = WaveyPalette.terracotta,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(onClick = onReportEvent)
                    .padding(vertical = 4.dp),
            )
        }
    }
}

