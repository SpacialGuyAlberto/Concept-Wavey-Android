package com.wavey.core.models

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

data class MatchTag(
    val label: String,
    val stamp: FlatStampKind,
)

data class HighPrecisionMatch(
    val id: String,
    val kind: MeetingKind,
    val area: String,
    val freqCode: String,
    val precisionLabel: String,
    val title: String,
    val description: String,
    val tags: List<MatchTag>,
    val memberIds: List<String>,
    val linkedEventId: String,
)

@Serializable
data class KiezMedal(
    val id: String,
    val placeName: String,
    val tier: String,
    val visits: Int,
    val nextTierVisits: Int,
    val perkLabel: String,
)

@Serializable
data class UserProfile(
    val id: String,
    val name: String,
    val age: Int,
    val role: String,
    val memberCode: String,
    val bio: String,
    val photoURL: String?,
    val paletteHexes: List<String>,
    val verifiedCount: Int = 22,
)
