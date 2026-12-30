package com.wavey.core.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json

// PostgreSQL (PostgREST) & Supabase-Ready HTTP Client
// Local Postgres uses PostgREST at http://10.0.2.2:3000 (Android emulator) or http://127.0.0.1:3000.
// Switching to Supabase later only requires supplying your Supabase project URL
// (https://<project-ref>.supabase.co/rest/v1) and anon/service API key.

data class PostgresEndpointConfig(
    val baseUrl: String,
    val apiKey: String? = null,
    val bearerToken: String? = null,
    val accessTokenProvider: (() -> String?)? = null,
) {
    companion object {
        val localPostgres = PostgresEndpointConfig(baseUrl = "http://127.0.0.1:3000")
        val emulatorLocalPostgres = PostgresEndpointConfig(baseUrl = "http://10.0.2.2:3000")

        fun supabase(
            projectUrl: String,
            anonKey: String,
            accessToken: String? = null,
            accessTokenProvider: (() -> String?)? = null,
        ): PostgresEndpointConfig {
            val cleanBase = projectUrl.trimEnd('/')
            return PostgresEndpointConfig(
                baseUrl = "$cleanBase/rest/v1",
                apiKey = anonKey,
                bearerToken = accessToken ?: anonKey,
                accessTokenProvider = accessTokenProvider,
            )
        }
    }
}

sealed class DatabaseClientError(override val message: String) : Exception(message) {
    data object InvalidResponse : DatabaseClientError("Ungültige Antwort von der PostgreSQL-API.")
    data class HttpError(val statusCode: Int, val body: String) :
        DatabaseClientError("PostgreSQL HTTP $statusCode: $body")
}

interface PostgRESTTransport {
    suspend fun <T> get(
        path: String,
        query: List<Pair<String, String>> = emptyList(),
        deserializer: DeserializationStrategy<T>,
    ): T

    suspend fun <Body, Response> post(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
    ): Response

    suspend fun <Body> postMinimal(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
    )

    suspend fun <Body, Response> upsert(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
        onConflict: String? = null,
    ): Response

    suspend fun <Body> patch(
        path: String,
        query: List<Pair<String, String>>,
        body: Body,
        serializer: SerializationStrategy<Body>,
    )

    suspend fun delete(
        path: String,
        query: List<Pair<String, String>>,
    )

    suspend fun <Body, Response> rpc(
        functionName: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
    ): Response

    suspend fun <Body> rpcVoid(
        functionName: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
    )
}

class PostgresPostgRESTClient(
    private val config: PostgresEndpointConfig,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
) : PostgRESTTransport {

    override suspend fun <T> get(
        path: String,
        query: List<Pair<String, String>>,
        deserializer: DeserializationStrategy<T>,
    ): T = withContext(Dispatchers.IO) {
        val conn = openConnection(path, "GET", query)
        try {
            val responseText = readValidatedResponse(conn)
            json.decodeFromString(deserializer, responseText)
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun <Body, Response> post(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
    ): Response = withContext(Dispatchers.IO) {
        val conn = openConnection(path, "POST", emptyList())
        try {
            conn.setRequestProperty("Prefer", "return=representation")
            conn.doOutput = true
            val payload = json.encodeToString(serializer, body)
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val responseText = readValidatedResponse(conn)
            json.decodeFromString(deserializer, responseText)
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun <Body> postMinimal(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
    ) = withContext(Dispatchers.IO) {
        val conn = openConnection(path, "POST", emptyList())
        try {
            conn.setRequestProperty("Prefer", "return=minimal")
            conn.doOutput = true
            val payload = json.encodeToString(serializer, body)
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            readValidatedResponse(conn)
            Unit
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun <Body, Response> upsert(
        path: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
        onConflict: String?,
    ): Response = withContext(Dispatchers.IO) {
        val query = if (onConflict.isNullOrBlank()) emptyList() else listOf("on_conflict" to onConflict)
        val conn = openConnection(path, "POST", query)
        try {
            conn.setRequestProperty("Prefer", "resolution=merge-duplicates,return=representation")
            conn.doOutput = true
            val payload = json.encodeToString(serializer, body)
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val responseText = readValidatedResponse(conn)
            json.decodeFromString(deserializer, responseText)
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun <Body> patch(
        path: String,
        query: List<Pair<String, String>>,
        body: Body,
        serializer: SerializationStrategy<Body>,
    ) = withContext(Dispatchers.IO) {
        val conn = openConnection(path, "PATCH", query)
        try {
            conn.setRequestProperty("Prefer", "return=minimal")
            conn.doOutput = true
            val payload = json.encodeToString(serializer, body)
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            readValidatedResponse(conn)
            Unit
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun delete(
        path: String,
        query: List<Pair<String, String>>,
    ) = withContext(Dispatchers.IO) {
        val conn = openConnection(path, "DELETE", query)
        try {
            conn.setRequestProperty("Prefer", "return=minimal")
            readValidatedResponse(conn)
            Unit
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun <Body, Response> rpc(
        functionName: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
        deserializer: DeserializationStrategy<Response>,
    ): Response = post(
        path = "rpc/${functionName.trimStart('/')}",
        body = body,
        serializer = serializer,
        deserializer = deserializer,
    )

    override suspend fun <Body> rpcVoid(
        functionName: String,
        body: Body,
        serializer: SerializationStrategy<Body>,
    ) = postMinimal(
        path = "rpc/${functionName.trimStart('/')}",
        body = body,
        serializer = serializer,
    )

    private fun openConnection(
        path: String,
        method: String,
        query: List<Pair<String, String>>,
    ): HttpURLConnection {
        val base = config.baseUrl.trimEnd('/')
        val cleanPath = path.trimStart('/')
        val queryString = if (query.isEmpty()) {
            ""
        } else {
            query.joinToString("&", prefix = "?") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }
        }
        val url = URL("$base/$cleanPath$queryString")
        val conn = (url.openConnection() as? HttpURLConnection)
            ?: throw DatabaseClientError.InvalidResponse
        conn.requestMethod = method
        conn.connectTimeout = 5000
        conn.readTimeout = 8000
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/json")
        config.apiKey?.let { conn.setRequestProperty("apikey", it) }
        val activeBearer = config.accessTokenProvider?.invoke() ?: config.bearerToken
        activeBearer?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
        return conn
    }

    private fun readValidatedResponse(conn: HttpURLConnection): String {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        if (code !in 200..299) {
            throw DatabaseClientError.HttpError(statusCode = code, body = body)
        }
        return body
    }
}
