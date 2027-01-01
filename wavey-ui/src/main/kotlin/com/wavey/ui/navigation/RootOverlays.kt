package com.wavey.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.core.social.ReportReason
import com.wavey.core.social.ReportTargetType
import com.wavey.ui.discovery.DiscoveryViewModel
import com.wavey.ui.map.EventComposerModalView
import com.wavey.ui.map.EventCreatorMorphContainer
import com.wavey.ui.map.EventDetailSheetView
import com.wavey.ui.map.EventModalMotionState
import com.wavey.ui.map.MapCalendarViewModel
import com.wavey.ui.map.activeComposerLocationTitle
import com.wavey.ui.map.focusOnPlace
import com.wavey.ui.map.primaryComposerTheme
import com.wavey.ui.map.routeDistanceSummary
import com.wavey.ui.map.selectComposerPlace
import com.wavey.ui.map.setEventReaction
import com.wavey.ui.map.startRoutePlanning
import com.wavey.ui.map.startRoutePlanningForComposer
import com.wavey.ui.map.submitComposerEvent
import com.wavey.ui.map.toggleSaved
import com.wavey.ui.social.SocialGraphViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun BoxScope.RootOverlays(
    router: AppRouterViewModel,
    mapVM: MapCalendarViewModel,
    discoveryVM: DiscoveryViewModel,
    socialGraphVM: SocialGraphViewModel,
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
                onReportEvent = {
                    socialGraphVM.reportTarget(
                        targetType = ReportTargetType.EVENT,
                        targetId = ev.id,
                        reportedProfileId = null,
                        reason = ReportReason.INAPPROPRIATE_CONTENT,
                        details = "Event gemeldet: ${ev.title}",
                        alsoBlock = false,
                    ) { msg -> router.showToast(msg) }
                    mapVM.detailEvent = null
                },
                onClose = { mapVM.detailEvent = null },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }

    val composerRequested = mapVM.composerOpen && !mapVM.isPickingLocationOnMap && !mapVM.isPickingRouteOnMap
    var modalMotionState by remember { mutableStateOf(EventModalMotionState.DRAFT_PILL) }
    var hasDraftPill by remember { mutableStateOf(false) }

    LaunchedEffect(composerRequested) {
        if (composerRequested) {
            hasDraftPill = false
            modalMotionState = EventModalMotionState.OPEN
        } else if (modalMotionState == EventModalMotionState.OPEN) {
            modalMotionState = EventModalMotionState.DRAFT_PILL
        }
    }

    val closeToDraftPill: () -> Unit = {
        modalMotionState = EventModalMotionState.DRAFT_PILL
        hasDraftPill = true
        scope.launch {
            delay(330L)
            if (modalMotionState != EventModalMotionState.OPEN) {
                mapVM.composerOpen = false
            }
        }
    }

    AnimatedVisibility(
        visible = modalMotionState == EventModalMotionState.OPEN,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(240)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.54f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = closeToDraftPill,
                ),
        )
    }

    EventCreatorMorphContainer(
        motionState = modalMotionState,
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        EventComposerModalView(
            mapVM = mapVM,
            people = socialGraphVM.acceptedFriends(discoveryVM.people),
            isDark = isDark,
            onOpenQrInvite = {
                closeToDraftPill()
                router.qrInviteOpen = true
            },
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
                mapVM.composerInvitedFriendIds = mapVM.composerInvitedFriendIds - socialGraphVM.blockedProfileIds
                modalMotionState = EventModalMotionState.PUBLISHED_PIN
                hasDraftPill = false
                scope.launch {
                    val ev = mapVM.submitComposerEvent()
                    router.showToast("„${ev.title}“ veröffentlicht")
                }
            },
            onClose = closeToDraftPill,
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
        )
    }

    AnimatedVisibility(
        visible = hasDraftPill && !mapVM.composerOpen && !mapVM.isPickingLocationOnMap && !mapVM.isPickingRouteOnMap,
        enter = fadeIn(tween(220, delayMillis = 160)) + scaleIn(initialScale = 0.85f, animationSpec = tween(220, delayMillis = 160)),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f, animationSpec = tween(150)),
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 88.dp),
    ) {
        val editorial = WaveyPalette.editorial(isDark)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(editorial.cardSurface)
                .border(1.dp, editorial.accent.copy(alpha = 0.5f), CircleShape)
                .clickable {
                    hasDraftPill = false
                    mapVM.composerOpen = true
                }
                .padding(start = 13.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Icon(Icons.Filled.EditNote, contentDescription = null, tint = editorial.accent, modifier = Modifier.size(16.dp))
            Text(
                text = "Entwurf · ${mapVM.primaryComposerTheme?.shortLabel ?: mapVM.activeComposerLocationTitle}",
                style = WaveyTypography.body(12f, FontWeight.Bold),
                color = editorial.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(editorial.subtleSurface)
                    .clickable { hasDraftPill = false },
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Entwurf verwerfen", tint = editorial.secondaryText, modifier = Modifier.size(12.dp))
            }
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
