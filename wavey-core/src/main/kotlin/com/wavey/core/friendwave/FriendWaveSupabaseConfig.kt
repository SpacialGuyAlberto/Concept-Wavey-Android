package com.wavey.core.friendwave

import java.util.Base64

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
