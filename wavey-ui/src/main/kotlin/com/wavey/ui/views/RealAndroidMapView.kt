package com.wavey.ui.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.MapPlace
import com.wavey.core.models.Person
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.MapCalendarViewModel
import kotlin.math.roundToInt

/**
 * Interactive 3D-tilted Hamburg Kiez Map (Sternschanze, Hamburg-Mitte, St. Georg, Binnenalster & Fleet)
 * with smooth camera fly-to animations, pan/zoom gestures, DU resonance zone, nearby people pins,
 * ghost day pins, and active day 2D flat stamp pins — zero external API key required.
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

    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }
    var zoomScale by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(mapVM.cameraTrigger) {
        val targetPt = SeedEventsData.mapPoint(mapVM.cameraGeoCenter)
        val desiredZoom = (5600.0 / mapVM.cameraDistance.coerceIn(1400.0, 6200.0)).toFloat().coerceIn(0.95f, 2.2f)
        zoomScale = desiredZoom
        panOffsetX = ((50.0 - targetPt.x) * 4.2 * desiredZoom).toFloat()
        panOffsetY = ((48.0 - targetPt.y) * 4.2 * desiredZoom).toFloat()
    }

    val animZoom by animateFloatAsState(zoomScale, tween(480), label = "mapZoom")
    val animPanX by animateFloatAsState(panOffsetX, tween(480), label = "mapPanX")
    val animPanY by animateFloatAsState(panOffsetY, tween(480), label = "mapPanY")
    val tiltX by animateFloatAsState(if (mapVM.is3DTilted) 26f else 0f, tween(480), label = "mapTilt")

    val bgLand = Color.fromHex(if (isDark) "#111A1D" else "#EAE3D7")
    val parkColor = Color.fromHex(if (isDark) "#172721" else "#D5E2CE")
    val waterColor = Color.fromHex(if (isDark) "#132933" else "#B8D6DE")
    val roadMajor = Color.fromHex(if (isDark) "#26363B" else "#F7F3EC")
    val roadMinor = Color.fromHex(if (isDark) "#1B282C" else "#DFD6C8")
    val blockColor = Color.fromHex(if (isDark) "#162125" else "#E2D9CB")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(bgLand)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    zoomScale = (zoomScale * zoom).coerceIn(0.85f, 2.6f)
                    panOffsetX = (panOffsetX + pan.x).coerceIn(-420f, 420f)
                    panOffsetY = (panOffsetY + pan.y).coerceIn(-420f, 420f)
                }
            },
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Base Map Layer (3D perspective tilted)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animZoom
                    scaleY = animZoom
                    translationX = animPanX
                    translationY = animPanY
                    rotationX = tiltX
                    cameraDistance = 14f * density
                },
        ) {
            fun pt(xPct: Float, yPct: Float): Offset = Offset(size.width * xPct / 100f, size.height * yPct / 100f)

            // City blocks subtle grid
            for (i in 1..12) {
                val x = size.width * i / 13f
                drawLine(roadMinor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.6f)
            }
            for (j in 1..16) {
                val y = size.height * j / 17f
                drawLine(roadMinor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.6f)
            }

            // Schanzenpark & Planten un Blomen
            val park1 = Path().apply {
                moveTo(pt(24f, 26f).x, pt(24f, 26f).y)
                lineTo(pt(39f, 28f).x, pt(39f, 28f).y)
                lineTo(pt(42f, 42f).x, pt(42f, 42f).y)
                lineTo(pt(28f, 40f).x, pt(28f, 40f).y)
                close()
            }
            drawPath(park1, parkColor)

            // Binnenalster & Außenalster
            val alster = Path().apply {
                moveTo(pt(48f, 18f).x, pt(48f, 18f).y)
                lineTo(pt(66f, 20f).x, pt(66f, 20f).y)
                lineTo(pt(64f, 41f).x, pt(64f, 41f).y)
                lineTo(pt(50f, 43f).x, pt(50f, 43f).y)
                lineTo(pt(46f, 32f).x, pt(46f, 32f).y)
                close()
            }
            drawPath(alster, waterColor)

            // Fleet / Elbe Canal
            val fleet = Path().apply {
                moveTo(pt(53f, 43f).x, pt(53f, 43f).y)
                quadraticTo(pt(49f, 58f).x, pt(49f, 58f).y, pt(44f, 76f).x, pt(44f, 76f).y)
                lineTo(pt(50f, 78f).x, pt(50f, 78f).y)
                quadraticTo(pt(55f, 60f).x, pt(55f, 60f).y, pt(58f, 43f).x, pt(58f, 43f).y)
                close()
            }
            drawPath(fleet, waterColor)

            // Architectural urban blocks
            listOf(
                Triple(18f, 46f, 12f),
                Triple(34f, 50f, 10f),
                Triple(68f, 46f, 14f),
                Triple(60f, 58f, 11f),
            ).forEach { (bx, by, bs) ->
                drawRoundRect(
                    color = blockColor,
                    topLeft = pt(bx, by),
                    size = androidx.compose.ui.geometry.Size(size.width * bs / 100f, size.height * 0.05f),
                )
            }

            // Major Hamburg Arteries (Schulterblatt, Jungfernstieg, Lange Reihe)
            drawLine(roadMajor, pt(12f, 45f), pt(88f, 48f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawLine(roadMajor, pt(22f, 20f), pt(58f, 82f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(roadMajor, pt(74f, 22f), pt(68f, 76f), strokeWidth = 6f, cap = StrokeCap.Round)

            // Kiez-Puls Resonance Zone around DU (day 0)
            if (mapVM.selectedDayOffset == 0) {
                val duPt = pt(50f, 48f)
                val radius = size.minDimension * 0.22f
                drawCircle(WaveyPalette.petrol.copy(alpha = if (isDark) 0.13f else 0.10f), radius, duPt)
                drawCircle(WaveyPalette.petrol.copy(alpha = 0.42f), radius, duPt, style = Stroke(width = 2.6f))
            }
        }

        // Helper to project 0..100 coordinates into current panned/zoomed viewport
        fun projectOffset(xPct: Double, yPct: Double, pinHalfW: Int = 60, pinH: Int = 70): IntOffset {
            val baseX = (xPct / 100.0) * widthPx
            val baseY = (yPct / 100.0) * heightPx
            val cx = widthPx / 2.0
            val cy = heightPx / 2.0
            val sx = cx + (baseX - cx) * animZoom + animPanX
            val sy = cy + (baseY - cy) * animZoom + animPanY
            return IntOffset(sx.roundToInt() - pinHalfW, sy.roundToInt() - pinH)
        }

        // DU (Current User) Marker
        Box(
            modifier = Modifier
                .offset { projectOffset(50.0, 48.0, pinHalfW = 46, pinH = 46) }
                .size(46.dp)
                .clickable(onClick = onTapDu),
            contentAlignment = Alignment.Center,
        ) {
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

        // Nearby Community People Pins
        displayedPeople.forEach { person ->
            val isFocused = focusedPerson?.id == person.id
            Box(
                modifier = Modifier
                    .offset { projectOffset(person.mapCoords.x, person.mapCoords.y, pinHalfW = 90, pinH = 120) }
                    .clickable { onTapPerson(person) },
            ) {
                NearbyPersonPinView(person = person, isFocused = isFocused, isDark = isDark)
            }
        }

        // Ghost Day Event Pins
        mapVM.ghostDayEvents.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            Box(
                modifier = Modifier
                    .offset { projectOffset(place.coords.x, place.coords.y, pinHalfW = 55, pinH = 95) }
                    .clickable { onSelectGhostEvent(ev, place) },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    WaveyFlatStampView(
                        kind = ev.stampKind,
                        size = 28.dp,
                        modifier = Modifier
                            .alpha(0.88f)
                            .border(1.dp, WaveyPalette.ivory.copy(alpha = 0.55f), CircleShape),
                    )
                    Text(
                        text = mapVM.ghostDateBadge(ev.dayOffset),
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
        }

        // Active Day Event Pins
        mapVM.eventsOnSelectedDay.forEach { ev ->
            val place = mapVM.placeById(ev.placeId)
            val isSelected = ev.id == mapVM.selectedEventId
            Box(
                modifier = Modifier
                    .offset { projectOffset(place.coords.x, place.coords.y, pinHalfW = 90, pinH = 135) }
                    .clickable { onSelectEvent(ev, place) },
            ) {
                ActiveEventPinView(event = ev, place = place, isSelected = isSelected, isDark = isDark)
            }
        }
    }
}

@Composable
private fun NearbyPersonPinView(person: Person, isFocused: Boolean, isDark: Boolean) {
    Column(
        modifier = Modifier.scale(if (isFocused) 1.08f else 1.0f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ProfileAvatarView(
            person = person,
            size = if (isFocused) 44.dp else 34.dp,
            teardropFrame = true,
            showLiveDot = person.isLiveNow,
            isDark = isDark,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (isFocused) WaveyPalette.petrol
                    else if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.82f)
                    else Color.fromHex("#FAF6F0").copy(alpha = 0.88f),
                )
                .border(0.9.dp, if (isFocused) WaveyPalette.ivory.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f), RoundedCornerShape(percent = 50))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (person.isLiveNow) {
                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(WaveyPalette.sage))
            }
            Text(
                text = "${person.firstName} · ${person.distanceLabel}",
                style = WaveyTypography.mono(8.5f),
                color = if (isFocused || isDark) WaveyPalette.ivory else Color.fromHex("#221B18"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .width(1.8.dp)
                .height(if (isFocused) 9.dp else 6.dp)
                .background(if (isFocused) WaveyPalette.petrol else WaveyPalette.ochre.copy(alpha = 0.75f)),
        )
    }
}

@Composable
private fun ActiveEventPinView(event: CalendarEvent, place: MapPlace, isSelected: Boolean, isDark: Boolean) {
    val shortVenue = place.name.split(" ").firstOrNull() ?: place.name
    val eventColor = Color.fromHex(event.colorHex)

    Column(
        modifier = Modifier.scale(if (isSelected) 1.06f else 1.0f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(eventColor.copy(alpha = 0.28f)))
            }
            WaveyFlatStampView(
                kind = event.stampKind,
                size = if (isSelected) 40.dp else 35.dp,
                modifier = Modifier
                    .shadow(if (isSelected) 8.dp else 5.dp, CircleShape)
                    .border(if (isSelected) 2.2.dp else 1.4.dp, WaveyPalette.ivory, CircleShape),
            )
        }
        Text(
            text = "${event.time} · $shortVenue",
            style = WaveyTypography.mono(9f),
            color = if (isSelected || isDark) WaveyPalette.ivory else Color.fromHex("#221B18"),
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (isSelected) Color.fromHex("#1A1412").copy(alpha = 0.92f)
                    else if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.84f)
                    else Color.fromHex("#FAF6F0").copy(alpha = 0.90f),
                )
                .border(1.dp, if (isSelected) eventColor else Color.White.copy(alpha = 0.24f), RoundedCornerShape(percent = 50))
                .padding(horizontal = 7.dp, vertical = 3.dp),
        )
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(if (isSelected) 11.dp else 8.dp)
                .background(if (isSelected) eventColor else WaveyPalette.ivory.copy(alpha = 0.75f)),
        )
    }
}
