package com.wavey.ui.designsystem

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.models.FlatStampKind
import com.wavey.core.repositories.SeedEventsData
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun EventCardTopGalleryView(
    images: List<String>,
    stampKind: FlatStampKind,
    badgeText: String,
    height: Dp = 96.dp,
    editable: Boolean = false,
    onClose: (() -> Unit)? = null,
    onOpenGalleryPicker: (() -> Unit)? = null,
    onRemoveCurrentImage: ((Int) -> Unit)? = null,
    onPickPhotoUri: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val resolvedImages = images.ifEmpty { SeedEventsData.themes[0].defaultImages }
    var activeIndex by remember { mutableIntStateOf(0) }
    val safeIndex = activeIndex.coerceIn(0, (resolvedImages.size - 1).coerceAtLeast(0))

    LaunchedEffect(resolvedImages.size) {
        if (activeIndex >= resolvedImages.size) {
            activeIndex = (resolvedImages.size - 1).coerceAtLeast(0)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4),
    ) { uris ->
        uris.forEach { uri ->
            onPickPhotoUri?.invoke(uri.toString())
            activeIndex = 0
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        // Layer 0: Photo or Mineral Fallback
        val currentUrl = resolvedImages.getOrNull(safeIndex)
        if (!currentUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = currentUrl,
                contentDescription = badgeText,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { FallbackArt(stampKind) },
                error = { FallbackArt(stampKind) },
            )
        } else {
            FallbackArt(stampKind)
        }

        // Layer 1: Editorial Vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.fromHex("#0C1113").copy(alpha = 0.46f),
                        0.42f to Color.Transparent,
                        1.0f to Color.fromHex("#0C1113").copy(alpha = 0.72f),
                    ),
                ),
        )

        // Layer 2: Controls
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (badgeText.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color.fromHex("#12191B").copy(alpha = 0.84f))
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
                }
                Spacer(modifier = Modifier.weight(1f))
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
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Schließen",
                            tint = WaveyPalette.ivory,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (resolvedImages.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex("#12191B").copy(alpha = 0.72f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable {
                                activeIndex = (safeIndex - 1 + resolvedImages.size) % resolvedImages.size
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Vorheriges Foto", tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex("#12191B").copy(alpha = 0.72f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable {
                                activeIndex = (safeIndex + 1) % resolvedImages.size
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Nächstes Foto", tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${safeIndex + 1}/${resolvedImages.size} ${if (resolvedImages.size == 1) "FOTO" else "FOTOS"}",
                    style = WaveyTypography.mono(9.5f),
                    color = WaveyPalette.ivory,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color.fromHex("#12191B").copy(alpha = 0.80f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )

                if (resolvedImages.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        resolvedImages.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .width(if (idx == safeIndex) 15.dp else 5.5.dp)
                                    .height(5.5.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (idx == safeIndex) WaveyPalette.ivory else Color.White.copy(alpha = 0.45f))
                                    .clickable { activeIndex = idx },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (editable) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (resolvedImages.size > 1 && onRemoveCurrentImage != null) {
                            Box(
                                modifier = Modifier
                                    .size(29.dp)
                                    .clip(CircleShape)
                                    .background(Color.fromHex("#12191B").copy(alpha = 0.80f))
                                    .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                                    .clickable { onRemoveCurrentImage(safeIndex) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Entfernen", tint = Color.fromHex("#F2B8A2"), modifier = Modifier.size(14.dp))
                            }
                        }

                        if (onOpenGalleryPicker != null) {
                            Row(
                                modifier = Modifier
                                    .height(29.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(Color.fromHex("#12191B").copy(alpha = 0.80f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(percent = 50))
                                    .clickable(onClick = onOpenGalleryPicker)
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(13.dp))
                                Text("Auswahl", style = WaveyTypography.body(11f, FontWeight.Bold), color = WaveyPalette.ivory)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .height(29.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(WaveyPalette.petrol)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                }
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(13.dp))
                            Text("+ Fotos", style = WaveyTypography.body(11f, FontWeight.Bold), color = WaveyPalette.ivory)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FallbackArt(stampKind: FlatStampKind) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.fromHex("#1D3035"),
                        Color.fromHex(stampKind.diskHex).copy(alpha = 0.55f),
                        Color.fromHex("#26201D"),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        WaveyFlatStampView(kind = stampKind, size = 46.dp, modifier = Modifier.alpha(0.92f))
    }
}
