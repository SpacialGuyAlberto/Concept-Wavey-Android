package com.wavey.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.designsystem.QuadMenuIconKind
import com.wavey.ui.designsystem.QuadMenuStampView
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

internal data class HomeColors(
    val title: Color,
    val muted: Color,
    val accentSoft: Color,
    val tileFill: Color,
    val tileBorder: Color,
    val hairline: Color,
)
private fun homeColors(isDark: Boolean) = HomeColors(
    title = Color.fromHex(if (isDark) "#F3F1EC" else "#1E1A17"),
    muted = Color.fromHex(if (isDark) "#9BA6A3" else "#6B5F56"),
    accentSoft = Color.fromHex(if (isDark) "#8EC5CE" else "#2F7F8E"),
    tileFill = Color.fromHex(if (isDark) "#1A2326" else "#FAF6F0"),
    tileBorder = Color.fromHex(if (isDark) "#2C3A3E" else "#D6CABD"),
    hairline = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.07f),
)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeView(
    router: AppRouterViewModel,
    savedCount: Int,
    acceptedMeetingsCount: Int,
    incomingRequestsCount: Int = 0,
    onSubmitImpulse: (String) -> Unit,
    onCreateEvent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val c = homeColors(isDark)
    var quickAccessExpanded by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WaveyPalette.homeBackground(isDark)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeaderBar(router = router, savedCount = savedCount, c = c)
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
        HomeUtilityRow(
            router = router,
            acceptedMeetingsCount = acceptedMeetingsCount,
            incomingRequestsCount = incomingRequestsCount,
            c = c,
        )

        // Greeting
        Column(
            modifier = Modifier.padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val talkingOrAccent = if (router.isTalking) WaveyPalette.voiceOrange else c.accentSoft
            Text(
                text = "Hey Luis!",
                style = WaveyTypography.body(14f, FontWeight.Medium),
                color = talkingOrAccent,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Text(
                text = "Was möchtest du",
                style = WaveyTypography.display(34f, FontWeight.Bold).copy(letterSpacing = (-0.6).sp),
                color = c.title,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "heute erleben?",
                style = WaveyTypography.serif(40f, italic = true),
                color = talkingOrAccent,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.weight(1f).heightIn(min = 4.dp))

        // Living Wave Orb (tap = Hub · long press = Voice)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .combinedClickable(
                    onClick = {
                        router.pulseWave()
                        router.activeRoute = AppRoute.HUB
                    },
                    onLongClick = {
                        router.isTalking = false
                        router.voiceModalOpen = true
                    },
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            WaveOrbCanvasView(
                energized = router.waveEnergized,
                speaking = router.isTalking,
                isDark = isDark,
                modifier = Modifier.fillMaxSize(),
            )
            if (router.isTalking) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .size(34.dp)
                        .shadow(12.dp, CircleShape, ambientColor = WaveyPalette.voiceOrange, spotColor = WaveyPalette.voiceOrange)
                        .clip(CircleShape)
                        .background(WaveyPalette.voiceOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }

        // "Wellen-Puls entdecken" link
        Row(
            modifier = Modifier
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    router.pulseWave()
                    router.activeRoute = AppRoute.HUB
                }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val linkColor = if (router.isTalking) WaveyPalette.voiceOrange else c.title.copy(alpha = 0.9f)
            Text(
                text = if (router.isTalking) "Wavey hört dir gerade zu…" else "Wellen-Puls entdecken",
                style = WaveyTypography.body(14.5f, FontWeight.SemiBold),
                color = linkColor,
            )
            if (!router.isTalking) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = linkColor, modifier = Modifier.size(14.dp))
            }
        }

        Spacer(modifier = Modifier.weight(1f).heightIn(min = 10.dp))

        // Schnellzugriff (collapsible 2x2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { quickAccessExpanded = !quickAccessExpanded }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Schnellzugriff",
                    style = WaveyTypography.body(14f, FontWeight.Medium),
                    color = c.title.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (quickAccessExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (quickAccessExpanded) "Einklappen" else "Ausklappen",
                    tint = c.title.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp),
                )
            }

            AnimatedVisibility(
                visible = quickAccessExpanded,
                enter = fadeIn() + slideInVertically { -it / 3 },
                exit = fadeOut() + slideOutVertically { -it / 3 },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile("Karte", c, Modifier.weight(1f), icon = {
                            QuadMenuStampView(kind = QuadMenuIconKind.MAP, size = 26.dp)
                        }) { router.activeRoute = AppRoute.MAP }
                        QuickTile("Event erstellen", c, Modifier.weight(1f), icon = {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = c.title, modifier = Modifier.size(26.dp))
                        }) { onCreateEvent() }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickTile("Matches", c, Modifier.weight(1f), icon = {
                            QuadMenuStampView(kind = QuadMenuIconKind.MATCHES, size = 26.dp)
                        }) { router.activeRoute = AppRoute.MATCHES }
                        QuickTile("In der Nähe", c, Modifier.weight(1f), icon = {
                            QuadMenuStampView(kind = QuadMenuIconKind.NEARBY, size = 26.dp)
                        }) { router.activeRoute = AppRoute.NEARBY }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f).heightIn(min = 12.dp))

        HomeBottomInputBar(
            router = router,
            onSubmitImpulse = onSubmitImpulse,
            c = c,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 14.dp),
        )
    }
}
