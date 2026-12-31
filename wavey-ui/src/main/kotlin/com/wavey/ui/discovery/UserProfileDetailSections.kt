package com.wavey.ui.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.social.SocialRelationState
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun CommunitySealBanner(
    verifiedCount: Int,
    isDark: Boolean,
    primary: Color,
    glassPillBg: Color,
    onInspectIdentityStamp: () -> Unit,
) {
    val mossFg = if (isDark) Color.fromHex("#B7DBA8") else Color.fromHex("#2F5626")
    val mossBg = if (isDark) Color.fromHex("#1B2619").copy(alpha = 0.72f) else Color.fromHex("#E8F1E4")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(mossBg)
            .border(1.dp, WaveyPalette.sage.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
            .clickable(onClick = onInspectIdentityStamp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape).background(WaveyPalette.sage.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = mossFg, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("GEMEINSCHAFTS-SIEGEL", style = WaveyTypography.mono(9.5f, FontWeight.Bold), color = mossFg)
            Text(
                "$verifiedCount Personen haben die Identität bestätigt",
                style = WaveyTypography.body(11.5f, FontWeight.Medium),
                color = primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.clip(CircleShape).background(glassPillBg)
                .border(1.dp, WaveyPalette.sage.copy(alpha = 0.4f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = mossFg, modifier = Modifier.size(11.dp))
            Text("$verifiedCount", style = WaveyTypography.mono(10.5f, FontWeight.Bold), color = mossFg)
        }
    }
}

@Composable
internal fun SharedInterestsRow(tags: List<String>, activeWaveTags: List<String>, isDark: Boolean) {
    if (tags.isEmpty()) return
    val sharedSet = activeWaveTags.map { it.lowercase() }.toSet()
    val ordered = tags.sortedByDescending { it.lowercase() in sharedSet }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ordered.forEach { tag ->
            val isShared = tag.lowercase() in sharedSet
            val bg = when {
                isShared && isDark -> Color.fromHex("#141C1E").copy(alpha = 0.85f)
                isShared -> WaveyPalette.petrol.copy(alpha = 0.14f)
                else -> WaveyPalette.subtleSurface(isDark).copy(alpha = 0.72f)
            }
            val fg = when {
                isShared && isDark -> Color.fromHex("#9ED5DF")
                isShared -> Color.fromHex("#215863")
                else -> if (isDark) Color.fromHex("#A39E96") else Color.fromHex("#5A4B43")
            }
            val border = if (isShared) {
                WaveyPalette.petrol.copy(alpha = if (isDark) 0.6f else 0.45f)
            } else {
                WaveyPalette.border(isDark).copy(alpha = 0.8f)
            }
            Row(
                modifier = Modifier.clip(CircleShape).background(bg).border(1.dp, border, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isShared) Icon(Icons.Filled.Check, contentDescription = null, tint = fg, modifier = Modifier.size(11.dp))
                Text(tag, style = WaveyTypography.body(11f, FontWeight.SemiBold), color = fg)
            }
        }
    }
}

@Composable
internal fun ProfileActionRow(
    relationState: SocialRelationState?,
    isWaved: Boolean,
    hasAcceptedMeeting: Boolean,
    isDark: Boolean,
    onToggleWave: () -> Unit,
    onAcceptWave: ((String) -> Unit)?,
    onDeclineWave: ((String) -> Unit)?,
    onCancelWave: ((String) -> Unit)?,
    onRequestOrOpenMeeting: () -> Unit,
    onOpenOn3DMap: () -> Unit,
) {
    val petrolFg = if (isDark) Color.fromHex("#9ED5DF") else Color.fromHex("#215863")
    val petrolBg = if (isDark) Color.fromHex("#141C1E").copy(alpha = 0.82f) else WaveyPalette.petrol.copy(alpha = 0.14f)
    val petrolBorder = if (isDark) Color.fromHex("#314448") else WaveyPalette.petrol.copy(alpha = 0.4f)

    Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        when (relationState) {
            is SocialRelationState.PendingIncoming -> {
                Row(
                    modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                        .clickable { onAcceptWave?.invoke(relationState.friendshipId) },
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text("Annehmen", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
                Row(
                    modifier = Modifier.height(40.dp).clip(CircleShape).background(WaveyPalette.subtleSurface(isDark))
                        .border(1.dp, WaveyPalette.border(isDark), CircleShape)
                        .clickable { onDeclineWave?.invoke(relationState.friendshipId) }.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Ablehnen", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = WaveyPalette.secondaryText(isDark))
                }
            }
            is SocialRelationState.PendingOutgoing -> {
                Row(
                    modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(WaveyPalette.ochre.copy(alpha = 0.18f))
                        .border(1.dp, WaveyPalette.ochre.copy(alpha = 0.55f), CircleShape)
                        .clickable { onCancelWave?.invoke(relationState.friendshipId) ?: onToggleWave() },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Waves, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(15.dp))
                    Text("Welle gesendet", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ochre)
                }
            }
            SocialRelationState.None -> {
                Row(
                    modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                        .clickable(onClick = onToggleWave),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Waves, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text(if (isWaved) "Welle gesendet ✓" else "Welle senden", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
            }
            else -> {
                Row(
                    modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                        .clickable(onClick = onRequestOrOpenMeeting),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    Text(if (hasAcceptedMeeting) "Zusage öffnen ✓" else "Treffen vorschlagen", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
            }
        }

        Row(
            modifier = Modifier.height(40.dp).clip(CircleShape).background(petrolBg)
                .border(1.dp, petrolBorder, CircleShape).clickable(onClick = onOpenOn3DMap).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = petrolFg, modifier = Modifier.size(15.dp))
            Text("Karte", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = petrolFg)
        }
    }
}
