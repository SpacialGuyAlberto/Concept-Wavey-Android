package com.wavey.core.search

import com.wavey.core.map.MapLayerFilter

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
