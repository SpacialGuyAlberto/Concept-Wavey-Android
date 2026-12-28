package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.MapPlace
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.navigation.WaveyDebugLog
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlin.math.ln

private val DuLatLng = LatLng(53.5536, 9.9852)
private val InitialHamburgLatLng = LatLng(53.5498, 9.9850)

/**
 * Real Android Google Map (Maps Compose) centered on Hamburg Kiez with 3D building tilt,
 * single continuous solid street-following route polyline, route waypoint pins, live draft
 * location pinning, searched geo pin, and 2D flat stamp pins — 1:1 with RealIOSMapView.swift.
 */
@Composable
fun RealAndroidMapView(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    nearbyPeople: List<Person>,
    focusedPerson: Person?,
    onTapDu: () -> Unit,
    onSelectEvent: (CalendarEvent, MapPlace) -> Unit,
    onSelectGhostEvent: (CalendarEvent, MapPlace) -> Unit,
    onTapPerson: (Person) -> Unit,
    onTapMapCoordinate: (GeoCoordinate) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val displayedPeople = remember(mapVM.showNearbyPeople, nearbyPeople, focusedPerson) {
        when {
            mapVM.showNearbyPeople -> nearbyPeople
            focusedPerson != null -> listOf(focusedPerson)
            else -> emptyList()
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.Builder()
            .target(InitialHamburgLatLng)
            .zoom(distanceToZoom(5600.0))
            .bearing(350f)
            .tilt(52f)
            .build()
    }

    LaunchedEffect(mapVM.selectedEventId) {
        mapVM.ensureStreetGeometryLoadedForSelectedEvent()
    }

    LaunchedEffect(mapVM.cameraTrigger, mapVM.is3DTilted) {
        val scale = mapVM.cameraDistance / 5600.0
        val latOffset = (if (mapVM.is3DTilted) -0.0045 else -0.0032) * scale
        val target = LatLng(
            mapVM.cameraGeoCenter.latitude + latOffset,
            mapVM.cameraGeoCenter.longitude,
        )
        val distance = if (mapVM.is3DTilted) mapVM.cameraDistance else mapVM.cameraDistance * 1.15
        val nextCamera = CameraPosition.Builder()
            .target(target)
            .zoom(distanceToZoom(distance))
            .bearing(if (mapVM.is3DTilted) 350f else 0f)
            .tilt(if (mapVM.is3DTilted) 52f else 0f)
            .build()
        runCatching {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newCameraPosition(nextCamera),
                durationMs = 550,
            )
        }
    }

    val mapProperties = remember {
        MapProperties(mapType = MapType.NORMAL, isBuildingEnabled = true, isTrafficEnabled = false, isIndoorEnabled = false)
    }
    val mapUiSettings = remember {
        MapUiSettings(
            compassEnabled = false,
            indoorLevelPickerEnabled = false,
            mapToolbarEnabled = false,
            myLocationButtonEnabled = false,
            rotationGesturesEnabled = true,
            scrollGesturesEnabled = true,
            tiltGesturesEnabled = true,
            zoomControlsEnabled = false,
            zoomGesturesEnabled = true,
        )
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUiSettings,
        mapColorScheme = if (isDark) ComposeMapColorScheme.DARK else ComposeMapColorScheme.LIGHT,
        onMapClick = { latLng ->
            onTapMapCoordinate(GeoCoordinate(latLng.latitude, latLng.longitude))
        },
        onMapLoaded = {
            WaveyDebugLog.i("Map", "GoogleMap loaded (isDark=$isDark, places=${mapVM.places.size}, events=${mapVM.eventsOnSelectedDay.size})")
        },
    ) {
        // Kiez-Puls Resonance Zone around DU (day 0)
        if (mapVM.selectedDayOffset == 0) {
            Circle(
                center = DuLatLng,
                radius = 820.0,
                fillColor = WaveyPalette.petrol.copy(alpha = if (isDark) 0.14f else 0.10f),
                strokeColor = WaveyPalette.petrol.copy(alpha = 0.42f),
                strokeWidth = 3.2f,
            )
        }

        // Single Unified Continuous Solid Street-Following Route Polyline
        val routeCoords = mapVM.activeDisplayedStreetCoordinates
        if (routeCoords.size >= 2) {
            Polyline(
                points = routeCoords.map { LatLng(it.latitude, it.longitude) },
                color = if (isDark) Color.fromHex("#58D5BE") else WaveyPalette.sage,
                width = 14f,
                startCap = RoundCap(),
                endCap = RoundCap(),
                jointType = JointType.ROUND,
                zIndex = 3.5f,
            )
        }

        // Active Route Waypoints (START, #2, ZIEL + optional ★ Sub-Event highlight)
        val waypoints = mapVM.activeDisplayedRoute
        waypoints.forEachIndexed { idx, wp ->
            MarkerComposable(
                keys = arrayOf<Any>("wp", wp.id, idx, wp.timeLabel, wp.activityNote, wp.isSpecialSubEvent, isDark),
                state = rememberMarkerState(key = "wp-${wp.id}", position = LatLng(wp.coordinate.latitude, wp.coordinate.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = 6f,
            ) {
                RouteWaypointPinView(waypoint = wp, index = idx, totalCount = waypoints.size, isDark = isDark)
            }
        }

        // Live Draft Location Pin when picking a custom coordinate on the map
        if (mapVM.composerOpen && mapVM.isPickingLocationOnMap) {
            val draftGeo = mapVM.composerCustomGeo ?: mapVM.activeComposerPlace.geo
            MarkerComposable(
                keys = arrayOf<Any>("draft", draftGeo.latitude, draftGeo.longitude, mapVM.activeComposerLocationTitle, isDark),
                state = rememberMarkerState(key = "draft-pin", position = LatLng(draftGeo.latitude, draftGeo.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = 7f,
            ) {
                DraftLocationPinView(
                    title = mapVM.activeComposerLocationTitle,
                    stampKind = mapVM.activeComposerTheme.stampKind,
                    isDark = isDark,
                )
            }
        }

        // Searched Geographical Location Pin
        mapVM.focusedGeoLocation?.let { geoLoc ->
            MarkerComposable(
                keys = arrayOf<Any>("geo", geoLoc.id, isDark),
                state = rememberMarkerState(key = "geo-${geoLoc.id}", position = LatLng(geoLoc.coordinate.latitude, geoLoc.coordinate.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = 6.5f,
            ) {
                SearchedGeoPinView(location = geoLoc, isDark = isDark)
            }
        }

        // DU Marker
        MarkerComposable(
            keys = arrayOf<Any>("du", isDark),
            state = rememberMarkerState(position = DuLatLng),
            anchor = Offset(0.5f, 0.5f),
            zIndex = 3f,
            onClick = { onTapDu(); true },
        ) { DuUserMarkerView() }

        // Nearby Community People Pins (using native GeoCoordinate directly)
        displayedPeople.forEach { person ->
            val isFocused = focusedPerson?.id == person.id
            MarkerComposable(
                keys = arrayOf<Any>("person", person.id, isFocused, isDark),
                state = rememberMarkerState(key = person.id, position = LatLng(person.geo.latitude, person.geo.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = if (isFocused) 4f else 2f,
                onClick = { onTapPerson(person); true },
            ) { NearbyPersonPinView(person = person, isFocused = isFocused, isDark = isDark) }
        }

        // Ghost Day Event Pins
        mapVM.ghostDayEvents.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            MarkerComposable(
                keys = arrayOf<Any>("ghost", ev.id, ev.dayOffset, isDark),
                state = rememberMarkerState(key = "ghost-${ev.id}", position = LatLng(place.geo.latitude, place.geo.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = 1f,
                onClick = { onSelectGhostEvent(ev, place); true },
            ) { GhostEventPinView(event = ev, dateBadge = mapVM.ghostDateBadge(ev.dayOffset), isDark = isDark) }
        }

        // Active Day Event Pins
        mapVM.eventsOnSelectedDay.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            val isSelected = ev.id == mapVM.selectedEventId
            MarkerComposable(
                keys = arrayOf<Any>("event", ev.id, isSelected, isDark),
                state = rememberMarkerState(key = "event-${ev.id}", position = LatLng(place.geo.latitude, place.geo.longitude)),
                anchor = Offset(0.5f, 1.0f),
                zIndex = if (isSelected) 5f else 2.5f,
                onClick = { onSelectEvent(ev, place); true },
            ) { ActiveEventPinView(event = ev, place = place, isSelected = isSelected, isDark = isDark) }
        }
    }
}
