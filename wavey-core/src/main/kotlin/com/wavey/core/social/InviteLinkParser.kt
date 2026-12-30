package com.wavey.core.social

import java.net.URI

/**
 * Parser puro (JVM-safe, sin android.net.Uri) para enlaces y códigos QR de invitación Wavey.
 *
 * Formatos válidos:
 * - https://wavey.app/invite/<token>
 * - https://www.wavey.app/invite/<token>
 * - wavey://invite/<token>
 * - <token> directo (12..64 caracteres URL-safe)
 *
 * Rechaza cualquier otro dominio para prevenir QR maliciosos / phishing.
 */
object InviteLinkParser {
    private val allowedHosts = setOf("wavey.app", "www.wavey.app")
    private val tokenRegex = Regex("^[A-Za-z0-9_-]{12,64}$")

    fun extractToken(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        // 1. Token directo sin esquema
        if (tokenRegex.matches(trimmed)) {
            return trimmed
        }

        // 2. URI (wavey://invite/<token> o https://wavey.app/invite/<token>)
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        val host = uri.host?.lowercase() ?: return null
        val segments = uri.path
            .orEmpty()
            .split('/')
            .filter { it.isNotBlank() }

        val candidate = when (scheme) {
            "wavey" -> {
                if (host == "invite") segments.firstOrNull() else null
            }
            "https", "http" -> {
                if (host in allowedHosts && segments.size >= 2 && segments[0].equals("invite", ignoreCase = true)) {
                    segments[1]
                } else {
                    null
                }
            }
            else -> null
        }

        return candidate?.takeIf { tokenRegex.matches(it) }
    }

    fun buildInviteUrl(token: String): String = "https://wavey.app/invite/$token"

    fun buildDeepLink(token: String): String = "wavey://invite/$token"
}
