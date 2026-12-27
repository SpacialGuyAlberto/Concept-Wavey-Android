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
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.wavey.core.data.SeedEventsData
import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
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
 * dark/light theme synchronization, DU resonance zone, nearby people pins, ghost day pins,
 * and active day flat stamp pins — matching RealIOSMapView.swift 1:1.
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
        MapProperties(
            mapType = MapType.NORMAL,
            isBuildingEnabled = true,
            isTrafficEnabled = false,
            isIndoorEnabled = false,
        )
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

        // DU (Current User) Marker
        MarkerComposable(
            keys = arrayOf<Any>("du", isDark),
            state = rememberMarkerState(position = DuLatLng),
            anchor = Offset(0.5f, 0.5f),
            zIndex = 3f,
            onClick = {
                onTapDu()
                true
            },
        ) {
            DuUserMarkerView()
        }

        // Nearby Community People Pins
        displayedPeople.forEach { person ->
            val pGeo = SeedEventsData.geoCoordinate(person.mapCoords)
            val pLatLng = LatLng(pGeo.latitude, pGeo.longitude)
            val isFocused = focusedPerson?.id == person.id
            MarkerComposable(
                keys = arrayOf<Any>("person", person.id, isFocused, isDark),
                state = rememberMarkerState(key = person.id, position = pLatLng),
                anchor = Offset(0.5f, 1.0f),
                zIndex = if (isFocused) 4f else 2f,
                onClick = {
                    onTapPerson(person)
                    true
                },
            ) {
                NearbyPersonPinView(person = person, isFocused = isFocused, isDark = isDark)
            }
        }

        // Ghost Day Event Pins
        mapVM.ghostDayEvents.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            val coord = LatLng(place.geo.latitude, place.geo.longitude)
            MarkerComposable(
                keys = arrayOf<Any>("ghost", ev.id, ev.dayOffset, isDark),
                state = rememberMarkerState(key = "ghost-${ev.id}", position = coord),
                anchor = Offset(0.5f, 1.0f),
                zIndex = 1f,
                onClick = {
                    onSelectGhostEvent(ev, place)
                    true
                },
            ) {
                GhostEventPinView(
                    event = ev,
                    dateBadge = mapVM.ghostDateBadge(ev.dayOffset),
                    isDark = isDark,
                )
            }
        }

        // Active Day Event Pins
        mapVM.eventsOnSelectedDay.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            val coord = LatLng(place.geo.latitude, place.geo.longitude)
            val isSelected = ev.id == mapVM.selectedEventId
            MarkerComposable(
                keys = arrayOf<Any>("event", ev.id, isSelected, isDark),
                state = rememberMarkerState(key = "event-${ev.id}", position = coord),
                anchor = Offset(0.5f, 1.0f),
                zIndex = if (isSelected) 5f else 2.5f,
                onClick = {
                    onSelectEvent(ev, place)
                    true
                },
            ) {
                ActiveEventPinView(event = ev, place = place, isSelected = isSelected, isDark = isDark)
            }
        }
    }
}

@Composable
private fun DuUserMarkerView() {
    Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(WaveyPalette.petrol.copy(alpha = 0.28f)),
        )
        Box(
            modifier = Modifier
                .size(29.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(WaveyPalette.petrol)
                .border(2.dp, WaveyPalette.ivory, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("DU", style = WaveyTypography.mono(9.5f), color = WaveyPalette.ivory)
        }
    }
}

@Composable
private fun GhostEventPinView(
    event: CalendarEvent,
    dateBadge: String,
    isDark: Boolean,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        WaveyFlatStampView(
            kind = event.stampKind,
            size = 28.dp,
            modifier = Modifier
                .alpha(0.88f)
                .border(1.dp, WaveyPalette.ivory.copy(alpha = 0.55f), CircleShape),
        )
        Text(
            text = dateBadge,
            style = WaveyTypography.mono(8.5f),
            color = if (isDark) WaveyPalette.ivory.copy(alpha = 0.88f) else Color.fromHex("#221B18"),
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.78f) else Color.fromHex("#FAF6F0").copy(alpha = 0.85f))
                .padding(horizontal = 5.dp, vertical = 1.5.dp),
        )
        Box(modifier = Modifier.width(1.5.dp).height(8.dp).background(WaveyPalette.ivory.copy(alpha = 0.45f)))
    }
}

private fun distanceToZoom(distanceMeters: Double): Float {
    val clamped = distanceMeters.coerceIn(400.0, 20_000.0)
    return (16.2 - ln(clamped / 800.0) / ln(2.0)).toFloat().coerceIn(11.5f, 18.5f)
}
