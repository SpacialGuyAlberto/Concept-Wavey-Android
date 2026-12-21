package com.wavey.core.protocols

import com.wavey.core.models.AcceptedMeeting
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.IdentityVerification
import com.wavey.core.models.KiezMedal
import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.MapPlace
import com.wavey.core.models.Person
import com.wavey.core.models.PersonalityVector
import com.wavey.core.models.UserProfile

// Interface Segregation (ISP) & Dependency Inversion (DIP)
// Each repository handles a single aggregate so ViewModels depend only on
// the minimal contract they need. Both local PostgreSQL (via PostgREST)
// and future Supabase adapters conform to these exact interfaces.

interface PersonRepository {
    suspend fun fetchPeople(): List<Person>
    suspend fun fetchIdentityVerifications(): Map<String, IdentityVerification>
    suspend fun incrementVideoVerification(profileIds: List<String>): Map<String, IdentityVerification>
    suspend fun fetchPersonalityVectors(): Map<String, PersonalityVector>
    suspend fun savePersonalityVector(vector: PersonalityVector, profileId: String)
}

interface PlaceRepository {
    suspend fun fetchPlaces(): List<MapPlace>
    suspend fun createPlace(place: MapPlace): MapPlace
}

interface EventRepository {
    suspend fun fetchEvents(): List<CalendarEvent>
    suspend fun createEvent(event: CalendarEvent): CalendarEvent
}

interface MeetingRepository {
    suspend fun fetchAcceptedMeetings(): List<AcceptedMeeting>
    suspend fun createMeeting(meeting: AcceptedMeeting): AcceptedMeeting
    suspend fun markMeetingVideoVerified(meetingId: String): AcceptedMeeting?
}

interface ProfileRepository {
    suspend fun fetchCurrentUserProfile(): UserProfile
    suspend fun fetchCurrentUserVector(): PersonalityVector
    suspend fun updateCurrentUserVector(vector: PersonalityVector)
    suspend fun fetchKiezMedals(): List<KiezMedal>
}

// Domain Service Protocols

interface ResonanceCalculating {
    fun resonancePercentage(person: Person, activeWaveTags: List<String>): Int
    fun synthesizePortrait(vector: PersonalityVector, customNote: String = ""): String
}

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
