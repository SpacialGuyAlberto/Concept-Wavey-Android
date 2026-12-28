package com.wavey.ui.map

import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.shared.FlatStampKind
import java.util.UUID

suspend fun MapCalendarViewModel.submitComposerEvent(): CalendarEvent {
    val theme = activeComposerTheme
    val targetPlace = composerCustomGeo?.let { customGeo ->
        val customPlace = MapPlace(
            id = "custom-pin-${UUID.randomUUID().toString().take(8)}",
            name = composerCustomLocationName ?: "Gewählter Punkt",
            area = composerCustomAreaLabel ?: nearestAreaName(customGeo),
            typeLabel = "Kartenpunkt",
            distanceLabel = composerCustomDistanceLabel ?: GeoLocationSearchService.distanceFromUserLabel(customGeo),
            geo = customGeo,
            stampKind = theme.stampKind,
        )
        places = listOf(customPlace) + places
        composerPlaceId = customPlace.id
        customPlace
    } ?: placeById(composerPlaceId)

    val invitedCount = composerInvitedFriendIds.size
    val seatsSummary = if (composerIsPublic) {
        if (invitedCount > 0) "Öffentlich · +$invitedCount eingeladen" else "Öffentlich im Kiez"
    } else {
        if (invitedCount > 0) "Privat · $invitedCount Freunde" else "Privater Plan"
    }
    val finalImages = composerImages.ifEmpty { theme.defaultImages }
    val extraThemes = composerSelectedThemes.drop(1)
    val titleSuffix = if (extraThemes.isEmpty()) "" else " · +${extraThemes.size}"
    val cleanDesc = composerDescription.trim()
    val finalDescription = cleanDesc.ifEmpty { "${theme.label} im ${targetPlace.name} (${targetPlace.area})." }

    val newEvent = CalendarEvent(
        id = "ev-custom-${UUID.randomUUID().toString().take(8)}",
        dayOffset = composerDayOffset,
        time = composerTime,
        title = "${theme.label}$titleSuffix",
        placeId = targetPlace.id,
        category = theme.category,
        layer = if (composerIsPublic) theme.layer else MapLayerFilter.EVENTS,
        stampKind = theme.stampKind,
        colorHex = theme.colorHex,
        seatsLabel = seatsSummary,
        attendees = if (invitedCount > 0) composerInvitedFriendIds.toList() else listOf("maya"),
        invitedFriendIds = composerInvitedFriendIds.toList(),
        images = finalImages,
        description = finalDescription,
        isPublic = composerIsPublic,
        createdByUser = true,
        routeWaypoints = if (composerSupportsOutdoorRoute) composerRouteWaypoints else emptyList(),
        routeGeometry = if (composerSupportsOutdoorRoute) activeComposerRouteVariation?.coordinates.orEmpty() else emptyList(),
        routeDistanceMeters = if (composerSupportsOutdoorRoute) activeComposerRouteVariation?.totalDistanceMeters else null,
        scheduleItems = composerScheduleItems,
    )

    val created = runCatching { eventRepository.createEvent(newEvent) }.getOrDefault(newEvent)
    events = listOf(created) + events
    savedEventIds = savedEventIds + created.id
    selectedDayOffset = created.dayOffset
    syncCalendarWeekToSelectedDay()
    selectedEventId = created.id
    activePlaceFilterId = targetPlace.id
    cameraGeoCenter = targetPlace.geo
    cameraDistance = 1550.0
    cameraTrigger += 1
    composerOpen = false
    isPickingLocationOnMap = false
    isPickingRouteOnMap = false
    composerRouteWaypoints = emptyList()
    composerRouteVariations = emptyList()
    selectedRouteVariationId = "shortest"
    composerScheduleItems = emptyList()
    calendarExpandedTop = false
    return created
}

suspend fun MapCalendarViewModel.createSpontanEvent(title: String, areaName: String, durationMin: Int): CalendarEvent {
    val targetPlace = places.firstOrNull { it.area == areaName } ?: places.firstOrNull() ?: SeedEventsData.places.first()
    val newEvent = CalendarEvent(
        id = "ev-spontan-${UUID.randomUUID().toString().take(8)}",
        dayOffset = 0,
        time = "${durationMin}m",
        title = title,
        placeId = targetPlace.id,
        category = "Coffee",
        layer = MapLayerFilter.SPONTAN,
        stampKind = FlatStampKind.SPONTAN,
        colorHex = "#B3644B",
        seatsLabel = "Spontan · 1/3 Plätze",
        attendees = listOf("maya"),
        description = "$title im ${targetPlace.name} ($areaName).",
    )
    val created = runCatching { eventRepository.createEvent(newEvent) }.getOrDefault(newEvent)
    events = listOf(created) + events
    selectedDayOffset = 0
    syncCalendarWeekToSelectedDay()
    selectedEventId = created.id
    activeLayer = MapLayerFilter.ALL
    cameraGeoCenter = targetPlace.geo
    cameraDistance = 1650.0
    cameraTrigger += 1
    return created
}
