package com.wavey.ui.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.core.meetings.AcceptedMeeting
import com.wavey.core.meetings.MeetingKind
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.launch

@Composable
fun AcceptedMeetingsView(
    router: AppRouterViewModel,
    meetingsVM: MeetingsViewModel,
    discoveryVM: DiscoveryViewModel,
    onLocateMeeting: (AcceptedMeeting) -> Unit,
    onOpenMemberProfile: (Person) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                WaveyFlatStampView(kind = FlatStampKind.VIDEO_CHECK, size = 36.dp)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ECHTE VERABREDUNGEN · KEIN SWIPE-MATCH", style = WaveyTypography.mono(9.5f), color = WaveyPalette.accentLabel(isDark))
                    Text(
                        text = "Personen & Gruppen, die deine konkrete Treff-Anfrage mit Ort & Uhrzeit angenommen haben.",
                        style = WaveyTypography.body(12f),
                        color = WaveyPalette.secondaryText(isDark),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterPill(
                        label = "Alle (${meetingsVM.meetings.size})",
                        active = meetingsVM.filterTab == MeetingFilterTab.ALL,
                        isDark = isDark,
                        onClick = { meetingsVM.filterTab = MeetingFilterTab.ALL },
                    )
                    FilterPill(
                        label = "Einzeln (${meetingsVM.meetings.count { it.kind == MeetingKind.PERSON }})",
                        active = meetingsVM.filterTab == MeetingFilterTab.PERSON,
                        isDark = isDark,
                        onClick = { meetingsVM.filterTab = MeetingFilterTab.PERSON },
                    )
                    FilterPill(
                        label = "Gruppen (${meetingsVM.meetings.count { it.kind == MeetingKind.GROUP }})",
                        active = meetingsVM.filterTab == MeetingFilterTab.GROUP,
                        isDark = isDark,
                        onClick = { meetingsVM.filterTab = MeetingFilterTab.GROUP },
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "+ Zusage",
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.ochre,
                    modifier = Modifier
                        .clickable {
                            scope.launch {
                                meetingsVM.simulateGroupAcceptance()
                                router.showToast("Neue Gruppen-Zusage eingetroffen!")
                            }
                        }
                        .padding(4.dp),
                )
            }
        }

        meetingsVM.filteredMeetings.forEach { meeting ->
            AcceptedMeetingCardView(
                meeting = meeting,
                members = meeting.memberIds.mapNotNull { discoveryVM.personById(it) },
                verifications = discoveryVM.verifications,
                isDark = isDark,
                onOpenVideoCheck = { meetingsVM.activeVideoMeetingId = meeting.id },
                onInspectStamp = { router.stampBreakdownMemberIds = meeting.memberIds },
                onLocateOnMap = { onLocateMeeting(meeting) },
                onOpenMemberProfile = onOpenMemberProfile,
            )
        }
    }
}
