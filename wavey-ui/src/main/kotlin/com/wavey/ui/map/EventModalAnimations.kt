package com.wavey.ui.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** 1. Brote y retracción en cascada desde el botón `+` con pulso de onda (halo) y desmontaje diferido. */
@Composable
fun CascadingPlusRail(
    isOpen: Boolean,
    onToggle: () -> Unit,
    itemCount: Int,
    accentColor: Color,
    subtleBgColor: Color,
    activeBgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    collapsedSummary: (@Composable () -> Unit)? = null,
    itemContent: @Composable (index: Int) -> Unit,
    moreButtonContent: (@Composable () -> Unit)? = null,
) {
    var keepRailMounted by remember { mutableStateOf(isOpen) }
    var pulseTrigger by remember { mutableIntStateOf(0) }
    val haloProgress = remember { Animatable(1f) }

    LaunchedEffect(isOpen, itemCount) {
        if (isOpen) {
            keepRailMounted = true
        } else if (keepRailMounted) {
            delay((itemCount * 24L) + 190L)
            keepRailMounted = false
        }
    }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            haloProgress.snapTo(0f)
            haloProgress.animateTo(1f, tween(durationMillis = 420))
        }
    }

    val plusRotation by animateFloatAsState(
        targetValue = if (isOpen) 135f else 0f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
        label = "plusRotation",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (haloProgress.value < 1f) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            val s = 0.85f + (haloProgress.value * 0.95f)
                            scaleX = s
                            scaleY = s
                            alpha = (1f - haloProgress.value) * 0.75f
                        }
                        .border(2.dp, accentColor, CircleShape),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isOpen) activeBgColor else subtleBgColor)
                    .border(1.dp, if (isOpen) accentColor.copy(alpha = 0.55f) else borderColor, CircleShape)
                    .clickable {
                        pulseTrigger++
                        onToggle()
                    },
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = plusRotation },
                )
            }
        }

        if (keepRailMounted) {
            val totalSlots = itemCount + if (moreButtonContent != null) 1 else 0
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.weight(1f),
            ) {
                for (idx in 0 until itemCount) {
                    StaggeredCascadeSlot(index = idx, totalSlots = totalSlots, isOpen = isOpen) { itemContent(idx) }
                }
                if (moreButtonContent != null) {
                    StaggeredCascadeSlot(index = itemCount, totalSlots = totalSlots, isOpen = isOpen) { moreButtonContent() }
                }
            }
        } else if (collapsedSummary != null) {
            collapsedSummary()
        }
    }
}

@Composable
fun StaggeredCascadeSlot(index: Int, totalSlots: Int, isOpen: Boolean, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(isOpen) {
        val staggerDelay = if (isOpen) index * 36L else (totalSlots - 1 - index).coerceAtLeast(0) * 24L
        delay(staggerDelay)
        if (isOpen) {
            progress.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 420f))
        } else {
            progress.animateTo(0f, tween(durationMillis = 175))
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            val p = progress.value
            val s = (0.38f + 0.62f * p).coerceAtLeast(0.01f)
            alpha = p.coerceIn(0f, 1f)
            translationX = (1f - p) * -52f
            scaleX = s
            scaleY = s
            rotationZ = (1f - p) * -14f
        },
    ) { content() }
}

/** 2. Retroceso de profundidad 3D en el modal trasero cuando un sub-modal (`⋯`) está activo. */
@Composable
fun Modifier.recedeOnSubModal(isSubModalActive: Boolean): Modifier {
    val depthScale by animateFloatAsState(
        targetValue = if (isSubModalActive) 0.962f else 1f,
        animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow),
        label = "subModalDepthScale",
    )
    val depthAlpha by animateFloatAsState(
        targetValue = if (isSubModalActive) 0.78f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "subModalDepthAlpha",
    )
    return this.graphicsLayer {
        scaleX = depthScale
        scaleY = depthScale
        alpha = depthAlpha
    }
}

@Composable
fun StaggeredDialogRow(index: Int, content: @Composable () -> Unit) {
    val rowProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 22L)
        rowProgress.animateTo(1f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium))
    }
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = rowProgress.value.coerceIn(0f, 1f)
            translationY = (1f - rowProgress.value) * 18f
        },
    ) { content() }
}

/** 3. Ciclo de vida morfológico del modal: apertura, succión a borrador (`✕`) o lanzamiento al mapa (publicar). */
enum class EventModalMotionState { OPEN, DRAFT_PILL, PUBLISHED_PIN }

@Composable
fun EventCreatorMorphContainer(
    motionState: EventModalMotionState,
    modifier: Modifier = Modifier,
    modalContent: @Composable () -> Unit,
) {
    val isPublish = motionState == EventModalMotionState.PUBLISHED_PIN
    val exitOrigin = if (isPublish) TransformOrigin(0.5f, 0.44f) else TransformOrigin(0.5f, 0.96f)

    AnimatedVisibility(
        visible = motionState == EventModalMotionState.OPEN,
        modifier = modifier,
        enter = fadeIn(tween(220)) +
            scaleIn(initialScale = 0.86f, transformOrigin = TransformOrigin(0.5f, 0.95f), animationSpec = spring(dampingRatio = 0.76f, stiffness = 360f)) +
            slideInVertically(initialOffsetY = { it / 5 }, animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f)),
        exit = fadeOut(tween(240)) +
            scaleOut(targetScale = if (isPublish) 0.22f else 0.32f, transformOrigin = exitOrigin, animationSpec = tween(320)) +
            slideOutVertically(targetOffsetY = { if (isPublish) -it / 10 else (it * 0.42f).roundToInt() }, animationSpec = tween(320)),
    ) { modalContent() }
}

/** 4. Micro-animaciones continuas y feedback táctil (escala elástica, acordeón sin saltos, radar de pin). */
@Composable
fun Modifier.elasticSelectionScale(selected: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "elasticSelectionScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun ComposerSmoothAccordion(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) { content() }
}

@Composable
fun PublishedPinRadarHalo(color: Color, baseSize: Dp = 40.dp, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "publishedPinRadar")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1650, easing = LinearEasing), RepeatMode.Restart),
        label = "radarWaveProgress",
    )
    Box(
        modifier = modifier
            .size(baseSize)
            .graphicsLayer {
                val s = 0.8f + (progress * 1.55f)
                scaleX = s
                scaleY = s
                alpha = (1f - progress) * 0.85f
            }
            .border(2.dp, color, CircleShape),
    )
}
