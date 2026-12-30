package com.wavey.core.data

import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.social.FriendInviteToken
import com.wavey.core.social.Friendship
import com.wavey.core.social.FriendshipOrigin
import com.wavey.core.social.FriendshipStatus
import com.wavey.core.social.ReportReason
import com.wavey.core.social.ReportTargetType
import com.wavey.core.social.SocialGraphRepository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer


/**
 * DTO de red que refleja las columnas snake_case de la tabla `public.friendships`.
 * (Cuando crezca, puedes mover todos los DTOs de Social Graph a `SocialGraphRowDtos.kt`.)
 */
@Serializable
internal data class FriendshipRow(
    val id: String,
    @SerialName("requester_auth_id") val requesterAuthId: String,
    @SerialName("addressee_auth_id") val addresseeAuthId: String,
    @SerialName("requester_profile_id") val requesterProfileId: String,
    @SerialName("addressee_profile_id") val addresseeProfileId: String,
    val status: String,
    val origin: String = "wave",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
internal data class SendWaveParams(
    @SerialName("p_target_profile_id") val targetProfileId: String,
)


//(friendshipId: String, decision: FriendshipStatus)
@Serializable
internal data class RespondWaveParams(
    @SerialName("p_friendship_id") val friendshipId: String,
    @SerialName("p_decision") val FriendshipStatus: String,
)

@Serializable
internal data class RemoveFriendshipId(
    @SerialName("p_friendship_id") val friendshipId: String
)

@Serializable
internal data class CreateQrParams(
    @SerialName("p_ttl_hours") val ttlHours: Int,
    @SerialName("p_max_uses") val maxUses: Int,
)

@Serializable
internal data class InviteTokenRow(
    val token: String,
    @SerialName("inviter_profile_id") val inviterProfileId: String,
    @SerialName("max_uses") val maxUses: Int = 5,
    @SerialName("uses_count") val usesCount: Int = 0,
    @SerialName("expires_at") val expiresAt: String = "",
)

@Serializable
internal data class RedeemQrParams(
    @SerialName("p_token") val token: String,
)

@Serializable
internal data class BlockedProfileRow(
    @SerialName("blocked_profile_id") val blockedProfileId: String,
)

@Serializable
internal data class BlockUserParams(
    @SerialName("p_target_profile_id") val targetProfileId: String,
)

@Serializable
internal data class ReportInsertRow(
    @SerialName("reporter_auth_id") val reporterAuthId: String,
    @SerialName("reported_profile_id") val reportedProfileId: String? = null,
    @SerialName("target_type") val targetType: String,
    @SerialName("target_id") val targetId: String,
    val reason: String,
    val details: String = "",
)

internal fun InviteTokenRow.toDomain(): FriendInviteToken = FriendInviteToken(
    token = token,
    inviterProfileId = inviterProfileId,
    maxUses = maxUses,
    usesCount = usesCount,
    expiresAtIso = expiresAt,
)

internal fun FriendshipRow.toDomain(): Friendship = Friendship(
    id = id,
    requesterAuthId = requesterAuthId,
    addresseeAuthId = addresseeAuthId,
    requesterProfileId = requesterProfileId,
    addresseeProfileId = addresseeProfileId,
    status = FriendshipStatus.fromWire(status),
    origin = FriendshipOrigin.fromWire(origin),
    createdAtIso = createdAt,
    updatedAtIso = updatedAt,
)

/**
 * Implementación concreta sobre Supabase (PostgREST + RPC) de los 3 contratos
 * agrupados en `SocialGraphRepository` (`FriendshipRepository`, `QrInviteRepository`, `SafetyRepository`).
 */
class PostgresSocialGraphRepository(
    private val client: PostgRESTTransport,
    private val authService: SupabaseAuthProviding? = null,
) : SocialGraphRepository {

    // ------------------------------------------------------------------------
    // EJEMPLO COMPLETO: fetchFriendships()
    // ------------------------------------------------------------------------
    override suspend fun fetchFriendships(): List<Friendship> {
        // 1. Si no hay sesión autenticada (ej. modo invitado), no llamamos a Supabase
        authService.currentUserIdOrNull() ?: return emptyList()

        // 2. GET /rest/v1/friendships?select=*&order=updated_at.desc
        //    El JWT viaja automáticamente en el header Authorization del `client`
        //    y la política RLS `friendships_select_participants` garantiza que
        //    Postgres solo devuelva filas donde `requester_auth_id = uid` o `addressee_auth_id = uid`.
        val rows = client.get(
            path = "friendships",
            query = listOf(
                "select" to "*",
                "order" to "updated_at.desc",
            ),
            deserializer = ListSerializer(FriendshipRow.serializer()),
        )

        // 3. Traducimos los DTOs de red (snake_case) a modelos de dominio (`Friendship`)
        return rows.map { it.toDomain() }
    }

    // ------------------------------------------------------------------------
    // Siguientes funciones para implementar tú mismo:
    // ------------------------------------------------------------------------

    override suspend fun sendWave(targetProfileId: String): Friendship {
        // 1. Comprobar que exista una sesión activa (en modo invitado no se puede enviar Welle)
        authService.requireUserId("Bitte melde dich an, um eine Welle zu senden")

        // 2. Armar el DTO serializable con el nombre exacto del parámetro SQL (`p_target_profile_id`)
        val params = SendWaveParams(targetProfileId = targetProfileId)

        // 3. Llamar a la RPC `send_wave` deserializando un único `FriendshipRow`
        val row = client.rpc(
            functionName = "send_wave",
            body = params,
            serializer = SendWaveParams.serializer(),
            deserializer = FriendshipRow.serializer(),
        )

        // 4. Mapear a modelo de dominio y devolverlo al ViewModel
        return row.toDomain()
    }

    // RPC: client.rpc("respond_wave", RespondWaveParams(friendshipId, decision.wireValue), ...)
    // TODO("Implementar llamada RPC respond_wave")
    override suspend fun respondWave(friendshipId: String, decision: FriendshipStatus): Friendship {
        authService.requireUserId("Bitte melde dich an, um auf eine Welle zu antworten.")

        val params = RespondWaveParams(friendshipId = friendshipId, FriendshipStatus = decision.wireValue)

        val row = client.rpc(
            functionName = "respond_wave",
            body = params,
            serializer = RespondWaveParams.serializer(),
            deserializer = FriendshipRow.serializer(),
        )

        return row.toDomain()

    }


    override suspend fun removeFriendship(friendshipId: String) {
        authService.requireUserId("Bitte melde dich an, um eine Verbindung zu lösen.")
        client.delete(
            path = "friendships",
            query = listOf("id" to "eq.$friendshipId"),
        )
    }

    override suspend fun createQrInviteToken(ttlHours: Int, maxUses: Int): FriendInviteToken {
        authService.requireUserId("Bitte melde dich an, um einen QR-Code zu erstellen.")
        val params = CreateQrParams(ttlHours = ttlHours, maxUses = maxUses)
        val row = client.rpc(
            functionName = "create_qr_invite_token",
            body = params,
            serializer = CreateQrParams.serializer(),
            deserializer = InviteTokenRow.serializer(),
        )
        return row.toDomain()
    }

    override suspend fun redeemQrInvite(token: String): Friendship {
        authService.requireUserId("Bitte melde dich an, um einen QR-Code einzulösen.")
        val params = RedeemQrParams(token = token)
        val row = client.rpc(
            functionName = "redeem_qr_invite",
            body = params,
            serializer = RedeemQrParams.serializer(),
            deserializer = FriendshipRow.serializer(),
        )
        return row.toDomain()
    }

    override suspend fun fetchBlockedProfileIds(): Set<String> {
        authService.currentUserIdOrNull() ?: return emptySet()
        val rows = client.get(
            path = "user_blocks",
            query = listOf("select" to "blocked_profile_id"),
            deserializer = ListSerializer(BlockedProfileRow.serializer()),
        )
        return rows.map { it.blockedProfileId }.toSet()
    }

    override suspend fun blockUser(targetProfileId: String) {
        authService.requireUserId("Bitte melde dich an, um Nutzer zu blockieren.")
        client.rpcVoid(
            functionName = "block_user",
            body = BlockUserParams(targetProfileId = targetProfileId),
            serializer = BlockUserParams.serializer(),
        )
    }

    override suspend fun unblockUser(targetProfileId: String) {
        authService.requireUserId("Bitte melde dich an, um die Blockierung aufzuheben.")
        client.delete(
            path = "user_blocks",
            query = listOf("blocked_profile_id" to "eq.$targetProfileId"),
        )
    }

    override suspend fun reportTarget(
        targetType: ReportTargetType,
        targetId: String,
        reportedProfileId: String?,
        reason: ReportReason,
        details: String,
    ) {
        val uid = authService.requireUserId("Bitte melde dich an, um eine Meldung zu senden.")
        client.postMinimal(
            path = "user_reports",
            body = ReportInsertRow(
                reporterAuthId = uid,
                reportedProfileId = reportedProfileId,
                targetType = targetType.wireValue,
                targetId = targetId,
                reason = reason.wireValue,
                details = details.trim().take(1000),
            ),
            serializer = ReportInsertRow.serializer(),
        )
    }
}
