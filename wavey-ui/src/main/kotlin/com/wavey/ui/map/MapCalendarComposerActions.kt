package com.wavey.ui.map

import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PredeterminedTheme
import com.wavey.core.shared.AnalogEmojiID
import com.wavey.core.shared.FlatStampKind
import java.util.UUID

fun MapCalendarViewModel.toggleSaved(event: CalendarEvent): Boolean {
    return if (event.id in savedEventIds) {
        savedEventIds = savedEventIds - event.id
        false
    } else {
        savedEventIds = savedEventIds + event.id
        true
    }
}

fun MapCalendarViewModel.setEventReaction(eventId: String, emoji: AnalogEmojiID) {
    eventReactions = eventReactions + (eventId to emoji)
}

fun MapCalendarViewModel.openComposer(dayOffset: Int) {
    val defaultTheme = SeedEventsData.themes[0]
    composerDayOffset = dayOffset
    composerThemeId = defaultTheme.id
    composerTime = "19:00"
    composerPlaceId = activePlaceFilterId ?: (places.firstOrNull()?.id ?: "cafe-neustadt")
    composerInvitedFriendIds = emptySet()
    composerIsPublic = true
    composerImages = defaultTheme.defaultImages
    composerCustomPhotosTouched = false
    composerPhotoPickerOpen = false
    isPickingLocationOnMap = false
    composerOpen = true
}

fun MapCalendarViewModel.selectComposerTheme(theme: PredeterminedTheme) {
    composerThemeId = theme.id
    if (!composerCustomPhotosTouched) {
        composerImages = theme.defaultImages
    }
}

fun MapCalendarViewModel.toggleComposerLibraryImage(url: String) {
    composerCustomPhotosTouched = true
    composerImages = if (url in composerImages) {
        if (composerImages.size > 1) composerImages - url else composerImages
    } else {
        composerImages + url
    }
}

fun MapCalendarViewModel.removeComposerImage(index: Int) {
    if (composerImages.size <= 1 || index !in composerImages.indices) return
    composerCustomPhotosTouched = true
    composerImages = composerImages.toMutableList().also { it.removeAt(index) }
}

fun MapCalendarViewModel.addPickedPhotoUri(uriString: String) {
    composerCustomPhotosTouched = true
    composerImages = listOf(uriString) + composerImages
}

fun MapCalendarViewModel.selectComposerPlace(place: MapPlace) {
    composerPlaceId = place.id
    cameraFocus = place.coords
    cameraGeoCenter = place.geo
    cameraDistance = 1950.0
    cameraTrigger += 1
}

fun MapCalendarViewModel.toggleInvitedFriend(friendId: String) {
    composerInvitedFriendIds = if (friendId in composerInvitedFriendIds) {
        composerInvitedFriendIds - friendId
    } else {
        composerInvitedFriendIds + friendId
    }
}

suspend fun MapCalendarViewModel.submitComposerEvent(): CalendarEvent {
    val theme = activeComposerTheme
    val targetPlace = placeById(composerPlaceId)
    val invitedCount = composerInvitedFriendIds.size
    val seatsSummary = if (composerIsPublic) {
        if (invitedCount > 0) "Öffentlich · +$invitedCount eingeladen" else "Öffentlich im Kiez"
    } else {
        if (invitedCount > 0) "Privat · $invitedCount Freunde" else "Privater Plan"
    }
    val finalImages = composerImages.ifEmpty { theme.defaultImages }

    val newEvent = CalendarEvent(
        id = "ev-custom-${UUID.randomUUID().toString().take(8)}",
        dayOffset = composerDayOffset,
        time = composerTime,
        title = theme.label,
        placeId = targetPlace.id,
        category = theme.category,
        layer = if (composerIsPublic) theme.layer else MapLayerFilter.EVENTS,
        stampKind = theme.stampKind,
        colorHex = theme.colorHex,
        seatsLabel = seatsSummary,
        attendees = if (invitedCount > 0) composerInvitedFriendIds.toList() else listOf("maya"),
        invitedFriendIds = composerInvitedFriendIds.toList(),
        images = finalImages,
        description = "${theme.label} im ${targetPlace.name} (${targetPlace.area}).",
        isPublic = composerIsPublic,
        createdByUser = true,
    )

    val created = runCatching { eventRepository.createEvent(newEvent) }.getOrDefault(newEvent)
    events = listOf(created) + events
    savedEventIds = savedEventIds + created.id
    selectedDayOffset = created.dayOffset
    syncCalendarWeekToSelectedDay()
    selectedEventId = created.id
    activePlaceFilterId = targetPlace.id
    cameraFocus = targetPlace.coords
    cameraGeoCenter = targetPlace.geo
    cameraDistance = 1550.0
    cameraTrigger += 1
    composerOpen = false
    calendarExpandedTop = false
    return created
}

suspend fun MapCalendarViewModel.createSpontanEvent(
    title: String,
    areaName: String,
    durationMin: Int,
): CalendarEvent {
    val targetPlace = places.firstOrNull { it.area == areaName } ?: places.firstOrNull() ?: SeedEventsData.places[0]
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
    cameraFocus = targetPlace.coords
    cameraGeoCenter = targetPlace.geo
    cameraDistance = 1650.0
    cameraTrigger += 1
    return created
}
