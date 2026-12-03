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

## Shared governance maintenance

J1 retains its module policies, native identities and original execution-proof protocol while consuming the selected shared library.

- **Acceptance:** g3 passed all 274 native tests in each edition, preserving the original oracles, with no failures, errors or skipped tests.
- **Evidence:** the original gate refused a scope file inside the checkout. The unchanged recorder accepted both archives; their identities remain in the [verified control](../governance/ATF_Test_Changes_Baseline.md#j1-shared-governance-hardening-20261202). Earlier runs remain external diagnostics.
- **Correction:** consumer oracles exposed an annotation-fragment identity defect. Shared g3 preserves logical names, nested composition and cycle handling, and rejects name/package drift. The documentation relationship rule remains unchanged.

The [canonical GOV-006 receipt identity](../../lib/README.Governance.md#publication-evidence) describes the captured 626-source cohort under a neutral profile:

- 25.949→7.056 seconds and 626→1 compiler tasks; source, fact and finding digests remain stable.
- The smallest benchmark cohort shows no speedup; no fixed performance threshold is promised.
- Summed heap-pool peaks grow roughly 2× on larger cohorts; this metric is neither RSS nor simultaneously live heap.

## Shared quality-mechanism adoption

The review identified duplicate XML decoding and native-report reconciliation. The proposed adapters reuse the selected library and retain J1 policy.

Native qualification and the original execution archive are still required. The g3 results above remain historical; they do not qualify these changes.

<details>
<summary><strong>Technical control — quality-mechanism adoption</strong></summary>

```yaml
testChanges:
  - id: J1-QUALITY-GOVERNANCE-ADOPTION-20261203
    status: ACTIVE
    base: 5e9b60b6ca303a7b551886e68de8d2816608954b
    expires: 2026-12-17
    reason: Delegate secure XML, native-report facts and individual file hashes to the common library. Preserve local provenance, source and bytecode rules, positive/rejection verdicts, original native declarations and portable Java source-file launch.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReports.java
      - atf-tests/src/test/java/atf/api/tests/governance/quality/QualityReportsGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceReports.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/TestChangeEvidenceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>

### ClassStats adoption review

The candidate model now exposes `ClassStats.class` with original duplicates. The adapter retains J1 required-class policy and scope diagnostics.

- Verify omitted selected class, duplicates masking omission, foreign entry and repaired inventory inside the existing native method.
- Native qualification and the original execution proof remain required before closure.
