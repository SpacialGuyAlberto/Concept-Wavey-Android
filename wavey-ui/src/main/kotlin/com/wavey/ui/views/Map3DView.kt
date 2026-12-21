package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.Person
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCapsule
import com.wavey.ui.theme.waveyGlassCard
import com.wavey.ui.theme.waveyGlassCircle
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel
import com.wavey.ui.viewmodels.MapCalendarViewModel

@Composable
fun Map3DView(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    onOpenPersonProfile: (Person) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val focusedPerson = mapVM.focusedMapPersonId?.let { discoveryVM.personById(it) }
    val nearbyPeopleOnMap = discoveryVM.people
        .filter { person ->
            person.id !in discoveryVM.mutedPersonIds &&
                (mapVM.activeNeighborhoodId == "all-kiez" || person.area == mapVM.activeNeighborhoodId)
        }
        .sortedBy { it.distanceMeters }

    val activeFocusChipTitle = when {
        focusedPerson != null -> "${focusedPerson.name} · ${focusedPerson.spot}"
        mapVM.activePlaceObject != null -> "${mapVM.activePlaceObject!!.name} · ${mapVM.activePlaceObject!!.distanceLabel}"
        else -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Layer 0: Interactive 3D Map of Hamburg
        RealAndroidMapView(
            mapVM = mapVM,
            isDark = isDark,
            nearbyPeople = nearbyPeopleOnMap,
            focusedPerson = focusedPerson,
            onTapDu = { router.activeRoute = AppRoute.PROFILE },
            onSelectEvent = { ev, place ->
                if (mapVM.composerOpen && mapVM.isPickingLocationOnMap) {
                    mapVM.selectComposerPlace(place)
                    router.showToast("Standort gewählt: ${place.name}")
                    return@RealAndroidMapView
                }
                mapVM.focusedMapPersonId = null
                if (mapVM.selectedEventId != ev.id) {
                    mapVM.selectedEventId = ev.id
                    mapVM.cameraGeoCenter = place.geo
                    mapVM.cameraDistance = 1950.0
                    mapVM.cameraTrigger += 1
                } else {
                    mapVM.detailEvent = ev
                }
            },
            onSelectGhostEvent = { ev, place ->
                if (mapVM.composerOpen && mapVM.isPickingLocationOnMap) {
                    mapVM.selectComposerPlace(place)
                    router.showToast("Standort gewählt: ${place.name}")
                    return@RealAndroidMapView
                }
                mapVM.focusedMapPersonId = null
                mapVM.selectedDayOffset = ev.dayOffset
                mapVM.syncCalendarWeekToSelectedDay()
                mapVM.selectedEventId = ev.id
                mapVM.cameraGeoCenter = place.geo
                mapVM.cameraDistance = 2050.0
                mapVM.cameraTrigger += 1
                router.showToast("${mapVM.formattedDayHeader(ev.dayOffset)} · ${ev.title}")
            },
            onTapPerson = { person ->
                if (mapVM.focusedMapPersonId == person.id) {
                    onOpenPersonProfile(person)
                } else {
                    mapVM.focusOnPerson(person)
                    router.showToast("${person.firstName} · ${person.distanceLabel} entfernt")
                }
            },
        )

        // Top Atmospheric Vignette
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = if (isDark) 0.44f else 0.16f), Color.Transparent),
                    ),
                ),
        )

        // Layer 1: Floating Glassmorphic Search Bar, Side Controls & 28-Day Calendar Dock
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Search Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .waveyGlassCircle(isDark = isDark, tintOpacity = 0.46f)
                        .clickable {
                            mapVM.calendarExpandedTop = false
                            router.activeRoute = AppRoute.HOME
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Zurück", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(20.dp))
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .waveyGlassCapsule(isDark = isDark, tintOpacity = 0.46f)
                        .padding(start = 13.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(16.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                mapVM.searchOpen = true
                                mapVM.filterPopoverOpen = false
                            },
                    ) {
                        if (mapVM.placeQuery.isEmpty()) {
                            Text("Ort, Café oder Kiez...", style = WaveyTypography.body(13.5f), color = WaveyPalette.secondaryText(isDark))
                        }
                        BasicTextField(
                            value = mapVM.placeQuery,
                            onValueChange = {
                                mapVM.placeQuery = it
                                mapVM.searchOpen = true
                            },
                            singleLine = true,
                            textStyle = WaveyTypography.body(13.5f).copy(color = WaveyPalette.primaryText(isDark)),
                            cursorBrush = SolidColor(WaveyPalette.petrol),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (mapVM.placeQuery.isNotEmpty() || mapVM.activePlaceFilterId != null) {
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

            if (mapVM.searchOpen) {
                MapSearchDropdown(router = router, mapVM = mapVM)
            } else if (mapVM.filterPopoverOpen) {
                MapFilterPopover(router = router, mapVM = mapVM)
            } else if (activeFocusChipTitle != null) {
                Row(
                    modifier = Modifier
                        .waveyGlassCapsule(isDark = isDark, tintOpacity = 0.72f)
                        .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(13.dp))
                    Text(activeFocusChipTitle, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1)
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.18f))
                            .clickable { mapVM.clearPlaceSearch() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Zurücksetzen", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(11.dp))
                    }
                }
            }

            if (!mapVM.calendarExpandedTop) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.weight(1f))
                    MapFloatingSideControls(
                        router = router,
                        mapVM = mapVM,
                        nearbyCount = nearbyPeopleOnMap.size,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            if (mapVM.composerOpen && mapVM.isPickingLocationOnMap) {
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
            } else {
                MapCalendarDockView(
                    router = router,
                    mapVM = mapVM,
                    discoveryVM = discoveryVM,
                    focusedPerson = focusedPerson,
                    onOpenPersonProfile = onOpenPersonProfile,
                    modifier = if (mapVM.calendarExpandedTop) Modifier.weight(1f) else Modifier,
                )
            }
        }
    }
}

@Composable
private fun MapSearchDropdown(router: AppRouterViewModel, mapVM: MapCalendarViewModel) {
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
private fun MapFilterPopover(router: AppRouterViewModel, mapVM: MapCalendarViewModel) {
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
private fun MapFloatingSideControls(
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
