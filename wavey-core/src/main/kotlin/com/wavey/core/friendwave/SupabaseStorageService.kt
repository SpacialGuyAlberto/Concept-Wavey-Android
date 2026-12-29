package com.wavey.core.friendwave

import com.wavey.core.data.DatabaseClientError
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface AvatarStorageProviding {
    suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
        contentType: String = "image/jpeg",
    ): String
}

/** Uploads user profile photos to Supabase Storage (`avatars/{userId}/avatar_{ts}.jpg`). */
class SupabaseStorageService(
    private val config: FriendWaveSupabaseConfig,
    private val authService: SupabaseAuthProviding,
) : AvatarStorageProviding {

    override suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
        contentType: String,
    ): String = withContext(Dispatchers.IO) {
        val token = authService.activeAccessToken
            ?: throw DatabaseClientError.HttpError(401, "Bitte melde dich an, um ein Profilbild hochzuladen.")
        if (bytes.isEmpty()) {
            throw DatabaseClientError.HttpError(400, "Die ausgewählte Bilddatei ist leer.")
        }
        if (bytes.size > MAX_AVATAR_BYTES) {
            throw DatabaseClientError.HttpError(413, "Das Bild ist zu groß (maximal 5 MB).")
        }

        val cleanUserId = userId.trim()
        val ext = when {
            contentType.contains("png", ignoreCase = true) -> "png"
            contentType.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val objectPath = "$cleanUserId/avatar_${System.currentTimeMillis()}.$ext"
        val base = config.projectUrl.trimEnd('/')
        val url = URL("$base/storage/v1/object/$AVATARS_BUCKET/$objectPath")

        val conn = (url.openConnection() as? HttpURLConnection)
            ?: throw DatabaseClientError.InvalidResponse
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 8000
            conn.readTimeout = 15000
            conn.setRequestProperty("apikey", config.apiKey)
            conn.setRequestProperty("Authorization", "Bearer $token")
            conn.setRequestProperty("Content-Type", contentType)
            conn.setRequestProperty("x-upsert", "true")
            conn.setRequestProperty("cache-control", "max-age=3600")
            conn.doOutput = true
            conn.outputStream.use { it.write(bytes) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw DatabaseClientError.HttpError(
                    statusCode = code,
                    body = body.ifBlank { "Profilbild-Upload fehlgeschlagen (HTTP $code)." },
                )
            }
            "$base/storage/v1/object/public/$AVATARS_BUCKET/$objectPath"
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        const val AVATARS_BUCKET = "avatars"
        const val MAX_AVATAR_BYTES = 5 * 1024 * 1024
    }
}
