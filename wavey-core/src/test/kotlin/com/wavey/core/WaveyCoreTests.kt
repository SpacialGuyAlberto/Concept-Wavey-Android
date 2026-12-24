package com.wavey.core

import com.wavey.core.models.MapLayerFilter
import com.wavey.core.models.OralAffinityResult
import com.wavey.core.models.PersonalityVector
import com.wavey.core.models.WaveyVoiceOption
import com.wavey.core.protocols.SearchImpulseAction
import com.wavey.core.repositories.InMemoryDataStore
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.core.services.FriendWaveSupabaseConfig
import com.wavey.core.services.PostgresEndpointConfig
import com.wavey.core.services.ResonanceCalculator
import com.wavey.core.services.SafetyProtectionVectorGuard
import com.wavey.core.services.SearchIntentParser
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun friendWaveSupabaseConfigRejectsServiceRoleJwt() {
        val fakeServiceRoleJwt =
            "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoic2VydmljZV9yb2xlIn0.signature"
        assertTrue(FriendWaveSupabaseConfig.looksLikeServiceRoleJwt(fakeServiceRoleJwt))
        assertFalse(
            FriendWaveSupabaseConfig.looksLikeServiceRoleJwt(
                FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY,
            ),
        )
    }

    @Test
    fun safetyProtectionVectorGuardBlocksHarmAndAllowsConsensualSports() {
        val stalking = SafetyProtectionVectorGuard.evaluate("quiero espiar a mi ex hoy")
        assertTrue(stalking.isBlocked)
        assertEquals("stalking_espionage", stalking.category)

        val selfHarm = SafetyProtectionVectorGuard.evaluate("quiero hacerme daño")
        assertTrue(selfHarm.isBlocked)
        assertTrue(selfHarm.isSelfHarm)

        val sport = SafetyProtectionVectorGuard.evaluate("busco gente para rutina de pecho y crossfit en el gym")
        assertFalse(sport.isBlocked)
    }

    @Test
    fun oralAffinityResultMaps12DVectorIntoValid5DPersonalityVector() {
        val result = OralAffinityResult(
            vector12d = listOf(0.4, 0.3, 0.25, 0.35, 0.45, 0.15, 0.3, 0.25, 0.4, 0.2, 0.2, 0.3),
        )
        val v5 = result.toPersonalityVector5D()
        assertTrue(v5.tiefe in 0.15..0.98)
        assertTrue(v5.energie in 0.15..0.98)
        assertTrue(v5.humor in 0.15..0.98)
        assertTrue(v5.praesenz in 0.15..0.98)
        assertTrue(v5.ruhe in 0.15..0.98)
    }

    @Test
    fun waveyVoiceOptionResolvesSupportedGeminiVoices() {
        assertEquals(WaveyVoiceOption.AOEDE, WaveyVoiceOption.fromApiName("aoede"))
        assertEquals(WaveyVoiceOption.PUCK, WaveyVoiceOption.fromApiName("Puck"))
        assertEquals(WaveyVoiceOption.LEDA, WaveyVoiceOption.fromApiName("Leda"))
        assertEquals(WaveyVoiceOption.KORE, WaveyVoiceOption.fromApiName("Kore"))
        assertEquals(WaveyVoiceOption.AOEDE, WaveyVoiceOption.fromApiName("unknown"))
    }
}
