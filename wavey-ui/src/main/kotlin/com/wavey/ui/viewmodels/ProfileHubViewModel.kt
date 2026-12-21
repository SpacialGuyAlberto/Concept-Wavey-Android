package com.wavey.ui.viewmodels

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.models.PersonalityAxis
import com.wavey.core.models.PersonalityVector
import com.wavey.core.protocols.ProfileRepository
import com.wavey.core.protocols.ResonanceCalculating
import com.wavey.core.repositories.SeedPeopleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.round

@Stable
class ProfileHubViewModel(
    private val profileRepository: ProfileRepository,
    private val resonanceCalculator: ResonanceCalculating,
    private val scope: CoroutineScope,
) {
    var profile by mutableStateOf(SeedPeopleData.luisProfile)
    var vector by mutableStateOf(SeedPeopleData.luisVector)
    var medals by mutableStateOf(SeedPeopleData.kiezMedals)

    var kineticKm by mutableDoubleStateOf(1.6)
    var hatchedCapsules by mutableIntStateOf(2)
    var visibilityBoostMin by mutableIntStateOf(60)

    suspend fun load() {
        runCatching {
            coroutineScope {
                val p = async { profileRepository.fetchCurrentUserProfile() }
                val v = async { profileRepository.fetchCurrentUserVector() }
                val m = async { profileRepository.fetchKiezMedals() }
                profile = p.await()
                vector = v.await()
                medals = m.await()
            }
        }.onFailure {
            profile = SeedPeopleData.luisProfile
            vector = SeedPeopleData.luisVector
            medals = SeedPeopleData.kiezMedals
        }
    }

    val portraitSummary: String
        get() = resonanceCalculator.synthesizePortrait(vector, customNote = "")

    fun updateAxis(axis: PersonalityAxis, value: Double) {
        applyVector(vector.withAxis(axis, value))
    }

    fun applyVector(updated: PersonalityVector) {
        vector = updated
        scope.launch {
            runCatching { profileRepository.updateCurrentUserVector(updated) }
        }
    }

    fun resetVector() {
        val updated = SeedPeopleData.luisVector
        vector = updated
        scope.launch {
            runCatching { profileRepository.updateCurrentUserVector(updated) }
        }
    }

    fun simulateWalk400m(): String {
        val next = round((kineticKm + 0.4) * 10.0) / 10.0
        return if (next >= 2.0) {
            kineticKm = round((next - 2.0) * 10.0) / 10.0
            hatchedCapsules += 1
            visibilityBoostMin += 60
            "2,0 km voll! Neue Wellen-Kapsel geöffnet"
        } else {
            kineticKm = next
            "+400 m erfasst"
        }
    }
}
