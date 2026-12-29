package com.wavey.core.friendwave

import com.wavey.core.discovery.Person
import com.wavey.core.map.MapPlace

interface SupabaseAuthProviding {
    val currentSession: SupabaseSession?
    val activeAccessToken: String?
    suspend fun signInWithPassword(email: String, password: String): SupabaseSession
    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        age: Int = 18,
        privacyAcceptedAtIso: String? = null,
    ): SupabaseSession
    suspend fun resetPasswordForEmail(email: String)
    suspend fun signInAnonymously(): SupabaseSession
    suspend fun signOut()
    suspend fun deleteAccount()
}

interface FriendWaveIntelligenceProviding {
    suspend fun completeOralAffinityTest(
        turns: List<OralAffinityTurn>,
        language: String = "es",
    ): OralAffinityResult

    suspend fun askSocialAssistant(
        prompt: String,
        language: String = "es",
        latitude: Double = 49.4598,
        longitude: Double = 10.9710,
        city: String = "Nürnberg",
    ): SocialAssistantResult

    suspend fun askMapConcierge(
        query: String,
        spots: List<MapPlace>,
        friends: List<Person>,
        language: String = "es",
    ): MapConciergeResult

    suspend fun joinEvent(eventId: String): Boolean
    suspend fun searchPlaces(query: String, latitude: Double, longitude: Double): String
    suspend fun syncVisibilitySettings(settings: VisibilitySettings): Boolean

    suspend fun synthesizeSpeech(
        text: String,
        voice: String = "Aoede",
        language: String = "es",
    ): TtsAudioResult

    suspend fun transcribeTurn(
        questionText: String,
        fallbackTranscript: String,
        audioBase64: String? = null,
        mimeType: String = "audio/wav",
        language: String = "es",
    ): TranscribeTurnResult

    suspend fun syncIntentWave(
        rawText: String,
        mood12d: List<Double> = List(12) { 70.0 },
        wave6d: List<Double> = List(6) { 0.7 },
        intentBadge: String = "",
        latitude: Double = 49.4598,
        longitude: Double = 10.9710,
    ): SyncIntentWaveResult

    suspend fun moderateImage(
        imageBase64: String,
        mimeType: String = "image/jpeg",
        language: String = "es",
    ): ImageModerationResult
}
