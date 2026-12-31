package com.wavey.ui.social

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.discovery.UserProfileDetailView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

private enum class FriendsInboxTab { FREUNDE, ANFRAGEN }

@Composable
fun FriendsInboxView(
    socialGraphVM: SocialGraphViewModel,
    discoveryVM: DiscoveryViewModel,
    activeWaveTags: List<String>,
    isDark: Boolean,
    hasMeetingWith: (String) -> Boolean,
    onOpenQrInvite: () -> Unit,
    onRequestOrOpenMeeting: (Person) -> Unit,
    onOpenPersonOnMap: (Person) -> Unit,
    onInspectIdentityStamp: (String) -> Unit,
    onReportPerson: ((Person) -> Unit)? = null,
    onBlockPerson: ((Person) -> Unit)? = null,
    onToast: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(FriendsInboxTab.FREUNDE) }
    var searchQuery by remember { mutableStateOf("") }
    var confirmRemoveId by remember { mutableStateOf<String?>(null) }
    var inspectedPersonId by remember { mutableStateOf<String?>(null) }

    val q = searchQuery.trim().lowercase()
    val acceptedFriends = socialGraphVM.acceptedFriends(discoveryVM.people).filter { p ->
        q.isEmpty() || p.name.lowercase().contains(q) || p.area.lowercase().contains(q) || p.spot.lowercase().contains(q)
    }
    val incoming = socialGraphVM.incomingRequests.filter { req ->
        val p = discoveryVM.personById(req.requesterProfileId) ?: return@filter false
        q.isEmpty() || p.name.lowercase().contains(q) || p.area.lowercase().contains(q)
    }
    val outgoing = socialGraphVM.outgoingRequests.filter { req ->
        val p = discoveryVM.personById(req.addresseeProfileId) ?: return@filter false
        q.isEmpty() || p.name.lowercase().contains(q) || p.area.lowercase().contains(q)
    }

    val inspectedPerson = inspectedPersonId?.let { discoveryVM.personById(it) }
    val navPool = if (activeTab == FriendsInboxTab.ANFRAGEN) {
        (incoming.mapNotNull { discoveryVM.personById(it.requesterProfileId) } +
            outgoing.mapNotNull { discoveryVM.personById(it.addresseeProfileId) })
            .ifEmpty { acceptedFriends }
    } else {
        acceptedFriends
    }

    val sheetBg = if (isDark) Color.fromHex("#16191B").copy(alpha = 0.94f) else WaveyPalette.ivory.copy(alpha = 0.96f)
    val sheetBorder = if (isDark) Color.fromHex("#363A3D") else Color.fromHex("#D3C6B8")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 460.dp, max = 660.dp)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(sheetBg)
            .border(1.dp, sheetBorder, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (inspectedPerson != null) {
            val idx = navPool.indexOfFirst { it.id == inspectedPerson.id }.coerceAtLeast(0)
            UserProfileDetailView(
                person = inspectedPerson,
                resonancePct = discoveryVM.resonance(inspectedPerson, activeWaveTags),
                verification = discoveryVM.verifications[inspectedPerson.id],
                hasAcceptedMeeting = hasMeetingWith(inspectedPerson.id),
                myMoodLabel = "",
                currentIndex = idx,
                totalCount = maxOf(1, navPool.size),
                isDark = isDark,
                isWaved = false,
                activeWaveTags = activeWaveTags,
                relationState = socialGraphVM.relationState(inspectedPerson.id),
                onBack = { inspectedPersonId = null },
                onToggleWave = { socialGraphVM.sendWave(inspectedPerson.id, onToast) },
                onAcceptWave = { id -> socialGraphVM.acceptWave(id, onToast) },
                onDeclineWave = { id -> socialGraphVM.declineWave(id, onToast) },
                onCancelWave = { id -> socialGraphVM.cancelWave(id, onToast) },
                onRemoveFriend = { id ->
                    socialGraphVM.removeFriendship(id, onToast)
                    inspectedPersonId = null
                },
                onRequestOrOpenMeeting = { onRequestOrOpenMeeting(inspectedPerson) },
                onInspectIdentityStamp = { onInspectIdentityStamp(inspectedPerson.id) },
                onOpenOn3DMap = { onOpenPersonOnMap(inspectedPerson) },
                onReportPerson = onReportPerson?.let { cb -> { cb(inspectedPerson) } },
                onBlockPerson = onBlockPerson?.let { cb ->
                    {
                        cb(inspectedPerson)
                        inspectedPersonId = null
                    }
                },
                onNavigate = { dir ->
                    if (navPool.isNotEmpty()) {
                        val next = (idx + dir + navPool.size) % navPool.size
                        inspectedPersonId = navPool[next].id
                    }
                },
            )
            return@Column
        }

        FriendsSearchTopBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            isDark = isDark,
            onOpenQr = onOpenQrInvite,
            onClose = onClose,
        )

        FriendsSegmentedTabs(
            isFreundeSelected = activeTab == FriendsInboxTab.FREUNDE,
            friendsCount = acceptedFriends.size,
            incomingCount = socialGraphVM.incomingRequests.size,
            isDark = isDark,
            onSelectFreunde = { activeTab = FriendsInboxTab.FREUNDE },
            onSelectAnfragen = { activeTab = FriendsInboxTab.ANFRAGEN },
        )

        socialGraphVM.lastError?.let { err ->
            Text(
                text = err,
                style = WaveyTypography.body(12f),
                color = WaveyPalette.terracotta,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (activeTab == FriendsInboxTab.ANFRAGEN) {
                if (incoming.isEmpty()) {
                    InboxEmptyCard("Keine offenen Anfragen im Moment.", isDark)
                } else {
                    incoming.forEach { req ->
                        val person = discoveryVM.personById(req.requesterProfileId) ?: return@forEach
                        IncomingRequestCard(
                            person = person,
                            resonancePct = discoveryVM.resonance(person, activeWaveTags),
                            verifiedCount = discoveryVM.verifications[person.id]?.count ?: 0,
                            isDark = isDark,
                            onInspect = { inspectedPersonId = person.id },
                            onAccept = { socialGraphVM.acceptWave(req.id, onToast) },
                            onDecline = { socialGraphVM.declineWave(req.id, onToast) },
                        )
                    }
                }

                if (outgoing.isNotEmpty()) {
                    Text(
                        text = "GESENDET (${outgoing.size})",
                        style = WaveyTypography.mono(10f, FontWeight.Bold),
                        color = if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                    outgoing.forEach { req ->
                        val person = discoveryVM.personById(req.addresseeProfileId) ?: return@forEach
                        OutgoingRequestRow(
                            person = person,
                            isDark = isDark,
                            onInspect = { inspectedPersonId = person.id },
                            onCancel = { socialGraphVM.cancelWave(req.id, onToast) },
                        )
                    }
                }
            } else {
                if (acceptedFriends.isEmpty()) {
                    InboxEmptyCard(
                        if (q.isEmpty()) "Noch keine Freunde verbunden. Teile deinen QR-Code!"
                        else "Keine Freunde für diese Suche gefunden.",
                        isDark,
                    )
                } else {
                    acceptedFriends.forEach { person ->
                        val friendship = socialGraphVM.friendships.firstOrNull {
                            it.otherProfileId(socialGraphVM.myProfileId) == person.id
                        }
                        AcceptedFriendRow(
                            person = person,
                            verifiedCount = discoveryVM.verifications[person.id]?.count ?: 0,
                            isConfirmingRemove = confirmRemoveId == person.id,
                            isDark = isDark,
                            onInspect = { inspectedPersonId = person.id },
                            onToggleConfirmRemove = {
                                confirmRemoveId = if (confirmRemoveId == person.id) null else person.id
                            },
                            onConfirmRemove = {
                                friendship?.let { socialGraphVM.removeFriendship(it.id, onToast) }
                                confirmRemoveId = null
                            },
                        )
                    }
                }
            }
        }
    }
}
