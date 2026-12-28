package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.wavey.core.data.SeedEventsData
import com.wavey.core.discovery.Person
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun AllThemesPickerDialog(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(theme.cardSurface)
                .border(1.dp, theme.modalBorder, RoundedCornerShape(28.dp))
                .padding(12.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.heightIn(max = 350.dp).verticalScroll(rememberScrollState()),
            ) {
                SeedEventsData.themes.forEachIndexed { index, item ->
                    val active = item.id in mapVM.composerSelectedThemeIds
                    StaggeredDialogRow(index = index) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) theme.accentSoftBg else Color.Transparent)
                                .clickable { mapVM.toggleComposerTheme(item) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                                WaveyFlatStampView(kind = item.stampKind, size = 28.dp)
                                Column {
                                    Text(item.label, style = WaveyTypography.body(13f, FontWeight.SemiBold), color = theme.primaryText)
                                    if (item.supportsOutdoorRoute) {
                                        Text("Mit Karten-Routenplaner", style = WaveyTypography.body(10f, FontWeight.Medium), color = theme.accent)
                                    }
                                }
                            }
                            if (active) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = theme.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(theme.accentSolid)
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 10.dp),
            ) {
                val count = mapVM.composerSelectedThemeIds.size
                Text(
                    text = if (count > 0) "Fertig ($count ausgewählt)" else "Fertig",
                    style = WaveyTypography.body(12.5f, FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
internal fun AllFriendsPickerDialog(
    mapVM: MapCalendarViewModel,
    people: List<Person>,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, people) {
        val q = query.trim()
        if (q.isEmpty()) people
        else people.filter { it.name.contains(q, ignoreCase = true) || it.area.contains(q, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(theme.cardSurface)
                .border(1.dp, theme.modalBorder, RoundedCornerShape(28.dp))
                .padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.subtleSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = theme.secondaryText, modifier = Modifier.size(14.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Freunde suchen…", style = WaveyTypography.body(12f), color = theme.secondaryText)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = WaveyTypography.body(12.5f).copy(color = theme.primaryText),
                        cursorBrush = SolidColor(theme.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
            ) {
                filtered.forEachIndexed { index, person ->
                    val invited = person.id in mapVM.composerInvitedFriendIds
                    StaggeredDialogRow(index = index) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (invited) theme.accentSoftBg else Color.Transparent)
                                .clickable {
                                    mapVM.composerInvitedFriendIds = if (invited) mapVM.composerInvitedFriendIds - person.id else mapVM.composerInvitedFriendIds + person.id
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ProfileAvatarView(person = person, size = 32.dp, isDark = isDark)
                                Column {
                                    Text(person.name, style = WaveyTypography.body(13f, FontWeight.SemiBold), color = theme.primaryText)
                                    Text(person.area, style = WaveyTypography.body(10.5f), color = theme.secondaryText)
                                }
                            }
                            if (invited) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = theme.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(theme.accentSolid)
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 10.dp),
            ) {
                val count = mapVM.composerInvitedFriendIds.size
                Text(
                    text = if (count > 0) "Fertig ($count ausgewählt)" else "Fertig",
                    style = WaveyTypography.body(12.5f, FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }
}
