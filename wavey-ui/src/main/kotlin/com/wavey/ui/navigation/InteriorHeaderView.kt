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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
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
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun InteriorHeaderView(router: AppRouterViewModel, discoveryVM: DiscoveryViewModel) {
    val isDark = router.isDark
    val headerBg = Color.fromHex(if (isDark) "#16191B" else "#FAF6F0").copy(alpha = 0.95f)
    val headerBorder = Color.fromHex(if (isDark) "#2D3033" else "#D3C6B8")
    val circleBtnBg = Color.fromHex(if (isDark) "#1E2224" else "#EFE9E1")
    val circleBtnBorder = Color.fromHex(if (isDark) "#383C3F" else "#C5B8AA")
    val titleColor = Color.fromHex(if (isDark) "#F3ECE4" else "#261D1A")
    val kickerColor = Color.fromHex(if (isDark) "#C99853" else "#B3644B")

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
                    .size(33.dp)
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

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(33.dp)
                        .clip(CircleShape)
                        .background(circleBtnBg)
                        .border(1.dp, circleBtnBorder, CircleShape)
                        .clickable { router.isDark = !router.isDark },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Theme",
                        tint = Color.fromHex(if (isDark) "#C99853" else "#562617"),
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (router.activeRoute != AppRoute.HUB) {
                    Box(
                        modifier = Modifier
                            .size(33.dp)
                            .clip(CircleShape)
                            .background(circleBtnBg)
                            .border(1.dp, circleBtnBorder, CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.HUB
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Hub", tint = Color.fromHex(if (isDark) "#7EC4CF" else "#2A5C66"), modifier = Modifier.size(16.dp))
                    }
                }

                if (router.activeRoute != AppRoute.PROFILE) {
                    Box(
                        modifier = Modifier
                            .size(33.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex(if (isDark) "#262119" else "#3E92A3"))
                            .border(1.dp, if (isDark) Color.fromHex("#C99853").copy(alpha = 0.70f) else Color.fromHex("#562617"), CircleShape)
                            .clickable {
                                discoveryVM.selectedPersonId = null
                                router.activeRoute = AppRoute.PROFILE
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("LU", style = WaveyTypography.mono(10f), color = Color.fromHex(if (isDark) "#E8C084" else "#FAF6F0"))
                    }
                }

                Row(
                    modifier = Modifier
                        .height(33.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex(if (isDark) "#1B2A2E" else "#261D1A"))
                        .border(1.dp, if (isDark) Color.fromHex("#3E92A3").copy(alpha = 0.60f) else Color.fromHex("#261D1A"), RoundedCornerShape(percent = 50))
                        .clickable {
                            discoveryVM.selectedPersonId = null
                            router.activeRoute = AppRoute.HOME
                        }
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val fg = Color.fromHex(if (isDark) "#9ED5DF" else "#FAF6F0")
                    Icon(Icons.Filled.Waves, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                    Text("Welle", style = WaveyTypography.body(11.5f, FontWeight.Bold), color = fg)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(headerBorder))
    }
}
