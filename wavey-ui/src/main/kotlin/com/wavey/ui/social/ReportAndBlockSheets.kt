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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.wavey.core.discovery.Person
import com.wavey.core.social.ReportReason
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun ReportTargetSheet(
    person: Person,
    isDark: Boolean,
    onClose: () -> Unit,
    onSubmit: (reason: ReportReason, details: String, alsoBlock: Boolean) -> Unit,
) {
    var selectedReason by remember { mutableStateOf(ReportReason.entries.first()) }
    var details by remember { mutableStateOf("") }
    var alsoBlock by remember { mutableStateOf(true) }

    val bg = if (isDark) Color.fromHex("#171A1C") else WaveyPalette.ivory
    val cardBg = if (isDark) Color.fromHex("#1E2224") else Color.fromHex("#F2ECE3")
    val border = if (isDark) Color.fromHex("#2E3235") else Color.fromHex("#CFC2B4")
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val kicker = if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SafetySheetHeader("TRUST & SAFETY · MELDUNG", "Profil melden & blockieren", kicker, primary, muted, cardBg, border, onClose)

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cardBg)
                .border(1.dp, border, RoundedCornerShape(18.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompactTeardropAvatar(person = person, size = 38.dp, isDark = isDark)
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(person.name, style = WaveyTypography.body(13.5f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${person.age}", style = WaveyTypography.body(11.5f), color = muted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(person.spot, style = WaveyTypography.body(11f), color = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight)
                    Text("· Vertrauliche Prüfung", style = WaveyTypography.body(11f), color = muted)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ReportReason.entries.forEach { reason ->
                val selected = selectedReason == reason
                val rowBg = when {
                    selected && isDark -> Color.fromHex("#25211A")
                    selected -> Color.fromHex("#F4E6DF")
                    else -> cardBg
                }
                val rowBorder = if (selected) kicker.copy(alpha = 0.7f) else border
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(rowBg)
                        .border(1.dp, rowBorder, RoundedCornerShape(15.dp)).clickable { selectedReason = reason }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(16.dp).clip(CircleShape)
                            .background(if (selected) kicker.copy(alpha = 0.18f) else Color.Transparent)
                            .border(1.2.dp, if (selected) kicker else muted.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) Box(Modifier.size(8.dp).clip(CircleShape).background(kicker))
                    }
                    Text(reason.labelDe, style = WaveyTypography.body(12f, FontWeight.Medium), color = primary)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                .background(if (isDark) Color.fromHex("#131618") else Color.fromHex("#F4EFE7"))
                .border(1.dp, border, RoundedCornerShape(15.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Details (optional)", style = WaveyTypography.body(10f, FontWeight.SemiBold), color = kicker)
                Text("${details.length} / 1000", style = WaveyTypography.mono(9.5f), color = muted)
            }
            Box(modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                if (details.isEmpty()) {
                    Text("Kurze Beschreibung für das Trust-Team…", style = WaveyTypography.body(12f), color = muted.copy(alpha = 0.6f))
                }
                BasicTextField(
                    value = details,
                    onValueChange = { details = it.take(1000) },
                    textStyle = WaveyTypography.body(12f).copy(color = primary),
                    cursorBrush = SolidColor(kicker),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(cardBg)
                .border(1.dp, border, RoundedCornerShape(15.dp)).clickable { alsoBlock = !alsoBlock }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val checkBg = if (alsoBlock) (if (isDark) WaveyPalette.ochre else MineralLightText) else Color.Transparent
            Box(
                modifier = Modifier.size(18.dp).clip(RoundedCornerShape(6.dp)).background(checkBg)
                    .border(1.2.dp, if (alsoBlock) checkBg else muted.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (alsoBlock) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = if (isDark) Color.fromHex("#1A1307") else WaveyPalette.ivory, modifier = Modifier.size(12.dp))
                }
            }
            Text("Diesen Nutzer gleichzeitig blockieren", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = primary)
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(42.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                .clickable { onSubmit(selectedReason, details.trim(), alsoBlock) },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
            Text("Meldung senden", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.ivory)
        }
    }
}

@Composable
fun BlockConfirmationDialog(
    person: Person,
    isDark: Boolean,
    onCancel: () -> Unit,
    onConfirmBlock: (String) -> Unit,
) {
    val bg = if (isDark) Color.fromHex("#181B1D") else WaveyPalette.ivory
    val border = if (isDark) Color.fromHex("#2F3336") else Color.fromHex("#CFC2B4")
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val kicker = if (isDark) WaveyPalette.ochre else WaveyPalette.terracotta

    Dialog(onDismissRequest = onCancel) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(bg)
                .border(1.dp, border, RoundedCornerShape(24.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("SICHTBARKEIT IM KIEZ", style = WaveyTypography.mono(9.5f, FontWeight.Bold), color = kicker)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                CompactTeardropAvatar(person = person, size = 42.dp, isDark = isDark)
                Column(modifier = Modifier.weight(1f)) {
                    Text("${person.name} blockieren?", style = WaveyTypography.body(17f, FontWeight.SemiBold), color = primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(person.spot, style = WaveyTypography.body(11.5f), color = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight)
                        Text("· ${person.area}", style = WaveyTypography.body(11.5f), color = muted)
                    }
                }
            }
            Text(
                "${person.firstName} kann dein Profil, deine Wellen und deine Pläne nicht mehr sehen. Bestehende Verbindungen werden sofort gelöst.",
                style = WaveyTypography.body(12f),
                color = muted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.weight(1f).height(38.dp).clip(CircleShape)
                        .background(if (isDark) Color.fromHex("#1E2224") else Color.fromHex("#EFE8DF"))
                        .border(1.dp, border, CircleShape).clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Abbrechen", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = primary)
                }
                Row(
                    modifier = Modifier.weight(1f).height(38.dp).clip(CircleShape).background(WaveyPalette.terracotta)
                        .clickable { onConfirmBlock(person.id) },
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Block, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(14.dp))
                    Text("Blockieren", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.ivory)
                }
            }
        }
    }
}
