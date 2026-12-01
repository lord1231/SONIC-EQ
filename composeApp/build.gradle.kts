plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.application")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    androidTarget()
    jvm("desktop")

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.10.0")
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

android {
    namespace = "com.soniceq.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.soniceq.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 4
        versionName = "0.6.0"
    }
}

compose.desktop {
    application {
        mainClass = "com.soniceq.app.MainKt"
    }
}
