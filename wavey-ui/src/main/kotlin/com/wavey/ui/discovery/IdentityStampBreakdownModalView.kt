package com.wavey.ui.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun IdentityStampBreakdownModalView(
    memberIds: List<String>,
    discoveryVM: DiscoveryViewModel,
    isDark: Boolean,
    onClose: () -> Unit,
) {
    EditorialModalContainer(
        kicker = "ECHTHEIT DURCH ECHTE MENSCHEN",
        title = "Gemeinschafts-Siegel",
        isDark = isDark,
        onClose = onClose,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Kein anonymer Algorithmus: Dieses Siegel zählt, wie viele echte Nachbarn die Identität persönlich vor Ort im Kiez oder per kurzem Live-Video-Check bestätigt haben.",
                style = WaveyTypography.body(12f),
                color = WaveyPalette.secondaryText(isDark),
            )

            memberIds.mapNotNull { discoveryVM.personById(it) }.forEach { person ->
                val meta = discoveryVM.verifications[person.id]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color.fromHex("#141E17") else Color.fromHex("#EEF5EC"))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatarView(person = person, size = 38.dp, teardropFrame = true, isDark = isDark)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(person.name, style = WaveyTypography.body(13.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                            Text("${meta?.count ?: 9} Personen bestätigten die Identität", style = WaveyTypography.mono(10f), color = WaveyPalette.sage)
                        }
                        WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = 28.dp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "☕ ${meta?.inPersonCount ?: 7}× vor Ort",
                            style = WaveyTypography.body(11f, FontWeight.SemiBold),
                            color = WaveyPalette.primaryText(isDark),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WaveyPalette.subtleSurface(isDark))
                                .padding(7.dp),
                        )
                        Text(
                            text = "📹 ${meta?.videoCount ?: 2}× Video-Check",
                            style = WaveyTypography.body(11f, FontWeight.SemiBold),
                            color = WaveyPalette.primaryText(isDark),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WaveyPalette.subtleSurface(isDark))
                                .padding(7.dp),
                        )
                    }
                }
            }
        }
    }
}
