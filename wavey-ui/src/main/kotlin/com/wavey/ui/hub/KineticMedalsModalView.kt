package com.wavey.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.profile.ProfileHubViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import java.util.Locale

@Composable
fun KineticMedalsModalView(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
) {
    val isDark = router.isDark
    EditorialModalContainer(
        kicker = "WELLEN-KAPSEL & STAMMGAST-MEDAILLEN",
        title = "Kinetic VU & Kiez-Echo",
        isDark = isDark,
        onClose = { router.kineticModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = FlatStampKind.KAPSEL, size = 34.dp)
                Text(
                    text = "${String.format(Locale.GERMANY, "%.1f", profileVM.kineticKm)} von 2,0 km",
                    style = WaveyTypography.serif(24f),
                    color = WaveyPalette.primaryText(isDark),
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "+400 m simulieren",
                    style = WaveyTypography.body(11.5f, FontWeight.Bold),
                    color = WaveyPalette.ivory,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.sage)
                        .clickable { router.showToast(profileVM.simulateWalk400m()) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }

            profileVM.medals.forEach { medal ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WaveyFlatStampView(kind = FlatStampKind.STAMMGAST, size = 28.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(medal.placeName, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                        Text(medal.perkLabel, style = WaveyTypography.body(11f), color = WaveyPalette.secondaryText(isDark))
                    }
                    Text(
                        text = medal.tier,
                        style = WaveyTypography.mono(10f),
                        color = WaveyPalette.ochre,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(WaveyPalette.ochre.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
