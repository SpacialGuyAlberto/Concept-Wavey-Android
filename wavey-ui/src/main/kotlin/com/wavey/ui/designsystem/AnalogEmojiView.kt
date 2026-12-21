package com.wavey.ui.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wavey.core.models.AnalogEmojiID
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.fromHex
import com.wavey.ui.theme.waveyGlassCapsule

@Composable
fun AnalogEmojiView(
    emoji: AnalogEmojiID,
    size: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = emoji.label },
    ) {
        val s = minOf(this.size.width, this.size.height) / 48f
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            val bg = Color.fromHex(emoji.circleHex)
            drawOval(color = bg, topLeft = Offset(1.5f, 1.5f), size = Size(45f, 45f))

            val ivory = WaveyPalette.ivory
            val cream = Color.fromHex("#EDE6DA")
            val terracotta = WaveyPalette.terracotta
            val ochre = WaveyPalette.ochre

            when (emoji) {
                AnalogEmojiID.KLAR -> {
                    drawRoundRect(Color.fromHex("#ADC6E3"), Offset(10.6f, 22.4f), Size(5.2f, 13.2f), CornerRadius(2.1f, 2.1f))
                    val hand = Path().apply {
                        moveTo(17.6f, 22.4f)
                        lineTo(21.8f, 13.2f)
                        quadraticTo(24.8f, 12.2f, 26.4f, 14.8f)
                        lineTo(25.4f, 20.6f)
                        lineTo(33.8f, 20.6f)
                        quadraticTo(35.8f, 21.0f, 35.6f, 23.2f)
                        lineTo(34.0f, 33.2f)
                        quadraticTo(33.4f, 35.6f, 30.8f, 35.6f)
                        lineTo(19.6f, 35.6f)
                        quadraticTo(17.6f, 35.6f, 17.6f, 33.6f)
                        close()
                    }
                    drawPath(hand, color = ivory)
                    listOf(25.5f, 30.3f).forEach { y ->
                        drawLine(bg, Offset(30.8f, y), Offset(35.2f, y), strokeWidth = 1.6f, cap = StrokeCap.Round)
                    }
                }

                AnalogEmojiID.APPLAUS -> {
                    listOf(
                        Triple(Offset(24.0f, 7.8f), Offset(24.0f, 11.4f), ochre),
                        Triple(Offset(17.2f, 9.6f), Offset(19.1f, 12.6f), ivory),
                        Triple(Offset(30.8f, 9.6f), Offset(28.9f, 12.6f), ivory),
                    ).forEach { (p1, p2, col) ->
                        drawLine(col, p1, p2, strokeWidth = 2.3f, cap = StrokeCap.Round)
                    }
                    translate(27.0f, 25.4f) {
                        rotate(20f, pivot = Offset.Zero) {
                            drawRoundRect(Color.fromHex("#B9D1B3"), Offset(-5.6f, -8.6f), Size(11.4f, 17.6f), CornerRadius(5.2f, 5.2f))
                        }
                    }
                    translate(21.2f, 26.4f) {
                        rotate(-20f, pivot = Offset.Zero) {
                            drawRoundRect(bg, Offset(-7.0f, -10.2f), Size(14.2f, 20.6f), CornerRadius(6.4f, 6.4f))
                            drawRoundRect(ivory, Offset(-5.8f, -8.8f), Size(11.8f, 18.0f), CornerRadius(5.5f, 5.5f))
                        }
                    }
                }

                AnalogEmojiID.FUERSORGE -> {
                    drawHeart(24f, 12.6f, 23.2f, 8.4f, terracotta)
                    drawRoundRect(cream, Offset(9.8f, 28.6f), Size(4.0f, 7.6f), CornerRadius(1.6f, 1.6f))
                    drawRoundRect(ivory, Offset(15.2f, 29.0f), Size(20.0f, 6.8f), CornerRadius(3.2f, 3.2f))
                    drawRoundRect(ivory, Offset(16.2f, 27.0f), Size(10.4f, 3.8f), CornerRadius(1.9f, 1.9f))
                }

                AnalogEmojiID.RESONANZ -> {
                    drawHeart(24f, 14.0f, 36.2f, 12.8f, ivory)
                }

                AnalogEmojiID.IMPULS -> {
                    listOf(
                        Offset(24.0f, 6.8f) to Offset(24.0f, 9.8f),
                        Offset(13.4f, 10.4f) to Offset(15.6f, 12.6f),
                        Offset(34.6f, 10.4f) to Offset(32.4f, 12.6f),
                    ).forEach { (p1, p2) ->
                        drawLine(ivory, p1, p2, strokeWidth = 2.25f, cap = StrokeCap.Round)
                    }
                    drawOval(ivory, Offset(15.5f, 12.0f), Size(17.0f, 17.0f))
                    drawRoundRect(ivory, Offset(19.6f, 25.0f), Size(8.8f, 6.2f), CornerRadius(1.6f, 1.6f))
                    val fil = Path().apply {
                        moveTo(24f, 31.2f); lineTo(24f, 23.4f)
                        moveTo(21.6f, 21.0f); lineTo(24f, 23.4f); lineTo(26.4f, 21.0f)
                    }
                    drawPath(fil, bg, style = Stroke(width = 1.95f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawRoundRect(cream, Offset(19.8f, 32.6f), Size(8.4f, 2.6f), CornerRadius(1.3f, 1.3f))
                    drawRoundRect(terracotta, Offset(21.4f, 36.4f), Size(5.2f, 2.4f), CornerRadius(1.1f, 1.1f))
                }

                AnalogEmojiID.FREUDE -> {
                    drawOval(ivory, Offset(10.2f, 10.2f), Size(27.6f, 27.6f))
                    listOf(19.7f, 28.3f).forEach { cx ->
                        drawArc(
                            color = bg,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(cx - 2.2f, 21.6f - 2.2f),
                            size = Size(4.4f, 4.4f),
                            style = Stroke(width = 2.25f, cap = StrokeCap.Round),
                        )
                    }
                    val mouth = Path().apply {
                        moveTo(17.4f, 25.2f)
                        lineTo(30.6f, 25.2f)
                        arcTo(Rect(17.4f, 18.6f, 30.6f, 31.8f), 0f, 180f, false)
                        close()
                    }
                    drawPath(mouth, color = bg)
                    drawOval(terracotta, Offset(20.2f, 28.4f), Size(7.6f, 3.4f))
                }
            }
        }
    }
}

private fun DrawScope.drawHeart(cx: Float, topY: Float, botY: Float, halfW: Float, color: Color) {
    val r = halfW * 0.5f
    val arcCenterY = topY + halfW * 0.42f
    val p = Path().apply {
        moveTo(cx, botY)
        cubicTo(cx - halfW * 0.55f, botY - halfW * 0.35f, cx - halfW, topY + halfW * 1.05f, cx - halfW, arcCenterY)
        arcTo(Rect(cx - halfW, arcCenterY - r, cx, arcCenterY + r), 180f, 180f, false)
        arcTo(Rect(cx, arcCenterY - r, cx + halfW, arcCenterY + r), 180f, 180f, false)
        cubicTo(cx + halfW, topY + halfW * 1.05f, cx + halfW * 0.55f, botY - halfW * 0.35f, cx, botY)
        close()
    }
    drawPath(p, color = color)
}

@Composable
fun AnalogReactionCapsuleBar(
    selected: AnalogEmojiID?,
    isDark: Boolean,
    compact: Boolean = false,
    onSelect: (AnalogEmojiID) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .waveyGlassCapsule(isDark = isDark, tintOpacity = 0.72f)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnalogEmojiID.entries.forEach { item ->
            val isActive = selected == item
            val scaleAnim by animateFloatAsState(
                targetValue = if (isActive) 1.12f else 1.0f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "emojiScale",
            )
            val offsetY by animateDpAsState(
                targetValue = if (isActive) (-3).dp else 0.dp,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                label = "emojiOffset",
            )
            Box(
                modifier = Modifier
                    .scale(scaleAnim)
                    .offset(y = offsetY)
                    .border(
                        width = if (isActive) 2.dp else 0.dp,
                        color = if (isActive) WaveyPalette.ivory else Color.Transparent,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(item) },
            ) {
                AnalogEmojiView(emoji = item, size = if (compact) 29.dp else 34.dp)
            }
        }
    }
}
