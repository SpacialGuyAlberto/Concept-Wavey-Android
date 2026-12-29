package com.wavey.core.profile

import com.wavey.core.discovery.PersonalityVector

interface ProfileRepository {
    suspend fun fetchCurrentUserProfile(): UserProfile
    suspend fun updateCurrentUserProfile(profile: UserProfile): UserProfile
    suspend fun uploadCurrentUserAvatar(bytes: ByteArray, contentType: String = "image/jpeg"): String
    suspend fun fetchCurrentUserVector(): PersonalityVector
    suspend fun updateCurrentUserVector(vector: PersonalityVector)
    suspend fun fetchKiezMedals(): List<KiezMedal>
}

// Domain Service Protocols
