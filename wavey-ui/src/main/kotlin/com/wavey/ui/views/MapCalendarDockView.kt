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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.unit.sp
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.Person
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCard
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel
import com.wavey.ui.viewmodels.MapCalendarViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MapCalendarDockView(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    focusedPerson: Person?,
    onOpenPersonProfile: (Person) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val dayEvents = mapVM.eventsOnSelectedDay
    val planLabel = "${dayEvents.size} ${if (dayEvents.size == 1) "Plan" else "Pläne"}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 26.dp, tintOpacity = 0.28f)
            .padding(start = 13.dp, end = 13.dp, top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Top Grabber
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { mapVM.calendarExpandedTop = !mapVM.calendarExpandedTop }
                .padding(top = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.border(isDark).copy(alpha = 0.85f)),
            )
        }

        // Dock Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${mapVM.shortMonthYearLabel(mapVM.selectedDayOffset)} · 4 WOCHEN",
                        style = WaveyTypography.mono(9.5f).copy(letterSpacing = 1.1.sp),
                        color = WaveyPalette.ochre,
                    )
                    if (mapVM.selectedDayOffset != 0) {
                        Text(
                            text = "HEUTE",
                            style = WaveyTypography.mono(8.5f),
                            color = WaveyPalette.petrol,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(WaveyPalette.petrol.copy(alpha = 0.22f))
                                .clickable { mapVM.selectDay(0) }
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = mapVM.formattedDayHeader(mapVM.selectedDayOffset),
                        style = WaveyTypography.serif(19f),
                        color = WaveyPalette.primaryText(isDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("($planLabel)", style = WaveyTypography.body(11f, FontWeight.SemiBold), color = WaveyPalette.secondaryText(isDark), maxLines = 1)
                }
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.terracotta)
                    .clickable { mapVM.openComposer(mapVM.selectedDayOffset) }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(13.dp))
                Text("Plan", style = WaveyTypography.body(11.5f, FontWeight.Bold), color = WaveyPalette.ivory)
            }

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (mapVM.calendarExpandedTop) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark).copy(alpha = 0.80f))
                    .border(0.9.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.45f), RoundedCornerShape(percent = 50))
                    .clickable { mapVM.calendarExpandedTop = !mapVM.calendarExpandedTop }
                    .padding(horizontal = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val fg = if (mapVM.calendarExpandedTop) WaveyPalette.ivory else WaveyPalette.primaryText(isDark)
                Text(if (mapVM.calendarExpandedTop) "Karte" else "28 Tage", style = WaveyTypography.body(11.5f, FontWeight.Bold), color = fg)
                Icon(
                    imageVector = if (mapVM.calendarExpandedTop) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        if (mapVM.calendarExpandedTop) {
            MapExpandedCalendarView(router = router, mapVM = mapVM, discoveryVM = discoveryVM)
        } else {
            // Horizontal 28-Day Strip
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (offset in 0 until MapCalendarViewModel.TOTAL_CALENDAR_DAYS) {
                    val evs = mapVM.eventsOn(offset)
                    val selected = offset == mapVM.selectedDayOffset
                    val dayNum = mapVM.dateAt(offset).dayOfMonth
                    val bg = when {
                        selected -> WaveyPalette.petrol
                        evs.isEmpty() -> if (isDark) Color.fromHex("#0D1315").copy(alpha = 0.38f) else WaveyPalette.subtleSurface(false).copy(alpha = 0.60f)
                        else -> if (isDark) Color.fromHex("#192427").copy(alpha = 0.58f) else WaveyPalette.subtleSurface(false).copy(alpha = 0.88f)
                    }
                    val fg = if (selected) WaveyPalette.ivory else WaveyPalette.primaryText(isDark)

                    Column(
                        modifier = Modifier
                            .width(44.dp)
                            .height(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(bg)
                            .border(
                                width = 0.9.dp,
                                color = if (selected) WaveyPalette.ivory.copy(alpha = 0.32f) else WaveyPalette.border(isDark).copy(alpha = 0.55f),
                                shape = RoundedCornerShape(15.dp),
                            )
                            .combinedClickable(
                                onClick = { mapVM.selectDay(offset) },
                                onLongClick = { mapVM.openComposer(offset) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    ) {
                        Text(mapVM.shortWeekdayLabel(offset), style = WaveyTypography.mono(8.5f), color = fg, modifier = Modifier.alpha(if (selected) 0.95f else 0.72f))
                        Text("$dayNum", style = WaveyTypography.body(13.5f, FontWeight.Bold), color = fg)
                        Row(modifier = Modifier.height(5.dp), horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            evs.take(3).forEach { ev ->
                                Box(modifier = Modifier.size(4.5.dp).clip(CircleShape).background(if (selected) WaveyPalette.ivory else Color.fromHex(ev.colorHex)))
                            }
                        }
                    }
                }
            }

            if (focusedPerson != null) {
                FocusedPersonBar(
                    person = focusedPerson,
                    router = router,
                    mapVM = mapVM,
                    discoveryVM = discoveryVM,
                    onOpenPersonProfile = onOpenPersonProfile,
                )
            } else if (dayEvents.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WaveyPalette.subtleSurface(isDark).copy(alpha = 0.84f))
                        .padding(11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Noch kein Plan am ${mapVM.formattedDayHeader(mapVM.selectedDayOffset)}", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Erstelle ein Treffen oder springe zum nächsten Plan", style = WaveyTypography.body(10.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        text = "Planen",
                        style = WaveyTypography.body(11.5f, FontWeight.Bold),
                        color = WaveyPalette.ivory,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.terracotta)
                            .clickable { mapVM.openComposer(mapVM.selectedDayOffset) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(WaveyPalette.subtleSurface(isDark))
                            .clickable { mapVM.selectDay(mapVM.nextAvailableDayWithEvents) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Nächster Plan", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    dayEvents.forEach { ev ->
                        DockEventPhotoCard(ev = ev, singleCard = dayEvents.size == 1, router = router, mapVM = mapVM)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Datum kurz halten = eigenen Plan erstellen", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1)
                    Spacer(modifier = Modifier.weight(1f))
                    if (dayEvents.size > 1) {
                        Text(
                            text = "Alle ${dayEvents.size} als Liste ↑",
                            style = WaveyTypography.mono(10f),
                            color = WaveyPalette.petrol,
                            modifier = Modifier.clickable {
                                mapVM.expandedAgendaTab = "day"
                                mapVM.calendarExpandedTop = true
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockEventPhotoCard(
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
private fun FocusedPersonBar(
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
