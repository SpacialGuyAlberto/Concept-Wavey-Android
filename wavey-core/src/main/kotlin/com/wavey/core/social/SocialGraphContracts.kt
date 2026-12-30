package com.wavey.core.social

interface FriendshipRepository {
    suspend fun fetchFriendships(): List<Friendship>
    suspend fun sendWave(targetProfileId: String): Friendship
    suspend fun respondWave(friendshipId: String, decision: FriendshipStatus): Friendship
    suspend fun removeFriendship(friendshipId: String)
}

interface QrInviteRepository {
    suspend fun createQrInviteToken(ttlHours: Int = 72, maxUses: Int = 5): FriendInviteToken
    suspend fun redeemQrInvite(token: String): Friendship
}

interface SafetyRepository {
    suspend fun fetchBlockedProfileIds(): Set<String>
    suspend fun blockUser(targetProfileId: String)
    suspend fun unblockUser(targetProfileId: String)
    suspend fun reportTarget(
        targetType: ReportTargetType,
        targetId: String,
        reportedProfileId: String?,
        reason: ReportReason,
        details: String,
    )
}

/**
 * Contrato unificado inyectado en SocialGraphViewModel y AppContainer.
 * Cualquier consumidor que solo necesite una parte (ej. ReportSheet -> SafetyRepository)
 * puede recibir la sub-interfaz sin conocer las demás.
 */
interface SocialGraphRepository : FriendshipRepository, QrInviteRepository, SafetyRepository