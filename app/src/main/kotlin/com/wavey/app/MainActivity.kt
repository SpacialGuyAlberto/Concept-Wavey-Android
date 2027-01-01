package com.wavey.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.wavey.core.di.DatabaseBackendMode
import com.wavey.core.di.WaveyAppContainer
import com.wavey.core.social.InviteLinkParser
import com.wavey.ui.auth.WaveyAuthView
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.WaveyDebugLog
import com.wavey.ui.navigation.WaveyRootView
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Dependency Injection root connected to Wavey Supabase backend:
    // - Uses BuildConfig.SUPABASE_URL & BuildConfig.SUPABASE_PUBLISHABLE_KEY
    // - Gracefully falls back to offline seed data when offline
    private val container = WaveyAppContainer(
        mode = DatabaseBackendMode.Supabase(
            projectUrl = BuildConfig.SUPABASE_URL,
            anonKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
            isProduction = !BuildConfig.DEBUG,
        ),
    )

    private var pendingInviteToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WaveyDebugLog.isEnabled = BuildConfig.DEBUG
        enableEdgeToEdge()
        captureInviteDeepLink(intent)
        val explicitRoute = AppRoute.fromRaw(intent?.getStringExtra("route"))
        val initialRoute = explicitRoute ?: AppRoute.HOME
        val forceAuth = intent?.getStringExtra("screen") == "auth"
        val startUnlocked = explicitRoute != null && !forceAuth

        WaveyDebugLog.i(
            "Lifecycle",
            "MainActivity.onCreate route=${initialRoute.rawValue} startUnlocked=$startUnlocked debug=${BuildConfig.DEBUG} supabase=${BuildConfig.SUPABASE_URL}",
        )

        setContent {
            val scope = rememberCoroutineScope()
            var hasEnteredApp by remember {
                mutableStateOf(startUnlocked || container.authService.currentSession != null)
            }
            var authenticatedEmail by remember {
                mutableStateOf(container.authService.currentSession?.email)
            }

            MaterialTheme(colorScheme = darkColorScheme()) {
                if (!hasEnteredApp) {
                    WaveyAuthView(
                        authService = container.authService,
                        onAuthenticated = { session ->
                            authenticatedEmail = session.email
                            hasEnteredApp = true
                        },
                        onContinueAsGuest = {
                            authenticatedEmail = null
                            hasEnteredApp = true
                        },
                    )
                } else {
                    WaveyRootView(
                        container = container,
                        initialRoute = initialRoute,
                        signedInEmail = authenticatedEmail,
                        pendingInviteToken = pendingInviteToken,
                        onConsumePendingInviteToken = { pendingInviteToken = null },
                        onSignOut = {
                            scope.launch {
                                WaveyDebugLog.i("Auth", "Signing out from Supabase...")
                                container.authService.signOut()
                                authenticatedEmail = null
                                hasEnteredApp = false
                            }
                        },
                        onDeleteAccount = {
                            runCatching {
                                WaveyDebugLog.i("Auth", "Deleting account permanently via Supabase Edge Function...")
                                container.authService.deleteAccount()
                                authenticatedEmail = null
                                hasEnteredApp = false
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureInviteDeepLink(intent)
    }

    private fun captureInviteDeepLink(intent: Intent?) {
        val raw = intent?.dataString ?: return
        val extracted = InviteLinkParser.extractToken(raw) ?: return
        WaveyDebugLog.i("DeepLink", "Captured invite token from URI")
        pendingInviteToken = extracted
    }

    override fun onResume() {
        super.onResume()
        WaveyDebugLog.d("Lifecycle", "MainActivity.onResume")
    }

    override fun onStop() {
        super.onStop()
        WaveyDebugLog.d("Lifecycle", "MainActivity.onStop")
    }
}
