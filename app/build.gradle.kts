plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.wavey.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.wavey.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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
