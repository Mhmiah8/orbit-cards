plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

android {
    namespace = "com.mhmiah8.orbitcards"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.mhmiah8.orbitcards"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

// PICO ships its own builds of these Compose libraries, so the standard ones would clash.
configurations.all {
    exclude("androidx.compose.ui", "ui")
    exclude("androidx.compose.ui", "ui-graphics")
    exclude("androidx.compose.ui", "ui-text")
    exclude("androidx.compose.foundation", "foundation")
}

dependencies {
    implementation(project(":core"))
    implementation(platform("com.pico.spatial:bom:6.3.4"))
    implementation("com.pico.spatial.core:core")
    implementation("com.pico.spatial.ui:foundation")
    implementation("com.pico.spatial.ui:platform")
    implementation("com.pico.spatial.ui:design")
    implementation("androidx.activity:activity-compose:1.10.1")
}
