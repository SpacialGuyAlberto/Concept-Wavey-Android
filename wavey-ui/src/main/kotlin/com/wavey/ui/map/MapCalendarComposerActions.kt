package com.wavey.ui.map

import com.wavey.core.data.SeedEventsData
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PredeterminedTheme
import com.wavey.core.shared.AnalogEmojiID
import com.wavey.core.shared.FlatStampKind
import java.util.Locale
import java.util.UUID

fun MapCalendarViewModel.setEventReaction(eventId: String, emoji: AnalogEmojiID) {
    eventReactions = eventReactions + (eventId to emoji)
}

fun MapCalendarViewModel.toggleSaved(event: CalendarEvent): Boolean {
    return if (event.id in savedEventIds) {
        savedEventIds = savedEventIds - event.id
        false
    } else {
        savedEventIds = savedEventIds + event.id
        true
    }
}

val MapCalendarViewModel.composerSelectedThemes: List<PredeterminedTheme>
    get() = SeedEventsData.themes.filter { it.id in composerSelectedThemeIds }

val MapCalendarViewModel.primaryComposerTheme: PredeterminedTheme?
    get() = composerSelectedThemes.firstOrNull()

val MapCalendarViewModel.activeComposerTheme: PredeterminedTheme
    get() = primaryComposerTheme
        ?: SeedEventsData.themes.firstOrNull { it.id == composerThemeId }
        ?: SeedEventsData.themes.first()

val MapCalendarViewModel.activeComposerPlace: MapPlace
    get() = placeById(composerPlaceId)

val MapCalendarViewModel.activeComposerLocationTitle: String
    get() = if (composerCustomGeo != null && !composerCustomLocationName.isNullOrBlank()) {
        composerCustomLocationName!!
    } else {
        activeComposerPlace.name
    }

val MapCalendarViewModel.activeComposerLocationMeta: String
    get() = composerCustomGeo?.let { geo ->
        val area = composerCustomAreaLabel ?: "Hamburg"
        val dist = composerCustomDistanceLabel ?: GeoLocationSearchService.distanceFromUserLabel(geo)
        "$area · $dist"
    } ?: "${activeComposerPlace.area} · ${activeComposerPlace.distanceLabel}"

val MapCalendarViewModel.activeComposerCoordinateLabel: String
    get() {
        val geo = composerCustomGeo ?: activeComposerPlace.geo
        return String.format(Locale.US, "%.4f° N, %.4f° E", geo.latitude, geo.longitude)
    }

/** 5 inline theme circles next to '+' (prioritizing any selected theme outside the first 5). */
val MapCalendarViewModel.visibleInlineComposerThemes: List<PredeterminedTheme>
    get() {
        val all = SeedEventsData.themes
        val base = all.take(5)
        val extraSelected = all.drop(5).filter { it.id in composerSelectedThemeIds }
        return if (extraSelected.isNotEmpty()) {
            val keep = maxOf(0, 5 - extraSelected.size)
            (base.take(keep) + extraSelected).take(5)
        } else {
            base
        }
    }

/** Alternative venues below the active location card (never duplicating the selected venue). */
val MapCalendarViewModel.alternativeComposerPlaces: List<MapPlace>
    get() = if (composerCustomGeo != null) places.take(4) else places.filter { it.id != composerPlaceId }

fun MapCalendarViewModel.openComposer(dayOffset: Int) {
    val defaultTheme = SeedEventsData.themes.first()
    composerDayOffset = dayOffset
    composerThemeId = defaultTheme.id
    composerSelectedThemeIds = emptyList()
    composerDescription = ""
    composerTime = "19:00"
    composerPlaceId = activePlaceFilterId ?: (places.firstOrNull()?.id ?: "cafe-neustadt")
    composerCustomGeo = null
    composerCustomLocationName = null
    composerCustomDistanceLabel = null
    composerCustomAreaLabel = null
    composerInvitedFriendIds = emptySet()
    composerIsPublic = true
    composerImages = defaultTheme.defaultImages
    composerCustomPhotosTouched = false
    composerPhotoPickerOpen = false
    isPickingLocationOnMap = false
    isPickingRouteOnMap = false
    composerRouteWaypoints = emptyList()
    composerRouteVariations = emptyList()
    selectedRouteVariationId = "shortest"
    isCalculatingSmartRoute = false
    composerScheduleItems = emptyList()
    editingRouteEventId = null
    composerOpen = true
}

fun MapCalendarViewModel.toggleComposerTheme(theme: PredeterminedTheme) {
    composerSelectedThemeIds = if (theme.id in composerSelectedThemeIds) {
        composerSelectedThemeIds - theme.id
    } else {
        composerSelectedThemeIds + theme.id
    }
    val firstId = composerSelectedThemeIds.firstOrNull()
    val firstTheme = SeedEventsData.themes.firstOrNull { it.id == firstId }
    if (firstTheme != null) {
        composerThemeId = firstTheme.id
        if (!composerCustomPhotosTouched) {
            composerImages = firstTheme.defaultImages
        }
    }
}

fun MapCalendarViewModel.selectComposerTheme(theme: PredeterminedTheme) {
    if (theme.id !in composerSelectedThemeIds) {
        composerSelectedThemeIds = listOf(theme.id) + composerSelectedThemeIds
    }
    composerThemeId = theme.id
    if (!composerCustomPhotosTouched) {
        composerImages = theme.defaultImages
    }
}

fun MapCalendarViewModel.appendDescriptionPrompt(prompt: String) {
    val trimmed = composerDescription.trim()
    composerDescription = when {
        trimmed.isEmpty() -> prompt
        !trimmed.contains(prompt) -> "$trimmed · $prompt".take(160)
        else -> trimmed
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
    composerImages = composerImages.toMutableList().apply { removeAt(index) }
}

fun MapCalendarViewModel.addPickedPhotoUri(uriString: String) {
    if (uriString.isBlank()) return
    composerCustomPhotosTouched = true
    composerImages = listOf(uriString) + composerImages
}

fun MapCalendarViewModel.selectComposerPlace(place: MapPlace) {
    composerPlaceId = place.id
    composerCustomGeo = null
    composerCustomLocationName = null
    composerCustomDistanceLabel = null
    composerCustomAreaLabel = null
    cameraGeoCenter = place.geo
    cameraDistance = 1950.0
    cameraTrigger += 1
}

fun MapCalendarViewModel.selectCustomMapCoordinate(geo: GeoCoordinate) {
    val area = nearestAreaName(geo)
    val dist = GeoLocationSearchService.distanceFromUserLabel(geo)
    composerCustomGeo = geo
    composerCustomAreaLabel = area
    composerCustomDistanceLabel = dist
    composerCustomLocationName = "Kartenpunkt · $area"
    cameraGeoCenter = geo
    cameraDistance = 1750.0
    cameraTrigger += 1
}

fun MapCalendarViewModel.selectComposerGeoLocation(location: ResolvedGeoLocation) {
    composerCustomGeo = location.coordinate
    composerCustomLocationName = location.title
    composerCustomAreaLabel = location.subtitle
    composerCustomDistanceLabel = location.distanceLabel
    cameraGeoCenter = location.coordinate
    cameraDistance = 1650.0
    cameraTrigger += 1
}

fun MapCalendarViewModel.openComposerAtFocusedGeoLocation() {
    val loc = focusedGeoLocation
    openComposer(selectedDayOffset)
    if (loc != null) {
        selectComposerGeoLocation(loc)
    }
}

internal fun nearestAreaName(geo: GeoCoordinate): String {
    val candidates = SeedEventsData.neighborhoods.filter { it.id != "all-kiez" }
    return candidates.minByOrNull { SmartStreetRouteService.straightDistance(geo, it.geo) }?.name ?: "Hamburg-Mitte"
}
