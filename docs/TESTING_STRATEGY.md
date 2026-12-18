# NEMOTEX Testing Strategy

## 1. Testing principles

- Tests verify behavior, not screenshots.
- Offline and process-death behavior are first-class.
- Demo data is never presented as real functionality.
- Hardware features require real-device evidence.
- Security claims require code, review and test evidence.
- Every defect adds a focused regression test.
- A milestone is incomplete until its acceptance criteria are recorded and run.

## 2. Test layers

### Unit tests

Run on JVM:

- Message state transitions
- Stable ID generation
- Deduplication
- Retry/backoff
- Delivery state meaning
- Acknowledgement reconciliation
- Permission decision mapping
- Translation control state
- Disappearing expiry calculations
- Reporting input validation
- Input and MIME limits

### Room/integration tests

- Database migrations
- Conversation/message queries
- Outbox persistence
- App restart recovery
- Query pagination
- Index and foreign-key behavior
- Local Nearby records
- Privacy filter behavior

### Repository/API tests

- Authentication and session behavior
- Authorization failures
- Idempotency
- Duplicate receive
- Reconnect cursors
- Media transfer state
- Server/client reconciliation

### Compose/UI tests

- Navigation/back behavior
- Phase 1 welcome-to-chat-list-to-conversation navigation on emulator
- Local-only message labeling and save/reopen behavior
- Loading/empty/error/offline states
- Sending/sent/delivered/failed states
- Permission denied states
- Matching code confirmation
- Discrete notification and private-chat controls
- Font scaling and accessibility labels

### End-to-end tests

Where practical:

- Room persistence test that closes and reopens the database
- Compose UI navigation and local-message test on an Android emulator
- Two Android emulators for online flows
- Two physical devices for Nearby Chat
- API contract test
- Media interrupted transfer test
- Call real-network test
- Signout/account revocation test

Emulators are not accepted as proof of Nearby hardware behavior.

## 3. Security testing

Minimum tests for relevant milestones:

- TLS and certificate failures
- Token expiry/revocation
- No bearer token or private key in logs
- Authorization on every server resource
- Replay and duplicate requests
- Enumeration and rate limiting
- File MIME/size/path validation
- Notification preview exposure
- Recent-app snapshot exposure
- App lock bypass attempts
- Private-chat authorization and recovery
- Key verification and key rotation
- Lost-device behavior
- Backup restore behavior
- Report moderation authorization

E2EE must receive independent cryptographic review. Test vectors and protocol interoperability are required. Passing a UI test does not prove E2EE.

## 4. Nearby Chat acceptance matrix

Run Section 5.3 of the master specification with at least two supported physical Android phones.

For each device pair record:

- Android version
- OEM/model
- Network radio state
- Internet disabled
- SMS sent count
- Permissions granted
- App foreground/background state
- Result

Required scenarios:

1. Both enable Nearby Chat.
2. Discover and pair.
3. Enter matching code and approve.
4. Exchange text in both directions.
5. Revoke connection mid-send.
6. Reconnect and verify pending messages arrive once.
7. Send duplicate test packets and verify no duplicate message.
8. Restart app during pending send.
9. Reject pairing.
10. Deny permissions.
11. Test unsupported device/Android behavior.
12. Device sleep/reconnect.
13. Force stop behavior and report exact limitation.

The test result must explicitly state whether internet or SMS was used. It must not claim unsupported devices work.

## 5. Android lifecycle matrix

Test:

- App foreground
- App background
- Screen off
- Low memory
- Process death
- Activity recreation
- App force stop
- Battery optimization/background restrictions
- Network loss
- Airplane mode
- Permission revoke
- Storage full
- Media revoke
- Notification permission denied
- Inactivity lock
- Device reboot
- Account/session revocation

## 6. Performance and accessibility

Performance targets are to be validated and approved in Phase 0:

- Initial app frame and navigation responsiveness
- No full-resolution media loading for thumbnails
- Paginated long history
- Compose recomposition review
- Low-memory behavior
- Low-storage behavior
- Retry no hot-loop

Accessibility:

- Meaningful control labels
- 48dp or platform-appropriate touch targets
- Sufficient contrast
- TalkBack navigation
- System font scaling
- Error messages
- Permission explanation
- Back navigation

## 7. Cloud build tests

GitHub Actions should run:

1. Checkout
2. Setup JDK
3. Setup Android SDK
4. Gradle cache
5. Dependency verification
6. Format check
7. Lint
8. Unit tests
9. Assemble debug APK
10. Upload artifact after success

Workflow success is not device acceptance. APK tests must be manually documented on a phone.

## 8. Release gates

A feature is complete only when:

- Requirements are written
- States and errors are implemented
- Automated tests exist where practical
- Real-device tests exist where hardware is relevant
- Privacy/security review is complete
- Permissions and disclosures are correct
- Limitations are documented
- Clean build passes
- README/changelog are updated
- APK artifact exists if the milestone produces one

No critical or high severity defect may remain unresolved.

## 9. Evidence format

The implementation response for each milestone must report:

- Commands executed
- Exact pass/fail result
- Changed files
- Test device/Android version
- Known limitations
- Unresolved decisions
- Any simulated behavior that remains

No feature may be described as complete from screen or code existence alone.
