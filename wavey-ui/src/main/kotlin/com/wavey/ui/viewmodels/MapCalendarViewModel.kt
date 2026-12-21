package com.wavey.ui.viewmodels

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.models.AnalogEmojiID
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.GeoCoordinate
import com.wavey.core.models.KiezNeighborhood
import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.MapPlace
import com.wavey.core.models.MapPoint
import com.wavey.core.models.Person
import com.wavey.core.models.PredeterminedTheme
import com.wavey.core.protocols.EventRepository
import com.wavey.core.protocols.PlaceRepository
import com.wavey.core.repositories.SeedEventsData
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

@Stable
class MapCalendarViewModel(
    private val placeRepository: PlaceRepository,
    private val eventRepository: EventRepository,
    val referenceDate: LocalDate = LocalDate.now(),
) {
    companion object {
        const val TOTAL_CALENDAR_DAYS = 28
        private val deLocale: Locale = Locale.GERMANY
    }

    var places by mutableStateOf(SeedEventsData.places)
    var events by mutableStateOf(SeedEventsData.events)
    var savedEventIds by mutableStateOf(setOf("ev-2", "ev-4"))
    var eventReactions by mutableStateOf(
        mapOf(
            "ev-2" to AnalogEmojiID.KLAR,
            "ev-4" to AnalogEmojiID.APPLAUS,
            "ev-8" to AnalogEmojiID.IMPULS,
        ),
    )

    // 3D Map Camera & Filter State
    var is3DTilted by mutableStateOf(true)
    var cameraFocus by mutableStateOf(MapPoint(50.0, 52.0))
    var cameraGeoCenter by mutableStateOf(GeoCoordinate(53.5568, 9.9850))
    var cameraDistance by mutableDoubleStateOf(5600.0)
    var cameraTrigger by mutableIntStateOf(0)

    var searchOpen by mutableStateOf(false)
    var placeQuery by mutableStateOf("")
    var activePlaceFilterId by mutableStateOf<String?>(null)
    var activeNeighborhoodId by mutableStateOf("all-kiez")
    var activeLayer by mutableStateOf(MapLayerFilter.ALL)
    var filterPopoverOpen by mutableStateOf(false)
    var showGhostPins by mutableStateOf(true)
    var showNearbyPeople by mutableStateOf(true)
    var focusedMapPersonId by mutableStateOf<String?>(null)

    // 28-Day Calendar Dock & Smart Calendar State
    var selectedDayOffset by mutableIntStateOf(0)
    var calendarExpandedTop by mutableStateOf(false)
    var expandedAgendaTab by mutableStateOf("day")
    var selectedEventId by mutableStateOf<String?>("ev-1")
    var detailEvent by mutableStateOf<CalendarEvent?>(null)
    var calendarCategory by mutableStateOf("Alle")
    var calendarWeekStart by mutableIntStateOf(0)

    // Event Composer State
    var composerOpen by mutableStateOf(false)
    var composerDayOffset by mutableIntStateOf(0)
    var composerThemeId by mutableStateOf(SeedEventsData.themes[0].id)
    var composerTime by mutableStateOf("19:00")
    var composerPlaceId by mutableStateOf("cafe-neustadt")
    var composerInvitedFriendIds by mutableStateOf<Set<String>>(emptySet())
    var composerIsPublic by mutableStateOf(true)
    var composerImages by mutableStateOf(SeedEventsData.themes[0].defaultImages)
    var composerCustomPhotosTouched by mutableStateOf(false)
    var composerPhotoPickerOpen by mutableStateOf(false)
    var isPickingLocationOnMap by mutableStateOf(false)

    suspend fun load() {
        runCatching {
            coroutineScope {
                val p = async { placeRepository.fetchPlaces() }
                val e = async { eventRepository.fetchEvents() }
                val loadedPlaces = p.await()
                val loadedEvents = e.await()
                if (loadedPlaces.isNotEmpty()) places = loadedPlaces
                if (loadedEvents.isNotEmpty()) events = loadedEvents
            }
        }.onFailure {
            places = SeedEventsData.places
            events = SeedEventsData.events
        }
    }

    fun placeById(id: String): MapPlace =
        places.firstOrNull { it.id == id } ?: places.firstOrNull() ?: SeedEventsData.places[0]

    val activePlaceObject: MapPlace?
        get() = activePlaceFilterId?.let { id -> places.firstOrNull { it.id == id } }

    fun upcomingEventCount(placeId: String): Int = events.count { it.placeId == placeId }

    fun eventCount(layer: MapLayerFilter): Int =
        if (layer == MapLayerFilter.ALL) events.size else events.count { it.layer == layer }

    fun dateAt(offset: Int): LocalDate = referenceDate.plusDays(offset.toLong())

    fun formattedDayHeader(offset: Int): String {
        val d = dateAt(offset)
        val fmt = DateTimeFormatter.ofPattern("EE, d. MMM", deLocale)
        val clean = d.format(fmt).replace("..", ".")
        val prefix = when (offset) {
            0 -> "Heute · "
            1 -> "Morgen · "
            else -> ""
        }
        return "$prefix$clean"
    }

    fun compactDateLabel(offset: Int): String {
        val fmt = DateTimeFormatter.ofPattern("EE, d. MMM", deLocale)
        return dateAt(offset).format(fmt).replace("..", ".")
    }

    fun shortWeekdayLabel(offset: Int): String {
        if (offset == 0) return "HEU"
        val fmt = DateTimeFormatter.ofPattern("EE", deLocale)
        return dateAt(offset).format(fmt).replace(".", "").uppercase(deLocale)
    }

    fun shortMonthYearLabel(offset: Int): String {
        val fmt = DateTimeFormatter.ofPattern("MMM yyyy", deLocale)
        return dateAt(offset).format(fmt).replace("..", ".").uppercase(deLocale)
    }

    fun fullMonthYearLabel(offset: Int): String {
        val fmt = DateTimeFormatter.ofPattern("MMMM yyyy", deLocale)
        return dateAt(offset).format(fmt).uppercase(deLocale)
    }

    fun ghostDateBadge(offset: Int): String {
        val fmt = DateTimeFormatter.ofPattern("EE, d.", deLocale)
        return dateAt(offset).format(fmt).replace("..", ".")
    }

    val filteredAllDaysEvents: List<CalendarEvent>
        get() = events
            .filter { ev ->
                val pl = placeById(ev.placeId)
                val layerOk = activeLayer == MapLayerFilter.ALL || ev.layer == activeLayer
                val placeOk = activePlaceFilterId == null || ev.placeId == activePlaceFilterId
                val kiezOk = activeNeighborhoodId == "all-kiez" || pl.area == activeNeighborhoodId
                layerOk && placeOk && kiezOk
            }
            .sortedWith(compareBy<CalendarEvent> { it.dayOffset }.thenBy { it.time })

    val eventsOnSelectedDay: List<CalendarEvent>
        get() = filteredAllDaysEvents.filter { it.dayOffset == selectedDayOffset }

    val ghostDayEvents: List<CalendarEvent>
        get() {
            if (!showGhostPins) return emptyList()
            val seenPlaces = eventsOnSelectedDay.map { it.placeId }.toMutableSet()
            val result = mutableListOf<CalendarEvent>()
            val candidates = filteredAllDaysEvents.filter { it.dayOffset > selectedDayOffset } +
                filteredAllDaysEvents.filter { it.dayOffset < selectedDayOffset }
            for (ev in candidates) {
                if (seenPlaces.add(ev.placeId)) {
                    result.add(ev)
                }
            }
            return result
        }

    fun eventsOn(offset: Int): List<CalendarEvent> =
        filteredAllDaysEvents.filter { it.dayOffset == offset }

    val nextAvailableDayWithEvents: Int
        get() = filteredAllDaysEvents.firstOrNull { it.dayOffset > selectedDayOffset }?.dayOffset
            ?: filteredAllDaysEvents.firstOrNull()?.dayOffset
            ?: 0

    fun syncCalendarWeekToSelectedDay() {
        calendarWeekStart = maxOf(0, (selectedDayOffset / 7) * 7)
    }

    fun shiftCalendarWeek(delta: Int) {
        val next = (calendarWeekStart + delta).coerceIn(0, 21)
        calendarWeekStart = next
        selectedDayOffset = next
    }

    val smartCalendarEvents: List<CalendarEvent>
        get() {
            val alignedWeekStart = maxOf(0, (selectedDayOffset / 7) * 7)
            val weekEnd = alignedWeekStart + 7
            return events
                .filter { ev ->
                    val inRange = ev.dayOffset in selectedDayOffset until weekEnd
                    val catOk = calendarCategory == "Alle" || ev.category == calendarCategory
                    inRange && catOk
                }
                .sortedWith(compareBy<CalendarEvent> { it.dayOffset }.thenBy { it.time })
        }

    val matchingPlaces: List<MapPlace>
        get() {
            val q = placeQuery.trim().lowercase()
            if (q.isEmpty()) return places
            return places.filter {
                it.name.lowercase().contains(q) ||
                    it.area.lowercase().contains(q) ||
                    it.typeLabel.lowercase().contains(q)
            }
        }

    fun selectDay(offset: Int) {
        selectedDayOffset = offset
        syncCalendarWeekToSelectedDay()
        eventsOn(offset).firstOrNull()?.let { first ->
            selectedEventId = first.id
            val target = placeById(first.placeId)
            cameraFocus = target.coords
            cameraGeoCenter = target.geo
            cameraDistance = 2400.0
            cameraTrigger += 1
        }
    }

    fun selectNeighborhood(kiez: KiezNeighborhood) {
        activeNeighborhoodId = kiez.id
        activePlaceFilterId = null
        focusedMapPersonId = null
        searchOpen = false
        cameraFocus = kiez.coords
        cameraGeoCenter = kiez.geo
        cameraDistance = kiez.cameraDistance
        cameraTrigger += 1
    }

    fun clearPlaceSearch() {
        placeQuery = ""
        activePlaceFilterId = null
        activeNeighborhoodId = "all-kiez"
        focusedMapPersonId = null
        searchOpen = false
        cameraFocus = MapPoint(50.0, 52.0)
        cameraGeoCenter = GeoCoordinate(53.5568, 9.9850)
        cameraDistance = 5600.0
        cameraTrigger += 1
    }

    fun focusOnPlace(place: MapPlace, event: CalendarEvent? = null) {
        focusedMapPersonId = null
        activePlaceFilterId = place.id
        placeQuery = place.name
        cameraFocus = place.coords
        cameraGeoCenter = place.geo
        cameraDistance = 1550.0
        cameraTrigger += 1
        if (event != null) {
            selectedDayOffset = event.dayOffset
            syncCalendarWeekToSelectedDay()
            selectedEventId = event.id
        }
        detailEvent = null
        calendarExpandedTop = false
    }

    fun focusOnPerson(person: Person) {
        focusedMapPersonId = person.id
        cameraFocus = person.mapCoords
        cameraGeoCenter = SeedEventsData.geoCoordinate(person.mapCoords)
        cameraDistance = 1650.0
        cameraTrigger += 1
        calendarExpandedTop = false
    }

    fun toggleSaved(event: CalendarEvent): Boolean {
        return if (event.id in savedEventIds) {
            savedEventIds = savedEventIds - event.id
            false
        } else {
            savedEventIds = savedEventIds + event.id
            true
        }
    }

    fun setEventReaction(eventId: String, emoji: AnalogEmojiID) {
        eventReactions = eventReactions + (eventId to emoji)
    }

    val activeComposerTheme: PredeterminedTheme
        get() = SeedEventsData.themes.firstOrNull { it.id == composerThemeId } ?: SeedEventsData.themes[0]

    val activeComposerPlace: MapPlace
        get() = placeById(composerPlaceId)

    fun openComposer(dayOffset: Int) {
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

    fun selectComposerTheme(theme: PredeterminedTheme) {
        composerThemeId = theme.id
        if (!composerCustomPhotosTouched) {
            composerImages = theme.defaultImages
        }
    }

    fun toggleComposerLibraryImage(url: String) {
        composerCustomPhotosTouched = true
        composerImages = if (url in composerImages) {
            if (composerImages.size > 1) composerImages - url else composerImages
        } else {
            composerImages + url
        }
    }

    fun removeComposerImage(index: Int) {
        if (composerImages.size <= 1 || index !in composerImages.indices) return
        composerCustomPhotosTouched = true
        composerImages = composerImages.toMutableList().also { it.removeAt(index) }
    }

    fun addPickedPhotoUri(uriString: String) {
        composerCustomPhotosTouched = true
        composerImages = listOf(uriString) + composerImages
    }

    fun selectComposerPlace(place: MapPlace) {
        composerPlaceId = place.id
        cameraFocus = place.coords
        cameraGeoCenter = place.geo
        cameraDistance = 1950.0
        cameraTrigger += 1
    }

    fun toggleInvitedFriend(friendId: String) {
        composerInvitedFriendIds = if (friendId in composerInvitedFriendIds) {
            composerInvitedFriendIds - friendId
        } else {
            composerInvitedFriendIds + friendId
        }
    }

    suspend fun submitComposerEvent(): CalendarEvent {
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

    suspend fun createSpontanEvent(title: String, areaName: String, durationMin: Int): CalendarEvent {
        val targetPlace = places.firstOrNull { it.area == areaName } ?: places.firstOrNull() ?: SeedEventsData.places[0]
        val newEvent = CalendarEvent(
            id = "ev-spontan-${UUID.randomUUID().toString().take(8)}",
            dayOffset = 0,
            time = "${durationMin}m",
            title = title,
            placeId = targetPlace.id,
            category = "Coffee",
            layer = MapLayerFilter.SPONTAN,
            stampKind = com.wavey.core.models.FlatStampKind.SPONTAN,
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
}
