package com.wavey.ui.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun VideoVerificationControls(
    userConfirmed: Boolean,
    partnerConfirmed: Boolean,
    partnerLabel: String,
    confirmCount: Int,
    isDark: Boolean,
    onConfirmUser: () -> Unit,
    onConfirmPartner: () -> Unit,
    onClose: () -> Unit,
) {
    // Dual Confirmation Progress Bridge
    Row(modifier = Modifier.fillMaxWidth().height(7.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(percent = 50))
                .background(if (userConfirmed) WaveyPalette.sage else WaveyPalette.subtleSurface(isDark)),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(percent = 50))
                .background(if (partnerConfirmed) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark)),
        )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (userConfirmed) WaveyPalette.sage else WaveyPalette.subtleSurface(isDark))
                .clickable(onClick = onConfirmUser),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (userConfirmed) Icons.Filled.Check else Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = if (userConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = if (userConfirmed) "Du bestätigt ✓" else "1. Du bestätigst",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = if (userConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (partnerConfirmed) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                .clickable(onClick = onConfirmPartner),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (partnerConfirmed) Icons.Filled.Check else Icons.Filled.Videocam,
                contentDescription = null,
                tint = if (partnerConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = if (partnerConfirmed) "$partnerLabel ✓" else "2. $partnerLabel",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = if (partnerConfirmed) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "DSGVO Zero-Recording · Kein Video wird gespeichert",
            style = WaveyTypography.body(10.5f),
            color = WaveyPalette.secondaryText(isDark),
            modifier = Modifier.weight(1f),
        )
        if (confirmCount == 2) {
            Text(
                text = "Fertig →",
                style = WaveyTypography.mono(11f),
                color = WaveyPalette.sage,
                modifier = Modifier.clickable(onClick = onClose).padding(4.dp),
            )
        }
    }
}
