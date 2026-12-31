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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonRemove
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
internal fun FriendsSegmentedTabs(
    isFreundeSelected: Boolean,
    friendsCount: Int,
    incomingCount: Int,
    isDark: Boolean,
    onSelectFreunde: () -> Unit,
    onSelectAnfragen: () -> Unit,
) {
    val trackBg = if (isDark) Color.fromHex("#141618").copy(alpha = 0.7f) else Color.fromHex("#E6DDD2").copy(alpha = 0.8f)
    val activeBg = if (isDark) WaveyPalette.ochre else MineralLightText
    val activeFg = if (isDark) Color.fromHex("#1A1307") else WaveyPalette.ivory
    val inactiveFg = if (isDark) MineralDarkMuted else MineralLightMuted

    Row(
        modifier = Modifier.fillMaxWidth().clip(CircleShape).background(trackBg)
            .border(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.8f), CircleShape).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.weight(1f).height(34.dp).clip(CircleShape)
                .background(if (isFreundeSelected) activeBg else Color.Transparent).clickable(onClick = onSelectFreunde),
            contentAlignment = Alignment.Center,
        ) {
            Text("Freunde ($friendsCount)", style = WaveyTypography.body(12f, FontWeight.Bold), color = if (isFreundeSelected) activeFg else inactiveFg)
        }
        Row(
            modifier = Modifier.weight(1f).height(34.dp).clip(CircleShape)
                .background(if (!isFreundeSelected) activeBg else Color.Transparent).clickable(onClick = onSelectAnfragen),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Anfragen", style = WaveyTypography.body(12f, FontWeight.Bold), color = if (!isFreundeSelected) activeFg else inactiveFg)
            val badgeBg = when {
                !isFreundeSelected && isDark -> Color.fromHex("#1A1307").copy(alpha = 0.16f)
                !isFreundeSelected -> Color.White.copy(alpha = 0.2f)
                incomingCount > 0 -> WaveyPalette.terracotta.copy(alpha = 0.25f)
                else -> Color.Transparent
            }
            val badgeFg = when {
                !isFreundeSelected -> activeFg
                incomingCount > 0 -> if (isDark) Color.fromHex("#E8C084") else WaveyPalette.terracotta
                else -> inactiveFg.copy(alpha = 0.7f)
            }
            Text(
                "$incomingCount",
                style = WaveyTypography.body(10.5f, FontWeight.Bold),
                color = badgeFg,
                modifier = Modifier.clip(CircleShape).background(badgeBg).padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
    }
}

@Composable
internal fun InboxEmptyCard(text: String, isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WaveyPalette.cardSurface(isDark).copy(alpha = if (isDark) 0.65f else 0.8f))
            .border(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.8f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = WaveyTypography.body(12.5f),
            color = if (isDark) MineralDarkMuted else MineralLightMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun IncomingRequestCard(
    person: Person,
    resonancePct: Int,
    verifiedCount: Int,
    isDark: Boolean,
    onInspect: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val petrolText = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WaveyPalette.cardSurface(isDark).copy(alpha = if (isDark) 0.72f else 0.88f))
            .border(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.9f), RoundedCornerShape(18.dp)),
    ) {
        SubtleCardWaveCanvas(isDark = isDark, modifier = Modifier.align(Alignment.BottomEnd))
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onInspect),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompactTeardropAvatar(person = person, size = 42.dp, isDark = isDark)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(person.name, style = WaveyTypography.body(13.5f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${person.age}", style = WaveyTypography.body(11.5f), color = muted)
                        CommunityStampPill(verifiedCount, isDark)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("$resonancePct% Resonanz", style = WaveyTypography.body(11.5f, FontWeight.Medium), color = petrolText)
                        Text("· ${person.spot}", style = WaveyTypography.body(11.5f), color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.weight(1f).height(34.dp).clip(CircleShape).background(WaveyPalette.terracotta).clickable(onClick = onAccept),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(14.dp))
                    Text("Annehmen", style = WaveyTypography.body(11.5f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
                Row(
                    modifier = Modifier.weight(1f).height(34.dp).clip(CircleShape)
                        .background(WaveyPalette.subtleSurface(isDark).copy(alpha = 0.7f))
                        .border(1.dp, WaveyPalette.border(isDark), CircleShape)
                        .clickable(onClick = onDecline),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = muted, modifier = Modifier.size(14.dp))
                    Text("Ablehnen", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = muted)
                }
            }
        }
    }
}

@Composable
internal fun OutgoingRequestRow(person: Person, isDark: Boolean, onInspect: () -> Unit, onCancel: () -> Unit) {
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(WaveyPalette.cardSurface(isDark).copy(alpha = if (isDark) 0.65f else 0.8f))
            .border(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.8f), RoundedCornerShape(17.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(modifier = Modifier.weight(1f).clickable(onClick = onInspect), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            CompactTeardropAvatar(person = person, size = 36.dp, isDark = isDark)
            Column(modifier = Modifier.weight(1f)) {
                Text("${person.name}, ${person.age}", style = WaveyTypography.body(13f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${person.spot} · ${person.area}", style = WaveyTypography.body(11f), color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(
            modifier = Modifier.height(30.dp).clip(CircleShape).background(WaveyPalette.subtleSurface(isDark))
                .border(1.dp, WaveyPalette.border(isDark), CircleShape).clickable(onClick = onCancel).padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = primary, modifier = Modifier.size(12.dp))
            Text("Zurückziehen", style = WaveyTypography.body(11f, FontWeight.SemiBold), color = primary)
        }
    }
}

@Composable
internal fun AcceptedFriendRow(
    person: Person,
    verifiedCount: Int,
    isConfirmingRemove: Boolean,
    isDark: Boolean,
    onInspect: () -> Unit,
    onToggleConfirmRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
) {
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val petrolText = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WaveyPalette.cardSurface(isDark).copy(alpha = if (isDark) 0.7f else 0.86f))
            .border(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.85f), RoundedCornerShape(18.dp))
            .clickable(enabled = !isConfirmingRemove, onClick = onInspect)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            CompactTeardropAvatar(person = person, size = 40.dp, isDark = isDark)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(person.name, style = WaveyTypography.body(13.5f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${person.age}", style = WaveyTypography.body(11.5f), color = muted)
                    CommunityStampPill(verifiedCount, isDark)
                }
                val tagSuffix = person.tags.take(2).joinToString(" · ").let { if (it.isNotEmpty()) " · $it" else "" }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(person.spot, style = WaveyTypography.body(11.5f), color = petrolText, maxLines = 1)
                    Text("· ${person.area}$tagSuffix", style = WaveyTypography.body(11.5f), color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape)
                    .background(if (isConfirmingRemove) WaveyPalette.terracotta.copy(alpha = 0.2f) else WaveyPalette.subtleSurface(isDark))
                    .border(1.dp, if (isConfirmingRemove) WaveyPalette.terracotta else WaveyPalette.border(isDark), CircleShape)
                    .clickable(onClick = onToggleConfirmRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PersonRemove, contentDescription = "Verbindung lösen", tint = if (isConfirmingRemove) WaveyPalette.terracotta else muted, modifier = Modifier.size(14.dp))
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = muted.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
        }
        if (isConfirmingRemove) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) WaveyPalette.terracotta.copy(alpha = 0.16f) else Color.fromHex("#F7E7E2"))
                    .border(1.dp, WaveyPalette.terracotta.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Verbindung lösen?", style = WaveyTypography.body(11.5f, FontWeight.Medium), color = primary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Abbrechen", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = muted, modifier = Modifier.clickable(onClick = onToggleConfirmRemove))
                    Text(
                        "Lösen",
                        style = WaveyTypography.body(11.5f, FontWeight.SemiBold),
                        color = WaveyPalette.ivory,
                        modifier = Modifier.clip(CircleShape).background(WaveyPalette.terracotta).clickable(onClick = onConfirmRemove).padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}
