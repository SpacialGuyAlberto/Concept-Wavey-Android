package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun EventComposerFriendsAndVisibility(
    mapVM: MapCalendarViewModel,
    people: List<Person>,
    isDark: Boolean,
) {
    // Invite Friends Section
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("FREUNDE EINLADEN", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
            Spacer(modifier = Modifier.weight(1f))
            if (mapVM.composerInvitedFriendIds.isNotEmpty()) {
                Text("${mapVM.composerInvitedFriendIds.size} ausgewählt", style = WaveyTypography.mono(10f), color = WaveyPalette.sage)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            people.take(6).chunked(3).forEach { rowFriends ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    rowFriends.forEach { friend ->
                        val invited = friend.id in mapVM.composerInvitedFriendIds
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(if (invited) WaveyPalette.sage.copy(alpha = 0.22f) else if (isDark) Color.fromHex("#0E1416").copy(alpha = 0.58f) else Color.fromHex("#EFE8DE"))
                                .border(1.dp, if (invited) WaveyPalette.sage else if (isDark) Color.fromHex("#28373A") else Color.fromHex("#DDD1C4"), RoundedCornerShape(percent = 50))
                                .clickable { mapVM.toggleInvitedFriend(friend.id) }
                                .padding(start = 5.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProfileAvatarView(person = friend, size = 24.dp, isDark = isDark)
                            Text(friend.firstName, style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (invited) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = WaveyPalette.sage, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Visibility Toggle Card
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (mapVM.composerIsPublic) WaveyPalette.sage.copy(alpha = 0.15f)
                else if (isDark) Color.fromHex("#0E1416").copy(alpha = 0.58f)
                else Color.fromHex("#EFE8DE"),
            )
            .border(
                1.dp,
                if (mapVM.composerIsPublic) WaveyPalette.sage.copy(alpha = 0.65f) else if (isDark) Color.fromHex("#28373A") else Color.fromHex("#DDD1C4"),
                RoundedCornerShape(15.dp),
            )
            .clickable { mapVM.composerIsPublic = !mapVM.composerIsPublic }
            .padding(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Öffentlich veröffentlichen", style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
            Text(
                text = if (mapVM.composerIsPublic) "Für alle auf der Karte sichtbar" else "Nur für eingeladene Freunde",
                style = WaveyTypography.body(11f),
                color = WaveyPalette.secondaryText(isDark),
            )
        }
        Switch(
            checked = mapVM.composerIsPublic,
            onCheckedChange = { mapVM.composerIsPublic = it },
            colors = SwitchDefaults.colors(checkedTrackColor = WaveyPalette.sage),
        )
    }
}
