package com.wavey.core.discovery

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
