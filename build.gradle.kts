plugins { id("com.android.application") version "8.11.1" }
android {
    namespace = "com.example.pedaleo"
    compileSdk = 36
    defaultConfig { applicationId = "com.example.pedaleo"; minSdk = 27; targetSdk = 36; versionCode = 1; versionName = "1.0" }
}
dependencies { implementation("com.xcadey:xcadey-sdk:0.1.0-rc.3") }
