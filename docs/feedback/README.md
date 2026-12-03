# ATF J1 — active feedback register

## At a glance

This register tracks reproducible gaps in J1 code, documentation, and consumer
acceptance. J1 consumes the versioned libraries listed in [`lib`](../../lib/README.md);
record library observations by coordinate, version, hash, and local reproducer.

## Active findings

| Finding | Local owner | Next evidence |
|---|---|---|
| [AUTOEX-UI-CART-CONFIRMATION-2026-11-19](ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) | AutoEx purchase journey | monitor; on recurrence compare the modal and network trace with the focused fresh-browser Extent run |
| [J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25](ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) | Shop test-suite boundary | separate page-free invariants; keep the original 1,100 ms limit and qualify every browser case |
| [J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22](ATF_Reporting_Feedback.md#j1-recovery-ide-report-parity-2026-11-22) | Consumer launch configuration | run both recovery components from IntelliJ and validate those emitted artifacts with the existing browser acceptance |

## Deferred AI design backlog

[AI evaluator and workflow gaps](README_AI_Evaluation.md) remain open design
criteria, outside the current maintenance priority order. The delivered
comparator is separate from the proposed ledger, lifecycle and report projection.

## Current contract owners

| Contract | Owner |
|---|---|
| Library identity and local acceptance | [Library catalog](../../lib/README.md) and module tests |
| Reporting and launch evidence | [Testing guide](../execution/ATF_Testing_Guide.md) and consumer module READMEs |
| Complete screenshot evidence | [Capture contract](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentation and language editions | [Documentation standard](../practices/README_Atf_DocumentationBestPractices.md) |

## Record a library observation

1. Reproduce it in the smallest affected J1 test against the selected physical
   JAR.
2. Record the Maven coordinate, version, JAR/POM hashes, expected and observed
   behavior, and report path when applicable.
3. Keep application policy and adapter findings with the local module. Describe
   library behavior through its published guide and the evidence J1 can inspect.

## Closure and history

Move a stable rule into the relevant README and remove a feedback item only when
its closure evidence passes. Verified test-change controls and their Git bases
remain in the [baseline](../governance/ATF_Test_Changes_Baseline.md); do not infer a new run
from a copied folder or a renamed artifact.

## Shared governance hardening

The shared library owns source admission, batch syntax facts and direct dependency interpretation. Local wrappers retain module policies, native identities and the original execution-proof protocol.

| Priority 1–100 | Maturity 1–100 | Remaining acceptance |
|---|---|---|
| 88 | 84 | Qualify the selected pair, retained negative/repaired controls and both documentation editions |

The [canonical GOV-006 receipt identity](../../lib/README.Governance.md#publication-evidence) records all 626 admitted files: 25.949→7.056 seconds and 626→1 tasks, with stable source/fact/finding digests under a neutral profile. J8 shows no speedup; summed heap-pool peaks grow roughly 2× on larger cohorts and do not represent RSS or simultaneously live heap. Local native/source-proof acceptance remains pending.

The implementation is under review. No fresh native pass or link-coverage claim is recorded before execution.

<details>
<summary>Control — source governance update</summary>

```yaml
testChanges:
  - id: J1-SHARED-GOVERNANCE-HARDENING-20261202
    status: ACTIVE
    base: f7472ee20c2e798f17132c7765a1fc93394e9901
    expires: 2026-12-16
    reason: Share batch source analysis and literal dependency rules while retaining native controls and local policy.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraph.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraphTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/JavaMethodSpacing.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PublicationPairAcceptance.java
```

</details>
