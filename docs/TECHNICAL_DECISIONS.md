# NEMOTEX Technical Decisions

## Decision status

This document records planning recommendations only. Consequential choices remain unresolved until the user approves them and the relevant spike proves them.

## TD-01: Minimum Android version

### Alternatives

- API 23/Android 6
- API 26/Android 8
- API 28/Android 9
- API 31/Android 12

### Recommendation

Plan for API 26 as the baseline.

### Advantages

- Modern platform APIs and AndroidX support.
- Lower maintenance burden than Android 6-era compatibility.
- Sufficiently broad for a 2026 pilot in many markets.

### Disadvantages

- Excludes older low-cost devices.
- Nearby behavior may still require newer API permission branches.

### Costs

No service cost.

### Security implications

API 26 supports modern storage, encryption and notification APIs, but no Android API level is a substitute for secure design.

### Reason

The launch-device range is unresolved. Final baseline requires real target-device market data.

## TD-02: Android language/UI

### Alternatives

- Kotlin + Jetpack Compose
- Kotlin + XML Views
- Flutter
- React Native

### Recommendation

Kotlin and Jetpack Compose.

### Advantages

- Native Android APIs and lifecycle support
- Strong interoperability for Nearby, biometric, media and notification features
- Official Android tooling
- Maintainable modern UI

### Disadvantages

- Android-only
- AGP/Kotlin/Compose compatibility must be pinned and validated
- Migration cost if cross-platform is later added

### Costs

Open-source SDK and tooling. GitHub Actions and target Android SDK availability determine build cost.

### Security implications

Native APIs allow the least-privilege platform permission model and secure storage integration.

## TD-03: Build and Gradle policy

### Recommendation

Gradle Kotlin DSL, pinned Gradle/AGP/Kotlin versions, GitHub Actions and a committed Gradle wrapper.

### Alternatives

- Maven/other build tooling
- Unpinned current dependencies
- Local-only builds

### Cost

GitHub-hosted runner minutes may be limited by account/repository plan. No paid runner is proposed.

### Security implications

Pinning reduces supply-chain drift. Android signing keys must remain in protected GitHub secrets or an approved external secret store.

## TD-04: Local database

### Alternatives

- Room/SQLite
- SQLDelight
- Plain SQLite
- Encrypted on-disk formats

### Recommendation

Room over SQLite for typed entities, migrations and lifecycle integration.

### Advantages

- Android support and Flow integration
- Migrations and testability
- Established ecosystem

### Disadvantages

- Schema migrations
- Encryption is separate

### Costs

Open-source.

### Security implications

Room does not encrypt the database by default. Use Android Keystore and SQLCipher only after threat-modeling the data and evaluating migration complexity.

## TD-05: Backend

### Alternatives

- NestJS + PostgreSQL
- Kotlin/Spring Boot + PostgreSQL
- Supabase
- Firebase
- Self-hosted Ktor/custom API

### Recommendation

Defer a final decision until account, realtime, media and self-hosting requirements are approved. Planning preference is NestJS or Kotlin/Spring Boot plus PostgreSQL, Redis and S3-compatible storage.

### Advantages

- Open-source and portable
- Clear server authorization boundaries
- Explicit media and realtime design

### Disadvantages

- Operations and infrastructure responsibility
- Requires a VPS or managed database/storage
- Larger initial implementation

### Costs

Free self-hosted pilot is possible only with a machine/operator and reliable network. Managed free tiers may change and have quotas.

### Security implications

Server-side authorization, rate limiting, TLS and secret management are mandatory regardless of option.

## TD-06: Nearby Chat transport

### Alternatives

- Wi-Fi Direct
- Bluetooth Classic
- Bluetooth Low Energy
- Nearby Connections
- Multicast LAN

### Recommendation

Run a real-device spike before coding. The MVP planning preference is BLE for discovery/pairing and a small socket/stream implementation if stable tests support it, or Wi-Fi Direct for a direct socket if it proves superior on the target devices.

### Advantages/disadvantages

BLE:

- Lower power and discovery fit
- Lower text throughput than Wi-Fi, but sufficient
- Permission/version fragmentation

Wi-Fi Direct:

- Faster socket throughput
- OEM and permission fragmentation
- Group and lifecycle complexity

Nearby Connections:

- Android-supported high-level APIs
- Google Play-dependent availability/lifecycle constraints must be checked
- May not satisfy all offline/service-free interpretation

### Costs

No paid service. Physical devices and test time required.

### Security implications

Authenticated matching code plus established key agreement and transport encryption are mandatory. App restart, replay and duplicate handling must be tested.

## TD-07: Offline synchronization

### Alternatives

- Polling
- SSE
- WebSocket
- Push-triggered reconciliation

### Recommendation

WebSocket/SSE for realtime notification plus idempotent REST reconciliation. Room remains the source of truth for visible local state.

### Advantages

- Transport abstraction
- Reconcilable delivery state
- Low duplicate risk

### Disadvantages

- Reconnect state machines
- Push reliability still limited

### Costs

Open-source protocol and self-hostable gateway. Managed realtime services may cost at scale.

### Security implications

Server authorization and acknowledgement semantics are mandatory. Delivery receipts must respect privacy settings.

## TD-08: E2EE

### Alternatives

- libsignal/Signal protocol implementation
- Matrix Olm/Megolm
- Custom protocol
- TLS only

### Recommendation

Use a maintained audited libsignal or equivalent implementation, with independent review.

### Advantages

- Established protocol, group/session design and maintained security updates
- Avoids custom cryptography

### Disadvantages

- Key lifecycle and multi-device complexity
- Library maintenance/size
- Backend cannot moderate plaintext

### Costs

Library may be open source, but security review may require external paid expertise.

### Security implications

No feature may claim E2EE before implementation and independent review. E2EE implementation must cover key verification, rotation, recovery and notifications.

## TD-09: Authentication and recovery

### Alternatives

- Email/password
- Email magic link/passkey
- Phone OTP
- Username/password
- Social login

### Recommendation

Defer final account ID. Plan for passkey/magic link or OIDC, with explicit email/phone recovery and session revocation.

### Costs

OTP/SMS and OIDC providers may be paid outside a free tier.

### Security implications

Phone reuse/SIM swap, account enumeration, session theft and recovery abuse need explicit controls. Raw passwords must never be logged or stored.

## TD-10: Media storage

### Alternatives

- S3-compatible storage
- MinIO
- Managed cloud storage
- User-only local storage

### Recommendation

S3-compatible interface, with MinIO or approved managed storage selected later.

### Advantages

- Portable
- Signed-object support
- Standard lifecycle/retention patterns

### Disadvantages

- CORS, signatures and lifecycle complexity
- Egress/storage cost

### Costs

Requires explicit storage and egress budget.

### Security implications

Validate MIME/type/size, virus/content moderation policy, object authorization and short-lived URLs.

## TD-11: Push notifications

### Alternatives

- Firebase Cloud Messaging
- UnifiedPush
- Polling
- Provider abstraction

### Recommendation

Abstract notification provider; evaluate FCM and self-hosted/UnifiedPush options for launch region and privacy.

### Costs

FCM has potential free usage; terms/current limits must be checked. UnifiedPush depends on distributor availability.

### Security implications

Notifications must not expose plaintext or sensitive metadata. Background reliability is not guaranteed.

## TD-12: Calls

### Alternatives

- WebRTC + LiveKit
- WebRTC + Janus
- Managed P2P/managed SFU
- No call support

### Recommendation

WebRTC plus open-source LiveKit or Janus only after real-time backend decisions.

### Costs

TURN/STUN, bandwidth and hosted orchestration may be substantial.

### Security implications

Signalling authorization, call keying and NAT traversal are mandatory. No call claim before real-device tests.

## TD-13: AI provider

### Alternatives

- Managed hosted LLM
- Open-source provider
- On-device model
- Hybrid

### Recommendation

Provider abstraction; no private content sent by default. Select only after consent, cost and region review.

### Costs

Hosted inference cost and free-tier limits can dominate. On-device model size, hardware and battery may be limiting.

### Security implications

Explicit consent, purpose, retention and disable controls. Avoid unrelated history and credential exposure.

## TD-14: Cloud build/artifacts

### Alternatives

- GitHub Actions + JDK/SDK
- Bitrise/CircleCI
- Local phone build
- Gradle build in a cloud IDE

### Recommendation

GitHub Actions with hosted Android SDK setup and unsigned debug APK artifacts.

### Advantages

- Mobile-friendly download
- Reproducible PR checks
- No desktop dependency

### Disadvantages

- Free runner minutes/storage limits
- Emulator tests may not cover hardware
- APK is not a real-device security proof

### Security implications

No secrets in workflow logs or source. Release signing is separate and protected.
