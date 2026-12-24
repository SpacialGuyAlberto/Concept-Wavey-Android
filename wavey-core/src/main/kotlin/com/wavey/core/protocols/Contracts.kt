package com.wavey.core.protocols

import com.wavey.core.models.AcceptedMeeting
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.IdentityVerification
import com.wavey.core.models.ImageModerationResult
import com.wavey.core.models.KiezMedal
import com.wavey.core.models.MapConciergeResult
import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.MapPlace
import com.wavey.core.models.OralAffinityResult
import com.wavey.core.models.OralAffinityTurn
import com.wavey.core.models.Person
import com.wavey.core.models.PersonalityVector
import com.wavey.core.models.SocialAssistantResult
import com.wavey.core.models.SupabaseSession
import com.wavey.core.models.SyncIntentWaveResult
import com.wavey.core.models.TranscribeTurnResult
import com.wavey.core.models.TtsAudioResult
import com.wavey.core.models.UserProfile
import com.wavey.core.models.VisibilitySettings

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

interface SupabaseAuthProviding {
    val currentSession: SupabaseSession?
    val activeAccessToken: String?
    suspend fun signInWithPassword(email: String, password: String): SupabaseSession
    suspend fun signUp(email: String, password: String, fullName: String): SupabaseSession
    suspend fun signInAnonymously(): SupabaseSession
    suspend fun signOut()
}

interface FriendWaveIntelligenceProviding {
    suspend fun completeOralAffinityTest(
        turns: List<OralAffinityTurn>,
        language: String = "es",
    ): OralAffinityResult

    suspend fun askSocialAssistant(
        prompt: String,
        language: String = "es",
        latitude: Double = 49.4598,
        longitude: Double = 10.9710,
        city: String = "Nürnberg",
    ): SocialAssistantResult

    suspend fun askMapConcierge(
        query: String,
        spots: List<MapPlace>,
        friends: List<Person>,
        language: String = "es",
    ): MapConciergeResult

    suspend fun joinEvent(eventId: String): Boolean
    suspend fun searchPlaces(query: String, latitude: Double, longitude: Double): String
    suspend fun syncVisibilitySettings(settings: VisibilitySettings): Boolean

    suspend fun synthesizeSpeech(
        text: String,
        voice: String = "Aoede",
        language: String = "es",
    ): TtsAudioResult

    suspend fun transcribeTurn(
        questionText: String,
        fallbackTranscript: String,
        audioBase64: String? = null,
        mimeType: String = "audio/wav",
        language: String = "es",
    ): TranscribeTurnResult

    suspend fun syncIntentWave(
        rawText: String,
        mood12d: List<Double> = List(12) { 70.0 },
        wave6d: List<Double> = List(6) { 0.7 },
        intentBadge: String = "",
        latitude: Double = 49.4598,
        longitude: Double = 10.9710,
    ): SyncIntentWaveResult

    suspend fun moderateImage(
        imageBase64: String,
        mimeType: String = "image/jpeg",
        language: String = "es",
    ): ImageModerationResult
}
