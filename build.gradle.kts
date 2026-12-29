plugins { id("com.android.application") version "8.11.1" }

val releaseKeystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH").orNull
val buildVersionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1

android {
    namespace = "com.example.pedaleo"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.cgasper79.xcadey.cadencia"
        minSdk = 27
        targetSdk = 36
        versionCode = buildVersionCode
        versionName = "1.0.0"
    }
    if (releaseKeystorePath != null) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
}
dependencies { implementation("com.xcadey:xcadey-sdk:0.1.0-rc.3") }
