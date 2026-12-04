plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.ashraf.downloader"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ashraf.downloader"
        minSdk = 24
        targetSdk = 35
        versionCode = 420
        versionName = "4.2"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val youtubedlVer = "0.17.4" // أو 0.18.1 مع التأكد من وجود libc++_shared.so
    implementation("io.github.junkfood02.youtubedl-android:library:$youtubedlVer")
    implementation("io.github.junkfood02.youtubedl-android:ffmpeg:$youtubedlVer")
    implementation("io.github.junkfood02.youtubedl-android:aria2c:$youtubedlVer")

    // Jetpack Compose + Material 3
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("io.coil-kt:coil-compose:2.7.0") // لعرض الصور المصغرة للفيديو
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
