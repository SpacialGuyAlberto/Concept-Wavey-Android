package com.wavey.core.discovery

// Interface Segregation (ISP) & Dependency Inversion (DIP)
// Each repository handles a single aggregate so ViewModels depend only on
// the minimal contract they need. Both local PostgreSQL (via PostgREST)
// and future Supabase adapters conform to these exact interfaces.

interface PersonRepository {
    suspend fun fetchPeople(): List<Person>
    suspend fun fetchIdentityVerifications(): Map<String, IdentityVerification>
    suspend fun incrementVideoVerification(profileIds: List<String>): Map<String, IdentityVerification>
    suspend fun fetchPersonalityVectors(): Map<String, PersonalityVector>
    suspend fun savePersonalityVector(vector: PersonalityVector, profileId: String)
}

interface ResonanceCalculating {
    fun resonancePercentage(person: Person, activeWaveTags: List<String>): Int
    fun synthesizePortrait(vector: PersonalityVector, customNote: String = ""): String
}
