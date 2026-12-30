package com.wavey.core.social

enum class FriendshipStatus(val wireValue: String){
    PENDING("pending"),
    ACCEPTED("accepted"),
    DECLINED("declined"),
    CANCELLED("cancelled");

    companion object {
        fun fromWire(value: String): FriendshipStatus =
            entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: PENDING
    }
}

enum class FriendshipOrigin(val wireValue: String) {
    WAVE("wave"),
    QR_INVITE("qr_invite"),
    EVENT("event");

    companion object {
        fun fromWire(value: String): FriendshipOrigin =
            entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: WAVE
    }
}

data class Friendship(
    val id: String,
    val requesterAuthId: String,
    val addresseeAuthId: String,
    val requesterProfileId: String,
    val addresseeProfileId: String,
    val status: FriendshipStatus,
    val origin: FriendshipOrigin = FriendshipOrigin.WAVE,
    val createdAtIso: String = "",
    val updatedAtIso: String = "",
) {
    fun otherProfileId(myProfileId: String): String =
        if (requesterProfileId == myProfileId) addresseeProfileId else requesterProfileId
}

data class FriendInviteToken(
    val token: String,
    val inviterProfileId: String,
    val maxUses: Int = 5,
    val usesCount: Int = 0,
    val expiresAtIso: String,
) {
    val inviteUrl: String
        get() = "https://wavey.app/invite/$token"

    val deepLinkUri: String
        get() = "wavey://invite/$token"
}

enum class ReportTargetType(val wireValue: String) {
    PROFILE("profile"),
    EVENT("event"),
    MEETING("meeting"),
}

enum class ReportReason(
    val wireValue: String,
    val labelDe: String,
) {
    HARASSMENT("harassment", "Belästigung oder unangemessenes Verhalten"),
    SPAM("spam", "Spam oder Werbung"),
    FAKE_PROFILE("fake_profile", "Fake-Profil"),
    UNDERAGE("underage", "Minderjährig (unter 18)"),
    INAPPROPRIATE_CONTENT("inappropriate_content", "Unangemessene Inhalte"),
    SAFETY_CONCERN("safety_concern", "Sicherheitsbedenken"),
}

/**
* Estado derivado de relación desde la perspectiva del usuario actual.
* Alimenta los botones en UserProfileDetailView, DiscoveryListView y FriendsInboxView.
*/
sealed interface SocialRelationState {
    data object None : SocialRelationState
    data class PendingOutgoing(val friendshipId: String) : SocialRelationState
    data class PendingIncoming(val friendshipId: String) : SocialRelationState
    data class Accepted(val friendshipId: String) : SocialRelationState
    data object Blocked : SocialRelationState
}

fun resolveSocialRelation(
    myProfileId: String,
    targetProfileId: String,
    friendships: List<Friendship>,
    blockedProfileIds: Set<String>,
): SocialRelationState {
    if (targetProfileId in blockedProfileIds) {
        return SocialRelationState.Blocked
    }

    val row = friendships.firstOrNull {
        (it.requesterProfileId == myProfileId && it.addresseeProfileId == targetProfileId) ||
                (it.requesterProfileId == targetProfileId && it.addresseeProfileId == myProfileId)
    } ?: return SocialRelationState.None

    return when (row.status) {
        FriendshipStatus.ACCEPTED -> SocialRelationState.Accepted(row.id)
        FriendshipStatus.PENDING -> if (row.requesterProfileId == myProfileId) {
            SocialRelationState.PendingOutgoing(row.id)
        } else {
            SocialRelationState.PendingIncoming(row.id)
        }
        FriendshipStatus.DECLINED,
        FriendshipStatus.CANCELLED,
            -> SocialRelationState.None
    }
}