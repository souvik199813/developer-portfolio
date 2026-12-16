# Backend test case matrix

Each row represents one automated method. H1 is the earlier standalone unit evidence, H2 and H3 are the historical guarded suites. F2 is the first recovery run before the binding correction. Its functional results passed but isolation failed. F3 was held. R2 and R3 are the accepted runs after correction. The numbers 1, 2 and 3 correspond to 11.21.1 through 11.21.3. A dash means outside that run's scope. PASS means the XML reports the method completed with all assertions satisfied. R2 and R3 passed independent Docker binding and teardown checks.

Priorities are proposed for triage. P1 covers security, data integrity and unsafe input. P2 covers other functional checks. Class names below use the package prefix `com.souvik.portfolio_backend.`. Each group names the module, owning phase, test class, automation type and evidence file shared by its rows. Resolve filenames against the [execution report](FINAL_TEST_EXECUTION_REPORT.md) directories and timestamps. Historical entries are a transcription taken before clean builds.

**34 distinct cases** = 9 unit cases + 9 database cases + 16 authentication cases. The 18 methods in H2/F2/R2 are included in the 34-method suite. Count each case once in the inventory.

## TOK · Token helpers · 11.21.1

`security.TokenSecretsTests` · Automated unit · `surefire-reports/TEST-com.souvik.portfolio_backend.security.TokenSecretsTests.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| TOK-01 | `randomTokensHaveExpectedFormat` | Generate two random tokens | First matches the 43-character URL-safe format and the values differ | P1 | PASS | PASS | PASS | PASS | PASS | PASS |
| TOK-02 | `hashMatchesKnownSha256` | Hash a known input | Digest matches the SHA-256 reference | P1 | PASS | PASS | PASS | PASS | PASS | PASS |
| TOK-03 | `bcryptByteLimitNotCharacterLimit` | Check ASCII and multibyte boundaries | Accept 72 bytes and reject a shorter string exceeding 72 bytes | P1 | PASS | PASS | PASS | PASS | PASS | PASS |

## TPL · HTML email templates · 11.21.1

`service.EmailTemplateTests` · Automated unit · `surefire-reports/TEST-com.souvik.portfolio_backend.service.EmailTemplateTests.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| TPL-01 | `visitorTextIsEscapedAndNotReinterpreted` | Render markup and placeholder-like visitor input | Escape markup and preserve literal placeholder text | P1 | PASS | PASS | PASS | PASS | PASS | PASS |
| TPL-02 | `rejectsNonHttpResetLink` | Supply a non-HTTP reset URL | Reject it before rendering | P1 | PASS | PASS | PASS | PASS | PASS | PASS |
| TPL-03 | `allTemplatesRender` | Render every email template | Leave no unresolved placeholders | P2 | PASS | PASS | PASS | PASS | PASS | PASS |

## MED · Media validation · 11.21.1

`service.MediaFileValidationTests` · Automated unit · `surefire-reports/TEST-com.souvik.portfolio_backend.service.MediaFileValidationTests.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| MED-01 | `rejectsDisguisedFile` | Upload non-image bytes labelled PNG | Reject the disguised upload | P1 | PASS | PASS | PASS | PASS | PASS | PASS |
| MED-02 | `validImageIsDecodedAndReencoded` | Process a valid 12 × 8 PNG | Report matching dimensions and MIME type | P2 | PASS | PASS | PASS | PASS | PASS | PASS |
| MED-03 | `publicAccessOnlyRecognizesActualMediaFields` | Compare a headline, profile image and resume document | Recognize only the correct media fields for each mode | P1 | PASS | PASS | PASS | PASS | PASS | PASS |

## FLY · Flyway · 11.21.2

`integration.FlywayMigrationIT` · Automated integration · `failsafe-reports/TEST-com.souvik.portfolio_backend.integration.FlywayMigrationIT.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| FLY-01 | `freshDatabaseMatchesMigrationContract` | Migrate an empty PostgreSQL 18.7 database | Validate 18 migrations, checksums, 30 application tables, constraints and seeds | P1 | — | PASS | PASS | PASS | PASS | PASS |
| FLY-02 | `upgradesFromV17WithoutChangingSeedData` | Upgrade seeded V17 to V18 | Apply one migration and retain the seed snapshot | P1 | — | PASS | PASS | PASS | PASS | PASS |
| FLY-03 | `invalidMigrationReportsFailureAndRollsBack` | Run synthetic failing V19 | Report duplicate-key failure, roll back probe and validate V18 | P1 | — | PASS | PASS | PASS | PASS | PASS |

## JPA · JPA repositories · 11.21.2

`repository.PostgresPersistenceIT` · Automated integration · `failsafe-reports/TEST-com.souvik.portfolio_backend.repository.PostgresPersistenceIT.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| JPA-01 | `commitsRepositoryLifecycleWithAuditingAndQueries` | Commit profile creation, queries, edits and deletion | Preserve audit and paging semantics, increment version and remove rows | P2 | — | PASS | PASS | PASS | PASS | PASS |
| JPA-02 | `loadsLazyRelationshipsAndRoundTripsJsonb` | Read a lazy parent and published JSONB | Load on demand, preserve payload and restrict parent deletion | P2 | — | PASS | PASS | PASS | PASS | PASS |
| JPA-03 | `rollsBackApplicationAndConstraintFailures` | Raise application and SQL errors | Discard failed writes and preserve independent commit | P1 | — | PASS | PASS | PASS | PASS | PASS |
| JPA-04 | `rejectsStaleUpdatesAndIncrementsVersion` | Race a stale update against committed state | Reject stale write and retain winner with one version increment | P1 | — | PASS | PASS | PASS | PASS | PASS |
| JPA-05 | `enforcesRelationshipsAndCompositeKeys` | Exercise foreign keys and rate-limit keys | Enforce relationships, cascades and composite uniqueness | P1 | — | PASS | PASS | PASS | PASS | PASS |
| JPA-06 | `advisoryLockIsExclusiveUntilTransactionEnds` | Compete for a transaction advisory lock | Deny second transaction until release, then allow acquisition | P1 | — | PASS | PASS | PASS | PASS | PASS |

## JWT · JWT decoder · 11.21.3

`security.JwtValidationUnitTest` · Automated unit · `surefire-reports/TEST-com.souvik.portfolio_backend.security.JwtValidationUnitTest.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| JWT-01 | `issuesAndDecodesExpectedClaims` | Issue and decode an access JWT | Match algorithm, identity, issuer, audience, session, role and timestamps | P1 | — | — | PASS | — | — | PASS |
| JWT-02 | `capsAccessExpiryAtSessionEnd` | Issue near session expiry | Cap access expiry at the session boundary | P1 | — | — | PASS | — | — | PASS |
| JWT-03 | `rejectsInvalidAndExpiredAccessTokens` | Present invalid or expired access tokens | Decoder rejects invalid input and expired grants | P1 | — | — | PASS | — | — | PASS |
| JWT-04 | `requiresActiveAccountAndSession` | Change account or session validity | Reject access without a matching active account and live session | P1 | — | — | PASS | — | — | PASS |
| JWT-05 | `rejectsIncorrectOrMissingClaims` | Alter or omit required claims including iat | Reject invalid values and missing required claims | P1 | — | — | PASS | — | — | PASS |
| JWT-06 | `rejectsUnsignedUnsupportedAndCorruptedTokens` | Submit unsigned, unsupported or corrupted JWTs | Reject each integrity fixture | P1 | — | — | PASS | — | — | PASS |
| JWT-07 | `rejectsNullAndMalformedIssuedAt` | Sign null and malformed iat fixtures | Reject both during decoding | P1 | — | — | PASS | — | — | PASS |

## AUTH · Authentication API · 11.21.3

`security.AuthenticationIT` · Automated integration · `failsafe-reports/TEST-com.souvik.portfolio_backend.security.AuthenticationIT.xml`

| ID | Test method | Scenario | Expected result | Priority | Historical H1 | H2 | H3 | Initial F2 | Fresh R2 | Fresh R3 |
|---|---|---|---|---|---|---|---|---|---|---|
| AUTH-01 | `logsInAndStoresOnlyRefreshDigest` | Log in with mixed-case address | Issue the expected session and persist only a refresh digest | P1 | — | — | PASS | — | — | PASS |
| AUTH-02 | `rejectsInvalidCredentialsAndBodies` | Try invalid logins and malformed requests | Deny credentials and return appropriate validation or media errors | P1 | — | — | PASS | — | — | PASS |
| AUTH-03 | `locksAccountAndPersistsConcurrentFailures` | Submit concurrent and repeated failed logins | Persist failures, block login during lock and allow recovery after expiry | P1 | — | — | PASS | — | — | PASS |
| AUTH-04 | `rotatesRefreshTokensAndRetainsAbsoluteExpiry` | Refresh an active session | Rotate the refresh value without extending absolute expiry | P1 | — | — | PASS | — | — | PASS |
| AUTH-05 | `revokesFamilyAfterReuseAndConcurrentRotation` | Replay or concurrently rotate a refresh value | Revoke the affected family on reuse | P1 | — | — | PASS | — | — | PASS |
| AUTH-06 | `logsOutIdempotentlyAndRevokesAccess` | Log out repeatedly | Remain idempotent and reject revoked access | P1 | — | — | PASS | — | — | PASS |
| AUTH-07 | `changesPasswordAndRollsBackOnUnexpectedFailure` | Change credentials with an injected failure then retry | Roll back failure, then change successfully and invalidate old access | P1 | — | — | PASS | — | — | PASS |
| AUTH-08 | `enforcesAuthenticationAndCurrentRole` | Call protected routes with different identities and roles | Require authentication and enforce the current role | P1 | — | — | PASS | — | — | PASS |
| AUTH-09 | `rejectsInvalidJwtFixturesThroughSecurityFilter` | Send invalid signed timestamps and integrity fixtures through the filter | Return sanitized 401 with no-store, keeping valid access usable | P1 | — | — | PASS | — | — | PASS |

## Deferred manual classes

`PortfolioBackendApplicationTests` and `service.EmailProviderSmokeTests` remain outside the approved compiler and runner lists. Neither contributes to automated counts. The following proposed P2 manual inventory has no historical execution evidence in the approved suites. Both classes remain excluded during recovery.

| ID | Phase and module | Manual method | Scenario | Expected | Historical | Fresh | Source evidence under test package |
|---|---|---|---|---|---|---|---|
| MAN-01 | 11.21.17 application | `contextLoads` | Start full Spring context | Context starts successfully | Unknown | Deferred | `PortfolioBackendApplicationTests.java` |
| MAN-02 | 11.21.8 email | `sendsOneExplicitlyRequestedSmokeEmail` | Explicitly request a provider smoke send | Provider returns nonblank message ID | Unknown | Deferred | `service/EmailProviderSmokeTests.java` |

Manual phase placement is proposed. See [resume instructions](RESUME_INSTRUCTIONS.md).

## Planned groups only

These groups describe remaining work, including areas with some earlier checks. They have no extra implemented cases or execution credit.

| Phase | Area | Planned verification |
|---|---|---|
| 11.21.4 | Administrator management | Account lifecycle, roles and privileged operations |
| 11.21.5 | Portfolio CRUD APIs | Create, read, edit, delete, ordering and ownership |
| 11.21.6 | Publishing and snapshots | Snapshot consistency, publication and media references |
| 11.21.7 | Redis caching | Hits, invalidation, expiry and outages |
| 11.21.8 | Contact and email integration | Submission, replies, delivery failures and commit ordering |
| 11.21.9 | HTML email templates | Template variants, encoding and link rules |
| 11.21.10 | Password recovery | Expiry, single use, rate limits and revocation |
| 11.21.11 | Media APIs | Upload, access, archive and deletion |
| 11.21.12 | Image and PDF validation | Content checks, malformed files and size limits |
| 11.21.13 | Local and cloud storage | Provider contracts, rollback, reconciliation and retry |
| 11.21.14 | Validation and exception handling | Invalid inputs, HTTP mapping and redaction |
| 11.21.15 | Security and authorization | Endpoint access matrix, lockout policy and session validity |
| 11.21.16 | Concurrency and performance | Races, contention and load under defined limits |
| 11.21.17 | Integration and regression | Cross-module workflows and complete approved regression |
| 11.21.18 | Final Maven build and WAR verification | Packaging, archive contents and startup checks |
