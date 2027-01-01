package com.wavey.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import com.wavey.core.data.SeedEventsData
import com.wavey.core.social.ReportTargetType
import com.wavey.ui.assistant.FriendWaveViewModel
import com.wavey.ui.assistant.OralAffinityTestModalView
import com.wavey.ui.assistant.SafetyShieldAlertModalView
import com.wavey.ui.assistant.VoiceImpulseModalView
import com.wavey.ui.assistant.WaveyVoiceSelectorModalView
import com.wavey.ui.auth.WaveyAuthView
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.discovery.IdentityStampBreakdownModalView
import com.wavey.ui.discovery.TopMatchModalView
import com.wavey.ui.home.LocationPickerModalView
import com.wavey.ui.home.WaveTuneModalView
import com.wavey.ui.hub.KineticMedalsModalView
import com.wavey.ui.map.MapCalendarViewModel
import com.wavey.ui.meetings.MeetingsViewModel
import com.wavey.ui.meetings.VideoVerificationModalView
import com.wavey.ui.profile.ProfileHubViewModel
import com.wavey.ui.social.BlockConfirmationDialog
import com.wavey.ui.social.BlockedUsersSheet
import com.wavey.ui.social.FriendsInboxView
import com.wavey.ui.social.QrInviteSheetView
import com.wavey.ui.social.ReportTargetSheet
import com.wavey.ui.social.SocialGraphViewModel
import com.wavey.ui.theme.WaveyPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RootBottomSheets(
    router: AppRouterViewModel,
    discoveryVM: DiscoveryViewModel,
    mapVM: MapCalendarViewModel,
    meetingsVM: MeetingsViewModel,
    profileVM: ProfileHubViewModel,
    socialGraphVM: SocialGraphViewModel,
    friendWaveVM: FriendWaveViewModel,
    scope: CoroutineScope,
    onHandleImpulse: (String) -> Unit,
) {
    val isDark = router.isDark

    @Composable
    fun Sheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) { content() }
    }

    if (router.friendsInboxOpen) {
        Sheet(onDismiss = { router.friendsInboxOpen = false }) {
            FriendsInboxView(
                socialGraphVM = socialGraphVM,
                discoveryVM = discoveryVM,
                activeWaveTags = router.activeWaveTags,
                isDark = isDark,
                hasMeetingWith = { meetingsVM.hasMeeting(it) },
                onOpenQrInvite = {
                    router.friendsInboxOpen = false
                    router.qrInviteOpen = true
                },
                onRequestOrOpenMeeting = { person ->
                    scope.launch {
                        val place = mapVM.places.firstOrNull { it.name.contains(person.spot, ignoreCase = true) }
                            ?: mapVM.places.firstOrNull()
                            ?: SeedEventsData.places[0]
                        meetingsVM.requestOrOpenMeeting(person, place)
                        router.friendsInboxOpen = false
                        router.activeRoute = AppRoute.TREFFEN
                        router.showToast("${person.firstName} hat deine Treff-Anfrage angenommen!")
                    }
                },
                onOpenPersonOnMap = { person ->
                    router.friendsInboxOpen = false
                    router.activeRoute = AppRoute.MAP
                    router.showToast("${person.spot} auf der 3D-Kiezkarte")
                },
                onInspectIdentityStamp = { id -> router.stampBreakdownMemberIds = listOf(id) },
                onReportPerson = { person ->
                    router.friendsInboxOpen = false
                    router.reportTargetPerson = person
                },
                onBlockPerson = { person ->
                    router.friendsInboxOpen = false
                    router.blockTargetPerson = person
                },
                onToast = { router.showToast(it) },
                onClose = { router.friendsInboxOpen = false },
            )
        }
    }

    if (router.qrInviteOpen) {
        Sheet(onDismiss = { router.qrInviteOpen = false }) {
            QrInviteSheetView(
                socialGraphVM = socialGraphVM,
                isDark = isDark,
                onToast = { router.showToast(it) },
                onClose = { router.qrInviteOpen = false },
            )
        }
    }

    router.reportTargetPerson?.let { person ->
        Sheet(onDismiss = { router.reportTargetPerson = null }) {
            ReportTargetSheet(
                person = person,
                isDark = isDark,
                onClose = { router.reportTargetPerson = null },
                onSubmit = { reason, details, alsoBlock ->
                    socialGraphVM.reportTarget(
                        targetType = ReportTargetType.PROFILE,
                        targetId = person.id,
                        reportedProfileId = person.id,
                        reason = reason,
                        details = details,
                        alsoBlock = alsoBlock,
                    ) { msg -> router.showToast(msg) }
                    if (alsoBlock && discoveryVM.selectedPersonId == person.id) {
                        discoveryVM.selectedPersonId = null
                    }
                    router.reportTargetPerson = null
                },
            )
        }
    }

    router.blockTargetPerson?.let { person ->
        BlockConfirmationDialog(
            person = person,
            isDark = isDark,
            onCancel = { router.blockTargetPerson = null },
            onConfirmBlock = { id ->
                socialGraphVM.blockUser(id) { msg -> router.showToast(msg) }
                if (discoveryVM.selectedPersonId == id) {
                    discoveryVM.selectedPersonId = null
                }
                router.blockTargetPerson = null
            },
        )
    }

    if (router.blockedUsersSheetOpen) {
        Sheet(onDismiss = { router.blockedUsersSheetOpen = false }) {
            BlockedUsersSheet(
                blockedProfileIds = socialGraphVM.blockedProfileIds,
                personById = { discoveryVM.personById(it) },
                isDark = isDark,
                onUnblockUser = { id -> socialGraphVM.unblockUser(id) { msg -> router.showToast(msg) } },
                onClose = { router.blockedUsersSheetOpen = false },
            )
        }
    }

    if (router.voiceModalOpen) {
        Sheet(onDismiss = { router.voiceModalOpen = false }) {
            VoiceImpulseModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onSelectPhrase = onHandleImpulse,
                onOpenVoiceSelector = { friendWaveVM.voiceSelectorModalOpen = true },
                onClose = { router.voiceModalOpen = false },
            )
        }
    }

    if (router.topMatchModalOpen) {
        Sheet(onDismiss = { router.topMatchModalOpen = false }) {
            TopMatchModalView(router = router, discoveryVM = discoveryVM, onOpenMap = { router.activeRoute = AppRoute.MAP })
        }
    }

    if (router.kineticModalOpen) {
        Sheet(onDismiss = { router.kineticModalOpen = false }) {
            KineticMedalsModalView(router = router, profileVM = profileVM)
        }
    }

    if (router.waveTuneModalOpen) {
        Sheet(onDismiss = { router.waveTuneModalOpen = false }) {
            WaveTuneModalView(router = router)
        }
    }

    if (router.locationModalOpen) {
        Sheet(onDismiss = { router.locationModalOpen = false }) {
            LocationPickerModalView(router = router, onSelectArea = { area -> mapVM.activeNeighborhoodId = area })
        }
    }

    meetingsVM.activeVideoMeeting?.let { meeting ->
        Sheet(onDismiss = { meetingsVM.activeVideoMeetingId = null }) {
            VideoVerificationModalView(
                meeting = meeting,
                members = meeting.memberIds.mapNotNull { discoveryVM.personById(it) },
                luisProfile = profileVM.profile,
                verifications = discoveryVM.verifications,
                isDark = isDark,
                onClose = { meetingsVM.activeVideoMeetingId = null },
                onCompleteVerification = {
                    scope.launch {
                        meetingsVM.completeVideoVerification(meeting)
                        discoveryVM.incrementVideoVerification(meeting.memberIds)
                        router.showToast("Identität per Video-Check bestätigt (+1 Siegel)")
                    }
                },
            )
        }
    }

    router.stampBreakdownMemberIds?.let { ids ->
        Sheet(onDismiss = { router.stampBreakdownMemberIds = null }) {
            IdentityStampBreakdownModalView(
                memberIds = ids,
                discoveryVM = discoveryVM,
                isDark = isDark,
                onClose = { router.stampBreakdownMemberIds = null },
            )
        }
    }

    if (friendWaveVM.authModalOpen) {
        Sheet(onDismiss = { friendWaveVM.authModalOpen = false }) {
            WaveyAuthView(
                authService = friendWaveVM.authService,
                onAuthenticated = { session ->
                    friendWaveVM.applySession(session)
                    router.showToast("Angemeldet als ${session.email}")
                },
                onContinueAsGuest = {
                    friendWaveVM.authModalOpen = false
                },
            )
        }
    }

    if (friendWaveVM.oralModalOpen) {
        Sheet(onDismiss = { friendWaveVM.oralModalOpen = false }) {
            OralAffinityTestModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onCompleted = { res ->
                    profileVM.applyVector(res.toPersonalityVector5D())
                    router.showToast("Vector 12D sincronizado: ${res.archetype}")
                },
                onClose = { friendWaveVM.oralModalOpen = false },
            )
        }
    }

    friendWaveVM.activeSafetyVerdict?.let { verdict ->
        Sheet(onDismiss = { friendWaveVM.activeSafetyVerdict = null }) {
            SafetyShieldAlertModalView(
                verdict = verdict,
                isDark = isDark,
                onDismiss = { friendWaveVM.activeSafetyVerdict = null },
            )
        }
    }

    if (friendWaveVM.voiceSelectorModalOpen) {
        Sheet(onDismiss = { friendWaveVM.voiceSelectorModalOpen = false }) {
            WaveyVoiceSelectorModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onClose = { friendWaveVM.voiceSelectorModalOpen = false },
            )
        }
    }
}
