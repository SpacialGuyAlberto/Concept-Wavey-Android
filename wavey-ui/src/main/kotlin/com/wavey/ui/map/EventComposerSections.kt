package com.wavey.ui.map

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreHoriz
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

private val DescriptionQuickChips = listOf(
    "Offene Runde am Fenster",
    "Kommt gern spontan dazu",
    "Filterkaffee & gute Gespräche",
)

/** Multi-Theme Progressive Disclosure (`THEMA WÄHLEN`): left 40dp '+' -> 5 circular stamps + '⋯' modal. */
@Composable
internal fun ComposerThemesSection(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    railOpen: Boolean,
    onToggleRail: () -> Unit,
    onOpenAllThemes: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    val rotation by animateFloatAsState(if (railOpen) 45f else 0f, label = "themePlus")
    val selectedThemes = mapVM.composerSelectedThemes

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ComposerSectionHeaderRow(
            title = "THEMA WÄHLEN",
            trailingText = selectedThemes.takeIf { it.isNotEmpty() }?.joinToString(" · ") { it.shortLabel },
            trailingColor = theme.accent,
            isDark = isDark,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(theme.subtleSurface)
                    .border(1.dp, theme.modalBorder, CircleShape)
                    .clickable(onClick = onToggleRail),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Themen öffnen", tint = theme.accent, modifier = Modifier.size(20.dp).rotate(rotation))
            }

            if (railOpen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.weight(1f),
                ) {
                    mapVM.visibleInlineComposerThemes.forEach { item ->
                        val active = item.id in mapVM.composerSelectedThemeIds
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(if (active) 2.dp else 0.dp, if (active) theme.accent else Color.Transparent, CircleShape)
                                    .clickable { mapVM.toggleComposerTheme(item) },
                            ) { WaveyFlatStampView(kind = item.stampKind, size = 34.dp) }
                            if (active) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(theme.accentSolid)
                                        .border(1.5.dp, theme.modalBackground, CircleShape),
                                ) { Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.dp)) }
                            }
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.subtleSurface)
                            .border(1.dp, theme.modalBorder, CircleShape)
                            .clickable(onClick = onOpenAllThemes),
                    ) { Icon(Icons.Filled.MoreHoriz, contentDescription = "Alle Themen", tint = theme.primaryText, modifier = Modifier.size(17.dp)) }
                }
            } else if (selectedThemes.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.modalBorder, CircleShape)
                        .clickable(onClick = onToggleRail)
                        .padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                        selectedThemes.take(4).forEach { item ->
                            Box(modifier = Modifier.clip(CircleShape).border(2.dp, theme.modalBackground, CircleShape)) {
                                WaveyFlatStampView(kind = item.stampKind, size = 28.dp)
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (selectedThemes.size == 1) selectedThemes.first().label else "${selectedThemes.first().label} +${selectedThemes.size - 1}",
                        style = WaveyTypography.body(12f, FontWeight.SemiBold),
                        color = theme.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Box-Free Progressive Description (`BESCHREIBUNG`): 40dp '+' -> 16dp editor + chips + Fertig -> 2-line editorial quote. */
@Composable
internal fun ComposerDescriptionSection(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
) {
    val theme = WaveyPalette.editorial(isDark)
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ComposerSectionHeaderRow(
            title = "BESCHREIBUNG",
            trailingText = if (expanded) "${mapVM.composerDescription.length}/160" else null,
            trailingColor = theme.secondaryText,
            isDark = isDark,
        )

        when {
            expanded -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.subtleSurface)
                        .border(1.dp, theme.modalBorder, RoundedCornerShape(16.dp))
                        .padding(10.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (mapVM.composerDescription.isEmpty()) {
                            Text(
                                text = if (mapVM.composerSupportsOutdoorRoute) "z. B. Lockeres Gesprächstempo, niemand bleibt zurück…" else "Kurze Notiz zum Treffen…",
                                style = WaveyTypography.body(12.5f),
                                color = theme.secondaryText.copy(alpha = 0.7f),
                            )
                        }
                        BasicTextField(
                            value = mapVM.composerDescription,
                            onValueChange = { mapVM.composerDescription = it.take(160) },
                            textStyle = WaveyTypography.body(12.5f).copy(color = theme.primaryText),
                            cursorBrush = SolidColor(theme.accent),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()),
                    ) {
                        DescriptionQuickChips.forEach { prompt ->
                            Text(
                                text = "+ $prompt",
                                style = WaveyTypography.body(10.5f, FontWeight.SemiBold),
                                color = theme.secondaryText,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(theme.cardSurface)
                                    .clickable { mapVM.appendDescriptionPrompt(prompt) }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text(
                            text = "Fertig",
                            style = WaveyTypography.body(11f, FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(theme.accentSolid)
                                .clickable { expanded = false }
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            mapVM.composerDescription.isNotBlank() -> {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = true }.padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(2.5.dp).height(34.dp).clip(CircleShape).background(theme.accent.copy(alpha = 0.7f)))
                    Text(
                        text = mapVM.composerDescription.trim(),
                        style = WaveyTypography.body(12.5f),
                        color = theme.primaryText.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            else -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(theme.subtleSurface)
                        .border(1.dp, theme.modalBorder, CircleShape)
                        .clickable { expanded = true },
                ) { Icon(Icons.Filled.Add, contentDescription = "Beschreibung hinzufügen", tint = theme.accent, modifier = Modifier.size(20.dp)) }
            }
        }
    }
}
