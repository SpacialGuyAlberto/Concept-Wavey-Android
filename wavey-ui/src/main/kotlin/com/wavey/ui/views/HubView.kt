package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wavey.core.models.FlatStampKind
import com.wavey.ui.designsystem.AnalogReactionCapsuleBar
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.QuadMenuIconKind
import com.wavey.ui.designsystem.QuadMenuStampView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.FriendWaveViewModel
import com.wavey.ui.viewmodels.MeetingsViewModel
import com.wavey.ui.viewmodels.ProfileHubViewModel
import java.util.Locale
import kotlin.math.roundToInt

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

        // 5. Kinetic VU Card
        val filledCount = ((profileVM.kineticKm / 2.0) * 10.0).roundToInt()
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
                Text("03 · KINETIC VU-METER", style = WaveyTypography.mono(10f), color = WaveyPalette.accentLabel(isDark))
                Spacer(modifier = Modifier.weight(1f))
                Text("+${profileVM.visibilityBoostMin} MIN BOOST", style = WaveyTypography.mono(10f), color = WaveyPalette.sage)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = FlatStampKind.KAPSEL, size = 34.dp)
                Text(
                    text = "${String.format(Locale.GERMANY, "%.1f", profileVM.kineticKm)} / 2,0 km",
                    style = WaveyTypography.serif(26f),
                    color = WaveyPalette.primaryText(isDark),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text("${profileVM.hatchedCapsules} KAPSELN", style = WaveyTypography.mono(10.5f), color = WaveyPalette.secondaryText(isDark))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (idx in 0 until 10) {
                    val col = when {
                        idx < 5 -> WaveyPalette.sage
                        idx < 8 -> WaveyPalette.ochre
                        else -> WaveyPalette.terracotta
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (idx < filledCount) col else WaveyPalette.subtleSurface(isDark)),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { router.kineticModalOpen = true },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Medication, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                    Text("Kapsel & Echo", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.terracotta)
                        .clickable(onClick = onOpenTischeOnMap),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text("4er-Tisch (3/4)", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
            }
        }

        // 6. Quick Nav Grid
        val navItems = listOf(
            Triple(AppRoute.MAP, QuadMenuIconKind.MAP, "3D-Karte"),
            Triple(AppRoute.CALENDAR, QuadMenuIconKind.CALENDAR, "Kalender"),
            Triple(AppRoute.MATCHES, QuadMenuIconKind.MATCHES, "Resonanz"),
            Triple(AppRoute.NEARBY, QuadMenuIconKind.NEARBY, "Nähe"),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            navItems.forEach { (route, kind, title) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(WaveyPalette.cardSurface(isDark))
                        .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(16.dp))
                        .clickable { router.activeRoute = route }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    QuadMenuStampView(kind = kind, size = 28.dp)
                    Text(title, style = WaveyTypography.body(11f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
            }
        }

        // 7. Direct Impulse Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(percent = 50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (router.hubInput.isEmpty()) {
                    Text(
                        text = "Direkter Impuls (z. B. spontan, tisch)…",
                        style = WaveyTypography.body(12.5f),
                        color = WaveyPalette.secondaryText(isDark),
                    )
                }
                BasicTextField(
                    value = router.hubInput,
                    onValueChange = { router.hubInput = it },
                    singleLine = true,
                    textStyle = WaveyTypography.body(12.5f).copy(color = WaveyPalette.primaryText(isDark)),
                    cursorBrush = SolidColor(WaveyPalette.petrol),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val value = router.hubInput
                            router.hubInput = ""
                            onSubmitImpulse(value)
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.petrol)
                    .clickable {
                        val value = router.hubInput
                        router.hubInput = ""
                        onSubmitImpulse(value)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = "Senden", tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
            }
        }
    }
}
