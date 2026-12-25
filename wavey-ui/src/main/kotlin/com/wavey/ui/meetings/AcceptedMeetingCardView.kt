package com.wavey.ui.meetings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.Person
import com.wavey.core.meetings.AcceptedMeeting
import com.wavey.core.meetings.MeetingKind
import com.wavey.ui.designsystem.CommunityIdentityStampView
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
internal fun FilterPill(
    label: String,
    active: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = WaveyTypography.body(10.5f, FontWeight.Bold),
        color = if (active) WaveyPalette.ivory else WaveyPalette.secondaryText(isDark),
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(if (active) WaveyPalette.petrol else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
    )
}

@Composable
internal fun AcceptedMeetingCardView(
    meeting: AcceptedMeeting,
    members: List<Person>,
    verifications: Map<String, IdentityVerification>,
    isDark: Boolean,
    onOpenVideoCheck: () -> Unit,
    onInspectStamp: () -> Unit,
    onLocateOnMap: () -> Unit,
    onOpenMemberProfile: (Person) -> Unit,
) {
    val isGroup = meeting.kind == MeetingKind.GROUP || members.size > 1
    val headingTitle = if (isGroup) {
        meeting.groupTitle ?: members.joinToString(", ") { it.firstName }
    } else {
        members.firstOrNull()?.name ?: "Nachbar"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.5.dp, WaveyPalette.border(isDark), RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.sage)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(11.dp))
                Text(
                    text = if (isGroup) "GRUPPE ZUGESAGT (${members.size})" else "ANFRAGE ANGENOMMEN",
                    style = WaveyTypography.mono(9.5f),
                    color = WaveyPalette.ivory,
                )
            }

            if (meeting.videoVerified) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.petrol.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = WaveyPalette.petrol, modifier = Modifier.size(11.dp))
                    Text("VIDEO-CHECK ✓", style = WaveyTypography.mono(9f), color = WaveyPalette.petrol)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(meeting.agreedCode, style = WaveyTypography.mono(10f), color = WaveyPalette.ochre)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Row {
                members.take(3).forEachIndexed { idx, member ->
                    ProfileAvatarView(
                        person = member,
                        size = if (isGroup) 48.dp else 58.dp,
                        teardropFrame = idx == 0,
                        showLiveDot = idx == 0 && member.isLiveNow,
                        isDark = isDark,
                        modifier = Modifier
                            .offset(x = (-12 * idx).dp)
                            .clickable { onOpenMemberProfile(member) },
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(headingTitle, style = WaveyTypography.serif(25f), color = WaveyPalette.primaryText(isDark))
                Text(meeting.acceptedNote, style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = WaveyPalette.petrol)
                Text(meeting.title, style = WaveyTypography.body(12.5f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
            }
        }

        // Meeting Place & Recognition Sign Ticket
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WaveyPalette.subtleSurface(isDark))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = meeting.stampKind, size = 26.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(meeting.whenLabel, style = WaveyTypography.mono(10f), color = WaveyPalette.ochre)
                    Text("${meeting.placeName} · ${meeting.area} (${meeting.distanceLabel})", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                }
                Text(
                    text = "3D-Pin →",
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.petrol,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(WaveyPalette.cardSurface(isDark))
                        .clickable(onClick = onLocateOnMap)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }
            if (meeting.recognitionSign.isNotEmpty()) {
                HorizontalDivider(color = WaveyPalette.border(isDark).copy(alpha = 0.4f))
                Text("Erkennungszeichen: ${meeting.recognitionSign}", style = WaveyTypography.body(11f), color = WaveyPalette.secondaryText(isDark))
            }
        }

        CommunityIdentityStampView(
            members = members,
            verifications = verifications,
            isDark = isDark,
            onTap = onInspectStamp,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(if (meeting.videoVerified) WaveyPalette.sage.copy(alpha = 0.25f) else WaveyPalette.petrol)
                    .clickable(onClick = onOpenVideoCheck),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = null,
                    tint = if (meeting.videoVerified) WaveyPalette.sage else WaveyPalette.ivory,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (meeting.videoVerified) "Video-Check bestätigt ✓" else "Kurzer Video-Check vorab",
                    style = WaveyTypography.body(12f, FontWeight.Bold),
                    color = if (meeting.videoVerified) WaveyPalette.sage else WaveyPalette.ivory,
                )
            }
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .clickable(onClick = onLocateOnMap)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Map, contentDescription = null, tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(15.dp))
                Text("Karte", style = WaveyTypography.body(12f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
            }
        }
    }
}
