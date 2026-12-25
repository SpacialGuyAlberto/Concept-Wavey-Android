package com.wavey.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun DiscoverActivityCard(
    isDark: Boolean,
    activity: ActivityIdea,
    isSelected: Boolean,
    onOpenMaps: () -> Unit,
    onSelect: () -> Unit,
) {
    val accent = WaveyPalette.accentLabel(isDark)
    DiscoverCardSurface(isDark = isDark) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.subtleSurface(isDark)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(activity.icon, contentDescription = null, tint = accent)
            }
            Text(
                text = activity.category,
                color = WaveyPalette.secondaryText(isDark),
                style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = activity.title,
            color = WaveyPalette.primaryText(isDark),
            style = WaveyTypography.display(size = 20f, weight = FontWeight.Bold),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = activity.detail,
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 14f).copy(lineHeight = 20.sp),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenMaps)
                .padding(vertical = 8.dp),
        ) {
            Text(text = activity.link, color = accent, style = WaveyTypography.body(size = 14f, weight = FontWeight.Bold))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onSelect,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isSelected) accent else WaveyPalette.border(isDark)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isSelected) WaveyPalette.subtleSurface(isDark) else Color.Transparent,
                contentColor = WaveyPalette.primaryText(isDark),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Text(
                text = if (isSelected) "Einladung ausgewählt" else "Einladung vorbereiten",
                style = WaveyTypography.body(size = 14f, weight = FontWeight.Bold),
            )
        }
    }
}

@Composable
internal fun InvitationDraftCard(isDark: Boolean, activity: ActivityIdea, onOpenDraft: () -> Unit) {
    DiscoverCardSurface(isDark = isDark) {
        Text(
            text = "Deine Einladung: ${activity.title}",
            color = WaveyPalette.primaryText(isDark),
            style = WaveyTypography.body(size = 16f, weight = FontWeight.Bold),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Ergänze Ort und Zeit in deinem E-Mail-Entwurf. Wavey verschickt nichts.",
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 14f),
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onOpenDraft,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WaveyPalette.petrol,
                contentColor = WaveyPalette.ivory,
            ),
        ) {
            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
            Text("E-Mail-Entwurf öffnen", style = WaveyTypography.body(size = 14f, weight = FontWeight.Bold))
        }
    }
}

@Composable
private fun DiscoverCardSurface(isDark: Boolean, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = WaveyPalette.cardSurface(isDark),
        border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) { content() }
    }
}
