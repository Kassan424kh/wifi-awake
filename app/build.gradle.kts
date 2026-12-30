plugins {
    id("com.android.application")
}

android {
    namespace = "dev.kh1.wifiawake"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.kh1.wifiawake"
        minSdk = 34
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }

    buildTypes {
        release {
            // Signed with the build computer's own debug key, the same key as the test builds.
            // Android only installs an update over the old app when both have the same key.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}
