package com.wavey.ui.map

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MapExpandedCalendarView(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
) {
    val isDark = router.isDark
    val displayedEvents = if (mapVM.expandedAgendaTab == "day") {
        mapVM.eventsOnSelectedDay
    } else {
        mapVM.filteredAllDaysEvents
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        // Weekday headers
        Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (col in 0 until 7) {
                val title = mapVM.dateAt(col)
                    .format(DateTimeFormatter.ofPattern("EE", Locale.GERMANY))
                    .replace(".", "").uppercase(Locale.GERMANY).take(2)
                Text(
                    text = title,
                    style = WaveyTypography.mono(9f).copy(letterSpacing = 0.8.sp),
                    color = WaveyPalette.secondaryText(isDark).copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 7x4 28-Day Grid
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            for (row in 0 until 4) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (col in 0 until 7) {
                        val offset = row * 7 + col
                        val d = mapVM.dateAt(offset)
                        val dayEvents = mapVM.eventsOn(offset)
                        val isSelected = offset == mapVM.selectedDayOffset
                        val topMicro = when {
                            offset == 0 -> "HEU"
                            d.dayOfMonth == 1 -> d.format(DateTimeFormatter.ofPattern("MMM", Locale.GERMANY))
                                .replace(".", "").uppercase(Locale.GERMANY).take(3)
                            else -> ""
                        }
                        val cellFill = when {
                            isSelected -> WaveyPalette.petrol
                            dayEvents.isNotEmpty() -> if (isDark) Color.fromHex("#192427").copy(alpha = 0.56f) else Color.fromHex("#EFE8DE").copy(alpha = 0.82f)
                            else -> if (isDark) Color.fromHex("#0D1315").copy(alpha = 0.36f) else Color.fromHex("#F5EFE7").copy(alpha = 0.62f)
                        }
                        val strokeColor = when {
                            isSelected -> WaveyPalette.ivory.copy(alpha = 0.38f)
                            dayEvents.isNotEmpty() -> if (isDark) Color.fromHex("#2C3E42").copy(alpha = 0.80f) else Color.fromHex("#D8CCC0")
                            else -> if (isDark) Color.White.copy(alpha = 0.07f) else Color.fromHex("#E6DDD2")
                        }
                        val fgColor = when {
                            isSelected -> WaveyPalette.ivory
                            dayEvents.isNotEmpty() -> WaveyPalette.primaryText(isDark)
                            else -> WaveyPalette.secondaryText(isDark)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cellFill)
                                .border(0.9.dp, strokeColor, RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = { mapVM.selectDay(offset) },
                                    onLongClick = { mapVM.openComposer(offset) },
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                        ) {
                            Text(topMicro, style = WaveyTypography.mono(7.5f), color = fgColor, modifier = Modifier.alpha(0.82f))
                            Text(
                                text = "${d.dayOfMonth}",
                                style = WaveyTypography.body(13.5f, if (dayEvents.isNotEmpty() || isSelected) FontWeight.Bold else FontWeight.SemiBold),
                                color = fgColor,
                            )
                            Row(
                                modifier = Modifier.height(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                dayEvents.take(3).forEach { ev ->
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) WaveyPalette.ivory else Color.fromHex(ev.colorHex)),
                                    )
                                }
                                if (dayEvents.size > 3) {
                                    Text("+", style = WaveyTypography.mono(7.5f), color = fgColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hint & Tab Switcher
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(13.dp))
                Text("Datum gedrückt halten = Plan & Freunde", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1)
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (isDark) Color.fromHex("#0D1315").copy(alpha = 0.66f) else Color.fromHex("#E6DDD2").copy(alpha = 0.85f))
                    .padding(2.5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                AgendaTabPill("Am Tag (${mapVM.eventsOnSelectedDay.size})", mapVM.expandedAgendaTab == "day", isDark) {
                    mapVM.expandedAgendaTab = "day"
                }
                AgendaTabPill("Alle (${mapVM.filteredAllDaysEvents.size})", mapVM.expandedAgendaTab == "all", isDark) {
                    mapVM.expandedAgendaTab = "all"
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)))
        }

        // Scrollable Rich Photo Event Cards
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            displayedEvents.forEach { ev ->
                ExpandedEventRow(ev = ev, router = router, mapVM = mapVM)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) Color.fromHex("#0E1517").copy(alpha = 0.46f) else Color.fromHex("#EFE8DE").copy(alpha = 0.65f))
                    .border(1.dp, if (isDark) Color.fromHex("#3A4E52") else Color.fromHex("#C8B9AA"), RoundedCornerShape(16.dp))
                    .clickable { mapVM.openComposer(mapVM.selectedDayOffset) }
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = WaveyPalette.accentLabel(isDark), modifier = Modifier.size(16.dp))
                Text(
                    text = "Am ${mapVM.compactDateLabel(mapVM.selectedDayOffset)} etwas planen & Freunde einladen",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = WaveyPalette.accentLabel(isDark),
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = WaveyPalette.accentLabel(isDark), modifier = Modifier.size(16.dp))
            }
        }
    }
}
