import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val supabaseUrl = (localProps.getProperty("SUPABASE_URL")
    ?: System.getenv("SUPABASE_URL")
    ?: "https://ggqgsqbwhichmfcatsra.supabase.co").trim()
val supabasePublishableKey = (localProps.getProperty("SUPABASE_PUBLISHABLE_KEY")
    ?: localProps.getProperty("SUPABASE_ANON_KEY")
    ?: System.getenv("SUPABASE_PUBLISHABLE_KEY")
    ?: "sb_publishable_hwiztYy0zefb4qLmaR8XDg_Ew3PcOZK").trim()
val mapsApiKey = (localProps.getProperty("MAPS_API_KEY")
    ?: localProps.getProperty("GOOGLE_MAPS_API_KEY")
    ?: System.getenv("GOOGLE_MAPS_API_KEY")
    ?: "").trim()

android {
    namespace = "com.wavey.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.wavey.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"$supabasePublishableKey\"")
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":wavey-core"))
    implementation(project(":wavey-ui"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
}

tasks.register<Exec>("runDebug") {
    group = "application"
    description = "Instala el APK debug y lanza MainActivity en el emulador o dispositivo conectado."
    dependsOn("installDebug")
    val adbExecutable = android.adbExecutable.absolutePath
    commandLine(adbExecutable, "shell", "am", "start", "-n", "com.wavey.app/.MainActivity")
}
