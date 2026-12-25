package com.wavey.core.meetings

import com.wavey.core.shared.FlatStampKind
import kotlinx.serialization.Serializable

@Serializable
enum class MeetingKind(val rawValue: String) {
    PERSON("person"),
    GROUP("group");

    companion object {
        fun fromRaw(raw: String): MeetingKind =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: PERSON
    }
}

@Serializable
data class AcceptedMeeting(
    val id: String,
    val kind: MeetingKind,
    val groupTitle: String? = null,
    val memberIds: List<String>,
    val title: String,
    val placeId: String,
    val placeName: String,
    val area: String,
    val distanceLabel: String,
    val whenLabel: String,
    val acceptedNote: String,
    val recognitionSign: String,
    val stampKind: FlatStampKind,
    val videoVerified: Boolean,
    val agreedCode: String,
)
