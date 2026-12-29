package com.wavey.core.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProfileRow(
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
    @SerialName("auth_user_id") val authUserId: String? = null,
    @SerialName("is_adult_verified") val isAdultVerified: Boolean = true,
    @SerialName("privacy_accepted_at") val privacyAcceptedAt: String? = null,
    @SerialName("preferred_language") val preferredLanguage: String = "Deutsch",
)

@Serializable
internal data class ProfileUpsertRow(
    val id: String,
    @SerialName("auth_user_id") val authUserId: String,
    val name: String,
    val age: Int,
    @SerialName("role_title") val roleTitle: String,
    @SerialName("member_code") val memberCode: String,
    val bio: String,
    val area: String = "Nürnberg",
    val spot: String = "Gostenhof",
    @SerialName("kiez_spot") val kiezSpot: String = "Gostenhof · Nürnberg",
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("palette_colors") val paletteColors: List<String> = listOf("#1C4852", "#D99B43"),
    @SerialName("is_adult_verified") val isAdultVerified: Boolean = true,
    @SerialName("privacy_accepted_at") val privacyAcceptedAt: String? = null,
    @SerialName("preferred_language") val preferredLanguage: String = "Deutsch",
)

@Serializable
internal data class VerificationRow(
    @SerialName("profile_id") val profileId: String,
    @SerialName("total_count") val totalCount: Int,
    @SerialName("in_person_count") val inPersonCount: Int,
    @SerialName("video_count") val videoCount: Int,
    @SerialName("verifier_ids") val verifierIds: List<String> = emptyList(),
    @SerialName("last_verified_label") val lastVerifiedLabel: String = "",
)

@Serializable
internal data class VectorRow(
    @SerialName("profile_id") val profileId: String,
    val tiefe: Double,
    val energie: Double,
    val humor: Double,
    val praesenz: Double,
    val ruhe: Double,
)

@Serializable
internal data class PlaceRow(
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
internal data class EventRow(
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
internal data class MeetingRow(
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
internal data class VideoVerifiedPatch(
    @SerialName("video_verified") val videoVerified: Boolean,
)

internal fun ProfileRow.toUserProfile(uid: String): com.wavey.core.profile.UserProfile =
    com.wavey.core.profile.UserProfile(
        id = id,
        name = name,
        age = age.coerceIn(18, 99),
        role = roleTitle ?: "Wavey Mitglied",
        memberCode = memberCode ?: "WVY-${uid.take(6).uppercase()}",
        bio = bio.orEmpty(),
        photoURL = photoUrl,
        paletteHexes = paletteColors.ifEmpty { listOf("#1C4852", "#D99B43") },
        preferredLanguage = preferredLanguage,
        isAdultVerified = isAdultVerified,
        privacyAcceptedAt = privacyAcceptedAt,
    )

internal fun com.wavey.core.profile.UserProfile.toUpsertRow(uid: String, rowId: String): ProfileUpsertRow =
    ProfileUpsertRow(
        id = rowId,
        authUserId = uid,
        name = name.trim().ifEmpty { "Wavey" },
        age = age.coerceIn(18, 99),
        roleTitle = role.trim(),
        memberCode = memberCode.ifBlank { "WVY-${uid.take(6).uppercase()}" },
        bio = bio.trim(),
        photoUrl = photoURL,
        paletteColors = paletteHexes.ifEmpty { listOf("#1C4852", "#D99B43") },
        isAdultVerified = isAdultVerified,
        privacyAcceptedAt = privacyAcceptedAt,
        preferredLanguage = preferredLanguage,
    )
