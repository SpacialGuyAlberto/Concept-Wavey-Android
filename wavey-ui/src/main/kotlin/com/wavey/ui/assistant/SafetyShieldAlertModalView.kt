package com.wavey.ui.assistant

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.friendwave.SafetyShieldVerdict
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun SafetyShieldAlertModalView(
    verdict: SafetyShieldVerdict,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val accent = if (verdict.isSelfHarm) Color(0xFF0EA5A4) else Color(0xFFEF4444)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(verdict.title, style = WaveyTypography.serif(22f), color = WaveyPalette.primaryText(isDark))
        }
        Text(verdict.message, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))
        verdict.helplineBadge?.let { helpline ->
            Text(
                text = helpline,
                style = WaveyTypography.mono(11f),
                color = WaveyPalette.ivory,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent)
                    .padding(12.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.subtleSurface(isDark))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Text("Entendido", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
