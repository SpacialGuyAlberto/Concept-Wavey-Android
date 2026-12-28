package com.wavey.ui.map

import com.wavey.core.discovery.Person
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.KiezNeighborhood
import com.wavey.core.map.MapPlace

fun MapCalendarViewModel.selectDay(offset: Int) {
    selectedDayOffset = offset
    syncCalendarWeekToSelectedDay()
    eventsOn(offset).firstOrNull()?.let { first ->
        selectedEventId = first.id
        cameraGeoCenter = placeById(first.placeId).geo
        cameraDistance = 2400.0
        cameraTrigger += 1
    }
}

fun MapCalendarViewModel.selectNeighborhood(kiez: KiezNeighborhood) {
    activeNeighborhoodId = kiez.id
    activePlaceFilterId = null
    focusedGeoLocation = null
    focusedMapPersonId = null
    searchOpen = false
    cameraGeoCenter = kiez.geo
    cameraDistance = kiez.cameraDistance
    cameraTrigger += 1
}

fun MapCalendarViewModel.clearPlaceSearch() {
    placeQuery = ""
    activePlaceFilterId = null
    focusedGeoLocation = null
    geoSearchService.clear()
    activeNeighborhoodId = "all-kiez"
    focusedMapPersonId = null
    searchOpen = false
    cameraGeoCenter = GeoCoordinate(latitude = 53.5568, longitude = 9.9850)
    cameraDistance = 5600.0
    cameraTrigger += 1
}

fun MapCalendarViewModel.focusOnPlace(place: MapPlace, event: CalendarEvent? = null) {
    focusedMapPersonId = null
    focusedGeoLocation = null
    activePlaceFilterId = place.id
    placeQuery = place.name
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

fun MapCalendarViewModel.focusOnResolvedGeoLocation(location: ResolvedGeoLocation) {
    focusedMapPersonId = null
    activePlaceFilterId = null
    focusedGeoLocation = location
    placeQuery = location.title
    searchOpen = false
    cameraGeoCenter = location.coordinate
    cameraDistance = 1350.0
    cameraTrigger += 1
    detailEvent = null
    calendarExpandedTop = false
}

fun MapCalendarViewModel.focusOnPerson(person: Person) {
    focusedMapPersonId = person.id
    focusedGeoLocation = null
    cameraGeoCenter = person.geo
    cameraDistance = 1650.0
    cameraTrigger += 1
    calendarExpandedTop = false
}
