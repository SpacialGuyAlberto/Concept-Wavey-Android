package com.wavey.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.wavey.core.data.SeedEventsData
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun CuratedPhotoPickerDrawer(mapVM: MapCalendarViewModel, isDark: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) Color.fromHex("#0D1416").copy(alpha = 0.62f) else Color.fromHex("#EFE8DE").copy(alpha = 0.85f))
            .border(1.dp, if (isDark) Color.fromHex("#2B3D41") else Color.fromHex("#DDD1C4"), RoundedCornerShape(16.dp))
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("TITELBILDER WÄHLEN (MEHRERE MÖGLICH)", style = WaveyTypography.mono(9.5f), color = WaveyPalette.secondaryText(isDark))
            Spacer(modifier = Modifier.weight(1f))
            Text("Fertig", style = WaveyTypography.mono(10f), color = WaveyPalette.petrol, modifier = Modifier.clickable { mapVM.composerPhotoPickerOpen = false })
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedEventsData.curatedPhotoLibrary.forEach { item ->
                val selectedIdx = mapVM.composerImages.indexOf(item.url)
                val isSelected = selectedIdx >= 0
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(58.dp)
                        .alpha(if (isSelected) 1f else 0.78f)
                        .clip(RoundedCornerShape(11.dp))
                        .border(if (isSelected) 2.dp else 0.8.dp, if (isSelected) WaveyPalette.petrol else Color.White.copy(alpha = 0.12f), RoundedCornerShape(11.dp))
                        .clickable { mapVM.toggleComposerLibraryImage(item.url) },
                ) {
                    SubcomposeAsyncImage(
                        model = item.url,
                        contentDescription = item.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { Box(Modifier.fillMaxSize().background(Color.fromHex("#1D2C30"))) },
                        error = { Box(Modifier.fillMaxSize().background(Color.fromHex("#1D2C30"))) },
                    )
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))))
                    Text(
                        text = item.label,
                        style = WaveyTypography.body(9f, FontWeight.Bold),
                        color = WaveyPalette.ivory,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(WaveyPalette.petrol),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${selectedIdx + 1}", style = WaveyTypography.mono(9f), color = WaveyPalette.ivory)
                        }
                    }
                }
            }
        }
    }
}
