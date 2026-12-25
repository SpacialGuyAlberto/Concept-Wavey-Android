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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BookmarkBorder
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
import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.CalendarEvent
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun AgendaTabPill(title: String, active: Boolean, isDark: Boolean, onClick: () -> Unit) {
    Text(
        text = title,
        style = WaveyTypography.body(10.5f, FontWeight.Bold),
        color = if (active) WaveyPalette.ivory else WaveyPalette.secondaryText(isDark),
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(if (active) WaveyPalette.petrol else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 4.5.dp),
    )
}

@Composable
internal fun ExpandedEventRow(ev: CalendarEvent, router: AppRouterViewModel, mapVM: MapCalendarViewModel) {
    val isDark = router.isDark
    val place = mapVM.placeById(ev.placeId)
    val isSaved = ev.id in mapVM.savedEventIds
    val isSel = ev.id == mapVM.selectedEventId
    val shape = RoundedCornerShape(21.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isDark) Color.fromHex("#11191C").copy(alpha = if (isSel) 0.72f else 0.56f)
                else Color.fromHex("#F5EFE7").copy(alpha = 0.88f),
            )
            .border(
                width = if (isSel) 1.3.dp else 1.dp,
                color = if (isSel) WaveyPalette.petrol.copy(alpha = 0.85f) else if (isDark) Color.fromHex("#2B3B3F") else Color.fromHex("#DDD1C4"),
                shape = shape,
            ),
    ) {
        EventCardTopGalleryView(
            images = SeedEventsData.galleryImages(ev),
            stampKind = ev.stampKind,
            badgeText = ev.seatsLabel,
            height = 112.dp,
            modifier = Modifier.clickable {
                mapVM.selectedDayOffset = ev.dayOffset
                mapVM.selectedEventId = ev.id
                mapVM.detailEvent = ev
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (mapVM.expandedAgendaTab == "all") {
                        "${mapVM.compactDateLabel(ev.dayOffset).uppercase()} · ${ev.time} UHR"
                    } else {
                        "${ev.time} UHR"
                    },
                    style = WaveyTypography.mono(9.5f),
                    color = Color.fromHex(ev.colorHex),
                )
                Text(
                    text = ev.title,
                    style = WaveyTypography.serif(20f),
                    color = WaveyPalette.primaryText(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        mapVM.selectedEventId = ev.id
                        mapVM.detailEvent = ev
                    },
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (isDark) Color.fromHex("#152326").copy(alpha = 0.76f) else Color.fromHex("#FAF6F0"))
                        .border(0.9.dp, if (isDark) Color.fromHex("#314549") else Color.fromHex("#D3C7B9"), RoundedCornerShape(percent = 50))
                        .clickable {
                            mapVM.focusOnPlace(place, event = ev)
                            router.showToast("${place.name} auf der 3D-Karte")
                        }
                        .padding(horizontal = 9.dp, vertical = 3.5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"), modifier = Modifier.size(11.dp))
                    Text("${place.name} · ${place.distanceLabel}", style = WaveyTypography.body(11f, FontWeight.SemiBold), color = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"), maxLines = 1)
                }
            }

            Box(
                modifier = Modifier
                    .size(33.dp)
                    .clip(CircleShape)
                    .background(if (isSaved) WaveyPalette.petrol else Color.Transparent)
                    .border(1.dp, if (isSaved) WaveyPalette.petrol else if (isDark) Color.fromHex("#314346") else Color.fromHex("#D3C7B9"), CircleShape)
                    .clickable {
                        val nowSaved = mapVM.toggleSaved(ev)
                        router.showToast(if (nowSaved) "${ev.title} gemerkt" else "${ev.title} entfernt")
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Merken",
                    tint = if (isSaved) WaveyPalette.ivory else WaveyPalette.secondaryText(isDark),
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
