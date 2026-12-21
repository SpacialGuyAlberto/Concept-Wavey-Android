package com.wavey.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.fromHex
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

private data class OrbSpeck(
    val angle: Double,
    val radius: Double,
    val size: Double,
)

@Composable
fun WaveOrbCanvasView(
    energized: Boolean = false,
    speaking: Boolean = false,
    isDark: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var elapsedSeconds by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(Unit) {
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000.0
            }
        }
    }

    val specks = remember {
        List(72) { i ->
            OrbSpeck(
                angle = i * 2.399963,
                radius = sqrt(((i * 47) % 97) / 97.0),
                size = 0.5 + (i % 6) * 0.16,
            )
        }
    }

    Canvas(modifier = modifier) {
        val t = elapsedSeconds
        val talkMix = if (speaking) 1.0 else 0.0
        val boost = if (energized || speaking) 1.0 else 0.0
        val scale = minOf(size.width / 360.0, size.height / 270.0)
        val cx = size.width / 2.0
        val cy = size.height / 2.0

        val voicePulse = talkMix * sin(t * 8.5) * 3.2 + talkMix * 4.0
        val baseR = (64.0 + sin(t * 1.7) * 3.0 + boost * 9.0 + voicePulse) * scale
        val sphereR = baseR + 7.0 * scale

        // 1. Expanding outer concentric rings
        val idleRingColors = listOf(WaveyPalette.petrol, WaveyPalette.sage, WaveyPalette.ochre)
        for (i in 0 until 3) {
            val raw = t * (0.16 + talkMix * 0.14) + i / 3.0
            val progress = raw - kotlin.math.floor(raw)
            val ringR = (sphereR + (8.0 + progress * 48.0) * scale).toFloat()
            val alpha = ((1.0 - progress) * if (isDark) 0.36 else 0.40).toFloat()
            val ringColor = if (speaking) Color.fromHex("#FF9E58").copy(alpha = alpha) else idleRingColors[i].copy(alpha = alpha)
            drawCircle(
                color = ringColor,
                radius = ringR,
                center = Offset(cx.toFloat(), cy.toFloat()),
                style = Stroke(width = 1.2f * scale.toFloat()),
            )
        }

        // 2. Mineral sphere gradient fill
        val spherePath = Path().apply {
            addOval(
                Rect(
                    left = (cx - sphereR).toFloat(),
                    top = (cy - sphereR).toFloat(),
                    right = (cx + sphereR).toFloat(),
                    bottom = (cy + sphereR).toFloat(),
                ),
            )
        }
        val sphereBrush = Brush.linearGradient(
            colors = if (speaking) {
                listOf(Color.fromHex("#E06A30"), Color.fromHex("#EA580C"), Color.fromHex("#B3644B"))
            } else {
                listOf(WaveyPalette.petrol, WaveyPalette.sage, WaveyPalette.ochre)
            },
            start = Offset((cx - sphereR).toFloat(), (cy - sphereR * 0.65).toFloat()),
            end = Offset((cx + sphereR).toFloat(), (cy + sphereR * 0.75).toFloat()),
        )
        drawPath(spherePath, brush = sphereBrush)

        // 3. Soft ivory highlight glow + organic dust specks
        clipPath(spherePath) {
            val hlCenter = Offset((cx - 10.0 * scale).toFloat(), (cy - 11.0 * scale).toFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(WaveyPalette.ivory.copy(alpha = 0.80f), WaveyPalette.ivory.copy(alpha = 0.0f)),
                    center = hlCenter,
                    radius = (sphereR * 1.15).toFloat().coerceAtLeast(1f),
                ),
                radius = (sphereR * 1.15).toFloat(),
                center = hlCenter,
            )

            for (dot in specks) {
                val a = dot.angle + sin(t * 0.5) * 0.2
                val px = (cx + cos(a) * baseR * dot.radius).toFloat()
                val py = (cy + sin(a) * baseR * dot.radius).toFloat()
                val rDot = (dot.size * scale).toFloat()
                val opacity = ((0.18 + 0.30 * (0.5 + sin(t * 1.8 + dot.angle) * 0.5)) * (1.0 - dot.radius * 0.3)).toFloat()
                drawCircle(
                    color = WaveyPalette.ivory.copy(alpha = opacity.coerceIn(0f, 1f)),
                    radius = rDot,
                    center = Offset(px, py),
                )
            }
        }

        // 4. Crisp mineral ink rim
        val inkColor = if (speaking) Color.fromHex("#4D2113") else Color.fromHex("#153740")
        drawCircle(
            color = inkColor.copy(alpha = 0.95f),
            radius = sphereR.toFloat(),
            center = Offset(cx.toFloat(), cy.toFloat()),
            style = Stroke(width = (2.4 * scale).toFloat()),
        )

        // 5. Six harmonic deformed orbits
        val voiceDeform = 1.0 + talkMix * 0.42
        for (i in 0 until 6) {
            val orbit = Path()
            val steps = 90
            for (k in 0..steps) {
                val a = (k.toDouble() / steps) * PI * 2.0
                val rad = (
                    baseR / scale - 2.5 + i * 2.15 +
                        7.2 * voiceDeform * sin(a * 3 + t * (0.88 + talkMix * 0.65) + i * 0.85) +
                        4.0 * voiceDeform * cos(a * 5 - t * (0.58 + talkMix * 0.5) + i)
                    ) * scale
                val tilt = i * 0.56 + t * 0.17
                val px = cos(a) * rad
                val py = sin(a) * rad * (0.58 + i * 0.061)
                val rx = (cx + px * cos(tilt) - py * sin(tilt)).toFloat()
                val ry = (cy + px * sin(tilt) + py * cos(tilt)).toFloat()
                if (k == 0) orbit.moveTo(rx, ry) else orbit.lineTo(rx, ry)
            }
            orbit.close()
            val strokeColor = if (i == 5) {
                WaveyPalette.ivory.copy(alpha = 0.94f)
            } else {
                (if (speaking) Color.fromHex("#FFB67C") else Color.fromHex("#C0D8B4")).copy(alpha = 0.85f)
            }
            drawPath(orbit, color = strokeColor, style = Stroke(width = ((if (i == 5) 1.6 else 1.0) * scale).toFloat()))
        }

        // 6. Three horizontal carrier waves
        val halfW = size.width / 2.0
        for (i in 0 until 3) {
            val carrier = Path()
            val voiceAmp = talkMix * (10.0 + abs(sin(t * 10.5 + i)) * 12.0)
            var x = -halfW
            var first = true
            while (x <= halfW) {
                val normX = x / scale
                val env = exp(-(normX * normX) / (2.0 * 74.0 * 74.0))
                val yOffset = (
                    sin(normX * 0.049 - t * (2.0 + talkMix * 2.2) + i * 0.98) *
                        (4.0 + env * (20.0 + boost * 10.0 + voiceAmp - i * 3.0)) +
                        (i - 1) * 3.0
                    ) * scale
                val ptX = (cx + x).toFloat()
                val ptY = (cy + yOffset).toFloat()
                if (first) {
                    carrier.moveTo(ptX, ptY)
                    first = false
                } else {
                    carrier.lineTo(ptX, ptY)
                }
                x += 3.0
            }
            val cColor = if (i == 0) {
                WaveyPalette.ivory.copy(alpha = 0.92f)
            } else {
                (if (speaking) Color.fromHex("#FFA666") else Color.fromHex("#84C4D0")).copy(alpha = 0.78f)
            }
            drawPath(carrier, color = cColor, style = Stroke(width = ((if (i == 0) 1.6 else 1.0) * scale).toFloat()))
        }
    }
}
