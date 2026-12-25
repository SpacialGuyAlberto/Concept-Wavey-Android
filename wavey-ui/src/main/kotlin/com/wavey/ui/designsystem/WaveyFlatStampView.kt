package com.wavey.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.WaveyPalette

@Composable
fun WaveyFlatStampView(
    kind: FlatStampKind,
    size: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        WaveyFlatStampArtwork.draw(kind, this)
    }
}

enum class QuadMenuIconKind {
    MAP,
    CALENDAR,
    MATCHES,
    NEARBY;

    val diskColor: Color
        get() = when (this) {
            MAP -> WaveyPalette.petrol
            CALENDAR -> WaveyPalette.ochre
            MATCHES -> WaveyPalette.plum
            NEARBY -> WaveyPalette.sage
        }

    val icon: ImageVector
        get() = when (this) {
            MAP -> Icons.Filled.Map
            CALENDAR -> Icons.Filled.CalendarMonth
            MATCHES -> Icons.Filled.AutoAwesome
            NEARBY -> Icons.Filled.Sensors
        }
}

@Composable
fun QuadMenuStampView(
    kind: QuadMenuIconKind,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(kind.diskColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = kind.icon,
            contentDescription = null,
            tint = WaveyPalette.ivory,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}
