# Resume backend verification

Branch `main` at `18cf4694c47dea4f802c66004966f10320b1f9ed`. Last completed execution 11.21.18 at 2026-12-17 10:53:14 IST. **Next task** — Review RISK-01 and RISK-02 for separate design approval and prioritize the missing snapshot projection tests. Final acceptance PENDING.

Read TESTING_PROGRESS, TEST_CASE_MATRIX, DEFECT_REGISTER, CODE_COVERAGE_REPORT, FINAL_TEST_EXECUTION_REPORT and this file under `docs/testing/` first. The historical checkpoint at ee727f0 is superseded. The master instruction authorizes backend automation through 11.21.18 only. Preserve all changes and both manual exclusions.

Root is `C:\Development\Projects\developer-portfolio`. Backend is `C:\Development\Projects\developer-portfolio\portfolio-backend`.

Uncommitted work includes the POM, guarded launcher, IsolatedTestEnvironment, BackendFixture, RedisTestEnvironment, six tracking documents, .github/workflows/backend-verify.yml and these new test classes — AdministratorManagementIT, ContentApiIT, PublishingIT, PublicSnapshotCacheIT, ContactIT, EmailProviderUnitTest, EmailTemplateContractUnitTest, PasswordRecoveryIT, MediaApiIT, MediaDocumentUnitTest, MediaStorageUnitTest, ApiExceptionHandlingIT, SecurityBoundaryIT, BackendConcurrencyIT, PortfolioJourneyIT. Inspect Git for work in progress. See the execution report for command results and defect register for decisions.

## Read-only preflight

```powershell
Set-Location -LiteralPath 'C:\Development\Projects\developer-portfolio'
git branch --show-current
git rev-parse HEAD
git status --short --branch --untracked-files=all
git diff --cached --name-status
git diff --name-status
git diff --name-only | ForEach-Object { Get-FileHash -Algorithm SHA256 -LiteralPath $_ }
git diff --check
Set-Location -LiteralPath '.\portfolio-backend'
java -version
.\mvnw.cmd -v
docker context show
docker version
docker ps -a --format '{{.ID}} {{.Names}} {{.State}} {{.Ports}}'
docker network ls
docker volume ls
```

Review `pom.xml`, `scripts/test-approved.ps1`, `src/test/resources/application-test.yaml` and the isolated environment helper. Ensure the test profile and compiler lists remain restricted. Do not print environment values or raw reports. Capture sanitized XML membership, counts, durations and file timestamps before a clean build. Leave development containers, networks and volumes alone.

Check that `src/test/resources/META-INF/services/org.testcontainers.core.CreateContainerCmdModifier` registers the nested loopback provider. During an authorized rerun start monitoring Docker container start events before launching. Inspect HostConfig.PortBindings, HostConfig.PublishAllPorts and NetworkSettings.Ports for every new ID including Ryuk. Require explicit 127.0.0.1, empty requested port, dynamically allocated effective port and publish-all disabled. Stop on violations. Reconcile every ID with destroy events and compare inventories before accepting a result. The standalone monitoring step is separate from the launcher.

## Guarded commands

The completed campaign ran every selector 11.21.4 through 11.21.18 with only the Phase argument. Use the following from the backend directory for a future authorized rerun, after starting the observer. For this Windows host, use the child-process policy shown here. Check exit code, membership and cleanup before proceeding.

```powershell
powershell.exe -NoProfile -NonInteractive -ExecutionPolicy RemoteSigned -File .\scripts\test-approved.ps1 -Phase 11.21.17
powershell.exe -NoProfile -NonInteractive -ExecutionPolicy RemoteSigned -File .\scripts\test-approved.ps1 -Phase 11.21.18
```

See the [current report](FINAL_TEST_EXECUTION_REPORT.md) for the original commands and output paths. No routine rerun is needed. Initial 11.21.5 compilation and 11.21.16 manifest failures were corrected and rerun. Preserve manual testing only through STS or the separate explicit manual-tests profile. No external sends.

## Continuation prompt

> Resume the 18cf469 backend campaign. Read all six testing documents. Verify Git and isolation. Preserve all pending edits, the original 34 regressions and the manual exclusions. Run only registered guarded phases, monitor every Docker start, verify teardown and record every result. Do not deploy, commit or work on the frontend. Next task — Review RISK-01 and RISK-02 for separate design approval and prioritize the missing snapshot projection tests.
