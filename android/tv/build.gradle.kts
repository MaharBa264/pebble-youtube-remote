plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ar.com.maharba.vozaltv.tv"
    compileSdk = 36
    defaultConfig {
        applicationId = "ar.com.maharba.vozaltv.tv"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
kotlin { jvmToolchain(11) }
dependencies { implementation("androidx.core:core-ktx:1.17.0") }

