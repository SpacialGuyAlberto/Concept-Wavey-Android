package com.wavey.core.friendwave

import com.wavey.core.data.DatabaseClientError
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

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
