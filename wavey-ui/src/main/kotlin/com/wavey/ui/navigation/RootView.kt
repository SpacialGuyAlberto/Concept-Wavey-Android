package com.wavey.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.wavey.core.data.SeedEventsData
import com.wavey.core.di.WaveyAppContainer
import com.wavey.core.discovery.Person
import com.wavey.core.search.SearchImpulseAction
import com.wavey.ui.assistant.AndroidVoiceEngine
import com.wavey.ui.assistant.FriendWaveViewModel
import com.wavey.ui.calendar.SmartCalendarView
import com.wavey.ui.discovery.DiscoveryListView
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.discovery.UserProfileDetailView
import com.wavey.ui.home.HomeView
import com.wavey.ui.hub.HubView
import com.wavey.ui.map.Map3DView
import com.wavey.ui.map.MapCalendarViewModel
import com.wavey.ui.map.createSpontanEvent
import com.wavey.ui.map.focusOnPerson
import com.wavey.ui.map.focusOnPlace
import com.wavey.ui.map.openComposer
import com.wavey.ui.meetings.AcceptedMeetingsView
import com.wavey.ui.meetings.MeetingsViewModel
import com.wavey.ui.profile.ProfileHubViewModel
import com.wavey.ui.profile.ProfilePassView
import com.wavey.ui.social.SocialGraphViewModel
import com.wavey.ui.theme.WaveyPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveyRootView(
    container: WaveyAppContainer,
    initialRoute: AppRoute = AppRoute.HOME,
    signedInEmail: String? = null,
    pendingInviteToken: String? = null,
    onConsumePendingInviteToken: () -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    onDeleteAccount: (suspend () -> Result<Unit>)? = null,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val router = remember { AppRouterViewModel(container.searchIntentParser, scope, initialRoute) }
    val discoveryVM = remember { DiscoveryViewModel(container.personRepository, container.resonanceCalculator) }
    val mapVM = remember { MapCalendarViewModel(container.placeRepository, container.eventRepository) }
    val meetingsVM = remember { MeetingsViewModel(container.meetingRepository) }
    val profileVM = remember { ProfileHubViewModel(container.profileRepository, container.resonanceCalculator, scope) }
    val socialGraphVM = remember { SocialGraphViewModel(container.socialGraphRepository, scope) }
    val friendWaveVM = remember {
        FriendWaveViewModel(container.supabaseConfig, container.authService, container.friendWaveService, AndroidVoiceEngine(context), scope)
    }

    DisposableEffect(Unit) { onDispose { friendWaveVM.release() } }

    LaunchedEffect(router.activeRoute) {
        WaveyDebugLog.i("Nav", "Route -> ${router.activeRoute.rawValue} (${router.activeRoute.title}) isDark=${router.isDark}")
    }

    LaunchedEffect(signedInEmail) {
        launch { discoveryVM.load() }
        launch { mapVM.load() }
        launch { meetingsVM.load() }
        launch { profileVM.load(); socialGraphVM.load(profileVM.profile.id) }
    }

    LaunchedEffect(pendingInviteToken) {
        val token = pendingInviteToken?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        socialGraphVM.redeemQrInvite(token) { msg -> router.showToast(msg) }
        onConsumePendingInviteToken()
    }

    fun toggleWave(person: Person) {
        socialGraphVM.sendWave(person.id) { router.showToast(it) }
    }

    fun handleImpulse(rawText: String) {
        WaveyDebugLog.d("Impulse", "Submitted: \"$rawText\"")
        val safetyVerdict = friendWaveVM.evaluateSafety(rawText)
        if (safetyVerdict.isBlocked) {
            router.voiceModalOpen = false
            router.quadMenuOpen = false
            return
        }
        if (rawText.trim().length >= 4) {
            friendWaveVM.askSocialAssistant(prompt = rawText, city = router.currentAreaName) { ai ->
                if (ai.spokenReply.isNotBlank()) {
                    router.showToast(ai.spokenReply)
                }
            }
        }
        when (val action = router.parseImpulse(rawText)) {
            SearchImpulseAction.ShowHint -> {
                router.pulseWave()
                router.showToast("Schreibe z. B. spontan, tisch, kaffee oder vorteil")
            }
            is SearchImpulseAction.CreateSpontan -> {
                scope.launch {
                    mapVM.createSpontanEvent(action.title, router.currentAreaName, durationMin = 60)
                    router.activeRoute = AppRoute.MAP
                    router.showToast("Spontan-Signal auf der 3D-Karte aktiviert")
                }
            }
            is SearchImpulseAction.OpenMapFilter -> {
                mapVM.selectedDayOffset = action.dayOffset
                mapVM.syncCalendarWeekToSelectedDay()
                mapVM.activeLayer = action.layer
                mapVM.selectedEventId = action.eventId
                action.placeId?.let { pid ->
                    val targetPlace = mapVM.placeById(pid)
                    mapVM.cameraGeoCenter = targetPlace.geo
                    mapVM.cameraDistance = 1950.0
                    mapVM.cameraTrigger += 1
                }
                router.activeRoute = AppRoute.MAP
            }
            SearchImpulseAction.OpenProfile -> router.activeRoute = AppRoute.PROFILE
            SearchImpulseAction.OpenMeetings -> router.activeRoute = AppRoute.TREFFEN
            is SearchImpulseAction.OpenMatches -> {
                action.query?.let { discoveryVM.searchQuery = it }
                router.activeRoute = AppRoute.MATCHES
            }
        }
    }

    val isDark = router.isDark
    val rootBg = if (router.activeRoute == AppRoute.HOME) WaveyPalette.homeBackground(isDark) else WaveyPalette.interiorBackground(isDark)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(rootBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (router.activeRoute != AppRoute.HOME && router.activeRoute != AppRoute.MAP) {
                InteriorHeaderView(router, discoveryVM, socialGraphVM.incomingRequests.size)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (router.activeRoute) {
                    AppRoute.HOME -> HomeView(
                        router = router,
                        savedCount = mapVM.savedEventIds.size,
                        acceptedMeetingsCount = meetingsVM.meetings.size,
                        incomingRequestsCount = socialGraphVM.incomingRequests.size,
                        onSubmitImpulse = ::handleImpulse,
                        onCreateEvent = { mapVM.openComposer(mapVM.selectedDayOffset) },
                    )

                    AppRoute.HUB -> HubView(
                        router = router,
                        profileVM = profileVM,
                        meetingsVM = meetingsVM,
                        friendWaveVM = friendWaveVM,
                        onOpenTischeOnMap = {
                            mapVM.selectedDayOffset = 0
                            mapVM.activeLayer = com.wavey.core.map.MapLayerFilter.TISCHE
                            mapVM.selectedEventId = "ev-2"
                            router.activeRoute = AppRoute.MAP
                        },
                        onSubmitImpulse = ::handleImpulse,
                    )

                    AppRoute.PROFILE -> ProfilePassView(
                        router = router,
                        profileVM = profileVM,
                        signedInEmail = signedInEmail,
                        onSignOut = onSignOut,
                        onDeleteAccount = onDeleteAccount,
                        friendsSummary = "${socialGraphVM.acceptedFriendProfileIds.size} Freunde · ${socialGraphVM.incomingRequests.size} Anfragen",
                        onOpenFriendsInbox = { router.friendsInboxOpen = true },
                        blockedCount = socialGraphVM.blockedProfileIds.size,
                        onOpenBlockedUsers = { router.blockedUsersSheetOpen = true },
                    )

                    AppRoute.TREFFEN -> AcceptedMeetingsView(
                        router = router,
                        meetingsVM = meetingsVM,
                        discoveryVM = discoveryVM,
                        onLocateMeeting = { meeting ->
                            val place = mapVM.placeById(meeting.placeId)
                            mapVM.focusOnPlace(place)
                            router.activeRoute = AppRoute.MAP
                            router.showToast("Treffpunkt: ${place.name}")
                        },
                        onOpenMemberProfile = { person ->
                            discoveryVM.selectedPersonId = person.id
                            router.activeRoute = AppRoute.NEARBY
                        },
                    )

                    AppRoute.MAP -> Map3DView(
                        router = router,
                        mapVM = mapVM,
                        discoveryVM = discoveryVM,
                        onOpenPersonProfile = { person ->
                            discoveryVM.selectedPersonId = person.id
                            router.activeRoute = AppRoute.NEARBY
                        },
                    )

                    AppRoute.CALENDAR -> SmartCalendarView(
                        router = router,
                        mapVM = mapVM,
                        discoveryVM = discoveryVM,
                        onFocusPlaceOnMap = { place, ev ->
                            mapVM.focusOnPlace(place, event = ev)
                            router.activeRoute = AppRoute.MAP
                        },
                    )

                    AppRoute.MATCHES, AppRoute.NEARBY -> {
                        val isMatches = router.activeRoute == AppRoute.MATCHES
                        val list = discoveryVM.filteredPeople(isMatches, router.activeWaveTags, socialGraphVM.blockedProfileIds)
                        val person = discoveryVM.selectedPerson
                        if (person != null) {
                            val idx = list.indexOfFirst { it.id == person.id }.coerceAtLeast(0)
                            UserProfileDetailView(
                                person = person,
                                resonancePct = discoveryVM.resonance(person, router.activeWaveTags),
                                verification = discoveryVM.verifications[person.id],
                                hasAcceptedMeeting = meetingsVM.hasMeeting(person.id),
                                myMoodLabel = router.myDailyEmoji.dailyMoodLabel,
                                currentIndex = idx,
                                totalCount = maxOf(1, list.size),
                                isDark = isDark,
                                isWaved = person.id in discoveryVM.wavedIds,
                                activeWaveTags = router.activeWaveTags,
                                relationState = socialGraphVM.relationState(person.id),
                                onBack = { discoveryVM.selectedPersonId = null },
                                onToggleWave = { toggleWave(person) },
                                onAcceptWave = { id -> socialGraphVM.acceptWave(id) { router.showToast(it) } },
                                onDeclineWave = { id -> socialGraphVM.declineWave(id) { router.showToast(it) } },
                                onCancelWave = { id -> socialGraphVM.cancelWave(id) { router.showToast(it) } },
                                onRemoveFriend = { id -> socialGraphVM.removeFriendship(id) { router.showToast(it) } },
                                onReportPerson = { router.reportTargetPerson = person },
                                onBlockPerson = { router.blockTargetPerson = person },
                                onRequestOrOpenMeeting = {
                                    scope.launch {
                                        val place = mapVM.places.firstOrNull { it.name.contains(person.spot, ignoreCase = true) }
                                            ?: mapVM.places.firstOrNull()
                                            ?: SeedEventsData.places[0]
                                        meetingsVM.requestOrOpenMeeting(person, place)
                                        discoveryVM.selectedPersonId = null
                                        router.activeRoute = AppRoute.TREFFEN
                                        router.showToast("${person.firstName} hat deine Treff-Anfrage angenommen!")
                                    }
                                },
                                onInspectIdentityStamp = { router.stampBreakdownMemberIds = listOf(person.id) },
                                onOpenOn3DMap = {
                                    mapVM.focusOnPerson(person)
                                    discoveryVM.selectedPersonId = null
                                    router.activeRoute = AppRoute.MAP
                                    router.showToast("${person.spot} auf der 3D-Kiezkarte")
                                },
                                onNavigate = { dir -> discoveryVM.navigateNeighbor(dir, list) },
                            )
                        } else {
                            DiscoveryListView(
                                router = router,
                                discoveryVM = discoveryVM,
                                acceptedMeetingsCount = meetingsVM.meetings.size,
                                isMatchesMode = isMatches,
                                onToggleWave = ::toggleWave,
                            )
                        }
                    }
                }
            }
        }

        RootOverlays(router, mapVM, discoveryVM, socialGraphVM, scope)
    }

    RootBottomSheets(router, discoveryVM, mapVM, meetingsVM, profileVM, socialGraphVM, friendWaveVM, scope, ::handleImpulse)
}
