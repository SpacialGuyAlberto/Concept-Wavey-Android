package com.wavey.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.map.EventComposerModalView
import com.wavey.ui.map.EventDetailSheetView
import com.wavey.ui.map.MapCalendarViewModel
import com.wavey.ui.map.focusOnPlace
import com.wavey.ui.map.routeDistanceSummary
import com.wavey.ui.map.selectComposerPlace
import com.wavey.ui.map.setEventReaction
import com.wavey.ui.map.startRoutePlanning
import com.wavey.ui.map.startRoutePlanningForComposer
import com.wavey.ui.map.submitComposerEvent
import com.wavey.ui.map.toggleSaved
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun BoxScope.RootOverlays(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    scope: CoroutineScope,
) {
    val isDark = router.isDark

    mapVM.detailEvent?.let { ev ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.52f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { mapVM.detailEvent = null },
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            EventDetailSheetView(
                event = ev,
                place = mapVM.placeById(ev.placeId),
                dayHeader = mapVM.formattedDayHeader(ev.dayOffset),
                isSaved = ev.id in mapVM.savedEventIds,
                selectedReaction = mapVM.eventReactions[ev.id],
                isDark = isDark,
                routeDistanceLabel = if (ev.routeWaypoints.size >= 2) {
                    mapVM.routeDistanceSummary(ev.routeWaypoints, ev.routeDistanceMeters)
                } else null,
                onToggleSave = {
                    val saved = mapVM.toggleSaved(ev)
                    router.showToast(if (saved) "${ev.title} gemerkt" else "${ev.title} entfernt")
                    mapVM.detailEvent = null
                },
                onSelectReaction = { emoji ->
                    mapVM.setEventReaction(ev.id, emoji)
                    router.showToast("Reaktion „${emoji.label}“ für ${ev.title}")
                },
                onShowOnMap = {
                    mapVM.focusOnPlace(mapVM.placeById(ev.placeId), event = ev)
                    router.activeRoute = AppRoute.MAP
                },
                onEditRoute = if (ev.supportsOutdoorRoute) {
                    {
                        mapVM.startRoutePlanning(ev)
                        router.activeRoute = AppRoute.MAP
                        router.showToast("Tippe Punkte auf der Karte für deine Route")
                    }
                } else null,
                onClose = { mapVM.detailEvent = null },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }

    if (mapVM.composerOpen && !mapVM.isPickingLocationOnMap && !mapVM.isPickingRouteOnMap) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { mapVM.composerOpen = false },
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            EventComposerModalView(
                mapVM = mapVM,
                people = discoveryVM.people,
                isDark = isDark,
                onPreviewPlaceOnMap = { place ->
                    mapVM.selectComposerPlace(place)
                    router.activeRoute = AppRoute.MAP
                    mapVM.isPickingLocationOnMap = true
                },
                onStartPickingLocationOnMap = {
                    router.activeRoute = AppRoute.MAP
                    mapVM.isPickingLocationOnMap = true
                },
                onStartPickingRouteOnMap = {
                    mapVM.startRoutePlanningForComposer()
                    router.activeRoute = AppRoute.MAP
                },
                onSubmit = {
                    scope.launch {
                        val ev = mapVM.submitComposerEvent()
                        router.showToast("„${ev.title}“ veröffentlicht")
                    }
                },
                onClose = { mapVM.composerOpen = false },
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
            )
        }
    }

    router.toastMessage?.let { toast ->
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(WaveyPalette.cardSurface(isDark).copy(alpha = 0.94f))
                .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(percent = 50))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = WaveyPalette.ochre, modifier = Modifier.size(16.dp))
            Text(
                text = toast,
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = WaveyPalette.primaryText(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
