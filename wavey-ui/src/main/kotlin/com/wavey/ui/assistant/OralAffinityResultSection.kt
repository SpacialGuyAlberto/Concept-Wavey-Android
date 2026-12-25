package com.wavey.ui.assistant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.friendwave.OralAffinityResult
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun OralAffinityResultSection(
    result: OralAffinityResult,
    isDark: Boolean,
    teal: Color,
    coral: Color,
    onRetry: () -> Unit,
    onApply: () -> Unit,
) {
    Text(result.archetype, style = WaveyTypography.serif(25f), color = WaveyPalette.primaryText(isDark))
    Text(result.summary, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))

    if (result.traits.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            result.traits.take(4).forEach { trait ->
                Text(
                    text = trait,
                    style = WaveyTypography.mono(9.5f),
                    color = teal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(teal.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OralAffinityResult.dimensionLabels.take(6).forEachIndexed { idx, label ->
            val score = result.vector12d.getOrElse(idx) { 0.25 }.coerceIn(0.0, 1.0)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = WaveyTypography.body(11.5f), color = WaveyPalette.primaryText(isDark))
                    Text("${(score * 100).toInt()}%", style = WaveyTypography.mono(10f), color = teal)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(WaveyPalette.subtleSurface(isDark)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = score.toFloat().coerceIn(0.08f, 1f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (idx % 2 == 0) teal else coral),
                    )
                }
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.subtleSurface(isDark))
                .clickable(onClick = onRetry),
            contentAlignment = Alignment.Center,
        ) {
            Text("Repetir test", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(teal)
                .clickable(onClick = onApply),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aplicar al mapa", style = WaveyTypography.body(12f, FontWeight.Bold), color = Color(0xFF0B131A))
        }
    }
}
