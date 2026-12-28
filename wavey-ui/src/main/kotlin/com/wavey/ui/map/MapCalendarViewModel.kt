package com.wavey.ui.map

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.data.SeedEventsData
import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.EventRepository
import com.wavey.core.map.EventScheduleItem
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.KiezNeighborhood
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PlaceRepository
import com.wavey.core.map.RouteWaypoint
import com.wavey.core.shared.AnalogEmojiID
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

@Stable
class MapCalendarViewModel(
    internal val placeRepository: PlaceRepository,
    internal val eventRepository: EventRepository,
    val referenceDate: LocalDate = LocalDate.now(),
    internal val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    companion object {
        const val TOTAL_CALENDAR_DAYS = 28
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

    // Real Android Google Maps 3D Camera & Filter State
    var is3DTilted by mutableStateOf(true)
    var cameraGeoCenter by mutableStateOf(GeoCoordinate(latitude = 53.5568, longitude = 9.9850))
    var cameraDistance by mutableDoubleStateOf(5600.0)
    var cameraTrigger by mutableIntStateOf(0)

    var searchOpen by mutableStateOf(false)
    var placeQuery by mutableStateOf("")
    var activePlaceFilterId by mutableStateOf<String?>(null)
    var focusedGeoLocation by mutableStateOf<ResolvedGeoLocation?>(null)
    val geoSearchService = GeoLocationSearchService(scope)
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

    // Progressive Event Composer + Smart Street Route State
    var composerOpen by mutableStateOf(false)
    var composerDayOffset by mutableIntStateOf(0)
    var composerThemeId by mutableStateOf(SeedEventsData.themes.first().id)
    var composerSelectedThemeIds by mutableStateOf<List<String>>(emptyList())
    var composerDescription by mutableStateOf("")
    var composerTime by mutableStateOf("19:00")
    var composerPlaceId by mutableStateOf("cafe-neustadt")
    var composerCustomGeo by mutableStateOf<GeoCoordinate?>(null)
    var composerCustomLocationName by mutableStateOf<String?>(null)
    var composerCustomDistanceLabel by mutableStateOf<String?>(null)
    var composerCustomAreaLabel by mutableStateOf<String?>(null)
    var composerInvitedFriendIds by mutableStateOf<Set<String>>(emptySet())
    var composerIsPublic by mutableStateOf(true)
    var composerImages by mutableStateOf(SeedEventsData.themes.first().defaultImages)
    var composerCustomPhotosTouched by mutableStateOf(false)
    var composerPhotoPickerOpen by mutableStateOf(false)
    var isPickingLocationOnMap by mutableStateOf(false)
    var isPickingRouteOnMap by mutableStateOf(false)
    var composerRouteWaypoints by mutableStateOf<List<RouteWaypoint>>(emptyList())
    var composerRouteVariations by mutableStateOf<List<SmartRouteVariation>>(emptyList())
    var selectedRouteVariationId by mutableStateOf("shortest")
    var isCalculatingSmartRoute by mutableStateOf(false)
    internal var routeCalculationGeneration by mutableIntStateOf(0)
    var composerScheduleItems by mutableStateOf<List<EventScheduleItem>>(emptyList())
    var editingRouteEventId by mutableStateOf<String?>(null)

    private val germanLocale = Locale.GERMANY
    private val fmtDayHeader = DateTimeFormatter.ofPattern("EE, d. MMM", germanLocale)
    private val fmtWeekday = DateTimeFormatter.ofPattern("EE", germanLocale)
    private val fmtShortMonthYear = DateTimeFormatter.ofPattern("MMM yyyy", germanLocale)
    private val fmtFullMonthYear = DateTimeFormatter.ofPattern("MMMM yyyy", germanLocale)
    private val fmtGhostDate = DateTimeFormatter.ofPattern("EE, d.", germanLocale)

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
        places.firstOrNull { it.id == id } ?: places.firstOrNull() ?: SeedEventsData.places.first()

    val activePlaceObject: MapPlace?
        get() = activePlaceFilterId?.let { id -> places.firstOrNull { it.id == id } }

    fun upcomingEventCount(placeId: String): Int = events.count { it.placeId == placeId }

    fun eventCount(layer: MapLayerFilter): Int =
        if (layer == MapLayerFilter.ALL) events.size else events.count { it.layer == layer }

    fun dateAt(offset: Int): LocalDate = referenceDate.plusDays(offset.toLong())

    fun formattedDayHeader(offset: Int): String {
        val clean = dateAt(offset).format(fmtDayHeader).replace("..", ".")
        val prefix = when (offset) {
            0 -> "Heute · "
            1 -> "Morgen · "
            else -> ""
        }
        return "$prefix$clean"
    }

    fun compactDateLabel(offset: Int): String = dateAt(offset).format(fmtDayHeader).replace("..", ".")

    fun shortWeekdayLabel(offset: Int): String =
        if (offset == 0) "HEU" else dateAt(offset).format(fmtWeekday).replace(".", "").uppercase(germanLocale)

    fun shortMonthYearLabel(offset: Int): String =
        dateAt(offset).format(fmtShortMonthYear).replace("..", ".").uppercase(germanLocale)

    fun fullMonthYearLabel(offset: Int): String =
        dateAt(offset).format(fmtFullMonthYear).uppercase(germanLocale)

    fun ghostDateBadge(offset: Int): String = dateAt(offset).format(fmtGhostDate).replace("..", ".")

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
                if (ev.placeId !in seenPlaces) {
                    seenPlaces.add(ev.placeId)
                    result.add(ev)
                }
            }
            return result
        }

    fun eventsOn(offset: Int): List<CalendarEvent> = filteredAllDaysEvents.filter { it.dayOffset == offset }

    val nextAvailableDayWithEvents: Int
        get() = filteredAllDaysEvents.firstOrNull { it.dayOffset > selectedDayOffset }?.dayOffset
            ?: filteredAllDaysEvents.firstOrNull()?.dayOffset ?: 0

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
            val q = placeQuery.trim()
            if (q.isEmpty()) return places
            return places
                .map { place ->
                    val s1 = GeoLocationSearchService.similarityScore(q, place.name)
                    val s2 = GeoLocationSearchService.similarityScore(q, place.area) * 0.92
                    val s3 = GeoLocationSearchService.similarityScore(q, place.typeLabel) * 0.88
                    place to maxOf(s1, maxOf(s2, s3))
                }
                .filter { it.second >= 0.36 }
                .sortedByDescending { it.second }
                .map { it.first }
        }
}
