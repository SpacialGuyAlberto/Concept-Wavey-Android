package com.wavey.ui.map

import android.location.Location
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.RouteWaypoint
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** A single continuous street-following route candidate (shortest path or street variation). */
data class SmartRouteVariation(
    val id: String,
    val title: String,
    val isShortest: Boolean,
    val coordinates: List<GeoCoordinate>,
    val legDistancesMeters: List<Double>,
    val legTravelSeconds: List<Double>,
) {
    val totalDistanceMeters: Double get() = legDistancesMeters.sum()
    val totalTravelSeconds: Double get() = legTravelSeconds.sum()
}

/**
 * Calculates real street-following pedestrian walking routes (OSRM routed-foot) with
 * shortest-path selection, alternative street variations, and per-leg caching.
 */
object SmartStreetRouteService {
    private data class LegCacheKey(val lat1: Int, val lon1: Int, val lat2: Int, val lon2: Int) {
        constructor(a: GeoCoordinate, b: GeoCoordinate) : this(
            (a.latitude * 100_000).roundToInt(),
            (a.longitude * 100_000).roundToInt(),
            (b.latitude * 100_000).roundToInt(),
            (b.longitude * 100_000).roundToInt(),
        )
    }

    private data class LegCandidate(
        val coordinates: List<GeoCoordinate>,
        val distanceMeters: Double,
        val travelSeconds: Double,
    )

    private val legCache = mutableMapOf<LegCacheKey, List<LegCandidate>>()

    suspend fun calculateVariations(waypoints: List<RouteWaypoint>): List<SmartRouteVariation> {
        if (waypoints.size < 2) return emptyList()
        val allLegs = (1 until waypoints.size).map { idx ->
            fetchLegCandidates(waypoints[idx - 1].coordinate, waypoints[idx].coordinate)
        }
        val shortest = buildVariation("shortest", "Kürzester Weg", true, allLegs.map { it[0] })
        val results = mutableListOf(shortest)

        if (allLegs.any { it.size > 1 }) {
            val alt1 = buildVariation(
                "variation-b",
                "Variante B",
                false,
                allLegs.map { if (it.size > 1) it[1] else it[0] },
            )
            if (isDistinct(alt1, results)) results.add(alt1)
        }

        if (allLegs.any { it.size > 2 }) {
            val alt2 = buildVariation(
                "variation-c",
                "Variante C",
                false,
                allLegs.map { if (it.size > 2) it[2] else if (it.size > 1) it[1] else it[0] },
            )
            if (isDistinct(alt2, results)) results.add(alt2)
        }

        return results
    }

    private suspend fun fetchLegCandidates(start: GeoCoordinate, end: GeoCoordinate): List<LegCandidate> {
        val key = LegCacheKey(start, end)
        synchronized(legCache) { legCache[key] }?.takeIf { it.isNotEmpty() }?.let { return it }

        val candidates = requestWalkingRoutes(start, end).sortedBy { it.distanceMeters }.toMutableList()
        val directMeters = straightDistance(start, end)

        if (candidates.size == 1 && directMeters > 140.0) {
            val offsetMeters = (directMeters * 0.24).coerceIn(95.0, 220.0)
            for (via in perpendicularViaOffsets(start, end, offsetMeters)) {
                val detour = requestViaStreetRoute(start, via, end)
                if (detour != null && candidates.none { abs(it.distanceMeters - detour.distanceMeters) < 18.0 }) {
                    candidates.add(detour)
                }
                if (candidates.size >= 3) break
            }
        }

        if (candidates.isEmpty()) {
            val dist = maxOf(10.0, directMeters)
            candidates.add(LegCandidate(listOf(start, end), dist, dist / 1.25))
        }

        val immutable = candidates.toList()
        synchronized(legCache) { legCache[key] = immutable }
        return immutable
    }

    private suspend fun requestWalkingRoutes(start: GeoCoordinate, end: GeoCoordinate): List<LegCandidate> =
        withContext(Dispatchers.IO) {
            runCatching {
                val urlStr = String.format(
                    Locale.US,
                    "https://routing.openstreetmap.de/routed-foot/route/v1/foot/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson&alternatives=true",
                    start.longitude, start.latitude, end.longitude, end.latitude,
                )
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 7000
                    setRequestProperty("User-Agent", "WaveyAndroid/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching emptyList()
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val root = JSONObject(body)
                    val routes = root.optJSONArray("routes") ?: return@runCatching emptyList()
                    buildList {
                        for (i in 0 until routes.length()) {
                            val route = routes.getJSONObject(i)
                            val dist = route.optDouble("distance", 0.0)
                            val dur = route.optDouble("duration", dist / 1.25)
                            val coordsArr = route.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                            val pts = buildList {
                                for (j in 0 until coordsArr.length()) {
                                    val pair = coordsArr.getJSONArray(j)
                                    add(GeoCoordinate(latitude = pair.getDouble(1), longitude = pair.getDouble(0)))
                                }
                            }
                            if (pts.size >= 2) {
                                add(LegCandidate(pts, dist, dur))
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(emptyList())
        }

    private suspend fun requestViaStreetRoute(
        start: GeoCoordinate,
        via: GeoCoordinate,
        end: GeoCoordinate,
    ): LegCandidate? = coroutineScope {
        val legADeferred = async { requestWalkingRoutes(start, via).minByOrNull { it.distanceMeters } }
        val legBDeferred = async { requestWalkingRoutes(via, end).minByOrNull { it.distanceMeters } }
        val legA = legADeferred.await() ?: return@coroutineScope null
        val legB = legBDeferred.await() ?: return@coroutineScope null
        LegCandidate(
            coordinates = mergeContinuousCoordinates(listOf(legA.coordinates, legB.coordinates)),
            distanceMeters = legA.distanceMeters + legB.distanceMeters,
            travelSeconds = legA.travelSeconds + legB.travelSeconds,
        )
    }

    private fun buildVariation(
        id: String,
        title: String,
        isShortest: Boolean,
        legs: List<LegCandidate>,
    ): SmartRouteVariation = SmartRouteVariation(
        id = id,
        title = title,
        isShortest = isShortest,
        coordinates = mergeContinuousCoordinates(legs.map { it.coordinates }),
        legDistancesMeters = legs.map { it.distanceMeters },
        legTravelSeconds = legs.map { it.travelSeconds },
    )

    private fun mergeContinuousCoordinates(polylines: List<List<GeoCoordinate>>): List<GeoCoordinate> {
        val unified = mutableListOf<GeoCoordinate>()
        for (poly in polylines) {
            for (pt in poly) {
                val last = unified.lastOrNull()
                if (last != null &&
                    abs(last.latitude - pt.latitude) < 0.000004 &&
                    abs(last.longitude - pt.longitude) < 0.000004
                ) {
                    continue
                }
                unified.add(pt)
            }
        }
        return unified
    }

    private fun perpendicularViaOffsets(start: GeoCoordinate, end: GeoCoordinate, meters: Double): List<GeoCoordinate> {
        val midLat = (start.latitude + end.latitude) * 0.5
        val midLon = (start.longitude + end.longitude) * 0.5
        val cosLat = maxOf(0.2, cos(Math.toRadians(midLat)))
        val dx = (end.longitude - start.longitude) * cosLat
        val dy = end.latitude - start.latitude
        val len = hypot(dx, dy)
        if (len <= 0.00001) return emptyList()
        val nx = -dy / len
        val ny = dx / len
        val degOffset = meters / 111_320.0
        return listOf(
            GeoCoordinate(midLat + ny * degOffset, midLon + (nx * degOffset) / cosLat),
            GeoCoordinate(midLat - ny * degOffset, midLon - (nx * degOffset) / cosLat),
        )
    }

    internal fun straightDistance(a: GeoCoordinate, b: GeoCoordinate): Double {
        val out = FloatArray(1)
        Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, out)
        return out[0].toDouble()
    }

    private fun isDistinct(candidate: SmartRouteVariation, existing: List<SmartRouteVariation>): Boolean =
        existing.none { abs(it.totalDistanceMeters - candidate.totalDistanceMeters) < 22.0 }
}
