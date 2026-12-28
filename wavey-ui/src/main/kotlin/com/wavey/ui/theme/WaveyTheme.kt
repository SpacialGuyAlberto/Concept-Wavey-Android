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

/** Single source of truth for all Wavey color tokens (80s Mineral Matte + Editorial Petrol). */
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
    val danger = Color.fromHex("#C85338")
    val warningGold = Color.fromHex("#D99B43")

    // Editorial Surfaces (Home & Event Composer)
    fun homeBackground(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#0F1719") else Color.fromHex("#F9F7F2")

    fun editorialCardSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#131E20") else Color.fromHex("#FFFEFA")

    fun editorialSubtleSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#142023") else Color.fromHex("#EAE7DF")

    fun editorialInputSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#0F1719") else Color.fromHex("#F3F1EA")

    fun editorialBorder(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#233A3C") else Color.fromHex("#DCDAD0")

    fun editorialPrimaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#F2F6F4") else Color.fromHex("#172B2B")

    fun editorialSecondaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#8FA5A0") else Color.fromHex("#526661")

    fun editorialAccent(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#2ED3B7") else Color.fromHex("#096B61")

    fun editorialAccentSolid(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#0E8A7D") else Color.fromHex("#096B61")

    fun editorialAccentSoftBg(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#0E3A38") else Color.fromHex("#E4F2EB")

    // Interior & Smart Calendar Matte Surfaces
    fun interiorBackground(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#141618") else Color.fromHex("#EDE5DC")

    fun cardSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#1C1F21") else Color.fromHex("#FAF6F0")

    fun subtleSurface(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#141618") else Color.fromHex("#EFE9E1")

    fun border(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#363A3D") else Color.fromHex("#C9BBAE")

    fun headerBackground(isDark: Boolean): Color =
        Color.fromHex(if (isDark) "#16191B" else "#FAF6F0").copy(alpha = 0.95f)

    fun headerBorder(isDark: Boolean): Color =
        Color.fromHex(if (isDark) "#2D3033" else "#D3C6B8")

    fun headerCircleFill(isDark: Boolean): Color =
        Color.fromHex(if (isDark) "#1E2224" else "#EFE9E1")

    fun headerCircleBorder(isDark: Boolean): Color =
        Color.fromHex(if (isDark) "#383C3F" else "#C5B8AA")

    fun primaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#F3ECE4") else Color.fromHex("#261D1A")

    fun secondaryText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#A39E96") else Color.fromHex("#5A4B43")

    fun accentLabel(isDark: Boolean): Color =
        if (isDark) ochre else terracotta

    fun petrolTintText(isDark: Boolean): Color =
        if (isDark) Color.fromHex("#7EC4CF") else Color.fromHex("#2A5C66")

    fun editorial(isDark: Boolean): WaveyEditorialTheme = WaveyEditorialTheme(isDark)
}

/** Convenience wrapper for views using the Editorial Petrol surface family (e.g., Event Composer). */
data class WaveyEditorialTheme(val isDark: Boolean) {
    val modalBackground: Color get() = WaveyPalette.homeBackground(isDark)
    val modalBorder: Color get() = WaveyPalette.editorialBorder(isDark)
    val cardSurface: Color get() = WaveyPalette.editorialCardSurface(isDark)
    val subtleSurface: Color get() = WaveyPalette.editorialSubtleSurface(isDark)
    val inputSurface: Color get() = WaveyPalette.editorialInputSurface(isDark)
    val primaryText: Color get() = WaveyPalette.editorialPrimaryText(isDark)
    val secondaryText: Color get() = WaveyPalette.editorialSecondaryText(isDark)
    val accent: Color get() = WaveyPalette.editorialAccent(isDark)
    val accentSolid: Color get() = WaveyPalette.editorialAccentSolid(isDark)
    val accentSoftBg: Color get() = WaveyPalette.editorialAccentSoftBg(isDark)
    val danger: Color get() = WaveyPalette.danger
    val warningGold: Color get() = WaveyPalette.warningGold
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
