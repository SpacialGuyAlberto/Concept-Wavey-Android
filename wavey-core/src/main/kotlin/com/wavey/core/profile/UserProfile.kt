package com.wavey.core.profile

import kotlinx.serialization.Serializable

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
    val verifiedCount: Int = 0,
    val preferredLanguage: String = "Deutsch",
    val isAdultVerified: Boolean = true,
    val privacyAcceptedAt: String? = null,
) {
    companion object {
        val empty = UserProfile(
            id = "",
            name = "",
            age = 18,
            role = "",
            memberCode = "",
            bio = "",
            photoURL = null,
            paletteHexes = listOf("#1C4852", "#D99B43"),
            verifiedCount = 0,
        )
    }
}
