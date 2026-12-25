package com.wavey.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.fromHex

@Composable
internal fun FallbackArt(stampKind: FlatStampKind) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.fromHex("#1D3035"),
                        Color.fromHex(stampKind.diskHex).copy(alpha = 0.55f),
                        Color.fromHex("#26201D"),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        WaveyFlatStampView(kind = stampKind, size = 46.dp, modifier = Modifier.alpha(0.92f))
    }
}
