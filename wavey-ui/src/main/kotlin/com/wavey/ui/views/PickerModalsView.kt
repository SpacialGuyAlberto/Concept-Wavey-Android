package com.wavey.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.core.models.FlatStampKind
import com.wavey.core.repositories.SeedPeopleData
import com.wavey.ui.designsystem.EditorialModalContainer
import com.wavey.ui.designsystem.WaveyFlatStampView
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.viewmodels.AppRouterViewModel

@Composable
fun WaveTuneModalView(router: AppRouterViewModel) {
    val isDark = router.isDark
    EditorialModalContainer(
        kicker = "FREQUENZ-WAHL (2D-STEMPEL)",
        title = "Kanäle einstimmen",
        isDark = isDark,
        onClose = { router.waveTuneModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SeedPeopleData.waveTags.chunked(2).forEach { rowTags ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowTags.forEach { tag ->
                            val selected = tag in router.activeWaveTags
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (selected) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                                    .clickable { router.toggleWaveTag(tag) }
                                    .padding(vertical = 6.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WaveyFlatStampView(kind = FlatStampKind.forWaveTag(tag), size = 22.dp)
                                Text(
                                    text = tag,
                                    style = WaveyTypography.body(12f, FontWeight.Bold),
                                    color = if (selected) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(WaveyPalette.petrol)
                    .clickable {
                        router.waveTuneModalOpen = false
                        router.showToast("Frequenz aktualisiert")
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("Übernehmen", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.ivory)
            }
        }
    }
}

@Composable
fun LocationPickerModalView(
    router: AppRouterViewModel,
    onSelectArea: (String) -> Unit,
) {
    val isDark = router.isDark
    EditorialModalContainer(
        kicker = "STANDORT-KANAL",
        title = "Stadtteil wählen",
        isDark = isDark,
        onClose = { router.locationModalOpen = false },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedPeopleData.areas.forEachIndexed { idx, name ->
                val selected = router.selectedAreaIndex == idx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) WaveyPalette.petrol else WaveyPalette.subtleSurface(isDark))
                        .clickable {
                            router.selectedAreaIndex = idx
                            onSelectArea(name)
                            router.locationModalOpen = false
                            router.showToast("Fokus auf $name")
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (selected) WaveyPalette.ivory else WaveyPalette.terracotta,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = name,
                        style = WaveyTypography.body(13f, FontWeight.Bold),
                        color = if (selected) WaveyPalette.ivory else WaveyPalette.primaryText(isDark),
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = WaveyPalette.ivory, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
