package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.models.AnalogEmojiID
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.MapPlace
import com.wavey.core.repositories.SeedEventsData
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
    onToggleSave: () -> Unit,
    onSelectReaction: (AnalogEmojiID) -> Unit,
    onShowOnMap: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 26.dp, tintOpacity = 0.62f),
    ) {
        EventCardTopGalleryView(
            images = SeedEventsData.galleryImages(event),
            stampKind = event.stampKind,
            badgeText = event.seatsLabel,
            height = 190.dp,
            onClose = onClose,
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "${dayHeader.uppercase()} · ${event.time} UHR",
                    style = WaveyTypography.mono(10f).copy(letterSpacing = 1.sp),
                    color = WaveyPalette.ochre,
                )
                Text(event.title, style = WaveyTypography.serif(26f), color = WaveyPalette.primaryText(isDark))
                Text(event.description, style = WaveyTypography.body(12.5f), color = WaveyPalette.secondaryText(isDark))
            }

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

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("DEINE 2D-REAKTION ZUM EVENT", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
                AnalogReactionCapsuleBar(
                    selected = selectedReaction,
                    isDark = isDark,
                    compact = true,
                    onSelect = onSelectReaction,
                )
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
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Check else Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = WaveyPalette.ivory,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (isSaved) "Im Kalender gemerkt ✓" else "Termin merken",
                    style = WaveyTypography.body(13.5f, FontWeight.Bold),
                    color = WaveyPalette.ivory,
                )
            }
        }
    }
}
