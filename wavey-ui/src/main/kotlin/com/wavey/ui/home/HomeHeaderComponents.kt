package com.wavey.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.data.SeedPeopleData
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

// MARK: Header (Logo · Calendar Badge · Avatar)
@Composable
internal fun HomeHeaderBar(router: AppRouterViewModel, savedCount: Int, c: HomeColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(WaveyPalette.petrol),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Waves, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
            }
            Text("Wavey", style = WaveyTypography.display(22f, FontWeight.Bold), color = c.title)
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { router.activeRoute = AppRoute.CALENDAR },
            contentAlignment = Alignment.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = "Kalender", tint = c.title, modifier = Modifier.size(24.dp).padding(1.dp))
                if (savedCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 8.dp, y = (-6).dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(WaveyPalette.ochre),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$savedCount", style = WaveyTypography.body(10.5f, FontWeight.Bold), color = Color.fromHex("#1A1307"))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.dp, c.tileBorder, CircleShape)
                .clickable { router.activeRoute = AppRoute.PROFILE },
            contentAlignment = Alignment.Center,
        ) {
            val fallback: @Composable () -> Unit = {
                Box(
                    modifier = Modifier.fillMaxSize().background(WaveyPalette.petrol),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("LU", style = WaveyTypography.mono(11f), color = WaveyPalette.ivory)
                }
            }
            val photo = SeedPeopleData.luisProfile.photoURL
            if (photo.isNullOrBlank()) {
                fallback()
            } else {
                SubcomposeAsyncImage(
                    model = photo,
                    contentDescription = "Mein Profil",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    loading = { fallback() },
                    error = { fallback() },
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
        }
    }
}

// MARK: Utility Row (Location · Theme · Friends · Meetings Bell)
@Composable
internal fun HomeUtilityRow(
    router: AppRouterViewModel,
    acceptedMeetingsCount: Int,
    incomingRequestsCount: Int = 0,
    c: HomeColors,
) {
    val isDark = router.isDark
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { router.locationModalOpen = true }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Place, contentDescription = null, tint = c.muted, modifier = Modifier.size(12.dp))
            Text(
                text = router.currentAreaName,
                style = WaveyTypography.body(11.5f, FontWeight.Medium),
                color = c.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable {
                    router.isDark = !router.isDark
                    router.showToast(if (router.isDark) "Nacht-Modus aktiv" else "Tag-Modus aktiv")
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = "Theme wechseln",
                tint = c.muted,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable { router.friendsInboxOpen = true },
            contentAlignment = Alignment.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Outlined.Group, contentDescription = "Freunde & Anfragen", tint = c.title, modifier = Modifier.size(20.dp))
                if (incomingRequestsCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 5.dp, y = (-4).dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(WaveyPalette.terracotta),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$incomingRequestsCount", style = WaveyTypography.body(9.5f, FontWeight.Bold), color = WaveyPalette.ivory)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable { router.activeRoute = AppRoute.TREFFEN },
            contentAlignment = Alignment.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Outlined.Notifications, contentDescription = "Zugesagte Treffen", tint = c.title, modifier = Modifier.size(20.dp))
                if (acceptedMeetingsCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 2.dp, y = (-1).dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(WaveyPalette.terracotta),
                    )
                }
            }
        }
    }
}
