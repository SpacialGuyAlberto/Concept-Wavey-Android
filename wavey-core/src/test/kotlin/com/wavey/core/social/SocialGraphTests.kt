package com.wavey.core.social

import com.wavey.core.data.DatabaseClientError
import com.wavey.core.data.InMemorySocialGraphStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SocialGraphTests {

    @Test
    fun inviteLinkParserAcceptsValidUrlsAndRawToken() {
        val token = "AbCdEfGh12345678_-xy"
        assertEquals(token, InviteLinkParser.extractToken("https://wavey.app/invite/$token"))
        assertEquals(token, InviteLinkParser.extractToken("https://www.wavey.app/invite/$token?utm=qr"))
        assertEquals(token, InviteLinkParser.extractToken("wavey://invite/$token"))
        assertEquals(token, InviteLinkParser.extractToken("  $token  "))
    }

    @Test
    fun inviteLinkParserRejectsExternalDomainsAndInvalidTokens() {
        assertNull(InviteLinkParser.extractToken("https://evil.com/invite/AbCdEfGh12345678"))
        assertNull(InviteLinkParser.extractToken("wavey://profile/AbCdEfGh12345678"))
        assertNull(InviteLinkParser.extractToken("short123"))
        assertNull(InviteLinkParser.extractToken(""))
    }

    @Test
    fun resolveSocialRelationReturnsExpectedStates() {
        val outgoing = Friendship(
            id = "f1",
            requesterAuthId = "auth_a",
            addresseeAuthId = "auth_b",
            requesterProfileId = "user_a",
            addresseeProfileId = "user_b",
            status = FriendshipStatus.PENDING,
        )
        val incoming = Friendship(
            id = "f2",
            requesterAuthId = "auth_c",
            addresseeAuthId = "auth_a",
            requesterProfileId = "user_c",
            addresseeProfileId = "user_a",
            status = FriendshipStatus.PENDING,
        )
        val accepted = Friendship(
            id = "f3",
            requesterAuthId = "auth_d",
            addresseeAuthId = "auth_a",
            requesterProfileId = "user_d",
            addresseeProfileId = "user_a",
            status = FriendshipStatus.ACCEPTED,
        )

        val list = listOf(outgoing, incoming, accepted)
        assertEquals(
            SocialRelationState.PendingOutgoing("f1"),
            resolveSocialRelation("user_a", "user_b", list, emptySet()),
        )
        assertEquals(
            SocialRelationState.PendingIncoming("f2"),
            resolveSocialRelation("user_a", "user_c", list, emptySet()),
        )
        assertEquals(
            SocialRelationState.Accepted("f3"),
            resolveSocialRelation("user_a", "user_d", list, emptySet()),
        )
        assertEquals(
            SocialRelationState.Blocked,
            resolveSocialRelation("user_a", "user_d", list, setOf("user_d")),
        )
        assertEquals(
            SocialRelationState.None,
            resolveSocialRelation("user_a", "user_unknown", list, emptySet()),
        )
    }

    @Test
    fun inMemoryStorePromotesMutualWaveAndRemovesFriendshipOnBlock() = runTest {
        val incoming = Friendship(
            id = "f_in",
            requesterAuthId = "auth_b",
            addresseeAuthId = "auth_a",
            requesterProfileId = "user_b",
            addresseeProfileId = "user_a",
            status = FriendshipStatus.PENDING,
        )
        val store = InMemorySocialGraphStore(
            myAuthId = "auth_a",
            myProfileId = "user_a",
            initialFriendships = listOf(incoming),
        )

        val matched = store.sendWave("user_b")
        assertEquals(FriendshipStatus.ACCEPTED, matched.status)

        store.blockUser("user_b")
        assertTrue(store.fetchFriendships().isEmpty())
        assertTrue("user_b" in store.fetchBlockedProfileIds())
    }

    @Test
    fun inMemoryStoreFailsCleanlyWithoutSessionOrUnknownQrToken() = runTest {
        val unauthenticated = InMemorySocialGraphStore()
        try {
            unauthenticated.fetchFriendships()
            fail("Expected HTTP 401 when no session is configured")
        } catch (err: DatabaseClientError.HttpError) {
            assertEquals(401, err.statusCode)
        }

        val authenticated = InMemorySocialGraphStore(myAuthId = "auth_a", myProfileId = "user_a")
        try {
            authenticated.redeemQrInvite("NonExistentToken12345")
            fail("Expected HTTP 404 when QR token does not exist")
        } catch (err: DatabaseClientError.HttpError) {
            assertEquals(404, err.statusCode)
        }
    }
}
