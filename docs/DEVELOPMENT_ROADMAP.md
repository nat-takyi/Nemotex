# NEMOTEX Development Roadmap

## 1. Rules

- One milestone at a time.
- No future feature is implied to exist by this document.
- The master specification is preserved as the source of truth.
- Each milestone ends with a reproducible build and explicit test evidence.
- Real-device features require real-device acceptance evidence.
- Mock or local demo behavior must be clearly labelled as non-production.
- No milestone may introduce paid infrastructure or API keys without approval.

## 2. Release grouping

### Initial release

Reproducible foundation, chat UI, Nearby Chat, online accounts and one-to-one messaging with defensible security and offline behavior.

### Later releases

Groups and media, privacy and safety, calls and communities, AI, avatars and pets.

### Experimental

Offline AI reply assistant and advanced custom 3D/avatar assets. They remain opt-in research tracks and are not release commitments.

## Phase 0 — Discovery and repository foundation

**Build**

- Validate Gradle, Android Gradle Plugin, Kotlin and JDK compatibility.
- Create the Android and build-logic structure.
- Add theme/design foundations but no fake feature screens.
- Preserve the master specification.
- Add README, contribution and issue templates.
- Add GitHub Actions for lint, tests and debug APK.
- Add baseline unit and build checks.
- Document minimum SDK and supported Android test matrix.
- Create architecture decision records.

**Files likely created or modified**

- `settings.gradle.kts`
- `build.gradle.kts`
- Gradle wrapper and Version Catalog
- `app/build.gradle.kts`
- `app/src/main/...`
- `docs/*.md`
- `.github/workflows/android.yml`
- `README.md`

**Approach**

Use a Gradle modularization pattern but keep modules limited until feature boundaries are proven.

**Risks/dependencies**

- Kotlin/AGP/Gradle incompatibility
- Missing Android SDK in GitHub Actions
- JDK mismatch
- Minimum SDK unresolved
- Logo asset absent
- Repository signing and protected branch policy

**Success/test**

- Clean checkout can build in GitHub Actions.
- A debug APK is uploaded only after success.
- Unit test and lint commands produce exact pass/fail results.
- No application credentials or signing secrets are committed.
- Docs contain no unsupported implementation claims.

**Exit**

User-approved Phase 0 plan and repeatable debug APK workflow.

## Phase 1 — UI foundation and local prototype

**Build**

- Splash and welcome UI
- Dark navy/coral/turquoise theme
- Chat list
- Conversation UI
- Local Room persistence
- Local/demo data clearly labelled
- Loading, empty, offline, error and retry states
- Top-level navigation proposal

**Dependencies**

Phase 0 complete; minimum SDK and logo decision approved.

**Success/test**

- Compose UI tests and navigation tests pass.
- Restart preserves local demo messages.
- Demo data is visibly not live.
- Font scaling, dark mode, back navigation and portrait screens are reviewed.
- No fake sent/delivered claims.

**Current implementation note**

Phase 1 local UI and Room persistence code and emulator tests are in progress on `phase-1/local-ui`. Test files are not evidence of passing tests; results must be recorded after execution.

**Exit**

The UI is navigable and persistent demo behavior is distinguishable from live messaging.

## Phase 2 — Nearby Chat proof of concept

**Build**

- Transport spike for Bluetooth and Wi-Fi Direct
- Matching-code pairing
- Explicit bilateral approval
- One-to-one text-only exchange
- Durable Room outbox
- Stable IDs
- Ack/deduplication
- Retry/backoff
- Process-death and reconnection handling

**Dependencies**

Target devices and Android versions; permission UX; transport spike; authenticated key agreement.

**Success/test**

The specification Section 5.3 acceptance test must pass on two physical supported phones with internet disabled and SMS not used. Test pairing denial, permissions, app restart, connection loss and duplicate delivery.

**Exit**

Documented two-device results and exact supported/unsupported device behavior. No Internet/SMS fallback.

## Phase 3 — Accounts and online one-to-one messaging

**Build**

- Account identifier and recovery decision
- Authentication and session management
- Backend API
- PostgreSQL durable message storage
- Realtime delivery
- Room reconciliation and outbox
- Block/mute/report entry points
- E2EE spike/implementation where approved

**Dependencies**

Approved backend, account, provider, recovery and E2EE decisions.

**Success/test**

- Two real accounts exchange and restore messages.
- Duplicate, restart and reconnect tests pass.
- Session revocation, authorization and rate-limit tests pass.
- E2EE claims require review and interoperability evidence.

**Exit**

Reliable one-to-one online messaging and honest delivery states.

## Phase 4 — Groups and media

**Build**

- Groups and roles
- Invitation, leaving, blocking and reporting
- Voice messages
- Photo and file sharing
- Transfer progress/retry
- Disappearing messages and warnings
- Translation controls

**Dependencies**

Online identity and membership, media storage, moderation and privacy decisions.

**Success/test**

- Permission matrix tests
- Low-storage/low-memory tests
- Interrupted upload/download tests
- Disappearing expiry tests and disclosure review
- Translation original/translatable state tests

**Exit**

Group and media flows pass real-device and failure/recovery tests.

## Phase 5 — Privacy and safety

**Build**

- App lock
- Invisible presence
- Typing/read receipt controls
- Private chats
- Discreet notifications
- Reporting and appeals
- SOS setup and activation
- Privacy disclosures and deletion/export

**Dependencies**

Account, moderation, notification, location and regional legal decisions.

**Success/test**

- Android biometric and fallback tests
- Recent-app snapshot and notification preview tests
- Abuse/moderation authorization tests
- SOS cancellation and no accidental activation tests
- Data export/deletion tests

**Exit**

Privacy/security review and abuse-case tests pass.

## Phase 6 — Calls and communities

**Build**

- Voice/video calls
- Signalling and call lifecycle
- Community structure and roles
- Discovery, private access and moderation
- Anti-spam/rate limiting

**Dependencies**

TURN/STUN provider/infra, backend, account and community policies.

**Success/test**

- Real-device calls across selected networks
- Permission/interrupt/reconnect tests
- Call and community authorization tests
- NAT traversal limitations documented

**Exit**

Operational readiness and real-network testing approved.

## Phase 7 — AI capabilities

**Build**

- AI assistant
- AI mentions
- Smart replies
- Caption assistant
- AI provider abstraction
- Consent/context controls
- Cost/disable controls

**Dependencies**

Approved provider, disclosure, context policy and backend gateway.

**Success/test**

- No private content sent without explicit consent
- Default context is minimised
- Generated content is clearly labelled
- Smart replies require user action
- Rate/cost and disable behavior tested

**Exit**

Data flows and costs documented; privacy review passed.

## Phase 8 — Avatars, pets and customisation

**Build**

- Stylized anime/3D avatar styles
- Basic built-in creator
- Multiple pets
- Multiple-pet display
- Optional advanced custom assets
- Strict format/resource validation

**Dependencies**

Stable app foundation, asset formats and 3D rendering decision.

**Success/test**

- Low-memory and malformed-asset tests
- Resource limit enforcement
- No paywall for basic identity expression
- Crash isolation for imported assets

**Exit**

Creator passes target-device stability and asset-validation tests.

## Phase 9 — Hardening and release

**Build**

- Full regression
- Security review
- Accessibility/performance review
- Crash reporting and monitoring
- Store readiness
- Signed protected release process
- Support and rollback

**Dependencies**

Legal/privacy/launch-region decisions and all approved in-scope features.

**Success/test**

- Clean build
- Automated suite
- Real-device regressions
- No unresolved critical/high defects
- Privacy disclosures and store listing complete
- Release APK reproducibility and key custody documented

**Exit**

Production readiness checklist approved.
