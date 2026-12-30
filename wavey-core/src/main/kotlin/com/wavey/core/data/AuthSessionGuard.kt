package com.wavey.core.data

import com.wavey.core.friendwave.SupabaseAuthProviding

/**
 * Devuelve el `auth.uid()` de la sesión activa o `null` si está en modo invitado.
 * Útil en lecturas (`GET`) donde en modo invitado devolvemos lista/conjunto vacío.
 */
fun SupabaseAuthProviding?.currentUserIdOrNull(): String? =
    this?.currentSession?.userId?.takeIf { it.isNotBlank() }

/**
 * Exige una sesión autenticada y devuelve el `auth.uid()` listo para usar.
 * Si no hay sesión activa lanza `DatabaseClientError.HttpError(401, message)`.
 */
fun SupabaseAuthProviding?.requireUserId(
    message: String = "Bitte melde dich zuerst an.",
): String = currentUserIdOrNull()
    ?: throw DatabaseClientError.HttpError(statusCode = 401, body = message)

/**
 * Exige un JWT activo (útil para llamadas manuales a Storage o Edge Functions).
 */
fun SupabaseAuthProviding?.requireAccessToken(
    message: String = "Bitte melde dich zuerst an.",
): String = this?.activeAccessToken?.takeIf { it.isNotBlank() }
    ?: throw DatabaseClientError.HttpError(statusCode = 401, body = message)