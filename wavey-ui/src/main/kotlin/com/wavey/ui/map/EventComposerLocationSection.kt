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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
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
import com.wavey.core.map.MapPlace
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

/** Adaptive `STANDORT` ↔ `TREFFPUNKT & ROUTE` section matching the editorial Petrol design. */
@Composable
internal fun ComposerLocationSection(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    onStartPickingLocationOnMap: () -> Unit,
    onStartPickingRouteOnMap: () -> Unit,
    onPreviewPlaceOnMap: (MapPlace) -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    val isDynamic = mapVM.composerSupportsOutdoorRoute
    val waypoints = mapVM.composerRouteWaypoints
    val dynamicAccent = Color.fromHex(mapVM.activeComposerTheme.colorHex)

    val trailingSummary = when {
        isDynamic && waypoints.size >= 2 ->
            "${mapVM.routeDistanceSummary(waypoints)} · ${mapVM.routeTimeSpanSummary(waypoints)}"
        !isDynamic && mapVM.composerCustomGeo != null -> "Pin angepasst"
        else -> null
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ComposerSectionHeaderRow(
            title = if (isDynamic) "TREFFPUNKT & ROUTE" else "STANDORT",
            trailingText = trailingSummary,
            trailingColor = if (isDynamic) dynamicAccent else theme.accent,
            isDark = isDark,
        )

        if (isDynamic) {
            // --- Dynamic Outdoor Route Card with embedded MiniRouteStripCanvas ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.cardSurface)
                    .border(1.dp, theme.modalBorder, RoundedCornerShape(20.dp))
                    .clickable(onClick = onStartPickingRouteOnMap)
                    .padding(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(dynamicAccent.copy(alpha = 0.18f)),
                        ) {
                            WaveyFlatStampView(kind = mapVM.activeComposerTheme.stampKind, size = 28.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mapVM.activeComposerLocationTitle,
                                style = WaveyTypography.body(13.5f, FontWeight.Bold),
                                color = theme.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (waypoints.size >= 2) {
                                    "${waypoints.size} Etappen · ${mapVM.routeDistanceSummary(waypoints)}"
                                } else {
                                    "Straßenfolgender Fußweg · ${mapVM.activeComposerLocationMeta}"
                                },
                                style = WaveyTypography.body(11.5f),
                                color = theme.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.accentSoftBg)
                            .border(1.dp, theme.accent.copy(alpha = 0.3f), CircleShape)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, tint = theme.accent, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (waypoints.size >= 2) "Route ändern" else "Route planen",
                            style = WaveyTypography.body(11f, FontWeight.Bold),
                            color = theme.accent,
                        )
                    }
                }

                if (waypoints.size >= 2) {
                    Spacer(Modifier.height(10.dp))
                    val previewCoords = mapVM.activeComposerRouteVariation?.coordinates
                        ?.takeIf { it.size >= 2 } ?: waypoints.map { it.coordinate }
                    MiniRouteStripCanvas(
                        coordinates = previewCoords,
                        accentColor = dynamicAccent,
                        isDark = isDark,
                    )
                }
            }

            // Quick Hamburg Route Presets
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                HamburgRoutePresets.all.forEach { preset ->
                    val isCurrent = mapVM.activeComposerLocationTitle == preset.startName
                    Text(
                        text = preset.name,
                        style = WaveyTypography.body(11f, FontWeight.SemiBold),
                        color = if (isCurrent) theme.accent else theme.secondaryText,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isCurrent) theme.accentSoftBg else theme.cardSurface)
                            .border(1.dp, if (isCurrent) theme.accent.copy(alpha = 0.5f) else theme.modalBorder, CircleShape)
                            .clickable { mapVM.applyHamburgRoutePreset(preset) }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        } else {
            // --- Static Location Card ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.cardSurface)
                    .border(1.dp, theme.modalBorder, RoundedCornerShape(20.dp))
                    .clickable(onClick = onStartPickingLocationOnMap)
                    .padding(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(theme.accentSoftBg),
                    ) {
                        Icon(Icons.Filled.Place, contentDescription = null, tint = theme.accent, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mapVM.activeComposerLocationTitle, style = WaveyTypography.body(13.5f, FontWeight.Bold), color = theme.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(mapVM.activeComposerLocationMeta, style = WaveyTypography.body(11.5f), color = theme.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(theme.accentSoftBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, tint = theme.accent, modifier = Modifier.size(13.dp))
                    Text("Karte", style = WaveyTypography.body(11f, FontWeight.Bold), color = theme.accent)
                }
            }

            // Alternative Venues ONLY (never duplicating active venue)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                mapVM.alternativeComposerPlaces.take(5).forEach { place ->
                    Text(
                        text = place.name,
                        style = WaveyTypography.body(11f, FontWeight.SemiBold),
                        color = theme.secondaryText,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.cardSurface)
                            .border(1.dp, theme.modalBorder, CircleShape)
                            .clickable { onPreviewPlaceOnMap(place) }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
