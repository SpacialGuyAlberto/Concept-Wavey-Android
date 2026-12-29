package com.wavey.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun LegalDocumentDialog(
    kind: WaveyLegalDocumentKind,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val sections = WaveyLegalDocuments.sectionsFor(kind)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = kind.title,
                        style = WaveyTypography.body(17f, FontWeight.Bold),
                        color = WaveyPalette.primaryText(isDark),
                    )
                    Text(
                        text = kind.subtitle,
                        style = WaveyTypography.body(12f),
                        color = WaveyPalette.secondaryText(isDark),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(WaveyPalette.subtleSurface(isDark))
                        .clickable(onClick = onDismiss),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Schließen",
                        tint = WaveyPalette.primaryText(isDark),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.7f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                sections.forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = section.heading,
                            style = WaveyTypography.body(13.5f, FontWeight.SemiBold),
                            color = WaveyPalette.accentLabel(isDark),
                        )
                        Text(
                            text = section.body,
                            style = WaveyTypography.body(13f).copy(lineHeight = 19.sp),
                            color = WaveyPalette.primaryText(isDark),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(13.dp),
                color = WaveyPalette.petrol,
                border = BorderStroke(1.dp, WaveyPalette.border(isDark).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 12.dp),
                ) {
                    Text(
                        text = "Verstanden",
                        style = WaveyTypography.body(14f, FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}
