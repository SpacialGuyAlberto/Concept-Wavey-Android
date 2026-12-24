package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.di.WaveyAppContainer
import com.wavey.core.models.Person
import com.wavey.core.protocols.SearchImpulseAction
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.services.AndroidVoiceEngine
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.DiscoveryViewModel
import com.wavey.ui.viewmodels.FriendWaveViewModel
import com.wavey.ui.viewmodels.MapCalendarViewModel
import com.wavey.ui.viewmodels.MeetingsViewModel
import com.wavey.ui.viewmodels.ProfileHubViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveyRootView(
    container: WaveyAppContainer,
    initialRoute: AppRoute = AppRoute.HOME,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val router = remember { AppRouterViewModel(container.searchIntentParser, scope, initialRoute) }
    val discoveryVM = remember { DiscoveryViewModel(container.personRepository, container.resonanceCalculator) }
    val mapVM = remember { MapCalendarViewModel(container.placeRepository, container.eventRepository) }
    val meetingsVM = remember { MeetingsViewModel(container.meetingRepository) }
    val profileVM = remember { ProfileHubViewModel(container.profileRepository, container.resonanceCalculator, scope) }
    val friendWaveVM = remember {
        FriendWaveViewModel(
            supabaseConfig = container.supabaseConfig,
            authService = container.authService,
            intelligenceService = container.friendWaveService,
            voiceEngine = AndroidVoiceEngine(context),
            scope = scope,
        )
    }

    DisposableEffect(Unit) {
        onDispose { friendWaveVM.release() }
    }

    LaunchedEffect(Unit) {
        launch { discoveryVM.load() }
        launch { mapVM.load() }
        launch { meetingsVM.load() }
        launch { profileVM.load() }
    }

    fun toggleWave(person: Person) {
        val sent = discoveryVM.toggleWave(person)
        router.showToast(if (sent) "Welle an ${person.firstName} gesendet" else "Welle zurückgenommen")
    }

    fun handleImpulse(rawText: String) {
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
                    mapVM.cameraFocus = targetPlace.coords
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
                InteriorHeader(router = router, discoveryVM = discoveryVM)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (router.activeRoute) {
                    AppRoute.HOME -> HomeView(
                        router = router,
                        savedCount = mapVM.savedEventIds.size,
                        acceptedMeetingsCount = meetingsVM.meetings.size,
                        onSubmitImpulse = ::handleImpulse,
                    )

                    AppRoute.HUB -> HubView(
                        router = router,
                        profileVM = profileVM,
                        meetingsVM = meetingsVM,
                        friendWaveVM = friendWaveVM,
                        onOpenTischeOnMap = {
                            mapVM.selectedDayOffset = 0
                            mapVM.activeLayer = com.wavey.core.models.MapLayerFilter.TISCHE
                            mapVM.selectedEventId = "ev-2"
                            router.activeRoute = AppRoute.MAP
                        },
                        onSubmitImpulse = ::handleImpulse,
                    )

                    AppRoute.PROFILE -> ProfilePassView(router = router, profileVM = profileVM)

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
                        val list = discoveryVM.filteredPeople(isMatches, router.activeWaveTags)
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
                                onBack = { discoveryVM.selectedPersonId = null },
                                onToggleWave = { toggleWave(person) },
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

        // Floating Glassmorphic Event Detail Overlay
        mapVM.detailEvent?.let { ev ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { mapVM.detailEvent = null },
                    ),
                contentAlignment = Alignment.BottomCenter,
            ) {
                EventDetailSheetView(
                    event = ev,
                    place = mapVM.placeById(ev.placeId),
                    dayHeader = mapVM.formattedDayHeader(ev.dayOffset),
                    isSaved = ev.id in mapVM.savedEventIds,
                    selectedReaction = mapVM.eventReactions[ev.id],
                    isDark = isDark,
                    onToggleSave = {
                        val saved = mapVM.toggleSaved(ev)
                        router.showToast(if (saved) "${ev.title} gemerkt" else "${ev.title} entfernt")
                        mapVM.detailEvent = null
                    },
                    onSelectReaction = { emoji ->
                        mapVM.setEventReaction(ev.id, emoji)
                        router.showToast("Reaktion „${emoji.label}“ für ${ev.title}")
                    },
                    onShowOnMap = {
                        mapVM.focusOnPlace(mapVM.placeById(ev.placeId), event = ev)
                        router.activeRoute = AppRoute.MAP
                    },
                    onClose = { mapVM.detailEvent = null },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
        }

        // Floating Glassmorphic Event Composer Overlay
        if (mapVM.composerOpen && !mapVM.isPickingLocationOnMap) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.54f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { mapVM.composerOpen = false },
                    ),
                contentAlignment = Alignment.BottomCenter,
            ) {
                EventComposerModalView(
                    mapVM = mapVM,
                    people = discoveryVM.people,
                    isDark = isDark,
                    onPreviewPlaceOnMap = { place ->
                        mapVM.selectComposerPlace(place)
                        router.activeRoute = AppRoute.MAP
                        mapVM.isPickingLocationOnMap = true
                    },
                    onStartPickingLocationOnMap = {
                        router.activeRoute = AppRoute.MAP
                        mapVM.isPickingLocationOnMap = true
                    },
                    onSubmit = {
                        scope.launch {
                            val ev = mapVM.submitComposerEvent()
                            router.showToast("„${ev.title}“ veröffentlicht")
                        }
                    },
                    onClose = { mapVM.composerOpen = false },
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
                )
            }
        }

        // Toast Banner
        router.toastMessage?.let { toast ->
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.cardSurface(isDark).copy(alpha = 0.94f))
                    .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(percent = 50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(16.dp))
                Text(toast, style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    // Bottom Sheets
    if (router.voiceModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { router.voiceModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            VoiceImpulseModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onSelectPhrase = ::handleImpulse,
                onOpenVoiceSelector = { friendWaveVM.voiceSelectorModalOpen = true },
                onClose = { router.voiceModalOpen = false },
            )
        }
    }

    if (router.topMatchModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { router.topMatchModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            TopMatchModalView(router = router, discoveryVM = discoveryVM, onOpenMap = { router.activeRoute = AppRoute.MAP })
        }
    }

    if (router.kineticModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { router.kineticModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            KineticMedalsModalView(router = router, profileVM = profileVM)
        }
    }

    if (router.waveTuneModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { router.waveTuneModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            WaveTuneModalView(router = router)
        }
    }

    if (router.locationModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { router.locationModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            LocationPickerModalView(router = router, onSelectArea = { area -> mapVM.activeNeighborhoodId = area })
        }
    }

    meetingsVM.activeVideoMeeting?.let { meeting ->
        ModalBottomSheet(
            onDismissRequest = { meetingsVM.activeVideoMeetingId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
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
        ModalBottomSheet(
            onDismissRequest = { router.stampBreakdownMemberIds = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            IdentityStampBreakdownModalView(
                memberIds = ids,
                discoveryVM = discoveryVM,
                isDark = isDark,
                onClose = { router.stampBreakdownMemberIds = null },
            )
        }
    }

    if (friendWaveVM.authModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { friendWaveVM.authModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            SupabaseAuthModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onToast = { router.showToast(it) },
                onClose = { friendWaveVM.authModalOpen = false },
            )
        }
    }

    if (friendWaveVM.oralModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { friendWaveVM.oralModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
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
        ModalBottomSheet(
            onDismissRequest = { friendWaveVM.activeSafetyVerdict = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            SafetyShieldAlertModalView(
                verdict = verdict,
                isDark = isDark,
                onDismiss = { friendWaveVM.activeSafetyVerdict = null },
            )
        }
    }

    if (friendWaveVM.voiceSelectorModalOpen) {
        ModalBottomSheet(
            onDismissRequest = { friendWaveVM.voiceSelectorModalOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WaveyPalette.cardSurface(isDark),
        ) {
            WaveyVoiceSelectorModalView(
                friendWaveVM = friendWaveVM,
                isDark = isDark,
                onClose = { friendWaveVM.voiceSelectorModalOpen = false },
            )
        }
    }
}

@Composable
private fun InteriorHeader(router: AppRouterViewModel, discoveryVM: DiscoveryViewModel) {
    val isDark = router.isDark
    val headerBg = Color.fromHex(if (isDark) "#16191B" else "#FAF6F0").copy(alpha = 0.95f)
    val headerBorder = Color.fromHex(if (isDark) "#2D3033" else "#D3C6B8")
    val circleBtnBg = Color.fromHex(if (isDark) "#1E2224" else "#EFE9E1")
    val circleBtnBorder = Color.fromHex(if (isDark) "#383C3F" else "#C5B8AA")
    val titleColor = Color.fromHex(if (isDark) "#F3ECE4" else "#261D1A")
    val kickerColor = Color.fromHex(if (isDark) "#C99853" else "#B3644B")

    Column(modifier = Modifier.fillMaxWidth().background(headerBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(33.dp)
                    .clip(CircleShape)
                    .background(circleBtnBg)
                    .border(1.dp, circleBtnBorder, CircleShape)
                    .clickable {
                        if ((router.activeRoute == AppRoute.MATCHES || router.activeRoute == AppRoute.NEARBY) && discoveryVM.selectedPersonId != null) {
                            discoveryVM.selectedPersonId = null
                        } else {
                            discoveryVM.selectedPersonId = null
                            router.activeRoute = AppRoute.HOME
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Zurück", tint = titleColor, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val kickerText = if ((router.activeRoute == AppRoute.MATCHES || router.activeRoute == AppRoute.NEARBY) && discoveryVM.selectedPerson != null) {
                    "KIEZ-PROFIL · ${discoveryVM.selectedPerson?.area ?: router.currentAreaName}".uppercase()
                } else {
                    "FM 88.4 · ${router.currentAreaName}".uppercase()
                }
                Text(kickerText, style = WaveyTypography.mono(9f, FontWeight.SemiBold).copy(letterSpacing = 1.1.sp), color = kickerColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(discoveryVM.selectedPerson?.name ?: router.activeRoute.title, style = WaveyTypography.serif(21f), color = titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(33.dp)
                        .clip(CircleShape)
                        .background(circleBtnBg)
                        .border(1.dp, circleBtnBorder, CircleShape)
                        .clickable { router.isDark = !router.isDark },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Theme",
                        tint = Color.fromHex(if (isDark) "#C99853" else "#562617"),
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (router.activeRoute != AppRoute.HUB) {
                    Box(
                        modifier = Modifier
                            .size(33.dp)
                            .clip(CircleShape)
                            .background(circleBtnBg)
                            .border(1.dp, circleBtnBorder, CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.HUB
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Hub", tint = Color.fromHex(if (isDark) "#7EC4CF" else "#2A5C66"), modifier = Modifier.size(16.dp))
                    }
                }

                if (router.activeRoute != AppRoute.PROFILE) {
                    Box(
                        modifier = Modifier
                            .size(33.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex(if (isDark) "#262119" else "#3E92A3"))
                            .border(1.dp, if (isDark) Color.fromHex("#C99853").copy(alpha = 0.70f) else Color.fromHex("#562617"), CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.PROFILE
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("LU", style = WaveyTypography.mono(10f), color = Color.fromHex(if (isDark) "#E8C084" else "#FAF6F0"))
                    }
                }

                Row(
                    modifier = Modifier
                        .height(33.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex(if (isDark) "#1B2A2E" else "#261D1A"))
                        .border(1.dp, if (isDark) Color.fromHex("#3E92A3").copy(alpha = 0.60f) else Color.fromHex("#261D1A"), RoundedCornerShape(percent = 50))
                        .clickable {
                            discoveryVM.selectedPersonId = null
                            router.activeRoute = AppRoute.HOME
                        }
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val fg = Color.fromHex(if (isDark) "#9ED5DF" else "#FAF6F0")
                    Icon(Icons.Filled.Waves, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                    Text("Welle", style = WaveyTypography.body(11.5f, FontWeight.Bold), color = fg)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(headerBorder))
    }
}
