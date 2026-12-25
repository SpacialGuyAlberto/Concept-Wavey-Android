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
import androidx.compose.ui.graphics.drawscope.translate
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.fromHex


internal fun DrawScope.drawSecondaryStamp(
    kind: FlatStampKind,
    ivory: Color,
    cream: Color,
    ochre: Color,
    terracotta: Color,
    sage: Color,
    petrol: Color,
    cobalt: Color,
    darkNavy: Color,
    darkPlum: Color,
) {
    when (kind) {
                FlatStampKind.LOCKRUF -> {
                    translate(18.4f, 13.4f) {
                        rotate(-8f, pivot = Offset.Zero) {
                            fillRounded(-8.4f, -4.2f, 16.8f, 8.4f, 1.8f, terracotta)
                        }
                    }
                    fillRounded(7.4f, 13.0f, 21.2f, 13.0f, 2.4f, ochre)
                    fillRounded(8.4f, 14.0f, 19.2f, 11.0f, 1.8f, ivory)
                    fillCircle(8.4f, 19.5f, 1.85f, ochre)
                    fillCircle(27.6f, 19.5f, 1.85f, ochre)
                    listOf(16.2f, 19.5f, 22.8f).forEach { cy -> fillCircle(21.8f, cy, 0.75f, ochre) }
                    fillCircle(13.5f, 19.5f, 1.85f, terracotta)
                    fillCircle(17.7f, 19.5f, 1.85f, petrol)
                }

                FlatStampKind.VERIFIED_SHIELD -> {
                    val shield = Path().apply {
                        moveTo(18f, 7.6f)
                        lineTo(26.4f, 11.0f)
                        lineTo(26.4f, 17.4f)
                        quadraticTo(25.4f, 24.8f, 18f, 28.4f)
                        quadraticTo(10.6f, 24.8f, 9.6f, 17.4f)
                        lineTo(9.6f, 11.0f)
                        close()
                    }
                    drawPath(shield, color = ivory)
                    strokeCheck(Offset(14.3f, 18.1f), Offset(16.9f, 20.7f), Offset(22.1f, 15.3f), sage, 2.4f)
                    fillCircle(26.2f, 9.8f, 2.6f, ochre)
                }

                FlatStampKind.VIDEO_CHECK -> {
                    fillRounded(7.8f, 11.4f, 13.4f, 13.2f, 2.8f, ivory)
                    val cone = Path().apply {
                        moveTo(21.8f, 15.4f)
                        lineTo(27.2f, 12.4f)
                        lineTo(27.2f, 23.6f)
                        lineTo(21.8f, 20.6f)
                        close()
                    }
                    drawPath(cone, color = ochre)
                    strokeCheck(Offset(11.6f, 18.1f), Offset(13.7f, 20.2f), Offset(17.6f, 16.0f), petrol, 2.2f)
                }

                FlatStampKind.STAMMGAST -> {
                    fillRounded(13.1f, 19.4f, 4.2f, 7.4f, 0.6f, terracotta)
                    fillRounded(18.7f, 19.4f, 4.2f, 7.4f, 0.6f, cream)
                    fillCircle(18f, 15.2f, 7.7f, WaveyPalette.plum)
                    fillCircle(18f, 15.2f, 6.5f, ochre)
                    drawSparkle(18f, 15.2f, 4.2f, ivory)
                }

                FlatStampKind.KASSENBON -> {
                    fillRounded(11.0f, 8.8f, 14.0f, 17.2f, 1.8f, ivory)
                    fillRounded(13.4f, 11.2f, 9.2f, 1.8f, 0.9f, ochre)
                    fillRounded(13.4f, 14.5f, 6.2f, 1.35f, 0.65f, Color.fromHex("#D5CBBF"))
                    fillCircle(18.0f, 20.2f, 3.2f, sage)
                    strokeCheck(Offset(16.5f, 20.2f), Offset(17.55f, 21.25f), Offset(19.65f, 19.15f), ivory, 1.6f)
                }

                FlatStampKind.KAPSEL -> {
                    translate(18f, 18f) {
                        rotate(-35f, pivot = Offset.Zero) {
                            fillRounded(-7.5f, -4.2f, 7.5f, 8.4f, 4.0f, ochre)
                            fillRounded(0.0f, -4.2f, 7.5f, 8.4f, 4.0f, ivory)
                            fillRounded(-1.2f, -4.2f, 2.4f, 8.4f, 0.2f, sage)
                        }
                    }
                    drawSparkle(12.0f, 10.9f, 2.4f, ivory)
                }

                FlatStampKind.ANKER -> {
                    fillCircle(18f, 10.6f, 2.6f, ochre)
                    fillCircle(18f, 10.6f, 1.15f, cobalt)
                    fillRounded(13.4f, 14.2f, 9.2f, 2.0f, 1.0f, ivory)
                    fillRounded(16.95f, 13.0f, 2.1f, 12.4f, 1.0f, ivory)
                    drawArc(
                        color = ivory,
                        startAngle = 10f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(18f - 6.6f, 19.0f - 6.6f),
                        size = Size(13.2f, 13.2f),
                        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
                    )
                }

                FlatStampKind.RESTAURANT -> {
                    fillCircle(18f, 18.6f, 5.8f, ivory)
                    fillCircle(18f, 18.6f, 3.4f, cream)
                    strokeLine(Offset(9.25f, 11.2f), Offset(9.25f, 25.0f), ivory, 1.8f)
                    strokeLine(Offset(26.2f, 11.2f), Offset(26.2f, 25.0f), ivory, 2.0f)
                }

                FlatStampKind.WINE -> {
                    val bowl = Path().apply {
                        moveTo(12.4f, 9.8f)
                        lineTo(23.6f, 9.8f)
                        lineTo(23.0f, 14.2f)
                        arcTo(Rect(13.0f, 9.2f, 23.0f, 19.2f), 0f, 180f, false)
                        close()
                    }
                    drawPath(bowl, color = ivory)
                    fillRounded(17.1f, 18.8f, 1.8f, 6.0f, 0.4f, ivory)
                    fillRounded(13.8f, 24.4f, 8.4f, 1.8f, 0.9f, ivory)
                    fillRounded(14.2f, 13.6f, 7.6f, 2.6f, 1.2f, Color.fromHex("#562617"))
                }

                FlatStampKind.BOARDGAMES -> {
                    fillRounded(8.6f, 13.6f, 11.2f, 11.2f, 2.3f, ivory)
                    listOf(
                        Offset(11.4f, 16.4f), Offset(17.0f, 16.4f),
                        Offset(11.4f, 22.0f), Offset(17.0f, 22.0f),
                    ).forEach { pt -> fillCircle(pt.x, pt.y, 1.0f, darkPlum) }
                    fillCircle(14.2f, 19.2f, 1.05f, terracotta)
                    fillCircle(24.0f, 11.6f, 2.2f, ochre)
                    fillTriangle(Offset(21.1f, 23.2f), Offset(24.0f, 14.2f), Offset(26.9f, 23.2f), ochre)
                    fillRounded(20.9f, 22.9f, 6.2f, 1.9f, 0.95f, ochre)
                }

                FlatStampKind.RUNNING -> {
                    strokeLine(Offset(5.6f, 16.2f), Offset(8.0f, 16.2f), cream, 1.55f)
                    fillRounded(9.0f, 14.2f, 18.6f, 7.0f, 2.8f, ivory)
                    fillRounded(13.6f, 16.2f, 4.8f, 5.0f, 0.8f, terracotta)
                    fillRounded(8.8f, 21.8f, 19.2f, 2.0f, 1.0f, ochre)
                }

                FlatStampKind.BUSINESS -> {
                    fillRounded(9.6f, 9.6f, 16.8f, 1.9f, 0.8f, cream)
                    fillRounded(9.2f, 12.2f, 17.6f, 3.6f, 1.4f, terracotta)
                    fillRounded(10.0f, 17.2f, 16.0f, 8.6f, 1.0f, ivory)
                    fillRounded(11.6f, 19.0f, 6.2f, 4.3f, 0.7f, ochre)
                    fillRounded(19.6f, 19.0f, 4.6f, 6.8f, 0.6f, Color.fromHex("#163A42"))
                }

                FlatStampKind.GAMING -> {
                    fillRounded(7.6f, 12.6f, 20.8f, 10.6f, 4.6f, ivory)
                    fillRounded(11.7f, 15.2f, 1.8f, 5.0f, 0.55f, darkNavy)
                    fillRounded(10.1f, 16.8f, 5.0f, 1.8f, 0.55f, darkNavy)
                    fillCircle(21.7f, 18.6f, 1.6f, ochre)
                    fillCircle(24.6f, 16.4f, 1.6f, terracotta)
                }

                FlatStampKind.SOCCER -> {
                    fillCircle(18f, 18f, 9.2f, ivory)
                    fillCircle(18f, 18f, 3.2f, Color.fromHex("#1F4018"))
                }

                FlatStampKind.KARAOKE -> {
                    translate(16.5f, 18.5f) {
                        rotate(28f, pivot = Offset.Zero) {
                            fillCircle(0f, -5.2f, 3.9f, ivory)
                            fillRounded(-4.0f, -5.9f, 8.0f, 1.4f, 0.7f, ochre)
                            fillRounded(-1.8f, -0.4f, 3.6f, 7.8f, 1.2f, terracotta)
                        }
                    }
                }
        else -> Unit
    }
}
