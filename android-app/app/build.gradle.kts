plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.eksperimen.stormrevolution"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.eksperimen.stormrevolution"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.2.0-multigame-diagnostics"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
