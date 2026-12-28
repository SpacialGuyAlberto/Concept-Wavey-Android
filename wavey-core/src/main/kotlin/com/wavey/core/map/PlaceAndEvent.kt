package com.wavey.core.map

import com.wavey.core.shared.FlatStampKind
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class GeoCoordinate(
    val latitude: Double,
    val longitude: Double,
) {
    companion object {
        val hamburgCenter = GeoCoordinate(latitude = 53.5558, longitude = 9.9842)

        /** Converts legacy 0..100 grid coordinates from older Postgres rows into real Hamburg lat/lon. */
        fun fromLegacyMap(x: Double, y: Double): GeoCoordinate {
            val lon = 9.9500 + (x / 100.0) * 0.0720
            val lat = 53.5690 - (y / 100.0) * 0.0290
            return GeoCoordinate(latitude = lat, longitude = lon)
        }
    }
}

/** Ordered waypoint with scheduled arrival time & optional activity/pause note for outdoor/hiking routes. */
@Serializable
data class RouteWaypoint(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val timeLabel: String,
    val coordinate: GeoCoordinate,
    val activityNote: String = "",
    val isSpecialSubEvent: Boolean = false,
)

/** Optional timed sub-event / activity item attached to normal (non-map-route) events. */
@Serializable
data class EventScheduleItem(
    val id: String = UUID.randomUUID().toString(),
    val timeLabel: String,
    val title: String,
    val isSpecialSubEvent: Boolean = false,
)

@Serializable
data class MapPlace(
    val id: String,
    val name: String,
    val area: String,
    val typeLabel: String,
    val distanceLabel: String,
    val geo: GeoCoordinate = GeoCoordinate.hamburgCenter,
    val stampKind: FlatStampKind,
)

data class KiezNeighborhood(
    val id: String,
    val name: String,
    val geo: GeoCoordinate,
    val cameraDistance: Double = 2400.0,
)

@Serializable
enum class MapLayerFilter(
    val id: String,
    val label: String,
    val shortLabel: String,
    val hexColor: String,
) {
    ALL("all", "Alle Ebenen", "Alle", "#3E92A3"),
    EVENTS("events", "Kiez-Events", "Events", "#3B73B5"),
    TISCHE("tische", "Offene 4er-Tische", "4er-Tische", "#5B8E4E"),
    SPONTAN("spontan", "Spontan jetzt", "Spontan", "#B3644B"),
    PERKS("perks", "2-für-1 Vorteile", "Vorteile", "#C99853");

    companion object {
        fun fromRaw(raw: String): MapLayerFilter =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: EVENTS
    }
}

data class CuratedPhotoItem(
    val id: String,
    val label: String,
    val url: String,
)

data class PredeterminedTheme(
    val id: String,
    val label: String,
    val shortLabel: String,
    val category: String,
    val stampKind: FlatStampKind,
    val colorHex: String,
    val layer: MapLayerFilter,
    val defaultImages: List<String>,
) {
    val supportsOutdoorRoute: Boolean
        get() = stampKind == FlatStampKind.OUTDOORS ||
            stampKind == FlatStampKind.HIKING ||
            stampKind == FlatStampKind.RUNNING ||
            id == "foto-walk"
}

@Serializable
data class CalendarEvent(
    val id: String,
    val dayOffset: Int,
    val time: String,
    val title: String,
    val placeId: String,
    val category: String,
    val layer: MapLayerFilter,
    val stampKind: FlatStampKind,
    val colorHex: String,
    val seatsLabel: String,
    val attendees: List<String>,
    val invitedFriendIds: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val description: String,
    val isPublic: Boolean = true,
    val createdByUser: Boolean = false,
    val routeWaypoints: List<RouteWaypoint> = emptyList(),
    val routeGeometry: List<GeoCoordinate> = emptyList(),
    val routeDistanceMeters: Double? = null,
    val scheduleItems: List<EventScheduleItem> = emptyList(),
) {
    val supportsOutdoorRoute: Boolean
        get() = category == "Outdoors" ||
            stampKind == FlatStampKind.OUTDOORS ||
            stampKind == FlatStampKind.HIKING ||
            stampKind == FlatStampKind.RUNNING ||
            routeWaypoints.isNotEmpty()
}
