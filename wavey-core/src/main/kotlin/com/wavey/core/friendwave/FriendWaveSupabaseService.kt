package com.wavey.core.friendwave

import com.wavey.core.discovery.Person
import com.wavey.core.map.MapPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class FriendWaveSupabaseService(
    private val config: FriendWaveSupabaseConfig,
    private val authService: SupabaseAuthProviding,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : FriendWaveIntelligenceProviding {

    override suspend fun completeOralAffinityTest(
        turns: List<OralAffinityTurn>,
        language: String,
    ): OralAffinityResult = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("language", language)
            put("save_to_db", authService.activeAccessToken != null)
            put(
                "turns",
                buildJsonArray {
                    turns.forEach { t ->
                        add(
                            buildJsonObject {
                                put("question_id", t.questionId)
                                put("question", t.question)
                                put("transcript", t.transcript)
                            },
                        )
                    }
                },
            )
        }.toString()

        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(OralAffinityResult.serializer(), raw)
        }.getOrElse {
            buildLocalOralFallback(turns)
        }
    }

    override suspend fun askSocialAssistant(
        prompt: String,
        language: String,
        latitude: Double,
        longitude: Double,
        city: String,
    ): SocialAssistantResult = withContext(Dispatchers.IO) {
        val localVerdict = SafetyProtectionVectorGuard.evaluate(prompt, language)
        if (localVerdict.isBlocked) {
            return@withContext SocialAssistantResult(
                ok = true,
                safetyBlocked = true,
                safetyCategory = localVerdict.category,
                isSelfHarm = localVerdict.isSelfHarm,
                tool = "safety_shield_blocked",
                spokenReply = localVerdict.message,
            )
        }

        val payload = buildJsonObject {
            put("action", "social_assistant")
            put("prompt", prompt)
            put("language", language)
            put("user_lat", latitude)
            put("user_lng", longitude)
            put("city", city)
        }.toString()

        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(SocialAssistantResult.serializer(), raw)
        }.getOrElse {
            SocialAssistantResult(
                ok = true,
                safetyBlocked = false,
                tool = "find_people_for_activity",
                spokenReply = "Vector local sintonizado para \"$prompt\". Inicia sesión en Supabase Friend-Wave para activar el motor Gemini 12D en vivo.",
                intentBadge = "✦ Modo Local",
                groupCohesionPct = 91,
            )
        }
    }

    override suspend fun askMapConcierge(
        query: String,
        spots: List<MapPlace>,
        friends: List<Person>,
        language: String,
    ): MapConciergeResult = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("action", "map_concierge")
            put("query", query)
            put("language", language)
            put(
                "spots",
                buildJsonArray {
                    spots.take(12).forEach { spot ->
                        add(
                            buildJsonObject {
                                put("id", spot.id)
                                put("name", spot.name)
                                put("category", spot.typeLabel)
                                put("distance_m", 400)
                                put("description", spot.area)
                            },
                        )
                    }
                },
            )
            put(
                "friends",
                buildJsonArray {
                    friends.take(8).forEach { person ->
                        add(
                            buildJsonObject {
                                put("id", person.id)
                                put("name", person.name)
                                put("distance_m", person.distanceMeters)
                            },
                        )
                    }
                },
            )
        }.toString()

        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(MapConciergeResult.serializer(), raw)
        }.getOrElse {
            MapConciergeResult(
                ok = true,
                provider = "local_fallback",
                spokenReply = "Explora los spots y amigos cercanos en un radio libre de 5.0 km.",
                highlightedSpotIds = spots.take(2).map { it.id },
                highlightedFriendIds = friends.take(2).map { it.id },
                waveMood = "deep_harmony",
            )
        }
    }

    override suspend fun joinEvent(eventId: String): Boolean = withContext(Dispatchers.IO) {
        val payload = buildJsonObject { put("event_id", eventId) }.toString()
        runCatching {
            invokeEdgeFunction("join-event", payload)
            true
        }.getOrDefault(false)
    }

    override suspend fun searchPlaces(query: String, latitude: Double, longitude: Double): String =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("query", query)
                put("lat", latitude)
                put("lon", longitude)
            }.toString()
            runCatching { invokeEdgeFunction("search-places", payload) }.getOrDefault("{}")
        }

    override suspend fun syncVisibilitySettings(settings: VisibilitySettings): Boolean =
        withContext(Dispatchers.IO) {
            val body = buildJsonObject {
                put("visibility_radius_meters", (settings.radiusKm.coerceIn(0.5, 5.0) * 1000).toInt())
                put("is_invisible", settings.isInvisible)
                put("is_live_now", settings.isLiveNow)
            }.toString()
            patchProfileVisibility(config, authService, body)
        }

    override suspend fun synthesizeSpeech(
        text: String,
        voice: String,
        language: String,
    ): TtsAudioResult = withContext(Dispatchers.IO) {
        val clean = text.trim().take(600)
        if (clean.isEmpty()) return@withContext TtsAudioResult(ok = false, fallbackLocalTts = true)
        val payload = buildJsonObject {
            put("action", "tts_question")
            put("text", clean)
            put("voice", voice)
            put("language", language)
        }.toString()
        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(TtsAudioResult.serializer(), raw)
        }.getOrElse {
            TtsAudioResult(ok = false, voice = voice, fallbackLocalTts = true)
        }
    }

    override suspend fun transcribeTurn(
        questionText: String,
        fallbackTranscript: String,
        audioBase64: String?,
        mimeType: String,
        language: String,
    ): TranscribeTurnResult = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("action", "transcribe_turn")
            put("question_text", questionText.take(300))
            put("fallback_transcript", fallbackTranscript.take(1000))
            put("language", language)
            if (!audioBase64.isNullOrBlank()) {
                put("audio_base64", audioBase64)
                put("mime_type", mimeType)
            }
        }.toString()
        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(TranscribeTurnResult.serializer(), raw)
        }.getOrElse {
            val reaction = when (language) {
                "de" -> "Super spannend, danke fürs Teilen!"
                "en" -> "Love that energy, thanks for sharing!"
                else -> "¡Qué buena vibra, me encanta esa respuesta!"
            }
            TranscribeTurnResult(
                ok = true,
                provider = "local_speech",
                transcript = fallbackTranscript,
                hostReaction = reaction,
            )
        }
    }

    override suspend fun syncIntentWave(
        rawText: String,
        mood12d: List<Double>,
        wave6d: List<Double>,
        intentBadge: String,
        latitude: Double,
        longitude: Double,
    ): SyncIntentWaveResult = withContext(Dispatchers.IO) {
        val safety = SafetyProtectionVectorGuard.evaluate(rawText)
        if (safety.isBlocked) {
            return@withContext SyncIntentWaveResult(
                ok = false,
                safetyBlocked = true,
                safetyCategory = safety.category,
                isSelfHarm = safety.isSelfHarm,
                summary = safety.message,
            )
        }
        val payload = buildJsonObject {
            put("action", "sync_intent_wave")
            put("raw_text", rawText.take(240))
            put("intent_badge", intentBadge.take(48))
            put("user_lat", latitude)
            put("user_lng", longitude)
            put("mood_12d", buildJsonArray { mood12d.take(12).forEach { add(JsonPrimitive(it)) } })
            put("wave_6d", buildJsonArray { wave6d.take(6).forEach { add(JsonPrimitive(it)) } })
        }.toString()
        runCatching {
            val raw = invokeEdgeFunction("oral-affinity-test", payload)
            json.decodeFromString(SyncIntentWaveResult.serializer(), raw)
        }.getOrElse {
            SyncIntentWaveResult(
                ok = true,
                summary = rawText.ifBlank { "MoodVector 12D sincronizado localmente" },
                groupCohesionPct = 91,
            )
        }
    }

    override suspend fun moderateImage(
        imageBase64: String,
        mimeType: String,
        language: String,
    ): ImageModerationResult = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("image_base64", imageBase64)
            put("mime_type", mimeType)
            put("language", language)
        }.toString()
        runCatching {
            val raw = invokeEdgeFunction("moderate-image", payload)
            json.decodeFromString(ImageModerationResult.serializer(), raw)
        }.getOrElse {
            ImageModerationResult(allowed = true, flag = "offline_skipped", reason = "")
        }
    }

    private fun invokeEdgeFunction(functionName: String, jsonBody: String): String =
        invokeFriendWaveEdgeFunction(config, authService, functionName, jsonBody)

    private fun buildLocalOralFallback(turns: List<OralAffinityTurn>): OralAffinityResult =
        buildLocalOralAffinityFallback(turns)
}
