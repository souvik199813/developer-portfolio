# Resume backend testing

**Recovery baseline PASS through 11.21.3.** RISK-09A is resolved in the uncommitted working tree. Preserve both test infrastructure files. Final acceptance is PENDING. Wait for explicit authorization before 11.21.4.

## Read first

1. [Testing progress](TESTING_PROGRESS.md) gives the canonical checkpoint, phase matrix and baseline hashes.
2. [Execution report](FINAL_TEST_EXECUTION_REPORT.md) distinguishes December 8 evidence from December 16 results and describes the binding correction.
3. [Test case matrix](TEST_CASE_MATRIX.md) gives the exact approved membership and planned groups.
4. [Defect register](DEFECT_REGISTER.md) records AUTH-DEF-001 and RISK-01 through RISK-08, resolved RISK-09A and open RISK-09B.
5. [Coverage report](CODE_COVERAGE_REPORT.md) distinguishes unmeasured results from proposed targets.
6. Use this document for restart checks, current restrictions and the handoff prompt.

## Checkpoint

- Root is `C:\Development\Projects\developer-portfolio`. Backend is `C:\Development\Projects\developer-portfolio\portfolio-backend`.
- Expected branch is `main` at `ee727f0a3427337c840bf0865b383a2f9a77c698`. At handoff there are 15 pre-existing unstaged Java formatting edits, one unstaged modification to the isolated test helper, one untracked ServiceLoader descriptor, six untracked Markdown files under `docs/testing/` and no staged changes. Preserve all work. Compare hashes with the progress document. Report drift before executing.
- On 16 December 2026, corrected run R2 passed 18/18 and R3 passed 34/34 cumulative. All eleven container bindings and cleanup checks passed. The last successful phase is 11.21.3. Phases 11.21.4 through 11.21.18 still require work.
- Use Windows PowerShell, Git, JDK 17, the checked-in Maven Wrapper, a local Maven cache or approved repository access and Docker Desktop with Linux containers. See the execution report for verified versions.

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

## Registered commands for later authorized use only

Run from the backend directory. The launcher accepts only these phases. The default Windows policy blocked direct script loading during recovery. An approved child process using `powershell.exe -NoProfile -NonInteractive -ExecutionPolicy RemoteSigned -File` followed by the same script and phase arguments worked without changing persistent policy.

```powershell
.\scripts\test-approved.ps1 -Phase 11.21.2
```

Require exit 0, five fresh suite files, 18 passes, no failures, errors or skips, exact classes and methods, verified loopback-only publication for PostgreSQL and Ryuk, and cleanup. Stop on any discrepancy. Proceed to the second command only if authorized and the first phase meets every criterion.

```powershell
.\scripts\test-approved.ps1 -Phase 11.21.3
```

Require exit 0, seven fresh suite files and 34 cumulative passes with zero failures, errors or skips. Check JWT-05, JWT-07 and AUTH-09 explicitly. Recheck isolation, teardown, Git status and original hashes. Update all applicable records without counting cumulative cases twice. Never substitute unrestricted Maven goals or relax a guard.

## Deferred manual workflow

Keep `PortfolioBackendApplicationTests` and `EmailProviderSmokeTests` out of automated compilation and execution. The POM documents deliberate single-class execution in STS or the separate `manual-tests` profile with explicit class selection. Preserve the provider smoke test opt-in. Neither manual class is approved for recovery. Do not send email or access live services.

## Exact next task

Await explicit approval for 11.21.4 administrator management and RISK-09B. The existing launcher only registers 11.21.2 and 11.21.3. Future work must preserve exact membership checks, loopback isolation and both manual exclusions.

## Reusable Codex continuation prompt

> Resume developer-portfolio backend testing from docs/testing/RESUME_INSTRUCTIONS.md. Read all six tracking documents. Verify branch, HEAD, working-tree hashes, the test-only modifier and service descriptor, and Docker inventory. Preserve all existing edits. Recovery through 11.21.3 passed with 34 cumulative cases, including AUTH-DEF-001. RISK-09A is resolved. RISK-09B remains open. Only begin 11.21.4 or extend the guards if I explicitly authorize that work. Keep the manual classes excluded, preserve development infrastructure and record only sanitized evidence. Do not stage, commit or push without authorization.
