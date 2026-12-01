# Android cloud build

The workflow `.github/workflows/android-test-apk.yml` builds the Android test app with JDK 17, Gradle 8.9, Android platform 35, and D8.

Run it from GitHub Actions using **Build SONIC Android test APK** → **Run workflow**. On success, download the `SONIC-Audio-Test-debug-0.7.1` artifact and extract the APK.

The debug APK is for testing and is not a Play Store release. Install it on the target device and verify that the app opens and remains active.
