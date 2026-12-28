package com.wavey.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
