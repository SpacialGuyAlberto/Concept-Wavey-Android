package com.wavey.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.wavey.core.di.DatabaseBackendMode
import com.wavey.core.di.WaveyAppContainer
import com.wavey.ui.viewmodels.AppRoute
import com.wavey.ui.views.WaveyRootView

class MainActivity : ComponentActivity() {
    // Dependency Injection root:
    // - Use DatabaseBackendMode.InMemory for instant offline previews/demos
    // - Use DatabaseBackendMode.LocalPostgres() to connect to local PostgreSQL via PostgREST (Database/docker-compose.yml)
    // - Use DatabaseBackendMode.Supabase(projectUrl, anonKey) when ready to switch to Supabase
    private val container = WaveyAppContainer(mode = DatabaseBackendMode.InMemory)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = AppRoute.fromRaw(intent?.getStringExtra("route")) ?: AppRoute.HOME
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                WaveyRootView(
                    container = container,
                    initialRoute = initialRoute,
                )
            }
        }
    }
}
