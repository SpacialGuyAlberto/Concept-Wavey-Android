package com.wavey.core.search

import com.wavey.core.map.MapLayerFilter

sealed interface SearchImpulseAction {
    data object ShowHint : SearchImpulseAction
    data class CreateSpontan(val title: String) : SearchImpulseAction
    data class OpenMapFilter(
        val layer: MapLayerFilter,
        val eventId: String?,
        val placeId: String?,
        val dayOffset: Int,
    ) : SearchImpulseAction
    data object OpenProfile : SearchImpulseAction
    data object OpenMeetings : SearchImpulseAction
    data class OpenMatches(val query: String?) : SearchImpulseAction
}

interface SearchIntentParsing {
    fun parse(rawText: String): SearchImpulseAction
}
