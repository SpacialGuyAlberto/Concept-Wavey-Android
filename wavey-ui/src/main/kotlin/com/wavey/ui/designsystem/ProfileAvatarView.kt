package com.wavey.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.wavey.core.discovery.Person
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun ProfileAvatarView(
    person: Person,
    size: Dp = 56.dp,
    teardropFrame: Boolean = false,
    showLiveDot: Boolean = false,
    isDark: Boolean = true,
    allowHardware: Boolean = false,
    modifier: Modifier = Modifier,
) {
    ProfileAvatarView(
        name = person.name,
        photoURL = person.photoURL,
        paletteHexes = person.paletteHexes,
        size = size,
        teardropFrame = teardropFrame,
        showLiveDot = showLiveDot,
        isDark = isDark,
        allowHardware = allowHardware,
        modifier = modifier,
    )
}

@Composable
fun ProfileAvatarView(
    name: String,
    photoURL: String?,
    paletteHexes: List<String> = listOf("#c9b29b", "#9c664e"),
    size: Dp = 56.dp,
    teardropFrame: Boolean = false,
    showLiveDot: Boolean = false,
    isDark: Boolean = true,
    allowHardware: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase()
    val teardropShape = RoundedCornerShape(
        topStart = size / 2,
        topEnd = size / 2,
        bottomEnd = size / 2,
        bottomStart = size * 0.2f,
    )

    Box(modifier = modifier, contentAlignment = Alignment.BottomEnd) {
        val frameModifier = if (teardropFrame) {
            Modifier
                .background(if (isDark) androidx.compose.ui.graphics.Color.fromHex("#162124") else WaveyPalette.ivory, teardropShape)
                .border(
                    width = 2.dp,
                    color = if (isDark) WaveyPalette.petrol.copy(alpha = 0.8f) else WaveyPalette.terracotta.copy(alpha = 0.75f),
                    shape = teardropShape,
                )
                .padding(3.dp)
        } else {
            Modifier
        }

        Box(modifier = frameModifier) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (!photoURL.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(photoURL)
                            .allowHardware(allowHardware)
                            .build(),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { FallbackAvatar(initials, paletteHexes, size) },
                        error = { FallbackAvatar(initials, paletteHexes, size) },
                    )
                } else {
                    FallbackAvatar(initials, paletteHexes, size)
                }
            }
        }

        if (showLiveDot) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.sage)
                    .border(
                        width = 2.dp,
                        color = if (isDark) androidx.compose.ui.graphics.Color.fromHex("#141D20") else WaveyPalette.ivory,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun FallbackAvatar(initials: String, paletteHexes: List<String>, size: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.fromHex(paletteHexes.firstOrNull() ?: "#3E92A3")),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = WaveyTypography.mono(size.value * 0.3f),
            color = WaveyPalette.ivory,
        )
    }
}
