package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wavey.core.map.CalendarEvent
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlin.math.ln

@Composable
internal fun DuUserMarkerView() {
    Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(WaveyPalette.petrol.copy(alpha = 0.28f)))
        Box(
            modifier = Modifier
                .size(29.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(WaveyPalette.petrol)
                .border(2.dp, WaveyPalette.ivory, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("DU", style = WaveyTypography.mono(9.5f), color = WaveyPalette.ivory)
        }
    }
}

@Composable
internal fun GhostEventPinView(event: CalendarEvent, dateBadge: String, isDark: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        WaveyFlatStampView(
            kind = event.stampKind,
            size = 28.dp,
            modifier = Modifier.alpha(0.88f).border(1.dp, WaveyPalette.ivory.copy(alpha = 0.55f), CircleShape),
        )
        Text(
            text = dateBadge,
            style = WaveyTypography.mono(8.5f),
            color = if (isDark) WaveyPalette.ivory.copy(alpha = 0.88f) else Color.fromHex("#221B18"),
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(if (isDark) Color.fromHex("#121A1D").copy(alpha = 0.78f) else Color.fromHex("#FAF6F0").copy(alpha = 0.85f))
                .padding(horizontal = 5.dp, vertical = 1.5.dp),
        )
        Box(modifier = Modifier.width(1.5.dp).height(8.dp).background(WaveyPalette.ivory.copy(alpha = 0.45f)))
    }
}

internal fun distanceToZoom(distanceMeters: Double): Float {
    val clamped = distanceMeters.coerceIn(400.0, 20_000.0)
    return (16.2 - ln(clamped / 800.0) / ln(2.0)).toFloat().coerceIn(11.5f, 18.5f)
}
