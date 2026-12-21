package com.wavey.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

fun Color.Companion.fromHex(hex: String): Color {
    val cleaned = hex.trim().removePrefix("#")
    val value = cleaned.toLongOrNull(16)
    return if (cleaned.length == 6 && value != null) {
        Color((0xFF000000L or value).toInt())
    } else if (cleaned.length == 8 && value != null) {
        Color(value.toInt())
    } else {
        Color(0xFF3E92A3.toInt())
    }
}

object WaveyPalette {
    // Core Mineral Palette (1:1 with Wavey 2D Flat System)
    val petrol = Color.fromHex("#3E92A3")
    val sage = Color.fromHex("#5B8E4E")
    val ochre = Color.fromHex("#C99853")
    val terracotta = Color.fromHex("#B3644B")
    val plum = Color.fromHex("#9588A5")
    val cobalt = Color.fromHex("#3B73B5")
    val ivory = Color.fromHex("#FAF6F0")
    val warmPaper = Color.fromHex("#EFE8DE")
    val voiceOrange = Color.fromHex("#EA580C")

    fun homeBackground(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#101718") else Color.fromHex("#F9F7F2")

    fun interiorBackground(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#141618") else Color.fromHex("#EDE5DC")

    fun cardSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#1A2225") else Color.fromHex("#FAF6F0")

    fun subtleSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#131A1C") else Color.fromHex("#EFE8DE")

    fun border(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#2E4146") else Color.fromHex("#CFC3B5")

    fun primaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#F3ECE4") else Color.fromHex("#221B18")

    fun secondaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#9BA6A3") else Color.fromHex("#6B5F56")

    fun accentLabel(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#C99853") else Color.fromHex("#B3644B")
}

object WaveyTypography {
    fun serif(size: Float, italic: Boolean = false, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
        fontSize = size.sp,
        fontWeight = weight,
        fontFamily = FontFamily.Serif,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
    )

    fun display(size: Float, weight: FontWeight = FontWeight.ExtraBold): TextStyle = TextStyle(
        fontSize = size.sp,
        fontWeight = weight,
        fontFamily = FontFamily.SansSerif,
    )

    fun mono(size: Float, weight: FontWeight = FontWeight.Bold): TextStyle = TextStyle(
        fontSize = size.sp,
        fontWeight = weight,
        fontFamily = FontFamily.Monospace,
    )

    fun body(size: Float, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
        fontSize = size.sp,
        fontWeight = weight,
        fontFamily = FontFamily.SansSerif,
    )
}
