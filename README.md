# NEMOTEX

Android-first messaging and social communication app. See the [master specification](docs/NEMOTEX_Master_Development_Specification.txt) and approved planning documents under [`docs/`](docs/).

## Current prototype scope

The current milestone is a local-only UI prototype with Room-backed demo conversations. Text entered in a demo conversation is stored on this device only and is not delivered to anyone. Accounts, online messaging, Nearby Chat, calls, AI, and other product features are not implemented.

## Build requirements

- JDK 17
- Android SDK platform 36 and Build Tools 36.0.0
- Android minimum SDK: API 26 (Android 8.0)

The Gradle wrapper pins the Gradle distribution. Kotlin, Android Gradle Plugin, Compose compiler, and library versions are pinned in `gradle/libs.versions.toml`.

## Build and test locally

From a checkout with the Android SDK installed:

```sh
./gradlew lintDebug testDebugUnitTest assembleDebug
```

For Compose UI and database-reopen instrumentation tests, start an Android emulator or connect a device and run:

```sh
./gradlew connectedDebugAndroidTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The debug build is not a signed release build.

## Build from an Android phone with GitHub Actions

No desktop computer or paid build service is required for the ordinary cloud-build workflow:

1. Push a branch or open a pull request targeting `main`; the Android workflow runs lint, JVM unit tests, emulator UI/persistence tests, and a debug APK build.
2. In GitHub's mobile app or website, open the repository's **Actions** tab and select **Android CI**.
3. Open a successful workflow run and download the **NEMOTEX debug APK** artifact.

The workflow can also be started manually using **Run workflow**. Artifacts are uploaded only after lint, JVM unit tests, emulator tests, and APK assembly succeed. CI does not replace physical-device testing.

The home flow, demo contacts, and example messages are explicitly local prototype data. The demo does not represent a working communication feature.