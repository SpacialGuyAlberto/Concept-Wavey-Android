package com.wavey.ui.assistant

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
fun SupabaseAuthModalView(
    friendWaveVM: FriendWaveViewModel,
    isDark: Boolean,
    onToast: (String) -> Unit,
    onClose: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var isSignUpMode by remember { mutableStateOf(false) }
    val teal = Color.fromHex(if (isDark) "#5EEAD4" else "#0F766E")
    val coral = Color.fromHex(if (isDark) "#FFB27E" else "#C24E06")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "SUPABASE BACKEND · FRIEND-WAVE",
            style = WaveyTypography.mono(10f),
            color = teal,
        )
        Text(
            text = if (friendWaveVM.isAuthenticated) "Sesión Supabase Activa" else if (isSignUpMode) "Crear cuenta Friend-Wave" else "Iniciar sesión en Supabase",
            style = WaveyTypography.serif(24f),
            color = WaveyPalette.primaryText(isDark),
        )
        Text(
            text = friendWaveVM.supabaseConfig.projectUrl,
            style = WaveyTypography.mono(10f),
            color = WaveyPalette.secondaryText(isDark),
        )

        if (friendWaveVM.isAuthenticated) {
            val session = friendWaveVM.session!!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WaveyPalette.subtleSurface(isDark))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Email: ${session.email}", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.primaryText(isDark))
                Text("User ID: ${session.userId.ifBlank { "session-active" }}", style = WaveyTypography.mono(10f), color = WaveyPalette.secondaryText(isDark))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(coral)
                    .clickable {
                        friendWaveVM.signOut {
                            onToast("Sesión Supabase cerrada")
                            onClose()
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("Cerrar sesión", style = WaveyTypography.body(13f, FontWeight.Bold), color = WaveyPalette.ivory)
            }
        } else {
            if (isSignUpMode) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )

            friendWaveVM.authError?.let { err ->
                Text(text = err, style = WaveyTypography.body(12f), color = Color(0xFFEF4444))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(teal)
                    .clickable(enabled = !friendWaveVM.isAuthLoading) {
                        if (isSignUpMode) {
                            friendWaveVM.signUp(email, password, fullName, onToast)
                        } else {
                            friendWaveVM.signIn(email, password, onToast)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (friendWaveVM.isAuthLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = WaveyPalette.ivory, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isSignUpMode) "Registrarme en Friend-Wave" else "Entrar con Supabase",
                        style = WaveyTypography.body(13f, FontWeight.Bold),
                        color = Color(0xFF0B131A),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isSignUpMode) "Ya tengo cuenta" else "Crear cuenta nueva",
                    style = WaveyTypography.body(12f, FontWeight.SemiBold),
                    color = coral,
                    modifier = Modifier.clickable { isSignUpMode = !isSignUpMode },
                )
                Text(
                    text = "Acceso invitado",
                    style = WaveyTypography.body(12f, FontWeight.SemiBold),
                    color = teal,
                    modifier = Modifier.clickable { friendWaveVM.signInAnonymously(onToast) },
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
