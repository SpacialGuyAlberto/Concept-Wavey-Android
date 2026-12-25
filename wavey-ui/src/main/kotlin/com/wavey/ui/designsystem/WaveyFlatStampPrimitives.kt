package com.wavey.ui.designsystem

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


internal fun DrawScope.fillCircle(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color = color, radius = r, center = Offset(cx, cy))
}

internal fun DrawScope.fillRounded(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) {
    drawRoundRect(color = color, topLeft = Offset(x, y), size = Size(w, h), cornerRadius = CornerRadius(r, r))
}

internal fun DrawScope.fillTriangle(p1: Offset, p2: Offset, p3: Offset, color: Color) {
    val p = Path().apply { moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close() }
    drawPath(p, color = color)
}

internal fun DrawScope.strokeLine(from: Offset, to: Offset, color: Color, width: Float) {
    drawLine(color = color, start = from, end = to, strokeWidth = width, cap = StrokeCap.Round)
}

internal fun DrawScope.strokeCheck(p1: Offset, p2: Offset, p3: Offset, color: Color, width: Float) {
    val p = Path().apply { moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y) }
    drawPath(p, color = color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.strokeSteam(x: Float, topY: Float, botY: Float, color: Color) {
    val p = Path().apply {
        moveTo(x, botY)
        cubicTo(x - 1.0f, botY - 0.9f, x + 1.0f, topY + 0.9f, x, topY)
    }
    drawPath(p, color = color, style = Stroke(width = 1.65f, cap = StrokeCap.Round))
}

internal fun DrawScope.strokeChair(x: Float, dir: Float, color: Color) {
    val p = Path().apply {
        moveTo(x, 13.6f); lineTo(x, 24.6f)
        moveTo(x, 20.2f); lineTo(x + dir * 3.9f, 20.2f); lineTo(x + dir * 3.9f, 24.6f)
    }
    drawPath(p, color = color, style = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.drawBubble(rect: Rect, tailLeft: Boolean, color: Color) {
    fillRounded(rect.left, rect.top, rect.width, rect.height, 2.6f, color)
    val tail = Path().apply {
        if (tailLeft) {
            moveTo(rect.left + 2.6f, rect.bottom - 0.6f)
            lineTo(rect.left + 2.6f, rect.bottom + 2.6f)
            lineTo(rect.left + 5.8f, rect.bottom - 0.6f)
        } else {
            moveTo(rect.right - 2.6f, rect.bottom - 0.6f)
            lineTo(rect.right - 2.6f, rect.bottom + 2.5f)
            lineTo(rect.right - 5.6f, rect.bottom - 0.6f)
        }
        close()
    }
    drawPath(tail, color = color)
}

internal fun DrawScope.drawSparkle(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - r)
        quadraticTo(cx, cy, cx + r, cy)
        quadraticTo(cx, cy, cx, cy + r)
        quadraticTo(cx, cy, cx - r, cy)
        quadraticTo(cx, cy, cx, cy - r)
        close()
    }
    drawPath(p, color = color)
}
