package com.wavey.core.friendwave

import com.wavey.core.data.DatabaseClientError
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.sqrt

internal fun invokeFriendWaveEdgeFunction(
    config: FriendWaveSupabaseConfig,
    authService: SupabaseAuthProviding,
    functionName: String,
    jsonBody: String,
): String {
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

internal fun buildLocalOralAffinityFallback(turns: List<OralAffinityTurn>): OralAffinityResult {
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

internal fun patchProfileVisibility(
    config: FriendWaveSupabaseConfig,
    authService: SupabaseAuthProviding,
    bodyJson: String,
): Boolean {
    val token = authService.activeAccessToken ?: return false
    val userId = authService.currentSession?.userId?.takeIf { it.isNotBlank() } ?: return false
    val base = config.projectUrl.trimEnd('/')
    val url = URL("$base/rest/v1/profiles?id=eq.$userId")
    return runCatching {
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
            conn.outputStream.use { it.write(bodyJson.toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(false)
}
