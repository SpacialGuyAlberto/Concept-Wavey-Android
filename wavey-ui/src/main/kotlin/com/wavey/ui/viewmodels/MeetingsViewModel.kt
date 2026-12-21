package com.wavey.ui.viewmodels

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.models.AcceptedMeeting
import com.wavey.core.models.FlatStampKind
import com.wavey.core.models.MapPlace
import com.wavey.core.models.MeetingKind
import com.wavey.core.models.Person
import com.wavey.core.protocols.MeetingRepository
import com.wavey.core.repositories.SeedEventsData
import java.util.UUID
import kotlin.random.Random

enum class MeetingFilterTab {
    ALL,
    PERSON,
    GROUP,
}

@Stable
class MeetingsViewModel(
    private val meetingRepository: MeetingRepository,
) {
    var meetings by mutableStateOf(SeedEventsData.acceptedMeetings)
    var filterTab by mutableStateOf(MeetingFilterTab.ALL)
    var activeVideoMeetingId by mutableStateOf<String?>(null)

    suspend fun load() {
        runCatching {
            meetings = meetingRepository.fetchAcceptedMeetings()
        }.onFailure {
            meetings = SeedEventsData.acceptedMeetings
        }
    }

    val filteredMeetings: List<AcceptedMeeting>
        get() = when (filterTab) {
            MeetingFilterTab.ALL -> meetings
            MeetingFilterTab.PERSON -> meetings.filter { it.kind == MeetingKind.PERSON }
            MeetingFilterTab.GROUP -> meetings.filter { it.kind == MeetingKind.GROUP }
        }

    val activeVideoMeeting: AcceptedMeeting?
        get() = meetings.firstOrNull { it.id == activeVideoMeetingId }

    fun hasMeeting(personId: String): Boolean =
        meetings.any { personId in it.memberIds }

    suspend fun requestOrOpenMeeting(person: Person, matchedPlace: MapPlace): AcceptedMeeting {
        meetings.firstOrNull { it.kind == MeetingKind.PERSON && person.id in it.memberIds }?.let {
            return it
        }
        val code = Random.nextInt(215, 290)
        val created = AcceptedMeeting(
            id = "zusage-${person.id}-${UUID.randomUUID().toString().take(6)}",
            kind = MeetingKind.PERSON,
            groupTitle = null,
            memberIds = listOf(person.id),
            title = "Kaffee & Gespräch im ${person.spot}",
            placeId = matchedPlace.id,
            placeName = person.spot,
            area = person.area,
            distanceLabel = person.distanceLabel,
            whenLabel = "Heute · 19:15 Uhr",
            acceptedNote = "${person.firstName} hat deine Treff-Anfrage angenommen",
            recognitionSign = "Tisch am Eingang · Ohne Handy auf dem Tisch",
            stampKind = FlatStampKind.CAFE,
            videoVerified = false,
            agreedCode = "ZUSAGE #$code",
        )
        val saved = runCatching { meetingRepository.createMeeting(created) }.getOrDefault(created)
        meetings = listOf(saved) + meetings
        return saved
    }

    suspend fun simulateGroupAcceptance(): AcceptedMeeting {
        val code = Random.nextInt(220, 300)
        val demoGroup = AcceptedMeeting(
            id = "zusage-group-${UUID.randomUUID().toString().take(6)}",
            kind = MeetingKind.GROUP,
            groupTitle = "Kiez-Tisch St. Georg",
            memberIds = listOf("clara", "jonas"),
            title = "Spontaner Filterkaffee & Film-Talk",
            placeId = "cafe-koppel",
            placeName = "Café Koppel",
            area = "St. Georg",
            distanceLabel = "540 m",
            whenLabel = "Heute · 20:15 Uhr",
            acceptedNote = "Clara & Jonas haben deine Anfrage gerade angenommen",
            recognitionSign = "Innenhof-Tisch rechts neben der Eiche",
            stampKind = FlatStampKind.TALKS,
            videoVerified = false,
            agreedCode = "GRUPPE #$code",
        )
        val saved = runCatching { meetingRepository.createMeeting(demoGroup) }.getOrDefault(demoGroup)
        meetings = listOf(saved) + meetings
        filterTab = MeetingFilterTab.ALL
        return saved
    }

    suspend fun completeVideoVerification(meeting: AcceptedMeeting) {
        runCatching { meetingRepository.markMeetingVideoVerified(meeting.id) }
        meetings = meetings.map {
            if (it.id == meeting.id) it.copy(videoVerified = true) else it
        }
    }
}
