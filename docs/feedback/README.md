# ATF J1 feedback

## At a glance

Find the remaining maintenance items, who owns them and what evidence closes them.

<a id="current-feedback"></a>

## Active findings

| Finding | Status | Priority / 100 | Next check |
|---|---|---:|---|
| [IntelliJ report parity](ATF_Reporting_Feedback.md#intellij-report-parity) | Deferred | 47 | Validate the Shop and AutoEx reports with the existing browser checks when IntelliJ is available. |

**Priority scale.** Impact 40 + remaining gap 30 + feasibility 20 + documentation debt 10.

[AI design backlog](README_AI_Evaluation.md) remains deferred outside the maintenance ranking.

<a id="j1-doc-baseline-navigation"></a>

## Current contract owners

| Contract | Owner |
|---|---|
| Library identity and local acceptance | [Library catalog](../../lib/README.md) and module tests |
| Reporting and launch evidence | [Testing guide](../execution/ATF_Testing_Guide.md) |
| Complete screenshot evidence | [Capture contract](../reporting/ATF_Evidence_Capture_Contract.md) |
| Documentation, language editions and test matrix | [Documentation standard](../practices/README_Atf_DocumentationBestPractices.md) |
| Test-change decisions and verified evidence | [Test-change baseline](../governance/ATF_Test_Changes_Baseline.md#baseline-evidence-index) · [Actions review](../governance/quality/README.md#test-change-actions-review) |

Keep verified rules in the owner guide and retain the original proof in the [release evidence](../../release/test-evidence/README.md).

<details>
<summary><strong>Active test-change controls</strong></summary>

```yaml
testChanges:
  - id: J1-RETIRE-TEST-GUIDE
    status: ACTIVE
    base: c35ddbb815595581a2ed5cca8374ff516c406eef
    expires: 2027-01-16
    reason: Retire the compatibility page and keep the testing strategy under documentation governance.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J1-TEST-STRATEGY-MATRIX
    status: ACTIVE
    base: 5924682269e55dee318ebfeb3580e05e9da0c988
    expires: 2027-01-16
    reason: Verify the test-layer matrix in its new home in the testing strategy.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest#moduleLayerMatrixIsDerivedFromDeclaredAnnotations,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-AUTOEX-CART-REQUEST-START
    status: ACTIVE
    base: d4f6bae5359d94e5829d6b11211af7442852780c
    expires: 2027-01-03
    reason: Reject same-product responses that arrive after the add when their requests began earlier or have no start identity.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,AutoExPurchaseUiAdapterComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/purchase/AutoExPurchaseUiAdapterComponentTest.java
  - id: J1-REPORTING-EVIDENCE-OWNER-EN
    status: ACTIVE
    base: 61119a62a5219d6f581c731833866dd419008969
    expires: 2027-01-16
    reason: Use the selected producer inventory with canonical Reporting test paths and preserve the standalone boundary.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-EVIDENCE-OWNER-RO
    status: ACTIVE
    base: 0d9dafb6f3cc2ec53f7b3e1caff6a4c48583ce6d
    expires: 2027-01-16
    reason: Use the selected producer inventory with canonical Reporting test paths and preserve the standalone boundary.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-DISTRIBUTION-README-EN
    status: ACTIVE
    base: 47c5454c29b127771ad49db3c051ad0491d0ce07
    expires: 2027-01-16
    reason: Route the distribution inventory to the adopted Reporting package and retain the historical j34 receipt.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
  - id: J1-REPORTING-DISTRIBUTION-README-RO
    status: ACTIVE
    base: 44aa9e89c2afcaf7292bb15fc4c1f30715cc30f1
    expires: 2027-01-16
    reason: Route the distribution inventory to the adopted Reporting package and retain the historical j34 receipt.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
  - id: J1-J35-STANDALONE-INVENTORY-EN
    status: ACTIVE
    base: 816d18d30d35f67820ec8022676e10acd39babfd
    expires: 2027-01-16
    reason: Match the explicit standalone test inventory to the adopted Reporting manifest while retaining exact equality.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,ReportingGovernanceSurfaceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-J35-STANDALONE-INVENTORY-RO
    status: ACTIVE
    base: 59e26a911fa68370f73bbd5c51f05ed50859f17e
    expires: 2027-01-16
    reason: Match the explicit standalone test inventory to the adopted Reporting manifest while retaining exact equality.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,ReportingGovernanceSurfaceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: J1-REPORTING-J35-EN
    status: ACTIVE
    base: a055a58f1053588216cbd029ca05607af9bd4354
    expires: 2027-01-16
    reason: Select the original producer-qualified Reporting pair and verify the consumer package identity.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,PlatformLibraryIntegrityTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
  - id: J1-REPORTING-J35-RO
    status: ACTIVE
    base: 585ba755e642eecaec7e8505cd7b471ad37b30e9
    expires: 2027-01-16
    reason: Select the original producer-qualified Reporting pair and verify the consumer package identity.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=ReportingGovernanceSurfaceTest,PlatformLibraryIntegrityTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
```

```yaml
testChanges:
  - id: J1-AUTOEX-CART-LOCAL-CI
    status: ACTIVE
    base: 9c876977dfca3bbdb3d78e2626966cb4a0d21ca8
    expires: 2027-01-03
    reason: Keep the missing response and missing confirmation independently selectable and verify their rendered verdicts without external traffic.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
```

```yaml
testChanges:
  - id: J1-AUTOEX-CART-CONFIRMATION
    status: ACTIVE
    base: 38be8344d63cb2183b67dddbfe3c2c69fd170668
    expires: 2027-01-03
    reason: Verify that each cart addition owns its response and that a missing modal remains a UI failure.
    proof: mvn -B -ntp -pl atf-test-auto-ex,atf-tests -am -Dtest=AutoExRuntimeBoundaryComponentTest,AutoExPurchaseUiAdapterComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/lifecycle/AutoExRuntimeBoundaryComponentTest.java
      - atf-test-auto-ex/src/test/java/atf/autoex/tests/component/purchase/AutoExPurchaseUiAdapterComponentTest.java
```

```yaml
testChanges:
  - id: J1-TEST-MATRIX
    status: ACTIVE
    base: 2bc8dc3d87a98f43d3473aa9f56a7bee0f133af0
    expires: 2027-01-03
    reason: Reject discrepancies between the published test matrix and executable reactor declarations.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=AtfTestLayerArchitectureTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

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

```yaml
testChanges:
  - id: J1-RELEASE-CONTROLS-EN
    status: ACTIVE
    base: ee6b22c5b8067ca541aa522c50d2f54636f28541
    expires: 2027-01-03
    reason: Read historical verification controls from the release register while preserving eligibility and duplicate rejection.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=TestChangePolicyTest,TestChangeGovernanceTest,TestChangeEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceSnapshot.java
  - id: J1-RELEASE-CONTROLS-RO
    status: ACTIVE
    base: 9448707eac4f919ff284755fb98c06d5ed03eeb5
    expires: 2027-01-03
    reason: Read historical verification controls from the release register while preserving eligibility and duplicate rejection.
    proof: mvn -B -ntp -pl atf-tests -am -Dtest=TestChangePolicyTest,TestChangeGovernanceTest,TestChangeEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/evidence/EvidenceSnapshot.java
```

</details>
