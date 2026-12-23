plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ── Gemini API key ───────────────────────────────────────────────
// Read from local.properties (git-ignored) so the key never lands in
// source control. Copy local.properties.example → local.properties
// and fill it in. Users can also paste their own key in-app (AI
// Assistant → settings), which takes precedence over this build-time key.
// Parsed defensively: missing file / unreadable value → empty key.
val geminiKeyFile = rootProject.file("local.properties")
val geminiApiKey: String = runCatching {
    if (!geminiKeyFile.exists()) return@runCatching ""
    val props = java.util.Properties()
    geminiKeyFile.inputStream().use { props.load(it) }
    val raw = props.getProperty("gemini.api.key", "")
    raw.replace("\\", "\\\\").replace("\"", "\\\""")
}.getOrDefault("")

android {
    namespace = "com.udl.rafiqstudent"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.udl.rafiqstudent"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables {
            useSupportLibrary = true
        }
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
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

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    // Coroutines for the Gemini API client (network on Dispatchers.IO)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // QR Code encoder (pure Java, no network needed at runtime)
    implementation("com.google.zxing:core:3.5.3")
}
