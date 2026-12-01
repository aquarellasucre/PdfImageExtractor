plugins {

    id("com.android.application")

    id("org.jetbrains.kotlin.android")

    id("org.jetbrains.kotlin.plugin.compose")

}
android {

    namespace = "com.pdfextractor.app"

    compileSdk = 36

    defaultConfig {

        applicationId = "com.pdfextractor.app"

        minSdk = 26

        targetSdk = 36

        versionCode = 1

        versionName = "1.0"

    }

    buildFeatures {

        compose = true

    }

    composeOptions {

        kotlinCompilerExtensionVersion = "1.5.15"

    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17

    }

    kotlinOptions {

        jvmTarget = "17"

    }
}
dependencies {

    implementation(
        "androidx.core:core-ktx:1.15.0"
    )

    implementation(
        "androidx.activity:activity-compose:1.10.1"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.8.7"
    )

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7"
    )

    implementation(
        "androidx.navigation:navigation-compose:2.8.5"
    )

    implementation(
        "androidx.compose.ui:ui:1.7.8"
    )

    implementation(
        "androidx.compose.material3:material3:1.3.1"
    )

    implementation(
        "androidx.compose.ui:ui-tooling-preview:1.7.8"
    )

    debugImplementation(
        "androidx.compose.ui:ui-tooling:1.7.8"
    )

    implementation(
        "io.coil-kt:coil-compose:2.7.0"
    )

    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1"
    )

    // MuPDF
    implementation(
        "com.artifex.mupdf:viewer:1.24.11"
    )

}
