package com.wavey.ui.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.data.SeedPeopleData
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun TopMatchModalView(
    router: AppRouterViewModel,
    discoveryVM: DiscoveryViewModel,
    onOpenMap: () -> Unit,
) {
    val isDark = router.isDark
    val match = SeedPeopleData.highPrecisionMatches[router.topMatchIndex % SeedPeopleData.highPrecisionMatches.size]
    val sent = match.id in router.sentTopMatchIds

    EditorialModalContainer(
        kicker = "${match.freqCode} · ${match.precisionLabel}",
        title = match.title,
        isDark = isDark,
        onClose = { router.topMatchModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row {
                    match.memberIds.mapNotNull { discoveryVM.personById(it) }.forEachIndexed { idx, person ->
                        ProfileAvatarView(
                            person = person,
                            size = 44.dp,
                            teardropFrame = true,
                            isDark = isDark,
                            modifier = Modifier.offset(x = (-8 * idx).dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { router.topMatchIndex += 1 }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(13.dp))
                    Text("Nächster Kanal", style = WaveyTypography.mono(10f), color = WaveyPalette.primaryText(isDark))
                }
            }

            Text(match.description, style = WaveyTypography.body(13f), color = WaveyPalette.primaryText(isDark))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.petrol)
                        .clickable {
                            val nowSent = router.toggleSentTopMatch(match.id)
                            router.showToast(if (nowSent) "Welle an ${match.title} gesendet" else "Welle zurückgezogen")
                        },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (sent) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = WaveyPalette.ivory,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(if (sent) "Welle gesendet" else "Welle senden", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.ivory)
                }

                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable {
                            router.topMatchModalOpen = false
                            onOpenMap()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("3D-Karte", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
            }
        }
    }
}
