package com.wavey.ui.social


import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.discovery.Person
import com.wavey.core.social.FriendInviteToken
import com.wavey.core.social.Friendship
import com.wavey.core.social.FriendshipStatus
import com.wavey.core.social.InviteLinkParser
import com.wavey.core.social.ReportReason
import com.wavey.core.social.ReportTargetType
import com.wavey.core.social.SocialGraphRepository
import com.wavey.core.social.SocialRelationState
import com.wavey.core.social.resolveSocialRelation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch


@Stable
class SocialGraphViewModel(
    private val repository: SocialGraphRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    var myProfileId by mutableStateOf("")
        private set
    var friendships by mutableStateOf<List<Friendship>>(emptyList())
        private set
    var blockedProfileIds by mutableStateOf<Set<String>>(emptySet())
        private set
    var activeInviteToken by mutableStateOf<FriendInviteToken?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set
    var isGeneratingQr by mutableStateOf(false)
        private set
    var isRedeemingQr by mutableStateOf(false)
        private set
    var lastError by mutableStateOf<String?>(null)
        private set

    // --- Selectores derivados ---

    fun relationState(targetProfileId: String): SocialRelationState =
        resolveSocialRelation(
            myProfileId = myProfileId,
            targetProfileId = targetProfileId,
            friendships = friendships,
            blockedProfileIds = blockedProfileIds,
        )

    fun isBlocked(profileId: String): Boolean = profileId in blockedProfileIds

    val acceptedFriendProfileIds: Set<String>
        get() = friendships
            .asSequence()
            .filter { it.status == FriendshipStatus.ACCEPTED }
            .map { it.otherProfileId(myProfileId) }
            .filterNot { it in blockedProfileIds }
            .toSet()

    fun acceptedFriends(from: List<Person>): List<Person> {
        val ids = acceptedFriendProfileIds
        return from.filter { it.id in ids && it.id !in blockedProfileIds }
    }

    val incomingRequests: List<Friendship>
        get() = friendships.filter {
            it.status == FriendshipStatus.PENDING &&
                    it.addresseeProfileId == myProfileId &&
                    it.requesterProfileId !in blockedProfileIds
        }

    val outgoingRequests: List<Friendship>
        get() = friendships.filter {
            it.status == FriendshipStatus.PENDING &&
                    it.requesterProfileId == myProfileId &&
                    it.addresseeProfileId !in blockedProfileIds
        }

    // --- Carga inicial ---

    suspend fun load(currentProfileId: String? = null) {
        if (!currentProfileId.isNullOrBlank()) {
            myProfileId = currentProfileId
        }
        isLoading = true
        lastError = null
        runCatching {
            coroutineScope {
                val f = async { repository.fetchFriendships() }
                val b = async { repository.fetchBlockedProfileIds() }
                friendships = f.await()
                blockedProfileIds = b.await()
            }
        }.onFailure { err ->
            lastError = err.message ?: "Verbindung fehlgeschlagen"
        }
        isLoading = false
    }

    // --- Amistades / "Welle senden" ---

    fun sendWave(targetProfileId: String, onMessage: (String) -> Unit = {}) {
        scope.launch {
            runCatching { repository.sendWave(targetProfileId) }
                .onSuccess { updated ->
                    upsertLocalFriendship(updated)
                    val msg = if (updated.status == FriendshipStatus.ACCEPTED) {
                        "Ihr seid jetzt auf derselben Welle!"
                    } else {
                        "Welle gesendet"
                    }
                    onMessage(msg)
                }
                .onFailure { err ->
                    lastError = err.message
                    onMessage(err.message ?: "Welle konnte nicht gesendet werden")
                }
        }
    }

    fun acceptWave(friendshipId: String, onMessage: (String) -> Unit = {}) =
        respondWave(friendshipId, FriendshipStatus.ACCEPTED, "Anfrage angenommen", onMessage)

    fun declineWave(friendshipId: String, onMessage: (String) -> Unit = {}) =
        respondWave(friendshipId, FriendshipStatus.DECLINED, "Anfrage abgelehnt", onMessage)

    fun cancelWave(friendshipId: String, onMessage: (String) -> Unit = {}) =
        respondWave(friendshipId, FriendshipStatus.CANCELLED, "Welle zurückgezogen", onMessage)

    private fun respondWave(
        friendshipId: String,
        decision: FriendshipStatus,
        successMessage: String,
        onMessage: (String) -> Unit,
    ) {
        scope.launch {
            runCatching { repository.respondWave(friendshipId, decision) }
                .onSuccess { updated ->
                    upsertLocalFriendship(updated)
                    onMessage(successMessage)
                }
                .onFailure { err ->
                    lastError = err.message
                    onMessage(err.message ?: "Aktion fehlgeschlagen")
                }
        }
    }

    fun removeFriendship(friendshipId: String, onMessage: (String) -> Unit = {}) {
        val previous = friendships
        friendships = friendships.filterNot { it.id == friendshipId }
        scope.launch {
            runCatching { repository.removeFriendship(friendshipId) }
                .onSuccess { onMessage("Verbindung gelöst") }
                .onFailure { err ->
                    friendships = previous
                    lastError = err.message
                    onMessage(err.message ?: "Verbindung konnte nicht gelöst werden")
                }
        }
    }

    // --- QR de invitación ---

    fun generateQrInvite(forceNew: Boolean = false, onMessage: (String) -> Unit = {}) {
        if (!forceNew && activeInviteToken != null) return
        if (isGeneratingQr) return
        isGeneratingQr = true
        scope.launch {
            runCatching { repository.createQrInviteToken() }
                .onSuccess { token -> activeInviteToken = token }
                .onFailure { err ->
                    lastError = err.message
                    onMessage(err.message ?: "QR-Code konnte nicht erstellt werden")
                }
            isGeneratingQr = false
        }
    }

    fun redeemQrInvite(rawInput: String, onMessage: (String) -> Unit = {}) {
        if (isRedeemingQr) return
        val token = InviteLinkParser.extractToken(rawInput)
        if (token == null) {
            onMessage("Ungültiger Wavey QR-Code")
            return
        }
        isRedeemingQr = true
        scope.launch {
            runCatching { repository.redeemQrInvite(token) }
                .onSuccess { friendship ->
                    upsertLocalFriendship(friendship)
                    onMessage("Verbunden! Jetzt auf deiner Welle")
                }
                .onFailure { err ->
                    lastError = err.message
                    onMessage(err.message ?: "QR-Einladung konnte nicht eingelöst werden")
                }
            isRedeemingQr = false
        }
    }

    // --- Bloquear y Reportar (Optimistic UI + rollback) ---

    fun blockUser(targetProfileId: String, onMessage: (String) -> Unit = {}) {
        val prevBlocks = blockedProfileIds
        val prevFriendships = friendships

        blockedProfileIds = blockedProfileIds + targetProfileId
        friendships = friendships.filterNot {
            it.requesterProfileId == targetProfileId || it.addresseeProfileId == targetProfileId
        }

        scope.launch {
            runCatching { repository.blockUser(targetProfileId) }
                .onSuccess { onMessage("Nutzer blockiert") }
                .onFailure { err ->
                    blockedProfileIds = prevBlocks
                    friendships = prevFriendships
                    lastError = err.message
                    onMessage(err.message ?: "Blockieren fehlgeschlagen")
                }
        }
    }

    fun unblockUser(targetProfileId: String, onMessage: (String) -> Unit = {}) {
        val prevBlocks = blockedProfileIds
        blockedProfileIds = blockedProfileIds - targetProfileId
        scope.launch {
            runCatching { repository.unblockUser(targetProfileId) }
                .onSuccess { onMessage("Blockierung aufgehoben") }
                .onFailure { err ->
                    blockedProfileIds = prevBlocks
                    lastError = err.message
                    onMessage(err.message ?: "Entblocken fehlgeschlagen")
                }
        }
    }

    fun reportTarget(
        targetType: ReportTargetType,
        targetId: String,
        reportedProfileId: String?,
        reason: ReportReason,
        details: String,
        alsoBlock: Boolean,
        onMessage: (String) -> Unit = {},
    ) {
        scope.launch {
            runCatching {
                repository.reportTarget(
                    targetType = targetType,
                    targetId = targetId,
                    reportedProfileId = reportedProfileId,
                    reason = reason,
                    details = details.trim().take(1000),
                )
            }.onSuccess {
                if (alsoBlock && !reportedProfileId.isNullOrBlank()) {
                    blockUser(reportedProfileId) {
                        onMessage("Meldung gesendet & Nutzer blockiert")
                    }
                } else {
                    onMessage("Meldung wurde übermittelt. Danke!")
                }
            }.onFailure { err ->
                lastError = err.message
                onMessage(err.message ?: "Meldung konnte nicht gesendet werden")
            }
        }
    }

    private fun upsertLocalFriendship(updated: Friendship) {
        friendships = friendships.filterNot { it.id == updated.id } + updated
    }
}