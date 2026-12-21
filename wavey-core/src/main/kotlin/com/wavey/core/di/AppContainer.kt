package com.wavey.core.di

import com.wavey.core.protocols.EventRepository
import com.wavey.core.protocols.FriendWaveIntelligenceProviding
import com.wavey.core.protocols.MeetingRepository
import com.wavey.core.protocols.PersonRepository
import com.wavey.core.protocols.PlaceRepository
import com.wavey.core.protocols.ProfileRepository
import com.wavey.core.protocols.ResonanceCalculating
import com.wavey.core.protocols.SearchIntentParsing
import com.wavey.core.protocols.SupabaseAuthProviding
import com.wavey.core.repositories.InMemoryDataStore
import com.wavey.core.repositories.PostgresWaveyRepository
import com.wavey.core.services.FriendWaveSupabaseConfig
import com.wavey.core.services.FriendWaveSupabaseService
import com.wavey.core.services.PostgresEndpointConfig
import com.wavey.core.services.PostgresPostgRESTClient
import com.wavey.core.services.ResonanceCalculator
import com.wavey.core.services.SearchIntentParser
import com.wavey.core.services.SupabaseAuthService

sealed interface DatabaseBackendMode {
    data object InMemory : DatabaseBackendMode
    data class LocalPostgres(val config: PostgresEndpointConfig = PostgresEndpointConfig.localPostgres) : DatabaseBackendMode
    data class Supabase(
        val projectUrl: String = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_URL,
        val anonKey: String = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY,
        val isProduction: Boolean = false,
    ) : DatabaseBackendMode
}

class WaveyAppContainer(val mode: DatabaseBackendMode = DatabaseBackendMode.Supabase()) {
    val personRepository: PersonRepository
    val placeRepository: PlaceRepository
    val eventRepository: EventRepository
    val meetingRepository: MeetingRepository
    val profileRepository: ProfileRepository
    val resonanceCalculator: ResonanceCalculating = ResonanceCalculator()
    val searchIntentParser: SearchIntentParsing = SearchIntentParser()
    val supabaseConfig: FriendWaveSupabaseConfig
    val authService: SupabaseAuthProviding
    val friendWaveService: FriendWaveIntelligenceProviding

    init {
        supabaseConfig = when (mode) {
            is DatabaseBackendMode.Supabase -> FriendWaveSupabaseConfig(
                projectUrl = mode.projectUrl,
                apiKey = mode.anonKey,
                isProduction = mode.isProduction,
            )
            else -> FriendWaveSupabaseConfig(
                projectUrl = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_URL,
                apiKey = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY,
                isProduction = false,
            )
        }
        supabaseConfig.validateBootSafety()

        authService = SupabaseAuthService(config = supabaseConfig)
        friendWaveService = FriendWaveSupabaseService(
            config = supabaseConfig,
            authService = authService,
        )

        when (mode) {
            DatabaseBackendMode.InMemory -> {
                val store = InMemoryDataStore()
                personRepository = store
                placeRepository = store
                eventRepository = store
                meetingRepository = store
                profileRepository = store
            }
            is DatabaseBackendMode.LocalPostgres -> {
                val client = PostgresPostgRESTClient(config = mode.config)
                val repo = PostgresWaveyRepository(client = client)
                personRepository = repo
                placeRepository = repo
                eventRepository = repo
                meetingRepository = repo
                profileRepository = repo
            }
            is DatabaseBackendMode.Supabase -> {
                val config = PostgresEndpointConfig.supabase(
                    projectUrl = supabaseConfig.projectUrl,
                    anonKey = supabaseConfig.apiKey,
                    accessTokenProvider = { authService.activeAccessToken },
                )
                val client = PostgresPostgRESTClient(config = config)
                val repo = PostgresWaveyRepository(client = client)
                personRepository = repo
                placeRepository = repo
                eventRepository = repo
                meetingRepository = repo
                profileRepository = repo
            }
        }
    }
}
