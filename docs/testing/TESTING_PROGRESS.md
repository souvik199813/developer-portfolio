# Developer Portfolio backend testing progress

**RECOVERY BASELINE PASS · 11.21.3 VERIFIED · Final backend acceptance PENDING**

Last updated 2026-12-16 21:04:21 IST (UTC+05:30). Branch `main`. Last verified commit `ee727f0a3427337c840bf0865b383a2f9a77c698`.

The backend uses Java 17, Spring Boot 4.2.0, MVC, Security and JWT, JPA/Hibernate, PostgreSQL, Flyway, Redis, mail, local and cloud media storage and Maven WAR packaging. Tests use JUnit, Mockito, Testcontainers, Surefire and Failsafe.

## Current checkpoint

On 16 December 2026, the guarded 11.21.2 rerun passed 18/18 and 11.21.3 passed 34/34 cumulative, with zero failures, errors or skips and both exits 0. All eleven container publications used dynamically allocated ports on 127.0.0.1. Teardown and development resource preservation passed for both runs. See the [execution report](FINAL_TEST_EXECUTION_REPORT.md#corrected-regression-baseline) for corrected runs R2 and R3 and the earlier isolation failure.

**Next action** — await authorization for 11.21.4 administrator management and the corresponding RISK-09B guard extensions. No phase is currently blocked by Docker host binding. No work on 11.21.4 has started.

## Phase matrix

Completed refers to evidence for that phase's defined tests. Partial means specific related checks exist with major scope remaining. Pending means no dedicated phase result is established. Blocked records an explicit hold. The recovery brief did not include the original phase-by-phase audit table. The classifications below are reconstructed from the approved inventory and XML and updated with the corrected baseline.

| Phase | Area | Status | Evidence or remaining scope |
|---|---|---|---|
| 11.21.1 | Maven compilation and unit testing | Completed | H1 unit evidence and R2 compilation with nine unit passes |
| 11.21.2 | PostgreSQL, Flyway and JPA | Completed | R2 passed 18 with five verified loopback bindings |
| 11.21.3 | Authentication and JWT | Completed | R3 passed 34 cumulative with six verified loopback bindings |
| 11.21.4 | Administrator management | Pending | No work started |
| 11.21.5 | Portfolio CRUD APIs | Pending | Repository checks do not establish API behavior |
| 11.21.6 | Publishing and snapshots | Partial | JPA-02 covers snapshot persistence only |
| 11.21.7 | Redis caching | Pending | Cache disabled in isolated context |
| 11.21.8 | Contact and email integration | Pending | Rendering and mocked calls provide no delivery evidence |
| 11.21.9 | HTML email templates | Partial | TPL-01 to TPL-03 cover escaping, link rejection and rendering |
| 11.21.10 | Password recovery | Pending | Authenticated password change is a separate workflow |
| 11.21.11 | Media APIs | Partial | MED-03 checks reference logic only. HTTP lifecycle pending |
| 11.21.12 | Image and PDF validation | Partial | MED-01 and MED-02 cover disguised input and valid PNG. PDF pending |
| 11.21.13 | Local and cloud storage | Pending | Temporary directories only |
| 11.21.14 | Validation and exception handling | Partial | R3 covers selected authentication errors and malformed requests |
| 11.21.15 | Security and authorization | Partial | R3 covers JWT, filters and roles. Full access matrix pending |
| 11.21.16 | Concurrency and performance | Partial | JPA locking and R3 authentication races covered. Performance pending |
| 11.21.17 | Integration and regression | Partial | Guarded regression through R3 only |
| 11.21.18 | Final Maven build and WAR verification | Pending | Earlier Maven verification does not establish final WAR acceptance |

## Defects, risks and deferred work

AUTH-DEF-001 passed fresh regression. RISK-09A is resolved. RISK-01 through RISK-08 and RISK-09B remain open in the [defect register](DEFECT_REGISTER.md). See the [case matrix](TEST_CASE_MATRIX.md) for membership, deferred classes and planned groups. `PortfolioBackendApplicationTests` and `EmailProviderSmokeTests` remain manual. [Coverage](CODE_COVERAGE_REPORT.md) is UNMEASURED. Follow the [resume instructions](RESUME_INSTRUCTIONS.md) before any further execution.

## Working-tree verification

At the start of the correction, 15 unstaged production Java formatting edits and six untracked testing documents were present. All 15 production hashes matched the prior checkpoint and remained unchanged. SHA-256 comparison also preserved the POM, launcher, application-test.yaml, 18 migrations and all other existing backend source and test files outside the approved helper.

The correction modifies `support/IsolatedTestEnvironment.java` under the Java test package and adds the untracked test resource `META-INF/services/org.testcontainers.core.CreateContainerCmdModifier`. The six documents in `docs/testing/` have been updated. There are 16 modified tracked files and seven untracked files. Nothing is staged.

Start and end hashes below are relative to `portfolio-backend/src/main/java/com/souvik/portfolio_backend/`.

| Java source | SHA-256 |
|---|---|
| `config/AdminBootstrapConfig.java` | `9894D9615CBEC7C5492F7E8AA72BF5575557F0B5656B1590EF923BFF4125068A` |
| `config/EmailConfig.java` | `66B82CF78FAF5AAAAEA6BB4FC8E3F4C78B273D0F0F2EA6E8642BEAC44BB992A4` |
| `config/JwtConfig.java` | `463E06606AA66E795ACCFB219A4CF1C3AC7C220CBE9101BBF123F30501F49B87` |
| `config/NotificationConfig.java` | `5D6CBDD331F5A403A312FE9DD6BB50115374AF303F22B010B83852ACED6BB1A9` |
| `controller/AuthController.java` | `B5A3DD46F5014BD238E2F485343457F2CA2A36C26BD65CA7F162AAB21C364358` |
| `controller/ContactController.java` | `9DA25DF0BD051681023A605B7B7E430CE9BFC2531FF79425CA829AB11578DC66` |
| `controller/MediaFileController.java` | `7B19BB7725B3269D69562E16DE0D7197B2A1D7E1B437B1C57149C81A971E0DD7` |
| `service/AuthService.java` | `D8953458FE535B9D85157AF6AD7EEC58C0E2DF8D7206D6E44974C9D978CD54CC` |
| `service/MediaFileService.java` | `95D8A6E4E9142173012765AC64DDFE4733E22F765C3EAC25DFE21EF3E0E7F160` |
| `service/PasswordResetService.java` | `DB7630B639ABAB5EE613E9264E9E1685772D4240143B2B7FE3EE6A164D74FBF1` |
| `service/impl/AchievementServiceImpl.java` | `2413231058A078FD3126B9567A4A0D60FD8CED5853311834F4EBEE313C18100E` |
| `service/impl/BlogPostServiceImpl.java` | `9063CD189787387CDD497DD0A4AD4A2B42AC8765E6E40341257D003B3A774638` |
| `service/impl/BlogTagServiceImpl.java` | `B95A779244FC6EBD7D9274BC7D1BB91E77A254864EF4C115BDCB95F8D1150D0E` |
| `service/impl/CertificationServiceImpl.java` | `D1B23B741F8C92E07AFB5D3FE0AB888AAAD0E0387F2BCE98B0859E27D56D6F26` |
| `service/impl/EducationServiceImpl.java` | `3165E187437F2DB73886487F02C07F8665586B1AA1FF4FAE97D0221EE3277CD3` |

## Update discipline

Preserve prior dated evidence in the execution report before generated files are replaced. Update results in the case matrix by stable case ID. Keep a single row per method. Revisit the register and coverage evidence, then refresh this checkpoint and the resume instructions. Record the tested commit and any working-tree differences. Keep secrets and raw execution logs out of the ledger.
