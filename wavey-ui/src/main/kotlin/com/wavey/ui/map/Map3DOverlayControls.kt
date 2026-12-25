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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.MapLayerFilter
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCard
import com.wavey.ui.theme.waveyGlassCircle

@Composable
internal fun MapSearchDropdown(router: AppRouterViewModel, mapVM: MapCalendarViewModel) {
    val isDark = router.isDark
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 22.dp, tintOpacity = 0.78f)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("KIEZ & ORTE DURCHSUCHEN", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
            Spacer(modifier = Modifier.weight(1f))
            Text("Fertig", style = WaveyTypography.mono(10f), color = WaveyPalette.petrol, modifier = Modifier.clickable { mapVM.searchOpen = false })
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SeedEventsData.neighborhoods.forEach { kiez ->
                val active = mapVM.activeNeighborhoodId == kiez.id && mapVM.activePlaceFilterId == null
                Text(
                    text = kiez.name,
                    style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                    color = if (active) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (active) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark).copy(alpha = 0.85f))
                        .clickable {
                            mapVM.selectNeighborhood(kiez)
                            router.showToast("Kiez-Fokus: ${kiez.name}")
                        }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                )
            }
        }
        Column(
            modifier = Modifier.heightIn(max = 175.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            mapVM.matchingPlaces.take(6).forEach { place ->
                val count = mapVM.upcomingEventCount(place.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            mapVM.focusOnPlace(place)
                            mapVM.searchOpen = false
                            router.showToast("${place.name} fokussiert (${place.distanceLabel})")
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WaveyFlatStampView(kind = place.stampKind, size = 28.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(place.name, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                        Text("${place.area} · ${place.distanceLabel}", style = WaveyTypography.body(10.5f), color = WaveyPalette.secondaryText(isDark))
                    }
                    Text(
                        text = "$count ${if (count == 1) "Plan" else "Pläne"}",
                        style = WaveyTypography.mono(9.5f),
                        color = WaveyPalette.petrol,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.petrol.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MapFilterPopover(router: AppRouterViewModel, mapVM: MapCalendarViewModel) {
    val isDark = router.isDark
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.weight(1f))
        Column(
            modifier = Modifier
                .width(248.dp)
                .waveyGlassCard(isDark = isDark, cornerRadius = 22.dp, tintOpacity = 0.80f)
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("KARTEN-FILTER", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
                Spacer(modifier = Modifier.weight(1f))
                if (mapVM.activeLayer != MapLayerFilter.ALL) {
                    Text("Reset", style = WaveyTypography.mono(10f), color = WaveyPalette.petrol, modifier = Modifier.clickable { mapVM.activeLayer = MapLayerFilter.ALL })
                }
            }
            MapLayerFilter.entries.forEach { layer ->
                val active = mapVM.activeLayer == layer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (active) WaveyPalette.petrol.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable {
                            mapVM.activeLayer = layer
                            mapVM.filterPopoverOpen = false
                            router.showToast("Filter: ${layer.label}")
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color.fromHex(layer.hexColor)))
                    Text(layer.label, style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), modifier = Modifier.weight(1f))
                    Text("${mapVM.eventCount(layer)}", style = WaveyTypography.mono(10f), color = WaveyPalette.secondaryText(isDark))
                }
            }
            HorizontalDivider(color = WaveyPalette.border(isDark).copy(alpha = 0.35f))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Leute in deiner Nähe", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark), modifier = Modifier.weight(1f))
                Switch(
                    checked = mapVM.showNearbyPeople,
                    onCheckedChange = { mapVM.showNearbyPeople = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = WaveyPalette.sage),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Vorschau anderer Tage", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark), modifier = Modifier.weight(1f))
                Switch(
                    checked = mapVM.showGhostPins,
                    onCheckedChange = { mapVM.showGhostPins = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = WaveyPalette.petrol),
                )
            }
        }
    }
}

@Composable
internal fun MapFloatingSideControls(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    nearbyCount: Int,
) {
    val isDark = router.isDark
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .waveyGlassCircle(isDark = isDark, tintOpacity = 0.46f)
                .clickable { router.isDark = !router.isDark },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Theme",
                tint = if (isDark) WaveyPalette.ochre else Color.fromHex("#562617"),
                modifier = Modifier.size(18.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .let { if (mapVM.is3DTilted) it.clip(CircleShape).background(WaveyPalette.petrol) else it.waveyGlassCircle(isDark = isDark, tintOpacity = 0.68f) }
                .clickable { mapVM.is3DTilted = !mapVM.is3DTilted },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (mapVM.is3DTilted) "3D" else "2D",
                style = WaveyTypography.mono(10.5f),
                color = if (mapVM.is3DTilted) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .let { if (mapVM.showNearbyPeople) it.clip(CircleShape).background(WaveyPalette.sage) else it.waveyGlassCircle(isDark = isDark, tintOpacity = 0.68f) }
                .clickable {
                    mapVM.showNearbyPeople = !mapVM.showNearbyPeople
                    router.showToast(
                        if (mapVM.showNearbyPeople) "$nearbyCount Leute in deiner Nähe sichtbar"
                        else "Nachbarn auf der Karte ausgeblendet",
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Groups,
                contentDescription = "Nachbarn",
                tint = if (mapVM.showNearbyPeople) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                modifier = Modifier.size(17.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .waveyGlassCircle(isDark = isDark, tintOpacity = 0.46f)
                .clickable {
                    mapVM.clearPlaceSearch()
                    router.showToast("Auf deine Position zentriert")
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = "Zentrieren", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
internal fun MapLocationPickerBanner(mapVM: MapCalendarViewModel, isDark: Boolean) {
    val place = mapVM.activeComposerPlace
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 22.dp, tintOpacity = 0.56f)
            .padding(13.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WaveyFlatStampView(kind = mapVM.activeComposerTheme.stampKind, size = 36.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("STANDORT AUF DER KARTE", style = WaveyTypography.mono(9.5f), color = WaveyPalette.ochre)
            Text(place.name, style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1)
            Text("Tippe auf einen Pin oder wähle aus der Suche", style = WaveyTypography.body(10.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1)
        }
        Text(
            text = "Übernehmen ✓",
            style = WaveyTypography.body(12f, FontWeight.Bold),
            color = WaveyPalette.ivory,
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.petrol)
                .clickable { mapVM.isPickingLocationOnMap = false }
                .padding(horizontal = 13.dp, vertical = 8.dp),
        )
    }
}
