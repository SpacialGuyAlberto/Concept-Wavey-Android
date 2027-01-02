package com.wavey.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wavey.ui.designsystem.ProfileAvatarView
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import kotlinx.coroutines.launch

@Composable
fun ProfilePassView(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    signedInEmail: String? = null,
    onSignOut: (() -> Unit)? = null,
    onDeleteAccount: (suspend () -> Result<Unit>)? = null,
    friendsSummary: String? = null,
    onOpenFriendsInbox: (() -> Unit)? = null,
    blockedCount: Int = 0,
    onOpenBlockedUsers: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isDark = router.isDark
    val profile = profileVM.profile
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val jpegBytes = AvatarImageCompressor.compressToJpeg(context, uri)
            if (jpegBytes == null) {
                router.showToast("Bild konnte nicht geladen werden")
                return@launch
            }
            profileVM.uploadProfileAvatar(jpegBytes, "image/jpeg") { result ->
                result.onSuccess {
                    router.showToast("Profilbild in Supabase Storage gespeichert")
                }.onFailure { err ->
                    router.showToast(err.message ?: "Upload fehlgeschlagen")
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val displayName = profile.name.ifBlank { signedInEmail?.substringBefore("@").orEmpty().ifBlank { "Mein Profil" } }
            ProfileAvatarView(
                name = displayName,
                photoURL = profile.photoURL,
                paletteHexes = profile.paletteHexes,
                size = 58.dp,
                teardropFrame = false,
                isDark = isDark,
            )

            Surface(
                onClick = {
                    if (!profileVM.isUploadingAvatar) {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                },
                shape = RoundedCornerShape(10.dp),
                color = WaveyPalette.cardSurface(isDark),
                border = BorderStroke(1.dp, WaveyPalette.border(isDark)),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (profileVM.isUploadingAvatar) {
                        CircularProgressIndicator(
                            color = WaveyPalette.accentLabel(isDark),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Profilbild ändern",
                            tint = WaveyPalette.primaryText(isDark),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Text(
                text = displayName,
                style = WaveyTypography.serif(30f),
                color = WaveyPalette.primaryText(isDark),
            )
        }

        PublicProfileCard(
            router = router,
            profileVM = profileVM,
            isDark = isDark,
        )

        ProfileSettingsCard(
            router = router,
            profileVM = profileVM,
            isDark = isDark,
            signedInEmail = signedInEmail,
            onSignOut = onSignOut,
            onDeleteAccount = onDeleteAccount,
            friendsSummary = friendsSummary,
            onOpenFriendsInbox = onOpenFriendsInbox,
            blockedCount = blockedCount,
            onOpenBlockedUsers = onOpenBlockedUsers,
        )
    }
}

@Composable
private fun PublicProfileCard(
    router: AppRouterViewModel,
    profileVM: ProfileHubViewModel,
    isDark: Boolean,
) {
    val profile = profileVM.profile
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WaveyPalette.cardSurface(isDark))
            .border(1.dp, WaveyPalette.border(isDark), RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Öffentliches Profil",
                style = WaveyTypography.body(16f, FontWeight.SemiBold),
                color = WaveyPalette.primaryText(isDark),
            )
            if (profileVM.isEditingPublicProfile) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Abbrechen",
                        style = WaveyTypography.body(14f, FontWeight.Medium),
                        color = WaveyPalette.secondaryText(isDark),
                        modifier = Modifier.clickable { profileVM.cancelEditingPublicProfile() },
                    )
                    Text(
                        text = "Speichern",
                        style = WaveyTypography.body(14f, FontWeight.SemiBold),
                        color = WaveyPalette.accentLabel(isDark),
                        modifier = Modifier.clickable {
                            profileVM.savePublicProfile { res ->
                                res.onSuccess { router.showToast("Profil gespeichert") }
                                    .onFailure { router.showToast("Lokal gespeichert (Offline)") }
                            }
                        },
                    )
                }
            } else {
                Text(
                    text = "Bearbeiten",
                    style = WaveyTypography.body(14.5f, FontWeight.Medium),
                    color = WaveyPalette.accentLabel(isDark),
                    modifier = Modifier.clickable { profileVM.startEditingPublicProfile() },
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = WaveyPalette.border(isDark).copy(alpha = 0.7f))

        if (profileVM.isEditingPublicProfile) {
            ProfileEditableField(
                label = "Name",
                value = profileVM.draftName,
                onValueChange = { profileVM.draftName = it },
                isDark = isDark,
            )
            ProfileEditableField(
                label = "Alter",
                value = profileVM.draftAge,
                onValueChange = { profileVM.draftAge = it.filter(Char::isDigit).take(2) },
                isDark = isDark,
                keyboardType = KeyboardType.Number,
            )
            ProfileEditableField(
                label = "Kurzprofil",
                value = profileVM.draftRole,
                onValueChange = { profileVM.draftRole = it },
                isDark = isDark,
            )
            ProfileEditableField(
                label = "Über mich",
                value = profileVM.draftBio,
                onValueChange = { profileVM.draftBio = it },
                isDark = isDark,
                singleLine = false,
            )
        } else {
            ProfileInfoRow(label = "Alter", value = profile.age.toString(), isDark = isDark)
            ProfileInfoRow(label = "Kurzprofil", value = profile.role, isDark = isDark)
            ProfileInfoRow(label = "Über mich", value = profile.bio, isDark = isDark)
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String, isDark: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))
        Text(value, style = WaveyTypography.body(15f).copy(lineHeight = 22.sp), color = WaveyPalette.primaryText(isDark))
    }
}

@Composable
private fun ProfileEditableField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isDark: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = WaveyTypography.body(13f), color = WaveyPalette.secondaryText(isDark))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = WaveyTypography.body(14.5f),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WaveyPalette.subtleSurface(isDark),
                unfocusedContainerColor = WaveyPalette.subtleSurface(isDark),
                focusedBorderColor = WaveyPalette.accentLabel(isDark),
                unfocusedBorderColor = WaveyPalette.border(isDark),
                focusedTextColor = WaveyPalette.primaryText(isDark),
                unfocusedTextColor = WaveyPalette.primaryText(isDark),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
