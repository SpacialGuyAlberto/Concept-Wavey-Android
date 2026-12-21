package com.wavey.ui.views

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.models.AnalogEmojiID
import com.wavey.core.models.CalendarEvent
import com.wavey.core.models.MapPlace
import com.wavey.core.models.Person
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.designsystem.AnalogEmojiView
import com.wavey.ui.designsystem.AnalogReactionCapsuleBar
import com.wavey.ui.designsystem.EventCardTopGalleryView
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun SmartCalendarEventCardView(
    event: CalendarEvent,
    place: MapPlace,
    attendees: List<Person>,
    dayKicker: String,
    isSaved: Boolean,
    selectedReaction: AnalogEmojiID?,
    reactionBarOpen: Boolean,
    isDark: Boolean,
    onOpenDetail: () -> Unit,
    onFocusPlace: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleReactionBar: () -> Unit,
    onSelectReaction: (AnalogEmojiID) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardBg = Color.fromHex(if (isDark) "#1C1F21" else "#FAF6F0")
    val cardBorder = Color.fromHex(if (isDark) "#363A3D" else "#C9BBAE")
    val primaryTitleColor = Color.fromHex(if (isDark) "#F3ECE4" else "#261D1A")
    val secondaryMetaColor = Color.fromHex(if (isDark) "#A39E96" else "#5A4B43")
    val kickerColor = Color.fromHex(if (isDark) "#C99853" else "#B3644B")
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = cardShape, ambientColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.10f))
            .clip(cardShape)
            .background(cardBg, cardShape)
            .border(1.dp, cardBorder, cardShape),
    ) {
        EventCardTopGalleryView(
            images = SeedEventsData.galleryImages(event),
            stampKind = event.stampKind,
            badgeText = event.seatsLabel,
            height = 132.dp,
            modifier = Modifier.clickable(onClick = onOpenDetail),
        )

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$dayKicker · ${event.time} UHR",
                        style = WaveyTypography.mono(10f, FontWeight.SemiBold),
                        color = kickerColor,
                    )
                    Text(
                        text = event.title,
                        style = WaveyTypography.serif(22f),
                        color = primaryTitleColor,
                        modifier = Modifier.clickable(onClick = onOpenDetail),
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.fromHex(if (isDark) "#141C1E" else "#EFE9E1"))
                            .border(1.dp, Color.fromHex(if (isDark) "#314448" else "#D3C7B9"), RoundedCornerShape(percent = 50))
                            .clickable(onClick = onFocusPlace)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "${place.name} · ${place.distanceLabel}",
                            style = WaveyTypography.body(11f, FontWeight.SemiBold),
                            color = Color.fromHex(if (isDark) "#9ED5DF" else "#215863"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isSaved) Color.fromHex("#3E92A3") else Color.Transparent)
                        .border(1.dp, if (isSaved) Color.fromHex("#3E92A3") else cardBorder, CircleShape)
                        .clickable(onClick = onToggleSave),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Merken",
                        tint = if (isSaved) Color.White else secondaryMetaColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row {
                        attendees.take(3).forEachIndexed { idx, person ->
                            ProfileAvatarView(
                                person = person,
                                size = 24.dp,
                                isDark = isDark,
                                modifier = Modifier
                                    .offset(x = (-6 * idx).dp)
                                    .border(1.dp, Color.fromHex("#FAF6F0"), CircleShape),
                            )
                        }
                    }
                    val count = maxOf(attendees.size, event.attendees.size)
                    if (count > 0) {
                        Text("+$count", style = WaveyTypography.body(11.5f, FontWeight.Medium), color = secondaryMetaColor)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex(if (isDark) "#141618" else "#EFE9E1"))
                        .border(1.dp, Color.fromHex(if (isDark) "#383C3F" else "#C9BBAE"), RoundedCornerShape(percent = 50))
                        .clickable(onClick = onToggleReactionBar)
                        .padding(start = 6.dp, end = 9.dp, top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnalogEmojiView(emoji = selectedReaction ?: AnalogEmojiID.IMPULS, size = 19.dp)
                    Text(
                        text = selectedReaction?.shortLabel ?: "Reaktion",
                        style = WaveyTypography.body(11f, FontWeight.Bold),
                        color = Color.fromHex(if (isDark) "#E3DDD3" else "#261D1A"),
                    )
                }
            }

            if (reactionBarOpen) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(primaryTitleColor.copy(alpha = 0.10f)),
                    )
                    AnalogReactionCapsuleBar(
                        selected = selectedReaction,
                        isDark = isDark,
                        compact = true,
                        onSelect = onSelectReaction,
                    )
                }
            }
        }
    }
}
