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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.map.RouteWaypoint
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.waveyGlassCard

private val QuickPauseChips = listOf("Kaffeepause", "Aussichtspunkt", "Picknick", "Gruppenfoto")

/**
 * Bottom glassmorphic dock for Smart Street-Following Outdoor Route Planning:
 * - Shortest path ("✦ Kürzester Weg") + selectable street variations ("Variante B", "Variante C")
 * - Per-node ±5 min time steppers and inline Pause / ★ Sub-Event editor
 */
@Composable
internal fun MapRoutePlannerBannerView(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    onFinished: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    val waypoints = mapVM.composerRouteWaypoints
    var editingWaypointId by remember { mutableStateOf<String?>(null) }
    var draftNote by remember { mutableStateOf("") }
    var draftSpecial by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 24.dp, tintOpacity = 0.80f)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header: Summary + Undo + Clear + Done
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("SMART OUTDOOR-ROUTE · STRASSENFOLGEND", style = WaveyTypography.mono(9f), color = theme.accent)
                val summary = if (waypoints.isEmpty()) {
                    "Tippe auf die Karte für Start & Etappen"
                } else {
                    "${waypoints.size} Punkte · ${mapVM.routeDistanceSummary(waypoints)} · ${mapVM.routeTimeSpanSummary(waypoints)}"
                }
                Text(summary, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (waypoints.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(theme.subtleSurface)
                        .clickable { mapVM.undoLastRouteWaypoint() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Rückgängig", tint = theme.primaryText, modifier = Modifier.size(15.dp))
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(theme.subtleSurface)
                        .clickable {
                            editingWaypointId = null
                            mapVM.clearRouteWaypoints()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Leeren", tint = theme.danger, modifier = Modifier.size(15.dp))
                }
            }
            Text(
                text = "Fertig ✓",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = WaveyPalette.ivory,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(theme.accentSolid)
                    .clickable {
                        mapVM.finishRoutePlanning()
                        onFinished()
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }

        // Route Variations Selector ("✦ Kürzester Weg", "Variante B", "Variante C")
        if (mapVM.isCalculatingSmartRoute || mapVM.composerRouteVariations.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (mapVM.isCalculatingSmartRoute) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = theme.accent, modifier = Modifier.size(14.dp))
                    Text("Berechne Fußweg...", style = WaveyTypography.mono(9.5f), color = theme.secondaryText)
                }
                mapVM.composerRouteVariations.forEach { variation ->
                    val selected = variation.id == mapVM.selectedRouteVariationId
                    val prefix = if (variation.isShortest) "✦ " else ""
                    Text(
                        text = "$prefix${variation.title} · ${mapVM.formatDistanceMeters(variation.totalDistanceMeters)}",
                        style = WaveyTypography.body(11f, if (selected) FontWeight.Bold else FontWeight.Medium),
                        color = if (selected) WaveyPalette.ivory else theme.primaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(if (selected) theme.accentSolid else theme.subtleSurface)
                            .border(1.dp, if (selected) theme.accent else theme.modalBorder, RoundedCornerShape(percent = 50))
                            .clickable { mapVM.selectRouteVariation(variation) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Waypoint Node Strip with ±5 min Steppers and Pause/Sub-Event Editor Trigger
        if (waypoints.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                waypoints.forEachIndexed { idx, wp ->
                    WaypointNodeCard(
                        wp = wp,
                        index = idx,
                        total = waypoints.size,
                        isEditing = editingWaypointId == wp.id,
                        isDark = isDark,
                        onShiftTime = { delta -> mapVM.shiftRouteWaypointTime(wp.id, delta) },
                        onToggleEditor = {
                            if (editingWaypointId == wp.id) {
                                editingWaypointId = null
                            } else {
                                editingWaypointId = wp.id
                                draftNote = wp.activityNote
                                draftSpecial = wp.isSpecialSubEvent
                            }
                        },
                        onRemove = {
                            if (editingWaypointId == wp.id) editingWaypointId = null
                            mapVM.removeRouteWaypoint(wp.id)
                        },
                    )
                }
            }
        }

        // Inline Pause / ★ Sub-Event Editor for the selected waypoint
        editingWaypointId?.let { activeId ->
            val wp = waypoints.firstOrNull { it.id == activeId }
            if (wp != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.cardSurface)
                        .border(1.dp, theme.modalBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PAUSE / AKTIVITÄT · ${wp.timeLabel}", style = WaveyTypography.mono(9f), color = theme.accent, modifier = Modifier.weight(1f))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(if (draftSpecial) WaveyPalette.ochre.copy(alpha = 0.22f) else theme.subtleSurface)
                                .border(1.dp, if (draftSpecial) WaveyPalette.ochre else theme.modalBorder, RoundedCornerShape(percent = 50))
                                .clickable {
                                    draftSpecial = !draftSpecial
                                    mapVM.updateRouteWaypointActivity(activeId, draftNote, draftSpecial)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (draftSpecial) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = if (draftSpecial) WaveyPalette.ochre else theme.secondaryText,
                                modifier = Modifier.size(12.dp),
                            )
                            Text("Sub-Event", style = WaveyTypography.body(10.5f, FontWeight.Bold), color = if (draftSpecial) WaveyPalette.ochre else theme.primaryText)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(theme.inputSurface)
                            .border(1.dp, theme.modalBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        if (draftNote.isEmpty()) {
                            Text("z. B. Kurze Kaffeepause am Wasser...", style = WaveyTypography.body(12f), color = theme.secondaryText)
                        }
                        BasicTextField(
                            value = draftNote,
                            onValueChange = {
                                draftNote = it.take(80)
                                mapVM.updateRouteWaypointActivity(activeId, draftNote, draftSpecial)
                            },
                            singleLine = true,
                            textStyle = WaveyTypography.body(12.5f).copy(color = theme.primaryText),
                            cursorBrush = SolidColor(theme.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QuickPauseChips.forEach { chip ->
                            Text(
                                text = chip,
                                style = WaveyTypography.body(10.5f, FontWeight.Medium),
                                color = theme.primaryText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(theme.subtleSurface)
                                    .clickable {
                                        draftNote = chip
                                        mapVM.updateRouteWaypointActivity(activeId, chip, draftSpecial)
                                    }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
