package com.wavey.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.launch

@Composable
internal fun ProfileSettingsCard(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    isDark: Boolean,
    signedInEmail: String? = null,
    onSignOut: (() -> Unit)? = null,
    onDeleteAccount: (suspend () -> Result<Unit>)? = null,
    friendsSummary: String? = null,
    onOpenFriendsInbox: (() -> Unit)? = null,
    blockedCount: Int = 0,
    onOpenBlockedUsers: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    var languageExpanded by remember { mutableStateOf(false) }
    var appearanceExpanded by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<WaveyLegalDocumentKind?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Einstellungen", style = WaveyTypography.body(16f, FontWeight.SemiBold), color = WaveyPalette.primaryText(isDark))
        HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.7f))

        if (onOpenFriendsInbox != null) {
            LegalLinkRow(
                title = "Freunde & Anfragen",
                subtitle = friendsSummary ?: "Kontakte, Wellen & QR-Einladung",
                isDark = isDark,
                onClick = onOpenFriendsInbox,
            )
            HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))
        }

        if (onOpenBlockedUsers != null) {
            LegalLinkRow(
                title = "Blockierte Kontakte",
                subtitle = "$blockedCount blockiert",
                isDark = isDark,
                onClick = onOpenBlockedUsers,
            )
            HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))
        }

        SettingsDropdownRow(
            label = "Sprache",
            selectedValue = profileVM.selectedLanguage,
            options = profileVM.supportedLanguages,
            expanded = languageExpanded,
            onToggle = { languageExpanded = !languageExpanded },
            onDismiss = { languageExpanded = false },
            onSelect = { lang ->
                profileVM.selectLanguage(lang)
                languageExpanded = false
                router.showToast("Sprache: $lang")
            },
            isDark = isDark,
        )

        HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))

        SettingsDropdownRow(
            label = "Darstellung",
            selectedValue = if (router.isDark) "Dunkel" else "Hell",
            options = listOf("Dunkel", "Hell"),
            expanded = appearanceExpanded,
            onToggle = { appearanceExpanded = !appearanceExpanded },
            onDismiss = { appearanceExpanded = false },
            onSelect = { mode ->
                router.isDark = mode == "Dunkel"
                appearanceExpanded = false
            },
            isDark = isDark,
        )

        if (onSignOut != null) {
            HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Konto", style = WaveyTypography.body(15f), color = WaveyPalette.primaryText(isDark))
                    Text(signedInEmail ?: "Gastmodus", style = WaveyTypography.body(12.5f), color = WaveyPalette.secondaryText(isDark))
                }
                Surface(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(10.dp),
                    color = WaveyPalette.subtleSurface(isDark),
                    border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
                ) {
                    Text(
                        text = if (signedInEmail != null) "Abmelden" else "Anmelden",
                        style = WaveyTypography.body(14f, FontWeight.Medium),
                        color = WaveyPalette.accentLabel(isDark),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }

            if (signedInEmail != null && onDeleteAccount != null) {
                HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            deleteError = null
                            showDeleteDialog = true
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Konto endgültig löschen", style = WaveyTypography.body(14.5f, FontWeight.SemiBold), color = WaveyPalette.terracotta)
                        Text("Entfernt Konto, Profil & Fotos dauerhaft (Art. 17 DSGVO)", style = WaveyTypography.body(12f), color = WaveyPalette.secondaryText(isDark))
                    }
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = WaveyPalette.terracotta, modifier = Modifier.size(18.dp))
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.55f))
        LegalLinkRow(title = "Impressum", isDark = isDark) { activeLegalDoc = WaveyLegalDocumentKind.IMPRESSUM }
        LegalLinkRow(title = "Datenschutzerklärung (DSGVO)", isDark = isDark) { activeLegalDoc = WaveyLegalDocumentKind.PRIVACY_DSGVO }
    }

    activeLegalDoc?.let { kind ->
        LegalDocumentDialog(kind = kind, isDark = isDark, onDismiss = { activeLegalDoc = null })
    }

    if (showDeleteDialog && onDeleteAccount != null) {
        AccountDeletionDialog(
            isDark = isDark,
            isDeleting = isDeletingAccount,
            errorMessage = deleteError,
            onConfirmDelete = {
                isDeletingAccount = true
                deleteError = null
                scope.launch {
                    val result = onDeleteAccount()
                    isDeletingAccount = false
                    result.onSuccess {
                        showDeleteDialog = false
                    }.onFailure { err ->
                        deleteError = err.message ?: "Konto konnte nicht gelöscht werden."
                    }
                }
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun LegalLinkRow(title: String, isDark: Boolean, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = WaveyTypography.body(14.5f), color = WaveyPalette.primaryText(isDark))
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = WaveyTypography.body(12f), color = WaveyPalette.secondaryText(isDark))
            }
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsDropdownRow(
    label: String,
    selectedValue: String,
    options: List<String>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    isDark: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = WaveyTypography.body(15f), color = WaveyPalette.primaryText(isDark))
        Box {
            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(10.dp),
                color = WaveyPalette.subtleSurface(isDark),
                border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(selectedValue, style = WaveyTypography.body(14f), color = WaveyPalette.primaryText(isDark))
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = WaveyPalette.secondaryText(isDark), modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = onDismiss,
                modifier = Modifier.background(WaveyPalette.cardSurface(isDark)),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, style = WaveyTypography.body(14f), color = WaveyPalette.primaryText(isDark)) },
                        onClick = { onSelect(option) },
                    )
                }
            }
        }
    }
}
