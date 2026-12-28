package com.wavey.ui.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.discovery.Person
import com.wavey.core.map.MapPlace
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlinx.coroutines.launch

@Composable
fun EventComposerModalView(
    mapVM: MapCalendarViewModel,
    people: List<Person>,
    isDark: Boolean,
    onPreviewPlaceOnMap: (MapPlace) -> Unit,
    onStartPickingLocationOnMap: () -> Unit,
    onStartPickingRouteOnMap: () -> Unit = {},
    onSubmit: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = WaveyPalette.editorial(isDark)
    val scope = rememberCoroutineScope()
    val images = mapVM.composerImages.ifEmpty { mapVM.activeComposerTheme.defaultImages }
    val pagerState = rememberPagerState(pageCount = { images.size })

    var timeDrawerOpen by remember { mutableStateOf(false) }
    var photoBarOpen by remember { mutableStateOf(false) }
    var themeRailOpen by remember { mutableStateOf(false) }
    var allThemesOpen by remember { mutableStateOf(false) }
    var allFriendsOpen by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            mapVM.addPickedPhotoUri(it.toString())
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(34.dp))
            .clip(RoundedCornerShape(34.dp))
            .background(theme.modalBackground)
            .border(1.dp, theme.modalBorder, RoundedCornerShape(34.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 670.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 86.dp),
        ) {
            EventComposerCoverHero(
                mapVM = mapVM,
                images = images,
                pagerState = pagerState,
                timeDrawerOpen = timeDrawerOpen,
                isDark = isDark,
                onToggleTimeDrawer = { timeDrawerOpen = !timeDrawerOpen },
                onTogglePhotoBar = { photoBarOpen = !photoBarOpen },
                onClose = onClose,
            )

            AnimatedVisibility(visible = timeDrawerOpen, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                ComposerTimeDrawer(mapVM = mapVM, isDark = isDark, onTimePicked = { timeDrawerOpen = false })
            }

            AnimatedVisibility(visible = photoBarOpen, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                ComposerPhotoActionBar(
                    isDark = isDark,
                    onToggleLibrary = { mapVM.composerPhotoPickerOpen = !mapVM.composerPhotoPickerOpen },
                    onPickMedia = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onDeleteCurrent = { mapVM.removeComposerImage(pagerState.currentPage) },
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (mapVM.composerPhotoPickerOpen) {
                    CuratedPhotoPickerDrawer(mapVM = mapVM, isDark = isDark)
                }

                ComposerThemesSection(
                    mapVM = mapVM,
                    isDark = isDark,
                    railOpen = themeRailOpen,
                    onToggleRail = { themeRailOpen = !themeRailOpen },
                    onOpenAllThemes = { allThemesOpen = true },
                )

                ComposerDescriptionSection(mapVM = mapVM, isDark = isDark)

                if (!mapVM.composerSupportsOutdoorRoute) {
                    ComposerOptionalScheduleSection(mapVM = mapVM, isDark = isDark)
                }

                ComposerLocationSection(
                    mapVM = mapVM,
                    isDark = isDark,
                    onStartPickingLocationOnMap = onStartPickingLocationOnMap,
                    onStartPickingRouteOnMap = onStartPickingRouteOnMap,
                    onPreviewPlaceOnMap = onPreviewPlaceOnMap,
                )

                ComposerFriendsSection(
                    mapVM = mapVM,
                    people = people,
                    isDark = isDark,
                    onOpenAllFriends = { allFriendsOpen = true },
                )

                ComposerVisibilityCard(mapVM = mapVM, isDark = isDark)
            }
        }

        // Sticky Gradient Bottom CTA
        val primaryTheme = mapVM.primaryComposerTheme
        val isDynamic = mapVM.composerSupportsOutdoorRoute
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(theme.modalBackground.copy(alpha = 0f), theme.modalBackground.copy(alpha = 0.96f), theme.modalBackground),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            if (primaryTheme != null) {
                val ctaColor = if (isDynamic) Color.fromHex(primaryTheme.colorHex) else theme.accentSolid
                val kmSuffix = if (isDynamic && mapVM.composerRouteWaypoints.size >= 2) {
                    " · ${mapVM.routeDistanceSummary(mapVM.composerRouteWaypoints)}"
                } else ""
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(ctaColor)
                        .clickable(onClick = onSubmit)
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "„${primaryTheme.label}“$kmSuffix veröffentlichen",
                        style = WaveyTypography.body(13.5f, FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(theme.subtleSurface)
                        .border(1.dp, theme.modalBorder, CircleShape)
                        .clickable { themeRailOpen = true }
                        .padding(vertical = 14.dp),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = theme.secondaryText, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Thema wählen...", style = WaveyTypography.body(13.5f, FontWeight.Bold), color = theme.secondaryText)
                }
            }
        }
    }

    if (allThemesOpen) {
        AllThemesPickerDialog(mapVM = mapVM, isDark = isDark, onDismiss = { allThemesOpen = false })
    }
    if (allFriendsOpen) {
        AllFriendsPickerDialog(mapVM = mapVM, people = people, isDark = isDark, onDismiss = { allFriendsOpen = false })
    }
}
