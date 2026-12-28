package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.MapPlace
import com.wavey.core.map.RouteWaypoint
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun NearbyPersonPinView(person: Person, isFocused: Boolean, isDark: Boolean) {
    Column(
        modifier = Modifier.scale(if (isFocused) 1.08f else 1.0f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ProfileAvatarView(
            person = person,
            size = if (isFocused) 44.dp else 34.dp,
            teardropFrame = true,
            showLiveDot = person.isLiveNow,
            isDark = isDark,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (isFocused) WaveyPalette.petrol
                    else if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.82f)
                    else Color.fromHex("#FAF6F0").copy(alpha = 0.88f),
                )
                .border(0.9.dp, if (isFocused) WaveyPalette.ivory.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f), RoundedCornerShape(percent = 50))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (person.isLiveNow) {
                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(WaveyPalette.sage))
            }
            Text(
                text = "${person.firstName} · ${person.distanceLabel}",
                style = WaveyTypography.mono(8.5f),
                color = if (isFocused || isDark) WaveyPalette.ivory else Color.fromHex("#221B18"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .width(1.8.dp)
                .height(if (isFocused) 9.dp else 6.dp)
                .background(if (isFocused) WaveyPalette.petrol else WaveyPalette.ochre.copy(alpha = 0.75f)),
        )
    }
}

@Composable
internal fun ActiveEventPinView(event: CalendarEvent, place: MapPlace, isSelected: Boolean, isDark: Boolean) {
    val shortVenue = place.name.split(" ").firstOrNull() ?: place.name
    val eventColor = Color.fromHex(event.colorHex)

    Column(
        modifier = Modifier.scale(if (isSelected) 1.06f else 1.0f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                PublishedPinRadarHalo(color = eventColor, baseSize = 40.dp)
                Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(eventColor.copy(alpha = 0.28f)))
            }
            WaveyFlatStampView(
                kind = event.stampKind,
                size = if (isSelected) 40.dp else 35.dp,
                modifier = Modifier
                    .shadow(if (isSelected) 8.dp else 5.dp, CircleShape)
                    .border(if (isSelected) 2.2.dp else 1.4.dp, WaveyPalette.ivory, CircleShape),
            )
        }
        Text(
            text = "${event.time} · $shortVenue",
            style = WaveyTypography.mono(9f),
            color = if (isSelected || isDark) WaveyPalette.ivory else Color.fromHex("#221B18"),
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (isSelected) Color.fromHex("#1A1412").copy(alpha = 0.92f)
                    else if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.84f)
                    else Color.fromHex("#FAF6F0").copy(alpha = 0.90f),
                )
                .border(1.dp, if (isSelected) eventColor else Color.White.copy(alpha = 0.24f), RoundedCornerShape(percent = 50))
                .padding(horizontal = 7.dp, vertical = 3.dp),
        )
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(if (isSelected) 11.dp else 8.dp)
                .background(if (isSelected) eventColor else WaveyPalette.ivory.copy(alpha = 0.75f)),
        )
    }
}

@Composable
internal fun RouteWaypointPinView(
    waypoint: RouteWaypoint,
    index: Int,
    totalCount: Int,
    isDark: Boolean,
) {
    val badgeColor = when {
        waypoint.isSpecialSubEvent -> WaveyPalette.ochre
        index == 0 -> WaveyPalette.editorialAccent(isDark)
        index == totalCount - 1 -> WaveyPalette.terracotta
        else -> WaveyPalette.sage
    }
    val stepTag = when {
        index == 0 -> "START"
        index == totalCount - 1 -> "ZIEL"
        else -> "#${index + 1}"
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.fromHex("#101718").copy(alpha = 0.90f))
                .border(1.2.dp, badgeColor, RoundedCornerShape(percent = 50))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (waypoint.isSpecialSubEvent) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(10.dp))
            }
            Text("$stepTag · ${waypoint.timeLabel}", style = WaveyTypography.mono(8.5f), color = WaveyPalette.ivory)
        }
        if (waypoint.activityNote.isNotBlank()) {
            Text(
                text = waypoint.activityNote,
                style = WaveyTypography.body(8.5f, FontWeight.SemiBold),
                color = WaveyPalette.ivory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 128.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.92f))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(16.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(badgeColor)
                .border(2.dp, WaveyPalette.ivory, CircleShape),
        )
    }
}

@Composable
internal fun DraftLocationPinView(title: String, stampKind: FlatStampKind, isDark: Boolean) {
    val accent = WaveyPalette.editorialAccent(isDark)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        WaveyFlatStampView(
            kind = stampKind,
            size = 38.dp,
            modifier = Modifier
                .shadow(8.dp, CircleShape)
                .border(2.dp, accent, CircleShape),
        )
        Text(
            text = title,
            style = WaveyTypography.mono(9f),
            color = WaveyPalette.ivory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = 150.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.fromHex("#101718").copy(alpha = 0.92f))
                .border(1.dp, accent, RoundedCornerShape(percent = 50))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )
        Box(modifier = Modifier.width(2.dp).height(10.dp).background(accent))
    }
}

@Composable
internal fun SearchedGeoPinView(location: ResolvedGeoLocation, isDark: Boolean) {
    val accent = WaveyPalette.editorialAccent(isDark)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(accent)
                .border(2.dp, WaveyPalette.ivory, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.fromHex("#101718"), modifier = Modifier.size(18.dp))
        }
        Text(
            text = "${location.title} · ${location.distanceLabel}",
            style = WaveyTypography.mono(8.5f),
            color = WaveyPalette.ivory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = 165.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.fromHex("#101718").copy(alpha = 0.90f))
                .border(1.dp, accent, RoundedCornerShape(percent = 50))
                .padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}
