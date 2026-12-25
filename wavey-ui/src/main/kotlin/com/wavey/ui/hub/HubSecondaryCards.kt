package com.wavey.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.designsystem.QuadMenuIconKind
import com.wavey.ui.designsystem.QuadMenuStampView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.profile.ProfileHubViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun HubSecondaryCards(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    onOpenTischeOnMap: () -> Unit,
    onSubmitImpulse: (String) -> Unit,
) {
    val isDark = router.isDark
    val filledCount = ((profileVM.kineticKm / 2.0) * 10.0).roundToInt()

    // 5. Kinetic VU Card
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
