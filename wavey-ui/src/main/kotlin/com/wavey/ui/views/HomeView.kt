package com.wavey.ui.views

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.models.FlatStampKind
import com.wavey.ui.designsystem.QuadMenuIconKind
import com.wavey.ui.designsystem.QuadMenuStampView
import com.wavey.ui.designsystem.WaveOrbCanvasView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.viewmodels.AppRouterViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeView(
    router: AppRouterViewModel,
    savedCount: Int,
    acceptedMeetingsCount: Int,
    onSubmitImpulse: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WaveyPalette.homeBackground(isDark)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeaderBar(
            router = router,
            savedCount = savedCount,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp),
        )

        Column(
            modifier = Modifier.padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.petrol,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Hey Luis!",
                    style = WaveyTypography.body(13.5f, FontWeight.SemiBold),
                    color = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.petrol,
                )
            }
            Text(
                text = "Was möchtest du",
                style = WaveyTypography.display(34f, FontWeight.ExtraBold),
                color = WaveyPalette.primaryText(isDark),
            )
            Text(
                text = "heute erleben?",
                style = WaveyTypography.serif(42f, italic = true),
                color = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.petrol,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Living 60fps Wave Orb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .combinedClickable(
                    onClick = {
                        router.pulseWave()
                        router.activeRoute = AppRoute.HUB
                    },
                    onDoubleClick = {
                        router.pulseWave()
                        router.quadMenuOpen = !router.quadMenuOpen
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
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        // 2x2 Quick Quad Menu or Hint
        Box(
            modifier = Modifier
                .heightIn(min = 74.dp)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (router.quadMenuOpen && !router.isTalking) {
                QuadMenuGrid(router = router)
            } else {
                Text(
                    text = if (router.isTalking) "Wavey hört dir gerade zu…" else "Tippe auf die Welle · Doppeltipp für Schnellziele",
                    style = WaveyTypography.body(12.5f, FontWeight.Medium),
                    color = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.secondaryText(isDark),
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Accepted Meetings Pill
        Row(
            modifier = Modifier
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (isDark) Color.fromHex("#162419") else Color.fromHex("#EAF4E7"))
                .border(1.dp, WaveyPalette.sage.copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                .clickable { router.activeRoute = AppRoute.TREFFEN }
                .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = 22.dp)
            Text(
                text = "$acceptedMeetingsCount Treffen zugesagt · Video-Check",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = if (isDark) Color.fromHex("#D5EBD0") else Color.fromHex("#20451A"),
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = if (isDark) Color.fromHex("#D5EBD0") else Color.fromHex("#20451A"),
                modifier = Modifier.size(14.dp),
            )
        }

        // Bottom Whisper Input Bar
        HomeBottomInputBar(
            router = router,
            onSubmitImpulse = onSubmitImpulse,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
private fun HomeHeaderBar(
    router: AppRouterViewModel,
    savedCount: Int,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.petrol),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Waves, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
            }
            Text(
                text = "Wavey",
                style = WaveyTypography.display(21f, FontWeight.ExtraBold),
                color = WaveyPalette.primaryText(isDark),
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(percent = 50))
                .clickable { router.locationModalOpen = true }
                .padding(start = 5.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.terracotta),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(13.dp))
            }
            Text(
                text = router.currentAreaName,
                style = WaveyTypography.body(11.5f, FontWeight.Bold),
                color = WaveyPalette.primaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isDark) WaveyPalette.ochre else WaveyPalette.cobalt)
                .clickable {
                    router.isDark = !router.isDark
                    router.showToast(if (router.isDark) "Nacht-Modus aktiv" else "Tag-Modus aktiv")
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Theme wechseln",
                tint = WaveyPalette.ivory,
                modifier = Modifier.size(16.dp),
            )
        }

        Box(
            modifier = Modifier.clickable { router.activeRoute = AppRoute.CALENDAR },
            contentAlignment = Alignment.TopEnd,
        ) {
            QuadMenuStampView(kind = QuadMenuIconKind.CALENDAR, size = 34.dp)
            if (savedCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(WaveyPalette.terracotta),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$savedCount", style = WaveyTypography.mono(9.5f), color = WaveyPalette.ivory)
                }
            }
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(WaveyPalette.petrol)
                .clickable { router.activeRoute = AppRoute.PROFILE },
            contentAlignment = Alignment.Center,
        ) {
            Text("LU", style = WaveyTypography.mono(11f), color = WaveyPalette.ivory)
        }
    }
}

@Composable
private fun QuadMenuGrid(router: AppRouterViewModel) {
    val isDark = router.isDark
    val items = listOf(
        Triple(AppRoute.MAP, QuadMenuIconKind.MAP, "Karte"),
        Triple(AppRoute.CALENDAR, QuadMenuIconKind.CALENDAR, "Kalender"),
        Triple(AppRoute.MATCHES, QuadMenuIconKind.MATCHES, "Wer passt zu mir?"),
        Triple(AppRoute.NEARBY, QuadMenuIconKind.NEARBY, "In der Nähe"),
    )
    Column(
        modifier = Modifier.widthIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { (route, kind, label) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(WaveyPalette.cardSurface(isDark))
                            .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(percent = 50))
                            .clickable {
                                router.quadMenuOpen = false
                                router.activeRoute = route
                            }
                            .padding(vertical = 7.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QuadMenuStampView(kind = kind, size = 24.dp)
                        Text(
                            text = label,
                            style = WaveyTypography.body(11.5f, FontWeight.Bold),
                            color = WaveyPalette.primaryText(isDark),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBottomInputBar(
    router: AppRouterViewModel,
    onSubmitImpulse: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(WaveyPalette.cardSurface(isDark))
            .border(
                width = 1.2.dp,
                color = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.border(isDark),
                shape = RoundedCornerShape(percent = 50),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(WaveyPalette.petrol),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Waves, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
            if (router.homeInput.isEmpty()) {
                Text(
                    text = "Leise an Wavey schreiben…",
                    style = WaveyTypography.body(14f),
                    color = WaveyPalette.secondaryText(isDark),
                )
            }
            BasicTextField(
                value = router.homeInput,
                onValueChange = { router.homeInput = it },
                singleLine = true,
                textStyle = WaveyTypography.body(14f).copy(color = WaveyPalette.primaryText(isDark)),
                cursorBrush = SolidColor(WaveyPalette.petrol),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        val value = router.homeInput
                        router.homeInput = ""
                        onSubmitImpulse(value)
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.ochre)
                .clickable { router.voiceModalOpen = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Mic, contentDescription = "Sprach-Impuls", tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(WaveyPalette.sage)
                .clickable {
                    val value = router.homeInput
                    router.homeInput = ""
                    onSubmitImpulse(value)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ArrowUpward, contentDescription = "Senden", tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
        }
    }
}
