plugins {
    id("com.android.application")
}

android {
    namespace = "com.juntosesmasfacil.app"
    compileSdk = 35

    defaultConfig {
        // New package ID avoids signature/package collision with the earlier test APK.
        applicationId = "com.juntosesmasfacil.app.v2"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.1"
    }
}
