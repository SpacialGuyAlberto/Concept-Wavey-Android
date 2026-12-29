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

@Serializable
private data class AuthErrorDto(
    val msg: String? = null,
    val message: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
    @SerialName("error_code") val errorCode: String? = null,
)

class SupabaseAuthService(
    private val config: FriendWaveSupabaseConfig,
) : SupabaseAuthProviding {
    private val json: Json = Json { ignoreUnknownKeys = true }
    @Volatile
    private var _session: SupabaseSession? = null

    override val currentSession: SupabaseSession?
        get() = _session

    override val activeAccessToken: String?
        get() = _session?.accessToken

    override suspend fun signInWithPassword(email: String, password: String): SupabaseSession =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim()
            val payload = buildJsonObject {
                put("email", cleanEmail)
                put("password", password)
            }.toString()
            val response = requestAuth("token?grant_type=password", payload)
            parseSession(response, fallbackEmail = cleanEmail).also { _session = it }
        }

    override suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        age: Int,
        privacyAcceptedAtIso: String?,
    ): SupabaseSession =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim()
            val payload = buildJsonObject {
                put("email", cleanEmail)
                put("password", password)
                put(
                    "data",
                    buildJsonObject {
                        put("full_name", fullName.trim())
                        put("age", age.coerceIn(18, 99))
                        put("is_adult_verified", age >= 18)
                        if (!privacyAcceptedAtIso.isNullOrBlank()) {
                            put("privacy_accepted_at", privacyAcceptedAtIso)
                        }
                    },
                )
            }.toString()
            val response = requestAuth("signup", payload)
            parseSession(response, fallbackEmail = cleanEmail).also { _session = it }
        }

    override suspend fun resetPasswordForEmail(email: String) = withContext(Dispatchers.IO) {
        val payload = buildJsonObject {
            put("email", email.trim())
        }.toString()
        requestAuth("recover", payload)
        Unit
    }

    override suspend fun signInAnonymously(): SupabaseSession =
        withContext(Dispatchers.IO) {
            val response = requestAuth("signup", "{}")
            parseSession(response, fallbackEmail = "guest@wavey.app", forceAnonymous = true)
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

    override suspend fun deleteAccount() = withContext(Dispatchers.IO) {
        val token = _session?.accessToken
            ?: throw DatabaseClientError.HttpError(401, "Bitte melde dich zuerst an, um dein Konto zu löschen.")
        val base = config.projectUrl.trimEnd('/')
        val url = URL("$base/functions/v1/delete-account")
        val conn = (url.openConnection() as? HttpURLConnection)
            ?: throw DatabaseClientError.InvalidResponse
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 15000
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("apikey", config.apiKey)
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.doOutput = true
            conn.outputStream.use { it.write("{}".toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw DatabaseClientError.HttpError(code, friendlyAuthError(body, code))
            }
        } finally {
            conn.disconnect()
        }
        // Clear local session immediately after server-side deletion
        _session = null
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
                statusCode = EMAIL_CONFIRMATION_REQUIRED_CODE,
                body = "Konto erstellt! Bitte bestätige deine E-Mail-Adresse und melde dich danach an.",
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
                throw DatabaseClientError.HttpError(code, friendlyAuthError(body, code))
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    private fun friendlyAuthError(rawBody: String, statusCode: Int): String {
        val dto = runCatching { json.decodeFromString(AuthErrorDto.serializer(), rawBody) }.getOrNull()
        val raw = (dto?.msg ?: dto?.errorDescription ?: dto?.message ?: rawBody).trim()
        val lower = raw.lowercase()
        val code = dto?.errorCode?.lowercase().orEmpty()
        return when {
            code == "invalid_credentials" || lower.contains("invalid login credentials") ->
                "E-Mail-Adresse oder Passwort ist falsch."
            code == "email_not_confirmed" || lower.contains("email not confirmed") ->
                "Bitte bestätige zuerst deine E-Mail-Adresse über den Link in deinem Postfach."
            code == "user_already_exists" || lower.contains("already registered") ->
                "Für diese E-Mail-Adresse existiert bereits ein Konto."
            code == "over_email_send_rate_limit" || statusCode == 429 ->
                "Zu viele Anfragen. Bitte warte einen Moment und versuche es erneut."
            raw.isNotBlank() -> raw
            else -> "Authentifizierung fehlgeschlagen (HTTP $statusCode)."
        }
    }

    companion object {
        const val EMAIL_CONFIRMATION_REQUIRED_CODE = 202
    }
}
