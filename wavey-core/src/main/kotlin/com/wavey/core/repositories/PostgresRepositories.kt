package com.wavey.core.repositories

import com.wavey.core.models.AcceptedMeeting
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.FlatStampKind
import com.wavey.core.models.GeoCoordinate
import com.wavey.core.models.IdentityVerification
import com.wavey.core.models.KiezMedal
import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.MapPlace
import com.wavey.core.models.MapPoint
import com.wavey.core.models.MeetingKind
import com.wavey.core.models.Person
import com.wavey.core.models.PersonalityVector
import com.wavey.core.models.UserProfile
import com.wavey.core.protocols.EventRepository
import com.wavey.core.protocols.MeetingRepository
import com.wavey.core.protocols.PersonRepository
import com.wavey.core.protocols.PlaceRepository
import com.wavey.core.protocols.ProfileRepository
import com.wavey.core.services.PostgRESTTransport
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import java.util.Locale

// PostgreSQL / PostgREST Repository Implementations
// Talks directly to local Postgres via PostgREST (Database/docker-compose.yml)
// and works identically against Supabase when configured with PostgresEndpointConfig.supabase(...).

@Serializable
private data class ProfileRow(
    val id: String,
    val name: String,
    val age: Int,
    @SerialName("role_title") val roleTitle: String? = null,
    @SerialName("member_code") val memberCode: String? = null,
    val bio: String? = null,
    val area: String,
    val spot: String,
    @SerialName("kiez_spot") val kiezSpot: String,
    @SerialName("tape_no") val tapeNo: String? = null,
    @SerialName("sector_code") val sectorCode: String? = null,
    val tags: List<String> = emptyList(),
    @SerialName("is_live_now") val isLiveNow: Boolean = false,
    @SerialName("base_resonance") val baseResonance: Int = 90,
    @SerialName("mood_label") val moodLabel: String = "",
    @SerialName("mood_affinity_note") val moodAffinityNote: String = "",
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("distance_meters") val distanceMeters: Int = 500,
    @SerialName("active_status") val activeStatus: String = "",
    @SerialName("map_x") val mapX: Double = 50.0,
    @SerialName("map_y") val mapY: Double = 50.0,
    @SerialName("palette_colors") val paletteColors: List<String> = emptyList(),
    @SerialName("avatar_style") val avatarStyle: Int = 0,
    @SerialName("they_want_meet_again") val theyWantMeetAgain: Boolean = false,
)

@Serializable
private data class VerificationRow(
    @SerialName("profile_id") val profileId: String,
    @SerialName("total_count") val totalCount: Int,
    @SerialName("in_person_count") val inPersonCount: Int,
    @SerialName("video_count") val videoCount: Int,
    @SerialName("verifier_ids") val verifierIds: List<String> = emptyList(),
    @SerialName("last_verified_label") val lastVerifiedLabel: String = "",
)

@Serializable
private data class VectorRow(
    @SerialName("profile_id") val profileId: String,
    val tiefe: Double,
    val energie: Double,
    val humor: Double,
    val praesenz: Double,
    val ruhe: Double,
)

@Serializable
private data class PlaceRow(
    val id: String,
    val name: String,
    val area: String,
    @SerialName("type_label") val typeLabel: String,
    @SerialName("distance_label") val distanceLabel: String,
    @SerialName("map_x") val mapX: Double,
    @SerialName("map_y") val mapY: Double,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("stamp_kind") val stampKind: String,
)

@Serializable
private data class EventRow(
    val id: String,
    @SerialName("day_offset") val dayOffset: Int,
    @SerialName("event_time") val eventTime: String,
    val title: String,
    @SerialName("place_id") val placeId: String,
    val category: String,
    val layer: String,
    @SerialName("stamp_kind") val stampKind: String,
    @SerialName("color_hex") val colorHex: String,
    @SerialName("seats_label") val seatsLabel: String,
    @SerialName("attendee_ids") val attendeeIds: List<String> = emptyList(),
    @SerialName("invited_friend_ids") val invitedFriendIds: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val description: String = "",
    @SerialName("is_public") val isPublic: Boolean = true,
)

@Serializable
private data class MeetingRow(
    val id: String,
    val kind: String,
    @SerialName("group_title") val groupTitle: String? = null,
    @SerialName("member_ids") val memberIds: List<String> = emptyList(),
    val title: String,
    @SerialName("place_id") val placeId: String,
    @SerialName("place_name") val placeName: String,
    val area: String,
    @SerialName("distance_label") val distanceLabel: String,
    @SerialName("when_label") val whenLabel: String,
    @SerialName("accepted_note") val acceptedNote: String,
    @SerialName("recognition_sign") val recognitionSign: String,
    @SerialName("stamp_kind") val stampKind: String,
    @SerialName("video_verified") val videoVerified: Boolean,
    @SerialName("agreed_code") val agreedCode: String,
)

@Serializable
private data class VideoVerifiedPatch(
    @SerialName("video_verified") val videoVerified: Boolean,
)

class PostgresWaveyRepository(
    private val client: PostgRESTTransport,
    private val fallback: InMemoryDataStore = InMemoryDataStore(),
) : PersonRepository, PlaceRepository, EventRepository, MeetingRepository, ProfileRepository {

    override suspend fun fetchPeople(): List<Person> = runCatching {
        val rows = client.get(
            path = "wavey_profiles",
            query = listOf("id" to "neq.luis", "order" to "distance_meters.asc"),
            deserializer = ListSerializer(ProfileRow.serializer()),
        )
        rows.map { row ->
            val distLabel = if (row.distanceMeters >= 1000) {
                String.format(Locale.GERMANY, "%.1f km", row.distanceMeters / 1000.0)
            } else {
                "${row.distanceMeters} m"
            }
            Person(
                id = row.id, name = row.name, age = row.age, area = row.area,
                spot = row.spot, kiezSpot = row.kiezSpot, tapeNo = row.tapeNo.orEmpty(),
                sectorCode = row.sectorCode ?: "PLAN Q-A1", tags = row.tags,
                isLiveNow = row.isLiveNow, baseResonance = row.baseResonance,
                moodLabel = row.moodLabel, moodAffinityNote = row.moodAffinityNote,
                photoURL = row.photoUrl, distanceMeters = row.distanceMeters,
                distanceLabel = distLabel, activeStatus = row.activeStatus,
                mapCoords = MapPoint(row.mapX, row.mapY),
                paletteHexes = row.paletteColors, avatarStyle = row.avatarStyle,
                theyWantMeetAgain = row.theyWantMeetAgain,
            )
        }
    }.getOrElse { fallback.fetchPeople() }

    override suspend fun fetchIdentityVerifications(): Map<String, IdentityVerification> = runCatching {
        val rows = client.get(
            path = "identity_verifications",
            deserializer = ListSerializer(VerificationRow.serializer()),
        )
        rows.associate { row ->
            row.profileId to IdentityVerification(
                profileId = row.profileId,
                count = row.totalCount,
                inPersonCount = row.inPersonCount,
                videoCount = row.videoCount,
                verifierIds = row.verifierIds,
                lastVerifiedLabel = row.lastVerifiedLabel,
            )
        }
    }.getOrElse { fallback.fetchIdentityVerifications() }

    override suspend fun incrementVideoVerification(profileIds: List<String>): Map<String, IdentityVerification> =
        fallback.incrementVideoVerification(profileIds)

    override suspend fun fetchPersonalityVectors(): Map<String, PersonalityVector> = runCatching {
        val rows = client.get(
            path = "personality_vectors",
            deserializer = ListSerializer(VectorRow.serializer()),
        )
        rows.associate { row ->
            row.profileId to PersonalityVector(
                tiefe = row.tiefe,
                energie = row.energie,
                humor = row.humor,
                praesenz = row.praesenz,
                ruhe = row.ruhe,
            )
        }
    }.getOrElse { fallback.fetchPersonalityVectors() }

    override suspend fun savePersonalityVector(vector: PersonalityVector, profileId: String) {
        val row = VectorRow(profileId, vector.tiefe, vector.energie, vector.humor, vector.praesenz, vector.ruhe)
        runCatching {
            client.patch(
                path = "personality_vectors",
                query = listOf("profile_id" to "eq.$profileId"),
                body = row,
                serializer = VectorRow.serializer(),
            )
        }
        fallback.savePersonalityVector(vector, profileId)
    }

    override suspend fun fetchPlaces(): List<MapPlace> = runCatching {
        val rows = client.get(
            path = "map_places",
            deserializer = ListSerializer(PlaceRow.serializer()),
        )
        rows.map { row ->
            val pt = MapPoint(row.mapX, row.mapY)
            val geo = if (row.latitude != null && row.longitude != null) {
                GeoCoordinate(row.latitude, row.longitude)
            } else {
                SeedEventsData.geoCoordinate(pt)
            }
            MapPlace(
                id = row.id, name = row.name, area = row.area, typeLabel = row.typeLabel,
                distanceLabel = row.distanceLabel, coords = pt, geo = geo,
                stampKind = FlatStampKind.fromRaw(row.stampKind),
            )
        }
    }.getOrElse { fallback.fetchPlaces() }

    override suspend fun createPlace(place: MapPlace): MapPlace {
        val row = PlaceRow(
            id = place.id, name = place.name, area = place.area, typeLabel = place.typeLabel,
            distanceLabel = place.distanceLabel, mapX = place.coords.x, mapY = place.coords.y,
            latitude = place.geo.latitude, longitude = place.geo.longitude,
            stampKind = place.stampKind.rawValue,
        )
        runCatching {
            client.post("map_places", row, PlaceRow.serializer(), ListSerializer(PlaceRow.serializer()))
        }
        return fallback.createPlace(place)
    }

    override suspend fun fetchEvents(): List<CalendarEvent> = runCatching {
        val rows = client.get(
            path = "calendar_events",
            query = listOf("order" to "day_offset.asc,event_time.asc"),
            deserializer = ListSerializer(EventRow.serializer()),
        )
        rows.map { row ->
            CalendarEvent(
                id = row.id, dayOffset = row.dayOffset, time = row.eventTime, title = row.title,
                placeId = row.placeId, category = row.category,
                layer = MapLayerFilter.fromRaw(row.layer),
                stampKind = FlatStampKind.fromRaw(row.stampKind),
                colorHex = row.colorHex, seatsLabel = row.seatsLabel,
                attendees = row.attendeeIds, invitedFriendIds = row.invitedFriendIds,
                images = row.images, description = row.description, isPublic = row.isPublic,
            )
        }
    }.getOrElse { fallback.fetchEvents() }

    override suspend fun createEvent(event: CalendarEvent): CalendarEvent {
        val row = EventRow(
            id = event.id, dayOffset = event.dayOffset, eventTime = event.time, title = event.title,
            placeId = event.placeId, category = event.category, layer = event.layer.id,
            stampKind = event.stampKind.rawValue, colorHex = event.colorHex, seatsLabel = event.seatsLabel,
            attendeeIds = event.attendees, invitedFriendIds = event.invitedFriendIds,
            images = event.images, description = event.description, isPublic = event.isPublic,
        )
        runCatching {
            client.post("calendar_events", row, EventRow.serializer(), ListSerializer(EventRow.serializer()))
        }
        return fallback.createEvent(event)
    }

    override suspend fun fetchAcceptedMeetings(): List<AcceptedMeeting> = runCatching {
        val rows = client.get(
            path = "accepted_meetings",
            deserializer = ListSerializer(MeetingRow.serializer()),
        )
        rows.map { row ->
            AcceptedMeeting(
                id = row.id, kind = MeetingKind.fromRaw(row.kind), groupTitle = row.groupTitle,
                memberIds = row.memberIds, title = row.title, placeId = row.placeId,
                placeName = row.placeName, area = row.area, distanceLabel = row.distanceLabel,
                whenLabel = row.whenLabel, acceptedNote = row.acceptedNote,
                recognitionSign = row.recognitionSign, stampKind = FlatStampKind.fromRaw(row.stampKind),
                videoVerified = row.videoVerified, agreedCode = row.agreedCode,
            )
        }
    }.getOrElse { fallback.fetchAcceptedMeetings() }

    override suspend fun createMeeting(meeting: AcceptedMeeting): AcceptedMeeting {
        val row = MeetingRow(
            id = meeting.id, kind = meeting.kind.rawValue, groupTitle = meeting.groupTitle,
            memberIds = meeting.memberIds, title = meeting.title, placeId = meeting.placeId,
            placeName = meeting.placeName, area = meeting.area, distanceLabel = meeting.distanceLabel,
            whenLabel = meeting.whenLabel, acceptedNote = meeting.acceptedNote,
            recognitionSign = meeting.recognitionSign, stampKind = meeting.stampKind.rawValue,
            videoVerified = meeting.videoVerified, agreedCode = meeting.agreedCode,
        )
        runCatching {
            client.post("accepted_meetings", row, MeetingRow.serializer(), ListSerializer(MeetingRow.serializer()))
        }
        return fallback.createMeeting(meeting)
    }

    override suspend fun markMeetingVideoVerified(meetingId: String): AcceptedMeeting? {
        runCatching {
            client.patch(
                path = "accepted_meetings",
                query = listOf("id" to "eq.$meetingId"),
                body = VideoVerifiedPatch(videoVerified = true),
                serializer = VideoVerifiedPatch.serializer(),
            )
        }
        return fallback.markMeetingVideoVerified(meetingId)
    }

    override suspend fun fetchCurrentUserProfile(): UserProfile = fallback.fetchCurrentUserProfile()
    override suspend fun fetchCurrentUserVector(): PersonalityVector = fallback.fetchCurrentUserVector()
    override suspend fun updateCurrentUserVector(vector: PersonalityVector) {
        savePersonalityVector(vector, profileId = "luis")
        fallback.updateCurrentUserVector(vector)
    }
    override suspend fun fetchKiezMedals(): List<KiezMedal> = fallback.fetchKiezMedals()
}
