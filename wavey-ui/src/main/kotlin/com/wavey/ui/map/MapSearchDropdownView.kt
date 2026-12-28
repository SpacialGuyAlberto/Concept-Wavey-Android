package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.MapLayerFilter
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCapsule
import com.wavey.ui.theme.waveyGlassCard
import com.wavey.ui.theme.waveyGlassCircle

@Composable
internal fun MapTopSearchBar(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    onSubmitDirectSearch: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(42.dp).waveyGlassCircle(isDark = isDark, tintOpacity = 0.46f).clickable {
                mapVM.calendarExpandedTop = false
                router.activeRoute = AppRoute.HOME
            },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Zurück", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(20.dp))
        }

        Row(
            modifier = Modifier.weight(1f).height(42.dp).waveyGlassCapsule(isDark = isDark, tintOpacity = 0.46f).padding(start = 13.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(16.dp))
            Box(
                modifier = Modifier.weight(1f).clickable {
                    mapVM.searchOpen = true
                    mapVM.filterPopoverOpen = false
                },
            ) {
                if (mapVM.placeQuery.isEmpty()) {
                    Text("Ort, Café, Adresse oder Kiez...", style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicTextField(
                    value = mapVM.placeQuery,
                    onValueChange = { q ->
                        mapVM.placeQuery = q
                        mapVM.searchOpen = true
                        mapVM.geoSearchService.updateQuery(q, mapVM.cameraGeoCenter)
                    },
                    singleLine = true,
                    textStyle = WaveyTypography.body(13.5f).copy(color = WaveyPalette.primaryText(isDark)),
                    cursorBrush = SolidColor(WaveyPalette.petrol),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitDirectSearch() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (mapVM.placeQuery.isNotEmpty() || mapVM.activePlaceFilterId != null || mapVM.focusedGeoLocation != null) {
                Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Leeren",
                    tint = WaveyPalette.secondaryText(isDark),
                    modifier = Modifier.size(16.dp).clickable { mapVM.clearPlaceSearch() },
                )
            }
            Box(Modifier.width(1.dp).height(18.dp).background(WaveyPalette.border(isDark).copy(alpha = 0.65f)))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (mapVM.activeLayer != MapLayerFilter.ALL) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark).copy(alpha = 0.75f))
                    .clickable {
                        mapVM.filterPopoverOpen = !mapVM.filterPopoverOpen
                        mapVM.searchOpen = false
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color.fromHex(mapVM.activeLayer.hexColor)))
                val fg = if (mapVM.activeLayer != MapLayerFilter.ALL) WaveyPalette.ivory else WaveyPalette.primaryText(isDark)
                Text(if (mapVM.activeLayer == MapLayerFilter.ALL) "Filter" else mapVM.activeLayer.shortLabel, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = fg)
                Icon(Icons.Filled.Tune, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
internal fun MapSearchDropdown(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    onSelectGeoSuggestion: (GeoLocationSuggestion) -> Unit,
) {
    val isDark = router.isDark
    val geoSuggestions = mapVM.geoSearchService.suggestions

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .waveyGlassCard(isDark = isDark, cornerRadius = 22.dp, tintOpacity = 0.82f)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("ADRESSE, ORT ODER KIEZ", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
            if (mapVM.geoSearchService.isSearching) {
                Spacer(Modifier.width(8.dp))
                CircularProgressIndicator(strokeWidth = 1.8.dp, color = WaveyPalette.petrol, modifier = Modifier.size(12.dp))
            }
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
            modifier = Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (geoSuggestions.isNotEmpty()) {
                Text("GEOGRAFISCHE TREFFER", style = WaveyTypography.mono(8.5f), color = WaveyPalette.editorialAccent(isDark))
                geoSuggestions.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectGeoSuggestion(item) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(WaveyPalette.editorialAccentSoftBg(isDark)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.editorialAccent(isDark), modifier = Modifier.size(16.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (item.subtitle.isNotEmpty()) {
                                Text(item.subtitle, style = WaveyTypography.body(10.5f), color = WaveyPalette.secondaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (mapVM.matchingPlaces.isNotEmpty()) {
                    HorizontalDivider(color = WaveyPalette.border(isDark).copy(alpha = 0.35f))
                }
            }

            if (mapVM.matchingPlaces.isNotEmpty()) {
                Text("WAVEY KIEZ-ORTE", style = WaveyTypography.mono(8.5f), color = WaveyPalette.secondaryText(isDark))
                mapVM.matchingPlaces.take(5).forEach { place ->
                    val count = mapVM.upcomingEventCount(place.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    mapVM.isPickingRouteOnMap -> {
                                        mapVM.appendRouteWaypoint(place.geo, customName = place.name)
                                        mapVM.searchOpen = false
                                        router.showToast("Etappe hinzugefügt: ${place.name}")
                                    }
                                    mapVM.composerOpen && mapVM.isPickingLocationOnMap -> {
                                        mapVM.selectComposerPlace(place)
                                        mapVM.searchOpen = false
                                        router.showToast("Standort gewählt: ${place.name}")
                                    }
                                    else -> {
                                        mapVM.focusOnPlace(place)
                                        mapVM.searchOpen = false
                                        router.showToast("${place.name} fokussiert (${place.distanceLabel})")
                                    }
                                }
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
}
