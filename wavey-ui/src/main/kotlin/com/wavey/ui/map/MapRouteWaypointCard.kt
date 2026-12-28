package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.map.RouteWaypoint
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun WaypointNodeCard(
    wp: RouteWaypoint,
    index: Int,
    total: Int,
    isEditing: Boolean,
    isDark: Boolean,
    onShiftTime: (Int) -> Unit,
    onToggleEditor: () -> Unit,
    onRemove: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    val badge = when {
        index == 0 -> "START"
        index == total - 1 -> "ZIEL"
        else -> "#${index + 1}"
    }
    val highlight = if (wp.isSpecialSubEvent) WaveyPalette.ochre else if (isEditing) theme.accent else theme.modalBorder

    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(theme.cardSurface)
            .border(1.dp, highlight, RoundedCornerShape(14.dp))
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(badge, style = WaveyTypography.mono(8.5f), color = if (wp.isSpecialSubEvent) WaveyPalette.ochre else theme.accent)
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Entfernen",
                tint = theme.secondaryText,
                modifier = Modifier.size(13.dp).clickable(onClick = onRemove),
            )
        }
        Text(wp.label, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = theme.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier.size(22.dp).clip(CircleShape).background(theme.subtleSurface).clickable { onShiftTime(-5) },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Remove, contentDescription = "-5 Min", tint = theme.primaryText, modifier = Modifier.size(12.dp)) }
            Text(wp.timeLabel, style = WaveyTypography.mono(10.5f), color = theme.primaryText)
            Box(
                modifier = Modifier.size(22.dp).clip(CircleShape).background(theme.subtleSurface).clickable { onShiftTime(5) },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Add, contentDescription = "+5 Min", tint = theme.primaryText, modifier = Modifier.size(12.dp)) }
        }

        Text(
            text = wp.activityNote.ifBlank { "+ Pause / Aktivität" },
            style = WaveyTypography.body(10.5f, if (wp.activityNote.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal),
            color = if (wp.isSpecialSubEvent) WaveyPalette.ochre else if (wp.activityNote.isNotBlank()) theme.accent else theme.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(theme.subtleSurface)
                .clickable(onClick = onToggleEditor)
                .padding(horizontal = 7.dp, vertical = 4.dp),
        )
    }
}
