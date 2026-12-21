package com.wavey.core.services

import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.Person
import com.wavey.core.models.PersonalityAxis
import com.wavey.core.models.PersonalityVector
import com.wavey.core.protocols.ResonanceCalculating
import com.wavey.core.protocols.SearchImpulseAction
import com.wavey.core.protocols.SearchIntentParsing

class ResonanceCalculator : ResonanceCalculating {
    override fun resonancePercentage(person: Person, activeWaveTags: List<String>): Int {
        val shared = person.tags.count { it in activeWaveTags }
        val adjusted = person.baseResonance + (shared - 2) * 2
        return adjusted.coerceIn(82, 99)
    }

    override fun synthesizePortrait(vector: PersonalityVector, customNote: String): String {
        val ranked = PersonalityAxis.entries.sortedByDescending { vector[it] }
        val baseSummary = "${ranked[0].adjective} · ${ranked[1].noun}"
        val trimmed = customNote.trim()
        return if (trimmed.isEmpty()) baseSummary else "$baseSummary · $trimmed"
    }
}

class SearchIntentParser : SearchIntentParsing {
    override fun parse(rawText: String): SearchImpulseAction {
        val trimmed = rawText.trim()
        val q = trimmed.lowercase()
        if (q.isEmpty()) return SearchImpulseAction.ShowHint

        if (q.contains("min") || q.contains("spontan")) {
            return SearchImpulseAction.CreateSpontan(title = trimmed)
        }
        if (q.contains("vorteil") || q.contains("2-für-1")) {
            return SearchImpulseAction.OpenMapFilter(
                layer = MapLayerFilter.PERKS,
                eventId = "ev-3",
                placeId = "bar-rossi",
                dayOffset = 0,
            )
        }
        if (q.contains("tisch")) {
            return SearchImpulseAction.OpenMapFilter(
                layer = MapLayerFilter.TISCHE,
                eventId = "ev-2",
                placeId = "cafe-neustadt",
                dayOffset = 0,
            )
        }
        if (q.contains("bowling") || q.contains("samstag") || q.contains("sonntag")) {
            return SearchImpulseAction.OpenMapFilter(
                layer = MapLayerFilter.ALL,
                eventId = "ev-6",
                placeId = "kiez-bowling",
                dayOffset = 1,
            )
        }
        if (q.contains("deutsch") || q.contains("kaffee")) {
            return SearchImpulseAction.OpenMapFilter(
                layer = MapLayerFilter.ALL,
                eventId = "ev-2",
                placeId = "cafe-neustadt",
                dayOffset = 0,
            )
        }
        if (q.contains("profil") || q.contains("daten") || q.contains("luis")) {
            return SearchImpulseAction.OpenProfile
        }
        if (q.contains("zusage") || q.contains("video") || q.contains("treffen") || q.contains("ident")) {
            return SearchImpulseAction.OpenMeetings
        }
        if (q.contains("passt")) {
            return SearchImpulseAction.OpenMatches(query = null)
        }
        return SearchImpulseAction.OpenMatches(query = trimmed)
    }
}
