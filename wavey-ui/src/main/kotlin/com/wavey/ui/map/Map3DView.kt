package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.core.map.MapLayerFilter
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCapsule
import com.wavey.ui.theme.waveyGlassCircle
import kotlinx.coroutines.launch

@Composable
fun Map3DView(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    onOpenPersonProfile: (Person) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val scope = rememberCoroutineScope()
    val focusedPerson = mapVM.focusedMapPersonId?.let { discoveryVM.personById(it) }
    val nearbyPeopleOnMap = discoveryVM.people
        .filter { person ->
            person.id !in discoveryVM.mutedPersonIds &&
                (mapVM.activeNeighborhoodId == "all-kiez" || person.area == mapVM.activeNeighborhoodId)
        }
        .sortedBy { it.distanceMeters }

    fun applyResolvedGeo(resolved: ResolvedGeoLocation) {
        when {
            mapVM.isPickingRouteOnMap -> {
                mapVM.appendRouteWaypoint(resolved.coordinate, customName = resolved.title)
                mapVM.searchOpen = false
                router.showToast("Etappe hinzugefügt: ${resolved.title}")
            }
            mapVM.composerOpen && mapVM.isPickingLocationOnMap -> {
                mapVM.selectComposerGeoLocation(resolved)
                mapVM.searchOpen = false
                router.showToast("Standort gewählt: ${resolved.title}")
            }
            else -> {
                mapVM.focusOnResolvedGeoLocation(resolved)
                router.showToast("${resolved.title} · ${resolved.distanceLabel}")
            }
        }
    }

    val activeFocusChipTitle = when {
        focusedPerson != null -> "${focusedPerson.name} · ${focusedPerson.spot}"
        mapVM.focusedGeoLocation != null -> "${mapVM.focusedGeoLocation!!.title} · ${mapVM.focusedGeoLocation!!.distanceLabel}"
        mapVM.activePlaceObject != null -> "${mapVM.activePlaceObject!!.name} · ${mapVM.activePlaceObject!!.distanceLabel}"
        else -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        RealAndroidMapView(
            mapVM = mapVM,
            isDark = isDark,
            nearbyPeople = nearbyPeopleOnMap,
            focusedPerson = focusedPerson,
            onTapDu = { router.activeRoute = AppRoute.PROFILE },
            onSelectEvent = { ev, place ->
                if (mapVM.isPickingRouteOnMap) {
                    mapVM.appendRouteWaypoint(place.geo, customName = place.name)
                    router.showToast("Etappe: ${place.name}")
                    return@RealAndroidMapView
                }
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
            onTapMapCoordinate = { geo ->
                when {
                    mapVM.isPickingRouteOnMap -> {
                        mapVM.appendRouteWaypoint(geo)
                        router.showToast("Etappe ${mapVM.composerRouteWaypoints.size} markiert")
                    }
                    mapVM.composerOpen && mapVM.isPickingLocationOnMap -> {
                        mapVM.selectCustomMapCoordinate(geo)
                        router.showToast("Pin angepasst: ${mapVM.activeComposerLocationTitle}")
                    }
                }
            },
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = if (isDark) 0.44f else 0.16f), Color.Transparent))),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MapTopSearchBar(
                router = router,
                mapVM = mapVM,
                isDark = isDark,
                onSubmitDirectSearch = {
                    scope.launch {
                        val resolved = mapVM.geoSearchService.searchDirectQuery(mapVM.placeQuery, mapVM.cameraGeoCenter)
                        if (resolved != null) applyResolvedGeo(resolved)
                    }
                },
            )

            if (mapVM.searchOpen) {
                MapSearchDropdown(
                    router = router,
                    mapVM = mapVM,
                    onSelectGeoSuggestion = { suggestion ->
                        applyResolvedGeo(mapVM.geoSearchService.resolve(suggestion))
                    },
                )
            } else if (mapVM.filterPopoverOpen) {
                MapFilterPopover(router = router, mapVM = mapVM)
            } else if (activeFocusChipTitle != null) {
                Row(
                    modifier = Modifier.waveyGlassCapsule(isDark = isDark, tintOpacity = 0.74f).padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.editorialAccent(isDark), modifier = Modifier.size(13.dp))
                    Text(activeFocusChipTitle, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (mapVM.focusedGeoLocation != null) {
                        Text(
                            text = "+ Plan hier",
                            style = WaveyTypography.mono(9.5f),
                            color = WaveyPalette.ivory,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(WaveyPalette.editorialAccentSolid(isDark))
                                .clickable { mapVM.openComposerAtFocusedGeoLocation() }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Box(
                        modifier = Modifier.size(18.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.18f)).clickable { mapVM.clearPlaceSearch() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Zurücksetzen", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(11.dp))
                    }
                }
            }

            if (!mapVM.calendarExpandedTop) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.weight(1f))
                    MapFloatingSideControls(router = router, mapVM = mapVM, nearbyCount = nearbyPeopleOnMap.size)
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            when {
                mapVM.isPickingRouteOnMap -> MapRoutePlannerBannerView(
                    mapVM = mapVM,
                    isDark = isDark,
                    onFinished = { router.showToast("Outdoor-Route übernommen") },
                )
                mapVM.composerOpen && mapVM.isPickingLocationOnMap -> MapLocationPickerBanner(mapVM = mapVM, isDark = isDark)
                else -> MapCalendarDockView(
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
