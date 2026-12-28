package com.wavey.ui.map

import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.EventScheduleItem
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.RouteWaypoint
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

val MapCalendarViewModel.composerSupportsOutdoorRoute: Boolean
    get() = composerSelectedThemes.any { it.supportsOutdoorRoute }

val MapCalendarViewModel.activeComposerRouteVariation: SmartRouteVariation?
    get() = composerRouteVariations.firstOrNull { it.id == selectedRouteVariationId }
        ?: composerRouteVariations.firstOrNull()

val MapCalendarViewModel.activeDisplayedRoute: List<RouteWaypoint>
    get() = when {
        isPickingRouteOnMap -> composerRouteWaypoints
        else -> selectedEventId?.let { id -> events.firstOrNull { it.id == id } }
            ?.routeWaypoints?.takeIf { it.isNotEmpty() }.orEmpty()
    }

val MapCalendarViewModel.activeDisplayedStreetCoordinates: List<GeoCoordinate>
    get() {
        if (isPickingRouteOnMap) {
            val v = activeComposerRouteVariation
            if (v != null && v.coordinates.size >= 2) return v.coordinates
            return composerRouteWaypoints.map { it.coordinate }
        }
        val selected = selectedEventId?.let { id -> events.firstOrNull { it.id == id } } ?: return emptyList()
        if (selected.routeWaypoints.size < 2) return emptyList()
        return if (selected.routeGeometry.size >= 2) selected.routeGeometry else selected.routeWaypoints.map { it.coordinate }
    }

fun MapCalendarViewModel.startRoutePlanningForComposer() {
    editingRouteEventId = null
    isPickingLocationOnMap = false
    if (composerRouteWaypoints.isEmpty()) {
        val startGeo = composerCustomGeo ?: activeComposerPlace.geo
        composerRouteWaypoints = listOf(
            RouteWaypoint(label = "Start · $activeComposerLocationTitle", timeLabel = composerTime, coordinate = startGeo),
        )
        composerRouteVariations = emptyList()
    } else if (composerRouteWaypoints.size >= 2 && composerRouteVariations.isEmpty()) {
        triggerSmartRouteCalculation(updateWaypointSchedule = false)
    }
    composerRouteWaypoints.firstOrNull()?.let {
        cameraGeoCenter = it.coordinate
        cameraDistance = 2400.0
        cameraTrigger += 1
    }
    isPickingRouteOnMap = true
}

fun MapCalendarViewModel.startRoutePlanning(existingEvent: CalendarEvent) {
    editingRouteEventId = existingEvent.id
    composerTime = existingEvent.time
    isPickingLocationOnMap = false
    composerRouteWaypoints = existingEvent.routeWaypoints.ifEmpty {
        val startPlace = placeById(existingEvent.placeId)
        listOf(RouteWaypoint(label = "Start · ${startPlace.name}", timeLabel = existingEvent.time, coordinate = startPlace.geo))
    }
    selectedRouteVariationId = "shortest"
    selectedEventId = existingEvent.id
    detailEvent = null
    calendarExpandedTop = false
    composerRouteWaypoints.firstOrNull()?.let {
        cameraGeoCenter = it.coordinate
        cameraDistance = 2400.0
        cameraTrigger += 1
    }
    isPickingRouteOnMap = true
    triggerSmartRouteCalculation(updateWaypointSchedule = false)
}

fun MapCalendarViewModel.appendRouteWaypoint(geo: GeoCoordinate, customName: String? = null) {
    val label = customName?.trim()?.takeIf { it.isNotEmpty() } ?: nearestAreaName(geo)
    val nextTime = composerRouteWaypoints.lastOrNull()?.let { prev ->
        val meters = SmartStreetRouteService.straightDistance(prev.coordinate, geo)
        val rawMins = maxOf(5, (meters / 75.0).roundToInt())
        val rounded = maxOf(5, ((rawMins + 2) / 5) * 5)
        addScheduleMinutes(rounded, prev.timeLabel)
    } ?: composerTime
    composerRouteWaypoints = normalizeWaypoints(
        composerRouteWaypoints + RouteWaypoint(label = label, timeLabel = nextTime, coordinate = geo),
    )
    triggerSmartRouteCalculation(updateWaypointSchedule = true)
}

fun MapCalendarViewModel.selectRouteVariation(variation: SmartRouteVariation) {
    selectedRouteVariationId = variation.id
    applyLegTravelTimes(variation)
}

fun MapCalendarViewModel.ensureStreetGeometryLoadedForSelectedEvent() {
    if (isPickingRouteOnMap) return
    val targetId = selectedEventId ?: return
    val current = events.firstOrNull { it.id == targetId } ?: return
    if (current.routeWaypoints.size < 2 || current.routeGeometry.isNotEmpty()) return
    val waypoints = current.routeWaypoints
    scope.launch {
        val shortest = SmartStreetRouteService.calculateVariations(waypoints).firstOrNull() ?: return@launch
        events = events.map { ev ->
            if (ev.id == targetId && ev.routeGeometry.isEmpty()) {
                ev.copy(routeGeometry = shortest.coordinates, routeDistanceMeters = shortest.totalDistanceMeters)
            } else {
                ev
            }
        }
    }
}

private fun MapCalendarViewModel.triggerSmartRouteCalculation(updateWaypointSchedule: Boolean) {
    routeCalculationGeneration += 1
    val gen = routeCalculationGeneration
    if (composerRouteWaypoints.size < 2) {
        composerRouteVariations = emptyList()
        isCalculatingSmartRoute = false
        return
    }
    val snapshot = composerRouteWaypoints
    isCalculatingSmartRoute = true
    scope.launch {
        val variations = SmartStreetRouteService.calculateVariations(snapshot)
        if (gen != routeCalculationGeneration) return@launch
        composerRouteVariations = variations
        if (variations.none { it.id == selectedRouteVariationId }) {
            selectedRouteVariationId = variations.firstOrNull()?.id ?: "shortest"
        }
        if (updateWaypointSchedule) {
            activeComposerRouteVariation?.let { applyLegTravelTimes(it) }
        }
        isCalculatingSmartRoute = false
    }
}

private fun MapCalendarViewModel.applyLegTravelTimes(variation: SmartRouteVariation) {
    if (composerRouteWaypoints.size != variation.legTravelSeconds.size + 1) return
    val updated = composerRouteWaypoints.toMutableList()
    var cursor = parseScheduleMinutes(updated[0].timeLabel)
    for (legIdx in variation.legTravelSeconds.indices) {
        val rawMins = maxOf(5, (variation.legTravelSeconds[legIdx] / 60.0).roundToInt())
        val step = maxOf(5, ((rawMins + 2) / 5) * 5)
        cursor += step
        updated[legIdx + 1] = updated[legIdx + 1].copy(timeLabel = formatScheduleMinutes(minOf(23 * 60 + 55, cursor)))
    }
    composerRouteWaypoints = updated
}

fun MapCalendarViewModel.shiftRouteWaypointTime(id: String, deltaMinutes: Int) {
    val idx = composerRouteWaypoints.indexOfFirst { it.id == id }
    if (idx < 0) return
    val updated = composerRouteWaypoints.toMutableList()
    var cursor = (parseScheduleMinutes(updated[idx].timeLabel) + deltaMinutes).coerceIn(0, 23 * 60 + 55)
    updated[idx] = updated[idx].copy(timeLabel = formatScheduleMinutes(cursor))
    for (nextIdx in (idx + 1) until updated.size) {
        val nextMins = parseScheduleMinutes(updated[nextIdx].timeLabel)
        if (nextMins < cursor + 5) {
            cursor = minOf(23 * 60 + 55, cursor + 5)
            updated[nextIdx] = updated[nextIdx].copy(timeLabel = formatScheduleMinutes(cursor))
        } else {
            cursor = nextMins
        }
    }
    composerRouteWaypoints = updated
}

fun MapCalendarViewModel.updateRouteWaypointActivity(id: String, activityNote: String, isSpecialSubEvent: Boolean) {
    composerRouteWaypoints = composerRouteWaypoints.map { wp ->
        if (wp.id == id) wp.copy(activityNote = activityNote.take(80), isSpecialSubEvent = isSpecialSubEvent) else wp
    }
}

fun MapCalendarViewModel.removeRouteWaypoint(id: String) {
    composerRouteWaypoints = normalizeWaypoints(composerRouteWaypoints.filterNot { it.id == id })
    triggerSmartRouteCalculation(updateWaypointSchedule = true)
}

fun MapCalendarViewModel.undoLastRouteWaypoint() {
    if (composerRouteWaypoints.isEmpty()) return
    composerRouteWaypoints = normalizeWaypoints(composerRouteWaypoints.dropLast(1))
    triggerSmartRouteCalculation(updateWaypointSchedule = true)
}

fun MapCalendarViewModel.clearRouteWaypoints() {
    composerRouteWaypoints = emptyList()
    composerRouteVariations = emptyList()
    isCalculatingSmartRoute = false
}

internal fun MapCalendarViewModel.applyHamburgRoutePreset(preset: HamburgRoutePreset) {
    composerRouteWaypoints = preset.waypoints
    selectedRouteVariationId = "shortest"
    preset.waypoints.firstOrNull()?.let { first ->
        composerCustomGeo = first.coordinate
        composerCustomLocationName = preset.startName
        composerCustomAreaLabel = preset.area
        composerCustomDistanceLabel = GeoLocationSearchService.distanceFromUserLabel(first.coordinate)
    }
    triggerSmartRouteCalculation(updateWaypointSchedule = true)
}

fun MapCalendarViewModel.finishRoutePlanning() {
    val editingId = editingRouteEventId
    if (editingId != null) {
        events = events.map { ev ->
            if (ev.id == editingId) {
                ev.copy(
                    routeWaypoints = composerRouteWaypoints,
                    routeGeometry = activeComposerRouteVariation?.coordinates.orEmpty(),
                    routeDistanceMeters = activeComposerRouteVariation?.totalDistanceMeters,
                )
            } else {
                ev
            }
        }
        editingRouteEventId = null
    } else if (composerCustomGeo == null) {
        composerRouteWaypoints.firstOrNull()?.let { first ->
            if (SmartStreetRouteService.straightDistance(first.coordinate, activeComposerPlace.geo) > 80.0) {
                selectCustomMapCoordinate(first.coordinate)
            }
        }
    }
    isPickingRouteOnMap = false
}

fun MapCalendarViewModel.routeTotalDistanceMeters(
    waypoints: List<RouteWaypoint>,
    overrideMeters: Double? = null,
): Double {
    if (overrideMeters != null && overrideMeters > 0.0) return overrideMeters
    if (waypoints == composerRouteWaypoints) {
        activeComposerRouteVariation?.totalDistanceMeters?.let { return it }
    }
    if (waypoints.size < 2) return 0.0
    var total = 0.0
    for (i in 1 until waypoints.size) {
        total += SmartStreetRouteService.straightDistance(waypoints[i - 1].coordinate, waypoints[i].coordinate)
    }
    return total
}

fun MapCalendarViewModel.formatDistanceMeters(meters: Double): String =
    if (meters < 1000.0) "${meters.roundToInt()} m" else String.format(Locale.GERMANY, "%.1f km", meters / 1000.0)

fun MapCalendarViewModel.routeDistanceSummary(waypoints: List<RouteWaypoint>, overrideMeters: Double? = null): String =
    formatDistanceMeters(routeTotalDistanceMeters(waypoints, overrideMeters))

fun MapCalendarViewModel.routeTimeSpanSummary(waypoints: List<RouteWaypoint>): String {
    val first = waypoints.firstOrNull() ?: return composerTime
    val last = waypoints.lastOrNull()
    return if (last == null || waypoints.size <= 1) "${first.timeLabel} Uhr" else "${first.timeLabel}–${last.timeLabel} Uhr"
}

private fun normalizeWaypoints(list: List<RouteWaypoint>): List<RouteWaypoint> =
    list.mapIndexed { i, wp ->
        val cleanBase = wp.label
            .replace("Start · ", "")
            .replace("Ziel · ", "")
            .replace(Regex("Etappe \\d+ · "), "")
        val prefix = when (i) {
            0 -> "Start · "
            list.lastIndex -> "Ziel · "
            else -> "Etappe ${i + 1} · "
        }
        wp.copy(label = "$prefix$cleanBase")
    }
