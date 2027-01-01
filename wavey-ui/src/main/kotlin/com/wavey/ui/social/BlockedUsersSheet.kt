package com.wavey.ui.social

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun BlockedUsersSheet(
    blockedProfileIds: Set<String>,
    personById: (String) -> Person?,
    isDark: Boolean,
    onUnblockUser: (String) -> Unit,
    onClose: () -> Unit,
) {
    val bg = if (isDark) Color.fromHex("#171A1C") else WaveyPalette.ivory
    val cardBg = if (isDark) Color.fromHex("#1E2224") else Color.fromHex("#F2ECE3")
    val border = if (isDark) Color.fromHex("#2E3235") else Color.fromHex("#CFC2B4")
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val kicker = if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta
    val petrolFg = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight
    val petrolBg = if (isDark) Color.fromHex("#152023") else Color.fromHex("#E4EFF1")
    val petrolBorder = if (isDark) Color.fromHex("#2E484F") else WaveyPalette.petrol.copy(alpha = 0.4f)

    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp, max = 560.dp).background(bg)
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SafetySheetHeader("TRUST & SAFETY · KIEZ", "Blockierte Kontakte (${blockedProfileIds.size})", kicker, primary, muted, cardBg, border, onClose)

        if (blockedProfileIds.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cardBg)
                    .border(1.dp, border, RoundedCornerShape(18.dp)).padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Keine blockierten Nutzer im Moment.", style = WaveyTypography.body(12f), color = muted, textAlign = TextAlign.Center)
            }
        } else {
            blockedProfileIds.forEach { id ->
                val person = personById(id)
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cardBg)
                        .border(1.dp, border, RoundedCornerShape(18.dp)).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (person != null) {
                        CompactTeardropAvatar(person = person, size = 38.dp, isDark = isDark)
                    } else {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(WaveyPalette.petrol.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(id.take(2).uppercase(), style = WaveyTypography.mono(11f, FontWeight.Bold), color = primary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(person?.name ?: id, style = WaveyTypography.body(13.5f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (person != null) "${person.spot} · ${person.area}" else "Blockiertes Profil", style = WaveyTypography.body(11f), color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(
                        modifier = Modifier.height(32.dp).clip(CircleShape).background(petrolBg)
                            .border(1.dp, petrolBorder, CircleShape).clickable { onUnblockUser(id) }.padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, tint = petrolFg, modifier = Modifier.size(12.dp))
                        Text("Entblocken", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = petrolFg)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SafetySheetHeader(
    kickerText: String,
    title: String,
    kickerColor: Color,
    primary: Color,
    muted: Color,
    closeBg: Color,
    border: Color,
    onClose: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(kickerText, style = WaveyTypography.mono(9.5f, FontWeight.Bold), color = kickerColor)
            Text(title, style = WaveyTypography.body(19f, FontWeight.SemiBold), color = primary)
        }
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(closeBg).border(1.dp, border, CircleShape).clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = muted, modifier = Modifier.size(15.dp))
        }
    }
}
