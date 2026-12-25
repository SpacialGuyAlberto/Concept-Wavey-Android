package com.wavey.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.assistant.FriendWaveHubCard
import com.wavey.ui.assistant.FriendWaveViewModel
import com.wavey.ui.designsystem.AnalogReactionCapsuleBar
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.meetings.MeetingsViewModel
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.profile.ProfileHubViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun HubView(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    meetingsVM: MeetingsViewModel,
    friendWaveVM: FriendWaveViewModel,
    onOpenTischeOnMap: () -> Unit,
    onSubmitImpulse: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 0. Friend-Wave Supabase & 12D Oral Affinity Control Card
        FriendWaveHubCard(
            friendWaveVM = friendWaveVM,
            isDark = isDark,
            activeWaveTags = router.activeWaveTags,
            onOpenAuth = { friendWaveVM.authModalOpen = true },
            onOpenOralTest = { friendWaveVM.oralModalOpen = true },
            onOpenVoiceSelector = { friendWaveVM.voiceSelectorModalOpen = true },
            onToast = { router.showToast(it) },
        )

        // 1. Accepted Meetings Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(if (isDark) Color.fromHex("#17231B") else Color.fromHex("#EDF5EA"))
                .border(1.5.dp, WaveyPalette.sage.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "KEIN MATCH · VERBINDLICHE ZUSAGEN",
                    style = WaveyTypography.mono(9.5f),
                    color = if (isDark) Color.fromHex("#B9D9B1") else Color.fromHex("#244D1D"),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${meetingsVM.meetings.size} AKTIV",
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.ivory,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.sage)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Text("Personen & Gruppen erwarten dich", style = WaveyTypography.serif(25f), color = WaveyPalette.primaryText(isDark))
            Text(
                text = "Deine Treff-Anfragen wurden angenommen – inklusive Gemeinschafts-Siegel & Live Video-Check vorab.",
                style = WaveyTypography.body(12f),
                color = WaveyPalette.secondaryText(isDark),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.sage)
                        .clickable { router.activeRoute = AppRoute.TREFFEN },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text("Zusagen öffnen", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .border(1.dp, WaveyPalette.sage.copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                        .clickable {
                            val pending = meetingsVM.meetings.firstOrNull { !it.videoVerified } ?: meetingsVM.meetings.firstOrNull()
                            if (pending != null) meetingsVM.activeVideoMeetingId = pending.id
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                    Text("Video-Check", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
            }
        }

        // 2. Kiez Pass Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.5.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
                .clickable { router.activeRoute = AppRoute.PROFILE }
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileAvatarView(
                name = profileVM.profile.name,
                photoURL = profileVM.profile.photoURL,
                paletteHexes = profileVM.profile.paletteHexes,
                size = 48.dp,
                teardropFrame = true,
                isDark = isDark,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(profileVM.profile.memberCode, style = WaveyTypography.mono(9.5f), color = WaveyPalette.accentLabel(isDark))
                Text("${profileVM.profile.name} · Mein Kiez-Pass", style = WaveyTypography.serif(21f), color = WaveyPalette.primaryText(isDark))
                Text("2D-Visitenkarte, Stempel & Resonanz-Vektor", style = WaveyTypography.body(11.5f), color = WaveyPalette.secondaryText(isDark))
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(18.dp))
        }

        // 3. Daily Stamp Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("01 · DEIN 2D-STEMPEL HEUTE", style = WaveyTypography.mono(10f), color = WaveyPalette.accentLabel(isDark))
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = router.myDailyEmoji.label,
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.primaryText(isDark),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            AnalogReactionCapsuleBar(
                selected = router.myDailyEmoji,
                isDark = isDark,
                onSelect = { emoji ->
                    router.myDailyEmoji = emoji
                    router.showToast("Tages-Stempel aktiv: ${emoji.label}")
                },
            )
            Text(
                text = "Sende diese flachen 2D-Stempel als leise Reaktion auf Karten & Events.",
                style = WaveyTypography.body(11.5f),
                color = WaveyPalette.secondaryText(isDark),
                textAlign = TextAlign.Center,
            )
        }

        // 4. Active Frequency Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("02 · DEINE FREQUENZ", style = WaveyTypography.mono(10f), color = WaveyPalette.petrol)
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { router.locationModalOpen = true }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(12.dp))
                    Text(router.currentAreaName, style = WaveyTypography.mono(10f), color = WaveyPalette.primaryText(isDark))
                }
            }
            Text("${router.activeWaveTags.size} aktive Kanäle", style = WaveyTypography.serif(26f), color = WaveyPalette.primaryText(isDark))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                router.activeWaveTags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.subtleSurface(isDark))
                            .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WaveyFlatStampView(kind = FlatStampKind.forWaveTag(tag), size = 18.dp)
                        Text(tag, style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { router.waveTuneModalOpen = true },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                    Text("Einstimmen", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.petrol)
                        .clickable { router.topMatchModalOpen = true },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text("Top-Resonanz", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
            }
        }

        HubSecondaryCards(
            router = router,
            profileVM = profileVM,
            onOpenTischeOnMap = onOpenTischeOnMap,
            onSubmitImpulse = onSubmitImpulse,
        )
    }
}
