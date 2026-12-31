package com.wavey.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.unit.sp
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun InteriorHeaderView(
    router: AppRouterViewModel,
    discoveryVM: DiscoveryViewModel,
    incomingRequestsCount: Int = 0,
) {
    val isDark = router.isDark
    val headerBg = WaveyPalette.headerBackground(isDark)
    val headerBorder = WaveyPalette.headerBorder(isDark)
    val circleBtnBg = WaveyPalette.headerCircleFill(isDark)
    val circleBtnBorder = WaveyPalette.headerCircleBorder(isDark)
    val titleColor = WaveyPalette.primaryText(isDark)
    val kickerColor = WaveyPalette.accentLabel(isDark)

    Column(modifier = Modifier.fillMaxWidth().background(headerBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(circleBtnBg)
                    .border(1.dp, circleBtnBorder, CircleShape)
                    .clickable {
                        if ((router.activeRoute == AppRoute.MATCHES || router.activeRoute == AppRoute.NEARBY) && discoveryVM.selectedPersonId != null) {
                            discoveryVM.selectedPersonId = null
                        } else {
                            discoveryVM.selectedPersonId = null
                            router.activeRoute = AppRoute.HOME
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Zurück", tint = titleColor, modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val kickerText = if ((router.activeRoute == AppRoute.MATCHES || router.activeRoute == AppRoute.NEARBY) && discoveryVM.selectedPerson != null) {
                    "KIEZ-PROFIL · ${discoveryVM.selectedPerson?.area ?: router.currentAreaName}".uppercase()
                } else {
                    "FM 88.4 · ${router.currentAreaName}".uppercase()
                }
                Text(kickerText, style = WaveyTypography.mono(9f, FontWeight.SemiBold).copy(letterSpacing = 1.1.sp), color = kickerColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(discoveryVM.selectedPerson?.name ?: router.activeRoute.title, style = WaveyTypography.serif(21f), color = titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(circleBtnBg)
                        .border(1.dp, circleBtnBorder, CircleShape)
                        .clickable { router.friendsInboxOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(Icons.Filled.Group, contentDescription = "Freunde & Anfragen", tint = titleColor, modifier = Modifier.size(16.dp))
                        if (incomingRequestsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 4.dp, y = (-3).dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(WaveyPalette.terracotta),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(circleBtnBg)
                        .border(1.dp, circleBtnBorder, CircleShape)
                        .clickable { router.isDark = !router.isDark },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Theme",
                        tint = if (isDark) WaveyPalette.ochre else Color.fromHex("#562617"),
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (router.activeRoute != AppRoute.HUB) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(circleBtnBg)
                            .border(1.dp, circleBtnBorder, CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.HUB
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Hub", tint = WaveyPalette.petrolTintText(isDark), modifier = Modifier.size(16.dp))
                    }
                }

                if (router.activeRoute != AppRoute.PROFILE) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color.fromHex("#262119") else WaveyPalette.petrol)
                            .border(1.dp, if (isDark) WaveyPalette.ochre.copy(alpha = 0.70f) else Color.fromHex("#562617"), CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.PROFILE
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("LU", style = WaveyTypography.mono(10f), color = if (isDark) Color.fromHex("#E8C084") else WaveyPalette.ivory)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(headerBorder))
    }
}
