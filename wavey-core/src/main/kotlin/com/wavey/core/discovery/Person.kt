package com.wavey.core.discovery

import com.wavey.core.map.GeoCoordinate
import kotlinx.serialization.Serializable

@Serializable
enum class PersonalityAxis(
    val id: String,
    val label: String,
    val adjective: String,
    val noun: String,
    val hexColor: String,
) {
    TIEFE(
        id = "tiefe",
        label = "Tiefe",
        adjective = "Tiefgründig",
        noun = "Ruhige Tiefe",
        hexColor = "#3B73B5",
    ),
    ENERGIE(
        id = "energie",
        label = "Energie",
        adjective = "Lebendig",
        noun = "Offene Energie",
        hexColor = "#B3644B",
    ),
    HUMOR(
        id = "humor",
        label = "Humor",
        adjective = "Humorvoll",
        noun = "Feiner Humor",
        hexColor = "#C99853",
    ),
    PRAESENZ(
        id = "praesenz",
        label = "Präsenz",
        adjective = "Aufmerksam",
        noun = "Hohe Präsenz",
        hexColor = "#3E92A3",
    ),
    RUHE(
        id = "ruhe",
        label = "Ruhe",
        adjective = "Entspannt",
        noun = "Warme Ruhe",
        hexColor = "#5B8E4E",
    ),
}

@Serializable
data class PersonalityVector(
    val tiefe: Double = 0.72,
    val energie: Double = 0.60,
    val humor: Double = 0.65,
    val praesenz: Double = 0.80,
    val ruhe: Double = 0.78,
) {
    companion object {
        val balanced = PersonalityVector(0.5, 0.5, 0.5, 0.5, 0.5)
    }

    operator fun get(axis: PersonalityAxis): Double = when (axis) {
        PersonalityAxis.TIEFE -> tiefe
        PersonalityAxis.ENERGIE -> energie
        PersonalityAxis.HUMOR -> humor
        PersonalityAxis.PRAESENZ -> praesenz
        PersonalityAxis.RUHE -> ruhe
    }

    fun withAxis(axis: PersonalityAxis, value: Double): PersonalityVector {
        val clamped = value.coerceIn(0.24, 1.0)
        return when (axis) {
            PersonalityAxis.TIEFE -> copy(tiefe = clamped)
            PersonalityAxis.ENERGIE -> copy(energie = clamped)
            PersonalityAxis.HUMOR -> copy(humor = clamped)
            PersonalityAxis.PRAESENZ -> copy(praesenz = clamped)
            PersonalityAxis.RUHE -> copy(ruhe = clamped)
        }
    }
}

@Serializable
data class IdentityVerification(
    val profileId: String,
    val count: Int,
    val inPersonCount: Int,
    val videoCount: Int,
    val verifierIds: List<String>,
    val lastVerifiedLabel: String,
)

@Serializable
data class Person(
    val id: String,
    val name: String,
    val age: Int,
    val area: String,
    val spot: String,
    val kiezSpot: String,
    val tapeNo: String,
    val sectorCode: String,
    val tags: List<String>,
    val isLiveNow: Boolean,
    val baseResonance: Int,
    val moodLabel: String,
    val moodAffinityNote: String,
    val photoURL: String?,
    val distanceMeters: Int,
    val distanceLabel: String,
    val activeStatus: String,
    val geo: GeoCoordinate,
    val paletteHexes: List<String>,
    val avatarStyle: Int,
    val theyWantMeetAgain: Boolean,
) {
    val firstName: String
        get() = name.split(" ").firstOrNull() ?: name
}
