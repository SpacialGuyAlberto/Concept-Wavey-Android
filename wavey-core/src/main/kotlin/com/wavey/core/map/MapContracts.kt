package com.wavey.core.map

interface PlaceRepository {
    suspend fun fetchPlaces(): List<MapPlace>
    suspend fun createPlace(place: MapPlace): MapPlace
}

interface EventRepository {
    suspend fun fetchEvents(): List<CalendarEvent>
    suspend fun createEvent(event: CalendarEvent): CalendarEvent
}
