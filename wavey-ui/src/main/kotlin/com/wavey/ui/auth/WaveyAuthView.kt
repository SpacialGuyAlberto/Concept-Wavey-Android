package com.wavey.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wavey.core.auth.AuthMode
import com.wavey.core.friendwave.FriendWaveSupabaseConfig
import com.wavey.core.friendwave.SupabaseAuthProviding
import com.wavey.core.friendwave.SupabaseAuthService
import com.wavey.core.friendwave.SupabaseSession
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography

@Composable
fun WaveyAuthView(
    modifier: Modifier = Modifier,
    authService: SupabaseAuthProviding? = null,
    onAuthenticated: ((SupabaseSession) -> Unit)? = null,
    onContinueAsGuest: (() -> Unit)? = null,
    viewModel: WaveyAuthViewModel? = null,
) {
    val scope = rememberCoroutineScope()
    val resolvedViewModel = viewModel ?: remember(authService, onAuthenticated, onContinueAsGuest) {
        WaveyAuthViewModel(
            authService = authService ?: SupabaseAuthService(
                FriendWaveSupabaseConfig(
                    projectUrl = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_URL,
                    apiKey = FriendWaveSupabaseConfig.DEFAULT_FRIEND_WAVE_PUBLISHABLE_KEY,
                ),
            ),
            scope = scope,
            onAuthenticated = onAuthenticated,
            onContinueAsGuest = onContinueAsGuest,
        )
    }
    val state = resolvedViewModel.uiState
    val isDark = state.isDark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WaveyPalette.homeBackground(isDark)),
    ) {
        PulseArt(paused = state.isPaused, isDark = isDark, modifier = Modifier.fillMaxSize())

        when (state.stage) {
            AuthStage.CONNECTION -> ConnectionScreen(
                isDark = isDark,
                onSkip = resolvedViewModel::finishConnectionAnimation,
                onComplete = resolvedViewModel::finishConnectionAnimation,
            )

            AuthStage.DISCOVER -> DiscoverScreen(
                state = state,
                onToggleTheme = resolvedViewModel::toggleTheme,
                onTogglePause = resolvedViewModel::togglePause,
                onSelectActivity = resolvedViewModel::selectActivity,
                onBack = resolvedViewModel::backToAccount,
            )

            AuthStage.ACCOUNT -> AccountStage(state = state, viewModel = resolvedViewModel)
        }
    }
}

@Composable
private fun AccountStage(state: WaveyAuthUiState, viewModel: WaveyAuthViewModel) {
    val isDark = state.isDark
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AuthTopControls(
                isDark = isDark,
                isPaused = state.isPaused,
                onToggleTheme = viewModel::toggleTheme,
                onTogglePause = viewModel::togglePause,
            )
        }

        Spacer(Modifier.height(24.dp))

        Box(modifier = Modifier.widthIn(max = 420.dp)) {
            when (state.mode) {
                AuthMode.REGISTER -> RegisterComponent(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
                    onSubmit = viewModel::submit,
                    onSwitchToLogin = { viewModel.changeMode(AuthMode.LOGIN) },
                    onExploreWithoutAccount = viewModel::openDiscovery,
                )

                AuthMode.LOGIN, AuthMode.RESET -> LoginComponent(
                    state = state,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
                    onSubmit = viewModel::submit,
                    onSwitchMode = viewModel::changeMode,
                    onExploreWithoutAccount = viewModel::openDiscovery,
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Wavey · Sicher verbunden mit Supabase Auth",
            color = WaveyPalette.secondaryText(isDark),
            style = WaveyTypography.body(size = 13f),
            textAlign = TextAlign.Center,
        )
    }
}
