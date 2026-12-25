package com.wavey.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wavey.core.data.SeedPeopleData
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.MapPlace
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.map.MapCalendarViewModel
import com.wavey.ui.map.openComposer
import com.wavey.ui.map.setEventReaction
import com.wavey.ui.map.toggleSaved
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun SmartCalendarEventsSection(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    weekEvents: List<CalendarEvent>,
    openReactionEventId: String?,
    onToggleReactionEventId: (String?) -> Unit,
    onFocusPlaceOnMap: (MapPlace, CalendarEvent) -> Unit,
    cardBg: Color,
    cardBorder: Color,
    primaryTitleColor: Color,
    secondaryMetaColor: Color,
) {
    val isDark = router.isDark

    // Category Chips
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SeedPeopleData.calendarCategories.forEach { cat ->
            val active = mapVM.calendarCategory == cat
            val chipFill = if (active) Color.fromHex(if (isDark) "#C99853" else "#261D1A") else cardBg
            val chipBorder = if (active) chipFill else cardBorder
            val chipText = if (active) Color.fromHex(if (isDark) "#1A1307" else "#FAF6F0") else secondaryMetaColor

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(chipFill)
                    .border(1.dp, chipBorder, RoundedCornerShape(percent = 50))
                    .clickable { mapVM.calendarCategory = cat }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(categoryIcon(cat), contentDescription = null, tint = chipText, modifier = Modifier.size(14.dp))
                Text(cat.uppercase(), style = WaveyTypography.mono(11f, FontWeight.SemiBold), color = chipText)
            }
        }
    }

    if (weekEvents.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WaveyFlatStampView(kind = FlatStampKind.CAFE, size = 42.dp)
            Text(
                text = "Keine Pläne mehr ab ${mapVM.formattedDayHeader(mapVM.selectedDayOffset)} in dieser Woche",
                style = WaveyTypography.body(13f, FontWeight.Bold),
                color = primaryTitleColor,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Wochenstart zeigen",
                    style = WaveyTypography.body(11.5f, FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex("#3E92A3"))
                        .clickable {
                            mapVM.selectedDayOffset = mapVM.calendarWeekStart
                            mapVM.calendarCategory = "Alle"
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
                Text(
                    text = "+ Plan",
                    style = WaveyTypography.body(11.5f, FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex("#B3644B"))
                        .clickable { mapVM.openComposer(mapVM.selectedDayOffset) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            weekEvents.forEach { ev ->
                val place = mapVM.placeById(ev.placeId)
                val attendees = ev.attendees.mapNotNull { discoveryVM.personById(it) }
                val barOpen = openReactionEventId == ev.id
                val dayKicker = when (ev.dayOffset) {
                    0 -> "HEUTE"
                    1 -> "MORGEN"
                    else -> mapVM.compactDateLabel(ev.dayOffset).uppercase()
                }
                SmartCalendarEventCardView(
                    event = ev,
                    place = place,
                    attendees = attendees,
                    dayKicker = dayKicker,
                    isSaved = ev.id in mapVM.savedEventIds,
                    selectedReaction = mapVM.eventReactions[ev.id],
                    reactionBarOpen = barOpen,
                    isDark = isDark,
                    onOpenDetail = { mapVM.detailEvent = ev },
                    onFocusPlace = { onFocusPlaceOnMap(place, ev) },
                    onToggleSave = {
                        val nowSaved = mapVM.toggleSaved(ev)
                        router.showToast(if (nowSaved) "${ev.title} gemerkt" else "${ev.title} entfernt")
                    },
                    onToggleReactionBar = { onToggleReactionEventId(if (barOpen) null else ev.id) },
                    onSelectReaction = { emoji ->
                        mapVM.setEventReaction(ev.id, emoji)
                        onToggleReactionEventId(null)
                        router.showToast("Reaktion „${emoji.label}“ gespeichert")
                    },
                )
            }
        }
    }
}

private fun categoryIcon(cat: String): ImageVector = when (cat) {
    "Coffee" -> Icons.Filled.LocalCafe
    "Music" -> Icons.Filled.MusicNote
    "Outdoors" -> Icons.Filled.Landscape
    "Creative" -> Icons.Filled.Draw
    else -> Icons.Filled.CalendarMonth
}
