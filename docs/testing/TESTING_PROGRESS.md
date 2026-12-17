# Backend automated testing progress

## CI-DEF-001 · GitHub Actions inherited MAVEN_ARGS conflict

**Local correction verified, GitHub execution pending.**

On 17 December 2026, the first reported GitHub run for `e28b7d4` failed before Maven. Only the guarded PowerShell child now receives an environment copy without `MAVEN_ARGS`. YAML parsing, both embedded Python syntax checks, child and parent environment probes, direct launcher rejection, synthetic Docker monitoring and `git diff --check` passed locally. See the [defect record](DEFECT_REGISTER.md#ci-def-001).

The next check is a new GitHub run on a revision containing the correction. No Maven suite or live Docker run was repeated for this change. The results below are from the earlier local campaign.

## Local guarded automation PASSED · Final backend acceptance PENDING

The two cumulative selections each verified 120 distinct cases (33 unit and 87 integration) across 22 classes. This is 113 Java methods, including one with eight parameterized invocations. The original 34 passed alongside 86 new cases. Both excluded manual classes remain deferred. No production code changed.

The campaign ran on `main` from `18cf469` and was committed as `e28b7d4`. Last completed local execution 11.21.18 at 2026-12-17 10:53:14 IST. RISK-01, RISK-02 and the missing snapshot projection tests remain separate follow-up items.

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

See [execution details](FINAL_TEST_EXECUTION_REPORT.md#automated-campaign-from-18cf469), [case membership](TEST_CASE_MATRIX.md#automated-campaign-from-18cf469) and [issue history](DEFECT_REGISTER.md#automated-campaign-from-18cf469). See also [coverage](CODE_COVERAGE_REPORT.md) and [resume instructions](RESUME_INSTRUCTIONS.md).


## Prior milestones

11.21.1 unit testing, 11.21.2 PostgreSQL and 11.21.3 authentication all PASSED in recovery. Their 34 distinct methods passed again in both cumulative runs. The 16 December ledger and source hashes remain in commit `18cf469`.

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
