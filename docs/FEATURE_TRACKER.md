# NEMOTEX Feature Tracker

Status values:

- **Not started** — no implementation.
- **Phase planned** — included in a milestone but not implemented.
- **Prototype** — only demonstrative or local behavior.
- **Implemented** — code and automated tests exist.
- **Verified** — implementation plus required real-device/security evidence exists.

No row below is implemented unless the status is literally `Implemented` or `Verified` after future evidence.

`Prototype` describes local/demo-only behavior and does not imply tests passed or production readiness. Phase 1 automated checks are authored but execution remains pending unless recorded below.

## Initial release

| Feature | Phase | Status | Acceptance criteria |
|---|---:|---|---|
| Android Kotlin/Compose foundation | 0 | Verified | Clean cloud build; pinned toolchain; theme foundation (CI and user device smoke test completed) |
| GitHub Actions debug APK | 0 | Verified | PR/push checks; tests/lint; successful debug artifact (successful run for Phase 0 head) |
| README and repository setup | 0 | Verified | Setup, build and APK download instructions |
| Master brand/reference preserved | 0 | Phase planned | Navy/coral/turquoise; supplied logo used if supplied; no replacement |
| Welcome/splash | 1 | Prototype | Welcome and local-demo navigation; automated emulator UI test authored, run pending |
| Chat list | 1 | Prototype | Empty/loading/error/retry states; local demo labeling; UI test authored, run pending |
| One-to-one conversation UI | 1 | Prototype | Local-only input and explicit not-delivered status; UI test authored, run pending |
| Local Room prototype persistence | 1 | Prototype | Demo seed and local messages use Room; database-reopen test authored, run pending |
| Nearby transport spike | 2 | Phase planned | Bluetooth and Wi-Fi Direct real-device data |
| Nearby pairing code | 2 | Phase planned | Bilateral approval and no accidental pairing |
| Nearby one-to-one text | 2 | Phase planned | Internet off, SMS absent, exchange in both directions |
| Nearby durable outbox | 2 | Phase planned | Process restart and reconnection preserve eligible pending messages |
| Nearby ack/deduplication | 2 | Phase planned | Pending messages arrive exactly once |
| Nearby failure states | 2 | Phase planned | Pending/sending/sent/failed/retry visible |
| Nearby lifecycle limitations | 2 | Phase planned | Permissions, background and unsupported behavior documented |
| Account sign-up/sign-in/recovery | 3 | Phase planned | Approved identifier and recovery flow; secure session |
| Session management/revocation | 3 | Phase planned | Expiry, logout, revocation and multi-device behavior |
| Online one-to-one chat | 3 | Phase planned | Two real accounts exchange and restore messages |
| Offline message outbox | 3 | Phase planned | Durable queue and reconcile after reconnect |
| Stable message IDs/idempotency | 3 | Phase planned | Retries/app restarts do not duplicate |
| Block/mute | 3 | Phase planned | UI and server authorization; clear behavior |
| Basic report entry | 3 | Phase planned | Account/message/group/community report options |
| Private-message E2EE | 3+ | Phase planned; not claimable | Audited protocol, key lifecycle and independent review |

## Later releases

| Feature | Phase | Status | Acceptance criteria |
|---|---:|---|---|
| Group chats | 4 | Phase planned | Membership, roles, invitations, leave, block/report |
| Group permissions | 4 | Phase planned | Server-enforced role boundaries |
| Voice messages | 4 | Phase planned | Record, preview, cancel, send, playback, retry |
| Photo sharing | 4 | Phase planned | Preview, progress, MIME/size policy, upload retry |
| File sharing | 4 | Phase planned | File details, limits, resume/retry and validation |
| Disappearing messages | 4 | Phase planned | Clear expiry, visible indicator and limitations disclosure |
| Automatic translation | 4 | Phase planned | User control, label, original preserved |
| Conversation/message search | 4/3 | Phase planned | Pagination, privacy and performance criteria |
| App lock | 5 | Phase planned | Platform auth; secure fallback; inactivity; snapshot protection |
| Invisible presence | 5 | Phase planned | Independent status control; no falsified delivery |
| Hidden typing/read controls | 5 | Phase planned | Independent settings where supported |
| Private locked chats | 5 | Phase planned | Platform authentication; hidden previews; recovery behavior |
| Discreet notification UI | 5 | Phase planned | Sensitive content hidden; Android limitations disclosed |
| Full reporting workflow | 5 | Phase planned | Confirmation/reference/moderation states/appeal |
| Moderation access controls | 5 | Phase planned | Authorized roles only; audit and retention policy |
| Emergency SOS setup | 5 | Phase planned | Trusted contacts, consent, location disclosure, cancellation |
| Emergency SOS activation | 5 | Phase planned | Clear result; no false emergency-service claim |
| Data export/deletion | 5/9 | Phase planned | User rights, legal retention and deletion evidence |
| Voice calls | 6 | Phase planned | Signalling, lifecycle, permissions and real-device tests |
| Video calls | 6 | Phase planned | Signalling, lifecycle, permissions and real-device tests |
| Call E2EE/keying | 6 | Phase planned | Reviewed protocol and real interoperability |
| Communities | 6 | Phase planned | Owners/admin/mod/member/bans/appeal/discovery controls |
| Community private access | 6 | Phase planned | Server authorization and private-content isolation |
| Anti-spam/rate limiting | 6 | Phase planned | Auth/discovery/message/upload/call abuse controls |
| AI assistant | 7 | Phase planned | Labelled, consent, context control and provider abstraction |
| AI mentions | 7 | Phase planned | Explicit invocation, visible response, member settings |
| Smart replies | 7 | Phase planned | Optional/editable/no automatic send |
| Caption assistant | 7 | Phase planned | Review before posting; consent before external upload |
| AI disable/cost controls | 7 | Phase planned | Disable, rate limits and cost logs |
| Built-in anime avatar creator | 8 | Phase planned | Accessible basic controls and ordinary asset limits |
| Built-in 3D avatar styles | 8 | Phase planned | Stable target-device rendering |
| Multiple pets | 8 | Phase planned | Multiple records and display management |
| Advanced custom assets | 8 | Phase planned | Strict formats, limits, validation and isolation |
| Accessibility/performance hardening | 9 | Phase planned | Scaling, contrast, touch targets, memory/storage tests |
| Release signing process | 9 | Phase planned | Protected signing; key custody; no committed key |
| Store/support/rollback | 9 | Phase planned | Listing, support, release notes and rollback evidence |

## Experimental features

| Feature | Phase | Status | Acceptance criteria |
|---|---:|---|---|
| Offline AI reply assistant | Future | Experimental/unapproved | Opt-in scopes, disclosed replies, pause/review/audit, no impersonation |
| Mesh Nearby relaying | Future | Experimental/unapproved | Explicit approval; security/lifecycle research; not in Nearby MVP |
| Automatic internet/SMS Nearby fallback | Never by default | Experimental/unapproved | Must be separately disclosed and approved |

## Cross-cutting requirements

| Requirement | Phase | Status | Acceptance criteria |
|---|---:|---|---|
| HTTPS/TLS | 3+ | Phase planned | Valid transport and no plaintext network logging |
| Secure token storage | 3+ | Phase planned | Android secure storage; logs omit secrets |
| Authorization on server | 3+ | Phase planned | Unauthorized server requests fail |
| Replay/duplicate protection | 2/3+ | Phase planned | Stable IDs and idempotent operations |
| Privacy-safe telemetry | 0/9 | Phase planned | No message bodies/tokens/location/media URL |
| Account deletion/data export | 5/9 | Phase planned | Legal and operational workflow verified |
| Backup behavior | 5/9 | Phase planned | Secrets not plain in backup; restore tested |
| Legal/privacy launch review | 9 | Phase planned | Ghana/target-region review completed |

