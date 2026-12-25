package com.wavey.core.profile

import com.wavey.core.discovery.PersonalityVector

interface ProfileRepository {
    suspend fun fetchCurrentUserProfile(): UserProfile
    suspend fun fetchCurrentUserVector(): PersonalityVector
    suspend fun updateCurrentUserVector(vector: PersonalityVector)
    suspend fun fetchKiezMedals(): List<KiezMedal>
}

// Domain Service Protocols
