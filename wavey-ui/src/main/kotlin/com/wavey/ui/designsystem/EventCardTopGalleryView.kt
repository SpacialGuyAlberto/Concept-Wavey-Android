package com.wavey.ui.designsystem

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
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.data.SeedEventsData
import com.wavey.core.shared.FlatStampKind
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex
import kotlinx.coroutines.launch

/** Shared remote + local (`file://` / `content://`) photo renderer with warm mineral fallback. */
@Composable
fun WaveyPhotoCoverView(
    imageString: String,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "WAVEY HAMBURG",
) {
    SubcomposeAsyncImage(
        model = imageString,
        contentDescription = fallbackLabel,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
        loading = { PhotoFallbackCover(fallbackLabel) },
        error = { PhotoFallbackCover(fallbackLabel) },
    )
}

@Composable
private fun PhotoFallbackCover(label: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color.fromHex("#2B1E1A"), Color.fromHex("#131C1F"), Color.fromHex("#0D1416")),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.LocalCafe, contentDescription = null, tint = Color.fromHex("#D49542"), modifier = Modifier.size(20.dp))
            Text(
                text = label.uppercase(),
                style = WaveyTypography.mono(10f).copy(letterSpacing = 1.3.sp),
                color = Color.fromHex("#D49542"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Clean swipeable event card photo header aligned with the progressive Event Composer aesthetic. */
@Composable
fun EventCardTopGalleryView(
    images: List<String>,
    stampKind: FlatStampKind,
    badgeText: String,
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    onClose: (() -> Unit)? = null,
) {
    val resolvedImages = images.ifEmpty { SeedEventsData.themes.first().defaultImages }
    val pagerState = rememberPagerState(pageCount = { resolvedImages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            WaveyPhotoCoverView(imageString = resolvedImages[page])
        }

        // Subtle Editorial Vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.38f),
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.55f),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (badgeText.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.fromHex("#12191B").copy(alpha = 0.80f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(percent = 50))
                            .padding(start = 5.dp, end = 11.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WaveyFlatStampView(kind = stampKind, size = 20.dp)
                        Text(
                            text = badgeText,
                            style = WaveyTypography.body(11.5f, FontWeight.Bold),
                            color = WaveyPalette.ivory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                if (onClose != null) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex("#12191B").copy(alpha = 0.78f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Schließen", tint = WaveyPalette.ivory, modifier = Modifier.size(15.dp))
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (resolvedImages.size > 1) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.Black.copy(alpha = 0.36f))
                            .padding(horizontal = 9.dp, vertical = 4.5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(resolvedImages.size) { idx ->
                            val active = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .width(if (active) 15.dp else 5.5.dp)
                                    .height(5.5.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                                    .clickable { scope.launch { pagerState.animateScrollToPage(idx) } },
                            )
                        }
                    }
                }
            }
        }
    }
}
