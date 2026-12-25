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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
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
import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun DockEventPhotoCard(
    ev: CalendarEvent,
    singleCard: Boolean,
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
) {
    val isDark = router.isDark
    val place = mapVM.placeById(ev.placeId)
    val isSel = ev.id == mapVM.selectedEventId
    val isSaved = ev.id in mapVM.savedEventIds
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .width(if (singleCard) 340.dp else 296.dp)
            .clip(shape)
            .background(
                if (isDark) Color.fromHex("#11191C").copy(alpha = if (isSel) 0.70f else 0.56f)
                else WaveyPalette.subtleSurface(false).copy(alpha = 0.86f),
            )
            .border(
                width = if (isSel) 1.5.dp else 1.dp,
                color = if (isSel) WaveyPalette.petrol else WaveyPalette.border(isDark).copy(alpha = 0.75f),
                shape = shape,
            ),
    ) {
        EventCardTopGalleryView(
            images = SeedEventsData.galleryImages(ev),
            stampKind = ev.stampKind,
            badgeText = "${ev.time} Uhr · ${ev.seatsLabel}",
            height = 92.dp,
            modifier = Modifier.clickable {
                if (mapVM.selectedEventId != ev.id) {
                    mapVM.selectedEventId = ev.id
                    mapVM.cameraGeoCenter = place.geo
                    mapVM.cameraDistance = 1950.0
                    mapVM.cameraTrigger += 1
                } else {
                    mapVM.detailEvent = ev
                }
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = ev.title,
                    style = WaveyTypography.serif(19f),
                    color = WaveyPalette.primaryText(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        mapVM.selectedEventId = ev.id
                        mapVM.detailEvent = ev
                    },
                )
                Row(
                    modifier = Modifier.clickable {
                        mapVM.focusOnPlace(place, event = ev)
                        router.showToast("${place.name} fokussiert")
                    },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"), modifier = Modifier.size(12.dp))
                    Text("${place.name} · ${place.distanceLabel}", style = WaveyTypography.body(11f, FontWeight.SemiBold), color = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"), maxLines = 1)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(CircleShape)
                        .background(if (isSaved) WaveyPalette.petrol else Color.Transparent)
                        .border(1.dp, if (isSaved) WaveyPalette.petrol else WaveyPalette.border(isDark), CircleShape)
                        .clickable {
                            val saved = mapVM.toggleSaved(ev)
                            router.showToast(if (saved) "${ev.title} gemerkt" else "${ev.title} entfernt")
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Merken",
                        tint = if (isSaved) WaveyPalette.ivory else WaveyPalette.secondaryText(isDark),
                        modifier = Modifier.size(14.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(CircleShape)
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable {
                            mapVM.selectedEventId = ev.id
                            mapVM.detailEvent = ev
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Details", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
internal fun FocusedPersonBar(
    person: Person,
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    onOpenPersonProfile: (Person) -> Unit,
) {
    val isDark = router.isDark
    val waved = person.id in discoveryVM.wavedIds
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WaveyPalette.subtleSurface(isDark).copy(alpha = 0.88f))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).clickable { onOpenPersonProfile(person) },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileAvatarView(person = person, size = 40.dp, teardropFrame = true, showLiveDot = person.isLiveNow, isDark = isDark)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("TREFFPUNKT · ${person.distanceLabel}", style = WaveyTypography.mono(9.5f), color = WaveyPalette.petrol)
                Text("${person.name} · ${person.spot}", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(
            text = if (waved) "Welle ✓" else "Welle senden",
            style = WaveyTypography.body(11.5f, FontWeight.Bold),
            color = WaveyPalette.ivory,
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(if (waved) WaveyPalette.sage else WaveyPalette.petrol)
                .clickable {
                    val sent = discoveryVM.toggleWave(person)
                    router.showToast(if (sent) "Welle an ${person.firstName} gesendet" else "Welle zurückgenommen")
                }
                .padding(horizontal = 12.dp, vertical = 7.dp),
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.18f))
                .clickable { mapVM.focusedMapPersonId = null },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(14.dp))
        }
    }
}
