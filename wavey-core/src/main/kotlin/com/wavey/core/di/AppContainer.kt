package com.wavey.core.di

import com.wavey.core.data.InMemoryDataStore
import com.wavey.core.data.InMemorySocialGraphStore
import com.wavey.core.data.PostgresEndpointConfig
import com.wavey.core.data.PostgresPostgRESTClient
import com.wavey.core.data.PostgresSocialGraphRepository
import com.wavey.core.data.PostgresWaveyRepository
import com.wavey.core.discovery.PersonRepository
import com.wavey.core.discovery.ResonanceCalculating
import com.wavey.core.discovery.ResonanceCalculator
import com.wavey.core.friendwave.AvatarStorageProviding
import com.wavey.core.friendwave.FriendWaveIntelligenceProviding
import com.wavey.core.friendwave.FriendWaveSupabaseConfig
import com.wavey.core.friendwave.FriendWaveSupabaseService
import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.friendwave.SupabaseAuthService
import com.wavey.core.friendwave.SupabaseStorageService
import com.wavey.core.map.EventRepository
import com.wavey.core.map.PlaceRepository
import com.wavey.core.meetings.MeetingRepository
import com.wavey.core.profile.ProfileRepository
import com.wavey.core.social.SocialGraphRepository
import com.wavey.core.search.SearchIntentParser
import com.wavey.core.search.SearchIntentParsing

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
    val socialGraphRepository: SocialGraphRepository

    val avatarStorage: AvatarStorageProviding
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
        avatarStorage = SupabaseStorageService(
            config = supabaseConfig,
            authService = authService,
        )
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
                socialGraphRepository = InMemorySocialGraphStore()
            }
            is DatabaseBackendMode.LocalPostgres -> {
                val client = PostgresPostgRESTClient(config = mode.config)
                val repo = PostgresWaveyRepository(client = client)
                personRepository = repo
                placeRepository = repo
                eventRepository = repo
                meetingRepository = repo
                profileRepository = repo
                socialGraphRepository = PostgresSocialGraphRepository(
                    client = client,
                    authService = authService,
                )
            }
            is DatabaseBackendMode.Supabase -> {
                val config = PostgresEndpointConfig.supabase(
                    projectUrl = supabaseConfig.projectUrl,
                    anonKey = supabaseConfig.apiKey,
                    accessTokenProvider = { authService.activeAccessToken },
                )
                val client = PostgresPostgRESTClient(config = config)
                val repo = PostgresWaveyRepository(
                    client = client,
                    authService = authService,
                    avatarStorage = avatarStorage,
                )
                personRepository = repo
                placeRepository = repo
                eventRepository = repo
                meetingRepository = repo
                profileRepository = repo
                socialGraphRepository = PostgresSocialGraphRepository(
                    client = client,
                    authService = authService,
                )
            }
        }
    }
}
