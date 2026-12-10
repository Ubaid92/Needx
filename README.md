# NeedX (Android, Kotlin, Jetpack Compose)

Phase 1 skeleton: Need Feed + Post Need, running on an in-memory repository
(no backend setup needed). Firebase comes in the next step.

## Build without Android Studio

1. Install JDK 17, Gradle 8.7 and the Android SDK command-line tools.
2. Install SDK parts:
   sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
   sdkmanager --licenses
3. Point Gradle at the SDK, either:
   export ANDROID_HOME=/path/to/android-sdk
   or create local.properties containing:  sdk.dir=/path/to/android-sdk
4. In this folder, generate the wrapper once:
   gradle wrapper --gradle-version 8.7
5. Build:
   ./gradlew assembleDebug
6. APK: app/build/outputs/apk/debug/app-debug.apk
   Install: adb install -r app/build/outputs/apk/debug/app-debug.apk

## Build online (no local setup)

Push this folder to a GitHub repository. The workflow in .github/workflows/build.yml
builds the debug APK automatically (Actions tab -> latest run -> Artifacts -> needx-debug-apk).
