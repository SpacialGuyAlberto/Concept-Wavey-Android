package com.wavey.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun Modifier.waveyGlassShape(
    shape: Shape,
    isDark: Boolean,
    tintOpacity: Float,
    elevation: Dp,
): Modifier {
    val bgColor = if (isDark) {
        Color.fromHex("#0E171A").copy(alpha = (tintOpacity + 0.56f).coerceIn(0.76f, 0.96f))
    } else {
        Color.fromHex("#FAF6F0").copy(alpha = (tintOpacity + 0.50f).coerceIn(0.84f, 0.96f))
    }
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color.fromHex("#4B6469").copy(alpha = 0.65f),
                Color.fromHex("#29393D").copy(alpha = 0.75f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.85f),
                Color.fromHex("#C9BDB0").copy(alpha = 0.65f),
            )
        },
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.15f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.15f),
        )
        .clip(shape)
        .background(bgColor, shape)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
}

fun Modifier.waveyGlassCard(
    isDark: Boolean,
    cornerRadius: Dp = 24.dp,
    tintOpacity: Float = 0.28f,
): Modifier = waveyGlassShape(
    shape = RoundedCornerShape(cornerRadius),
    isDark = isDark,
    tintOpacity = tintOpacity,
    elevation = 14.dp,
)

fun Modifier.waveyGlassCapsule(
    isDark: Boolean,
    tintOpacity: Float = 0.28f,
): Modifier = waveyGlassShape(
    shape = RoundedCornerShape(percent = 50),
    isDark = isDark,
    tintOpacity = tintOpacity,
    elevation = 10.dp,
)

fun Modifier.waveyGlassCircle(
    isDark: Boolean,
    tintOpacity: Float = 0.28f,
): Modifier = waveyGlassShape(
    shape = CircleShape,
    isDark = isDark,
    tintOpacity = tintOpacity,
    elevation = 8.dp,
)
