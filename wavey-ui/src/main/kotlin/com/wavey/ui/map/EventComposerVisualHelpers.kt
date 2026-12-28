package com.wavey.ui.map

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.RouteWaypoint
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

internal data class HamburgRoutePreset(
    val id: String,
    val name: String,
    val area: String,
    val startName: String,
    val isLoop: Boolean,
    val waypoints: List<RouteWaypoint>,
)

internal object HamburgRoutePresets {
    val all = listOf(
        HamburgRoutePreset(
            id = "alster-loop",
            name = "Alster-Ufer Runde",
            area = "Außenalster",
            startName = "Kennedybrücke · Alsterwiese",
            isLoop = true,
            waypoints = listOf(
                RouteWaypoint("pre-alster-1", "Start · Kennedybrücke", "19:00", GeoCoordinate(53.5597, 9.9972)),
                RouteWaypoint("pre-alster-2", "Etappe 2 · Schwanenwik", "19:15", GeoCoordinate(53.5656, 10.0135), "Blick aufs Wasser"),
                RouteWaypoint("pre-alster-3", "Etappe 3 · Krugkoppelbrücke", "19:35", GeoCoordinate(53.5791, 9.9994), "Kurze Pause", isSpecialSubEvent = true),
                RouteWaypoint("pre-alster-4", "Ziel · Alsterpark", "19:55", GeoCoordinate(53.5642, 9.9998)),
            ),
        ),
        HamburgRoutePreset(
            id = "planten-fitness",
            name = "Planten un Blomen Zirkel",
            area = "Hamburg-Mitte",
            startName = "Eingang Dammtor",
            isLoop = false,
            waypoints = listOf(
                RouteWaypoint("pre-pub-1", "Start · Dammtor", "19:00", GeoCoordinate(53.5608, 9.9896), "Warm-up"),
                RouteWaypoint("pre-pub-2", "Etappe 2 · Parksee", "19:20", GeoCoordinate(53.5592, 9.9830), "Core & Mobility", isSpecialSubEvent = true),
                RouteWaypoint("pre-pub-3", "Ziel · Café Neustadt", "19:45", GeoCoordinate(53.5512, 9.9834), "Cooldown & Kaffee"),
            ),
        ),
        HamburgRoutePreset(
            id = "elbufer-wandern",
            name = "Elbufer Panorama-Pfad",
            area = "St. Pauli → Altona",
            startName = "Landungsbrücken",
            isLoop = false,
            waypoints = listOf(
                RouteWaypoint("pre-elb-1", "Start · Landungsbrücken", "19:00", GeoCoordinate(53.5459, 9.9712)),
                RouteWaypoint("pre-elb-2", "Etappe 2 · Fischmarkt", "19:20", GeoCoordinate(53.5453, 9.9524), "Elbblick"),
                RouteWaypoint("pre-elb-3", "Ziel · Dockland", "19:45", GeoCoordinate(53.5435, 9.9355), "Aussichtspunkt", isSpecialSubEvent = true),
            ),
        ),
    )
}

@Composable
internal fun ComposerSectionHeaderRow(
    title: String,
    trailingText: String? = null,
    trailingColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val theme = WaveyPalette.editorial(isDark)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = WaveyTypography.body(10.5f, FontWeight.SemiBold).copy(letterSpacing = 1.4.sp),
            color = theme.secondaryText,
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = WaveyTypography.body(11f, FontWeight.ExtraBold),
                color = trailingColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun WaveyPillSwitch(
    checked: Boolean,
    isDark: Boolean,
) {
    Box(
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(
                when {
                    checked -> Color(0xFF17A589)
                    isDark -> Color(0xFF253538)
                    else -> Color(0xFFD0CEC4)
                },
            )
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

/** Clean vector mini-route strip embedded inside the `TREFFPUNKT & ROUTE` card. */
@Composable
internal fun MiniRouteStripCanvas(
    coordinates: List<GeoCoordinate>,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "miniRouteFlow")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 36f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "miniRouteDashPhase",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        val w = size.width
        val h = size.height
        drawRect(color = if (isDark) Color(0xFF0E1618) else Color(0xFFE7E5DC))

        val parkPath = Path().apply {
            moveTo(w * 0.06f, h * 0.12f)
            quadraticTo(w * 0.33f, h * 0.05f, w * 0.41f, h * 0.5f)
            quadraticTo(w * 0.34f, h * 0.9f, w * 0.11f, h * 0.85f)
            close()
        }
        drawPath(parkPath, color = if (isDark) Color(0xFF162822) else Color(0xFFD3E3CB))

        val waterPath = Path().apply {
            moveTo(w * 0.55f, 0f)
            lineTo(w * 0.79f, 0f)
            lineTo(w * 0.71f, h)
            lineTo(w * 0.51f, h)
            close()
        }
        drawPath(waterPath, color = if (isDark) Color(0xFF10262E) else Color(0xFFC8E2DF))

        val streetPath = Path().apply {
            moveTo(0f, h * 0.56f)
            quadraticTo(w * 0.45f, h * 0.38f, w, h * 0.62f)
        }
        drawPath(streetPath, color = if (isDark) Color(0xFF1F2F32) else Color(0xFFF7F5EE), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))

        if (coordinates.size >= 2) {
            val minLat = coordinates.minOf { it.latitude }
            val maxLat = coordinates.maxOf { it.latitude }
            val minLon = coordinates.minOf { it.longitude }
            val maxLon = coordinates.maxOf { it.longitude }
            val latSpan = maxOf(0.004, maxLat - minLat)
            val lonSpan = maxOf(0.006, maxLon - minLon)

            val pts = coordinates.map { c ->
                val nx = ((c.longitude - minLon) / lonSpan).toFloat().coerceIn(0f, 1f)
                val ny = (1f - ((c.latitude - minLat) / latSpan).toFloat()).coerceIn(0f, 1f)
                Offset(w * (0.14f + nx * 0.72f), h * (0.18f + ny * 0.64f))
            }

            val routePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    val prev = pts[i - 1]
                    val curr = pts[i]
                    val midX = (prev.x + curr.x) / 2f
                    val midY = (prev.y + curr.y) / 2f
                    if (i == 1) lineTo(midX, midY) else quadraticTo(prev.x, prev.y, midX, midY)
                }
                lineTo(pts.last().x, pts.last().y)
            }

            drawPath(routePath, color = accentColor.copy(alpha = 0.24f), style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(routePath, color = accentColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(
                routePath,
                color = Color(0xFFFFFEFA).copy(alpha = 0.88f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 22f), phase = dashPhase)),
            )

            val ringBg = if (isDark) Color(0xFF101718) else Color(0xFFFFFEFA)
            drawCircle(accentColor, radius = 4.8.dp.toPx(), center = pts.first())
            drawCircle(ringBg, radius = 4.8.dp.toPx(), center = pts.first(), style = Stroke(width = 1.6.dp.toPx()))

            drawCircle(Color(0xFFD99B43), radius = 4.8.dp.toPx(), center = pts.last())
            drawCircle(ringBg, radius = 4.8.dp.toPx(), center = pts.last(), style = Stroke(width = 1.6.dp.toPx()))
        }
    }
}

/** `Öffentlich im Kiez` card with custom `WaveyPillSwitch`. */
@Composable
internal fun ComposerVisibilityCard(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
) {
    val theme = WaveyPalette.editorial(isDark)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(theme.cardSurface)
            .border(1.dp, theme.modalBorder, RoundedCornerShape(20.dp))
            .clickable { mapVM.composerIsPublic = !mapVM.composerIsPublic }
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.weight(1f)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.accentSoftBg),
            ) { Icon(Icons.Filled.Public, contentDescription = null, tint = theme.accent, modifier = Modifier.size(18.dp)) }
            Column {
                Text("Öffentlich im Kiez", style = WaveyTypography.body(13f, FontWeight.Bold), color = theme.primaryText)
                Text(
                    text = if (mapVM.composerSupportsOutdoorRoute) "Live-Route auf der Karte & im Kalender sichtbar" else "Auf der Karte & im Kalender sichtbar",
                    style = WaveyTypography.body(11f),
                    color = theme.secondaryText,
                )
            }
        }
        WaveyPillSwitch(checked = mapVM.composerIsPublic, isDark = isDark)
    }
}
