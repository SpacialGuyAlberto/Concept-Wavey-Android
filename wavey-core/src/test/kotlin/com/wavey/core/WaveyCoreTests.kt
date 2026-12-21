package com.wavey.core

import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.PersonalityVector
import com.wavey.core.protocols.SearchImpulseAction
import com.wavey.core.repositories.InMemoryDataStore
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.core.services.PostgresEndpointConfig
import com.wavey.core.services.ResonanceCalculator
import com.wavey.core.services.SearchIntentParser
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WaveyCoreTests {

    @Test
    fun resonanceCalculatorClampsPercentageBetween82And99() {
        val calculator = ResonanceCalculator()
        val maya = SeedPeopleData.people[0] // baseResonance = 96, tags = Coffee, Talks, Design

        val allMatch = calculator.resonancePercentage(maya, listOf("Coffee", "Talks", "Design"))
        assertEquals(98, allMatch)

        val noneMatch = calculator.resonancePercentage(maya, listOf("Outdoors"))
        assertEquals(92, noneMatch)
    }

    @Test
    fun resonanceCalculatorSynthesizesPortraitFrom5AxisVector() {
        val calculator = ResonanceCalculator()
        val vector = PersonalityVector(tiefe = 0.92, energie = 0.40, humor = 0.55, praesenz = 0.88, ruhe = 0.70)
        val portrait = calculator.synthesizePortrait(vector, customNote = "Vinyl")
        assertEquals("Tiefgründig · Hohe Präsenz · Vinyl", portrait)
    }

    @Test
    fun searchIntentParserRoutesImpulsesAccurately() {
        val parser = SearchIntentParser()
        assertEquals(SearchImpulseAction.ShowHint, parser.parse("  "))
        assertEquals(
            SearchImpulseAction.CreateSpontan("Spontan 60 Min. Kaffee"),
            parser.parse("Spontan 60 Min. Kaffee"),
        )
        assertEquals(
            SearchImpulseAction.OpenMapFilter(
                layer = MapLayerFilter.PERKS,
                eventId = "ev-3",
                placeId = "bar-rossi",
                dayOffset = 0,
            ),
            parser.parse("2-für-1 Vorteile zeigen"),
        )
        assertEquals(SearchImpulseAction.OpenMeetings, parser.parse("Zugesagte Treffen & Video"))
        assertEquals(SearchImpulseAction.OpenProfile, parser.parse("Mein Profil"))
    }

    @Test
    fun inMemoryDataStoreIncrementsIdentityVerificationOnVideoCheck() = runTest {
        val store = InMemoryDataStore()
        val before = store.fetchIdentityVerifications()["maya"]?.count ?: 0
        val updated = store.incrementVideoVerification(listOf("maya"))
        val after = updated["maya"]?.count ?: 0
        assertEquals(before + 1, after)
    }

    @Test
    fun postgresEndpointConfigBuildsSupabaseRestUrlCleanly() {
        val config = PostgresEndpointConfig.supabase(
            projectUrl = "https://demo-project.supabase.co",
            anonKey = "anon-key-123",
        )
        assertEquals("https://demo-project.supabase.co/rest/v1", config.baseUrl)
        assertEquals("anon-key-123", config.apiKey)
    }
}
