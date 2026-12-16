# Backend defect and risk register

The 16 December recovery brief identifies one resolved defect and nine original findings. RISK-09 is now split into resolved host isolation (09A) and open future phase support (09B). Priorities below are proposed triage priorities based on potential impact. P1 warrants early investigation and P2 needs clarification or resilience work. A risk is open until verified against an agreed requirement. References use the [case matrix](TEST_CASE_MATRIX.md). Planned checks have no execution credit. Source references refer to the backend working tree at the [checkpoint](TESTING_PROGRESS.md).

## AUTH-DEF-001 · Mandatory JWT issued-at claim validation

**Confirmed defect · P1 · RESOLVED at `ee727f0` · 11.21.3**

The default conversion path could infer an absent issued-at time from expiry. This could admit a token missing a mandatory claim. `config/JwtConfig.java` now checks the raw issued-at type before conversion and requires the decoded timestamp. Retain both checks. Verify missing, null and malformed timestamps at the decoder and through the HTTP filter, plus a valid control. Historical H3 passed JWT-05, JWT-07 and AUTH-09. Corrected run R3 passed all three again on 16 December 2026, including invalid timestamps through the security filter.

## Recovery findings

### RISK-01 · Storage deletion before database commit

**Suspected risk · P1 · OPEN · 11.21.11 and 11.21.13**

- **Evidence and impact.** `MediaFileService.purge` deletes the object before metadata flush, audit and transaction commit. A late rollback can leave metadata pointing to a missing object.
- **Verification.** Fail flush or commit after a successful fake deletion. Check the archived row, object availability and retry semantics.
- **Proposed resolution.** Persist pending deletion and run an idempotent worker after commit with retry tracking.
- **Regression.** Planned purge rollback and retry. JPA-03 only checks database rollback.

### RISK-02 · Email acceptance before database commit

**Suspected risk · P1 · OPEN · 11.21.8**

- **Evidence and impact.** `ContactService.reply` calls `mail.send` before saving and auditing the reply. Provider acceptance followed by rollback could cause duplicate mail on retry or a missing reply record.
- **Verification.** Accept through a mock, fail persistence, then retry and compare send counts with saved state.
- **Proposed resolution.** Commit a reply intent and dispatch from a durable outbox with deduplication and explicit delivery states.
- **Regression.** Planned accepted-reply rollback and replay.

### RISK-03 · Missing durable orphan reconciliation

**Design limitation · P1 · OPEN · 11.21.13**

- **Evidence and impact.** `MediaFileService` registers in-process rollback compensation around storage writes. Cleanup exceptions are logged. A crash or failed cleanup can leave untracked objects.
- **Verification.** Simulate interrupted storage writes and deletion failures using disposable storage. Check recovery after restart and protect live objects.
- **Proposed resolution.** Track upload intents durably and reconcile aged unreferenced objects with an auditable retry process.
- **Regression.** Planned orphan detection, safe retention and repeated reconciliation.

### RISK-04 · Published media reference availability

**Suspected risk · P1 · OPEN · 11.21.6 and 11.21.11**

- **Evidence and impact.** `MediaFileService.publicDownload` requires a current snapshot plus ready, public media. Purge checks live relational references. An archived or detached asset can leave a published JSON reference unavailable.
- **Verification.** Publish, detach in a draft, change visibility, archive and try a download before and after republishing.
- **Proposed resolution.** Define snapshot retention and emergency removal rules. Enforce them on archive and purge while preserving access controls.
- **Regression.** MED-03 covers field recognition. Published asset lifecycle remains planned.

### RISK-05 · Login lockout and existing session policy

**Missing requirement · P1 · OPEN · 11.21.3 and 11.21.15**

- **Evidence and impact.** `AuthService` checks lock expiry on login. Refresh checks account status and token state. `JwtConfig` checks active user, role and session. Existing sessions may continue through login lockout.
- **Verification.** Open a session before lockout and test access and refresh during and after the lock. Confirm the intended outcome with the owner.
- **Proposed resolution.** Document whether lockout affects login alone or also existing sessions, then align enforcement and tests.
- **Regression.** AUTH-03 and JWT-04 cover adjacent behavior. Combined policy check pending.

### RISK-06 · Contact reply status consistency

**Suspected risk · P2 · OPEN · 11.21.8 and 11.21.14**

- **Evidence and impact.** The general update path in `ContactService` can set REPLIED and a reply time separately from the send path. Reporting may conflate manual handling and provider acceptance.
- **Verification.** Compare direct status changes, manual replies, failed sends, retries and subsequent state reversals. Inspect timestamps and audit events.
- **Proposed resolution.** Specify allowed transitions and distinguish an external manual reply from a recorded delivery attempt.
- **Regression.** Planned reply state transition matrix.

### RISK-07 · Non-durable asynchronous email delivery

**Design limitation · P2 · OPEN · 11.21.8 and 11.21.10**

- **Evidence and impact.** `EmailNotifications.afterCommit` submits to an executor and logs submission or delivery failures. A crash, queue rejection or provider outage can lose an acknowledgement or recovery message.
- **Verification.** Simulate executor rejection, provider errors and restart after commit with a mock transport.
- **Proposed resolution.** Specify delivery guarantees by message type. Add durable scheduling, bounded retries, deduplication and failure reporting where required.
- **Regression.** AUTH-07 verifies a mock notification call. Durable delivery cases remain planned.

### RISK-08 · Stored settings without corresponding behavior

**Missing requirement · P2 · OPEN · 11.21.5, 11.21.8 and 11.21.15**

- **Evidence and impact.** `WebsiteSettingsServiceImpl.apply` persists remember-sessions and activity-notifications flags. `WebsiteSettingsResponse` returns them. Backend usage review found no corresponding session or activity delivery decision. Users may expect these controls to have an effect.
- **Verification.** Toggle each setting, inspect round trips, session expiry and emitted notifications, then confirm intended consumers.
- **Proposed resolution.** Define ownership and implement approved semantics or identify the fields as reserved.
- **Regression.** Planned settings-to-behavior checks.

### RISK-09A · Docker host-binding isolation

**Confirmed test infrastructure defect · P1 · RESOLVED in the working tree · 11.21.2 and 11.21.3**

- **Evidence and impact.** F2 used localhost JDBC but published PostgreSQL and Ryuk on wildcard interfaces. This violated the owner's local-only requirement. External reachability was not tested.
- **Correction.** The test helper and ServiceLoader descriptor enforce dynamic IPv4 loopback bindings before creation. PostgreSQL has a runtime binding check. Ryuk remains enabled.
- **Verification.** Inspect Docker's requested and effective mappings, reconcile every start with destruction and verify development resource inventories. Repeat when upgrading Testcontainers or adding services.
- **Regression.** [Corrected runs R2 and R3](FINAL_TEST_EXECUTION_REPORT.md#corrected-regression-baseline) verified all eleven publications and teardown. The monitor is separate from the automated method count.

### RISK-09B · Testing infrastructure extension for future phases

**Design limitation · P1 · OPEN · before 11.21.4 and through 11.21.17**

- **Evidence and impact.** `pom.xml` and `scripts/test-approved.ps1` register only 11.21.2 and 11.21.3 for guarded execution. New classes and methods need coordinated compiler and runner registration.
- **Verification.** For each authorized extension compare compiled classes, fresh report filenames, exact methods, dynamic loopback bindings and cleanup. Retain both manual exclusions.
- **Proposed resolution.** Extend the approved profiles and launcher together under future authorization. Keep existing protections for all additional services.
- **Regression.** R2 and R3 confirm the present allowlists only. No subsequent phase has been registered by this change.
