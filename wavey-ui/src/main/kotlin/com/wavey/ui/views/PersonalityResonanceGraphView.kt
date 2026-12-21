package com.wavey.ui.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.models.FlatStampKind
import com.wavey.core.models.PersonalityAxis
import com.wavey.core.models.PersonalityVector
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import com.wavey.ui.viewmodels.AppRouterViewModel
import com.wavey.ui.viewmodels.ProfileHubViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ProfilePassView(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.5.dp, WaveyPalette.border(isDark), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                ProfileAvatarView(
                    name = profileVM.profile.name,
                    photoURL = profileVM.profile.photoURL,
                    paletteHexes = profileVM.profile.paletteHexes,
                    size = 64.dp,
                    teardropFrame = true,
                    isDark = isDark,
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(profileVM.profile.memberCode, style = WaveyTypography.mono(9.5f), color = WaveyPalette.ochre)
                    Text("${profileVM.profile.name}, ${profileVM.profile.age}", style = WaveyTypography.serif(28f), color = WaveyPalette.primaryText(isDark))
                    Text(profileVM.profile.role, style = WaveyTypography.body(12f), color = WaveyPalette.secondaryText(isDark))
                }
            }

            Text(profileVM.profile.bio, style = WaveyTypography.body(12.5f), color = WaveyPalette.primaryText(isDark))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) Color.fromHex("#152218") else Color.fromHex("#EBF4E8"))
                    .border(1.5.dp, WaveyPalette.sage.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveyFlatStampView(kind = FlatStampKind.VERIFIED_SHIELD, size = 32.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("DEIN ECHTHEITS-SIEGEL", style = WaveyTypography.mono(9.5f), color = WaveyPalette.sage)
                    Text(
                        text = "${profileVM.profile.verifiedCount} Personen haben deine Identität bestätigt",
                        style = WaveyTypography.body(12f, FontWeight.Bold),
                        color = WaveyPalette.primaryText(isDark),
                    )
                }
                Text(
                    text = "✓ ${profileVM.profile.verifiedCount}",
                    style = WaveyTypography.mono(10f),
                    color = WaveyPalette.ivory,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(WaveyPalette.sage)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        PersonalityResonanceGraphView(
            vector = profileVM.vector,
            baseline = SeedPeopleData.luisVector,
            summary = profileVM.portraitSummary,
            isDark = isDark,
            onStepAxis = { axis ->
                val current = profileVM.vector[axis]
                val next = if (current >= 0.90) 0.36 else minOf(0.96, current + 0.16)
                profileVM.updateAxis(axis, next)
            },
            onReset = { profileVM.resetVector() },
        )
    }
}

@Composable
fun PersonalityResonanceGraphView(
    vector: PersonalityVector,
    baseline: PersonalityVector,
    summary: String,
    isDark: Boolean,
    onStepAxis: (PersonalityAxis) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.5.dp, WaveyPalette.border(isDark), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("KIEZ-RESONANZ · 5 ACHSEN", style = WaveyTypography.mono(9.5f), color = WaveyPalette.accentLabel(isDark))
                Text(summary, style = WaveyTypography.serif(21f), color = WaveyPalette.primaryText(isDark))
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .clickable(onClick = onReset),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Zurücksetzen", tint = WaveyPalette.primaryText(isDark), modifier = Modifier.size(16.dp))
            }
        }

        // 5-Axis Flat Pentagon Radar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(WaveyPalette.subtleSurface(isDark)),
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(size.width, size.height) * 0.38f
            val axes = PersonalityAxis.entries

            fun polygonPath(scaleOf: (PersonalityAxis) -> Double): Path {
                val p = Path()
                axes.forEachIndexed { idx, axis ->
                    val angle = -PI / 2.0 + idx * (2.0 * PI / axes.size)
                    val r = maxR * scaleOf(axis)
                    val x = (cx + cos(angle) * r).toFloat()
                    val y = (cy + sin(angle) * r).toFloat()
                    if (idx == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                return p
            }

            listOf(1.0, 0.68, 0.36).forEach { s ->
                drawPath(polygonPath { s }, WaveyPalette.border(isDark), style = Stroke(width = 2.4f))
            }

            val basePath = polygonPath { baseline[it] }
            drawPath(basePath, WaveyPalette.ochre.copy(alpha = 0.12f))
            drawPath(basePath, WaveyPalette.ochre, style = Stroke(width = 3.0f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))

            val activePath = polygonPath { vector[it] }
            drawPath(activePath, WaveyPalette.petrol.copy(alpha = 0.30f))
            drawPath(activePath, WaveyPalette.petrol, style = Stroke(width = 4.5f))

            axes.forEachIndexed { idx, axis ->
                val angle = -PI / 2.0 + idx * (2.0 * PI / axes.size)
                val r = maxR * vector[axis]
                val pt = Offset((cx + cos(angle) * r).toFloat(), (cy + sin(angle) * r).toFloat())
                drawCircle(Color.fromHex(axis.hexColor), radius = 10f, center = pt)
                drawCircle(WaveyPalette.ivory, radius = 3.8f, center = pt)
            }
        }

        // 5-Channel Tactile LED VU Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PersonalityAxis.entries.forEach { axis ->
                val lit = maxOf(1, (vector[axis] * 4.0).roundToInt())
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable { onStepAxis(axis) }
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = axis.label.uppercase(),
                        style = WaveyTypography.mono(8.5f),
                        color = WaveyPalette.primaryText(isDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (seg in 1..4) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (seg <= lit) Color.fromHex(axis.hexColor)
                                        else WaveyPalette.border(isDark).copy(alpha = 0.4f),
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}
