# ATF J1 — active feedback register

## At a glance

This register tracks reproducible gaps in J1 code, documentation, and consumer
acceptance. J1 consumes the versioned libraries listed in [`lib`](../../lib/README.md);
record library observations by coordinate, version, hash, and local reproducer.

<a id="current-feedback"></a>

## Active findings

| Finding | Local owner | Next evidence |
|---|---|---|
| [J1-PUBLIC-EVIDENCE-BINDING](ATF_Reporting_Feedback.md#j1-public-evidence-binding) | Evidence publication | reject foreign launch stamps, changed native cases and evidence moved to the wrong phase |
| [AUTOEX-UI-CART-CONFIRMATION-2026-11-19](ATF_Consumer_Business_Test_Focus_Feedback.md#autoex-ui-cart-confirmation-2026-11-19) | AutoEx purchase journey | monitor; on recurrence compare the modal and network trace with the focused fresh-browser Extent run |
| [J1-SHOP-COMPONENT-SUITE-BROWSER-BUDGET-2026-11-25](ATF_Reporting_Feedback.md#j1-shop-component-suite-browser-budget-2026-11-25) | Shop test-suite boundary | separate page-free invariants; keep the original 1,100 ms limit and qualify every browser case |
| [J1-RECOVERY-IDE-REPORT-PARITY-2026-11-22](ATF_Reporting_Feedback.md#j1-recovery-ide-report-parity-2026-11-22) | Consumer launch configuration | run both recovery components from IntelliJ and validate those emitted artifacts with the existing browser acceptance |

<details>
<summary><strong>Current test-change scope</strong></summary>

```yaml
testChanges:
  - id: J1-DOC-BASELINE-NAVIGATION-EN
    status: ACTIVE
    base: ae64d2ae0b2ec9833e36b167cfa012b95a6ba253
    expires: 2027-01-03
    reason: Keep the J1 operating and original evidence routes visible before historical controls.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-DOC-BASELINE-NAVIGATION-RO
    status: ACTIVE
    base: 5e2cd50eb4eaeb342c1d3b92047fd47af89c783b
    expires: 2027-01-03
    reason: Keep the J1 operating and original evidence routes visible before historical controls.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-EN
    status: ACTIVE
    base: 34b7dd1374ea979d8deeddf99d5ba59a7e21421d
    expires: 2027-01-03
    reason: Make the original component inputs and business verdicts auditable from the public reports.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
  - id: J1-COMPONENT-BUSINESS-EVIDENCE-RO
    status: ACTIVE
    base: 7400038628da2b16bd9b98447c1f0d1798e54335
    expires: 2027-01-03
    reason: Make the original component inputs and business verdicts auditable from the public reports.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-test-practice-shop -am -Dtest=ShopOrderEvidenceComponentTest,AutoExPurchaseBusinessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/journey/AutoExPurchaseBusinessComponentTest.java
```

</details>

## Deferred AI design backlog

[AI evaluator and workflow gaps](README_AI_Evaluation.md) remain open design
criteria, outside the current maintenance priority order. The delivered
comparator is separate from the proposed ledger, lifecycle and report projection.

<a id="j1-doc-baseline-navigation"></a>

## Current contract owners

| Contract | Owner |
|---|---|
| Library identity and local acceptance | [Library catalog](../../lib/README.md) and module tests |
| Reporting and launch evidence | [Testing guide](../execution/ATF_Testing_Guide.md) and consumer module READMEs |
| Complete screenshot evidence | [Capture contract](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentation and language editions | [Documentation standard](../practices/README_Atf_DocumentationBestPractices.md) |
| Test-change decisions | [Test-change workflow and original evidence](../governance/ATF_Test_Changes_Baseline.md#baseline-evidence-index) |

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

Governance Kit G6 reads XML and native report facts. J1 owns the required compiled classes, freshness, provenance and execution verdicts.

- All 274 tests in the native selection passed with zero errors or skips. The original cases cover duplicate properties, unassigned findings and SpotBugs inventories with missing, duplicate, foreign or repaired classes.
- The same source rejected an evidence output inside the checkout with `TEST-PROOF-OUTPUT`. The recorder verified the positive and negative XML and bound the archive to the control.
- The executed source was `c054f3ba21814618d7fc4176fbb618c488acdddc`. The archive SHA-256 is `87ebd0765d835f48204aaf0d66c42a42e196e844cfe90bc0b63a0e189d91e755`.

The [verified control](../governance/ATF_Test_Changes_Baseline.md#j1-quality-governance-adoption-20261203) retains the review base and original selection.

<details>
<summary><strong>Governance Kit publication control</strong></summary>
```yaml
testChanges:
  - id: J1-GOVERNANCE-KIT-G19
    status: ACTIVE
    base: 9bf9d7344c1d2b42138ade613c6d9aeffbc55bd2
    expires: 2027-01-03
    reason: Select the qualified producer pair and retain the local governance and binary admission.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml

```

</details>

<details>
<summary><strong>Review control for the canonical testing strategy</strong></summary>

```yaml
testChanges:
  - id: J1-ATLAS-TESTING-STRATEGY-EN
    status: ACTIVE
    base: 64fdff6e9aaad589ef405cb8ad6cbcd2915ca600
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=64fdff6e9aaad589ef405cb8ad6cbcd2915ca600" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-ATLAS-TESTING-STRATEGY-RO
    status: ACTIVE
    base: 2f6449f0e7727ff8fc3a46604cf3846ee0551182
    expires: 2027-01-03
    reason: Verify the canonical testing strategy and preserve existing documentation routes.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=2f6449f0e7727ff8fc3a46604cf3846ee0551182" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

## J1-PACKAGE-COHESION-20261209

The Playwright boundary already reviews nine named Java files. Qualify the same exact membership through the published Governance Rules package policy and apply the shared size decision to the reactor test source sets. The existing native test exercises growth, same-size substitution and repair.
