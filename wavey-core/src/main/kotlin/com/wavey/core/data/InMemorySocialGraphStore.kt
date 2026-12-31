package com.wavey.core.data

import com.wavey.core.social.FriendInviteToken
import com.wavey.core.social.Friendship
import com.wavey.core.social.FriendshipOrigin
import com.wavey.core.social.FriendshipStatus
import com.wavey.core.social.ReportReason
import com.wavey.core.social.ReportTargetType
import com.wavey.core.social.SocialGraphRepository
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Implementación en memoria únicamente para tests unitarios y modo `DatabaseBackendMode.InMemory`.
 * No contiene perfiles hardcodeados: si no hay sesión/conexión o el token no existe, lanza error real.
 */
class InMemorySocialGraphStore(
    private val myAuthId: String? = null,
    private val myProfileId: String? = null,
    initialFriendships: List<Friendship> = emptyList(),
    initialBlockedProfileIds: Set<String> = emptySet(),
    initialInviteTokens: Map<String, FriendInviteToken> = emptyMap(),
) : SocialGraphRepository {

    private val mutex = Mutex()
    private val friendships = initialFriendships.toMutableList()
    private val blockedProfileIds = initialBlockedProfileIds.toMutableSet()
    private val inviteTokens = initialInviteTokens.toMutableMap()
    private var reportsCount = 0

    private fun requireIdentity(): Pair<String, String> {
        val authId = myAuthId?.takeIf { it.isNotBlank() }
        val profileId = myProfileId?.takeIf { it.isNotBlank() }
        if (authId == null || profileId == null) {
            throw DatabaseClientError.HttpError(
                statusCode = 401,
                body = "Keine aktive Verbindung oder Sitzung. Bitte melde dich an.",
            )
        }
        return authId to profileId
    }

    override suspend fun fetchFriendships(): List<Friendship> = mutex.withLock {
        requireIdentity()
        friendships.toList()
    }

    override suspend fun sendWave(targetProfileId: String): Friendship = mutex.withLock {
        val (authId, profileId) = requireIdentity()
        if (targetProfileId == profileId) {
            throw DatabaseClientError.HttpError(400, "Du kannst dir selbst keine Welle senden.")
        }
        if (targetProfileId in blockedProfileIds) {
            throw DatabaseClientError.HttpError(403, "Aktion nicht möglich.")
        }

        val now = Instant.now().toString()
        val idx = friendships.indexOfFirst {
            (it.requesterProfileId == profileId && it.addresseeProfileId == targetProfileId) ||
                    (it.requesterProfileId == targetProfileId && it.addresseeProfileId == profileId)
        }

        if (idx >= 0) {
            val existing = friendships[idx]
            if (existing.status == FriendshipStatus.PENDING && existing.addresseeProfileId == profileId) {
                val promoted = existing.copy(status = FriendshipStatus.ACCEPTED, updatedAtIso = now)
                friendships[idx] = promoted
                return@withLock promoted
            }
            if (existing.status == FriendshipStatus.DECLINED || existing.status == FriendshipStatus.CANCELLED) {
                val reopened = existing.copy(
                    requesterAuthId = authId,
                    addresseeAuthId = "auth_$targetProfileId",
                    requesterProfileId = profileId,
                    addresseeProfileId = targetProfileId,
                    status = FriendshipStatus.PENDING,
                    origin = FriendshipOrigin.WAVE,
                    updatedAtIso = now,
                )
                friendships[idx] = reopened
                return@withLock reopened
            }
            return@withLock existing
        }

        val created = Friendship(
            id = UUID.randomUUID().toString(),
            requesterAuthId = authId,
            addresseeAuthId = "auth_$targetProfileId",
            requesterProfileId = profileId,
            addresseeProfileId = targetProfileId,
            status = FriendshipStatus.PENDING,
            origin = FriendshipOrigin.WAVE,
            createdAtIso = now,
            updatedAtIso = now,
        )
        friendships.add(created)
        created
    }

    override suspend fun respondWave(friendshipId: String, decision: FriendshipStatus): Friendship =
        mutex.withLock {
            requireIdentity()
            val idx = friendships.indexOfFirst { it.id == friendshipId }
            if (idx < 0) {
                throw DatabaseClientError.HttpError(404, "Anfrage nicht gefunden.")
            }
            val updated = friendships[idx].copy(
                status = decision,
                updatedAtIso = Instant.now().toString(),
            )
            friendships[idx] = updated
            updated
        }

    override suspend fun removeFriendship(friendshipId: String) {
        mutex.withLock {
            requireIdentity()
            friendships.removeAll { it.id == friendshipId }
        }
    }

    override suspend fun createQrInviteToken(ttlHours: Int, maxUses: Int): FriendInviteToken =
        mutex.withLock {
            val (_, profileId) = requireIdentity()
            val rawToken = UUID.randomUUID().toString().replace("-", "").take(22)
            val expires = Instant.now()
                .plus(ttlHours.coerceIn(1, 168).toLong(), ChronoUnit.HOURS)
                .toString()
            val token = FriendInviteToken(
                token = rawToken,
                inviterProfileId = profileId,
                maxUses = maxUses.coerceIn(1, 50),
                usesCount = 0,
                expiresAtIso = expires,
            )
            inviteTokens[token.token] = token
            token
        }

    override suspend fun redeemQrInvite(token: String): Friendship = mutex.withLock {
        val (authId, profileId) = requireIdentity()
        val invite = inviteTokens[token]
            ?: throw DatabaseClientError.HttpError(404, "Einladungs-QR ist ungültig oder abgelaufen.")
        val inviterProfileId = invite.inviterProfileId
        if (inviterProfileId == profileId) {
            throw DatabaseClientError.HttpError(400, "Du kannst deinen eigenen QR-Code nicht einlösen.")
        }
        if (inviterProfileId in blockedProfileIds) {
            throw DatabaseClientError.HttpError(403, "Verbindung nicht möglich.")
        }

        val now = Instant.now().toString()
        val connected = Friendship(
            id = UUID.randomUUID().toString(),
            requesterAuthId = "auth_$inviterProfileId",
            addresseeAuthId = authId,
            requesterProfileId = inviterProfileId,
            addresseeProfileId = profileId,
            status = FriendshipStatus.ACCEPTED,
            origin = FriendshipOrigin.QR_INVITE,
            createdAtIso = now,
            updatedAtIso = now,
        )
        friendships.removeAll { it.otherProfileId(profileId) == inviterProfileId }
        friendships.add(connected)
        connected
    }

    override suspend fun fetchBlockedProfileIds(): Set<String> = mutex.withLock {
        requireIdentity()
        blockedProfileIds.toSet()
    }

    override suspend fun blockUser(targetProfileId: String) {
        mutex.withLock {
            requireIdentity()
            blockedProfileIds.add(targetProfileId)
            friendships.removeAll {
                it.requesterProfileId == targetProfileId || it.addresseeProfileId == targetProfileId
            }
        }
    }

    override suspend fun unblockUser(targetProfileId: String) {
        mutex.withLock {
            requireIdentity()
            blockedProfileIds.remove(targetProfileId)
        }
    }

    override suspend fun reportTarget(
        targetType: ReportTargetType,
        targetId: String,
        reportedProfileId: String?,
        reason: ReportReason,
        details: String,
    ) {
        mutex.withLock {
            requireIdentity()
            reportsCount += 1
        }
    }

    suspend fun submittedReportCount(): Int = mutex.withLock { reportsCount }
}