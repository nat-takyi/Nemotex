# NEMOTEX

Android-first messaging and social communication app. See the [master specification](docs/NEMOTEX_Master_Development_Specification.txt) and approved planning documents under [`docs/`](docs/).

## Phase 0 foundation

This repository currently contains the Android project foundation and brand theme only. Messaging, accounts, Nearby Chat, calls, AI, and other product features are not implemented.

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

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The debug build is not a signed release build.

## Build from an Android phone with GitHub Actions

No desktop computer or paid build service is required for the ordinary cloud-build workflow:

1. Push a branch or open a pull request targeting `main`; the Android workflow runs lint, JVM unit tests, and a debug APK build.
2. In GitHub's mobile app or website, open the repository's **Actions** tab and select **Android CI**.
3. Open a successful workflow run and download the **NEMOTEX debug APK** artifact.

The workflow can also be started manually using **Run workflow**. Artifacts are uploaded only after the lint, unit-test, and APK build steps succeed. A CI build does not replace physical-device testing.

## Current scope

The Phase 0 launcher is a static branded Compose foundation used to exercise the theme. It does not represent a welcome flow or any working communication feature.