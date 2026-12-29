package com.wavey.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

private const val DELETE_CONFIRM_WORD = "LÖSCHEN"

@Composable
internal fun AccountDeletionDialog(
    isDark: Boolean,
    isDeleting: Boolean,
    errorMessage: String?,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirmInput by remember { mutableStateOf("") }
    val canDelete = confirmInput.trim().equals(DELETE_CONFIRM_WORD, ignoreCase = true) && !isDeleting
    val dangerColor = WaveyPalette.terracotta

    Dialog(onDismissRequest = { if (!isDeleting) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(WaveyPalette.cardSurface(isDark))
                .border(1.dp, dangerColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Konto endgültig löschen",
                style = WaveyTypography.body(17f, FontWeight.Bold),
                color = dangerColor,
            )

            Text(
                text = "Dein Wavey-Konto, dein Profil, dein Profilbild in Supabase Storage sowie alle von dir erstellten Events und Treffen werden dauerhaft und unwiderruflich gelöscht (Art. 17 DSGVO).",
                style = WaveyTypography.body(13f).copy(lineHeight = 19.sp),
                color = WaveyPalette.primaryText(isDark),
            )

            Text(
                text = "Tippe zur Bestätigung „$DELETE_CONFIRM_WORD“ ein:",
                style = WaveyTypography.body(12.5f, FontWeight.SemiBold),
                color = WaveyPalette.secondaryText(isDark),
            )

            OutlinedTextField(
                value = confirmInput,
                onValueChange = { confirmInput = it },
                singleLine = true,
                enabled = !isDeleting,
                placeholder = {
                    Text(
                        text = DELETE_CONFIRM_WORD,
                        style = WaveyTypography.body(14f),
                        color = WaveyPalette.secondaryText(isDark).copy(alpha = 0.65f),
                    )
                },
                textStyle = WaveyTypography.body(14f, FontWeight.Bold),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WaveyPalette.subtleSurface(isDark),
                    unfocusedContainerColor = WaveyPalette.subtleSurface(isDark),
                    focusedBorderColor = dangerColor,
                    unfocusedBorderColor = WaveyPalette.border(isDark),
                    focusedTextColor = WaveyPalette.primaryText(isDark),
                    unfocusedTextColor = WaveyPalette.primaryText(isDark),
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = WaveyTypography.body(12.5f, FontWeight.Medium),
                    color = dangerColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = { if (!isDeleting) onDismiss() },
                    shape = RoundedCornerShape(12.dp),
                    color = WaveyPalette.subtleSurface(isDark),
                    border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 11.dp)) {
                        Text(
                            text = "Abbrechen",
                            style = WaveyTypography.body(13.5f, FontWeight.SemiBold),
                            color = WaveyPalette.primaryText(isDark),
                        )
                    }
                }

                Surface(
                    onClick = { if (canDelete) onConfirmDelete() },
                    shape = RoundedCornerShape(12.dp),
                    color = if (canDelete) dangerColor else dangerColor.copy(alpha = 0.35f),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 11.dp)) {
                        if (isDeleting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = "Löschen",
                                style = WaveyTypography.body(13.5f, FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}
