package com.wavey.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.wavey.core.di.DatabaseBackendMode
import com.wavey.core.di.WaveyAppContainer
import com.wavey.ui.auth.WaveyAuthView
import com.wavey.ui.navigation.AppRoute
import com.wavey.ui.navigation.WaveyDebugLog
import com.wavey.ui.navigation.WaveyRootView

class MainActivity : ComponentActivity() {
    // Dependency Injection root connected to Friend-Wave Supabase backend:
    // - Uses BuildConfig.SUPABASE_URL & BuildConfig.SUPABASE_PUBLISHABLE_KEY (from local.properties or defaults)
    // - Gracefully falls back to offline seed data when unauthenticated or offline
    private val container = WaveyAppContainer(
        mode = DatabaseBackendMode.Supabase(
            projectUrl = BuildConfig.SUPABASE_URL,
            anonKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
            isProduction = !BuildConfig.DEBUG,
        ),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WaveyDebugLog.isEnabled = BuildConfig.DEBUG
        enableEdgeToEdge()
        val initialRoute = AppRoute.fromRaw(intent?.getStringExtra("route")) ?: AppRoute.HOME
        // Preview entry for the account flow: `adb shell am start -n com.wavey.app/.MainActivity --es screen auth`
        val showAuth = intent?.getStringExtra("screen") == "auth"
        WaveyDebugLog.i(
            "Lifecycle",
            "MainActivity.onCreate route=${initialRoute.rawValue} showAuth=$showAuth debug=${BuildConfig.DEBUG} supabase=${BuildConfig.SUPABASE_URL}",
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                if (showAuth) {
                    WaveyAuthView()
                } else {
                    WaveyRootView(
                        container = container,
                        initialRoute = initialRoute,
                    )
                }
            }
        }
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
