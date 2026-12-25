package com.wavey.ui.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun DiscoveryTabButton(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    tint: Color = WaveyPalette.petrol,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val contentColor = when {
        selected -> WaveyPalette.ivory
        tint == WaveyPalette.sage -> WaveyPalette.sage
        else -> WaveyPalette.secondaryText(isDark)
    }
    Row(
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(if (selected) tint else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(12.dp))
        Text(title, style = WaveyTypography.body(10.5f, FontWeight.Bold), color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun PreliminaryUserCard(
    person: Person,
    isMatchesMode: Boolean,
    resonancePct: Int,
    verifiedCount: Int,
    isWaved: Boolean,
    isDark: Boolean,
    onOpenProfile: () -> Unit,
    onToggleWave: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.2.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenProfile)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatarView(
            person = person,
            size = 64.dp,
            teardropFrame = true,
            showLiveDot = person.isLiveNow,
            isDark = isDark,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isMatchesMode) "$resonancePct% Resonanz · ${person.area}" else "${person.distanceLabel} · ${person.spot}",
                    style = WaveyTypography.body(11f, FontWeight.SemiBold),
                    color = WaveyPalette.petrol,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (verifiedCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.sage.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = WaveyPalette.sage, modifier = Modifier.size(10.dp))
                        Text("${verifiedCount}×", style = WaveyTypography.mono(9.5f), color = WaveyPalette.sage)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                Text(person.name, style = WaveyTypography.serif(24f), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${person.age}", style = WaveyTypography.body(14f, FontWeight.Medium), color = WaveyPalette.secondaryText(isDark))
            }

            Text(
                text = person.tags.joinToString(" · "),
                style = WaveyTypography.body(12f, FontWeight.Medium),
                color = WaveyPalette.secondaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isWaved) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                .clickable(onClick = onToggleWave),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isWaved) Icons.Filled.Check else Icons.Filled.Waves,
                contentDescription = "Welle senden",
                tint = if (isWaved) WaveyPalette.ivory else WaveyPalette.petrol,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
