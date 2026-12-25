package com.wavey.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.fromHex
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private data class Dot(val x: Float, val y: Float, val r: Float, val opacity: Float, val isGold: Boolean)

private val precomputedDots: List<Dot> = List(115) { i ->
    val a = i * 2.39996
    val r = 235.0 * sqrt((i + 1) / 115.0)
    Dot(
        x = (360.0 + cos(a) * r).toFloat(),
        y = (240.0 + sin(a) * r * 0.78).toFloat(),
        r = if (i % 11 == 0) 1.25f else 0.65f,
        opacity = 0.22f + (i % 7) * 0.085f,
        isGold = i % 4 == 0
    )
}

private val precomputedWavePaths: List<Path> = List(9) { i ->
    Path().apply {
        for (j in 0 until 193) {
            val x = j * 3.75
            val envelope = exp(-((x - 360.0).pow(2)) / 33500.0)
            val y = 240.0 +
                    sin(x / (28.0 + i * 1.9) + i * 0.66) * (8.0 + 23.0 * envelope) +
                    sin(x / 72.0 + i * 0.5) * (4.0 + i * 0.85)
            if (j == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat())
        }
    }
}

private val precomputedOrbits: List<Path> = List(18) { i ->
    Path().apply {
        val a = i * 0.46
        val cosA = cos(a)
        val sinA = sin(a)
        for (j in 0 until 141) {
            val t = (j / 140.0) * PI * 2.0
            val warp = 1.0 + 0.12 * sin(t * 3.0 + i * 0.81) + 0.038 * cos(t * 5.0 - i * 0.5)
            val x = cos(t) * (87.0 + 5.0 * sin(i.toDouble())) * warp
            val y = sin(t) * (33.0 + 47.0 * abs(sin(i * 0.38 + 0.16))) * warp
            val px = (360.0 + x * cosA - y * sinA).toFloat()
            val py = (240.0 + x * sinA + y * cosA).toFloat()
            if (j == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
}

/** Ambient breathing wave sphere rendered behind the account flow (720×480 virtual canvas). */
@Composable
fun PulseArt(
    paused: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(paused) {
        if (paused) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsedSec += (now - lastNanos) / 1_000_000_000f
            lastNanos = now
        }
    }

    val breatheScale = 1f + 0.035f * sin(elapsedSec * (2f * PI.toFloat() / 7f))
    val orbitRotation = (elapsedSec / 38f) * 360f % 360f
    val waveScaleY = 1f + 0.08f * sin(elapsedSec * (2f * PI.toFloat() / 6f))
    val artAlpha = if (isDark) 0.72f else 0.42f

    Canvas(modifier = modifier.graphicsLayer { alpha = artAlpha }) {
        val scaleFactor = maxOf(size.width / 720f, size.height / 480f)
        val offsetX = (size.width - 720f * scaleFactor) / 2f
        val offsetY = (size.height - 480f * scaleFactor) / 2f

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleFactor, scaleFactor, pivot = Offset.Zero)
        }) {
            val center = Offset(360f, 240f)

            // Halo
            scale(breatheScale, breatheScale, pivot = center) {
                drawOval(
                    brush = Brush.radialGradient(
                        0.0f to Color.fromHex("#9CB968").copy(alpha = 0.45f),
                        0.44f to WaveyPalette.sage.copy(alpha = 0.23f),
                        1.0f to WaveyPalette.petrol.copy(alpha = 0f),
                        center = center,
                        radius = 223f
                    ),
                    topLeft = Offset(360f - 223f, 240f - 189f),
                    size = Size(446f, 378f),
                    alpha = 0.75f
                )
            }

            // Phyllotaxis dots
            precomputedDots.forEach { dot ->
                drawCircle(
                    color = if (dot.isGold) WaveyPalette.ochre else Color.fromHex("#A6CBBF"),
                    radius = dot.r,
                    center = Offset(dot.x, dot.y),
                    alpha = dot.opacity
                )
            }

            // Concentric rings
            listOf(108f, 127f, 146f, 167f, 192f).forEachIndexed { i, r ->
                drawCircle(
                    color = if (i % 2 == 1) WaveyPalette.ochre else WaveyPalette.petrol,
                    radius = r,
                    center = center,
                    alpha = 0.23f - i * 0.029f,
                    style = Stroke(
                        width = 1f,
                        pathEffect = if (i == 4) PathEffect.dashPathEffect(floatArrayOf(2f, 6f)) else null
                    )
                )
            }

            // Crosshair & cardinal points
            val crosshairDash = PathEffect.dashPathEffect(floatArrayOf(2f, 7f))
            val crosshairColor = Color.fromHex("#A8CFBD").copy(alpha = 0.13f)
            drawLine(crosshairColor, Offset(360f, 40f), Offset(360f, 440f), 1f, pathEffect = crosshairDash)
            drawLine(crosshairColor, Offset(128f, 240f), Offset(592f, 240f), 1f, pathEffect = crosshairDash)
            listOf(Offset(360f, 73f), Offset(360f, 407f), Offset(193f, 240f), Offset(527f, 240f)).forEach { pt ->
                drawCircle(Color.fromHex("#B9D8BD"), radius = 2.6f, center = pt, alpha = 0.58f)
            }

            // Breathing sphere + rotating orbits
            scale(breatheScale, breatheScale, pivot = center) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color.fromHex("#E5EAD0"),
                        0.18f to Color.fromHex("#B6D3A6"),
                        0.48f to Color.fromHex("#6F9B78"),
                        0.76f to Color.fromHex("#315951"),
                        1.0f to Color.fromHex("#172E30"),
                        center = Offset(360f - 78f * 0.26f, 240f - 78f * 0.38f),
                        radius = 78f * 1.44f
                    ),
                    radius = 78f,
                    center = center,
                    alpha = 0.94f
                )

                val orbitBrush = Brush.linearGradient(
                    0.0f to Color.fromHex("#8DCFE0"),
                    0.51f to Color.fromHex("#D2EAD2"),
                    1.0f to WaveyPalette.ochre,
                    start = Offset(267f, 173f),
                    end = Offset(460f, 306f)
                )
                rotate(orbitRotation, pivot = center) {
                    precomputedOrbits.forEachIndexed { i, path ->
                        drawPath(
                            path = path,
                            brush = orbitBrush,
                            alpha = 0.48f + (i % 4) * 0.12f,
                            style = Stroke(width = if (i % 5 == 0) 1.3f else 0.8f)
                        )
                    }
                }
            }

            // Waves
            val waveBrush = Brush.linearGradient(
                0.0f to Color.fromHex("#76C5D3").copy(alpha = 0.15f),
                0.24f to Color.fromHex("#76C5D3").copy(alpha = 0.86f),
                0.51f to WaveyPalette.ivory,
                0.77f to WaveyPalette.petrol.copy(alpha = 0.85f),
                1.0f to Color.fromHex("#76C5D3").copy(alpha = 0.15f),
                start = Offset(0f, 240f),
                end = Offset(720f, 240f)
            )
            scale(1f, waveScaleY, pivot = center) {
                precomputedWavePaths.forEachIndexed { i, path ->
                    drawPath(
                        path = path,
                        brush = waveBrush,
                        alpha = if (i == 2) 0.98f else 0.27f + (i % 4) * 0.13f,
                        style = Stroke(width = if (i == 2) 1.65f else 0.8f)
                    )
                }
            }

            // Accent stars
            drawCircle(WaveyPalette.ochre, radius = 2.1f, center = Offset(244f, 178f))
            drawCircle(WaveyPalette.ochre, radius = 2.3f, center = Offset(473f, 311f))
            drawCircle(Color.fromHex("#B1E3DC"), radius = 1.75f, center = Offset(426f, 126f))
        }
    }
}
