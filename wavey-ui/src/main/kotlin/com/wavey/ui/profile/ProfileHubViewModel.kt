package com.wavey.ui.profile

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.data.SeedPeopleData
import com.wavey.core.discovery.PersonalityAxis
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.discovery.ResonanceCalculating
import com.wavey.core.profile.ProfileRepository
import com.wavey.ui.navigation.WaveyDebugLog
import kotlin.math.round
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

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

    // Public profile inline editing state
    var isEditingPublicProfile by mutableStateOf(false)
    var isSavingProfile by mutableStateOf(false)
    var isUploadingAvatar by mutableStateOf(false)
    var draftName by mutableStateOf(SeedPeopleData.luisProfile.name)
    var draftAge by mutableStateOf(SeedPeopleData.luisProfile.age.toString())
    var draftRole by mutableStateOf(SeedPeopleData.luisProfile.role)
    var draftBio by mutableStateOf(SeedPeopleData.luisProfile.bio)

    // Profile settings state
    val supportedLanguages: List<String> = listOf("Deutsch", "Español", "English")
    var selectedLanguage by mutableStateOf("Deutsch")

    private val avatarPresets: List<String> = listOf(
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=85",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=85",
        "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=300&q=85",
    )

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
        syncDraftFromProfile()
        if (profile.preferredLanguage in supportedLanguages) {
            selectedLanguage = profile.preferredLanguage
        }
    }

    val portraitSummary: String
        get() = resonanceCalculator.synthesizePortrait(vector, customNote = "")

    fun startEditingPublicProfile() {
        syncDraftFromProfile()
        isEditingPublicProfile = true
    }

    fun cancelEditingPublicProfile() {
        syncDraftFromProfile()
        isEditingPublicProfile = false
    }

    fun savePublicProfile(onCompleted: ((Result<Unit>) -> Unit)? = null): Boolean {
        val trimmedName = draftName.trim().ifEmpty { profile.name }
        val parsedAge = draftAge.trim().toIntOrNull()?.coerceIn(18, 99) ?: profile.age
        val trimmedRole = draftRole.trim().ifEmpty { profile.role }
        val trimmedBio = draftBio.trim().ifEmpty { profile.bio }

        val updated = profile.copy(
            name = trimmedName,
            age = parsedAge,
            role = trimmedRole,
            bio = trimmedBio,
            preferredLanguage = selectedLanguage,
        )
        profile = updated
        syncDraftFromProfile()
        isEditingPublicProfile = false
        isSavingProfile = true
        scope.launch {
            val res = runCatching {
                val persisted = profileRepository.updateCurrentUserProfile(updated)
                profile = persisted
                syncDraftFromProfile()
            }
            isSavingProfile = false
            res.onSuccess {
                WaveyDebugLog.i("Profile", "Persisted profile in Supabase: name=${profile.name}, age=${profile.age}")
            }.onFailure { err ->
                WaveyDebugLog.w("Profile", "Profile sync warning: ${err.message}")
            }
            onCompleted?.invoke(res)
        }
        return true
    }

    fun selectLanguage(language: String) {
        if (language in supportedLanguages) {
            selectedLanguage = language
            val updated = profile.copy(preferredLanguage = language)
            profile = updated
            scope.launch {
                runCatching { profileRepository.updateCurrentUserProfile(updated) }
            }
            WaveyDebugLog.d("Profile", "Language changed -> $language")
        }
    }

    fun uploadProfileAvatar(
        bytes: ByteArray,
        contentType: String = "image/jpeg",
        onCompleted: (Result<String>) -> Unit,
    ) {
        if (isUploadingAvatar) return
        isUploadingAvatar = true
        scope.launch {
            val res = runCatching {
                val url = profileRepository.uploadCurrentUserAvatar(bytes, contentType)
                profile = profile.copy(photoURL = url)
                url
            }
            isUploadingAvatar = false
            res.onSuccess { url ->
                WaveyDebugLog.i("Profile", "Uploaded avatar to Supabase Storage -> $url")
            }.onFailure { err ->
                WaveyDebugLog.w("Profile", "Avatar upload failed: ${err.message}")
            }
            onCompleted(res)
        }
    }

    fun updateProfilePhoto(photoURL: String) {
        val trimmed = photoURL.trim()
        if (trimmed.isNotEmpty()) {
            profile = profile.copy(photoURL = trimmed)
        }
    }

    fun cycleProfilePhoto() {
        val currentIdx = avatarPresets.indexOf(profile.photoURL)
        val nextUrl = avatarPresets[(currentIdx + 1) % avatarPresets.size]
        profile = profile.copy(photoURL = nextUrl)
    }

    private fun syncDraftFromProfile() {
        draftName = profile.name
        draftAge = profile.age.toString()
        draftRole = profile.role
        draftBio = profile.bio
    }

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
