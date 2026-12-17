# Phase 0 Toolchain Decision

**Status:** Selected for the Phase 0 foundation; build verification is pending.

## Android API levels

- Minimum SDK: **API 26 (Android 8.0)**, selected by the user for Phase 0 on 2026-12-17.
- Compile/target SDK: **API 36**.

The minimum is the approved Phase 0 baseline, not a claim that the final supported-device range or launch-market coverage has been settled.

## Pinned toolchain

| Component | Version | Reason |
|---|---:|---|
| JDK | 17 | Required baseline for the selected Android Gradle Plugin; LTS and available on GitHub-hosted Ubuntu runners |
| Android Gradle Plugin | 8.13.2 | Stable 8.13 release line with Gradle 8.13 support |
| Gradle wrapper | 8.13 | Matches the AGP 8.13 minimum Gradle line |
| Kotlin | 2.2.21 | Stable Kotlin 2.2 release, used consistently by the Android and Compose compiler plugins |
| Compose compiler plugin | 2.2.21 | Must track the Kotlin compiler version |
| Compose BOM | 2025.10.00 | Pins a compatible Compose library family without separately versioning every Compose artifact |
| Activity Compose | 1.11.0 | Stable Android activity integration for Compose |
| JUnit | 4.13.2 | JVM unit-test runner; no paid or hosted test service |

These are conservative pinned versions, not a claim that each is the latest release. AGP 8.13 requires Gradle 8.13 and JDK 17; Kotlin's Compose compiler plugin must use the same version as Kotlin.

## Alternatives considered

- **AGP 9.x / Gradle 9.x / Kotlin 2.5.x:** newer, but higher compatibility uncertainty with this foundation and less need for the Compose-only starter. Not selected for this initial baseline.
- **Earlier AGP/Kotlin releases:** potentially wider compatibility but older compiler and Android tooling.
- **JDK 21+:** newer runtime, but unnecessary for the chosen AGP baseline and less conservative for Android builds.

## Cost and security

- Kotlin, Gradle, AGP, Compose, JUnit, and GitHub Actions workflow definitions are free/open-source.
- GitHub Actions availability and included minutes/artifact limits depend on the repository's GitHub plan; no paid runner or external build service is configured.
- The workflow builds an unsigned debug APK only; no signing keys, application credentials, or API keys are needed.
- Versions are pinned in the wrapper and Gradle Version Catalog. Android SDK packages are explicitly selected in CI.

## Verification limitation

The current execution environment has JDK 27 but no Gradle installation or Android SDK. Google Maven is not resolvable from this environment, so Android Gradle Plugin and AndroidX artifact resolution cannot be completed locally. The declared versions must be confirmed by the first GitHub Actions run after the branch is reviewed and pushed; no build success is claimed here.
