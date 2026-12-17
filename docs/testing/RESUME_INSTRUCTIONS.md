# Resume backend verification

## CI-DEF-001 · GitHub Actions inherited MAVEN_ARGS conflict

**Local correction verified, GitHub execution pending.**

Branch `main` at `e28b7d4` includes the 120-case backend suite. The first reported GitHub run stopped before Maven. The pending changes are limited to `.github/workflows/backend-verify.yml` and the defect register, progress and resume documents. The workflow removes only `MAVEN_ARGS` from the guarded child's environment copy. Preserve the [launcher checks](DEFECT_REGISTER.md#ci-def-001) and do not log environment values.

Check a new pull request or main-branch run containing the workflow change. Rerunning the original revision would use the old workflow. Confirm that `guarded-build` passes the environment check, verifies all 33 unit and 87 integration cases, observes loopback bindings and teardown, verifies the WAR and uploads the sanitized test summaries and JaCoCo reports. Record the run URL, commit and outcome before changing status. Phase 11.22 has not started. Final acceptance remains PENDING.

## Local campaign

Read TESTING_PROGRESS, TEST_CASE_MATRIX, DEFECT_REGISTER, CODE_COVERAGE_REPORT, FINAL_TEST_EXECUTION_REPORT and this file under `docs/testing/` first. The historical checkpoint at ee727f0 is superseded. The master instruction authorizes backend automation through 11.21.18 only. Preserve all changes and both manual exclusions.

Root is `C:\Development\Projects\developer-portfolio`. Backend is `C:\Development\Projects\developer-portfolio\portfolio-backend`.

Last completed local execution was 11.21.18 at 2026-12-17 10:53:14 IST. See the [execution report](FINAL_TEST_EXECUTION_REPORT.md) for the committed test inventory and local evidence.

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

> Resume CI-DEF-001. Inspect Git and the GitHub run for the revision containing the correction. Preserve the guarded launcher, all 120 cases, both manual exclusions and Docker isolation. Keep GitHub verification pending until the corrected run is observed. Do not commit, push, deploy or begin Phase 11.22.
