package com.wavey.ui.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.friendwave.VisibilitySettings
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import java.util.Locale

@Composable
internal fun FriendWaveVisibilityControls(
    visibility: VisibilitySettings,
    isDark: Boolean,
    teal: Color,
    onRadiusChange: (Double) -> Unit,
    onVisibleToggle: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Radio visible en mapa (sin RunPass)",
                style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                color = WaveyPalette.primaryText(isDark),
            )
            Text(
                text = String.format(Locale.US, "%.1f km", visibility.radiusKm),
                style = WaveyTypography.mono(10.5f),
                color = teal,
            )
        }
        Slider(
            value = visibility.radiusKm.toFloat(),
            onValueChange = { onRadiusChange(it.toDouble()) },
            valueRange = 0.5f..5.0f,
            colors = SliderDefaults.colors(
                thumbColor = teal,
                activeTrackColor = teal,
            ),
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (visibility.isInvisible) "Modo Privado (oculto)" else "Live Now en tu barrio",
            style = WaveyTypography.body(12f),
            color = WaveyPalette.secondaryText(isDark),
        )
        Switch(
            checked = !visibility.isInvisible,
            onCheckedChange = onVisibleToggle,
        )
    }
}
