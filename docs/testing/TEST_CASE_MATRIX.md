# Backend test case matrix

The first section preserves the earlier recovery evidence. The [current campaign](#automated-campaign-from-18cf469) adds 86 cases. Each row represents one automated method. H1 is the earlier standalone unit evidence, H2 and H3 are the historical guarded suites. F2 is the first recovery run before the binding correction. Its functional results passed but isolation failed. F3 was held. R2 and R3 are the accepted runs after correction. The numbers 1, 2 and 3 correspond to 11.21.1 through 11.21.3. A dash means outside that run's scope. PASS means the XML reports the method completed with all assertions satisfied. R2 and R3 passed independent Docker binding and teardown checks.

Priorities are proposed for triage. P1 covers security, data integrity and unsafe input. P2 covers other functional checks. Class names below use the package prefix `com.souvik.portfolio_backend.`. Each group names the module, owning phase, test class, automation type and evidence file shared by its rows. Resolve filenames against the [execution report](FINAL_TEST_EXECUTION_REPORT.md) directories and timestamps. Historical entries are a transcription taken before clean builds.

**34 original distinct cases** = 9 unit cases + 9 database cases + 16 authentication cases. The 18 methods in H2/F2/R2 are included in the 34-method suite. Count each case once in the inventory.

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

## Automated campaign from 18cf469

All entries are automated. Every named case below passed in the indicated run. The method describes the asserted scenario. Exact XML locations and attempt history appear in the [execution report](FINAL_TEST_EXECUTION_REPORT.md). For new classes, unit tests use the service package and integration tests use integration. Add the nine existing TOK, TPL and MED cases to each focused selection through 11.21.16. The cumulative 11.21.17 and 11.21.18 selections require all 34 original methods and all new cases. Count repeated cases once.

### 11.21.4 · Administrator management

**AdministratorManagementIT**

- P4-1 `listAndAuthorize`
- P4-2 `createNormalizeAuditAndRejectDuplicates`
- P4-3 `changeAccessRevokesTokensAndGuardsVersion`
- P4-4 `rejectInvalidFieldsAndRollBackInvitation`

Four administrator cases verified role boundaries, sorted listing, creation, normalization, hashing, invitation capture, rollback, duplicate and invalid input, access transitions, stale versions, audit and revocations. Ownership and invitation policy beyond the implemented behavior remains undecided.

### 11.21.5 · Portfolio CRUD APIs

**ContentApiIT**

- P5-1 `experienceAchievementsLifecycle`
- P5-2 `rejectsDateAndUrlViolations`
- P5-3 `resumesLifecycle`
- P5-4 `skillGroupsLifecycle`
- P5-5 `educationLifecycle`
- P5-6 `profilesLifecycle`
- P5-7 `websiteSettingsLifecycle`
- P5-8 `projectTechnologiesLifecycle`
- P5-9 `skillsLifecycle`
- P5-10 `projectsLifecycle`
- P5-11 `achievementsLifecycle`
- P5-12 `certificationsLifecycle`
- P5-13 `analyticsRequirePublicationAndAggregate`
- P5-14 `projectMediaLifecycle`
- P5-15 `blogTagsLifecycle`
- P5-16 `projectContributionsLifecycle`
- P5-17 `socialLinksLifecycle`
- P5-18 `experienceResponsibilitiesLifecycle`
- P5-19 `metadataAndAudit`
- P5-20 `blogPostsLifecycle`
- P5-21 `experienceTechnologiesLifecycle`
- P5-22 `experiencesLifecycle`
- P5-23 `profileLanguagesLifecycle`

23 tests exercised 20 resource lifecycles, media metadata, audit listing and analytics aggregation. Database uniqueness, stale changes, dates, URLs and referenced entities were checked. FIX-05A and INF-02 were test-side issues.

#### Resource operations (focused HTTP tests)

| Resource | Create | List and read | Edit | Status | Delete |
|---|---|---|---|---|---|
| profiles | POST | GET | PUT | PATCH | — |
| profile-languages | POST | GET | PUT | — | DELETE |
| social-links | POST | GET | PUT | — | DELETE |
| skill-groups | POST | GET | PUT | PATCH | DELETE |
| skills | POST | GET | PUT | PATCH | DELETE |
| experiences | POST | GET | PUT | PATCH | DELETE |
| experience-responsibilities | POST | GET | PUT | — | DELETE |
| experience-achievements | POST | GET | PUT | — | DELETE |
| experience-technologies | POST | GET | PUT | — | DELETE |
| projects | POST | GET | PUT | PATCH | DELETE |
| project-contributions | POST | GET | PUT | — | DELETE |
| project-technologies | POST | GET | PUT | — | DELETE |
| project-media | POST | GET | PUT | — | DELETE |
| education | POST | GET | PUT | PATCH | DELETE |
| certifications | POST | GET | PUT | PATCH | DELETE |
| achievements | POST | GET | PUT | PATCH | DELETE |
| blog-posts | POST | GET | PUT | PATCH | DELETE |
| blog-tags | POST | GET | PUT | — | DELETE |
| resumes | POST | GET | PUT | PATCH | DELETE |
| website-settings | POST | GET | PUT | — | DELETE |
| media | Upload | GET | PATCH | PATCH metadata | Purge in 11.21.11 |
| analytics | Track | GET aggregate | — | — | — |
| audit logs | Automatic | GET list | — | — | — |

Each general lifecycle includes an anonymous listing rejection, empty request validation, invalid and missing IDs, invalid page size, repeated sorted page, read after commit, stale write, related IDs where present and audit checks. Profile deletion is absent. Resume selection is verified in 11.21.17. Dashes indicate no independent operation tested.
### 11.21.6 · Publishing and snapshots

**PublishingIT**

- P6-1 `rollbackPreservesPreviousRevision`
- P6-2 `simultaneousPublicationSerializesRevisions`
- P6-3 `publicProjectionAndRepublishing`

Three publishing tests verified revision progression, concurrent publication, JSONB, public sections, restricted fields, draft exclusion, isolation before republish, unpublish, audit and SQL failure rollback. Published file availability is exercised in 11.21.11.

### 11.21.7 · Redis caching

**PublicSnapshotCacheIT**

- P7-1 `missStoreHitExpiryAndRepopulation`
- P7-2 `unavailableCacheAndRecovery`
- P7-3 `retirementAndRollbackRespectDatabasePointer`
- P7-4 `corruptAndOversizedValuesFallBackToPostgres`

Four tests used Redis 7.4-alpine to check key namespace, 5 s test TTL, explicit expiry, MISS, STORED, HIT, malformed and oversized entries, concurrency, rollback, retirement and PostgreSQL pointer authority. A mocked Redis connection failure exercised fallback, then the real isolated client populated the cache. Physical outage recovery is unverified.

### 11.21.8 · Contact and email integration

**ContactIT**

- P8-1 `acceptanceCanPrecedeRollbackAndDuplicateOnRetry`
- P8-2 `noSubmissionMailBeforeCommitOrWhenDisabled`
- P8-3 `failedNotificationStillCommitsAndReplyFailurePreservesState`
- P8-4 `submissionValidationAndQuotas`
- P8-5 `managementAndManualRepliedStatus`

**EmailProviderUnitTest**

- P8-U1 `providerRequestAndAcceptance`
- P8-U2 `rejectsTimeoutMissingReceiptAndProviderFailure`
- P8-U3 `disabledOrInvalidNeverCallsTransport`

Five contact and three provider tests verified persistence, limits, validation, management, commit boundaries, failed delivery, disabled delivery, HTTP request and response mapping, and timeout simulation. RISK-02, RISK-06 and RISK-07 reproduced. No architecture change.

### 11.21.9 · HTML email templates

**EmailTemplateContractUnitTest**

- P9-1 `templateContract(EmailTemplateType)[1]`
- P9-2 `templateContract(EmailTemplateType)[2]`
- P9-3 `templateContract(EmailTemplateType)[3]`
- P9-4 `templateContract(EmailTemplateType)[4]`
- P9-5 `templateContract(EmailTemplateType)[5]`
- P9-6 `templateContract(EmailTemplateType)[6]`
- P9-7 `templateContract(EmailTemplateType)[7]`
- P9-8 `templateContract(EmailTemplateType)[8]`

Invocation order is contact notification, contact acknowledgement, contact reply, password reset, reset success, password changed, administrator invitation and security alert. Eight indexed invocations of templateContract (one Java method) verified all templates, required values, escaping, branding, subjects, recipients and link structure. Exact invocation names are allowlisted. Real mail-client rendering is DEFERRED.

### 11.21.10 · Password recovery

**PasswordRecoveryIT**

- P10-1 `rollbackAndConcurrentSingleUse`
- P10-2 `digestExpiryRevocationAndWindowCleanup`
- P10-3 `lockoutAlertsButExistingSessionRemainsActive`
- P10-4 `byteBoundarySingleUseAndSessionInvalidation`
- P10-5 `genericResponsesAndNoDeliveryForIneligibleAccounts`
- P10-6 `globalQuotaAndPostCommitDeliveryFailure`

Six tests covered uniform public responses, status checks, digest storage, expiry, atomic single-use reset, rollback, session revocation, BCrypt byte boundaries, lockout notifications, failure after commit and synthetic quota windows. RISK-05 characterized. The daily cap was reviewed in source.

### 11.21.11 · Media APIs

**MediaApiIT**

- P11-1 `purgeCanLoseObjectBeforeCommit`
- P11-2 `missingAndDamagedFilesAreUnavailable`
- P11-3 `rollbackCleansUploadsUnlessCompensationFails`
- P11-4 `uploadMetadataAndAuthenticatedDownloads`
- P11-5 `publishedReferenceBecomesUnavailableAfterArchive`

Five media cases exercised all six purposes, metadata, stored size and hash, downloads, corruption, visibility, replacement, archive, stale purge, rollback and compensation. RISK-01, RISK-03 and RISK-04 reproduced with temporary storage only.

### 11.21.12 · Image and PDF validation

**MediaDocumentUnitTest**

- P12-1 `rejectsInvalidNamesTypesSizesAndDimensions`
- P12-2 `pdfPolicyRejectsFormsEncryptionAndOverLimitPages`
- P12-3 `imagesAreDecodedAndCleaned`

Three validation methods plus existing regressions covered generated JPEG and PNG decoding and cleaning, pixel and byte limits, names, format mismatches, empty inputs, PDF parsing, encryption, blank forms and 50 versus 51 pages. Client MIME enforcement is a product decision. The current validator derives MIME.

### 11.21.13 · Local and cloud storage

**MediaStorageUnitTest**

- P13-1 `concurrentWritesNeverOverwrite`
- P13-2 `localLifecycleAndConfinement`
- P13-3 `simulatedCloudContractAndSafeFailures`

Three tests verified temporary local lifecycle, confinement, simultaneous exclusive writes, and the object adapter's bucket, methods, request paths, headers, retrieval and deletion. A mocked RestClient builder routed all requests to an in-memory server, including timeout and 401/404/500 simulations. No production injection change or live service was required.

### 11.21.14 · Validation and exception handling

**ApiExceptionHandlingIT**

- P14-1 `controlledServerAndSizeFailuresAreRedacted`
- P14-2 `routeParametersConflictsAndConstraints`
- P14-3 `missingMalformedBlankAndWrongMediaType`

Three validation tests checked malformed, missing and invalid requests, pagination, required fields, 400/401/403/404/405/409/415, sanitized error bodies and direct framework handler 413/500 responses. 429 is covered by ContactIT. No 204 endpoint was identified. Unexpected unhandled exceptions outside the advice remain unverified in a packaged server.

### 11.21.15 · Security and authorization

**SecurityBoundaryIT**

- P15-1 `statelessHeadersAndCors`
- P15-2 `credentialDtoAndNotificationLogsAreRedacted`
- P15-3 `publicAndProtectedRouteMatrix`
- P15-4 `denyUnlistedEndpointsAndInspectProductionDefaults`

Four cases exercised the real security filter chain, roles, disabled account, CORS, stateless responses, DTO minimization, header and notification log safeguards. Actuator routes were evaluated at the filter only. Production Swagger flags were read statically. Ownership and documentation access policy decisions remain open.

### 11.21.16 · Concurrency and performance

**BackendConcurrencyIT**

- P16-1 `boundedReadAndWriteTimings`
- P16-2 `concurrentAdminContentAndMediaEdits`
- P16-3 `fallbackTransactionAndProviderTimings`
- P16-4 `simultaneousRefreshAndRecoveryConsumption`
- P16-5 `duplicateAndPublishingRaces`

Five tests used two bounded writers for administrator, portfolio, media, publication, quota, refresh and reset races, plus 64 local timing samples. See the execution report for latency and statements. FIX-16A corrected only the manifest. No load targets were assumed.

### 11.21.17 · Integration and regression

**PortfolioJourneyIT**

- P17-1 `imageAssociationAndRestriction`
- P17-2 `inviteRecoverAndSignIn`
- P17-3 `cachedSnapshotEditAndRetirement`
- P17-4 `resetInvalidatesAllActiveSessions`
- P17-5 `visitorMessageAndAdminReply`
- P17-6 `currentResumeDownloadAndReplacement`
- P17-7 `loginRefreshAndLogout`

Seven journeys passed, covering login, refresh and logout, invitation and recovery, publishing with cache, contact and reply, profile photo access, current resume replacement, and multi-session password reset. The full regression ran 120 cases across 22 classes including the original 34, with both manual classes excluded.

### 11.21.18 · Final Maven build and WAR verification

No new cases. The clean instrumented build passed 120 cases across 22 classes. Surefire passed 33 and Failsafe passed 87. Both matched the 11.21.17 selection. WAR inspection PASSED. JaCoCo measured 89.08% lines and 64.03% branches. Branch, service and combined publishing and Redis targets remain below the advisory levels. Packaged startup is DEFERRED. GitHub-hosted verification remains UNVERIFIED.
