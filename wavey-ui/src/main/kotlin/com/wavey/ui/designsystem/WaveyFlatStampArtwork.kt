package com.wavey.ui.designsystem

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.fromHex

internal object WaveyFlatStampArtwork {
    fun draw(kind: FlatStampKind, scope: DrawScope) {
        val s = minOf(scope.size.width, scope.size.height) / 36f
        scope.scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            drawOval(
                color = Color.fromHex(kind.diskHex),
                topLeft = Offset(1.5f, 1.5f),
                size = Size(33f, 33f),
            )

            val ivory = WaveyPalette.ivory
            val cream = Color.fromHex("#EDE6DA")
            val ochre = WaveyPalette.ochre
            val terracotta = WaveyPalette.terracotta
            val petrol = WaveyPalette.petrol
            val sage = WaveyPalette.sage
            val cobalt = WaveyPalette.cobalt
            val darkNavy = Color.fromHex("#153052")
            val darkPlum = Color.fromHex("#36283B")

            when (kind) {
                FlatStampKind.SPONTAN -> {
                    drawArc(
                        color = cream,
                        startAngle = 205f,
                        sweepAngle = 37f,
                        useCenter = false,
                        topLeft = Offset(18f - 10.6f, 19.2f - 10.6f),
                        size = Size(21.2f, 21.2f),
                        style = Stroke(width = 1.65f, cap = StrokeCap.Round),
                    )
                    fillRounded(16.1f, 7.6f, 3.8f, 1.8f, 0.9f, ivory)
                    translate(23.8f, 10.4f) {
                        rotate(40f, pivot = Offset.Zero) {
                            fillRounded(-1.25f, -0.75f, 2.5f, 1.5f, 0.75f, cream)
                        }
                    }
                    fillCircle(18f, 19.2f, 8.1f, ivory)
                    drawArc(
                        color = ochre,
                        startAngle = -90f,
                        sweepAngle = 122f,
                        useCenter = true,
                        topLeft = Offset(18f - 6.1f, 19.2f - 6.1f),
                        size = Size(12.2f, 12.2f),
                    )
                    strokeLine(Offset(18f, 19.2f), Offset(21.6f, 15.6f), Color.fromHex("#562617"), 1.8f)
                    fillCircle(18f, 19.2f, 1.35f, Color.fromHex("#562617"))
                }

                FlatStampKind.TALKS -> {
                    drawBubble(Rect(14.5f, 13.6f, 27.3f, 22.4f), tailLeft = false, color = ochre)
                    drawBubble(Rect(7.6f, 8.6f, 22.6f, 19.8f), tailLeft = true, color = petrol)
                    drawBubble(Rect(8.6f, 9.6f, 21.6f, 18.8f), tailLeft = true, color = ivory)
                    fillCircle(12.4f, 14.2f, 1.05f, Color.fromHex("#163A42"))
                    fillCircle(15.1f, 14.2f, 1.05f, terracotta)
                    fillCircle(17.8f, 14.2f, 1.05f, Color.fromHex("#163A42"))
                }

                FlatStampKind.CAFE -> {
                    strokeSteam(14.8f, 8.8f, 11.4f, cream)
                    strokeSteam(18.8f, 8.8f, 11.4f, cream)
                    drawArc(
                        color = ivory,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(22.8f - 2.1f, 17.3f - 2.1f),
                        size = Size(4.2f, 4.2f),
                        style = Stroke(width = 2.0f, cap = StrokeCap.Round),
                    )
                    val cup = Path().apply {
                        moveTo(11.2f, 13.6f)
                        lineTo(22.4f, 13.6f)
                        lineTo(22.4f, 17.0f)
                        arcTo(Rect(11.2f, 11.4f, 22.4f, 22.6f), 0f, 180f, false)
                        close()
                    }
                    drawPath(cup, color = ivory)
                    fillRounded(9.6f, 23.9f, 14.4f, 2.1f, 1.05f, cream)
                }

                FlatStampKind.BAR -> {
                    drawArc(
                        color = ivory,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(22.8f - 2.2f, 18.0f - 2.2f),
                        size = Size(4.4f, 4.4f),
                        style = Stroke(width = 2.15f, cap = StrokeCap.Round),
                    )
                    fillRounded(10.6f, 13.4f, 11.2f, 13.2f, 2.2f, ivory)
                    fillRounded(12.2f, 15.6f, 8.0f, 9.4f, 1.1f, terracotta)
                    fillCircle(14.9f, 22.4f, 0.75f, ivory)
                    fillCircle(17.6f, 19.8f, 0.65f, ivory)
                    fillCircle(12.2f, 13.0f, 2.2f, ivory)
                    fillCircle(16.1f, 12.2f, 2.9f, ivory)
                    fillCircle(19.8f, 13.0f, 2.2f, ivory)
                }

                FlatStampKind.PHOTOGRAPHY -> {
                    fillRounded(10.2f, 10.3f, 2.8f, 1.2f, 0.6f, terracotta)
                    fillRounded(13.8f, 10.1f, 7.6f, 2.4f, 0.9f, ivory)
                    fillRounded(8.6f, 12.2f, 18.8f, 12.6f, 2.2f, ivory)
                    fillRounded(9.9f, 13.8f, 1.7f, 9.4f, 0.6f, cream)
                    fillRounded(23.2f, 13.8f, 2.7f, 1.8f, 0.55f, ochre)
                    fillCircle(17.6f, 18.5f, 4.2f, darkNavy)
                    fillCircle(17.6f, 18.5f, 2.5f, cobalt)
                    fillCircle(17.6f, 18.5f, 1.15f, ivory)
                }

                FlatStampKind.DESIGN -> {
                    fillRounded(9.6f, 9.4f, 13.2f, 17.2f, 2.0f, ivory)
                    listOf(12.6f, 18.0f, 23.4f).forEach { cy -> fillCircle(11.5f, cy, 0.85f, ochre) }
                    fillCircle(16.2f, 14.6f, 2.1f, petrol)
                    fillRounded(13.9f, 18.4f, 4.6f, 1.4f, 0.7f, Color.fromHex("#D5CBBF"))
                    translate(21.8f, 18.5f) {
                        rotate(32f, pivot = Offset.Zero) {
                            fillRounded(-2.4f, -8.2f, 4.8f, 17.0f, 1.2f, ochre)
                            fillRounded(-1.65f, -7.5f, 3.3f, 2.3f, 0.75f, terracotta)
                            fillRounded(-1.65f, -4.5f, 3.3f, 8.5f, 0.2f, petrol)
                            val tip = Path().apply {
                                moveTo(-1.65f, 4.5f)
                                lineTo(1.65f, 4.5f)
                                lineTo(0f, 8.1f)
                                close()
                            }
                            drawPath(tip, color = ivory)
                        }
                    }
                }

                FlatStampKind.READING -> {
                    val leftPage = Path().apply {
                        moveTo(8.5f, 11.4f)
                        quadraticTo(13.2f, 10.8f, 17.3f, 12.8f)
                        lineTo(17.3f, 24.6f)
                        quadraticTo(13.2f, 22.8f, 8.5f, 23.4f)
                        close()
                    }
                    drawPath(leftPage, color = ivory)
                    val rightPage = Path().apply {
                        moveTo(27.5f, 11.4f)
                        quadraticTo(22.8f, 10.8f, 18.7f, 12.8f)
                        lineTo(18.7f, 24.6f)
                        quadraticTo(22.8f, 22.8f, 27.5f, 23.4f)
                        close()
                    }
                    drawPath(rightPage, color = ivory)
                    val ribbon = Path().apply {
                        moveTo(21.6f, 11.3f)
                        lineTo(24.2f, 11.3f)
                        lineTo(24.2f, 18.5f)
                        lineTo(22.9f, 17.4f)
                        lineTo(21.6f, 18.5f)
                        close()
                    }
                    drawPath(ribbon, color = terracotta)
                }

                FlatStampKind.MUSIC -> {
                    fillCircle(16.8f, 18.6f, 7.6f, darkPlum)
                    drawArc(
                        color = WaveyPalette.plum,
                        startAngle = 200f,
                        sweepAngle = 55f,
                        useCenter = false,
                        topLeft = Offset(16.8f - 5.3f, 18.6f - 5.3f),
                        size = Size(10.6f, 10.6f),
                        style = Stroke(width = 1.1f, cap = StrokeCap.Round),
                    )
                    fillCircle(16.8f, 18.6f, 3.0f, ochre)
                    fillCircle(16.8f, 18.6f, 1.0f, WaveyPalette.plum)
                    fillCircle(25.4f, 11.6f, 1.7f, ivory)
                    strokeLine(Offset(25.4f, 13.0f), Offset(25.4f, 18.0f), ivory, 1.8f)
                    strokeLine(Offset(25.4f, 18.0f), Offset(22.8f, 20.6f), ivory, 1.8f)
                    fillCircle(9.8f, 13.2f, 1.6f, ivory)
                    strokeLine(Offset(11.1f, 13.2f), Offset(11.1f, 8.8f), ivory, 1.6f)
                }

                FlatStampKind.BOWLING -> {
                    fillRounded(10.2f, 9.8f, 3.6f, 14.8f, 1.8f, Color.fromHex("#ADC6E3"))
                    fillRounded(14.6f, 8.6f, 4.4f, 16.6f, 2.2f, ivory)
                    fillRounded(15.3f, 13.4f, 3.0f, 1.4f, 0.4f, terracotta)
                    fillCircle(22.8f, 21.6f, 5.4f, cobalt)
                    fillCircle(22.8f, 21.6f, 4.6f, terracotta)
                    fillCircle(21.6f, 19.8f, 0.78f, darkNavy)
                    fillCircle(23.5f, 19.5f, 0.78f, darkNavy)
                    fillCircle(22.8f, 21.3f, 0.82f, darkNavy)
                }

                FlatStampKind.HIKING, FlatStampKind.OUTDOORS -> {
                    fillCircle(24.5f, 11.5f, 2.5f, ochre)
                    fillTriangle(Offset(16.8f, 25.0f), Offset(23.0f, 14.8f), Offset(28.6f, 25.0f), Color.fromHex("#B9D1B3"))
                    fillTriangle(Offset(7.4f, 25.0f), Offset(14.8f, 10.2f), Offset(22.2f, 25.0f), cream)
                    fillTriangle(Offset(12.2f, 15.4f), Offset(14.8f, 10.2f), Offset(17.4f, 15.4f), ivory)
                }

                FlatStampKind.TISCH -> {
                    drawSparkle(18f, 10.1f, 2.3f, ivory)
                    strokeChair(8.8f, 1f, ochre)
                    strokeChair(27.2f, -1f, ochre)
                    fillRounded(11.4f, 15.6f, 13.2f, 2.2f, 1.1f, ivory)
                    fillRounded(17.1f, 17.8f, 1.8f, 6.0f, 0.4f, ivory)
                    fillRounded(14.6f, 23.2f, 6.8f, 1.8f, 0.9f, ivory)
                    fillRounded(13.6f, 12.6f, 2.5f, 2.2f, 0.6f, terracotta)
                    fillRounded(19.9f, 12.6f, 2.5f, 2.2f, 0.6f, cream)
                }

                else -> drawSecondaryStamp(kind, ivory, cream, ochre, terracotta, sage, petrol, cobalt, darkNavy, darkPlum)
            }
        }
    }
}
