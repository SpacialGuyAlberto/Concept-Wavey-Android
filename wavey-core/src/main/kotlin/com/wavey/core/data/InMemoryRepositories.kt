package com.wavey.core.data

import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.core.discovery.PersonRepository
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.EventRepository
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PlaceRepository
import com.wavey.core.meetings.AcceptedMeeting
import com.wavey.core.meetings.MeetingRepository
import com.wavey.core.profile.KiezMedal
import com.wavey.core.profile.ProfileRepository
import com.wavey.core.profile.UserProfile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryDataStore :
    PersonRepository,
    PlaceRepository,
    EventRepository,
    MeetingRepository,
    ProfileRepository {

    private val mutex = Mutex()
    private val people = SeedPeopleData.people.toMutableList()
    private val verifications = SeedPeopleData.identityVerifications.toMutableMap()
    private val vectors = SeedPeopleData.personalityVectors.toMutableMap()
    private val places = SeedEventsData.places.toMutableList()
    private val events = SeedEventsData.events.toMutableList()
    private val meetings = SeedEventsData.acceptedMeetings.toMutableList()
    private var currentUserProfile: UserProfile = SeedPeopleData.luisProfile
    private var currentUserVector: PersonalityVector = SeedPeopleData.luisVector
    private val medals = SeedPeopleData.kiezMedals.toMutableList()

    // PersonRepository
    override suspend fun fetchPeople(): List<Person> = mutex.withLock { people.toList() }

    override suspend fun fetchIdentityVerifications(): Map<String, IdentityVerification> =
        mutex.withLock { verifications.toMap() }

    override suspend fun incrementVideoVerification(profileIds: List<String>): Map<String, IdentityVerification> =
        mutex.withLock {
            for (id in profileIds) {
                val current = verifications[id] ?: IdentityVerification(
                    profileId = id,
                    count = 8,
                    inPersonCount = 6,
                    videoCount = 2,
                    verifierIds = listOf("maya", "lukas"),
                    lastVerifiedLabel = "Im Kiez bestätigt",
                )
                verifications[id] = current.copy(
                    count = current.count + 1,
                    videoCount = current.videoCount + 1,
                    lastVerifiedLabel = "Gerade eben per Live-Video-Check bestätigt ✓",
                )
            }
            verifications.toMap()
        }

    override suspend fun fetchPersonalityVectors(): Map<String, PersonalityVector> =
        mutex.withLock { vectors.toMap() }

    override suspend fun savePersonalityVector(vector: PersonalityVector, profileId: String) {
        mutex.withLock {
            vectors[profileId] = vector
        }
    }

    // PlaceRepository
    override suspend fun fetchPlaces(): List<MapPlace> = mutex.withLock { places.toList() }

    override suspend fun createPlace(place: MapPlace): MapPlace = mutex.withLock {
        places.add(0, place)
        place
    }

    // EventRepository
    override suspend fun fetchEvents(): List<CalendarEvent> = mutex.withLock { events.toList() }

    override suspend fun createEvent(event: CalendarEvent): CalendarEvent = mutex.withLock {
        events.add(0, event)
        event
    }

    // MeetingRepository
    override suspend fun fetchAcceptedMeetings(): List<AcceptedMeeting> =
        mutex.withLock { meetings.toList() }

    override suspend fun createMeeting(meeting: AcceptedMeeting): AcceptedMeeting = mutex.withLock {
        meetings.add(0, meeting)
        meeting
    }

    override suspend fun markMeetingVideoVerified(meetingId: String): AcceptedMeeting? = mutex.withLock {
        val idx = meetings.indexOfFirst { it.id == meetingId }
        if (idx < 0) return@withLock null
        val updated = meetings[idx].copy(videoVerified = true)
        meetings[idx] = updated
        updated
    }

    // ProfileRepository
    override suspend fun fetchCurrentUserProfile(): UserProfile = mutex.withLock { currentUserProfile }

    override suspend fun updateCurrentUserProfile(profile: UserProfile): UserProfile = mutex.withLock {
        currentUserProfile = profile
        profile
    }

    override suspend fun uploadCurrentUserAvatar(bytes: ByteArray, contentType: String): String = mutex.withLock {
        val localUrl = "local://avatar_${System.currentTimeMillis()}"
        currentUserProfile = currentUserProfile.copy(photoURL = localUrl)
        localUrl
    }

    override suspend fun fetchCurrentUserVector(): PersonalityVector = mutex.withLock { currentUserVector }

    override suspend fun updateCurrentUserVector(vector: PersonalityVector) {
        mutex.withLock { currentUserVector = vector }
    }

    override suspend fun fetchKiezMedals(): List<KiezMedal> = mutex.withLock { medals.toList() }
}
