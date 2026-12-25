package com.wavey.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun CommunityIdentityStampView(
    members: List<Person>,
    verifications: Map<String, IdentityVerification>,
    isDark: Boolean,
    compact: Boolean = false,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isGroup = members.size > 1
    val totalCount = members.sumOf { verifications[it.id]?.count ?: 8 }
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) Color.fromHex("#152218") else Color.fromHex("#EBF4E8"), shape)
            .border(1.5.dp, WaveyPalette.sage.copy(alpha = 0.55f), shape)
            .let { if (onTap != null) it.clickable(onClick = onTap) else it }
            .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 8.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = if (compact) 28.dp else 34.dp)

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (isGroup) "GRUPPEN-ECHTHEITSSIEGEL" else "GEMEINSCHAFTS-SIEGEL",
                style = WaveyTypography.mono(9.5f),
                color = if (isDark) Color.fromHex("#B8D8B0") else Color.fromHex("#254D1E"),
            )
            Text(
                text = if (isGroup) {
                    "$totalCount Personen haben diese Runde bestätigt"
                } else {
                    "$totalCount Personen haben die Identität bestätigt"
                },
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = WaveyPalette.primaryText(isDark),
            )
        }

        Text(
            text = "✓ $totalCount",
            style = WaveyTypography.mono(10f),
            color = if (isDark) Color.fromHex("#C5E3BE") else WaveyPalette.ivory,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isDark) WaveyPalette.sage.copy(alpha = 0.28f) else WaveyPalette.sage)
                .padding(horizontal = 7.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun EditorialModalContainer(
    kicker: String,
    title: String,
    isDark: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(WaveyPalette.cardSurface(isDark))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = kicker,
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.accentLabel(isDark),
                )
                Text(
                    text = title,
                    style = WaveyTypography.serif(26f),
                    color = WaveyPalette.primaryText(isDark),
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .border(1.5.dp, WaveyPalette.border(isDark), RoundedCornerShape(10.dp))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Schließen",
                    tint = WaveyPalette.primaryText(isDark),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        HorizontalDivider(color = WaveyPalette.border(isDark).copy(alpha = 0.45f))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            content = content,
        )
    }
}
