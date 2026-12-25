package com.wavey.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ConnectionPulse(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val accentColor = WaveyPalette.accentLabel(isDark)
    val haloProgress = remember { Animatable(0f) }
    val dotsProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { haloProgress.animateTo(1f, tween(1350, easing = FastOutSlowInEasing)) }
        launch { dotsProgress.animateTo(1f, tween(1250, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))) }
    }

    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(360f / 156f)) {
        val sx = size.width / 360f
        val sy = size.height / 156f

        withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
            drawLine(
                color = accentColor.copy(alpha = 0.25f),
                start = Offset(21f, 78f),
                end = Offset(339f, 78f),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f))
            )

            val haloScale = 0.4f + 0.6f * haloProgress.value
            scale(haloScale, haloScale, pivot = Offset(180f, 78f)) {
                listOf(19f, 33f, 49f, 66f).forEach { r ->
                    drawCircle(
                        color = accentColor,
                        radius = r,
                        center = Offset(180f, 78f),
                        alpha = (1f - r / 88f) * haloProgress.value,
                        style = Stroke(width = 1.2f)
                    )
                }
            }

            val upperWave = Path().apply {
                moveTo(21f, 78f)
                cubicTo(61f, 78f, 70f, 30f, 101f, 30f)
                cubicTo(132f, 30f, 149f, 78f, 180f, 78f)
                cubicTo(211f, 78f, 225f, 30f, 259f, 30f)
                cubicTo(293f, 30f, 301f, 78f, 339f, 78f)
            }
            val lowerWave = Path().apply {
                moveTo(21f, 78f)
                cubicTo(61f, 78f, 70f, 126f, 101f, 126f)
                cubicTo(132f, 126f, 149f, 78f, 180f, 78f)
                cubicTo(211f, 78f, 225f, 126f, 259f, 126f)
                cubicTo(293f, 126f, 301f, 78f, 339f, 78f)
            }
            drawPath(upperWave, accentColor.copy(alpha = 0.5f), style = Stroke(width = 1.5f))
            drawPath(lowerWave, accentColor.copy(alpha = 0.5f), style = Stroke(width = 1.5f))

            val leftX = 63f + (180f - 63f) * dotsProgress.value
            val rightX = 297f - (297f - 180f) * dotsProgress.value

            drawCircle(accentColor.copy(alpha = 0.23f), radius = 12f, center = Offset(leftX, 78f))
            drawCircle(accentColor, radius = 5f, center = Offset(leftX, 78f))

            drawCircle(accentColor.copy(alpha = 0.23f), radius = 12f, center = Offset(rightX, 78f))
            drawCircle(accentColor, radius = 5f, center = Offset(rightX, 78f))
        }
    }
}

/** Short "Auf einer Welle." transition played between account and discover stages. */
@Composable
internal fun ConnectionScreen(
    isDark: Boolean,
    onSkip: () -> Unit,
    onComplete: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1450)
        onComplete()
    }

    Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 390.dp)
        ) {
            ConnectionPulse(isDark = isDark)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Auf einer Welle.",
                color = WaveyPalette.accentLabel(isDark),
                style = WaveyTypography.serif(size = 44f, italic = true),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onSkip) {
                Text(
                    text = "Animation überspringen",
                    color = WaveyPalette.primaryText(isDark),
                    style = WaveyTypography.body(size = 14f, weight = FontWeight.SemiBold)
                )
            }
        }
    }
}
