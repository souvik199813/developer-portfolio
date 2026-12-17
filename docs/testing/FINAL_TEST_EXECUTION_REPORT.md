# Backend execution report

**Guarded automation PASSED · Final backend acceptance PENDING**

The two cumulative selections each verified 120 distinct cases (33 unit and 87 integration) across 22 classes. This is 113 Java methods, including one with eight parameterized invocations. The original 34 passed alongside 86 new cases. Both excluded manual classes remain deferred. No production code changed.

## Automated campaign from 18cf469

Branch `main` at `18cf4694c47dea4f802c66004966f10320b1f9ed`. Last completed execution 11.21.18 at 2026-12-17 10:53:14 IST. **Next task** — Review RISK-01 and RISK-02 for separate design approval and prioritize the missing snapshot projection tests. Final acceptance PENDING.

All entries below use the unchanged original test assertions. Phase N was run from `portfolio-backend` with `.\scripts\test-approved.ps1 -Phase 11.21.N` in a child Windows PowerShell process with process-only RemoteSigned policy. XML files are under `target/approved-11.21.N/{surefire,failsafe}-reports/TEST-com.souvik.portfolio_backend.<package>.<class>.xml`. All listed successful executions have exit 0 and exact compiled and XML membership. Time includes Maven compilation. Earlier failed attempts are recorded separately.

| Phase | Scope | Status | Start – end IST | Seconds | Unit | IT | Passed | Failed | Errors | Skipped | Containers |
|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 11.21.4 | Administrator management | PASSED | 2026-12-16 21:20:48.133 – 21:21:30.428 | 42.295 | 9 | 4 | 13 | 0 | 0 | 0 | 2 |
| 11.21.5 | Portfolio CRUD APIs | PASSED | 2026-12-16 21:25:27.888 – 21:26:12.459 | 44.571 | 9 | 23 | 32 | 0 | 0 | 0 | 2 |
| 11.21.6 | Publishing and snapshots | PASSED | 2026-12-17 10:28:44.640 – 10:30:14.826 | 90.186 | 9 | 3 | 12 | 0 | 0 | 0 | 2 |
| 11.21.7 | Redis caching | PASSED | 2026-12-17 10:30:38.810 – 10:31:39.108 | 60.298 | 9 | 4 | 13 | 0 | 0 | 0 | 3 |
| 11.21.8 | Contact and email integration | PASSED | 2026-12-17 10:32:05.865 – 10:33:08.538 | 62.673 | 12 | 5 | 17 | 0 | 0 | 0 | 2 |
| 11.21.9 | HTML email templates | PASSED | 2026-12-17 10:33:38.895 – 10:34:10.385 | 31.490 | 17 | 0 | 17 | 0 | 0 | 0 | 0 |
| 11.21.10 | Password recovery | PASSED | 2026-12-17 10:34:27.540 – 10:35:32.572 | 65.032 | 9 | 6 | 15 | 0 | 0 | 0 | 2 |
| 11.21.11 | Media APIs | PASSED | 2026-12-17 10:35:56.215 – 10:36:57.835 | 61.620 | 9 | 5 | 14 | 0 | 0 | 0 | 2 |
| 11.21.12 | Image and PDF validation | PASSED | 2026-12-17 10:37:22.111 – 10:37:52.465 | 30.354 | 12 | 0 | 12 | 0 | 0 | 0 | 0 |
| 11.21.13 | Local and cloud storage | PASSED | 2026-12-17 10:38:09.253 – 10:38:43.819 | 34.566 | 12 | 0 | 12 | 0 | 0 | 0 | 0 |
| 11.21.14 | Validation and exception handling | PASSED | 2026-12-17 10:39:03.206 – 10:40:03.127 | 59.921 | 9 | 3 | 12 | 0 | 0 | 0 | 2 |
| 11.21.15 | Security and authorization | PASSED | 2026-12-17 10:40:30.335 – 10:41:30.252 | 59.917 | 9 | 4 | 13 | 0 | 0 | 0 | 2 |
| 11.21.16 | Concurrency and performance | PASSED | 2026-12-17 10:43:50.444 – 10:44:54.904 | 64.460 | 9 | 5 | 14 | 0 | 0 | 0 | 3 |
| 11.21.17 | Integration and regression | PASSED | 2026-12-17 10:45:25.246 – 10:48:35.904 | 190.658 | 33 | 87 | 120 | 0 | 0 | 0 | 20 |
| 11.21.18 | Final Maven build and WAR verification | PASSED | 2026-12-17 10:49:01.981 – 10:53:14.203 | 252.222 | 33 | 87 | 120 | 0 | 0 | 0 | 20 |

### 11.21.4 · Administrator management

Four administrator cases verified role boundaries, sorted listing, creation, normalization, hashing, invitation capture, rollback, duplicate and invalid input, access transitions, stale versions, audit and revocations. Ownership and invitation policy beyond the implemented behavior remains undecided.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 6fc47967672e testcontainers/ryuk 58876, f0bfd6dfa0a3 postgres 58879.

Next at this checkpoint — 11.21.5 Portfolio CRUD APIs.

### 11.21.5 · Portfolio CRUD APIs

23 tests exercised 20 resource lifecycles, media metadata, audit listing and analytics aggregation. Database uniqueness, stale changes, dates, URLs and referenced entities were checked. FIX-05A and INF-02 were test-side issues.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. ec483c35b946 testcontainers/ryuk 49380, 45c179986d0e postgres 49383.

Next at this checkpoint — 11.21.6 Publishing and snapshots.

### 11.21.6 · Publishing and snapshots

Three publishing tests verified revision progression, concurrent publication, JSONB, public sections, restricted fields, draft exclusion, isolation before republish, unpublish, audit and SQL failure rollback. Published file availability is exercised in 11.21.11.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. bf4fb29db133 testcontainers/ryuk 61486, 0fe2b9bd6743 postgres 61490.

Next at this checkpoint — 11.21.7 Redis caching.

### 11.21.7 · Redis caching

Four tests used Redis 7.4-alpine to check key namespace, 5 s test TTL, explicit expiry, MISS, STORED, HIT, malformed and oversized entries, concurrency, rollback, retirement and PostgreSQL pointer authority. A mocked Redis connection failure exercised fallback, then the real isolated client populated the cache. Physical outage recovery is unverified.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 00c5636aafc8 testcontainers/ryuk 62935, 80b545f16a47 postgres 62939, cd57e3b7e6dd redis 62958.

Next at this checkpoint — 11.21.8 Contact and email integration.

### 11.21.8 · Contact and email integration

Five contact and three provider tests verified persistence, limits, validation, management, commit boundaries, failed delivery, disabled delivery, HTTP request and response mapping, and timeout simulation. RISK-02, RISK-06 and RISK-07 reproduced. No architecture change.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 42f8ef961b0f testcontainers/ryuk 51226, 5cd63f967123 postgres 51229.

Next at this checkpoint — 11.21.9 HTML email templates.

### 11.21.9 · HTML email templates

Eight indexed invocations of templateContract (one Java method) verified all templates, required values, escaping, branding, subjects, recipients and link structure. Exact invocation names are allowlisted. Real mail-client rendering is DEFERRED.

Unit-only run. No disposable containers.

Next at this checkpoint — 11.21.10 Password recovery.

### 11.21.10 · Password recovery

Six tests covered uniform public responses, status checks, digest storage, expiry, atomic single-use reset, rollback, session revocation, BCrypt byte boundaries, lockout notifications, failure after commit and synthetic quota windows. RISK-05 characterized. The daily cap was reviewed in source.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 56aa26e09d7c testcontainers/ryuk 62216, 0850527aefb4 postgres 62220.

Next at this checkpoint — 11.21.11 Media APIs.

### 11.21.11 · Media APIs

Five media cases exercised all six purposes, metadata, stored size and hash, downloads, corruption, visibility, replacement, archive, stale purge, rollback and compensation. RISK-01, RISK-03 and RISK-04 reproduced with temporary storage only.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. f7a30eb6c78d testcontainers/ryuk 60010, c51f716f3612 postgres 60014.

Next at this checkpoint — 11.21.12 Image and PDF validation.

### 11.21.12 · Image and PDF validation

Three validation methods plus existing regressions covered generated JPEG and PNG decoding and cleaning, pixel and byte limits, names, format mismatches, empty inputs, PDF parsing, encryption, blank forms and 50 versus 51 pages. Client MIME enforcement is a product decision. The current validator derives MIME.

Unit-only run. No disposable containers.

Next at this checkpoint — 11.21.13 Local and cloud storage.

### 11.21.13 · Local and cloud storage

Three tests verified temporary local lifecycle, confinement, simultaneous exclusive writes, and the object adapter's bucket, methods, request paths, headers, retrieval and deletion. A mocked RestClient builder routed all requests to an in-memory server, including timeout and 401/404/500 simulations. No production injection change or live service was required.

Unit-only run. No disposable containers.

Next at this checkpoint — 11.21.14 Validation and exception handling.

### 11.21.14 · Validation and exception handling

Three validation tests checked malformed, missing and invalid requests, pagination, required fields, 400/401/403/404/405/409/415, sanitized error bodies and direct framework handler 413/500 responses. 429 is covered by ContactIT. No 204 endpoint was identified. Unexpected unhandled exceptions outside the advice remain unverified in a packaged server.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. c4fbfe125442 testcontainers/ryuk 50065, 10c08a8d3af5 postgres 50068.

Next at this checkpoint — 11.21.15 Security and authorization.

### 11.21.15 · Security and authorization

Four cases exercised the real security filter chain, roles, disabled account, CORS, stateless responses, DTO minimization, header and notification log safeguards. Actuator routes were evaluated at the filter only. Production Swagger flags were read statically. Ownership and documentation access policy decisions remain open.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 67844dcde377 testcontainers/ryuk 50552, 8d861cabb547 postgres 50556.

Next at this checkpoint — 11.21.16 Concurrency and performance.

### 11.21.16 · Concurrency and performance

Five tests used two bounded writers for administrator, portfolio, media, publication, quota, refresh and reset races, plus 64 local timing samples. See the execution report for latency and statements. FIX-16A corrected only the manifest. No load targets were assumed.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 15360668f437 testcontainers/ryuk 62714, f2cd96a141ea postgres 62717, 862531bea32b redis 57100.

Next at this checkpoint — 11.21.17 Integration and regression.

### 11.21.17 · Integration and regression

Seven journeys passed, covering login, refresh and logout, invitation and recovery, publishing with cache, contact and reply, profile photo access, current resume replacement, and multi-session password reset. The full regression ran 120 cases across 22 classes including the original 34, with both manual classes excluded.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 602f284935a4 testcontainers/ryuk 55851, 17640bbd451c postgres 56111, ebfaa1b44b19 postgres 55353, c764b4c845d3 postgres 55370, a1d743f4c967 redis 55385, aaa8e27e9566 postgres 51410, a23784901f97 postgres 54523, 851cf5e04376 postgres 58341, d0df1b19462b postgres 60091, 7f6cbfb6fd72 postgres 60212, 9cbf8cd95289 postgres 60242, 81b4183c0db0 postgres 60261, f8d520632ddd postgres 60280, f3cdff582129 redis 49236, 33529c287f2a postgres 49246, 9cf77e97717b redis 49259, dc298f2d04b8 postgres 49264, a4565e43feba postgres 49691, 743b9f6998af postgres 51959, 00d7484a8b19 postgres 51973.

Next at this checkpoint — 11.21.18 Final Maven build and WAR verification.

### 11.21.18 · Final Maven build and WAR verification

No new cases. The clean instrumented build passed 120 cases across 22 classes. Surefire passed 33 and Failsafe passed 87. Both matched the 11.21.17 selection. WAR inspection PASSED. JaCoCo measured 89.08% lines and 64.03% branches. Branch, service and combined publishing and Redis targets remain below the advisory levels. Packaged startup is DEFERRED. GitHub-hosted verification remains UNVERIFIED.

The observer verified a dynamic 127.0.0.1 binding and teardown for each container below. Entries give the ID, image and host port in order. 48225890ce64 testcontainers/ryuk 57641, ed7c849fbd2a postgres 56594, d4e15b8c0c2b postgres 60097, 903b55fbb8b5 postgres 51484, 83bb86aa0aa5 redis 51498, c24477e8623c postgres 59682, 50e472d2ed7a postgres 59696, 86afd49abe8e postgres 59711, 27e1144569e8 postgres 59912, c2eee856a5ec postgres 60026, 4c10cbe35254 postgres 49906, 76a43495010a postgres 49920, df4578c36552 postgres 56786, 518f737e620d redis 56799, d20575a2fe56 postgres 56805, 477ea05d86bd redis 56819, 15042a0769b9 postgres 56824, 4cd7dba70e9a postgres 56841, 8e1af7062867 postgres 63041, d5d530001d48 postgres 63055.

Next at this checkpoint — Review RISK-01 and RISK-02 for separate design approval and prioritize the missing snapshot projection tests.

## Cumulative regression evidence

Both 11.21.17 and 11.21.18 compiled and executed the same selections. The [test matrix](TEST_CASE_MATRIX.md) lists the individual methods. Totals include the following original regressions once per run.

| Original area | Passed | Observed behavior |
|---|---:|---|
| Unit baseline | 9 | Token generation and digest, BCrypt byte limit, email rendering and escaping, media validation and public references |
| Flyway | 3 | Fresh schema, V17 upgrade with seed data intact and transactional rollback of a failing migration |
| PostgreSQL | 6 | Repository lifecycle and auditing, relationships, composite keys, JSONB, optimistic version conflicts, advisory locking and rollback |
| JWT | 7 | Required claims, invalid signatures, timestamps, expiry, account and session checks, including AUTH-DEF-001 |
| HTTP authentication | 9 | Login, current role, lockout, token rotation, concurrent reuse, password change, logout and rejection of invalid tokens through the filter |

The additional 86 cases comprise 17 unit and 69 integration cases. Summing the phase rows would count repeated regressions. See [coverage by package and class](CODE_COVERAGE_REPORT.md) and the [defect register](DEFECT_REGISTER.md#automated-campaign-from-18cf469) for corrective work. The 11.21.5 compile error and 11.21.16 launcher rejection were corrected before accepting those phases. The passing results above are from the successful guarded attempts only.

## Local timing observations from 11.21.16

Eight samples per scenario with no warmup. Values are milliseconds. p50 and p95 use nearest rank, so p95 is the maximum here. Each timed miss includes eviction and a cache existence check. Each hit checks the key first. Hibernate prepared statement counts are totals for all eight samples. The pool contained ten connections with zero active at post-call sampling. Peak usage and lock wait time were not measured. All scenarios recorded zero unexpected errors. These small local samples provide no production capacity estimate.

| Scenario | Mean | Minimum | Maximum | p50 | p95 | Statements |
|---|---:|---:|---:|---:|---:|---:|
| miss | 117.197 | 15.534 | 804.723 | 19.486 | 804.723 | 16 |
| hit | 11.210 | 8.010 | 17.814 | 10.641 | 17.814 | 8 |
| pagination | 25.617 | 17.335 | 57.085 | 19.650 | 57.085 | 24 |
| publication | 64.032 | 54.213 | 77.519 | 59.532 | 77.519 | 232 |
| image | 8.395 | 2.287 | 45.617 | 3.096 | 45.617 | 0 |
| fallback | 14.730 | 8.987 | 29.884 | 11.938 | 29.884 | 16 |
| rollback | 5.197 | 4.190 | 6.131 | 5.303 | 6.131 | 8 |
| provider10ms | 15.817 | 15.158 | 17.343 | 15.505 | 17.343 | 0 |

## Verification method

- Windows 11, Windows PowerShell 5.1, Oracle JDK 17.0.11, Maven Wrapper 3.3.4 and Maven 3.10.2. The resolved stack included Spring Boot 4.2.0, Spring Security 7.2.0, Hibernate 7.4.15.Final, Flyway 12.11.0, PostgreSQL JDBC 42.7.14, Lettuce 7.8.0.RELEASE, JUnit 6.1.3, Mockito 5.24.0, AssertJ 3.27.7, PDFBox 3.0.8, Surefire and Failsafe 3.6.1 and Testcontainers 2.0.5.
- Docker client and engine 29.10.2 used the desktop-linux context. The event observer checked each start against HostConfig and NetworkSettings for explicit 127.0.0.1, no fixed port request, no publish-all and dynamic positive port assignment. Redis used 7.4-alpine, PostgreSQL 18.7 and Ryuk 0.14.0. The final two runs each comprised 16 PostgreSQL, three Redis and one Ryuk. The event stream and inventory comparisons corroborated teardown. See INF-01 through INF-03 and FIX-16A for earlier independent rechecks.
- Original development containers were portfolio-postgres and portfolio-redis running and redis-server exited. The four networks and three volumes persisted unchanged. No real email, cloud, development or production connections were observed. No external probing was done.
- Approved phase profiles retain an explicit test compiler list, nested ServiceLoader guard check, separate unit and integration selections, UTC integration JVM and phase-specific clean output. New test contexts use only application-test.yaml with synthetic secrets, unique disposable databases, Flyway clean protection, schema validation, temporary media, mocked email, and isolated Redis only in the cache, timing and journey fixtures.
- Maven emitted HTTP 401 for prefix metadata from flyway-community-db-support and MavenFeed. Both repository IDs were located in the cached flyway-parent-12.11.0.pom. Required artifacts resolved for both cumulative runs. No repository policy or credentials changed. Negative migration, constraint, cache and mail logs are expected in the corresponding tests.
- The nondeployment workflow at `.github/workflows/backend-verify.yml` uses a Linux runner, Java 17, Maven caching keyed on the backend POM, read-only contents permission, ephemeral Docker inspection, guarded 11.21.18, WAR checks and sanitized test summaries plus JaCoCo reports. SnakeYAML parsed its job and both embedded Python scripts compiled locally. The Linux launcher path and GitHub-hosted run remain UNVERIFIED.

## WAR and provenance

Built on Java 17 at `18cf4694c47dea4f802c66004966f10320b1f9ed` with the unstaged test and build changes below. The artifact is `portfolio-backend/target/approved-11.21.18/portfolio-backend.war`.

- Size 81763511 bytes. SHA-256 `888f5b5ebc674049d5660dbc63a4ebc5737a88d0ba3e5d4e98eae83e37ad4b19`.
- All 583 ZIP entries passed CRC. The manifest declares Spring Boot 4.2.0, WarLauncher and PortfolioBackendApplication. All 273 application classes are Java 17 bytecode (major 61).
- WEB-INF/lib contained 128 libraries including Boot, Security, MVC, JPA, Flyway, Hibernate, PostgreSQL, Redis, Lettuce and PDFBox. WEB-INF/lib-provided contains Tomcat embed core and WebSocket 11.0.27. Tomcat EL is in WEB-INF/lib.
- All 29 main resources matched source bytes, including 18 SQL migrations and eight email templates. No test class, test-only profile, test dependency, named fixture, obvious credential file or secret-pattern match was found by archive inspection. This scan cannot rule out every possible secret.
- The only new build plugin is JaCoCo 0.8.13 in the final phase. No production dependency change. See [measured coverage](CODE_COVERAGE_REPORT.md).

## Review inventory

`git diff --stat` reported 9 tracked files changed, 1356 insertions and 169 deletions. `git diff --check` passed with exit 0. The index was empty of changes. The 18 untracked files (15 test classes, two support classes and one workflow) are listed separately below and excluded from those Git line counts. Additional checks covered untracked file scope, whitespace, local document paths and common credential patterns. The WAR, JaCoCo output and test reports remain in ignored build directories.

Tracked edits comprise all six documents under `docs/testing/`, `portfolio-backend/pom.xml`, `portfolio-backend/scripts/test-approved.ps1` and the existing `support/IsolatedTestEnvironment.java`. New files include `.github/workflows/backend-verify.yml`, `support/BackendFixture.java`, `support/RedisTestEnvironment.java` and the following cases. Java paths are relative to `portfolio-backend/src/test/java/com/souvik/portfolio_backend/`. All remain available for review. No staging, commit, push, application deployment or frontend changes.

| Phase | New classes |
|---|---|
| 11.21.4 | `integration/AdministratorManagementIT.java` |
| 11.21.5 | `integration/ContentApiIT.java` |
| 11.21.6 | `integration/PublishingIT.java` |
| 11.21.7 | `integration/PublicSnapshotCacheIT.java` |
| 11.21.8 | `integration/ContactIT.java`, `service/EmailProviderUnitTest.java` |
| 11.21.9 | `service/EmailTemplateContractUnitTest.java` |
| 11.21.10 | `integration/PasswordRecoveryIT.java` |
| 11.21.11 | `integration/MediaApiIT.java` |
| 11.21.12 | `service/MediaDocumentUnitTest.java` |
| 11.21.13 | `service/MediaStorageUnitTest.java` |
| 11.21.14 | `integration/ApiExceptionHandlingIT.java` |
| 11.21.15 | `integration/SecurityBoundaryIT.java` |
| 11.21.16 | `integration/BackendConcurrencyIT.java` |
| 11.21.17 | `integration/PortfolioJourneyIT.java` |

## Interpretation and remaining work

PASSED applies to the registered automated assertions in each row. Some tests deliberately reproduce open risks. Passing those assertions confirms the observed behavior, including duplicate provider acceptance and unavailable media. A green suite cannot settle the corresponding product decisions.

| Area | Evidence boundary or next action |
|---|---|
| Administrator and content APIs | List, read, create, update, status and deletion were exercised where shown in the matrix. Authorization and malformed inputs were sampled across routes. Exhaustive role-by-object combinations and all boundary permutations remain UNVERIFIED. Clarify ownership and invitation policy. |
| Snapshots and Redis | A real cache served payloads and PostgreSQL retained authority over the pointer. Outage simulation used an injected connection exception. Physical Redis restart and prolonged network loss remain UNVERIFIED. |
| Contact and recovery | Transport was fake. Synchronous execution of the notification callback made commit timing observable. Real executor pressure, restart loss and the global daily quota boundary remain UNVERIFIED. Resolve reply status, delivery durability and lockout semantics. |
| Storage | Only temporary files and fake cloud HTTP responses were used. No live provider credentials were loaded. The compensation test induced cleanup failure with a nonempty temporary directory. Process-crash reconciliation and client-declared MIME policy remain open. |
| Security | Authenticated HTTP tests used synthetic identities, the real filter chain and database state. The 413/500 tests called framework advice directly. Runtime Actuator exposure, full-server error handling, exhaustive logging and Swagger access policy need review. |
| Performance | Two-worker races and small fixed samples only. Lock wait time, peak pool pressure, growth over large datasets and production throughput remain UNVERIFIED. |
| Manual verification | PortfolioBackendApplicationTests and EmailProviderSmokeTests are DEFERRED, excluded from automated compilation and execution. Preserve STS single-class or POM manual-tests workflow. Real mail-client rendering is DEFERRED. |
| Build | Packaged startup is DEFERRED. The test-only database, cache, provider and loopback safeguards are absent by design in the WAR. The guarded launcher has no isolated packaged startup mode. No deployed instance or live endpoint was used. |

The next decision is whether to prioritize RISK-01 and RISK-02 and authorize design work for durable deletion and reply dispatch. Keep schema, application policy, production and infrastructure changes subject to separate review.

---

## Historical recovery evidence at ee727f0

The following sections describe the earlier campaign only. Its infrastructure hold was resolved. The current status appears above.

Captured before the original recovery run.

The [case matrix](TEST_CASE_MATRIX.md) maps each range below to every method. The XML had no suite timestamp attribute. Times are file modification times in IST (UTC+05:30). All suites used Java 17.0.11. No historical launcher exit codes or wall times were inferred. Suite seconds are summed XML durations and exclude build overhead.

| Run | Scope | Unit | Integration | Tests | Passed | Failures | Errors | Skipped | Suite seconds |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| H1 | Earlier standalone unit reports | 9 | 0 | 9 | 9 | 0 | 0 | 0 | 0.372 |
| H2 | 11.21.2 | 9 | 9 | 18 | 18 | 0 | 0 | 0 | 28.537 |
| H3 | 11.21.3 cumulative | 16 | 18 | 34 | 34 | 0 | 0 | 0 | 57.420 |

All 15 historical XML files matched the corresponding methods, classes and counts. H1 is attributed by membership. H2 and H3 match the guarded manifest. The latest suite contains 34 distinct methods across seven classes.

| Run | XML last written (IST) | Suite | Method IDs | Passed | Suite seconds |
|---|---|---|---|---:|---:|
| H1 | 2026-12-08 12:23:45.836 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.129 |
| H1 | 2026-12-08 12:23:45.880 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.054 |
| H1 | 2026-12-08 12:23:46.056 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.189 |
| H2 | 2026-12-08 13:54:02.877 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.166 |
| H2 | 2026-12-08 13:54:02.913 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.054 |
| H2 | 2026-12-08 13:54:03.132 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.22 |
| H2 | 2026-12-08 13:54:30.534 | `integration.FlywayMigrationIT` | FLY-01 … FLY-03 | 3 | 18.668 |
| H2 | 2026-12-08 13:54:39.964 | `repository.PostgresPersistenceIT` | JPA-01 … JPA-06 | 6 | 9.429 |
| H3 | 2026-12-08 14:52:05.502 | `security.JwtValidationUnitTest` | JWT-01 … JWT-07 | 7 | 2.831 |
| H3 | 2026-12-08 14:52:05.531 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.024 |
| H3 | 2026-12-08 14:52:05.552 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.05 |
| H3 | 2026-12-08 14:52:05.737 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.178 |
| H3 | 2026-12-08 14:52:36.554 | `integration.FlywayMigrationIT` | FLY-01 … FLY-03 | 3 | 22.903 |
| H3 | 2026-12-08 14:52:47.231 | `repository.PostgresPersistenceIT` | JPA-01 … JPA-06 | 6 | 10.688 |
| H3 | 2026-12-08 14:53:07.978 | `security.AuthenticationIT` | AUTH-01 … AUTH-09 | 9 | 20.746 |

## Report locations

Under `portfolio-backend/target/`, H1 used `surefire-reports/`. H2, F2 and R2 use `approved-11.21.2/`, H3 and R3 use `approved-11.21.3/`. Each guarded directory contains `surefire-reports/` for unit tests and `failsafe-reports/` for integrations. The case matrix lists exact XML filenames. A new run replaces its generated directory. Retain sanitized metadata here before rerunning. Never commit raw reports.

## Initial attempt before correction on 16 December 2026

**PARTIAL.** 11.21.2 passed all functional checks. 11.21.3 was held at this point due to Docker host binding. R2 and R3 below supersede this checkpoint.

| Run | Unit | Integration | Tests | Passed | Failures | Errors | Skipped | Exit | Wall seconds | XML suite seconds |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| F2 · 11.21.2 | 9 | 9 | 18 | 18 | 0 | 0 | 0 | 0 | 85.991 | 30.057 |
| F3 · 11.21.3 | — | — | Held | — | — | — | — | — | — | — |

F2 ran from 20:24:50.964 to 20:26:16.955 IST. Maven reported 34.038 s for compilation and 45.992 s for verification. All five fresh XML files fell inside the execution window. Both the launcher and an independent comparison against its manifest verified the file, suite, class and method names, individual outcomes and totals. The Failsafe summary confirmed nine completed integrations. Compiled output contained the five expected top-level test classes plus `support.IsolatedTestEnvironment`. Both deferred classes were absent from compilation and execution.

| Run | XML last written (IST) | Suite | Method IDs | Passed | Suite seconds |
|---|---|---|---|---:|---:|
| F2 | 2026-12-16 20:25:37.892 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.176 |
| F2 | 2026-12-16 20:25:37.985 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.093 |
| F2 | 2026-12-16 20:25:38.292 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.324 |
| F2 | 2026-12-16 20:26:04.934 | `integration.FlywayMigrationIT` | FLY-01 … FLY-03 | 3 | 18.513 |
| F2 | 2026-12-16 20:26:15.886 | `repository.PostgresPersistenceIT` | JPA-01 … JPA-06 | 6 | 10.951 |

## Infrastructure observations and cleanup

F2 used four dedicated PostgreSQL containers. JDBC connected to localhost on dynamic ports 53112, 53309, 61953 and 55508. During F2, Docker listed PostgreSQL port 53112 and Ryuk port 53109 on both `0.0.0.0` and `[::]`. This fails a loopback-only host binding requirement. Remote reachability was not tested. The original helper checked the JDBC destination only. The owner held F3 pending correction. Only the first database binding was sampled live. The other three ports are known from JDBC logs only.

Docker events recorded creation and destruction of four PostgreSQL containers and one Ryuk. No residual test container or observed JUnit temporary directory remained. Before and after inventories matched for all four networks, three volumes and three existing containers. `portfolio-postgres` and `portfolio-redis` stayed running and `redis-server` stayed exited. No manual cleanup or changes to these resources were needed.

## Environment and guardrails

- Windows 11 amd64, Windows PowerShell 5.1.26100.10248, Oracle JDK 17.0.11, Maven Wrapper 3.3.4 (only-script), Apache Maven 3.10.2, Surefire and Failsafe 3.6.1, Spring Boot 4.2.0.
- Docker Desktop Linux context `desktop-linux`, client and engine 29.10.2, Testcontainers 2.0.5, PostgreSQL 18.7 and Ryuk 0.14.0.
- `approved-11.21.2` allowlists compilation, Surefire and Failsafe. The 11.21.3 launcher selection combines both approved profiles. The separate manual profile was inactive. The launcher cleans only its phase directory and checks top-level classes before execution.
- `support.IsolatedTestEnvironment` validates the running container, generated database name, mapped non-default local port and generated credentials. The restricted Spring context removes inherited property sources, loads only `application-test.yaml`, checks the sole active profile `test`, uses temporary local media and a synthetic signing key, and disables bootstrap, cache, mail and cloud configuration. Flyway clean is disabled and JPA validates the schema. Authentication fixtures use synthetic administrators and mocked notifications when that suite runs.
- Guard and log review showed no development database, Redis, live email, cloud or production use. No network traffic capture was performed.

## Known warnings and preflight

During initial recovery the sandbox could not access Docker or start the cached wrapper. Both version checks succeeded with local access. Default Windows script policy refused the first 11.21.2 invocation before Maven started. The guarded runs used an isolated Windows PowerShell process with RemoteSigned and the unchanged launcher. No persistent policy change was made.

Maven received HTTP 401 responses fetching prefix metadata from Flyway community and MavenFeed repositories. These were build-time remote requests. The approved goals completed successfully. The synthetic V19 migration failure and SQL states 23001 and 23505 are expected rollback and constraint checks (FLY-03, JPA-02 and JPA-03). Git warned about future LF to CRLF conversion on existing Java files. No conversion was performed.

## RISK-09A correction on 16 December 2026

The JDBC destination and Docker host binding are separate controls. Inspection of installed Testcontainers 2.0.5 showed that `ContainerDef` requested an empty binding by default. Docker consequently published ports on wildcard host interfaces. `GenericContainer` discovers `CreateContainerCmdModifier` providers through Java ServiceLoader and applies them after preparing the port configuration but before executing the create command. Ryuk extends this class and retains the bindings. Docker Java 3.7.1 serializes `Ports.Binding.bindIp` with an empty host port, leaving Docker to allocate it.

Two changes under `portfolio-backend/` corrected the test infrastructure.

- Modified `src/test/java/com/souvik/portfolio_backend/support/IsolatedTestEnvironment.java`. The nested `LoopbackPorts` provider applies `127.0.0.1` to dynamic bindings while retaining each container port, protocol and mapping count. It rejects fixed host ports and publish-all. The helper checks provider discovery before constructing the container and verifies the inspected PostgreSQL binding against its mapped port before returning the environment. Existing JDBC restrictions and cleanup remain active.
- Created `src/test/resources/META-INF/services/org.testcontainers.core.CreateContainerCmdModifier` to register the provider on the test classpath. Using a nested provider preserves the guarded top-level class allowlist. The launcher, POM, application profiles, production code and Docker configuration were unchanged.

A separate read-only Docker event monitor inspected each new container as it started. Its initial preflight stopped before launching Maven because the Docker event template required `Actor.ID`. Both corrected runs used that field. The monitor is external to the launcher. Future runs should repeat the independent inspection for Ryuk and any additional containers.

## Corrected regression baseline

**PASS** on 16 December 2026, branch `main`, commit `ee727f0a3427337c840bf0865b383a2f9a77c698` with the uncommitted changes listed in [testing progress](TESTING_PROGRESS.md). Each invocation used the unchanged `scripts/test-approved.ps1` with only the registered phase argument. R3 began after R2 functional results, Docker bindings and cleanup were accepted.

| Run | Phase | Start to finish (IST) | Unit | Integration | Tests | Passed | Failed | Errors | Skipped | Exit | Wall seconds | XML suite seconds |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| R2 | 11.21.2 | 20:58:20.233 – 21:00:40.140 | 9 | 9 | 18 | 18 | 0 | 0 | 0 | 0 | 139.907 | 51.372 |
| R3 | 11.21.3 | 21:01:06.658 – 21:03:01.651 | 16 | 18 | 34 | 34 | 0 | 0 | 0 | 0 | 114.993 | 74.486 |

R3 repeats every R2 case and adds 16. There are 34 unique methods. The launcher verified the compiled top-level allowlists before testing. Both outputs included the helper, nested provider and matching service descriptor. Neither manual class was compiled or run. Independent XML checks confirmed exact filenames, suite classes, method sets, individual results, counters and timestamps inside each launcher window. Failsafe summaries reported 9 and 18 completed integrations respectively.

| Run | XML last written (IST) | Suite | Method IDs | Passed | Suite seconds |
|---|---|---|---|---:|---:|
| R2 | 2026-12-16 20:59:28.976 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.465 |
| R2 | 2026-12-16 20:59:29.071 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.178 |
| R2 | 2026-12-16 20:59:29.598 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.533 |
| R2 | 2026-12-16 21:00:17.458 | `integration.FlywayMigrationIT` | FLY-01 … FLY-03 | 3 | 28.971 |
| R2 | 2026-12-16 21:00:38.700 | `repository.PostgresPersistenceIT` | JPA-01 … JPA-06 | 6 | 21.225 |
| R3 | 2026-12-16 21:01:39.943 | `security.JwtValidationUnitTest` | JWT-01 … JWT-07 | 7 | 2.89 |
| R3 | 2026-12-16 21:01:39.981 | `security.TokenSecretsTests` | TOK-01 … TOK-03 | 3 | 0.061 |
| R3 | 2026-12-16 21:01:40.082 | `service.EmailTemplateTests` | TPL-01 … TPL-03 | 3 | 0.108 |
| R3 | 2026-12-16 21:01:40.337 | `service.MediaFileValidationTests` | MED-01 … MED-03 | 3 | 0.264 |
| R3 | 2026-12-16 21:02:08.192 | `integration.FlywayMigrationIT` | FLY-01 … FLY-03 | 3 | 19.041 |
| R3 | 2026-12-16 21:02:19.972 | `repository.PostgresPersistenceIT` | JPA-01 … JPA-06 | 6 | 11.785 |
| R3 | 2026-12-16 21:03:00.307 | `security.AuthenticationIT` | AUTH-01 … AUTH-09 | 9 | 40.337 |

**AUTH-DEF-001 passed.** R3 included `rejectsIncorrectOrMissingClaims`, `rejectsNullAndMalformedIssuedAt` and `rejectsInvalidJwtFixturesThroughSecurityFilter`. These cover missing, null and malformed issued-at claims through decoding and HTTP rejection. The filter check also confirmed valid access still worked.

### Docker inspection and teardown

The monitor compared each container's requested HostConfig port bindings against effective NetworkSettings ports. Every request specified `127.0.0.1`, an empty host port and publish-all disabled. Every actual mapping had exactly one IPv4 loopback address and a Docker-assigned port. No additional containers started. Create, start and destroy events matched each inspected ID. No external reachability tests were performed.

| Run | Container ID | Image | Target | Observed host binding | Cleanup |
|---|---|---|---|---|---|
| R2 | `91cbfc38ebf6` | testcontainers/ryuk:0.14.0 | 8080/tcp | `127.0.0.1:62178` | Destroyed |
| R2 | `3a860c84b9f0` | postgres:18.7 | 5432/tcp | `127.0.0.1:62182` | Destroyed |
| R2 | `0467242e26f4` | postgres:18.7 | 5432/tcp | `127.0.0.1:62375` | Destroyed |
| R2 | `e2b9b38d8ec8` | postgres:18.7 | 5432/tcp | `127.0.0.1:62491` | Destroyed |
| R2 | `7b254b3a8c8d` | postgres:18.7 | 5432/tcp | `127.0.0.1:62520` | Destroyed |
| R3 | `92e15f984967` | testcontainers/ryuk:0.14.0 | 8080/tcp | `127.0.0.1:52452` | Destroyed |
| R3 | `7084d1ba74df` | postgres:18.7 | 5432/tcp | `127.0.0.1:52456` | Destroyed |
| R3 | `f89cc57cd8b5` | postgres:18.7 | 5432/tcp | `127.0.0.1:52647` | Destroyed |
| R3 | `d4a2e97cf59b` | postgres:18.7 | 5432/tcp | `127.0.0.1:52761` | Destroyed |
| R3 | `9d0d8a93e1c5` | postgres:18.7 | 5432/tcp | `127.0.0.1:52790` | Destroyed |
| R3 | `a716e2e2ee05` | postgres:18.7 | 5432/tcp | `127.0.0.1:61235` | Destroyed |

The three development container IDs, states and ports were unchanged after each run. The original four networks and three volumes matched the preflight inventory. No test volumes, containers or observed JUnit temporary directories remained. Both phases used the isolated test profile for Spring contexts. No live application provider or development database use was observed.

## Historical acceptance and follow-up

The original working tree passed R2 and R3. Subsequent work is recorded above.
