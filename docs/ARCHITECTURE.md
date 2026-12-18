# NEMOTEX Proposed Technical Architecture

## Status

This is the approved planning architecture. The Phase 0 Android foundation and Phase 1 local-only UI/Room prototype are now being implemented; see `FEATURE_TRACKER.md` for evidence-based status. No backend, encryption, account system, Nearby Chat transport, or production service is claimed by this document.

This document follows `NEMOTEX_Master_Development_Specification.txt`. It should be revised after the Phase 0 and transport technical spikes.

## 1. Design goals

1. Start with a reproducible Android foundation and a cloud-produced APK.
2. Build an offline-first client that is resilient to process death and network loss.
3. Keep UI, domain, transport, persistence, and product integrations replaceable.
4. Use honest delivery and connection states.
5. Use Android platform security and established cryptographic libraries.
6. Avoid paid or proprietary infrastructure until explicit approval.
7. Keep future backend, AI, call, media, and Nearby implementations independent.

## 2. Android application

### Recommended stack

- **Language:** Kotlin
- **UI:** Jetpack Compose with Material 3
- **State:** ViewModel, immutable UI state, Kotlin Coroutines and Flow
- **Navigation:** Jetpack Navigation 3 or the stable Navigation Compose version validated for the pinned Kotlin/AGP stack
- **Persistence:** Room for durable client state
- **Preferences:** DataStore; Android Keystore or an encrypted-room approach for secrets
- **Background work:** WorkManager for retryable maintenance only
- **Dependency injection:** Hilt only if module boundaries justify it; prefer a small manual service graph in early Phase 0/1
- **Build:** Gradle Kotlin DSL, Version Catalog, convention plugins, wrapper pinning

The exact dependency versions are **not approved by this document**. Phase 0 must run Gradle and Android compatibility checks in GitHub Actions before pinning final stable versions.

### Minimum Android version

**Recommendation:** API 26 / Android 8.0 Oreo as the planning baseline.

Advantages:

- Modern notification, background, security, and storage APIs.
- AndroidX compatibility is broad.
- Avoids carrying Android 5/6 compatibility debt.

Disadvantages:

- Excludes older devices.
- Wi-Fi Direct/Bluetooth behaviour still varies significantly even above API 26.

The target and minimum SDK remain unresolved product decisions until the team confirms the supported launch device range and real-device test matrix. Phase 0 must document the final decision before Android code is created.

### Module structure

```text
app/
build-logic/
core/
  common/
  database/
  design-system/
  network/
  notifications/
  permissions/
  security/
feature/
  auth/
  chats/
  nearby/
  groups/
  communities/
  media/
  calls/
  ai/
  safety/
  profile/
  avatar/
server/
  api/
  domain/
  infrastructure/
```

Server modules are not to be created during Phase 0 or 1. The Android repository may remain Android-only until the account and backend decisions are approved.

## 3. Presentation and domain boundaries

Each feature should follow:

```text
Compose UI -> ViewModel -> Feature Repository -> Data Sources
                                      |-> Room
                                      |-> Network
                                      |-> Nearby transport
                                      |-> Media transfer
                                      |-> Platform APIs
```

Repository interfaces must expose Flow and suspend operations. ViewModels must not directly manage Room, sockets, BLE, Wi-Fi Direct, cryptography, or Android permissions.

UI models should include explicit:

- Loading
- Empty
- Offline
- Sending
- Sent-to-server
- Delivered
- Read only when read receipt control permits it
- Failed
- Retrying
- Permission denied
- Unsupported-device

No UI may present mock, demo, or queued data as live or successfully delivered.

## 4. Offline-first data model

The client must persist the outbox before network or nearby transmission.

Core identifiers:

- `conversationId`
- `messageId` stable UUID/ULID
- `localSequence` for ordering
- `senderId`
- `recipientId` or `conversationId`
- `transportType`: ONLINE or NEARBY
- `contentType`
- `serverCreatedAt` and `localCreatedAt`
- `deliveryState`
- `retryCount`
- `nextAttemptAt`
- `lastFailureReason`

Delivery states must mean:

- `QUEUED`: durable in the local outbox.
- `SENDING`: a transmission attempt is active.
- `SENT_TO_SERVER`: server acknowledged the idempotent send.
- `DELIVERED`: a target delivery acknowledgement was received.
- `READ`: only where the privacy settings permit the receipt.
- `FAILED`: retries exhausted or permanent failure confirmed.
- `NEARBY_PENDING`, `NEARBY_SENT`, and `NEARBY_FAILED` may be transport-specific states that remain explicit.

The server/network and nearby transports must use idempotency keys. Duplicate packets and retries must not create duplicate messages. Reconciliation after restart must combine local state with server/device acknowledgements.

## 5. Secure local storage

### SQLite/Room

Room should store:

- Conversations and memberships
- Messages and message metadata
- Attachments and transfer state
- Stable message IDs
- Outbox records
- Nearby pairing metadata
- AI consent preferences
- Block/mute state
- SOS setup metadata and explicit event state

SQLCipher is an option but may be unnecessary for all data. It can protect database contents at rest if a key is managed through Android Keystore, but it is not a substitute for E2EE and can complicate migrations and free-build size.

### Android Keystore

Use Android Keystore for:

- Private identity/session keys
- Database or content encryption keys
- Key wrapping where required

Never store raw passwords, bearer tokens, private keys, or message bodies in shared preferences or logs.

### Backups

Backups are a separate design issue. Sensitive values should not be included in plain device backups. Restore behaviour must be tested before encrypted backups or E2EE device migration is enabled.

## 6. Nearby Chat

### Requirements

- One-to-one
- Text-only
- Internet and SMS not used
- Explicit enablement and bilateral approval
- Matching code confirmation
- Authenticated pairing
- Durable outbox
- Stable IDs
- Acknowledgements
- Bounded retry and deduplication
- Process-death and app-restart recovery

### Bluetooth versus Wi-Fi Direct

**Bluetooth Low Energy** is simpler for discovery and short text messages, but has throughput, OS discovery, permission, and background limitations.

**Wi-Fi Direct** can provide higher throughput and easier sockets, but discovery is fragmented, permission-heavy, and unreliable across OEMs, Android versions and background restrictions.

**Recommendation:** begin with a physical-device technical spike for both Bluetooth Classic/GATT and Wi-Fi Direct where practical. Use Wi-Fi Direct only if tests demonstrate a reliable socket lifecycle across the target devices. For a deliberately simple text-only PoC, BLE discovery plus a reliable paired connection should be considered first, unless Wi-Fi Direct proves more stable in the selected test matrix.

The final choice must be based on the target minimum Android version and at least two real device models. It must not be inferred from emulator behaviour.

### Pairing

Pairing must establish:

- A short matching code shown on both devices
- A stable long-term contact identity
- Ephemeral session identity
- Authenticated key agreement
- Explicit acceptance/rejection
- A session identifier

An implementation must use an established key-agreement primitive and transport encryption. A custom algorithm is prohibited.

### Transport guarantees

The system must distinguish:

- Local peer present
- Session established
- Message acknowledged
- Peer disconnected
- Peer unreachable
- Pending retry

Do not silently fall back to internet or SMS. Any future fallback requires explicit disclosure and consent.

## 7. Authentication and accounts

The account identifier is unresolved. Candidates:

- Email + magic link/password
- Phone number + SMS OTP
- Username + email/phone recovery
- Passkeys as a passwordless option

No account provider should receive unnecessary personal data. No SMS is used for Nearby Chat; a future account SMS OTP would be a separate online decision.

The planning recommendation is:

- Sign in with passkey or short-lived OIDC session where practical
- Email or phone as recovery based on user choice
- Signed session revocation
- Multi-device/session management
- Secure account deletion and recovery
- Contact discovery disabled unless explicitly approved

Third-party email/auth providers may offer a free tier, but their limits and region support must be documented before selection.

## 8. Backend recommendation

Do not select a vendor or begin hosted services in planning alone.

**Planning preference:** an open-source Kotlin/Spring Boot or NestJS service behind a self-hostable API, PostgreSQL, Redis, and S3-compatible object storage.

Recommended logical services:

- Identity and session
- Conversation and membership
- Message outbox/reconciliation
- Push notification dispatch
- Media metadata and signed upload/download
- Groups and communities
- Moderation and appeals
- AI gateway
- SOS and trusted contacts
- Calls/signalling

Alternatives:

| Option | Advantages | Disadvantages | Cost/security implication |
|---|---|---|---|
| Self-hosted PostgreSQL/Redis/MinIO | Open source, data control, portable | Operations, backups, TLS, availability | Local/free infrastructure, but operator responsibility |
| Managed PostgreSQL/Redis/object storage | Less operations | Vendor lock-in, usage charges | Approval and budgets needed |
| Supabase/Firebase | Fast setup, auth/realtime/storage | Limits, vendor coupling, policy and data residency | Free tier can change; check current terms |
| NestJS plus PostgreSQL | Familiar ecosystem, modular | Separate real-time, migration and deployment work | Open-source; hosting cost dominates |
| Spring Boot/Kotlin plus PostgreSQL | Strong type and ecosystem fit | JVM memory and operational footprint | Open-source; suitable for managed or small VPS |

The final backend is an unresolved consequential decision. It must be approved before online messaging implementation.

## 9. Real-time and synchronization

Use a WebSocket/SSE gateway only for delivery and presence. The durable state remains in PostgreSQL plus the Android Room database.

Server requirements:

- HTTPS/TLS
- Authenticated WebSocket/SSE
- Server-side authorization
- Idempotent message receive
- Stable IDs
- Pagination and reconnect cursors
- Duplicate protection
- Explicit server acknowledgement
- Outbound delivery receipts
- Bounded retry
- Rate limiting
- Audit-safe moderation access

Presence must be independent of message delivery state and must respect Stealth Mode.

## 10. End-to-end encryption

E2EE is a launch-relevant requirement for private messaging and calls but is not approved for claim until implemented and independently reviewed.

### Recommendation

Use a properly maintained, audited implementation such as libsignal or an equivalent established protocol with a formal security review.

Do not:

- Invent a cryptographic algorithm
- Implement AES modes, key exchange, or ratchets manually
- Depend only on TLS for E2EE
- Claim security before real interoperability testing

### Required design

- Identity keys
- Device/session keys
- Initial key agreement
- Double-ratchet or equivalent established protocol
- Prekeys and rotation
- Multi-device linking
- Group sender keys or audited equivalent
- Lost-device and recovery behaviour
- Key-verification UX
- Encrypted backup/recovery separately designed
- Notification plaintext and metadata minimization
- Reporting that does not falsely imply server-readable content

No custom cryptographic implementation is permitted.

## 11. Media

### Android

- Media picker for user-selected content
- MIME validation
- File size limits
- Image preview and resize/compression
- Chunked transfer where practical
- Resume metadata and cancellation
- Content URI security
- Cache and retention policy

### Storage

Use a signed or short-lived upload/download flow and S3-compatible object storage. The final provider must be approved. Local or self-hosted storage may be used for private pilots.

The client must never log media URLs, access tokens, or file contents.

## 12. Calls

Voice and video calls require separate phases:

- Signalling
- Push wake behavior
- ICE/STUN/TURN
- Permission prompts
- Call lifecycle
- Screen/offline/low-memory state
- Audio focus
- End-to-end call key management
- Real-device NAT testing

Planning recommendation: WebRTC with a later open-source SFU such as LiveKit if group or scalable calls are required. TURN infrastructure costs and public IP availability must be approved and documented before Phase 6.

No call feature is complete without real-device testing.

## 13. AI integration

Use a provider abstraction and server-side gateway so credentials never enter the Android app.

AI requirements:

- Explicit feature and context consent
- Visible AI-generated output
- User-editable smart replies and captions
- Provider/model and purpose disclosure
- Data minimization
- Disable control
- Rate and cost limits
- Audit log for enabled scopes
- No unrelated history by default
- No automatic sending
- No private conversation processing without explicit informed permission

Provider selection is unresolved. On-device and provider costs/limits must be compared before implementation.

## 14. Privacy and safety

### App lock

Use Android biometric/device credential APIs. Store only app configuration and encrypted private chat state. Never store raw biometrics. Support inactivity timeout and recent-app snapshot concealment.

### Stealth Mode

Implement independent presence, typing and read-receipt controls. Private chats require separate authentication and hidden ordinary-list behavior where feasible. Discreet notifications must explain Android-visible surface limitations.

### Emergency SOS

Location and contact access are only requested for setup or activation. Trusted contacts and event state must be visible to the user. The app must not imply emergency services were contacted without an actual supported integration.

## 15. Observability

Use privacy-safe diagnostics:

- Feature, version and build identifier
- Transport success/failure category
- Retry count
- Crash metadata
- Latency buckets
- Permission denial category
- No message bodies
- No tokens
- No media URLs
- No precise locations
- No biometric data

Crash reporting and telemetry require provider selection, consent, retention and deletion decisions.

## 16. GitHub cloud build

GitHub Actions should:

- Run on pull requests and approved pushes
- Set up pinned JDK and Android SDK
- Restore Gradle dependencies safely
- Run format, lint and unit tests
- Assemble debug APK
- Upload APK only after successful assembly
- Never print secrets
- Not perform release signing

Release signing belongs in a separately protected process. Android signing keys must never be committed.
