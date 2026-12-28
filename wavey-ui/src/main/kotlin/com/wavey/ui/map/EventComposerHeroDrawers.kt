package com.wavey.ui.map

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.designsystem.WaveyPhotoCoverView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

private val ComposerQuickTimes = listOf("08:30", "17:30", "18:30", "19:00", "20:00")

@Composable
internal fun EventComposerCoverHero(
    mapVM: MapCalendarViewModel,
    images: List<String>,
    pagerState: PagerState,
    timeDrawerOpen: Boolean,
    isDark: Boolean,
    onToggleTimeDrawer: () -> Unit,
    onTogglePhotoBar: () -> Unit,
    onClose: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    val pillBg = if (isDark) Color(0xFF10181A).copy(alpha = 0.88f) else Color(0xFFFFFEFA).copy(alpha = 0.94f)
    val selectedTheme = mapVM.primaryComposerTheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (timeDrawerOpen) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "timeChevronRotation",
    )

    Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            WaveyPhotoCoverView(imageString = images[page])
        }

        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.36f), 0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.56f)),
            ),
        )

        // Top-left Date + Time pill with colored theme icon badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .padding(14.dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(pillBg)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                .clickable(onClick = onToggleTimeDrawer)
                .padding(horizontal = 11.dp, vertical = 6.dp),
        ) {
            if (selectedTheme != null) {
                WaveyFlatStampView(kind = selectedTheme.stampKind, size = 20.dp)
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(Color(0xFF0E9488)),
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
            Text(
                text = "${mapVM.compactDateLabel(mapVM.composerDayOffset)} · ${mapVM.composerTime}",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = theme.primaryText,
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = theme.secondaryText,
                modifier = Modifier.size(15.dp).graphicsLayer { rotationZ = chevronRotation },
            )
        }

        // Top-right circular Close ✕
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(14.dp)
                .align(Alignment.TopEnd)
                .size(32.dp)
                .clip(CircleShape)
                .background(pillBg)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                .clickable(onClick = onClose),
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = theme.primaryText, modifier = Modifier.size(15.dp))
        }

        // Bottom centered dots
        if (images.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .align(Alignment.BottomCenter)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.36f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                repeat(images.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        Modifier
                            .width(if (active) 16.dp else 6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.45f)),
                    )
                }
            }
        }

        // Bottom-right Fotos · N pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(14.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(pillBg)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                .clickable(onClick = onTogglePhotoBar)
                .padding(horizontal = 11.dp, vertical = 6.dp),
        ) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = theme.accent, modifier = Modifier.size(13.dp))
            Text("Fotos · ${images.size}", style = WaveyTypography.body(11.5f, FontWeight.SemiBold), color = theme.primaryText)
        }
    }
}

@Composable
internal fun ComposerTimeDrawer(
    mapVM: MapCalendarViewModel,
    isDark: Boolean,
    onTimePicked: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.subtleSurface)
            .border(1.dp, theme.modalBorder, RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(0 to "Heute", 1 to "Morgen").forEach { (offset, label) ->
                val active = mapVM.composerDayOffset == offset
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (active) theme.accentSoftBg else Color.Transparent)
                        .clickable { mapVM.composerDayOffset = offset }
                        .padding(vertical = 6.dp),
                ) {
                    Text(label, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = if (active) theme.accent else theme.secondaryText)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            ComposerQuickTimes.forEach { slot ->
                val active = mapVM.composerTime == slot
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (active) theme.accentSolid else Color.Transparent)
                        .clickable {
                            mapVM.composerTime = slot
                            onTimePicked()
                        }
                        .padding(vertical = 7.dp),
                ) {
                    Text(slot, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = if (active) Color.White else theme.secondaryText)
                }
            }
        }
    }
}

@Composable
internal fun ComposerPhotoActionBar(
    isDark: Boolean,
    onToggleLibrary: () -> Unit,
    onPickMedia: () -> Unit,
    onDeleteCurrent: () -> Unit,
) {
    val theme = WaveyPalette.editorial(isDark)
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.subtleSurface)
            .border(1.dp, theme.modalBorder, RoundedCornerShape(16.dp))
            .padding(7.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        PhotoActionPill("Auswahl", Icons.Filled.Collections, theme.primaryText, theme.cardSurface, Modifier.weight(1f), onToggleLibrary)
        PhotoActionPill("Mediathek", Icons.Filled.PhotoLibrary, theme.accent, theme.cardSurface, Modifier.weight(1f), onPickMedia)
        PhotoActionPill("Löschen", Icons.Filled.DeleteOutline, theme.danger, theme.cardSurface, Modifier.weight(1f), onDeleteCurrent)
    }
}

@Composable
private fun PhotoActionPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(11.dp)).background(bg).clickable(onClick = onClick).padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(label, style = WaveyTypography.body(11.5f, FontWeight.Bold), color = tint)
    }
}
