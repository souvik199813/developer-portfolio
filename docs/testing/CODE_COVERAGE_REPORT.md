# Backend code coverage

On 16 December 2026, corrected runs R2 and R3 produced functional results for 34 distinct methods. Neither produced a line or branch measurement artifact. The build has no JaCoCo integration. Test counts and assertion outcomes cannot establish line or branch coverage.

| Area | Lines | Branches |
|---|---|---|
| Overall | UNMEASURED | UNMEASURED |
| Controllers | UNMEASURED | UNMEASURED |
| Services | UNMEASURED | UNMEASURED |
| Repositories | UNMEASURED | UNMEASURED |
| Authentication | UNMEASURED | UNMEASURED |
| Security | UNMEASURED | UNMEASURED |
| Password recovery | UNMEASURED | UNMEASURED |
| Media validation | UNMEASURED | UNMEASURED |
| Email | UNMEASURED | UNMEASURED |
| Redis | UNMEASURED | UNMEASURED |
| Exception handling | UNMEASURED | UNMEASURED |
| Publishing and cache | UNMEASURED | UNMEASURED |
| Core business services | UNMEASURED | UNMEASURED |

## Proposed targets

These proposals have no effect on build success or release approval.

| Scope | Metric | Proposal |
|---|---|---:|
| Overall | Lines | 80% |
| Overall | Branches | 70% |
| Authentication and security | Lines | 90% |
| Password recovery | Lines | 90% |
| Media validation | Lines | 90% |
| Core business services | Lines | 85% |
| Controllers | Lines | 85% |
| Publishing and cache | Lines | 85% |

When instrumentation is separately authorized, record the commit, working-tree state, suite, tool version, included classes, exclusions, date, covered and total counts, and report location. Combine unit and integration execution data by class before calculating percentages. Keep missing metrics UNMEASURED. See the [execution report](FINAL_TEST_EXECUTION_REPORT.md) for functional results.
