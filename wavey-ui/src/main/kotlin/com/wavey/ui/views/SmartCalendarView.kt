package com.wavey.ui.views

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.FlatStampKind
import com.wavey.core.models.MapPlace
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel
import com.wavey.ui.viewmodels.MapCalendarViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartCalendarView(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    onFocusPlaceOnMap: (MapPlace, CalendarEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val baseBg = Color.fromHex(if (isDark) "#141618" else "#EDE5DC")
    val cardBg = Color.fromHex(if (isDark) "#1C1F21" else "#FAF6F0")
    val cardBorder = Color.fromHex(if (isDark) "#363A3D" else "#C9BBAE")
    val inactiveCellBg = Color.fromHex(if (isDark) "#141618" else "#EFE9E1")
    val primaryTitleColor = Color.fromHex(if (isDark) "#F3ECE4" else "#261D1A")
    val secondaryMetaColor = Color.fromHex(if (isDark) "#A39E96" else "#5A4B43")
    val kickerColor = Color.fromHex(if (isDark) "#C99853" else "#B3644B")

    var openReactionEventId by remember { mutableStateOf<String?>(null) }
    val weekEvents = mapVM.smartCalendarEvents

    LaunchedEffect(Unit) {
        mapVM.syncCalendarWeekToSelectedDay()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "PROGRAMM-ARCHIV",
                    style = WaveyTypography.mono(10f).copy(letterSpacing = 1.4.sp),
                    color = kickerColor,
                )
                Text("Deine Woche im Kiez", style = WaveyTypography.serif(28f), color = primaryTitleColor)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex("#B3644B"))
                        .clickable { mapVM.openComposer(mapVM.selectedDayOffset) }
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Plan", style = WaveyTypography.body(12f, FontWeight.Bold), color = Color.White)
                }
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex(if (isDark) "#1C1F21" else "#FAF6F0"))
                        .border(1.dp, Color.fromHex(if (isDark) "#383C3F" else "#C9BBAE"), RoundedCornerShape(percent = 50))
                        .clickable { router.activeRoute = AppRoute.MAP }
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, tint = Color.fromHex(if (isDark) "#7EC4CF" else "#2A5C66"), modifier = Modifier.size(14.dp))
                    Text("3D-Karte", style = WaveyTypography.body(12f, FontWeight.Bold), color = Color.fromHex(if (isDark) "#7EC4CF" else "#2A5C66"))
                }
            }
        }

        // Weekly Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(mapVM.fullMonthYearLabel(mapVM.calendarWeekStart), style = WaveyTypography.mono(12f), color = primaryTitleColor)
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "HEUTE",
                        style = WaveyTypography.mono(11f),
                        color = Color.fromHex("#3E92A3"),
                        modifier = Modifier
                            .clickable {
                                mapVM.calendarWeekStart = 0
                                mapVM.selectedDayOffset = 0
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .alpha(if (mapVM.calendarWeekStart == 0) 0.30f else 1.0f)
                            .clip(CircleShape)
                            .border(1.dp, primaryTitleColor.copy(alpha = 0.20f), CircleShape)
                            .clickable(enabled = mapVM.calendarWeekStart > 0) { mapVM.shiftCalendarWeek(-7) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Vorherige Woche", tint = primaryTitleColor, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .alpha(if (mapVM.calendarWeekStart >= 21) 0.30f else 1.0f)
                            .clip(CircleShape)
                            .border(1.dp, primaryTitleColor.copy(alpha = 0.20f), CircleShape)
                            .clickable(enabled = mapVM.calendarWeekStart < 21) { mapVM.shiftCalendarWeek(7) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Nächste Woche", tint = primaryTitleColor, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (idx in 0 until 7) {
                    val offset = mapVM.calendarWeekStart + idx
                    val active = mapVM.selectedDayOffset == offset
                    val hasEvent = mapVM.events.any { it.dayOffset == offset }
                    val dayDate = mapVM.dateAt(offset)
                    val abbrev = dayDate.format(DateTimeFormatter.ofPattern("EE", Locale.GERMANY))
                        .replace(".", "").uppercase(Locale.GERMANY).take(2)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Color.fromHex("#B3644B") else inactiveCellBg)
                            .combinedClickable(
                                onClick = { mapVM.selectedDayOffset = offset },
                                onLongClick = { mapVM.openComposer(offset) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    ) {
                        Text(abbrev, style = WaveyTypography.mono(9.5f), color = if (active) Color.White else secondaryMetaColor)
                        Text("${dayDate.dayOfMonth}", style = WaveyTypography.body(13.5f, FontWeight.Bold), color = if (active) Color.White else secondaryMetaColor)
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !hasEvent -> Color.Transparent
                                        active -> Color.White
                                        else -> Color.fromHex("#C99853")
                                    },
                                ),
                        )
                    }
                }
            }
        }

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
                        onToggleReactionBar = { openReactionEventId = if (barOpen) null else ev.id },
                        onSelectReaction = { emoji ->
                            mapVM.setEventReaction(ev.id, emoji)
                            openReactionEventId = null
                            router.showToast("Reaktion „${emoji.label}“ gespeichert")
                        },
                    )
                }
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
