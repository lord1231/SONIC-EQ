plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.soniceq.audiotest"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.soniceq.audiotest"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.7.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    sourceSets {
        getByName("main") {
            java.setSrcDirs(listOf(
                "src/main/kotlin",
                "../composeApp/src/commonMain/kotlin/com/soniceq/dsp",
                "../composeApp/src/commonMain/kotlin/com/soniceq/audio",
                "../composeApp/src/commonMain/kotlin/com/soniceq/preset",
                "../composeApp/src/androidMain/kotlin/com/soniceq/audio"
            ))
        }
    }
}
