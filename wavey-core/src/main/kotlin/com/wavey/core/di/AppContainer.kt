package com.wavey.core.di

import com.wavey.core.protocols.EventRepository
import com.wavey.core.protocols.MeetingRepository
import com.wavey.core.protocols.PersonRepository
import com.wavey.core.protocols.PlaceRepository
import com.wavey.core.protocols.ProfileRepository
import com.wavey.core.protocols.ResonanceCalculating
import com.wavey.core.protocols.SearchIntentParsing
import com.wavey.core.repositories.InMemoryDataStore
import com.wavey.core.repositories.PostgresWaveyRepository
import com.wavey.core.services.PostgresEndpointConfig
import com.wavey.core.services.PostgresPostgRESTClient
import com.wavey.core.services.ResonanceCalculator
import com.wavey.core.services.SearchIntentParser

sealed interface DatabaseBackendMode {
    data object InMemory : DatabaseBackendMode
    data class LocalPostgres(val config: PostgresEndpointConfig = PostgresEndpointConfig.localPostgres) : DatabaseBackendMode
    data class Supabase(val projectUrl: String, val anonKey: String) : DatabaseBackendMode
}

class WaveyAppContainer(mode: DatabaseBackendMode = DatabaseBackendMode.InMemory) {
    val personRepository: PersonRepository
    val placeRepository: PlaceRepository
    val eventRepository: EventRepository
    val meetingRepository: MeetingRepository
    val profileRepository: ProfileRepository
    val resonanceCalculator: ResonanceCalculating = ResonanceCalculator()
    val searchIntentParser: SearchIntentParsing = SearchIntentParser()

    init {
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
                    projectUrl = mode.projectUrl,
                    anonKey = mode.anonKey,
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
