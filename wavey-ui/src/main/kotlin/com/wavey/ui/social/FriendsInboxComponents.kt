package com.wavey.ui.social

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.discovery.Person
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

internal val MineralDarkText = Color.fromHex("#F3ECE4")
internal val MineralDarkMuted = Color.fromHex("#A39E96")
internal val MineralLightText = Color.fromHex("#261D1A")
internal val MineralLightMuted = Color.fromHex("#5A4B43")
internal val MineralPetrolTextDark = Color.fromHex("#9ED5DF")
internal val MineralPetrolTextLight = Color.fromHex("#215863")
internal val MineralMossTextDark = Color.fromHex("#B7DBA8")
internal val MineralMossTextLight = Color.fromHex("#2F5626")

@Composable
internal fun CompactTeardropAvatar(
    person: Person,
    size: Dp = 40.dp,
    isDark: Boolean = true,
) {
    val teardrop = RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 50,
        bottomStartPercent = 22,
    )
    val borderColor = if (isDark) WaveyPalette.ochre.copy(alpha = 0.55f) else WaveyPalette.terracotta.copy(alpha = 0.45f)
    val frameBg = if (isDark) Color.fromHex("#241F1A").copy(alpha = 0.85f) else Color.fromHex("#EFE6DC")
    val fallbackBg = Color.fromHex(person.paletteHexes.firstOrNull() ?: "#3E92A3")

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(teardrop)
                .background(frameBg)
                .border(1.dp, borderColor, teardrop)
                .padding(1.5.dp)
                .clip(teardrop),
            contentAlignment = Alignment.Center,
        ) {
            if (!person.photoURL.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = person.photoURL,
                    contentDescription = person.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = { AvatarInitialsFallback(person.name, fallbackBg) },
                    error = { AvatarInitialsFallback(person.name, fallbackBg) },
                )
            } else {
                AvatarInitialsFallback(person.name, fallbackBg)
            }
        }

        if (person.isLiveNow) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(WaveyPalette.sage)
                    .border(
                        1.5.dp,
                        if (isDark) WaveyPalette.cardSurface(true) else WaveyPalette.ivory,
                        CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun AvatarInitialsFallback(name: String, bg: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.take(2).uppercase(),
            style = WaveyTypography.body(11f, FontWeight.Bold),
            color = WaveyPalette.ivory,
        )
    }
}

@Composable
internal fun CommunityStampPill(count: Int, isDark: Boolean) {
    if (count <= 0) return
    val bg = if (isDark) Color.fromHex("#1B2619").copy(alpha = 0.78f) else Color.fromHex("#E8F1E4")
    val fg = if (isDark) MineralMossTextDark else MineralMossTextLight
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, WaveyPalette.sage.copy(alpha = if (isDark) 0.45f else 0.35f), CircleShape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = fg, modifier = Modifier.size(10.dp))
        Text("${count}×", style = WaveyTypography.mono(9.5f, FontWeight.Bold), color = fg)
    }
}

@Composable
internal fun SubtleCardWaveCanvas(isDark: Boolean, modifier: Modifier = Modifier) {
    val alpha = if (isDark) 0.24f else 0.18f
    Canvas(modifier = modifier.width(112.dp).height(42.dp)) {
        val w = size.width
        val h = size.height
        val p1 = Path().apply {
            moveTo(w * 0.04f, h * 0.78f)
            cubicTo(w * 0.28f, h * 0.40f, w * 0.52f, h * 0.90f, w, h * 0.45f)
        }
        val p2 = Path().apply {
            moveTo(w * 0.15f, h * 0.94f)
            cubicTo(w * 0.38f, h * 0.62f, w * 0.62f, h * 1.0f, w, h * 0.66f)
        }
        drawPath(p1, WaveyPalette.ochre.copy(alpha = alpha), style = Stroke(width = 1.2.dp.toPx()))
        drawPath(p2, WaveyPalette.petrol.copy(alpha = alpha), style = Stroke(width = 1.1.dp.toPx()))
    }
}

@Composable
internal fun FriendsSearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isDark: Boolean,
    onOpenQr: () -> Unit,
    onClose: () -> Unit,
) {
    val primary = if (isDark) MineralDarkText else MineralLightText
    val muted = if (isDark) MineralDarkMuted else MineralLightMuted
    val inputBg = WaveyPalette.subtleSurface(isDark).copy(alpha = if (isDark) 0.75f else 0.85f)
    val border = WaveyPalette.border(isDark).copy(alpha = 0.85f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(CircleShape)
                .background(inputBg)
                .border(1.dp, border, CircleShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(15.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text("Name, Café oder Kiez…", style = WaveyTypography.body(12.5f), color = muted.copy(alpha = 0.75f))
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = WaveyTypography.body(12.5f).copy(color = primary),
                    cursorBrush = SolidColor(WaveyPalette.ochre),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Suche leeren",
                    tint = muted,
                    modifier = Modifier.size(14.dp).clickable { onQueryChange("") },
                )
            }
        }

        Row(
            modifier = Modifier
                .height(38.dp)
                .clip(CircleShape)
                .background(if (isDark) Color.fromHex("#141C1E").copy(alpha = 0.85f) else WaveyPalette.petrol.copy(alpha = 0.14f))
                .border(
                    1.dp,
                    if (isDark) Color.fromHex("#314448") else WaveyPalette.petrol.copy(alpha = 0.40f),
                    CircleShape,
                )
                .clickable(onClick = onOpenQr)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            val qrTint = if (isDark) MineralPetrolTextDark else MineralPetrolTextLight
            Icon(Icons.Filled.QrCode2, contentDescription = "QR-Einladung", tint = qrTint, modifier = Modifier.size(14.dp))
            Text("QR", style = WaveyTypography.body(12f, FontWeight.SemiBold), color = qrTint)
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(inputBg)
                .border(1.dp, border, CircleShape)
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = muted, modifier = Modifier.size(16.dp))
        }
    }
}
