plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.wardhere.cloner"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.wardhere.cloner"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "3.0.0"
    }
}
