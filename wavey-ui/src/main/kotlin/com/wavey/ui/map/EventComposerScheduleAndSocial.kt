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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

private val ScheduleQuickChips = listOf("Ankommen & Kaffee", "Kurze Pause", "Offener Austausch", "Ausklang")

/** Optional map-free sub-scheduling for normal (non-route) events: ZEITPLAN · OPTIONAL. */
@Composable
internal fun ComposerOptionalScheduleSection(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
) {
    val theme = WaveyPalette.editorial(isDark)
    var expanded by remember { mutableStateOf(false) }
    var draftTime by remember(mapVM.composerScheduleItems.size, mapVM.composerTime) {
        mutableStateOf(mapVM.nextSuggestedScheduleTime())
    }
    var draftTitle by remember { mutableStateOf("") }
    var draftSpecial by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 45f else 0f, label = "schedPlus")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ComposerSectionHeaderRow(
            title = "ZEITPLAN · OPTIONAL",
            trailingText = mapVM.composerScheduleItems.takeIf { it.isNotEmpty() }?.let { "${it.size} Punkte" },
            trailingColor = theme.accent,
            isDark = isDark,
        )

        if (!expanded) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).clip(CircleShape).background(theme.subtleSurface)
                    .border(1.dp, theme.modalBorder, CircleShape).clickable { expanded = true },
            ) {
                Icon(Icons.Filled.Add, "Programmpunkt", tint = theme.accent, modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = rotation })
            }
        }

        ComposerSmoothAccordion(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.subtleSurface)
                    .border(1.dp, theme.modalBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).background(theme.cardSurface).clickable { draftTime = mapVM.shiftedTimeLabel(draftTime, -5) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Remove, contentDescription = "-5 Min", tint = theme.primaryText, modifier = Modifier.size(13.dp)) }
                    Text(draftTime, style = WaveyTypography.mono(11.5f), color = theme.primaryText)
                    Box(
                        modifier = Modifier.size(24.dp).clip(CircleShape).background(theme.cardSurface).clickable { draftTime = mapVM.shiftedTimeLabel(draftTime, 5) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Add, contentDescription = "+5 Min", tint = theme.primaryText, modifier = Modifier.size(13.dp)) }
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (draftSpecial) WaveyPalette.ochre.copy(alpha = 0.22f) else theme.cardSurface)
                            .border(1.dp, if (draftSpecial) WaveyPalette.ochre else theme.modalBorder, CircleShape)
                            .clickable { draftSpecial = !draftSpecial }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(if (draftSpecial) Icons.Filled.Star else Icons.Outlined.StarBorder, contentDescription = null, tint = if (draftSpecial) WaveyPalette.ochre else theme.secondaryText, modifier = Modifier.size(12.dp))
                        Text("Sub-Event", style = WaveyTypography.body(10.5f, FontWeight.Bold), color = if (draftSpecial) WaveyPalette.ochre else theme.primaryText)
                    }
                    Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = theme.secondaryText, modifier = Modifier.size(16.dp).clickable { expanded = false })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(theme.cardSurface)
                            .border(1.dp, theme.modalBorder, RoundedCornerShape(11.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        if (draftTitle.isEmpty()) Text("z. B. Kurze Vorstellungsrunde…", style = WaveyTypography.body(12f), color = theme.secondaryText)
                        BasicTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it.take(80) },
                            singleLine = true,
                            textStyle = WaveyTypography.body(12.5f).copy(color = theme.primaryText),
                            cursorBrush = SolidColor(theme.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        text = "Hinzufügen",
                        style = WaveyTypography.body(11f, FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.accentSolid)
                            .clickable {
                                mapVM.addComposerScheduleItem(draftTitle, draftTime, draftSpecial)
                                draftTitle = ""
                                draftSpecial = false
                            }
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScheduleQuickChips.forEach { chip ->
                        Text(
                            text = "+ $chip",
                            style = WaveyTypography.body(10.5f, FontWeight.SemiBold),
                            color = theme.secondaryText,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(theme.cardSurface)
                                .clickable {
                                    mapVM.addComposerScheduleItem(chip, draftTime, draftSpecial)
                                    draftSpecial = false
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        if (mapVM.composerScheduleItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                mapVM.composerScheduleItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(theme.cardSurface)
                            .border(1.dp, if (item.isSpecialSubEvent) WaveyPalette.ochre.copy(alpha = 0.6f) else theme.modalBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.timeLabel, style = WaveyTypography.mono(10f), color = theme.accent)
                        if (item.isSpecialSubEvent) Icon(Icons.Filled.Star, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(12.dp))
                        Text(item.title, style = WaveyTypography.body(12f, FontWeight.Medium), color = theme.primaryText, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Filled.Close, contentDescription = "Entfernen", tint = theme.secondaryText, modifier = Modifier.size(14.dp).clickable { mapVM.removeComposerScheduleItem(item.id) })
                    }
                }
            }
        }
    }
}

/** Progressive Friend Invites (`FREUNDE EINLADEN`): left 40dp '+' -> 5 circular avatars + '⋯' modal. */
@Composable
internal fun ComposerFriendsSection(
    mapVM: MapCalendarViewModel,
    people: List<Person>,
    isDark: Boolean,
    onOpenAllFriends: () -> Unit,
    onOpenQrInvite: (() -> Unit)? = null,
) {
    val theme = WaveyPalette.editorial(isDark)
    var railOpen by remember { mutableStateOf(false) }
    val invitedList = remember(people, mapVM.composerInvitedFriendIds) { people.filter { it.id in mapVM.composerInvitedFriendIds } }
    val inlineFriends = remember(people) { people.take(5) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ComposerSectionHeaderRow(
            title = "FREUNDE EINLADEN",
            trailingText = invitedList.takeIf { it.isNotEmpty() }?.let { "${it.size} eingeladen" },
            trailingColor = theme.accent,
            isDark = isDark,
        )

        if (people.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(theme.cardSurface)
                    .border(1.dp, theme.modalBorder, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Noch keine Freunde auf deiner Welle", style = WaveyTypography.body(12f), color = theme.secondaryText, modifier = Modifier.weight(1f))
                if (onOpenQrInvite != null) {
                    Row(
                        modifier = Modifier.clip(CircleShape).background(theme.accentSoftBg)
                            .border(1.dp, theme.accent.copy(alpha = 0.45f), CircleShape).clickable(onClick = onOpenQrInvite)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.QrCode2, null, tint = theme.accent, modifier = Modifier.size(13.dp))
                        Text("Per QR einladen", style = WaveyTypography.body(11f, FontWeight.Bold), color = theme.accent)
                    }
                }
            }
            return@Column
        }

        CascadingPlusRail(
            isOpen = railOpen,
            onToggle = { railOpen = !railOpen },
            itemCount = inlineFriends.size,
            accentColor = theme.accent,
            subtleBgColor = theme.subtleSurface,
            activeBgColor = theme.accentSoftBg,
            borderColor = theme.modalBorder,
            collapsedSummary = if (invitedList.isNotEmpty()) {
                {
                    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp), modifier = Modifier.clickable { railOpen = true }) {
                        invitedList.take(5).forEach { person ->
                            Box(modifier = Modifier.clip(CircleShape).border(1.5.dp, theme.modalBackground, CircleShape)) {
                                ProfileAvatarView(person = person, size = 34.dp, isDark = isDark)
                            }
                        }
                    }
                }
            } else null,
            itemContent = { index ->
                val person = inlineFriends[index]
                val selected = person.id in mapVM.composerInvitedFriendIds
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .elasticSelectionScale(selected)
                        .clip(CircleShape)
                        .clickable {
                            mapVM.composerInvitedFriendIds = if (selected) mapVM.composerInvitedFriendIds - person.id else mapVM.composerInvitedFriendIds + person.id
                        },
                ) {
                    Box(modifier = Modifier.clip(CircleShape).border(if (selected) 2.dp else 1.5.dp, if (selected) theme.accent else theme.modalBackground, CircleShape)) {
                        ProfileAvatarView(person = person, size = 36.dp, isDark = isDark)
                    }
                    if (selected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(14.dp).clip(CircleShape).background(theme.accentSolid).border(1.5.dp, theme.modalBackground, CircleShape),
                        ) { Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp)) }
                    }
                }
            },
            moreButtonContent = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.subtleSurface).border(1.dp, theme.modalBorder, CircleShape).clickable(onClick = onOpenAllFriends),
                ) { Icon(Icons.Filled.MoreHoriz, contentDescription = "Alle Freunde", tint = theme.primaryText, modifier = Modifier.size(17.dp)) }
            },
        )
    }
}
