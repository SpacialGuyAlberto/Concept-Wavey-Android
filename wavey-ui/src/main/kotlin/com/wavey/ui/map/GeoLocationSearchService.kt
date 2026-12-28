package com.wavey.ui.map

import android.location.Location
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.map.GeoCoordinate
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** A ranked geographical autocomplete suggestion from Photon/OSM + fuzzy text similarity. */
data class GeoLocationSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val similarityScore: Double,
    val coordinate: GeoCoordinate,
)

/** A geocoded real-world geographical location ready to focus on the map or attach to an event/route. */
data class ResolvedGeoLocation(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val coordinate: GeoCoordinate,
    val distanceLabel: String,
)

/**
 * Streams real-time geographical location suggestions biased around Hamburg/center and ranks
 * both geographical results and local venues by diacritic-insensitive text similarity.
 */
@Stable
class GeoLocationSearchService(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    var suggestions by mutableStateOf<List<GeoLocationSuggestion>>(emptyList())
        private set
    var isSearching by mutableStateOf(false)
        private set

    private var searchJob: Job? = null

    fun updateQuery(rawQuery: String, around: GeoCoordinate = GeoCoordinate.hamburgCenter) {
        val trimmed = rawQuery.trim()
        searchJob?.cancel()
        if (trimmed.isEmpty()) {
            suggestions = emptyList()
            isSearching = false
            return
        }
        isSearching = true
        searchJob = scope.launch {
            delay(180)
            val fetched = fetchPhotonSuggestions(trimmed, around)
            suggestions = fetched
            isSearching = false
        }
    }

    fun clear() {
        searchJob?.cancel()
        suggestions = emptyList()
        isSearching = false
    }

    fun resolve(suggestion: GeoLocationSuggestion): ResolvedGeoLocation = ResolvedGeoLocation(
        title = suggestion.title,
        subtitle = suggestion.subtitle.ifBlank { "Geografischer Ort" },
        coordinate = suggestion.coordinate,
        distanceLabel = distanceFromUserLabel(suggestion.coordinate),
    )

    suspend fun searchDirectQuery(rawQuery: String, around: GeoCoordinate): ResolvedGeoLocation? {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) return null
        suggestions.firstOrNull()?.takeIf { it.similarityScore >= 0.72 }?.let { return resolve(it) }
        val fetched = fetchPhotonSuggestions(clean, around)
        return fetched.firstOrNull()?.let { resolve(it) }
    }

    private suspend fun fetchPhotonSuggestions(query: String, center: GeoCoordinate): List<GeoLocationSuggestion> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val urlStr = String.format(
                    Locale.US,
                    "https://photon.komoot.io/api/?q=%s&lat=%.5f&lon=%.5f&lang=de&limit=12",
                    encoded, center.latitude, center.longitude,
                )
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 6000
                    setRequestProperty("User-Agent", "WaveyAndroid/1.0")
                }
                try {
                    if (conn.responseCode !in 200..299) return@runCatching emptyList()
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val features = JSONObject(body).optJSONArray("features") ?: return@runCatching emptyList()
                    val items = mutableListOf<GeoLocationSuggestion>()
                    for (i in 0 until features.length()) {
                        val feat = features.getJSONObject(i)
                        val props = feat.optJSONObject("properties") ?: continue
                        val coords = feat.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                        val geo = GeoCoordinate(latitude = coords.getDouble(1), longitude = coords.getDouble(0))
                        val street = props.optString("street").takeIf { it.isNotBlank() }
                        val house = props.optString("housenumber").takeIf { it.isNotBlank() }
                        val streetFull = listOfNotNull(street, house).joinToString(" ").takeIf { it.isNotBlank() }
                        val title = props.optString("name").takeIf { it.isNotBlank() }
                            ?: streetFull
                            ?: props.optString("district").takeIf { it.isNotBlank() }
                            ?: continue
                        val subParts = listOfNotNull(
                            streetFull?.takeIf { it != title },
                            props.optString("district").takeIf { it.isNotBlank() && it != title },
                            props.optString("city").takeIf { it.isNotBlank() && it != title },
                        ).distinct()
                        val subtitle = subParts.joinToString(" · ")
                        val combined = if (subtitle.isEmpty()) title else "$title $subtitle"
                        val titleSim = similarityScore(query, title)
                        val fullSim = similarityScore(query, combined)
                        val rankBoost = maxOf(0.0, 0.08 - i * 0.006)
                        val score = minOf(1.0, maxOf(titleSim, fullSim * 0.92) + rankBoost)
                        items.add(
                            GeoLocationSuggestion(
                                id = "$title|$subtitle|$i",
                                title = title,
                                subtitle = subtitle,
                                similarityScore = score,
                                coordinate = geo,
                            ),
                        )
                    }
                    items.sortedByDescending { it.similarityScore }.take(6)
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(emptyList())
        }

    companion object {
        fun similarityScore(rawQuery: String, rawCandidate: String): Double {
            val q = normalize(rawQuery)
            val c = normalize(rawCandidate)
            if (q.isEmpty() || c.isEmpty()) return 0.0
            if (c == q) return 1.0
            if (c.startsWith(q)) return 0.96

            val words = c.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
            if (words.any { it.startsWith(q) }) return 0.90
            if (c.contains(q)) return 0.80

            val qBigrams = bigrams(q)
            val cBigrams = bigrams(c)
            if (qBigrams.isEmpty() || cBigrams.isEmpty()) return 0.0
            val dice = diceScore(qBigrams, cBigrams)
            val wordBest = words.maxOfOrNull { diceScore(qBigrams, bigrams(it)) } ?: 0.0
            return maxOf(dice, wordBest)
        }

        private fun diceScore(a: List<String>, b: List<String>): Double {
            if (a.isEmpty() || b.isEmpty()) return 0.0
            val pool = b.toMutableList()
            var overlap = 0
            for (bg in a) {
                val idx = pool.indexOf(bg)
                if (idx >= 0) {
                    overlap += 1
                    pool.removeAt(idx)
                }
            }
            return (2.0 * overlap) / (a.size + b.size)
        }

        private fun normalize(text: String): String {
            val replaced = text.replace("ß", "ss").replace("ẞ", "ss")
            val nfd = Normalizer.normalize(replaced, Normalizer.Form.NFD)
            return nfd.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .lowercase(Locale.GERMAN)
                .trim()
        }

        private fun bigrams(text: String): List<String> {
            if (text.length < 2) return if (text.isEmpty()) emptyList() else listOf(text)
            return (0 until text.length - 1).map { text.substring(it, it + 2) }
        }

        fun distanceFromUserLabel(geo: GeoCoordinate): String {
            val out = FloatArray(1)
            Location.distanceBetween(53.5536, 9.9852, geo.latitude, geo.longitude, out)
            val meters = out[0].roundToInt()
            return if (meters < 1000) {
                "${maxOf(20, meters)} m"
            } else {
                String.format(Locale.GERMANY, "%.1f km", meters / 1000.0)
            }
        }
    }
}
