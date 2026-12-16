# Backend execution report

**Corrected baseline PASS · Final backend acceptance PENDING.** See [R2 and R3 results](#corrected-regression-baseline). This record covers only the approved regression baseline.

## Historical evidence captured before execution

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

## Acceptance and follow-up

RISK-09A is resolved on this working tree. [RISK-01 through RISK-08 and RISK-09B](DEFECT_REGISTER.md) remain open. [Coverage](CODE_COVERAGE_REPORT.md) remains UNMEASURED. Full-context and email smoke verification remain deferred. Await authorization for the next phase and guard extensions. 11.21.4 has not started. Final backend acceptance remains PENDING.
