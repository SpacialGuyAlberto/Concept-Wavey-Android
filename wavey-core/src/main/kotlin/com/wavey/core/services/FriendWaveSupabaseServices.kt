package com.wavey.core.services

import com.wavey.core.models.ImageModerationResult
import com.wavey.core.models.MapConciergeResult
import com.wavey.core.models.MapPlace
import com.wavey.core.models.OralAffinityResult
import com.wavey.core.models.OralAffinityTurn
import com.wavey.core.models.Person
import com.wavey.core.models.SocialAssistantResult
import com.wavey.core.models.SupabaseSession
import com.wavey.core.models.SyncIntentWaveResult
import com.wavey.core.models.TranscribeTurnResult
import com.wavey.core.models.TtsAudioResult
import com.wavey.core.models.VisibilitySettings
import com.wavey.core.protocols.FriendWaveIntelligenceProviding
import com.wavey.core.protocols.SupabaseAuthProviding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64
import kotlin.math.sqrt

data class FriendWaveSupabaseConfig(
    val projectUrl: String,
    val apiKey: String,
    val isProduction: Boolean = false,
) {
    fun validateBootSafety() {
        require(projectUrl.isNotBlank() && apiKey.isNotBlank()) {
            "FATAL CONFIG ERROR: SUPABASE_URL and SUPABASE_ANON_KEY/PUBLISHABLE_KEY must be set."
        }
        require(!looksLikeServiceRoleJwt(apiKey)) {
            "FATAL SECURITY VIOLATION: service_role key detected in client config! Only anon/publishable keys are allowed."
        }
        if (isProduction) {
            val lower = projectUrl.lowercase()
            require(lower.startsWith("https://")) {
                "FATAL SECURITY GUARD: Production SUPABASE_URL must use HTTPS."
            }
            require(!lower.contains("localhost") && !lower.contains("127.0.0.1") && !lower.contains("10.0.2.2")) {
                "FATAL ENVIRONMENT GUARD: Production build cannot connect to localhost."
            }
        }
    }

    companion object {
        const val FRIEND_WAVE_PROJECT_REF = "ggqgsqbwhichmfcatsra"
        const val DEFAULT_FRIEND_WAVE_URL = "https://ggqgsqbwhichmfcatsra.supabase.co"
        const val DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY = "sb_publishable_hwiztYy0zefb4qLmaR8XDg_Ew3PcOZK"

        fun looksLikeServiceRoleJwt(token: String): Boolean {
            val parts = token.trim().split(".")
            if (parts.size != 3) return false
            return runCatching {
                val payload = String(Base64.getUrlDecoder().decode(parts[1]), Charsets.UTF_8)
                payload.contains("\"role\":\"service_role\"") || payload.contains("\"role\": \"service_role\"")
            }.getOrDefault(false)
        }
    }
}

@Serializable
private data class AuthTokenResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    val user: AuthUserDto? = null,
)

@Serializable
private data class AuthUserDto(
    val id: String = "",
    val email: String? = null,
    @SerialName("is_anonymous") val isAnonymous: Boolean = false,
)

class SupabaseAuthService(
    private val config: FriendWaveSupabaseConfig,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : SupabaseAuthProviding {
    @Volatile
    private var _session: SupabaseSession? = null

    override val currentSession: SupabaseSession?
        get() = _session

    override val activeAccessToken: String?
        get() = _session?.accessToken

    override suspend fun signInWithPassword(email: String, password: String): SupabaseSession =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
            }.toString()
            val response = requestAuth("token?grant_type=password", payload)
            parseSession(response, fallbackEmail = email.trim()).also { _session = it }
        }

    override suspend fun signUp(email: String, password: String, fullName: String): SupabaseSession =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("email", email.trim())
                put("password", password)
                put(
                    "data",
                    buildJsonObject {
                        put("full_name", fullName.trim())
                    },
                )
            }.toString()
            val response = requestAuth("signup", payload)
            parseSession(response, fallbackEmail = email.trim()).also { _session = it }
        }

    override suspend fun signInAnonymously(): SupabaseSession =
        withContext(Dispatchers.IO) {
            val response = requestAuth("signup", "{}")
            parseSession(response, fallbackEmail = "guest@friend-wave.app", forceAnonymous = true)
                .also { _session = it }
        }

    override suspend fun signOut() = withContext(Dispatchers.IO) {
        val token = _session?.accessToken
        _session = null
        if (!token.isNullOrBlank()) {
            runCatching {
                requestAuth("logout", "{}", bearer = token)
            }
        }
        Unit
    }

    private fun parseSession(
        responseBody: String,
        fallbackEmail: String,
        forceAnonymous: Boolean = false,
    ): SupabaseSession {
        val parsed = json.decodeFromString(AuthTokenResponse.serializer(), responseBody)
        val token = parsed.accessToken
            ?: throw DatabaseClientError.HttpError(
                statusCode = 202,
                body = "Cuenta creada. Revisa tu correo para confirmar antes de iniciar sesión.",
            )
        return SupabaseSession(
            accessToken = token,
            refreshToken = parsed.refreshToken.orEmpty(),
            userId = parsed.user?.id.orEmpty(),
            email = parsed.user?.email ?: fallbackEmail,
            isAnonymous = forceAnonymous || (parsed.user?.isAnonymous == true),
        )
    }

    private fun requestAuth(path: String, jsonBody: String, bearer: String? = null): String {
        val base = config.projectUrl.trimEnd('/')
        val url = URL("$base/auth/v1/${path.trimStart('/')}")
        val conn = (url.openConnection() as? HttpURLConnection)
            ?: throw DatabaseClientError.InvalidResponse
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 7000
            conn.readTimeout = 10000
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("apikey", config.apiKey)
            if (!bearer.isNullOrBlank()) {
                conn.setRequestProperty("Authorization", "Bearer $bearer")
            }
            conn.doOutput = true
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw DatabaseClientError.HttpError(code, body)
            }
            body
        } finally {
            conn.disconnect()
        }
    }
}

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
            val token = authService.activeAccessToken ?: return@withContext false
            val userId = authService.currentSession?.userId?.takeIf { it.isNotBlank() } ?: return@withContext false
            val base = config.projectUrl.trimEnd('/')
            val url = URL("$base/rest/v1/profiles?id=eq.$userId")
            val body = buildJsonObject {
                put("visibility_radius_meters", (settings.radiusKm.coerceIn(0.5, 5.0) * 1000).toInt())
                put("is_invisible", settings.isInvisible)
                put("is_live_now", settings.isLiveNow)
            }.toString()
            runCatching {
                val conn = (url.openConnection() as? HttpURLConnection) ?: return@runCatching false
                try {
                    conn.requestMethod = "PATCH"
                    conn.connectTimeout = 5000
                    conn.readTimeout = 8000
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("Prefer", "return=minimal")
                    conn.setRequestProperty("apikey", config.apiKey)
                    conn.setRequestProperty("Authorization", "Bearer $token")
                    conn.doOutput = true
                    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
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

    private fun invokeEdgeFunction(functionName: String, jsonBody: String): String {
        val base = config.projectUrl.trimEnd('/')
        val url = URL("$base/functions/v1/$functionName")
        val conn = (url.openConnection() as? HttpURLConnection)
            ?: throw DatabaseClientError.InvalidResponse
        return try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 20000
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("apikey", config.apiKey)
            val bearer = authService.activeAccessToken ?: config.apiKey
            conn.setRequestProperty("Authorization", "Bearer $bearer")
            conn.doOutput = true
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw DatabaseClientError.HttpError(code, body)
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    private fun buildLocalOralFallback(turns: List<OralAffinityTurn>): OralAffinityResult {
        val combined = turns.joinToString(" ") { it.transcript }.lowercase()
        val raw = doubleArrayOf(
            if (Regex("café|kaffee|hablar|gente|social|amigos").containsMatchIn(combined)) 0.85 else 0.55,
            if (Regex("humor|risa|liger|broma|divert").containsMatchIn(combined)) 0.82 else 0.58,
            if (Regex("parque|bici|sender|montaña|aire libre|boulder|deporte").containsMatchIn(combined)) 0.84 else 0.45,
            if (Regex("arte|música|concierto|diseño|cine|creativ").containsMatchIn(combined)) 0.86 else 0.52,
            if (Regex("filosof|libro|proyecto|idea|curios|aprender").containsMatchIn(combined)) 0.88 else 0.56,
            if (Regex("noche|bar|fiesta|concierto|club|copas").containsMatchIn(combined)) 0.72 else 0.35,
            if (Regex("gym|correr|yoga|tranquil|bienestar|deporte").containsMatchIn(combined)) 0.78 else 0.50,
            if (Regex("improvis|espont|hoy|ahora").containsMatchIn(combined)) 0.83 else 0.52,
            if (Regex("empat|apoyo|honest|auténtic|escuch").containsMatchIn(combined)) 0.90 else 0.65,
            if (Regex("grupo|mesa|equipo|comunidad").containsMatchIn(combined)) 0.76 else 0.50,
            if (Regex("tech|código|juego|geek|ia|startup").containsMatchIn(combined)) 0.80 else 0.44,
            if (Regex("comida|tapas|café|cena|viaj|tacos|ramen").containsMatchIn(combined)) 0.85 else 0.55,
        )
        val norm = sqrt(raw.sumOf { it * it }).coerceAtLeast(1e-6)
        val normalized = raw.map { it / norm }
        return OralAffinityResult(
            ok = true,
            provider = "local_semantic_fallback",
            archetype = "Explorador de Resonancia",
            summary = "Tu entrevista oral refleja una mezcla equilibrada de autenticidad, curiosidad y apertura a planes reales en tu barrio.",
            traits = listOf("Auténtico", "Curioso", "Cercano", "Creativo"),
            suggestedInterests = listOf("Specialty Coffee", "Live Music", "Walk & Talk", "Design"),
            vector12d = normalized,
        )
    }
}
