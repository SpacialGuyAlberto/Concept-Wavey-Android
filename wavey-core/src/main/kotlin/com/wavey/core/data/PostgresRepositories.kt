package com.wavey.core.data

import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.core.discovery.PersonRepository
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.friendwave.AvatarStorageProviding
import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.EventRepository
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PlaceRepository
import com.wavey.core.meetings.AcceptedMeeting
import com.wavey.core.meetings.MeetingKind
import com.wavey.core.meetings.MeetingRepository
import com.wavey.core.profile.KiezMedal
import com.wavey.core.profile.ProfileRepository
import com.wavey.core.profile.UserProfile
import com.wavey.core.shared.FlatStampKind
import java.util.Locale
import kotlinx.serialization.builtins.ListSerializer

// PostgreSQL / PostgREST Repository Implementations
// Talks directly to local Postgres via PostgREST (Database/docker-compose.yml)
// and works identically against Supabase when configured with PostgresEndpointConfig.supabase(...).
class PostgresWaveyRepository(
    private val client: PostgRESTTransport,
    private val fallback: InMemoryDataStore = InMemoryDataStore(),
    private val authService: SupabaseAuthProviding? = null,
    private val avatarStorage: AvatarStorageProviding? = null,
) : PersonRepository, PlaceRepository, EventRepository, MeetingRepository, ProfileRepository {

    override suspend fun fetchPeople(): List<Person> = runCatching {
        val uid = authService?.currentSession?.userId?.takeIf { it.isNotBlank() }
        val query = buildList {
            if (uid != null) {
                add("or" to "(auth_user_id.is.null,auth_user_id.neq.$uid)")
            }
            add("order" to "distance_meters.asc")
        }
        val rows = client.get(
            path = "wavey_profiles",
            query = query,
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
                geo = GeoCoordinate.fromLegacyMap(row.mapX, row.mapY),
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
            val geo = if (row.latitude != null && row.longitude != null) {
                GeoCoordinate(row.latitude, row.longitude)
            } else {
                GeoCoordinate.fromLegacyMap(row.mapX, row.mapY)
            }
            MapPlace(
                id = row.id, name = row.name, area = row.area, typeLabel = row.typeLabel,
                distanceLabel = row.distanceLabel, geo = geo,
                stampKind = FlatStampKind.fromRaw(row.stampKind),
            )
        }
    }.getOrElse { fallback.fetchPlaces() }

    override suspend fun createPlace(place: MapPlace): MapPlace {
        val row = PlaceRow(
            id = place.id, name = place.name, area = place.area, typeLabel = place.typeLabel,
            distanceLabel = place.distanceLabel,
            mapX = ((place.geo.longitude - 9.9500) / 0.0720 * 100.0).coerceIn(0.0, 100.0),
            mapY = ((53.5690 - place.geo.latitude) / 0.0290 * 100.0).coerceIn(0.0, 100.0),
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

    override suspend fun fetchCurrentUserProfile(): UserProfile {
        val session = authService?.currentSession
        val uid = session?.userId?.takeIf { it.isNotBlank() } ?: return UserProfile.empty
        val remote = client.get(
            path = "wavey_profiles",
            query = listOf("auth_user_id" to "eq.$uid", "limit" to "1"),
            deserializer = ListSerializer(ProfileRow.serializer()),
        ).firstOrNull()
        val resolved = remote?.toUserProfile(uid) ?: UserProfile(
            id = "user_$uid",
            name = session.email.substringBefore("@").ifBlank { "Wavey Mitglied" },
            age = 18, role = "", memberCode = "WVY-${uid.take(6).uppercase()}", bio = "",
            photoURL = null, paletteHexes = listOf("#1C4852", "#D99B43"), verifiedCount = 0,
        )
        return fallback.updateCurrentUserProfile(resolved)
    }

    override suspend fun updateCurrentUserProfile(profile: UserProfile): UserProfile {
        val uid = authService?.currentSession?.userId?.takeIf { it.isNotBlank() }
        if (uid != null) {
            val rowId = if (profile.id.startsWith("user_")) profile.id else "user_$uid"
            client.upsert(
                path = "wavey_profiles",
                body = profile.toUpsertRow(uid, rowId),
                serializer = ProfileUpsertRow.serializer(),
                deserializer = ListSerializer(ProfileRow.serializer()),
                onConflict = "auth_user_id",
            )
            return fallback.updateCurrentUserProfile(profile.copy(id = rowId))
        }
        return fallback.updateCurrentUserProfile(profile)
    }

    override suspend fun uploadCurrentUserAvatar(bytes: ByteArray, contentType: String): String {
        val uid = authService?.currentSession?.userId?.takeIf { it.isNotBlank() }
        val storage = avatarStorage
        if (uid != null && storage != null) {
            val publicUrl = storage.uploadAvatar(userId = uid, bytes = bytes, contentType = contentType)
            val current = fetchCurrentUserProfile()
            updateCurrentUserProfile(current.copy(photoURL = publicUrl))
            return publicUrl
        }
        return fallback.uploadCurrentUserAvatar(bytes, contentType)
    }

    override suspend fun fetchCurrentUserVector(): PersonalityVector {
        val uid = authService?.currentSession?.userId?.takeIf { it.isNotBlank() } ?: return PersonalityVector.balanced
        val row = runCatching {
            client.get("personality_vectors", listOf("profile_id" to "eq.user_$uid", "limit" to "1"), ListSerializer(VectorRow.serializer())).firstOrNull()
        }.getOrNull() ?: return PersonalityVector.balanced
        return PersonalityVector(row.tiefe, row.energie, row.humor, row.praesenz, row.ruhe)
    }

    override suspend fun updateCurrentUserVector(vector: PersonalityVector) {
        val uid = authService?.currentSession?.userId?.takeIf { it.isNotBlank() }
        if (uid != null) savePersonalityVector(vector, profileId = "user_$uid")
        fallback.updateCurrentUserVector(vector)
    }
    override suspend fun fetchKiezMedals(): List<KiezMedal> = fallback.fetchKiezMedals()
}
